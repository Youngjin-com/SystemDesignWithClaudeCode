# 기능
- HTTP와 gRPC를 구분하기 위해 EndpointAuthorizeAspect의 포인트컷을 조정해야 한다.
- `http/*Endpoint`와 `grpc/*Endpoint`로 구분할 수 있지만 스프링 빈 이름이 중복되므로 `*HttpEndpoint`와 `*GrpcEndpoint`로 구분한다. 