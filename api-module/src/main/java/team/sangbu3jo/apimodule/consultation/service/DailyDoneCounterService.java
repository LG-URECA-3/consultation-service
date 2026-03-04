package team.sangbu3jo.apimodule.consultation.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Date;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DailyDoneCounterService {

    private static final ZoneId KST = ZoneId.of("Asia/Seoul");
    private static final DateTimeFormatter YYYYMMDD = DateTimeFormatter.BASIC_ISO_DATE;

    private final StringRedisTemplate stringRedisTemplate;

    // 전체 완료 카운트(원하면 agent/customer 별로도 키를 나눌 수 있음)
    private String buildKey(LocalDate date) {
        return "stats:consultation:done:" + date.format(YYYYMMDD);
    }

    public long incrementToday() {
        LocalDate today = LocalDate.now(KST);
        String key = buildKey(today);

        Long count = stringRedisTemplate.opsForValue().increment(key);

        // 첫 생성 시에만 TTL(= 내일 00:00:05 KST 만료) 걸기
        if (count != null && count == 1L) {
            ZonedDateTime expireAt = today.plusDays(1).atStartOfDay(KST).plusSeconds(5);
            stringRedisTemplate.expireAt(key, Date.from(expireAt.toInstant()));
        }
        return count == null ? 0L : count;
    }

    public long getTodayCount() {
        LocalDate today = LocalDate.now(KST);
        String key = buildKey(today);

        String value = stringRedisTemplate.opsForValue().get(key);
        if (value == null || value.isBlank()) return 0L;

        try {
            return Long.parseLong(value);
        } catch (NumberFormatException e) {
            // 값이 깨졌으면 0 처리(원하면 로그 추가)
            return 0L;
        }
    }
}