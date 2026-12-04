# 현재 상태

FCM 수신 서비스, 토큰 발급/갱신, 설치·회원 등록 워커, JSON HTTPS 계약, 앱·시스템 알림 클릭, 메시지 템플릿과 브랜드 리소스를 구현했다. 기본 APK는 Firebase 설정과 등록 URL이 비어 있어 설정 상태를 확인하는 용도로 설치할 수 있다.

## 검증 결과

| 검증 | 결과와 범위 |
|---|---|
| JDK 17 + Gradle Wrapper 8.13 | `testDebugUnitTest lintDebug assembleDebug assembleRelease` 성공. 공개 main을 새 폴더에 다시 복제한 뒤에도 단위 테스트·Lint·디버그 빌드·APK 서명 검증 성공. Wrapper JAR와 배포 ZIP에 공식 체크섬 사용. |
| JVM 단위 테스트 | 9개 성공. 메시지 우선순위·템플릿·원본 필드 보존, 비회원/회원 계약, POST/헤더/스키마 교체, 실패 구분과 응답 검증. |
| Android Lint | 오류 0개. 고정한 Firebase BoM 및 JVM 테스트용 org.json의 새 버전 알림 2개. |
| 로컬 APK | 디버그 APK 생성 및 apksigner v2 서명 검증 성공. release 변형의 unsigned APK 생성 성공. v0.1.0 배포 APK는 Windows에서 apksigner v2·v3 서명 검증을 통과했다. |
| 독립 HTTPS 통신 | 테스트 전용 로컬 TLS 서버와 실제 Java 클라이언트로 익명 → 회원 → 로그아웃 3회 PUT/200 및 같은 등록 ID 반환 확인. 운영 백엔드 검증은 별도. |
| 포크 변경 | 별도 복제본에서 이름, ID, 색상, body 키, 유형, 액션 분기를 변경. 단위 테스트와 디버그 빌드 성공. APK에서 새 ID와 이름 확인. |
| GitHub Actions | [빌드·Lint·기기 테스트 워크플로 성공](https://github.com/danhk0612/DK-Android-Push-Starter/actions/runs/46648342374). [디버그 APK 아티팩트](https://github.com/danhk0612/DK-Android-Push-Starter/actions/runs/46648342374/artifacts/15489525675). |
| 계측 테스트 | GitHub Actions의 Android 8.0(API 26) 및 Android 15(API 35) 에뮬레이터에서 각각 5/5 성공. 미설정 실행/채널, 설치·회원·토큰 회전 및 오래된 응답, 알림 교체, 클릭 해석, 실행 중 화면 이동을 검증했다. FCM 서버에서 보낸 메시지는 사용하지 않았다. |
| 로컬 소프트웨어 에뮬레이터 | API 35에서 디버그 APK 설치와 최초 화면 실행 성공. 로컬 계측 프로세스가 종료되어 이 환경의 계측 결과와 권한 거부/재허용 화면은 미확인. 위 5/5 결과는 GitHub Actions 에뮬레이터에서 확인했다. |
| 실제 FCM 및 테스트 NAS | 2026-12-04 Windows 실기기 검증 보고. SM-S911N(Android 17)에서 토큰 등록 후 재등록해도 같은 등록 ID 한 건 유지. 운영 회원 세션은 별도 검증 대상. |

### 실기기 수신 결과 (Windows 테스트 보고)

| 조건 | 관찰 결과 |
|---|---|
| 백그라운드 notification | 알림 표시, 탭 후 앱 홈 진입 |
| data · 앱 활성 / 백그라운드 / 일반 프로세스 종료 | 세 상태 모두 알림 표시, 탭 후 해당 메시지 상세 진입. 설정에서 강제 중지한 경우는 이 결과에 포함하지 않음 |
| 백그라운드 mixed | 시스템 알림 표시, 탭한 메시지와 상세 화면 ID 일치 |
| 알림 권한 거부 후 data | FCM 발송 접수. 20초 동안 화면 알림 0건. 기기 내부 수신 여부 미확인 |
| 권한 재허용 후 새 data | 알림 표시, 탭 후 상세 진입 |

테스트 NAS의 HTTPS 등록 API는 허용된 네트워크에서 접근됐고 외부 요청에는 403을 반환했다. Windows에서 단위 테스트 9개, 디버그 Lint, 디버그·릴리스 빌드 통과를 보고했다.

## 기기·서버 연결에 필요한 값

1. 포크의 최종 Application ID와 일치하는 Firebase Android 앱의 `google-services.json`을 `app/`에 둔다. 저장소에는 올리지 않는다. FCM 사용에는 Google Play 서비스가 있는 기기를 쓴다.
2. 자체 서버의 HTTPS 등록 URL을 `app/src/main/res/values/config.xml`에 지정한다. 인증이 있는 서비스는 세션에 맞게 ServerContract를 변경한다. [계약과 예제](SERVER_INTEGRATION.md)
3. 설치·실행 후 알림을 허용하고 ‘발급됨’ 및 ‘등록 완료’를 확인한다. 테스트 서버에서 해당 설치에 저장된 토큰으로 발송한다. 회원용 포크는 로그인·계정 전환·로그아웃 때 발송 대상이 갱신되는지도 확인한다.
4. 포그라운드·백그라운드·프로세스 정리·강제 중지 및 권한 차단을 분리해 시험한다. [발송 예제와 기대 결과](PUSH_MESSAGE_SPEC.md)
5. 실제 토큰이나 키를 첨부하지 않고 OS/API, 앱 버전, 메시지 종류, 수신 및 클릭 결과를 기록한다.

## 배포

- 개발 APK는 Actions의 **starter-debug-apk** 또는 로컬 `app/build/outputs/apk/debug/app-debug.apk`에서 얻는다. 디버그 키는 빌드 환경마다 달라질 수 있다.
- 정식 배포자는 자체 APK 서명 keystore를 안전하게 보관한다. `DK_KEYSTORE`(절대 경로), `DK_STORE_PASSWORD`, `DK_KEY_ALIAS`, `DK_KEY_PASSWORD`를 로컬 환경변수로 주입하고 `./gradlew assembleRelease`를 실행한다. Android Studio의 Generate Signed Bundle / APK도 사용할 수 있다. 키를 지정하지 않으면 `app-release-unsigned.apk`가 생성된다.
- 서명한 파일은 `app/build/outputs/apk/release/app-release.apk`에서 확인하고 SDK Build Tools의 `apksigner verify --verbose --print-certs <apk>` 및 실제 설치·업데이트를 확인한다. 동일 앱 업데이트에는 기존 배포키와 더 큰 versionCode가 필요하다.
- 정식 Release 조건은 요구된 테스트·기기 수신 검증, 배포 서명, 버전 일치, 공개 APK에 운영 비밀정보가 없음을 확인하는 것이다. 충족 시 검증한 커밋에 버전 태그를 생성하고 APK와 SHA-256, 실제 검증 범위를 Release에 첨부한다. [v0.1.0 정식 Release](https://github.com/danhk0612/DK-Android-Push-Starter/releases/tag/v0.1.0)를 게시했다. Windows 검증 보고에 따르면 Android 11 에뮬레이터에서 공개 APK(versionCode 1) 설치 및 Firebase·서버 미설정 상태의 첫 실행을 확인했다. 공개 첨부 APK를 다시 받아 계산한 SHA-256은 첨부 체크섬과 일치했다: `d3995e5f687552841b1de2160f39cd55d6b940b1bef8e53661d912a987593ed6`.

실기기 준비용 PHP 등록 API를 로컬에서 실행해 최초·중복 등록, 토큰 교체, 회원 해제, 이전 revision 무시 및 오류 응답을 확인했다. 준비 단계에서는 발송 CLI 세 종류의 미리보기를 확인했고, 실제 전달 결과는 위 실기기 표에 기록했다. [Windows Codex 실기기 인계](tools/device-test/README.md)
