# 포크 후 변경

아래 경로는 저장소 루트 기준이다. Java 패키지 경로의 공통 시작점은 `app/src/main/java/io/github/dkpush/starter/`다.

## 첫 설정

1. 새 앱의 Application ID를 정하고 아래 표에서 이름과 아이콘을 바꾼다. Application ID만 변경할 때는 기존 Java 패키지를 그대로 사용할 수 있다.
2. Firebase 콘솔에서 같은 Application ID로 Android 앱을 등록하고 클라이언트 설정을 `app/google-services.json`에 둔다. Starter에 FCM SDK가 포함되어 있어 콘솔의 Gradle 예제를 다시 추가할 필요가 없다.
3. 설치별 발송에는 자체 HTTPS 등록 API를 연결한다. 비회원 앱은 기본 `memberId: null`을 사용한다. 회원 앱은 로그인·계정 전환·로그아웃 시 등록을 갱신하고 서버에서 세션을 검증한다. [요청·응답과 인증 예제](SERVER_INTEGRATION.md)
4. 발송용 서비스 계정 키(예: `sender.json`)는 발송 서버 또는 테스트 PC의 저장소 밖에 둔다. Android 앱에 필요한 Firebase 파일은 클라이언트 설정이다. APK 배포에는 포크 소유자의 별도 서명 키를 사용하고 백업한다.

## 변경 위치

| 변경 항목 | 수정 위치 및 확인 방법 |
|---|---|
| 설치되는 앱의 ID | `app/build.gradle`의 `applicationId`. Firebase 콘솔 앱 패키지와 정확히 일치시킨다. 서버 `appId`는 런타임 패키지에서 자동으로 얻는다. |
| Java 패키지/namespace | 설치 ID와 독립적으로 유지할 수 있다. 변경 시 Android Studio의 Rename으로 소스·테스트 패키지, R import, Gradle namespace, Manifest 컴포넌트 해석, 알림 OPEN 상수 및 테스트 실행 명령도 확인한다. |
| 이름, 색, 배경, 글꼴·채널 이름/설명 | `res/values/brand.xml`의 app_name, 색상 및 StarterTheme. 여기서부터 res는 `app/src/main/res`다. |
| 런처 아이콘·상태 화면 로고 | `res/drawable/ic_launcher.xml`을 교체한다. 서로 다른 로고를 쓰려면 `res/layout/main.xml`의 ImageView에 새 리소스를 지정한다. |
| 알림 작은 아이콘 | `res/drawable/ic_push.xml`에 투명 배경·단색 실루엣을 사용한다. Manifest의 SDK 기본 아이콘과 앱 표시 코드가 같은 리소스를 쓴다. |
| 채널 ID | `res/values/config.xml`. 이미 만든 채널의 중요도는 사용자가 제어한다. 채널 ID 변경은 새 알림 설정 항목을 생성한다. |
| 서버 URL·계약·인증 | `config.xml`, `server/ServerContract.java`, 필요 시 `StarterApp.registrationClient()`. [서버 가이드](SERVER_INTEGRATION.md) |
| 알림 문구·필드·종류 | `feature/MessageRules.java`, `AppMessages.java`, `res/values/strings.xml`. [메시지 규격](PUSH_MESSAGE_SPEC.md) |
| 액션·새 화면 | `feature/TapRouter.java`의 허용 동작 분기와 `MainActivity.showTap()`에서 앱 화면으로 연결한다. 신규 Activity가 필요하면 Manifest에 등록한다. |
| 앱 화면·타이포그래피 | `res/layout/main.xml`, `brand.xml`, `feature/MainActivity.java`. 문자열은 리소스로 둔다. |
| 버전·서명 | `app/build.gradle`의 versionCode/versionName, [배포 절차](CURRENT_STATE.md). |

예를 들어 서버가 `subject`와 `text`를 보내면 MessageRules.decode에서 `title`, `body`를 읽는 키를 각각 변경한다. 규칙 단위 테스트의 입력도 새 키로 바꾼다. `update` 유형은 item으로 지역화 문구를 만드는 예제다. 새 유형은 같은 위치에서 처리하고, 액션은 허용 목록에서만 화면에 연결한다.

포크 검증은 **기존 앱과 다른 ID로 함께 설치 → 새 브랜드 확인 → 새 Firebase 프로젝트에서 발급된 토큰 확인 → 새 서버의 등록 응답 확인 → 데이터 메시지 탭으로 의도한 화면 열기** 순서로 한다.
