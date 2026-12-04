# DK Android Push Starter

안드로이드 앱에 FCM 수신, 알림 표시, 설치별 토큰 등록을 붙여 놓은 MIT Starter입니다. 포크한 뒤 브랜드, Firebase 프로젝트, 서버 계약과 메시지 규칙을 교체해 사용합니다. 기본 앱의 한국어 상태 화면에서 Firebase 설정, 토큰 발급, 서버 등록, 알림 허용 여부를 확인할 수 있습니다.

## 처음 실행하기

1. 저장소를 포크하거나 복제하고 Android Studio에서 루트 폴더를 엽니다. JDK 17, Android SDK Platform 36, Build Tools 35.0.0이 필요합니다. SDK 경로는 Android Studio에서 선택하거나 `ANDROID_HOME`으로 지정합니다.
2. Windows에서는 `gradlew.bat assembleDebug`, macOS/Linux에서는 `./gradlew assembleDebug`를 실행합니다. 처음 빌드할 때 Gradle, Google Maven, Maven Central에 접근할 수 있어야 합니다.
3. Android 8.0(API 26) 이상 기기에 `adb install -r app/build/outputs/apk/debug/app-debug.apk`로 설치하고 런처에서 앱을 엽니다. 설정 전에는 Firebase와 서버에 ‘설정 필요’가 표시됩니다.
4. 실제 수신을 준비할 때는 Application ID를 정한 후 Firebase 콘솔에 동일한 ID로 Android 앱을 등록합니다. 내려받은 **클라이언트용** `google-services.json`을 `app/google-services.json`에 놓고 다시 빌드·설치합니다.
5. 자체 서버를 연결하려면 `app/src/main/res/values/config.xml`의 `registration_url`에 전체 HTTPS 주소를 입력합니다. 앱을 열고 **알림 설정**에서 표시를 허용합니다. **등록 다시 시도** 후 ‘발급됨’과 ‘등록 완료’를 각각 확인합니다.

이 저장소를 복제해 빌드한 기본 APK에는 운영 서버나 Firebase 프로젝트가 들어 있지 않습니다. 실제 연결은 포크 소유자의 설정으로 빌드한 APK에서 확인합니다.

## 사용 목적별 문서

| 할 일 | 문서 |
|---|---|
| 이름, ID, 아이콘, 화면과 액션 변경 | [CUSTOMIZATION.md](CUSTOMIZATION.md) |
| API 구현, 인증, 로그인·로그아웃 연결 | [SERVER_INTEGRATION.md](SERVER_INTEGRATION.md) |
| HTTP v1 발송 예제, 권한, 백그라운드 및 클릭 동작 확인 | [PUSH_MESSAGE_SPEC.md](PUSH_MESSAGE_SPEC.md) |
| 빌드·기기 검증 결과, 정식 배포 절차 | [CURRENT_STATE.md](CURRENT_STATE.md) |
| 구조 및 의존성 선택 | [ARCHITECTURE.md](ARCHITECTURE.md) |
| 프로젝트 방향, 요구사항, 남은 작업 | [PROJECT.md](PROJECT.md) · [REQUIREMENTS.md](REQUIREMENTS.md) · [TASKS.md](TASKS.md) |
| AI 개발 시작 | [AGENTS.md](AGENTS.md) |

## 검증과 APK

```sh
./gradlew testDebugUnitTest lintDebug assembleDebug assembleRelease
# google-services.json이 없는 새 테스트 설치, 실행 중인 에뮬레이터 또는 테스트 기기
./gradlew connectedDebugAndroidTest
```

코드 변경을 main에 push하거나 PR을 열면 **Actions → Android APK**가 단위 테스트, Lint와 빌드를 실행합니다. API 26과 35 에뮬레이터에서 기기 테스트도 별도로 실행합니다. 수동 실행도 가능합니다. 성공한 실행의 **starter-debug-apk**에서 디버그 서명된 설치 파일을 받으세요. 개발 PC와 CI가 서로 다른 디버그 키를 쓰면 덮어 설치할 수 없습니다. 기존 설치 데이터를 보존해야 한다면 같은 키로 빌드하세요.

[MIT License](LICENSE)

실제 휴대폰 검증용 PHP 등록 API, 발송 CLI 및 Windows 실행 순서는 [실기기 테스트 안내](tools/device-test/README.md)에 있습니다.
