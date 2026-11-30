# Item 설계 (Bounded Context: ai.auction.item)

## 참고
- 소스: `ai/spec/item/usecase.md`
- 외부 이벤트 `ai.auction.bid.event.Bided`(기존 구현: `src/main/java/ai/auction/bid/event/Bided.java`)의 실제 필드명은 `lotId`(itemId 대응), `bidPrice`(currentPrice 대응)이다. usecase.md 표기(itemId)와 실제 클래스 필드명(lotId)이 다르므로, Stream 핸들러에서 `event.getLotId()`를 `itemId`로 매핑한다.
- `store`는 다른 커맨드(ChangePolicy/Consign/Withdraw/ChangeCurrentPrice)와 `QueryItem` 조회에서 애그리거트를 조회해야 하므로 `query`/`exists`/`delete` 메소드를 표준대로 모두 갖춘다.

## 패키지 트리

```
ai.auction.item
├── exception
│   ├── NoItemAggregateException.java
│   ├── PolicyViolationException.java
│   └── PeriodViolationException.java
├── command
│   ├── CreateItem.java
│   ├── ChangePolicy.java
│   ├── Consign.java
│   ├── Withdraw.java
│   └── ChangeCurrentPrice.java
├── query
│   └── QueryItem.java
├── aggregate
│   ├── Item.java
│   ├── Policy.java
│   └── State.java
├── event
│   ├── ItemConsigned.java
│   └── ItemWithdrew.java
├── store
│   └── ItemStore.java
├── store.jpa
│   ├── ItemJpo.java
│   └── ItemRepository.java
├── service
│   └── ItemService.java
├── stream
│   └── BidStreamItemHandler.java
└── endpoint
    ├── ItemEndpoint.java
    └── ItemAdvice.java
```

---

## exception

### NoItemAggregateException
- FQCN: `ai.auction.item.exception.NoItemAggregateException`
- extends: `RuntimeException`
- 생성자
  - `NoItemAggregateException(String itemId)`: message = `"Item not found: " + itemId`

### PolicyViolationException
- FQCN: `ai.auction.item.exception.PolicyViolationException`
- extends: `RuntimeException`
- 생성자
  - `PolicyViolationException(String field)`: message = `"Policy violation: " + field`
- 사용처
  - `openingPrice<0` → `new PolicyViolationException("openingPrice")`
  - `increment<0` → `new PolicyViolationException("increment")`

### PeriodViolationException
- FQCN: `ai.auction.item.exception.PeriodViolationException`
- extends: `RuntimeException`
- 생성자
  - `PeriodViolationException(String message)`
- 사용처
  - ChangePolicy 검증: `period.from<=현재시각` 또는 `period.from>=period.to` → `new PeriodViolationException("period.from must be after now and before period.to")`
  - Consign 도메인 규칙: `policy.period.from==null` → `new PeriodViolationException("policy.period.from is not set")`
  - Consign 도메인 규칙: `policy.period.from<=현재시각` → `new PeriodViolationException("policy.period.from must be after now")`

---

## command

공통: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor`, `AbstractedCommand` 상속, `Validatable` 구현. `validate()`는 usecase의 `[파라미터 검사]`만 수행한다.

### CreateItem
- FQCN: `ai.auction.item.command.CreateItem`
- 속성
  - `name: String`
  - `description: String`
- `validate()`
  1. `name==null or name==""` → `IllegalArgumentException`
  2. `description==null or description==""` → `IllegalArgumentException`

### ChangePolicy
- FQCN: `ai.auction.item.command.ChangePolicy`
- 속성
  - `itemId: String`
  - `period: ai.auction.language.Period`
  - `openingPrice: int`
  - `increment: int`
- `validate()`
  1. `itemId==null or itemId==""` → `IllegalArgumentException`
  2. `openingPrice<0` → `PolicyViolationException("openingPrice")`
  3. `increment<0` → `PolicyViolationException("increment")`
  4. `period==null or period.from()==null or period.to()==null` → `IllegalArgumentException`
  5. `period.from()<=현재시각` 또는 `period.from()>=period.to()` → `PeriodViolationException("period.from must be after now and before period.to")`

### Consign
- FQCN: `ai.auction.item.command.Consign`
- 속성
  - `itemId: String`
- `validate()`
  1. `itemId==null or itemId==""` → `IllegalArgumentException`

### Withdraw
- FQCN: `ai.auction.item.command.Withdraw`
- 속성
  - `itemId: String`
- `validate()`
  1. `itemId==null or itemId==""` → `IllegalArgumentException`

### ChangeCurrentPrice
- FQCN: `ai.auction.item.command.ChangeCurrentPrice`
- 속성
  - `itemId: String`
  - `currentPrice: int`
- `validate()`
  - usecase에 파라미터 검사 규칙이 없으므로 빈 구현(no-op)

---

## query

공통: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor`, `AbstractedQuery` 상속, `Validatable` 구현.

### QueryItem
- FQCN: `ai.auction.item.query.QueryItem`
- 속성
  - `itemId: String`
- `validate()`
  1. `itemId==null or itemId==""` → `IllegalArgumentException`

---

## aggregate

### Item (Aggregate Root)
- FQCN: `ai.auction.item.aggregate.Item`
- 어노테이션: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor`
- 속성
  - `itemId: String`
  - `name: String`
  - `description: String`
  - `state: State`
  - `policy: Policy`
  - `currentPrice: int`
- 생성자
  - `Item(CreateItem command)` — `Create`로 시작하는 커맨드이므로 전용 생성자를 선언한다.
    1. `itemId = TsIdUtil.next()`
    2. `name = command.getName()`
    3. `description = command.getDescription()`
    4. `state = State.Ready`
    5. `currentPrice = 0`
    6. `policy = new Policy(new Period(null, null), 0, 0)`
- 메소드 (Command, CQS)
  - `void changePolicy(ChangePolicy command)`
    1. `[도메인 규칙]` `state != State.Ready` → `IllegalStateException`
    2. `policy = new Policy(command.getPeriod(), command.getOpeningPrice(), command.getIncrement())`
  - `void consign()`
    1. `[도메인 규칙]` `state != State.Ready` → `IllegalStateException`
    2. `[도메인 규칙]` `policy.getPeriod().from()==null` → `PeriodViolationException`
    3. `[도메인 규칙]` `policy.getPeriod().from()<=현재시각` → `PeriodViolationException`
    4. `state = State.Consigned`
  - `void withdraw()`
    1. `[도메인 규칙]` `state != State.Consigned` → `IllegalStateException`
    2. `state = State.Ready`
  - `void changeCurrentPrice(ChangeCurrentPrice command)`
    1. `currentPrice = command.getCurrentPrice()`

### Policy (Value Object)
- FQCN: `ai.auction.item.aggregate.Policy`
- 어노테이션: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor`
- 속성
  - `period: ai.auction.language.Period`
  - `openingPrice: int`
  - `increment: int`

### State (Enumeration)
- FQCN: `ai.auction.item.aggregate.State`
- 상수: `Ready`, `Consigned`

---

## event

공통: `@Getter @Setter @NoArgsConstructor @AllArgsConstructor`, `AbstractedEvent` 상속. `Event` 접미어 사용 금지.

### ItemConsigned
- FQCN: `ai.auction.item.event.ItemConsigned`
- 속성
  - `itemId: String`
  - `period: ai.auction.language.Period`
  - `openingPrice: int`
  - `increment: int`
- 발행 시점: `ItemService.consign()` 성공 후

### ItemWithdrew
- FQCN: `ai.auction.item.event.ItemWithdrew`
- 속성
  - `itemId: String`
- 발행 시점: `ItemService.withdraw()` 성공 후

---

## store

### ItemStore
- FQCN: `ai.auction.item.store.ItemStore`
- 어노테이션: `@Repository`
- 생성자 주입: `ItemRepository itemRepository`
- 메소드
  - `void create(Item item)`
    1. `new ItemJpo(item)`으로 변환
    2. `itemRepository.save(jpo)`
  - `void update(Item item)`
    1. `new ItemJpo(item)`으로 변환
    2. `itemRepository.save(jpo)`
  - `Item query(String itemId)`
    1. `itemRepository.queryByItemId(itemId)` 조회
    2. 존재하면 `jpo.toItem()` 반환, 없으면 `null` 반환
  - `boolean exists(String itemId)`
    1. `itemRepository.existsByItemId(itemId)` 반환
  - `void delete(String itemId)`
    1. `itemRepository.deleteByItemId(itemId)`

---

## store.jpa

### ItemJpo
- FQCN: `ai.auction.item.store.jpa.ItemJpo`
- 어노테이션: `@Entity @Getter @Setter @NoArgsConstructor @AllArgsConstructor`
- 속성
  - `itemId: String` — `@Id`, `@Column(name="item_id", length=13, comment="판매물품식별자")`
  - `name: String` — `@Column(name="name", length=255, comment="물품명")`
  - `description: String` — `@Column(name="description", length=2000, comment="설명")`
  - `state: String` — `@Column(name="state", length=20, comment="상태")`, Enum명 문자열 저장
  - `policy: String` — `@Column(name="policy", length=1000, comment="입찰정책(JSON)")`, Policy를 JSON 문자열로 저장
  - `currentPrice: int` — `@Column(name="current_price", comment="현재입찰가")`
- 생성자
  - `ItemJpo(Item item)`
    1. `itemId = item.getItemId()`
    2. `name = item.getName()`
    3. `description = item.getDescription()`
    4. `state = item.getState().name()`
    5. `policy = JsonUtil.toJson(item.getPolicy())`
    6. `currentPrice = item.getCurrentPrice()`
- 메소드
  - `Item toItem()`
    1. `state`를 `State.valueOf(this.state)`로 변환
    2. `policy`를 `JsonUtil.fromJson(this.policy, Policy.class)`로 변환
    3. `Item`의 전체 필드 생성자(`@AllArgsConstructor`)로 생성하여 반환

### ItemRepository
- FQCN: `ai.auction.item.store.jpa.ItemRepository`
- extends: `JpaRepository<ItemJpo, String>`
- 메소드
  - `boolean existsByItemId(String itemId)`
  - `Optional<ItemJpo> queryByItemId(String itemId)`
  - `void deleteByItemId(String itemId)`

---

## service

### ItemService
- FQCN: `ai.auction.item.service.ItemService`
- 어노테이션: `@Service`
- 생성자 주입: `ItemStore itemStore`, `ApplicationEventPublisher eventPublisher`
- 메소드
  - `String createItem(CreateItem command)`
    1. `new Item(command)`로 애그리거트 생성
    2. `itemStore.create(item)`
    3. `item.getItemId()` 반환
  - `void changePolicy(ChangePolicy command)`
    1. `itemStore.query(command.getItemId())` 조회, 없으면 `NoItemAggregateException`
    2. `item.changePolicy(command)`
    3. `itemStore.update(item)`
  - `void consign(Consign command)`
    1. `itemStore.query(command.getItemId())` 조회, 없으면 `NoItemAggregateException`
    2. `item.consign()`
    3. `itemStore.update(item)`
    4. `eventPublisher.publishEvent(new ItemConsigned(item.getItemId(), item.getPolicy().getPeriod(), item.getPolicy().getOpeningPrice(), item.getPolicy().getIncrement()))`
  - `void withdraw(Withdraw command)`
    1. `itemStore.query(command.getItemId())` 조회, 없으면 `NoItemAggregateException`
    2. `item.withdraw()`
    3. `itemStore.update(item)`
    4. `eventPublisher.publishEvent(new ItemWithdrew(item.getItemId()))`
  - `void changeCurrentPrice(ChangeCurrentPrice command)`
    1. `itemStore.query(command.getItemId())` 조회
    2. 없으면 중단(오류 아님, 그대로 반환)
    3. `item.changeCurrentPrice(command)`
    4. `itemStore.update(item)`
  - `Item queryItem(QueryItem query)`
    1. `itemStore.query(query.getItemId())` 조회, 없으면 `NoItemAggregateException`
    2. `item` 반환

---

## stream

### BidStreamItemHandler
- FQCN: `ai.auction.item.stream.BidStreamItemHandler`
- 어노테이션: `@Component`
- 생성자 주입: `ItemService itemService`
- 명명: 소스 BC `bid`(`ai.auction.bid.event.Bided`) + `Stream` + 대상 애그리거트 `Item` + `Handler`
- 메소드
  - `@EventListener public void on(Bided event)`
    1. `event → 커맨드 변환`: `new ChangeCurrentPrice(event.getLotId(), event.getBidPrice())` (실제 `Bided` 필드명 `lotId`를 `itemId`로 매핑)
    2. `itemService.changeCurrentPrice(command)` 위임

---

## endpoint

### ItemEndpoint
- FQCN: `ai.auction.item.endpoint.ItemEndpoint`
- 어노테이션: `@RestController`
- 기본 URL: `/item`
- 생성자 주입: `ItemService itemService`
- 메소드
  - `createItem` — `@PostMapping(headers="command=CreateItem")`, URL `/item`
    1. `@RequestBody CreateItem command` 바인딩
    2. `command.validate()`
    3. `itemService.createItem(command)` 호출하여 `itemId` 반환
    4. `itemId` 반환 (본문)
  - `changePolicy` — `@PatchMapping(headers="command=ChangePolicy")`, URL `/item/{itemId}`
    1. `@PathVariable(value="itemId") String itemId`
    2. `@RequestBody ChangePolicy command` 바인딩(`period`, `openingPrice`, `increment`)
    3. `command.setItemId(itemId)`
    4. `command.validate()`
    5. `itemService.changePolicy(command)` 호출
    6. 반환값 없음
  - `consign` — `@PatchMapping(headers="command=Consign")`, URL `/item/{itemId}`
    1. `@PathVariable(value="itemId") String itemId`
    2. `new Consign(itemId)` 생성 (식별자만 가지므로 생성자 파라미터로 전달)
    3. `command.validate()`
    4. `itemService.consign(command)` 호출
    5. 반환값 없음
  - `withdraw` — `@PatchMapping(headers="command=Withdraw")`, URL `/item/{itemId}`
    1. `@PathVariable(value="itemId") String itemId`
    2. `new Withdraw(itemId)` 생성 (식별자만 가지므로 생성자 파라미터로 전달)
    3. `command.validate()`
    4. `itemService.withdraw(command)` 호출
    5. 반환값 없음
  - `queryItem` — `@GetMapping(headers="query=QueryItem")`, URL `/item/{itemId}`
    1. `@PathVariable(value="itemId") String itemId`
    2. `new QueryItem(itemId)` 생성 (식별자만 가지므로 생성자 파라미터로 전달)
    3. `query.validate()`
    4. `itemService.queryItem(query)` 호출하여 `Item` 반환
    5. `Item` 반환

### ItemAdvice
- FQCN: `ai.auction.item.endpoint.ItemAdvice`
- 어노테이션: `@RestControllerAdvice`
- 메소드 (반환값은 `ResponseEntity`로 포장, 응답 바디는 `LinkedHashMap<String,Object>`이며 `timestamp`/`status`/`error`/`message`/`path`/`control` 속성을 포함)
  - `handleIllegalArgumentException(IllegalArgumentException e)` → `HttpStatus.BAD_REQUEST` (400)
  - `handleIllegalStateException(IllegalStateException e)` → `HttpStatus.CONFLICT` (409)
  - `handleNoItemAggregateException(NoItemAggregateException e)` → `HttpStatus.NOT_FOUND` (404)
  - `handlePolicyViolationException(PolicyViolationException e)` → `HttpStatus.BAD_REQUEST` (400)
  - `handlePeriodViolationException(PeriodViolationException e)` → `HttpStatus.BAD_REQUEST` (400)

---

## 변경 이력
- `init-item`(아카이브: `ai/archive/20260711-1404-init-item`): 위 패키지 전체를 최초 반영. 조회(`QueryItem`)는 별도 기능에서 추가 예정.
- `query-item`(아카이브: `ai/archive/20260711-1419-query-item`): `query` 패키지(`QueryItem`)와 `ItemService.queryItem`, `ItemEndpoint.queryItem` 추가.
