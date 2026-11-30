# 백엔드 개발자를 위한 시스템 설계 with 클로드 코드

**이벤트 스토밍과 DDD로 설계하고 명세 주도 개발로 완성하기**

<p align="left">
  <img src="https://www.youngjin.com/images/book_cover/9788931484922.png" height="350px" style="border: 1px solid grey;">
</p>

---

## ⬇️ 예제 코드는 여기서 받으세요

책에서 사용하는 전체 예제 코드를 한곳에 모아 두었습니다. 압축 파일 하나만 내려받으시면 모든 장의 예제를 바로 실행해 보실 수 있습니다.

### **[📦 예제 코드 전체 받기](https://github.com/Youngjin-com/SystemDesignWithClaudeCode/archive/refs/heads/main.zip)**

---

## 📂 폴더 구성

| 폴더 | 내용 | 관련 장 |
|---|---|---|
| **auction/gate** | 회원가입(예비 사용자)과 로그인, 토큰 발급 | 5장, 6장 |
| **auction/user** | 회원 개인 정보 | 5장, 6장 |
| **auction/item** | 상품과 입찰 정책 | 7장 |
| **auction/bid** | 입찰, 즉시 구매, 데이터 동기화 | 8장 |
| **auction/language** | 백엔드 다국어 처리 | 9장 |
| **auction/framework** | 여러 서비스가 함께 쓰는 공통 모듈 | 2장, 3장 |
| **auction/framework.security** | 인증과 인가 공통 처리 | 6장 |
| **auction-item-ai** | 클로드 코드 커스텀 커맨드와 스킬, 명세와 실행 결과 | 10장 |

> 각 서비스 폴더의 `http` 폴더에는 API를 바로 호출해 볼 수 있는 `.http` 파일이 들어 있습니다.

---

## 🚀 시작하기 전에

예제를 실행하려면 아래 준비물이 필요합니다.

| | 이럴 때 필요해요 |
|---|---|
| **JDK 21** | 모든 예제에 꼭 필요합니다. |
| **Maven** | 프로젝트를 빌드할 때 사용합니다. |
| **MariaDB** | 각 서비스의 데이터베이스입니다. 테스트는 H2 인메모리 데이터베이스로 실행됩니다. |
| **Redis** | 분산 락 실습(5장)에 사용합니다. |
| **Kafka** | 서비스 간 도메인 이벤트 연동(3장, 7장, 8장)에 사용합니다. |
| **클로드 코드** | 10장 실습에 꼭 필요합니다. 클로드 유료 요금제가 필요합니다. |

> 데이터베이스, Redis, Kafka 접속 정보는 각 서비스의 `src/main/resources/application.yaml`에서 실행 환경에 맞게 수정해 주세요.

---

## 📝 오탈자를 발견하셨다면

발견하신 오탈자와 수정 사항은 아래에 정리해 두었습니다.

👉 **[정오표 보러 가기](ERRATA.md)**

새로운 오류를 발견하셨다면 [Issues 탭](https://github.com/Youngjin-com/SystemDesignWithClaudeCode/issues)에 공유 요청드립니다. 다음 쇄에 반영하도록 하겠습니다.
