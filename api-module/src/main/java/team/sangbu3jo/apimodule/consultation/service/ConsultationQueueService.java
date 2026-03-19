package team.sangbu3jo.apimodule.consultation.service;

import java.time.Instant;
import java.util.List;
import java.util.Set;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConsultationQueueService {

    private static final String WAITING_QUEUE_KEY = "waiting:consultations";

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 대기열에 상담을 등록한다.
     * - Sorted Set 사용
     * - member: consultationId
     * - score: 등록 시각(epoch millis)
     *
     * 같은 consultationId가 다시 들어오면 Redis ZSET 특성상 중복 row는 생기지 않고
     * score만 갱신될 수 있다.
     */
    public void enqueueWaitingConsultation(Long consultationId) {
        if (consultationId == null) {
            throw new IllegalArgumentException("consultationId must not be null");
        }

        double score = Instant.now().toEpochMilli();
        Boolean added = stringRedisTemplate.opsForZSet()
                .add(WAITING_QUEUE_KEY, String.valueOf(consultationId), score);

        if (Boolean.TRUE.equals(added)) {
            log.info("Enqueued waiting consultation. consultationId={}", consultationId);
            return;
        }

        // 이미 존재하던 consultationId면 ZSET 특성상 score만 갱신될 수 있음
        log.info("Consultation already exists in waiting queue or score updated. consultationId={}", consultationId);
    }

    public void enqueueWaitingConsultation(Long consultationId, Instant createdAt) {
        if (consultationId == null) throw new IllegalArgumentException("consultationId must not be null");

        // 현재 큐의 최소 score를 조회해서 그보다 1 낮게 설정 → 항상 맨 앞에 위치
        Set<ZSetOperations.TypedTuple<String>> minSet =
                stringRedisTemplate.opsForZSet().rangeWithScores(WAITING_QUEUE_KEY, 0, 0);
        double score = (minSet != null && !minSet.isEmpty() && minSet.iterator().next().getScore() != null)
                ? minSet.iterator().next().getScore() - 1
                : 0;

        stringRedisTemplate.opsForZSet().add(WAITING_QUEUE_KEY, String.valueOf(consultationId), score);
        log.info("Enqueued waiting consultation at front. consultationId={}, score={}", consultationId, score);
    }

    /**
     * 대기열에서 제거
     * - 상담사가 수락(assign)했거나
     * - 상담이 취소/종료된 경우 사용
     */
    public void removeWaitingConsultation(Long consultationId) {
        if (consultationId == null) {
            throw new IllegalArgumentException("consultationId must not be null");
        }

        Long removed = stringRedisTemplate.opsForZSet()
                .remove(WAITING_QUEUE_KEY, String.valueOf(consultationId));

        if (removed != null && removed > 0) {
            log.info("Removed waiting consultation from queue. consultationId={}", consultationId);
        } else {
            log.info("Consultation not found in waiting queue. consultationId={}", consultationId);
        }
    }

    /**
     * 가장 오래 기다린 상담 1건 조회
     * - 실제 assign 전에 후보 조회용으로 쓸 수 있음
     */
    public Long getOldestWaitingConsultation() {
        Set<String> result = stringRedisTemplate.opsForZSet()
                .range(WAITING_QUEUE_KEY, 0, 0);

        if (result == null || result.isEmpty()) {
            return null;
        }

        return Long.valueOf(result.iterator().next());
    }

    /**
     * 대기열 앞에서부터 limit개 조회
     */
    public List<Long> getWaitingConsultationIds(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be greater than 0");
        }

        Set<String> result = stringRedisTemplate.opsForZSet()
                .range(WAITING_QUEUE_KEY, 0, limit - 1);

        if (result == null || result.isEmpty()) {
            return List.of();
        }

        return result.stream()
                .map(Long::valueOf)
                .toList();
    }

    /**
     * 현재 대기열 크기
     */
    public long getWaitingQueueSize() {
        Long size = stringRedisTemplate.opsForZSet().size(WAITING_QUEUE_KEY);
        return size == null ? 0L : size;
    }

    /**
     * 특정 상담이 현재 대기열에 있는지 확인
     */
    public boolean isWaiting(Long consultationId) {
        if (consultationId == null) {
            return false;
        }

        Double score = stringRedisTemplate.opsForZSet()
                .score(WAITING_QUEUE_KEY, String.valueOf(consultationId));

        return score != null;
    }


    public Long popOldestWaitingConsultationId() {
        ZSetOperations.TypedTuple<String> tuple =
                stringRedisTemplate.opsForZSet().popMin(WAITING_QUEUE_KEY);

        if (tuple == null || tuple.getValue() == null) {
            return null;
        }
        return Long.valueOf(tuple.getValue());
    }
}