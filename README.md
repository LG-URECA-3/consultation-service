# 상담 업무 지원 서비스

---

## 모듈 구성


| 모듈              | Port | 설명                                                                                                                                                            |
| --------------- | ---- | ------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `core-module`   | 8080 | **공통 도메인/비즈니스 핵심** — Entity, Repository, Domain Service(상담 시작/종료/확정), DTO(공통), Flyway migration, 공통 예외/응답 포맷, 유틸(마스킹, 암호화 컨버터), 공통 config(시간/직렬화)             |
| `api-module`    | 8081 | **상담 서비스 API** — 고객/상담/메시지 저장 API, Kafka Producer(상담 완료 이벤트 발행 등), Redis 캐시워밍(Queue 등록, profile preload, TTL), 상담 시작 화면용 조회 API, JWT/Security(구글 로그인 포함 시 여기) |
| `admin-module`  | 8082 | **백오피스/검색 조회 API** — 상담 이력 게시판용 조회 API, Elasticsearch 하이브리드 검색 API 연동, 필터/정렬/권한(슈퍼바이저/관리자), 통계성 API(최근 7일, top issue 등)                                       |
| `worker-module` | 8083 | **비동기 후처리 (Kafka consumer)** — `consultation.completed` 컨슘, 요약 생성/키워드/성향 분석 트리거, Outbox publisher(커밋 이후 발행 보장), 인덱싱 상태 업데이트(search_documents, embeddings)     |


---

## Swagger (API 문서)

프로젝트는 Springdoc OpenAPI를 사용합니다. 각 모듈 실행 후 아래 링크에서 API 문서를 확인할 수 있습니다.


| 모듈            | Swagger UI                                                                     |
| ------------- | ------------------------------------------------------------------------------ |
| api-module    | [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html) |
| admin-module  | [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html) |
| worker-module | [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html) |

---

## 실행 방법

각 모듈별 `application-local.yml` 설정이 필요합니다. 아래 `application-local.yml.example` 파일을 복사해 `application-local.yml`로 저장한 뒤 로컬 환경에 맞게 정보를 수정하세요.

- `core-module/src/main/resources/application-local.yml.example`
- `api-module/src/main/resources/application-local.yml.example`
- `admin-module/src/main/resources/application-local.yml.example`
- `worker-module/src/main/resources/application-local.yml.example`
