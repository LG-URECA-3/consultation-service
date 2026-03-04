# ARM64 기반 t4g 인스턴스를 위해 멀티 아키텍처를 지원하는 이미지 사용
FROM eclipse-temurin:17-jdk-alpine

# 컨테이너 내부의 작업 디렉토리를 설정
WORKDIR /app

# 루트에서 빌드했으므로, admin-module 내부의 build/libs에 생성된 jar 파일을 복사
COPY worker-module/build/libs/worker.jar app.jar

# 애플리케이션 실행 포트
EXPOSE 8083

# 컨테이너 실행 명령어
ENTRYPOINT ["java", "-jar", "app.jar"]