# implement

## Usage
/ai:implement <feature>

## Instructions
1. **Validation**:
   - `<feature>` 파라미터가 누락되었다면 실행을 중단하고 파라미터 입력을 요청합니다.
   - `ai/changes/<feature>/design.md` 파일이 존재하는지 확인합니다. 파일이 없다면 `/design`을 먼저 실행해야 함을 알리고 중단합니다.

2. **Skill Activation**:
   - `ai-implement` 스킬을 활성화합니다.
   - 모든 답변과 설명은 한국어로 작성합니다.

3. **Workflow**:
   - `ai/changes/<feature>/design.md` 파일에 기술된 설계 모델, 데이터 구조, API 명세 등을 완벽히 숙지합니다.
   - 분석 문서의 지침에 따라 실제 소스코드를 생성하거나 기존 코드를 수정합니다.
   - `endpoint`, `service`, `aggregate` 패키지에 있는 클래스의 메소드에는 JavaDoc 형식의 주석을 작성합니다.
   - 코드를 작성할 때는 프로젝트의 기존 컨벤션과 아키텍처를 준수해야 합니다.

4. **Completion**:
   - 구현이 완료되면 생성/수정된 파일 목록을 나열하고, 주요 구현 사항을 요약하여 보고합니다.