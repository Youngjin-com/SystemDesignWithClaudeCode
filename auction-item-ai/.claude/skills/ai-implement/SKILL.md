---
name: ai-implement
description: 설계를 기반으로 코드를 생성한다.
version: 0.0.1
---

## 핵심 원칙
### 공통원칙
1. **타입 참조**: 설계서(design.md)에 FQCN으로 작성했어도 `import` 구문을 우선 사용한다.
2. **스프링 빈 주입**: 스프링 빈은 생성자 주입 방식을 사용한다.

### endpoint
1. **@RequestHeader 파라미터 금지**: headers="..."로 이미 매핑된 헤더는 Spring이 검증하므로 @RequestHeader 파라미터로 중복 선언하지 않는다.
2. **@PathVariable 명시적 사용**: 경로 변수는 **항상** `@PathVariable(value="변수명")` 형태로 명시적으로 선언한다.
3. **@Mapping 어노테이션 작성 규칙**:
   - `value` 엘리먼트에 커맨드명을 포함하지 않는다.
   - HTTP Method는 POST(생성), GET(조회), PATCH(부분), DELETE(삭제)만 사용한다.
   - `Create`로 시작하는 커맨드 → `@PostMapping(headers="command={커맨드SimpleName}")`
   - `Query`로 시작하는 쿼리 → `@GetMapping(headers="query={쿼리SimpleName}")`
   - `Delete`로 시작하는 커맨드 → `@DeleteMapping(headers="command={커맨드SimpleName}")`
   - 그 외 커맨드 → `@PatchMapping(headers="command={커맨드SimpleName}")`
4. **파라미터 처리**:
   - Query: `@PathVariable` 우선, 나머지는 `@RequestParam`으로 받아 쿼리 인스턴스 생성
   - Query 인스턴스: 생성자 우선, 나머지는 setter 사용
   - Command: `@RequestBody` 받고 aggregate 식별자는 `@PathVariable`으로 받아 setter 할당
   - Command가 식별자만 가지면 `@RequestBody`로 받지 않고 메소드에서 생성자 파라미터로 전달
5. **검증**: 커맨드/쿼리 클래스에 `validate`가 있으면 호출한 후 service 클래스에 위임한다.
6. **반환값**: `Endpoint`는 반환 시 `ResponseEntity` 포장을 금지한다.
7. **Advice**:
   - 응답 바디를 LinkedHashMap<String, Object> 타입으로 래핑한다.
   - 응답 바디는 다음 속성을 포함한다.
      - timestamp: 현재시간
      - status: HTTP 응답 코드 - HttpStatus 타입의 value() 사용
      - error: 예외 클래스의 getSimpleName()
      - message: 예외 클래스의 getMessage()
      - path: 요청한 WebRequest.getContextPath()
      - control: 빈문자열

### service
1. **@Service 어노테이션 적용**: `Service`로 끝나는 클래스에 `@Service` 어노테이션을 선언한다.

### store
1. **@Repository 어노테이션 적용**: `Store`로 끝나는 클래스에 `@Repository` 어노테이션을 선언한다.

### store.jpa
1. **@Column 어노테이션 적용**: name, length, comment를 작성한다.

### stream
1. **@Component 어노테이션 적용**: `Handler`로 끝나는 클래스에 `@Component` 어노테이션을 선언한다.