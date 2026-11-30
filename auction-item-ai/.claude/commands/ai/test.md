# test

## Usage
/ai:test <feature> <bc>

## Instructions
1. **Validation**:
   - `<feature>`(기능명)와 `<bc>`(Bounded Context/도메인명) 파라미터가 모두 있는지 확인합니다. 하나라도 누락 시 중단합니다.
   - `ai/changes/<feature>/design.md` 파일이 존재하는지 확인합니다. 파일이 없다면 `/ai:design`과 `/ai:implement`를 먼저 실행해야 함을 알리고 중단합니다.

2. **Skill Activation**:
   - `ai-test` 스킬을 활성화합니다.
   - 모든 답변과 설명은 한국어로 작성합니다.

3. **Workflow**:
   - `<bc>` Bounded Context의 `aggregate`, `command`, `query` 패키지 하위 클래스를 대상으로 스킬 가이드에 따라 단위 테스트를 생성합니다.
   - 이미 존재하는 테스트는 실행하고, 실패한 테스트는 리팩토링합니다.
   - 새로 생성한 테스트를 실행하여 통과 여부를 확인합니다.
   - 테스트 결과(패키지별 성공/실패 개수, 실패 케이스 리팩토링 방안)를 `ai/changes/<feature>/design.md`에 추가하거나 갱신합니다.

4. **Completion**:
   - 테스트 실행이 완료되면 패키지별 성공/실패 개수를 요약하여 보고합니다.
