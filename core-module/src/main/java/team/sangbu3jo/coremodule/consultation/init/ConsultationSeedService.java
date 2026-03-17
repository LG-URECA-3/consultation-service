package team.sangbu3jo.coremodule.consultation.init;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import team.sangbu3jo.coremodule.consultation.domain.ChannelType;
import team.sangbu3jo.coremodule.consultation.domain.Consultation;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationEvent;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationMessage;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationRecord;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationResult;
import team.sangbu3jo.coremodule.consultation.domain.ConsultationStatus;
import team.sangbu3jo.coremodule.consultation.domain.EventType;
import team.sangbu3jo.coremodule.consultation.domain.IssueCategory;
import team.sangbu3jo.coremodule.consultation.domain.IssueType;
import team.sangbu3jo.coremodule.consultation.domain.Keyword;
import team.sangbu3jo.coremodule.consultation.domain.Priority;
import team.sangbu3jo.coremodule.consultation.domain.ProductLineCode;
import team.sangbu3jo.coremodule.consultation.domain.RecordKeyword;
import team.sangbu3jo.coremodule.consultation.domain.SenderType;
import team.sangbu3jo.coremodule.consultation.domain.SourceCode;
import team.sangbu3jo.coremodule.consultation.domain.Team;
import team.sangbu3jo.coremodule.consultation.domain.User;
import team.sangbu3jo.coremodule.consultation.domain.UserRole;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationEventRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationMessageRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRecordRepository;
import team.sangbu3jo.coremodule.consultation.repository.ConsultationRepository;
import team.sangbu3jo.coremodule.consultation.repository.IssueTypeRepository;
import team.sangbu3jo.coremodule.consultation.repository.KeywordRepository;
import team.sangbu3jo.coremodule.consultation.repository.RecordKeywordRepository;
import team.sangbu3jo.coremodule.consultation.repository.TeamRepository;
import team.sangbu3jo.coremodule.consultation.repository.UserRepository;
import team.sangbu3jo.coremodule.customer.domain.Customer;
import team.sangbu3jo.coremodule.customer.domain.CustomerGender;
import team.sangbu3jo.coremodule.customer.domain.CustomerGrade;
import team.sangbu3jo.coremodule.customer.domain.CustomerGradeConverter;
import team.sangbu3jo.coremodule.customer.repository.CustomerRepository;
import team.sangbu3jo.coremodule.security.crypto.AesUtil;
import team.sangbu3jo.coremodule.security.crypto.HashUtil;

/**
 * 상담 시드 데이터를 트랜잭션 내에서 삽입한다.
 */
@Service
public class ConsultationSeedService {

    private static final String TEMPLATES = "templates/";
    private static final String TEAMS_JSON = TEMPLATES + "initial_teams.json";
    private static final String USERS_JSON = TEMPLATES + "initial_users.json";
    private static final String CUSTOMERS_JSON = TEMPLATES + "initial_customers.json";
    private static final String CONSULTATIONS_JSON = TEMPLATES + "initial_consultations.json";

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final IssueTypeRepository issueTypeRepository;
    private final ConsultationRepository consultationRepository;
    private final ConsultationMessageRepository consultationMessageRepository;
    private final ConsultationRecordRepository consultationRecordRepository;
    private final KeywordRepository keywordRepository;
    private final RecordKeywordRepository recordKeywordRepository;
    private final ConsultationEventRepository consultationEventRepository;
    private final ObjectMapper objectMapper;
    private final Optional<SecretKey> aesSecretKey;
    private final Optional<String> hashSecret;

    public ConsultationSeedService(TeamRepository teamRepository,
                                  UserRepository userRepository,
                                  CustomerRepository customerRepository,
                                  IssueTypeRepository issueTypeRepository,
                                  ConsultationRepository consultationRepository,
                                  ConsultationMessageRepository consultationMessageRepository,
                                  ConsultationRecordRepository consultationRecordRepository,
                                  KeywordRepository keywordRepository,
                                  RecordKeywordRepository recordKeywordRepository,
                                  ConsultationEventRepository consultationEventRepository,
                                  ObjectMapper objectMapper,
                                  @Autowired(required = false) SecretKey aesSecretKey,
                                  @Value("${app.crypto.hash-secret:}") String hashSecret) {
        this.teamRepository = teamRepository;
        this.userRepository = userRepository;
        this.customerRepository = customerRepository;
        this.issueTypeRepository = issueTypeRepository;
        this.consultationRepository = consultationRepository;
        this.consultationMessageRepository = consultationMessageRepository;
        this.consultationRecordRepository = consultationRecordRepository;
        this.keywordRepository = keywordRepository;
        this.recordKeywordRepository = recordKeywordRepository;
        this.consultationEventRepository = consultationEventRepository;
        this.objectMapper = objectMapper;
        this.aesSecretKey = Optional.ofNullable(aesSecretKey);
        this.hashSecret = (hashSecret != null && !hashSecret.isBlank()) ? Optional.of(hashSecret) : Optional.empty();
    }

    @Transactional
    public void runSeed() throws Exception {
        Map<String, Team> teamNameToEntity = loadTeams();
        List<User> users = loadUsers(teamNameToEntity);
        Map<String, Customer> customerNameToEntity = loadCustomers();
        // issue_type은 initial_consultations.json의 category_code(이슈 대분류) + issue_type_name으로 필요 시 자동 생성
        loadConsultationsAndMessages(customerNameToEntity, new HashMap<>(), users);
    }

    private Map<String, Team> loadTeams() throws Exception {
        List<Map<String, Object>> list = objectMapper.readValue(
            new ClassPathResource(TEAMS_JSON).getInputStream(),
            new TypeReference<>() {});
        Map<String, Team> nameToEntity = new HashMap<>();
        Instant now = Instant.now();
        for (Map<String, Object> row : list) {
            String teamName = (String) row.get("team_name");
            boolean isActive = row.get("is_active") != null && (Boolean) row.get("is_active");
            Team team = teamRepository.save(Team.builder()
                .teamName(teamName)
                .isActive(isActive)
                .createdAt(now)
                .build());
            nameToEntity.put(teamName, team);
        }
        return nameToEntity;
    }

    private List<User> loadUsers(Map<String, Team> teamNameToEntity) throws Exception {
        List<Map<String, Object>> list = objectMapper.readValue(
            new ClassPathResource(USERS_JSON).getInputStream(),
            new TypeReference<>() {});
        List<User> users = new ArrayList<>();
        Instant now = Instant.now();
        for (Map<String, Object> row : list) {
            String email = (String) row.get("email");
            String name = (String) row.get("name");
            String roleCode = (String) row.get("role_code");
            String teamName = (String) row.get("team_name");
            Team team = teamName == null ? null : teamNameToEntity.get(teamName);
            User user = userRepository.save(User.builder()
                .email(email)
                .name(name)
                .roleCode(UserRole.valueOf(roleCode))
                .team(team)
                .isActive(true)
                .createdAt(now)
                .updatedAt(now)
                .build());
            users.add(user);
        }
        return users;
    }

    private Map<String, Customer> loadCustomers() throws Exception {
        List<Map<String, Object>> list = objectMapper.readValue(
            new ClassPathResource(CUSTOMERS_JSON).getInputStream(),
            new TypeReference<>() {});
        Map<String, Customer> nameToEntity = new HashMap<>();
        Instant now = Instant.now();
        for (Map<String, Object> row : list) {
            String name = (String) row.get("name");
            String genderStr = (String) row.get("gender");
            Number ageNum = (Number) row.get("age");
            String gradeStr = (String) row.get("grade");
            String phone = (String) row.get("phone");
            String address = (String) row.get("address");
            if (phone == null || phone.isBlank()) throw new IllegalStateException("customer.phone required: " + name);
            if (address == null || address.isBlank()) throw new IllegalStateException("customer.address required: " + name);

            String phoneHash = hashSecret.map(s -> HashUtil.hmacSha256(phone, s)).orElseGet(() -> HashUtil.sha256(phone));
            String addressHash = hashSecret.map(s -> HashUtil.hmacSha256(address, s)).orElseGet(() -> HashUtil.sha256(address));
            String phoneCipher = aesSecretKey.map(key -> AesUtil.encrypt(phone, key)).orElse(null);
            String addressCipher = aesSecretKey.map(key -> AesUtil.encrypt(address, key)).orElse(null);
            String phoneMask = maskPhone(phone);
            String addressMask = maskAddress(address);

            Integer age = ageNum == null ? null : ageNum.intValue();
            CustomerGender gender = genderStr == null ? CustomerGender.UNKNOWN : CustomerGender.valueOf(genderStr);
            CustomerGrade grade = CustomerGradeConverter.fromKorean(gradeStr);
            Customer customer = customerRepository.save(Customer.builder()
                .name(name)
                .gender(gender)
                .age(age)
                .grade(grade)
                .phoneHash(phoneHash)
                .phoneCipher(phoneCipher)
                .phoneMask(phoneMask)
                .addressHash(addressHash)
                .addressCipher(addressCipher)
                .addressMask(addressMask)
                .totalConsultCount(0)
                .createdAt(now)
                .updatedAt(now)
                .build());
            nameToEntity.put(name, customer);
        }
        return nameToEntity;
    }

    /** 전화번호 마스킹: 010-1234-5678 → 010-****-5678 (앞 3자리 + **** + 뒤 4자리) */
    private static String maskPhone(String phone) {
        if (phone == null || phone.isBlank()) return "";
        String digits = phone.replaceAll("\\D", "");
        if (digits.length() < 8) return "***-****-****";
        int len = digits.length();
        String head = digits.substring(0, Math.min(3, len));
        String tail = digits.substring(Math.max(0, len - 4));
        return head + "-****-" + tail;
    }

    /** 주소 마스킹: "시/도 구/군" 까지 노출 후 " ***" */
    private static String maskAddress(String address) {
        if (address == null || address.isBlank()) return "";
        String trimmed = address.trim();
        int firstSpace = trimmed.indexOf(' ');
        if (firstSpace <= 0) return "***";
        int secondSpace = trimmed.indexOf(' ', firstSpace + 1);
        if (secondSpace <= 0) return trimmed.substring(0, firstSpace) + " ***";
        return trimmed.substring(0, secondSpace) + " ***";
    }

    private static String issueTypeKey(String categoryCode, String issueTypeName) {
        return categoryCode + ":" + issueTypeName;
    }

    /**
     * 맵 또는 DB에서 조회하고, 없으면 (category_code, issue_type_name)으로 이슈 타입을 자동 생성해 맵에 넣는다.
     */
    private IssueType getOrCreateIssueType(Map<String, IssueType> keyToEntity, String categoryCode,
                                           String issueTypeName, Instant now) {
        String key = issueTypeKey(categoryCode, issueTypeName);
        IssueType existing = keyToEntity.get(key);
        if (existing != null) return existing;

        IssueCategory category = toIssueCategory(categoryCode);
        existing = issueTypeRepository.findByCategoryCodeAndIssueTypeName(category, issueTypeName).orElse(null);
        if (existing != null) {
            keyToEntity.put(key, existing);
            return existing;
        }

        IssueType created = issueTypeRepository.save(IssueType.builder()
            .categoryCode(category)
            .issueTypeName(issueTypeName)
            .isActive(true)
            .createdAt(now)
            .build());
        keyToEntity.put(key, created);
        return created;
    }

    private static IssueCategory toIssueCategory(String categoryCode) {
        if (categoryCode == null) return IssueCategory.ETC;
        try {
            return IssueCategory.valueOf(categoryCode);
        } catch (IllegalArgumentException e) {
            return IssueCategory.ETC;
        }
    }

    private Keyword getOrCreateKeyword(Map<String, Keyword> cache, String keywordName) {
        Keyword cached = cache.get(keywordName);
        if (cached != null) return cached;

        Keyword keyword = keywordRepository.findByKeywordName(keywordName)
            .orElseGet(() -> keywordRepository.save(Keyword.builder()
                .keywordName(keywordName)
                .build()));
        cache.put(keywordName, keyword);
        return keyword;
    }

    @SuppressWarnings("unchecked")
    private void loadConsultationsAndMessages(Map<String, Customer> customerNameToEntity,
                                              Map<String, IssueType> issueTypeKeyToEntity,
                                              List<User> users) throws Exception {
        List<Map<String, Object>> list = objectMapper.readValue(
            new ClassPathResource(CONSULTATIONS_JSON).getInputStream(),
            new TypeReference<>() {});
        Instant now = Instant.now();
        Duration messageInterval = Duration.ofSeconds(30);
        Map<String, Keyword> keywordCache = new HashMap<>();
        int agentIndex = 0;
        for (Map<String, Object> c : list) {
            String customerName = (String) c.get("customer_name");
            String productLineCode = (String) c.get("product_line_code");
            String categoryCode = (String) c.get("category_code");
            String issueTypeName = (String) c.get("issue_type_name");
            String channelCode = (String) c.get("channel_code");
            String statusCode = (String) c.get("status_code");

            Customer customer = customerNameToEntity.get(customerName);
            Long customerId = customer == null ? null : customer.getCustomerId();
            IssueType issueType = getOrCreateIssueType(issueTypeKeyToEntity, categoryCode, issueTypeName, now);
            Long issueTypeId = issueType == null ? null : issueType.getIssueTypeId();
            ProductLineCode productLineCodeEnum = mapToProductLineCode(productLineCode);
            User agent = users.isEmpty() ? null : users.get(agentIndex % users.size());
            Long agentId = agent == null ? null : agent.getUserId();
            agentIndex++;

            List<Map<String, Object>> messages = (List<Map<String, Object>>) c.get("messages");
            int messageCount = messages != null ? messages.size() : 0;
            Instant consultationStart = now;
            Instant consultationEnd = messageCount > 0
                ? now.plus(messageInterval.multipliedBy(messageCount - 1))
                : now;

            Consultation consultation = consultationRepository.save(Consultation.builder()
                .customerId(customerId)
                .agentId(agentId)
                .channelCode(ChannelType.valueOf(channelCode))
                .productLineCode(productLineCodeEnum)
                .issueTypeId(issueTypeId)
                .statusCode(ConsultationStatus.valueOf(statusCode))
                .finalResultCode(ConsultationResult.DONE)
                .priorityCode(Priority.MID)
                .startedAt(consultationStart)
                .endedAt(consultationEnd)
                .viewCount(0)
                .version(1)
                .createdAt(now)
                .updatedAt(now)
                .build());

            if (customer != null) {
                customer.recordConsult(consultationEnd);
            }

            if (messages != null) {
                int seq = 1;
                for (Map<String, Object> m : messages) {
                    String sender = (String) m.get("sender");
                    String content = (String) m.get("content");
                    Instant sentAt = consultationStart.plus(messageInterval.multipliedBy(seq - 1));
                    consultationMessageRepository.save(ConsultationMessage.builder()
                        .consultationId(consultation.getConsultationId())
                        .senderType(SenderType.valueOf(sender))
                        .content(content)
                        .messageSeq(seq++)
                        .sentAt(sentAt)
                        .build());
                }
            }

            String summary = (String) c.get("summary");
            List<String> keywords = (List<String>) c.get("keywords");

            if (summary != null && !summary.isBlank()) {
                ConsultationRecord record = consultationRecordRepository.save(ConsultationRecord.builder()
                    .consultationId(consultation.getConsultationId())
                    .summaryText(summary)
                    .finalizedBy(agentId)
                    .finalizedAt(consultationEnd)
                    .createdAt(now)
                    .updatedAt(now)
                    .build());

                if (keywords != null && !keywords.isEmpty()) {
                    for (String kw : keywords) {
                        if (kw == null || kw.isBlank()) continue;
                        Keyword keyword = getOrCreateKeyword(keywordCache, kw.trim());
                        recordKeywordRepository.save(RecordKeyword.builder()
                            .recordId(record.getRecordId())
                            .keywordId(keyword.getKeywordId())
                            .sourceCode(SourceCode.MANUAL)
                            .weight(1.0f)
                            .build());
                    }
                }
            }

            Long consultationId = consultation.getConsultationId();
            Instant assignedAt = consultationStart.minus(Duration.ofSeconds(5));
            consultationEventRepository.save(ConsultationEvent.builder()
                .consultationId(consultationId)
                .eventType(EventType.ASSIGNED)
                .actorId(agentId)
                .createdAt(assignedAt)
                .build());

            Instant closedAt = consultationEnd.plus(Duration.ofSeconds(3));
            consultationEventRepository.save(ConsultationEvent.builder()
                .consultationId(consultationId)
                .eventType(EventType.CLOSED)
                .actorId(agentId)
                .createdAt(closedAt)
                .build());
        }
    }

    private static ProductLineCode mapToProductLineCode(String categoryCode) {
        if (categoryCode == null) return ProductLineCode.ETC;
        return switch (categoryCode) {
            case "MOBILE" -> ProductLineCode.MOBILE;
            case "HOME_SERVICE" -> ProductLineCode.INTERNET;
            case "INTERNET" -> ProductLineCode.INTERNET;
            case "IPTV" -> ProductLineCode.IPTV;
            case "TELEPHONE" -> ProductLineCode.TELEPHONE;
            default -> ProductLineCode.ETC;
        };
    }
}
