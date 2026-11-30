# archive

## Usage
/ai:archive <feature> <bc>

## Instructions
1. **Validation**:
   - `<feature>`(기능명)와 `<bc>`(Bounded Context/도메인명) 파라미터가 모두 있는지 확인하ㅂ니다 하나라도 누락 시 중단합니다.
   - `ai/changes/<feature>` 경로가 존재하는지 확인합니다.

2. **Merge Workflow**:
   - `ai/changes/<feature>/` 내의 분석/설계 내용(`design.md` 등)을 `ai/spec/<bc>/` 폴더 내의 관련 명세 파일들에 적절히 병합합니다.
   - 이때 기존 명세의 형식을 깨뜨리지 않고 새로운 기능 정의가 자연스럽게 포함되도록 합니다.

3. **Archive Workflow**:
   - 현재 시간을 `YYYYMMDD-HHmm` 형식으로 생성합니다.
   - `ai/changes/<feature>` 폴더 전체를 `ai/archive/{timestamp}-<feature>` 경로로 이동(Move)시킵니다.

4. **Conclusion**:
   - 명세 병합이 완료된 파일 목록과 아카이브된 경로를 출력하며 보고합니다.