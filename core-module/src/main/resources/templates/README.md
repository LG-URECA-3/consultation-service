# 초기 데이터 템플릿

데이터 초기화(시드) 시 사용하는 JSON 파일 모음입니다.

## 파일 목록

| 파일 | 대상 테이블 | 설명 |
|------|-------------|------|
| `initial_teams.json` | `teams` | 팀 3개 (고객상담1~3팀) |
| `initial_users.json` | `users` | 상담원 10명 (AGENT) |
| `initial_customers.json` | `customers` | 고객 8명 |
| `initial_consultations.json` | `consultations`, `consultation_messages` | 상담 및 메시지 샘플 (이슈 타입은 여기서 자동 생성) |

## issue_type (이슈 타입)

**별도 파일 없음.**  
`initial_consultations.json`의 각 상담에 있는 `category_code`(이슈 대분류) + `issue_type_name` 조합으로 시드 시 **자동 생성**됩니다.  
같은 조합이 이미 DB에 있으면 재사용하고, 없으면 `issue_types`에 한 건 넣은 뒤 상담과 연결합니다.

## 로딩 순서

FK 의존 관계상 다음 순서로 삽입합니다.

1. **initial_teams.json** → `teams`
2. **initial_users.json** → `users` (로더에서 `team_name`으로 `team_id` 매핑)
3. **initial_customers.json** → `customers`
4. **initial_consultations.json** → `consultations` → `consultation_messages` (이슈 타입은 상담 처리 중 필요 시 생성)

## initial_teams.json

- `team_name`: 팀명. `is_active` 선택(기본 true).

## initial_users.json

- `email`, `name`, `role_code`(AGENT/SUPERVISOR/ADMIN), `team_name`. 로더에서 `team_name`으로 teams 조회 후 `team_id` 부여.

## initial_customers.json 필드 설명

- **DB 컬럼과 매핑:** `name`, `gender`, `age`, `grade`, `phone_mask`, `address_mask` (+ 코드에서 생성하는 `phone_hash`, `address_hash`)
- **phone / address:** 해시 계산용 원본. 초기화 로직에서 `phone` → `phone_hash`, `address` → `address_hash`로 변환해 DB에 저장.
- **job:** DB에 컬럼 없음. 참고용 메타데이터이며, 삽입 시 제외해도 됨.

## 상담 예시 데이터 한 건 추가하는 방법

`initial_consultations.json`은 **배열**이므로, 새 상담 한 건을 추가하려면 배열 맨 뒤(또는 원하는 위치)에 아래 형식의 객체를 하나 더 넣으면 됩니다.

### 필수 필드

| 필드 | 설명 (테이블 컬럼과 동일) | 예시 |
|------|---------------------------|------|
| `customer_name` | 고객명 (반드시 `initial_customers.json`에 있는 이름) | `"이영희"` |
| `product_line_code` | 상담 상품 라인. `consultations.product_line_code` | `"MOBILE"`, `"HOME_SERVICE"`, `"INTERNET"`, `"IPTV"`, `"TELEPHONE"`, `"ETC"` |
| `category_code` | 이슈 대분류. `issue_types.category_code` (없으면 시드 시 자동 생성) | `"BILLING"`, `"ADDON"`, `"TECH_SUPPORT"`, `"ETC"` 등 |
| `issue_type_name` | 이슈 소분류 명칭. `issue_types.issue_type_name` | `"요금 문의"` |
| `channel_code` | 채널. `consultations.channel_code` | `"CALL"`, `"CHAT"`, `"APP"`, `"STORE"`, `"ETC"` |
| `status_code` | 상담 상태. `consultations.status_code` | `"WAITING"`, `"IN_PROGRESS"`, `"DONE"`, `"CANCELED"` |
| `messages` | 메시지 배열. 순서대로 `message_seq`·`sent_at` 부여 | 아래 참고 |

### messages 한 건 형식

- `sender`: `"AGENT"` 또는 `"CUSTOMER"` (또는 `"SYSTEM"`)
- `content`: 메시지 내용 문자열

### 예시 (복사해서 배열에 추가)

```json
{
  "customer_name": "이영희",
  "product_line_code": "MOBILE",
  "category_code": "BILLING",
  "issue_type_name": "요금 문의",
  "channel_code": "CALL",
  "status_code": "DONE",
  "messages": [
    { "sender": "AGENT", "content": "안녕하세요, 무엇을 도와드릴까요?" },
    { "sender": "CUSTOMER", "content": "이번 달 요금이 궁금해요." },
    { "sender": "AGENT", "content": "요금 안내해 드리겠습니다." }
  ]
}
```

- **customer_name**: `initial_customers.json`에 있는 8명 중 하나를 쓰면 해당 고객과 연결됨.  
- **category_code / issue_type_name**: 시드 시 **자동으로** `issue_types`에 없으면 한 건 생성된 뒤 상담과 연결됨.
