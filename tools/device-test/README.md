# Windows Codex 실기기 검증 인계

목표는 테스트 휴대폰 한 대에 실제 FCM을 보내고 알림을 눌러 본 결과까지 기록하는 것이다. Android 앱에는 별도 수정을 요구하지 않는다. 이 폴더는 선택적인 테스트 서버 예제다.

## 사용자가 준비하는 것

- 개발용 Firebase 프로젝트에 Android 앱 `io.github.dkpush.starter`를 등록하고 클라이언트 설정을 로컬 `app/google-services.json`에 둔다.
- USB 디버깅을 켜고 Windows PC에 연결한 뒤 휴대폰에서 이 PC의 디버깅을 승인한다.
- Codex에 테스트용 NAS 폴더와 휴대폰에서 접근 가능한 HTTPS 주소를 알려준다. 테스트 PC와 휴대폰만 접근할 수 있는 내부망/VPN 경로를 사용한다. 보내는 계정에는 해당 프로젝트의 FCM 발송 권한이 필요하다. FCM HTTP v1 API를 활성화한다.

## 1. NAS 등록 API

Web Station에 PHP 8.1 이상과 PDO SQLite를 활성화한다. 사이트에는 public/register.php만 배치한다. 웹 루트 밖에 PHP 실행 계정이 쓸 전용 디렉터리를 만들고 PHP 프로필의 환경변수 DK_PUSH_TEST_DB에 그 안의 절대 파일 경로를 지정한다. 예: /volume1/push-test-private/registrations.sqlite. PHP open_basedir를 사용하면 이 디렉터리 접근을 허용한다. 환경변수를 설정하기 어려우면 배치한 로컬 PHP 사본에서 DB 경로를 지정해도 된다. 설치 ID와 토큰은 SQLite에 저장된다. 이 API는 인증을 생략한 내부 테스트용이므로 인터넷 공개 경로에 배치하지 않는다. 앱 ID를 바꾼 포크는 DK_PUSH_TEST_APP도 설정한다.

## 2. Windows 빌드·설치

앱의 res/values/config.xml (`app/src/main/res/values/config.xml`)에 실제 HTTPS register.php 주소를 registration_url로 지정한다. 기기에서 신뢰하는 인증서를 사용한다. 계정 설정 파일과 로컬 테스트 주소는 공개 커밋에서 제외한다.

```powershell
adb devices -l
.\gradlew.bat assembleDebug
adb install -r app\build\outputs\apk\debug\app-debug.apk
adb shell am start -n io.github.dkpush.starter/.feature.MainActivity
```

기기 하나가 device 상태여야 한다. unauthorized면 휴대폰 승인부터 확인한다. 여러 대면 adb에 -s SERIAL을 추가한다. 기존 설치와 서명이 달라 설치가 거부되면 데이터 삭제 전 사용자에게 확인한다. 앱에서 알림을 허용하고 ‘발급됨’, ‘등록 완료’를 확인한다.

## 3. 기기 하나에 발송

send.py는 Python 3에서 동작한다. NAS에서 DB를 읽을 수 있는 계정으로 실행하거나, Windows에 SQLite의 일관된 백업을 웹 루트·저장소 밖으로 가져와 실행한다. 아래는 Windows PowerShell 예다. 첫 명령은 등록 ID·앱 ID·revision만 표시한다. 여러 ID가 있으면 테스트 폰의 등록을 식별한 뒤 선택한다. 미리보기에는 Firebase 자격증명이 필요 없다.

```powershell
$env:DK_PUSH_TEST_DB = 'C:\push-test-private\registrations.sqlite'
py tools/device-test/send.py
py tools/device-test/send.py --id REGISTRATION_ID --kind data
```

실제 발송은 Python 가상환경에 Firebase Admin SDK를 설치하고 개발 프로젝트의 Application Default Credentials를 설정한다. 아래 파일 경로는 로컬 예시다. 서비스 계정 JSON은 공개 저장소·웹 루트 밖에 보관하며 채팅에 붙이지 않는다. 앱용 google-services.json과 구분한다.

```powershell
py -m venv "$env:TEMP\dk-push-venv"
$python = "$env:TEMP\dk-push-venv\Scripts\python.exe"
& $python -m pip install firebase-admin
$env:GOOGLE_APPLICATION_CREDENTIALS = 'C:\push-test-private\sender.json'
& $python tools/device-test/send.py --id REGISTRATION_ID --kind notification --validate-only
& $python tools/device-test/send.py --id REGISTRATION_ID --kind notification --send
& $python tools/device-test/send.py --id REGISTRATION_ID --kind data --send
```

발송기는 notification, data, mixed 세 종류를 지원한다. validate-only는 전달하지 않는다. Accepted by FCM은 발송 요청 접수를 뜻한다. 수신은 휴대폰에서 별도로 확인한다.

## 4. 검증하고 기록할 항목

1. 홈 버튼을 누른 뒤 notification 한 건을 보낸다. 알림이 도착하고 탭하면 앱 홈이 열리는지 확인한다.
2. data 메시지를 앱 활성, 홈 버튼 후, 백그라운드에서 `adb shell am kill io.github.dkpush.starter` 후 각각 전송한다. 메시지마다 다른 짧은 ID가 표시된 ‘업데이트’ 알림이 도착하고 탭하면 같은 내용이 열려야 한다. mixed도 백그라운드에서 한 번 발송해 탭 동작을 확인한다.
3. 기기 설정에서 알림 권한 거부 후 한 건, 다시 허용한 뒤 새로 한 건을 보내 표시 여부를 비교한다. 앱 재등록 후 같은 등록 ID가 유지되는지 확인한다.
4. 테스트한 기기·OS·커밋, 앱 상태, 메시지 종류, 수신·탭 결과를 CURRENT_STATE.md에 반영한다. 실패한 단계만 재현하고 수정 후 재검증한다. 실제 토큰·키·DB는 결과에서 제외한다. 공용 Starter에는 테스트 프로젝트 설정을 포함하지 않는다.

[메시지별 기대 결과](../../PUSH_MESSAGE_SPEC.md) · [서버 계약](../../SERVER_INTEGRATION.md) · [Firebase 공식 발송 안내](https://firebase.google.com/docs/cloud-messaging/send/v1-api)
