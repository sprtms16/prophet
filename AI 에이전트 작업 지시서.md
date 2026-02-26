# **Real Estate News Discord Bot \- Project Blueprint (Enterprise Edition v2.5)**

## **1\. Project Overview**

* **Description:** 특정 아파트 뉴스를 수집/분석하여 디스코드 채널로 전송하는 엔터프라이즈급 봇 시스템.  
* **Core Functions:** 1\. **수집/분석:** 네이버 뉴스 API 및 구글 RSS(ROME) 연동, LLM(Gemini) 기반 호재/악재 판별, 장애 시 키워드 Fallback.  
  2\. **사용자 인터페이스:** Discord Slash Command, React 기반 웹 대시보드(OAuth2), 버튼 기반 페이징(Pagination).  
  3\. **인프라:** MariaDB Primary-Replica, Redis(캐시/세션/쿨타임), Nginx 무중단 배포(Blue-Green).  
  4\. **운영:** Prometheus/Grafana 모니터링, Loki/Promtail 로그 분석, Rclone 기반 Google Drive 7일 순환 백업.

## **2\. Tech Stack & Library Versions**

* **Backend:** Kotlin 1.9, Spring Boot 3.2, Spring Data JPA, Spring Security (OAuth2 Client), Spring Session Redis.  
* **Frontend:** React 18, Vite, TypeScript, Tailwind CSS, Zustand, Axios.  
* **Discord:** JDA 5.0.0-beta.20.  
* **Data Processing:** Jsoup 1.17.2 (Crawling), ROME 2.1.0 (RSS), JFreeChart 1.5.4 (Visual).  
* **Infra:** Docker, MariaDB 10.11, Redis 7-alpine, Nginx, Prometheus, Loki, Promtail, Rclone.

## **3\. Directory Structure**

/  
├── .github/workflows/deploy.yml  
├── backend/  
│   ├── build.gradle.kts  
│   ├── src/main/kotlin/com/example/realestatebot/  
│   │   ├── config/  
│   │   │   ├── DiscordBotConfig.kt, SecurityConfig.kt, DataSourceConfig.kt, RedisConfig.kt, CacheConfig.kt  
│   │   ├── controller/  
│   │   │   ├── ApiDashboardController.kt, PublicStatusController.kt, StatisticsController.kt  
│   │   ├── domain/  
│   │   │   ├── entity/ (ApartmentSubscription, BlacklistedUser)  
│   │   │   ├── repository/ (ApartmentSubscriptionRepository, BlacklistedUserRepository)  
│   │   │   └── dto/ (UnifiedNewsDto, LlmAnalysisResult)  
│   │   ├── external/  
│   │   │   ├── news/ (NewsFetcher, NaverNewsFetcher, GoogleNewsFetcher)  
│   │   │   └── llm/ (LlmAnalysisService)  
│   │   ├── service/  
│   │   │   ├── NewsAggregationService.kt, NewsProcessingFacade.kt, BlacklistService.kt, ChartGenerationService.kt  
│   │   ├── discord/  
│   │   │   ├── listener/ (DiscordSubscriptionListener, ManualSearchListener, GuildJoinListener, ButtonInteractionListener, CacheCommandListener)  
│   │   │   ├── embed/ (NewsEmbedBuilder)  
│   │   │   ├── alert/ (DiscordAlertService)  
│   │   │   └── utils/ (RedisCooldownManager, EmbedPaginator, DndTimeChecker)  
│   │   └── scheduler/ (DailyNewsScheduler, BlacklistCleanupScheduler)  
│   └── src/main/resources/ (application.yml, logback-spring.xml, db/migration/V1,V2,V3)  
├── frontend/ (React \+ Vite \+ Tailwind)  
├── infra/  
│   ├── nginx/ (default.conf)  
│   ├── prometheus/ (prometheus.yml)  
│   ├── loki/ (loki-config.yml, promtail-config.yml)  
│   ├── grafana/ (provisioning/)  
│   └── scripts/ (deploy.sh, db-backup.sh)  
└── docker-compose.yml

## **4\. Key Implementation Directives**

### **4.1. Core Logic & Resilience**

* **NewsProcessingFacade:** 모든 뉴스 수집/분석/전송의 허브. 결과가 0건일 경우 유저에게 명시적인 텍스트 알림을 보낼 것.  
* **Gemini API 연동 및 최적화:** `systemInstruction`을 별도 필드로 설정하여 프롬프트 주입을 방지하고, `responseMimeType: application/json` 설정으로 JSON 응답 형식을 강제할 것. 할당량 제한(Rate Limit)을 대비하여 지수 백오프(Exponential Backoff) 기반의 재시도 로직을 필수로 구현할 것. 환경 변수로는 `GEMINI_API_KEY`를 사용.  
* **LLM Fallback:** Gemini API 장애(Timeout, 재시도 횟수 초과 등) 발생 시 Catch 블록에서 fallbackAnalysis 호출. 미리 정의된 호재(상승, 통과)/악재(하락, 지연) 키워드 빈도수를 계산하여 결과 반환.  
* **DND (Do Not Disturb):** 사용자가 설정한 DND 시간대(기본 23\~07)에 전송되는 알림은 JDA의 setSuppressNotifications(true)를 사용하여 무음으로 전송.

### **4.2. Database & Cache**

* **Read-Replica:** @Transactional(readOnly \= true)는 Replica DB로, 나머지는 Primary DB로 라우팅되도록 AbstractRoutingDataSource 구현.  
* **Statistics Caching:** 주간 TOP 5 통계 데이터는 Redis에 1시간 동안 캐싱(@Cacheable). 관리자 명령어 /캐시초기화로 강제 삭제 가능하게 구현.  
* **Blacklist:** expiresAt 필드를 가진 기간제 정지 시스템. 모든 리스너 진입점(Interceptor 역할)에서 검증.

### **4.3. Discord UX & Security**

* **Button Security:** 페이징 버튼의 customId에 실행 유저 ID를 포함(prev\_12345). ButtonInteractionListener에서 클릭 유저와 ID가 다를 경우 setEphemeral(true)로 경고 메시지 출력.  
* **Admin Command:** /캐시초기화 등 민감 명령어는 DefaultMemberPermissions.enabledFor(Permission.ADMINISTRATOR) 적용.  
* **Embed Limits:** 본문은 1,000자로 take(1000) 절삭 처리. JFreeChart로 생성된 요약 차트는 attachment://chart.png로 첨부.

### **4.4. DevOps & Monitoring**

* **Blue-Green Deployment:** deploy.sh에서 8081(Actuator) 포트를 Polling하여 200 OK 확인 후 Nginx 스위칭. 실패 시 관리자 Discord Webhook 발송.  
* **Actuator Isolation:** management.server.port=8081 설정으로 외부(8080) 노출 차단.  
* **Log Analysis:** Promtail에서 정규식 ^/?(bot-app-blue|bot-app-green)$으로 백엔드 로그만 수집하여 Loki로 전송.  
* **S3/GDrive Backup:** db-backup.sh에서 rclone.conf를 동적 생성(Secrets 활용)하여 구글 드라이브에 업로드 후 7일 경과 데이터 자동 삭제.

## **5\. Required Dependencies (backend/build.gradle.kts)**

dependencies {  
    implementation("org.springframework.boot:spring-boot-starter-data-jpa")  
    implementation("org.springframework.boot:spring-boot-starter-web")  
    implementation("org.springframework.boot:spring-boot-starter-security")  
    implementation("org.springframework.boot:spring-boot-starter-oauth2-client")  
    implementation("org.springframework.boot:spring-boot-starter-data-redis")  
    implementation("org.springframework.boot:spring-boot-starter-actuator")  
    implementation("org.springframework.boot:spring-boot-starter-cache")  
    implementation("org.springframework.session:spring-session-data-redis")  
    implementation("io.micrometer:micrometer-registry-prometheus")  
    implementation("net.logstash.logback:logstash-logback-encoder:7.4")  
    implementation("org.flywaydb:flyway-core")  
    implementation("org.flywaydb:flyway-mysql")  
    implementation("net.dv8tion:JDA:5.0.0-beta.20")  
    implementation("org.jsoup:jsoup:1.17.2")  
    implementation("com.rometools:rome:2.1.0")  
    implementation("org.jfree:jfreechart:1.5.4")  
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-core")  
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-reactor")  
    runtimeOnly("org.mariadb.jdbc:mariadb-java-client")  
}

## **6\. Docker & Nginx Config**

* **Nginx SPA Support:** location / { try\_files $uri $uri/ /index.html; } 필수.  
* **Backup Container:** Rclone 기반 컨테이너 구성 및 환경변수 주입.

## **7\. Execution Order for Agent**

1. **Infra First:** Docker Compose, Nginx, Prometheus, Loki 설정을 먼저 생성하십시오.  
2. **Backend Base:** Flyway V1\~V3 스키마와 Entity, DB Routing 설정을 생성하십시오.  
3. **Core Logic:** Fetchers, Facade, LLM Service(Fallback 포함)를 구현하십시오.  
4. **Discord Layer:** JDA 리스너(보안/권한 처리 포함)와 Embed/Paginator를 구현하십시오.  
5. **Frontend Layer:** React Vite 프로젝트와 Tailwind 다크 테마 UI를 구축하십시오.  
6. **Automation:** GitHub Actions deploy.yml과 deploy.sh 및 db-backup.sh를 생성하십시오.