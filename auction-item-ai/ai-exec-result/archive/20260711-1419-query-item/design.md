# Item 조회 설계 (Bounded Context: ai.auction.item)

## 참고
- 소스: `ai/changes/query-item/usecase.md`
- 이 기능은 이미 구현되어 있는 `ai.auction.item` BC(`src/main/java/ai/auction/item/**`, 명세: `ai/spec/item/design.md`)에 `판매물품조회(QueryItem)` 유스케이스 하나만 추가하는 증분 설계다.
- 애그리거트(`Item`, `Policy`, `State`), 예외(`NoItemAggregateException`), `ItemStore`, `ItemJpo`, `ItemRepository`는 기존 구현을 그대로 사용하며 변경하지 않는다. `ItemStore.query(String itemId)`가 이미 존재하므로 그대로 재사용한다.
- 변경/추가되는 파일은 `query` 패키지의 `QueryItem`, `service`의 `ItemService.queryItem(QueryItem query)` 메소드, `endpoint`의 `ItemEndpoint.queryItem` 메소드 3곳뿐이다.

## 패키지 트리 (변경분만 표시)

```
ai.auction.item
├── query
│   └── QueryItem.java                 (신규)
├── service
│   └── ItemService.java               (queryItem 메소드 추가)
└── endpoint
    └── ItemEndpoint.java              (queryItem 메소드 추가)
```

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

## service (추가 메소드)

### ItemService
- FQCN: `ai.auction.item.service.ItemService` (기존 클래스에 메소드 추가)
- 추가 메소드
  - `Item queryItem(QueryItem query)`
    1. `itemStore.query(query.getItemId())` 조회, 없으면 `NoItemAggregateException`
    2. `item` 반환

---

## endpoint (추가 메소드)

### ItemEndpoint
- FQCN: `ai.auction.item.endpoint.ItemEndpoint` (기존 클래스에 메소드 추가)
- 추가 메소드
  - `queryItem` — `@GetMapping(headers="query=QueryItem")`, URL `/item/{itemId}`
    1. `@PathVariable(value="itemId") String itemId`
    2. `new QueryItem(itemId)` 생성 (식별자만 가지므로 생성자 파라미터로 전달)
    3. `query.validate()`
    4. `itemService.queryItem(query)` 호출하여 `Item` 반환
    5. `Item` 반환

### ItemAdvice
- FQCN: `ai.auction.item.endpoint.ItemAdvice`
- 변경 없음. `NoItemAggregateException → 404`, `IllegalArgumentException → 400` 매핑이 이미 존재하므로 그대로 재사용한다.
