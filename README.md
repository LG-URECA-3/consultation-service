# 상담 업무 지원 서비스 (Consultation Support Service)

> 통신사 고객 상담 업무의 전 과정을 지원하는 **이벤트 기반 마이크로서비스** 백엔드 시스템입니다.
> 실시간 대기열 관리, AI 기반 상담 요약, FAQ 자동 매칭, 상담 이력 검색까지 상담사의 전체 워크플로우를 커버합니다.

---

## 목차

1. [프로젝트 개요](#1-프로젝트-개요)
2. [시스템 아키텍처](#2-시스템-아키텍처)
3. [모듈 구성](#3-모듈-구성)
4. [기술 스택](#4-기술-스택)
5. [주요 기능](#5-주요-기능)
6. [도메인 모델](#6-도메인-모델)
7. [API 명세](#7-api-명세)
8. [Kafka 이벤트 흐름](#8-kafka-이벤트-흐름)
9. [실행 방법](#9-실행-방법)
10. [환경 변수 설정](#10-환경-변수-설정)

---

## 1. 프로젝트 개요

### 배경 및 목적

통신사 고객 상담 현장에서 상담사는 다음과 같은 문제에 직면합니다.

- 상담 내용을 수작업으로 요약해야 하는 **반복 업무 부담**
- 대기 중인 고객 파악이 어려운 **비효율적인 큐 관리**
- 흩어진 상담 이력으로 인한 **유사 사례 재탐색 비용**
- 고객 개인정보의 **AI 전달 시 보안 리스크**

이 시스템은 위 문제를 해결하기 위해 **이벤트 기반 아키텍처**와 **Google Gemini AI**를 결합해 설계되었습니다.

### 핵심 가치

| 가치 | 구현 방식 |
|------|-----------|
| **상담사 업무 자동화** | 상담 종료 시 AI가 자동으로 요약·키워드 추출 |
| **실시간 대기열 관리** | Redis Sorted Set 기반 FIFO 큐로 밀리초 단위 대기 순서 보장 |
| **개인정보 보호** | AI 전달 전 전화번호·이메일·주소 마스킹 처리 |
| **안정적 이벤트 발행** | Transactional Outbox Pattern으로 메시지 유실 방지 |
| **통합 이력 검색** | Elasticsearch 기반 하이브리드(벡터+키워드) 검색 |

---

## 2. 시스템 아키텍처

```
┌──────────────────────────────────────────────────────────────────┐
│                        클라이언트 애플리케이션                        │
│              (상담사 UI / 슈퍼바이저 백오피스 / 고객 채널)                │
└──────────────┬───────────────────────┬───────────────────────────┘
               │                       │
       ┌───────▼────────┐     ┌────────▼────────┐
       │   api-module   │     │  admin-module   │
       │   Port: 8081   │     │   Port: 8082    │
       │  상담 API 서버   │     │  백오피스 API 서버  │
       └───────┬────────┘     └────────┬────────┘
               │                       │
               │        ┌──────────────┘
               │        │
    ┌──────────▼────────▼──────────────┐
    │           core-module            │
    │    (공유 도메인 / Entity / Repository)│
    └──────────┬────────┬──────────────┘
               │        │
        ┌──────▼──┐  ┌──▼──────┐
        │  MySQL  │  │  Redis  │
        │ :3307   │  │  :6379  │
        └──────┬──┘  └─────────┘
               │
    ┌──────────▼──────────────────┐
    │       Outbox Events         │  ← 트랜잭션과 함께 저장
    │   (consultation_outbox)     │
    └──────────┬──────────────────┘
               │  Scheduled Publisher
    ┌──────────▼──────────────────┐
    │    Apache Kafka (9092)      │
    │  Topic: consultation.completed
    │  Topic: consultation.summary.completed
    └──────────┬──────────────────┘
               │
    ┌──────────▼──────────────────┐
    │      worker-module          │
    │      Port: 8083             │
    │  Kafka Consumer + AI 처리    │
    └──────────┬──────────────────┘
               │
    ┌──────────▼──────────────────┐
    │    Google Gemini API        │
    │  (요약 생성 / 키워드 추출)       │
    └─────────────────────────────┘
               │
    ┌──────────▼──────────────────┐
    │      Elasticsearch          │
    │  (상담 이력 / FAQ 인덱싱)       │
    └─────────────────────────────┘
```

### 이벤트 기반 흐름 요약

```
상담 종료 (api-module)
  → OutboxEvent 저장 (동일 트랜잭션)
  → Scheduler가 Kafka에 발행 (consultation.completed)
  → worker-module이 컨슘
  → 민감정보 마스킹 → Gemini API 호출
  → 요약/키워드 DB 저장
  → OutboxEvent 저장 (consultation.summary.completed)
  → consultation-ai 서비스가 컨슘 → ES 인덱싱
```

---

## 3. 모듈 구성

| 모듈 | Port | 역할 |
|------|------|------|
| `core-module` | — | 공유 도메인 레이어. Entity, Repository, Flyway, 공통 DTO, 암호화 유틸, 도메인 서비스 |
| `api-module` | 8081 | 상담 서비스 메인 API. 상담 CRUD, JWT/Google 로그인, Redis 캐시·큐, Kafka Outbox 발행 |
| `admin-module` | 8082 | 백오피스 API. 상담 이력 검색·필터, 통계, 권한(슈퍼바이저/관리자) |
| `worker-module` | 8083 | 비동기 후처리. Kafka 컨슈머, Gemini AI 요약·키워드 추출, Outbox 재발행 |

### core-module 상세

- **JPA Entity 전체 정의** 및 Flyway 스키마 마이그레이션 관리
- `@Convert`를 활용한 AES 암호화 컨버터 (개인정보 컬럼 자동 암호화/복호화)
- **Outbox Pattern** 도메인 이벤트 저장소 (`OutboxEvent` Entity + Repository)
- 공통 응답 포맷 `ApiResponse<T>`, 예외 처리 `GlobalExceptionHandler`

### api-module 상세

- **상담 생성 → 배정 → 메시지 → 종료** 전체 라이프사이클 API
- Redis **Sorted Set** 기반 대기열 (Score = 생성 시각 epoch ms → FIFO 보장)
- Redis **Cache-Aside**: 상담 컨텍스트 캐시 (TTL 2시간, DB fallback)
- Google OAuth2 ID 토큰 검증 → JWT 발급 (Access 60분 / Refresh 7일)
- `OutboxPublisherService` - 스케줄러로 Pending 이벤트 Kafka 발행 (최대 100건/회)

### worker-module 상세

- `ConsultationCompletedConsumer` → `ConsultationSummaryService.processAndSaveSummary()`
- **민감정보 마스킹** 후 Gemini 호출 (전화번호·이메일·주소 제거)
- Gemini 응답 파싱: `{ summary, keywords[] }` JSON 구조화 출력
- 처리 상태 추적: `PENDING → PROCESSING → COMPLETED / FAILED`
- 실패 시 retry_count 증가, 최대 재시도 횟수 초과 시 `FAILED` 확정

### admin-module 상세

- 탭 기반 필터링: `ALL / MY / RECONSULT / RECORD_PENDING`
- 키워드 검색, 날짜 범위, 상담사 필터, 페이지네이션
- 역할 기반 접근 제어 (슈퍼바이저 / 관리자)
- 향후 Elasticsearch 하이브리드 검색 연동 예정

---

## 4. 기술 스택

### Backend

| 분류 | 기술 | 버전 |
|------|------|------|
| Language | Java | 17 |
| Framework | Spring Boot | 3.5.10 |
| ORM | Spring Data JPA (Hibernate) | — |
| DB Migration | Flyway | — |
| Security | Spring Security + OAuth2 Client | — |
| JWT | JJWT | 0.12.6 |
| Messaging | Spring Kafka | — |
| Cache | Spring Data Redis | — |
| API Docs | Springdoc OpenAPI (Swagger) | 2.8.5 |
| Encryption | Jasypt | 3.0.5 |
| Build | Gradle | 8.x |

### AI / External

| 서비스 | 용도 |
|--------|------|
| Google Gemini API | 상담 요약 생성, 키워드 추출 (gemini-2.0-flash) |
| Google OAuth2 | 상담사 계정 로그인 |
| AWS SSM Parameter Store | 운영 환경 설정값 관리 |

### Infrastructure

| 컴포넌트 | 버전 | 용도 |
|----------|------|------|
| MySQL | 8.0 | 주 데이터 저장소 |
| Redis | 7.x | 대기열, 상담 컨텍스트 캐시, FAQ 세션 |
| Apache Kafka | 7.6.0 | 비동기 이벤트 스트리밍 |
| Elasticsearch | 8.18.0 | 상담 이력 / FAQ 검색 인덱스 |
| Kibana | 8.18.0 | ES 데이터 시각화 |
| Docker / Docker Compose | — | 로컬 인프라 구성 |

---

## 5. 주요 기능

### 상담 라이프사이클 관리

```
WAITING → IN_PROGRESS → DONE
                      ↘ CANCELED
```

- 멀티채널 지원: `CALL / CHAT / APP / STORE / ETC`
- 상품군별 분류: `MOBILE / INTERNET / IPTV / TELEPHONE / ETC`
- 낙관적 락(`@Version`)으로 동시 배정 충돌 방지

### 실시간 대기열 (Redis Sorted Set)

```
ZADD waiting:consultations <epoch_ms> <consultation_id>
ZRANGE waiting:consultations 0 0 WITHSCORES  ← 가장 오래된 상담 조회
ZREM waiting:consultations <consultation_id>  ← 배정/취소 시 제거
```

- 생성 시각을 Score로 사용 → 완전한 FIFO 순서 보장
- O(log N) 삽입/삭제, O(1) 최솟값 조회

### AI 상담 요약 (Google Gemini)

- 상담 종료 이벤트 수신 후 **비동기** 처리 (서비스 응답 지연 없음)
- 마스킹 처리 후 Gemini에 구조화된 프롬프트 전달
- 출력 예시:
  ```json
  {
    "summary": "[해외 로밍] 듀얼 유심 이용 시 데이터 차단 및 문자 수신 유지 설정 요청함",
    "keywords": ["해외 로밍", "듀얼 유심", "데이터 차단", "문자 수신", "결합 할인"]
  }
  ```

### 개인정보 보호

- DB 저장: 전화번호·이메일·주소 AES 암호화 (cipher 컬럼) + SHA-256 해시 (hash 컬럼, 검색용) + 마스킹 (mask 컬럼, 표시용)
- AI 전달: `SensitiveDataMaskingService`로 전화번호·이메일·주소 제거 후 Gemini 호출

### Transactional Outbox Pattern

```
┌───────────────────────────────────────┐
│           DB Transaction              │
│  1. UPDATE consultation (DONE)        │
│  2. INSERT outbox_event (PENDING)     │  ← 원자적 저장
└──────────────┬────────────────────────┘
               │ Scheduler (별도 트랜잭션)
               ▼
        Kafka.send(topic, payload)
               │ 성공
               ▼
        UPDATE outbox_event (PUBLISHED)
```

- 비즈니스 트랜잭션과 메시지 발행을 **원자적으로 보장**
- 서버 재시작·Kafka 장애 시에도 메시지 유실 없음

### 상담 컨텍스트 캐시 (Redis)

상담사가 상담창을 열 때 즉시 제공되는 사전 로드 데이터:

```json
{
  "customerInfo": { "name": "홍**", "grade": "VIP", "age": 35 },
  "recentConsultations": [...],
  "currentConsultation": { ... },
  "faqHistory": [...]
}
```

- Key: `consultation:context:{consultationId}`, TTL: 2시간
- Cache Miss 시 DB에서 조회 후 재캐시

---

## 6. 도메인 모델

### 핵심 Entity 관계

```
Customer ──── Consultation ──── ConsultationMessage
                   │
                   ├── ConsultationRecord (AI 요약 결과)
                   │         └── RecordKeyword ── Keyword
                   ├── ConsultationAiProcessing (AI 처리 상태)
                   ├── ConsultationTendency (고객 성향 분석)
                   └── OutboxEvent (이벤트 발행 보장)

User (Agent/Supervisor/Admin) ── Team
KnowledgeBase (FAQ) ── KbSearchSync
```

### 주요 Entity

| Entity | 설명 | 주요 필드 |
|--------|------|-----------|
| `Consultation` | 상담 메인 레코드 | consultationId, customerId, agentId, statusCode, channelCode, productLineCode, version |
| `ConsultationMessage` | 대화 메시지 | messageSeq, senderType(AGENT/CUSTOMER/SYSTEM), content, sentAt |
| `ConsultationRecord` | AI 요약 결과 | summaryText, customerRequest, agentAction, keywords |
| `ConsultationAiProcessing` | AI 처리 상태 | processingStatus(PENDING/PROCESSING/COMPLETED/FAILED), retryCount |
| `ConsultationTendency` | 고객 성향 | priceSensitivity, decisionStyle, anxietyLevel, sentimentLabel |
| `Customer` | 고객 정보 | nameHash/Cipher/Mask, phoneHash/Cipher/Mask, grade |
| `User` | 상담사/관리자 | email, roleCode(AGENT/SUPERVISOR/ADMIN), teamId |
| `OutboxEvent` | 이벤트 발행 보장 | eventType, payload, status(PENDING/PUBLISHED/FAILED), retryCount |
| `KnowledgeBase` | FAQ 지식베이스 | request, answer, hitCount, productLineCode |

---

## 7. API 명세

Swagger UI에서 전체 명세 확인 가능.

### api-module (Port 8081)

#### 인증

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/v1/auth/google` | Google ID 토큰으로 로그인 |
| POST | `/api/v1/auth/refresh` | Access Token 갱신 |

#### 상담

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/v1/consultations` | 상담 생성 (WAITING 상태) |
| GET | `/api/v1/consultations` | 상담 목록 조회 (필터: 날짜, 고객, 상담사, 상태) |
| GET | `/api/v1/consultations/{id}` | 상담 상세 조회 (메시지 + 요약 포함) |
| POST | `/api/v1/consultations/{id}/assign` | 상담 배정 (IN_PROGRESS) |
| POST | `/api/v1/consultations/{id}/messages` | 메시지 전송 |
| POST | `/api/v1/consultations/{id}/end` | 상담 종료 (DONE + AI 처리 트리거) |
| GET | `/api/v1/consultations/{id}/context` | 상담 컨텍스트 캐시 조회 |

#### 대기열

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/api/v1/consultations/waiting` | 대기 중 상담 목록 |
| GET | `/api/v1/consultations/waiting/count` | 대기 인원 수 |
| DELETE | `/api/v1/consultations/waiting/{id}` | 대기 취소 |
| POST | `/api/v1/consultations/match/oldest` | 가장 오래된 대기 상담 매칭 |

#### FAQ

| Method | Endpoint | 설명 |
|--------|----------|------|
| POST | `/api/v1/consultations/{id}/faq-feedback` | FAQ 피드백 저장 |
| POST | `/api/v1/consultations/faq-sessions` | FAQ 세션 저장 |

### admin-module (Port 8082)

| Method | Endpoint | 설명 |
|--------|----------|------|
| GET | `/admin/v1/consultations` | 상담 이력 검색 (탭, 키워드, 날짜, 페이지) |

#### 탭 파라미터

| 탭 | 설명 |
|----|------|
| `ALL` | 전체 상담 이력 |
| `MY` | 내 상담 이력 (Header: `X-USER-ID`) |
| `RECONSULT` | 재상담 이력 |
| `RECORD_PENDING` | 요약 미완료 상담 |

---

## 8. Kafka 이벤트 흐름

### Topics

| Topic | Producer | Consumer | Payload |
|-------|----------|----------|---------|
| `consultation.completed` | api-module | worker-module | consultationId, customerId, agentId, channelCode, productLineCode, endedAt |
| `consultation.summary.completed` | worker-module | consultation-ai | consultationId, recordId, timestamp |

### 처리 흐름

```
[api-module]
상담 종료 요청
  └─► Consultation 상태 → DONE               ┐
  └─► OutboxEvent 저장 (PENDING)              ┘ 단일 트랜잭션

@Scheduled (OutboxPublisherService)
  └─► PENDING 이벤트 최대 100건 조회
  └─► KafkaTemplate.send("consultation.completed", payload)
  └─► OutboxEvent → PUBLISHED

[worker-module]
KafkaConsumer("consultation.completed")
  └─► ConsultationAiProcessing → PROCESSING
  └─► 메시지 조회 → 민감정보 마스킹
  └─► Gemini API 호출 (요약 + 키워드)
  └─► ConsultationRecord, RecordKeyword 저장
  └─► ConsultationAiProcessing → COMPLETED
  └─► OutboxEvent 저장 ("consultation.summary.completed")

[consultation-ai]
KafkaConsumer("consultation.summary.completed")
  └─► Elasticsearch 인덱싱 (consultation_histories)
  └─► FAQ 유사도 검색 → hit_count 증가 또는 신규 FAQ 생성
```

---

## 9. 실행 방법

### 인프라 실행 (Docker Compose)

```bash
# 프로젝트 루트에서
docker-compose -f docker-compose.infra.yml up -d

# 실행 확인
docker-compose -f docker-compose.infra.yml ps
```

| 서비스 | URL |
|--------|-----|
| MySQL | `localhost:3307` |
| Redis | `localhost:6379` |
| Kafka | `localhost:29092` |
| Kafka UI | http://localhost:28080 |
| Elasticsearch | http://localhost:9200 |
| Kibana | http://localhost:5601 |

### 로컬 환경 설정

각 모듈의 `.example` 파일을 복사해 설정합니다.

```bash
cp core-module/src/main/resources/application-local.yml.example \
   core-module/src/main/resources/application-local.yml

cp api-module/src/main/resources/application-local.yml.example \
   api-module/src/main/resources/application-local.yml

cp admin-module/src/main/resources/application-local.yml.example \
   admin-module/src/main/resources/application-local.yml

cp worker-module/src/main/resources/application-local.yml.example \
   worker-module/src/main/resources/application-local.yml
```

### 모듈 실행

```bash
# IntelliJ: 각 모듈의 Application 클래스 Run

# 터미널:
./gradlew :api-module:bootRun
./gradlew :admin-module:bootRun
./gradlew :worker-module:bootRun

# JAR 빌드 후 실행:
./gradlew :worker-module:bootJar
java -jar worker-module/build/libs/worker.jar
```

### Swagger UI

| 모듈 | URL |
|------|-----|
| api-module | http://localhost:8081/swagger-ui.html |
| admin-module | http://localhost:8082/swagger-ui.html |
| worker-module | http://localhost:8083/swagger-ui.html |

---

## 10. 환경 변수 설정

### 필수 설정값

| 변수 | 설명 | 예시 |
|------|------|------|
| `MYSQL_DATABASE` | DB명 | `consultation_db` |
| `DB_PASSWORD` | MySQL 비밀번호 | — |
| `MYSQL_PORT` | MySQL 포트 | `3307` |
| `REDIS_PORT` | Redis 포트 | `6379` |
| `KAFKA_BOOTSTRAP_SERVERS` | Kafka 주소 | `localhost:29092` |
| `app.auth.jwt.secret` | JWT 서명 키 (32자 이상) | — |
| `gemini.api.key` | Google Gemini API Key | — |
| `gemini.model` | Gemini 모델명 | `gemini-2.0-flash` |

### JWT 설정

| 변수 | 기본값 | 설명 |
|------|--------|------|
| `app.auth.jwt.access-token-exp-minutes` | `60` | Access Token 만료 시간(분) |
| `app.auth.jwt.refresh-token-exp-days` | `7` | Refresh Token 만료 시간(일) |

### 포트 구성 요약

| 서비스 | 내부 포트 | 외부 포트 |
|--------|-----------|-----------|
| MySQL | 3306 | 3307 |
| Redis | 6379 | 6379 |
| Zookeeper | 2181 | 2181 |
| Kafka | 9092 | 29092 |
| Kafka UI | 8080 | 28080 |
| Elasticsearch | 9200 | 9200 |
| Kibana | 5601 | 5601 |
| api-module | — | 8081 |
| admin-module | — | 8082 |
| worker-module | — | 8083 |
