# design

## Usage
/ai:design <feature>

## Instructions
1. **Validation**: 
   - `<feature>` 파라미터가 누락되었다면 실행을 중단하고 파라미터 입력을 요청하고 중단합니다.
   - `ai/changes/<feature>/usecase.md` 파일이 존재하는지 확인합니다. 파일이 없으면 에러 메시지를 출력하고 중단을 알리고 중단합니다.

2. **Skill Activation**:
   - `ai-design` 스킬을 활성화합니다.
   - 모든 답변과 설명은 한국어로 작성합니다.

3. **Workflow**:
   - `ai/spec/<feature>/usecase.md`가 있으면 `ai/changes/<feature>/usecase.md`보다 먼저 읽습니다.
   - `ai/changes/<feature>/usecase.md`의 내용을 읽고 스킬을 누락없이 적용하여 설계 모델을 작성합니다.
   - 작성한 결과물을 `ai/changes/<feature>/design.md` 파일로 생성하거나 갱신합니다.

4. **Completion**:
   - 파일 생성이 완료되면 설계가 완료되었음을 알리고 내용을 요약하여 보고합니다.