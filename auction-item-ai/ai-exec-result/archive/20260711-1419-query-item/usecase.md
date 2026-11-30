## 바운디드 컨택스트
- ai.auction.item

## 역할(액터)
- 상품판매자(Consignor): 물품을 판매하는 사용자
- 이벤트핸들러(EventHandler): 이벤트에 반응하는 핸들러

## 기능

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