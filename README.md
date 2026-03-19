<div align="center">

# 🎧 LG U+ 프리톡 (Free-Talk with Pre-Talk)
**AI 기반 통신사 고객 상담 업무 통합 지원 플랫폼**

![Java](https://img.shields.io/badge/Java_17-007396?style=for-the-badge&logo=java&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot_3.5-6DB33F?style=for-the-badge&logo=spring-boot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL_8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-DC382D?style=for-the-badge&logo=redis&logoColor=white)
![Apache Kafka](https://img.shields.io/badge/Apache_Kafka-231F20?style=for-the-badge&logo=apache-kafka&logoColor=white)
![Elasticsearch](https://img.shields.io/badge/Elasticsearch-005571?style=for-the-badge&logo=elasticsearch&logoColor=white)
![Google Gemini](https://img.shields.io/badge/Google_Gemini-8E75B2?style=for-the-badge&logo=google&logoColor=white)

<br/>

> *"상담사는 오직 고객과의 소통(Free-Talk)에만 집중하세요. 나머지는 AI가 알아서 준비(Pre-Talk)합니다."*

</div>

<br/>

## 📖 프로젝트 개요 (Introduction)

**'LG U+ 프리톡'** 은 통신사 고객 상담 현장에서 발생하는 반복적인 질의 응대, 복잡한 상담 내용 정리, 그리고 고객 이력 파악의 비효율성을 AI 기술로 혁신하는 마이크로서비스 백엔드 시스템입니다.

고객이 상담을 신청하기 전 FAQ 챗봇을 통해 자가 해결을 유도하고, 상담 배정 시 상담사에게 필수 컨텍스트를 즉시 제공합니다. 상담 종료 후에는 AI가 대화를 자동 요약하고 핵심 키워드를 추출해 기록 업무의 부담을 완전히 없앱니다.

### 🔥 우리가 해결하고자 한 문제들
1. 상담 내용을 수작업으로 요약해야 하는 **반복 업무 부담**
2. 대기 중인 고객 파악이 어려운 **비효율적인 큐 관리**
3. 흩어진 상담 이력으로 인한 **유사 사례 재탐색 비용**
4. 고객 개인정보의 **AI 전달 시 보안 리스크**

---

## ✨ 핵심 기능 (Key Features)

* 🚀 **상담사 업무 완전 자동화:** 상담 종료 시 `Google Gemini 2.0`이 대화 전문을 자동 요약 및 키워드 추출
* ⚡ **밀리초 단위 실시간 대기열:** Redis Sorted Set 기반 FIFO 큐 구현으로 정확한 대기 순서 및 빠른 매칭 보장
* 🛡️ **개인정보 철통 보안:** AI 서버로 데이터 전송 전 전화번호, 이메일, 주소 등 민감정보 마스킹 처리
* 📦 **데이터 유실 Zero:** Transactional Outbox Pattern을 적용하여 비즈니스 로직과 Kafka 이벤트 발행의 원자성 보장
* 🔍 **통합 스마트 검색:** Elasticsearch RAG 기반 하이브리드(벡터+키워드) 검색 및 FAQ 지식베이스 자동 생성

---

## 🏗 아키텍처 (Architecture)

마이크로서비스 아키텍처(MSA)를 지향하며, 각 모듈의 책임을 분리하고 Kafka를 통한 이벤트 기반 비동기 처리를 구현했습니다.

```text
┌──────────────────────────────────────────────────────────────────┐
│                        클라이언트 애플리케이션                        │
│              (상담사 UI / 슈퍼바이저 백오피스 / 고객 채널)                │
└──────────────┬───────────────────────┬───────────────────────────┘
               │                       │
       ┌───────▼────────┐     ┌────────▼────────┐
       │   api-module   │     │  admin-module   │
       │   Port: 8081   │     │   Port: 8082    │
       └───────┬────────┘     └────────┬────────┘
               │        ┌──────────────┘
    ┌──────────▼────────▼──────────────┐
    │           core-module            │
    │    (공유 도메인 / Entity / Repository)│
    └──────────┬────────┬──────────────┘
        ┌──────▼──┐  ┌──▼──────┐
        │  MySQL  │  │  Redis  │
        └──────┬──┘  └─────────┘
    ┌──────────▼──────────────────┐
    │       Outbox Events         │
    └──────────┬──────────────────┘
    ┌──────────▼──────────────────┐
    │    Apache Kafka (9092)      │ 
    └──────────┬──────────────────┘
    ┌──────────▼──────────────────┐
    │      worker-module          │ (비동기 AI 처리 & 마스킹)
    └──────────┬──────────────────┘
    ┌──────────▼──────────────────┐
    │ Google Gemini API & Elastic │
    └─────────────────────────────┘
```

---

## 🧑‍💻 팀원 및 역할 (Team & Roles)

| 분야 | 이름 | 담당 역할 및 주요 기여 내용 |
| :---: | :---: | :--- |
| **Backend** | **윤재영** | 프로젝트 전체 아키텍처 설계, OAuth 2.0 인증/인가, Redis 캐시 워밍, Kafka 이벤트 파이프라인 구축 |
| **Backend** | **박성준** | 상담 후처리 데이터 플로우 설계, 인프라 아키텍처 설계 및 구축 |
| **Backend** | **신우철** | 고객 성향 분석 로직 구현, 상담 데이터 생성 자동화 파이프라인 |
| **Backend** | **송유원** | 상담 내용 임베딩 및 Elasticsearch 연동, FAQ 자동 생성, RAG 검색 시스템 구현 |
| **Backend** | **허성범** | 동시성 제어, 상담 CRUD 핵심 비즈니스 로직, 데이터 검증 및 메인 API 개발 |
| **Frontend** | **최낙운** | 프론트엔드 아키텍처 설계 및 사용자 인터랙션(UX/UI) 처리 |
| **Frontend** | **유덕현** | Vite-TS 환경 구축, Google OAuth 2.0 연동, 핵심 API 클라이언트 통합 연동 |

---

## 🛠 기술 스택 (Tech Stack)

### Backend & AI
* **Language/Framework:** Java 17, Spring Boot 3.5.10
* **Data/ORM:** Spring Data JPA, Flyway
* **Security:** Spring Security, OAuth2 Client, JJWT, Jasypt
* **AI:** Google Gemini API (gemini-2.0-flash)

### Infrastructure & Data
* **Database & Cache:** MySQL 8.0, Redis 7.x
* **Message Broker:** Apache Kafka 7.6.0
* **Search Engine:** Elasticsearch 8.18.0, Kibana 8.18.0
* **DevOps:** Docker, Docker Compose, AWS SSM Parameter Store

---

## 🚀 시작하기 (Getting Started)

### 1. 인프라 실행 (Docker Compose)
프로젝트 구동에 필요한 데이터베이스, 캐시, 메시지 큐 등을 도커로 실행합니다.
```bash
$docker-compose -f docker-compose.infra.yml up -d$ docker-compose -f docker-compose.infra.yml ps
```

### 2. 환경 변수 설정
각 모듈의 `src/main/resources/` 경로에 있는 `.example` 파일을 복사하여 `application-local.yml`을 생성합니다.
* **필수 설정:** `DB_PASSWORD`, `app.auth.jwt.secret`(32자 이상), `gemini.api.key`

### 3. 애플리케이션 실행
터미널에서 Gradle Wrapper를 사용하거나 IDE를 통해 각 모듈을 실행합니다.
```bash
# API 모듈 실행 (Port: 8081)
$ ./gradlew :api-module:bootRun

# Admin 모듈 실행 (Port: 8082)
$ ./gradlew :admin-module:bootRun

# Worker 모듈 실행 (Port: 8083)
$ ./gradlew :worker-module:bootRun
```

---
**API 명세서 (Swagger UI)**
> 서버 실행 후 `http://localhost:[포트번호]/swagger-ui.html` 에서 전체 API 명세를 확인하고 테스트할 수 있습니다.
