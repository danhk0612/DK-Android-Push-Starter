# 개발 시작점

포크 개발이나 도입 상담 요청을 받으면 [AI와 푸시 앱 개발하기](AI_WORKFLOW.md)에서 원본·포크 구분, 첫 확인 사항 및 실기기 완료 기준을 먼저 확인한다.

1. 기본 브랜치, git status, [CURRENT_STATE.md](CURRENT_STATE.md)와 [TASKS.md](TASKS.md)를 확인한다.
2. 요구사항과 변경 경계는 [REQUIREMENTS.md](REQUIREMENTS.md), [ARCHITECTURE.md](ARCHITECTURE.md), [CUSTOMIZATION.md](CUSTOMIZATION.md)를 따른다.
3. 사용자 요청 범위에서 구현·검증·관련 문서 반영까지 같은 환경에서 진행한다. 상세 원칙은 [AI_WORKFLOW.md](AI_WORKFLOW.md)에 있다.
4. 기본 검증은 `./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease`다. 설치·알림 변경은 실제 가능한 장치에서 connectedDebugAndroidTest도 확인한다.
5. 서비스 계정, 실사용 토큰, 실제 회원 ID 및 서명 키는 공개 저장소와 빌드 로그에서 제외한다.
