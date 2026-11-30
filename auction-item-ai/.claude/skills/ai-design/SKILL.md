---
name: ai-design
description: 유스케이스를 분석하여 DDD 기반의 구성 요소를 식별하고, 명시된 패키지 및 구현 규칙에 따라 호출 관계를 정의한다.
---

## 핵심 원칙
1. **패키지 구조**: BC(Bounded Context) 하위에 다음 패키지를 강제합니다.
   - `exception`, `command`, `query`, `aggregate`, `event`, `store`, `store.jpa`, `service`, `stream(event handler)`, `endpoint`
2. **Naming Convention**:
   - Endpoint: `{Aggregate}Endpoint` (기본 URL: `/{aggregate}`)
   - Store: `{Aggregate}Store`
   - JPA: `{Aggregate}Jpo`, `{Aggregate}Repository`
   - Advice: `{Aggregate}Advice` (에러 핸들러: `handle{Exception}`)
   - Stream: `{SourceBC}Stream{TargetAggregate}Handler`

## 패키지별 설계 가이드
- 패키지별로 클래스 명세를 작성한다.
   - 클래스의 FQCN을 정의한다.
   - 상속 클래스, 구현 인터페이스, 어노테이션을 정의한다.
   - 클래스의 모든 속성을 선언한다.
   - 클래스의 모든 메소드의 흐름을 작성한다.
- 메소드의 파라미터가 `AbstractedCommand`, `AbstractedQuery`, `AbstractedEvent`를 상속하면 `command`, `query`, `event`로 명명한다.
### exception
- `Exception` 접미어가 없으면 적용한다.
### command
- `Command` 접미어 사용을 금지한다.
- Lombok 어노테이션(@Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor)을 사용한다.
- `AbstractedCommand`를 상속하고 `Validatable`을 구현한다.
### query
- `Query` 접두어 사용은 허용하고 접미어 사용은 금지한다.
- Lombok 어노테이션(@Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor)을 사용한다.
- `AbstractedQuery`를 상속하고 `Validatable`을 구현한다.
### aggregate
- Lombok 어노테이션(@Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor)을 사용한다.
- `Create`나 `Register`로 시작하는 커맨드가 있으면 해당 커맨드를 파라미터로 받는 생성자를 선언한다.
- 메소드는 CQS(Command Query Separation) 패턴을 준수한다.
- Value Object, Enumeration을 포함한다.
### event
- `Event` 접미어 사용을 금지한다.
- Lombok 어노테이션(@Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor)을 사용한다.
- `AbstractedEvent`를 상속한다.
### store.jpa
- Lombok 어노테이션(@Getter, @Setter, @NoArgsConstructor, @AllArgsConstructor)을 사용한다.
- `aggregate명 + Jpo`로 명명한다.
   - aggregate의 식별자를 @Id로 사용
- Jpo는 애그리거트를 파라미터로 받는 생성자를 선언한다.
   - enum은 String 타입으로 선언하고 name(), 반대는 valueOf()로 변환
   - 값 객체는 String 타입으로 JsonUtil.toJson(), 반대는 fromJson()/fromJsonList로 변환
- Jpo는 `to + aggregate명` 메소드로 애그리거트를 반환한다.
   - 애그리거트 생성시 전체 필드 생성자 사용
- JpaRepository를 상속한 `aggregate명 + Repository`를 선언한다.
   - `existsBy + 식별자명` 메소드 생성
   - `findById` 대신 `queryBy식별자명` 메소드 생성
   - `deleteById` 대신 `deleteBy식별자명` 메소드 생성
   - 나머지 조회 메소드는 find 대신 query 접두어 사용
### store
- `aggregate명 + Store`로 명명한 인터페이스가 아닌 클래스를 생성한다.
- aggregate를 파라미터로 받는 `create(aggregate)`, `update(aggregate)` 메소드를 생성한다.
- `query(aggregate 식별자)`, `exists(aggregate 식별자)`, `delete(aggregate 식별자)` 메소드를 생성한다.
- 모든 메소드 바디에 대한 흐름을 정의한다.
### service
- 메소드는 커맨드, 쿼리 클래스명과 일치시키되 camelcase를 적용한다.
- 파리미터는 커맨드/쿼리 클래스만 사용한다.
- 커맨드, 쿼리가 제공하는 `validate()`는 상위 레이어에서 호출했으므로 다시 호출을 금지한다.
- 기본 플로우는 `aggregate 조회 → 커맨드를 aggregate 메소드 파라미터로 전달 → 상태가 변한 aggregate 저장 → (이벤트 발행)`이다.
- store를 사용할 때는 커맨드/쿼리의 속성을 파라미터로 풀어서 전달한다.
- 모든 메소드 바디에 대한 흐름을 정의한다.
### endpoint
- @RestController이지만 `aggregate명 + Endpoint`로 명명한다.
- HTTP URL은 `/{aggregate명}` 또는 `/{aggregate명}/{aggregate식별자}`만 가진다.
- HTTP Method는 POST(생성), GET(조회), PATCH(부분), DELETE(삭제)만 사용한다.
   - `Create`로 시작하는 커맨드 → POST
   - `Query`로 시작하는 쿼리 → GET
   - `Delete`로 시작하는 커맨드 → DELETE
   - 그 외 커맨드 → PATCH
- 예외가 있으면 @RestControllerAdvice 어노테이션이 붙은 `{aggregate명}Advice`를 추가한다.
   - 반환값은 `ResponseEntity`로 포장한다.
### stream
- `이벤트의<BoundedContext>명 + Stream + 이벤트를소비하는aggregate명 + Handler`로 명명한다.
- `이벤트 → 커맨드로 변환 → 서비스`에 위임
- 메소드명은 `on`이고 @EventListener 선언

## 출력 결과물 (design.md)
   - 위 가이드를 적용한 트리 형식으로 패키지와 하위 소스 파일명을 정리
   - 패키지별로 구분하고 구현에 사용할 클래스의 상세 명세
      - `Endpoint`, `Advice`도 상세 명세 작성
      - 메소드별로 구분
      - 매소드 주석