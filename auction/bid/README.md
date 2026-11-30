# Policy
- 입찰가가 가장 큰 데이터를 유지하기 위해 Policy에 currentPrice 속성을 추가합니다.

# 입찰
- 입찰은 금액을 입력하지 않고 increment 단위로 자동으로 진행시키는 사용 사례로 변경할 수도 있다.
- 이 경우 command는 변경하지 않고 price는 자동으로 채우고 서버에서 입찰 가능한지 확인하는 용도로 사용한다.

# 확장성
## 설계
- 타임 투 마켓을 고려하여 JPA로 구현합니다.
- 성능을 고려하여 JPA에서 다른 데이터에비스로 유연하게 대체할 수 있어야 합니다.
- 모바일 앱을 고려하여 HTTP API외에 gRPC를 지원해야 합니다.
## 운영
- 스케일 아웃을 적용할 수 있습니다.
- 경쟁 소비자 패턴을 적용할 수 있습니다.
- 메시지 브로커의 토픽을 여러 파티션으로 나눠 성능을 향상 시킬 수 있습니다.
- 파티션은 줄일 수 없으므로 스케일 아웃시 서비스 개수를 함께 고려해야 합니다.
- 파티션 사이즈는 @Event 어노테이션에 적용합니다.
- 스케일 아웃은 병목 지점을 서비스에서 데이터베이스로 이동시킨 것이라 볼 수 있습니다.
- 데이터베이스는 샤딩으로 대응할 수 있지만 이 책의 범위는 아니라 다루지 않습니다.(추후 고려)
## HTTP API vs. EVENT vs. gRPC
- HTTP API를 사용하면 어느 한쪽 서비스에서 타입을 변환해야 합니다.
- HTTP API를 제공하는 서비스 보다는 이용하는 서비스의 Proxy에서 변환하는 것이 일반적이고 이런 경우 부패방지계층(Anti-Corruption Layer) 역할을 가집니다.
- 이벤트로 상품의 입찰 정책을 복제하여 사용할 수 있습니다.
- gRPC를 이용하면 서비스간 프로토콜을 분리하므로 계약에 의한 독립적인 서비스가 될 수 있습니다.
- 옵션을 사용하여 HTTP API, EVENT, gRPC를 변경할 수도 있습니다.

## gRPC 테스트
```shell
> grpcurl -H "Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ7XCJpZFwiOlwidFRmMWttWGJcIixcImVtYWlsXCI6XCJrZHNvbkBuZXh0cmVlLmlvXCIsXCJuYW1lXCI6XCJzb24sIGt5b3VuZ2R1a1wifSIsImlhdCI6MTc2NjgxMDgyMywiZXhwIjoxNzY2ODE4MDIzfQ.IpBbMd-NOz8EfAOoV00OvdfIQVDRTMb-dzDa3XutIII" --plaintext -d "{\"itemId\": \"qF1Tb8JM\", \"bidPrice\": 100000}" localhost:9090 Bid/bidToItem
```

## Policy 단위 테스트 프롬프트
```
bid 프로젝트에서 io.auction.bid.aggregate.Policy 클래스에 있는 biddable 메소드에 대해 아래 조건에 해당하는 테스트 케이스를 PolicyTest 클래스에 만들어 줘.

1. lifecycle 값이 Open인 것과 그렇지 않은 경우
2. period가 테스트를 실행하는 시점으로 과거인 경우
3. period가 테스트를 실행하는 시점으로 미래인 경우
4. period가 테스트를 실행하는 시점으로 기간내인 경우
5. 입찰 금액이 현재 가격과 같거나 적은 경우
6. 입찰 금액이 현재 가격보다 큰 경우
7. 입찰 금액이 increment 단위와 맞지 않은 경우
```