# SSE Project - Real-time Dashboard

MSA 환경에서 Server-Sent Events(SSE)를 활용한 실시간 대시보드 시스템

## 🏗️ 프로젝트 구조

```
sse-project/
├── backend/
│   ├── common/                   # 공통 라이브러리
│   ├── gateway-service/          # API Gateway (Port: 8080)
│   └── dashboard-service/        # SSE Provider (Port: 8081)
├── frontend/
│   └── dashboard-ui/             # React Dashboard (Port: 3000)
├── docker/
│   └── docker-compose.yml        # 서비스 통합 실행
└── docs/                         # 문서
```

## 🚀 빠른 시작

### 사전 요구사항

- Java 17+
- Node.js 16+
- Redis (Docker 권장)

### 1. Redis 실행

```bash
docker run -d -p 6379:6379 redis:7-alpine
```

### 2. 백엔드 서비스 실행

```bash
# Gateway Service (8080)
./gradlew :backend:gateway-service:bootRun

# Dashboard Service (8081) - 별도 터미널
./gradlew :backend:dashboard-service:bootRun
```

### 3. 프론트엔드 실행

```bash
cd frontend/dashboard-ui
npm install
npm start
```

### 4. 접속

브라우저에서 `http://localhost:3000` 접속

### Docker로 전체 환경 실행

```bash
# 전체 서비스 빌드 및 실행
docker-compose -f docker/docker-compose.yml up -d

# 종료
docker-compose -f docker/docker-compose.yml down
```

## 📋 주요 기능

- **실시간 데이터 스트리밍**: SSE를 통한 실시간 대시보드 업데이트
- **MSA 아키텍처**: Gateway + Dashboard Service 분리
- **Redis Pub/Sub**: 메시지 브로커 기반 이벤트 브로드캐스트
- **자동 재연결**: 네트워크 끊김 시 자동 재연결
- **실시간 차트**: Recharts 기반 3종 차트 (시스템 메트릭, 사용자 활동, 비즈니스 메트릭)

## 🔧 기술 스택

### Backend
- **Spring Boot 3.2.0**
- **Spring Cloud Gateway 2023.0.0** - WebFlux 기반 API Gateway
- **Spring Data Redis** - Pub/Sub 메시지 브로커
- **SSE (Server-Sent Events)** - 실시간 단방향 스트리밍
- **Lombok** - 보일러플레이트 코드 감소
- **Jackson** - JSON 직렬화/역직렬화

### Frontend
- **React 19** + **TypeScript 4.9**
- **Recharts 2.8** - 실시간 차트 라이브러리
- **EventSource API** - SSE 클라이언트
- **Custom Hooks** - useSSE hook

### Infrastructure
- **Redis 7** - 메시지 브로커
- **Docker & Docker Compose**
- **Gradle Multi-Module**

## 📡 API 엔드포인트

### Gateway Service (8080)
- `GET /api/dashboard/stream/{clientId}` - SSE 연결 (Dashboard Service로 라우팅)
- `POST /api/dashboard/broadcast` - 전체 브로드캐스트

### Dashboard Service (8081)
- `GET /api/dashboard/stream/{clientId}` - SSE 스트림 연결
- `GET /api/dashboard/clients/count` - 현재 연결된 클라이언트 수
- `POST /api/dashboard/broadcast` - 수동 브로드캐스트

## 🔄 데이터 플로우

```
┌─────────────────┐
│ React Frontend  │
│ (Port: 3000)    │
└────────┬────────┘
         │ EventSource
         │ http://localhost:8080/api/dashboard/stream/{clientId}
         ↓
┌─────────────────┐
│ Gateway Service │ ← CORS 처리
│ (Port: 8080)    │ ← 라우팅
└────────┬────────┘
         │ Proxy
         ↓
┌─────────────────────┐      ┌──────────┐
│ Dashboard Service   │ ←──→ │  Redis   │
│ (Port: 8081)        │      │  Pub/Sub │
├─────────────────────┤      └──────────┘
│ DashboardScheduler  │ ──→ MessagePublisher ──→ Redis (dashboard-events)
│  - System Metrics   │                              ↓
│  - User Activity    │                      MessageSubscriber
│  - Business Metrics │                              ↓
└─────────────────────┘                         SseService
                                                     ↓
                                          SSE Broadcast to All Clients
```

### 주요 컴포넌트

1. **DashboardDataScheduler** - 주기적 데이터 생성
   - System Metrics: 5초마다 (CPU, 메모리, 디스크, 네트워크)
   - User Activity: 3초마다 (활성 사용자, 신규 가입, 페이지뷰)
   - Business Metrics: 10초마다 (매출, 주문, 전환율)

2. **MessagePublisher** - Redis로 이벤트 발행

3. **MessageSubscriber** - Redis 이벤트 구독 및 SSE 브로드캐스트

4. **SseService** - SSE Emitter 관리 및 브로드캐스트

5. **Gateway CorsGlobalConfiguration** - CORS 정책 설정

## 🎨 프론트엔드 구조

```
frontend/dashboard-ui/src/
├── components/
│   ├── Dashboard.tsx              # 메인 대시보드 컨테이너
│   ├── ConnectionStatus.tsx       # 연결 상태 표시
│   └── charts/
│       ├── SystemMetricsChart.tsx    # LineChart
│       ├── UserActivityChart.tsx     # AreaChart
│       └── BusinessMetricsChart.tsx  # ComposedChart (Bar + Line)
├── hooks/
│   └── useSSE.ts                  # SSE 연결 커스텀 훅
└── types/
    └── dashboard.ts               # TypeScript 타입 정의
```

## 📦 빌드 스크립트

```bash
# 백엔드 빌드
./gradlew build

# 개별 서비스 빌드
./gradlew :backend:gateway-service:build
./gradlew :backend:dashboard-service:build

# 프론트엔드 빌드
cd frontend/dashboard-ui
npm run build

# 전체 Docker 빌드
docker-compose -f docker/docker-compose.yml build
```

## 🛠️ 개발 환경 설정

### IntelliJ IDEA

1. `File > Open` → 프로젝트 루트 디렉토리 선택
2. Gradle 프로젝트로 자동 인식
3. `backend` 모듈들 자동 로드
4. `frontend/dashboard-ui`는 별도 터미널에서 실행

### VS Code

1. Extensions 설치:
   - Spring Boot Extension Pack
   - ESLint
   - Prettier

2. 백엔드는 터미널에서 Gradle 명령어로 실행
3. 프론트엔드는 `npm start`

## 🔍 주요 기술 구현

### 1. SSE 연결 관리
- `SseEmitter` 사용 (타임아웃: Long.MAX_VALUE)
- 클라이언트별 고유 ID 기반 관리
- 자동 재연결 (3초 간격)

### 2. Redis Pub/Sub
- StringRedisSerializer 사용 (타입 메타데이터 제외)
- `dashboard-events` 채널
- JSON 직렬화/역직렬화

### 3. CORS 처리
- Gateway에서 중앙 집중식 CORS 처리
- `setAllowedOriginPatterns("*")` - 모든 origin 허용
- Credentials 지원

### 4. Lombok 활용
- `@RequiredArgsConstructor` - 생성자 주입
- `final` 필드 - 불변성 보장

## 🐛 트러블슈팅

### 1. CORS 에러
- Gateway와 Dashboard Service 모두 CORS 설정 시 충돌 발생
- **해결**: Dashboard Service의 `@CrossOrigin` 제거, Gateway에서만 처리

### 2. EventSource 연결 실패
- 상대 경로 사용 시 React proxy가 제대로 작동하지 않음
- **해결**: 절대 경로 사용 (`http://localhost:8080/api/dashboard/stream/{clientId}`)

### 3. Redis 메시지 이중 직렬화
- `GenericJackson2JsonRedisSerializer` 사용 시 `@class` 메타데이터 추가
- **해결**: `StringRedisSerializer` 사용 및 수동 JSON 변환

### 4. Gateway WebFlux 충돌
- `common` 모듈의 `spring-boot-starter-web` 의존성이 Gateway와 충돌
- **해결**: Gateway에서 `spring-boot-starter-web` exclude 설정

## 📚 향후 개발 계획

- [ ] 인증/인가 (JWT)
- [ ] 데이터 영속화 (시계열 DB)
- [ ] 알림 기능 (임계값 기반)
- [ ] 멀티 인스턴스 스케일링
- [ ] 모니터링 (Actuator + Prometheus)
- [ ] 에러 핸들링 강화
- [ ] 테스트 코드 작성

## 📄 라이선스

MIT License
