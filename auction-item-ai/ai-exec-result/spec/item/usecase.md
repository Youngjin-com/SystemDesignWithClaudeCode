## 바운디드 컨택스트
- ai.auction.item

## 역할(액터)
- 상품판매자(Consignor): 물품을 판매하는 사용자
- 이벤트핸들러(EventHandler): 이벤트에 반응하는 핸들러

## 용어
- TSID(Time-Sorted Unique Identifier)

## 도메인 객체
### Item(판매물품), Aggregate
- itemId: String (13자리 문자열) # 판매물품식별자, PrimaryKey
- name: String # 물품명
- description: String # 설명
- state: State # 상태
- policy: Policy # 입찰정책
- currentPrice: int # 현재입찰가
### Policy(입찰정책), Value Object
- period: Period # 입찰기간
- openingPrice: int # 시작가
- increment: int # 입찰증가가
### State(상태), Enumeration
- Ready # 대기
- Consigned # 의뢰

## 유비쿼터스 랭귀지
- 유비쿼터스 랭귀지는 이미 선언되어 있는 클래스입니다.
### ai.auction.language.Period(기간), Value Object
- from: LocalDateTime # 시작일시
- to: LocalDateTime # 종료일시

## 기능
### 입찰물품등록(CreateItem)
#### 액터
  - 상품판매자
#### 흐름
1. 상품판매자가 판매물품 정보를 작성하고 등록을 요청한다.
  - name, description
2. 시스템은 판매물품을 등록한다.
  - [파라미터 검사]
    - name이 null이거나 빈 문자열이면 IllegalArgumentException
    - description이 null이거나 빈 문자열이면 이면 IllegalArgumentException
  - 상품식별자(itemId)에 TsIdUtil.next()로 할당한다.
  - 판매물품을 생성한다.
    - `state=Ready` 할당
    - `currentPrice=0` 할당
    - 입찰정책 기본값 할당
      - policy.period.from=null, policy.period.to=null
      - policy.openingPrice=0
      - policy.increment=0
  - 상품식별자를 반환한다.
#### 사후조건
  - 판매물품을 생성하였다.

### 입찰정책변경(ChangePolicy)
#### 액터
  - 상품판매자
#### 흐름
1. 상품판매자가 판매물품을 선택하고 입찰정책 변경을 요청한다.
  - itemId, period, openingPrice, increment
2. 시스템은 입찰정책을 변경한다.  
  - [파라미터 검사]
    - `itemId`가 null이거나 빈 문자열이면 IllegalArgumentException
    - `openingPrice`가 0보다 작으면 PolicyViolationException(openingPrice)
    - `increment`가 0보다 작으면 PolicyViolationException(increment)
    - `period`가 null이거나 `period.from`이 null이거나 `period.to`가 null이면 IllegalArgumentException
    - `period.from`이 현재시각보다 빠르거나 `period.from`이 `period.to`보다 크면 PeriodViolationException
  - 판매물품을 조회한다.
    - 판매물품이 없으면 NoItemAggregateException  
  - 판매물품의 policy를 변경한다.
    - [도메인 규칙]
      - state가 Ready가 아니면 IllegalStateException
  - 반환값은 없다.
#### 사후조건
  - 입찰정책을 변경하였다.

### 입찰의뢰(Consign)
#### 액터
  - 상품판매자
#### 흐름
1. 상품판매자는 판매물품을 선택하고 입찰의뢰를 요청한다.
  - itemId
2. 시스템은 요청한 상품을 입찰 의뢰 처리한다.
  - [파라미터 검사]
    - `itemId`가 null이거나 빈 문자열이면 IllegalArgumentException
  - 판매물품을 조회한다.
    - 판매물품이 없으면 NoItemAggregateException
  - 판매물품의 상태를 변경한다.
    - [도메인 규칙]
      - `state`가 Ready와 다르면 IllegalStateException
      - `policy.period.from`이 null이면 PeriodViolationException
      - `policy.period.from`이 현재시각보다 빠르거나 같으면 PeriodViolationException
    - `state`를 Consigned로 변경
  - 입찰의뢰 이벤트(ItemConsigned) 발행한다.
    - itemId, policy.period, policy.openingPrice, policy.increment
  - 반환값은 없다.
#### 사후조건
  - 상태를 `Consigned`로 변경하였다.
  - `ItemConsigned` 이벤트를 발행하였다.

### 현재입찰가갱신(ChangeCurrentPrice)
#### 액터
  - 이벤트핸들러
#### 흐름
1. 이벤트핸들러는 `ai.auction.bid.event.Bided` 이벤트에 반응하여 현재입찰가 변경을 요청한다.
  - itemId → itemId, bidPrice → currentPrice
2. 시스템은 현재입찰가를 변경한다.
  - 판매물품을 조회한다.
    - 판매물품이 없으면 중단(오류 아님)
  - 판매물품의 현재입찰가만 변경한다.
  - 반환값은 없다.
#### 사후조건
  - 현재입찰가를 변경하였다.

### 입찰의뢰취소(Withdraw)
#### 액터
  - 상품판매자
#### 흐름
1. 상품판매자는 판매물품을 선택하고 입찰의뢰취소를 요청한다.
  - itemId
2. 시스템은 요청한 상품을 입찰 의뢰 취소로 처리한다.
  - [파라미터 검사]
    - `itemId`이 null이거나 빈 문자열이면 IllegalArgumentException
  - 판매물품을 조회한다.
    - 판매물품이 없으면 NoItemAggregateException
  - 판매물품의 상태를 변경한다.
    - [도메인 규칙]
      - `state`가 Consigned가 아니면 IllegalStateException
    - `state`를 Ready로 변경
  - 입찰의뢰취소 이벤트(ItemWithdrew) 발행한다.
    - itemId
  - 반환값은 없다.
#### 사후조건
  - 상태를 `Ready`로 변경하였다.
  - `ItemWithdrew` 이벤트를 발행하였다.

### 판매물품조회(QueryItem)
#### 액터
  - 상품판매자
#### 흐름
1. 상품판매자는 판매물품을 선택하고 조회를 요청한다.
  - itemId
2. 시스템은 요청한 상품을 조회한다.
  - [파라미터 검사]
    - itemId가 null이거나 빈 문자열이면 IllegalArgumentException
  - 판매물품을 조회한다.
    - 판매물품이 없으면 NoItemAggregateException
  - 판매물품을 반환한다.
#### 사후조건
  - 판매물품을 반환하였다.

## 외부 이벤트 (수신)
### ai.auction.bid.event.Bided
- itemId: String
- bidPrice: int

## 변경 이력
- `init-item`(아카이브: `ai/archive/20260711-1404-init-item`): `CreateItem`, `ChangePolicy`, `Consign`, `Withdraw`, `ChangeCurrentPrice` 5개 유스케이스 최초 반영. 조회(`QueryItem`)는 별도 기능에서 추가 예정.
- `query-item`(아카이브: `ai/archive/20260711-1419-query-item`): `QueryItem` 유스케이스 추가.
