### Gate 프로젝트 패키지 구조 및 정의

`gate` 프로젝트는 시스템의 진입점으로서 인증(Authentication), 인가(Authorization), 그리고 회원 가입 전 단계인 예비 사용자(Preliminary User) 관리를 담당합니다. DDD(Domain-Driven Design) 아키텍처 패턴을 기반으로 설계되었습니다.

#### 1. 기본 구조 (`io.auction`)
- `GateApp.java`: Spring Boot 애플리케이션의 메인 진입점입니다.

#### 2. 설정 (`io.auction.configuration`)
애플리케이션 전반에 필요한 인프라 및 보안 설정을 포함합니다.
- `redis`: Redis 연동을 위한 설정을 담당합니다. (`RedisConfiguration`)
- `security.jwt`: JWT 기반의 보안 설정을 담당합니다.
    - `token`: JWT 토큰 생성 및 검증 로직을 포함합니다. (`TokenProvider`, `Token`)
    - `SecurityConfiguration`: Spring Security 필터 체인, 로그인/로그아웃 처리, 권한 검사 등을 설정합니다.
    - `AuthenticateProvider`: 사용자 자격 증명을 검증하는 커스텀 Provider입니다.
    - `TokenAuthenticationFilter`, `TokenExceptionFilter`: JWT 인증을 처리하는 필터입니다.
    - `EndpointAuthorizeAspect`: `@EndpointAuthorize` 어노테이션을 처리하는 AOP 클래스입니다.

#### 3. 여권/인증 도메인 (`io.auction.passport`)
사용자의 인증 정보(Passport)를 관리하고 로그인/로그아웃 처리를 담당하는 핵심 도메인입니다.
- `aggregate`: 인증 정보의 핵심 엔티티인 `Passport` 클래스를 포함합니다.
- `service`: 
    - `PassportService`: 비밀번호 변경, 계정 삭제 등 계정 관리 비즈니스 로직을 처리합니다.
    - `AuthenticationService`: 로그인(`signIn`), 로그아웃(`signOut`)과 같은 인증 처리를 담당합니다.
- `endpoint`: 외부 HTTP 요청을 받는 REST 컨트롤러를 포함합니다. (`PassportEndpoint`)
- `command`: 상태 변경을 위한 명령 객체들을 정의합니다. (`SignIn`, `SignOut`, `ChangePassword`, `CreatePassport` 등)
- `event`: 도메인 내에서 발생하는 사건들을 정의합니다. (`SignedIn`, `SignedOut`, `PassportCreated` 등)
- `store`: 데이터 영속성을 위한 인터페이스 및 구현체를 포함합니다. 
    - `jpa`: Spring Data JPA를 사용한 구현체(`PassportJpo`, `PassportRepository`)를 포함합니다.
- `stream`: 외부 시스템(예: User 서비스)으로부터 오는 이벤트를 구독하여 처리하는 핸들러를 포함합니다. (`UserStreamPassportHandler`)

#### 4. 예비 사용자 도메인 (`io.auction.preliminary`)
회원 가입을 시도하는 사용자의 이메일 인증 및 가입 승인 대기 상태를 관리합니다.
- `aggregate`: 예비 사용자 정보(`Preliminary`)와 인증 인증코드(`Secret`) 등의 핵심 엔티티를 포함합니다.
- `service`: 예비 사용자 등록, 이메일 확인, 인증코드 재발송 등의 비즈니스 로직을 처리합니다. (`PreliminaryService`)
- `endpoint`: 예비 사용자 관련 HTTP API를 제공합니다. (`PreliminaryEndpoint`)
- `command`: 예비 사용자 관련 명령 객체들을 정의합니다. (`CreatePreliminary`, `VerifyPreliminary`, `ExpireSecret` 등)
- `query`: 데이터 조회를 위한 요청 객체들을 정의합니다. (`QueryPreliminaries`)
- `event`: 예비 사용자 처리 중 발생하는 사건들을 정의합니다. (`PreliminaryCreated`, `PreliminaryVerified`, `SecretExpired` 등)
- `store`: 예비 사용자 정보의 영속성 처리를 담당합니다. (`PreliminaryStore`, `PreliminaryJpo`)
- `stream`: 
    - `PreliminaryStreamSelfHandler`: 내부 이벤트(예: 인증코드 만료)를 처리하거나 예약된 작업을 관리합니다.
    - `UserStreamPreliminaryHandler`: 사용자 탈퇴 등 외부 이벤트에 반응하여 예비 사용자 정보를 정리합니다.
- `web`: 공통 예외 처리 로직을 포함합니다. (`PreliminaryExceptionAdvice`)

#### 5. 사용자 이벤트 (`io.auction.user.event`)
- 타 도메인(User 서비스)에서 발생하는 이벤트를 수신하기 위한 DTO를 정의합니다. (`UserLeaved`)

---

#### 6. 패키지 구조 트리
```text
gate/src/main/java/io/auction
├── GateApp.java (진입점)
├── configuration
│   ├── redis (Redis 설정)
│   └── security
│       └── jwt (JWT 보안 설정)
│           └── token (JWT 토큰 관리)
├── passport (여권/인증 도메인)
│   ├── aggregate (도메인 모델)
│   ├── command (명령 객체)
│   ├── endpoint (API 컨트롤러)
│   ├── event (도메인 이벤트)
│   ├── exception (예외 처리)
│   ├── service (비즈니스 로직)
│   ├── store (영속성 인터페이스)
│   │   └── jpa (JPA 구현체)
│   └── stream (외부 이벤트 핸들러)
├── preliminary (예비 사용자 도메인)
│   ├── aggregate (도메인 모델)
│   ├── command (명령 객체)
│   ├── endpoint (API 컨트롤러)
│   ├── event (도메인 이벤트)
│   ├── exception (예외 처리)
│   ├── query (조회 객체)
│   ├── service (비즈니스 로직)
│   ├── store (영속성 인터페이스)
│   │   └── jpa (JPA 구현체)
│   ├── stream (이벤트 핸들러)
│   └── web (Web 예외 처리)
└── user
    └── event (외부 도메인 이벤트 DTO)
```
