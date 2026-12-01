# 아키텍처

## 기술 선택

| 선택 | 이유 |
|---|---|
| 단일 `:app`, Java 17, 플랫폼 Activity·XML | 상태 화면 하나와 Java API 중심의 FCM·WorkManager에 충분하다. 포크할 때 Kotlin/Compose 컴파일러나 DI 설정을 함께 이식할 필요가 없다. |
| minSdk 26, compile/target 36 | 모든 지원 기기에 알림 채널을 동일하게 적용한다. Android 13 권한과 최신 대상 앱의 시스템 바 여백 처리를 포함한다. |
| AGP 8.13.2, Gradle Wrapper 8.13, JDK 17, Build Tools 35.0.0 | SDK 36을 지원하는 공식 호환 조합을 고정한다. 버전 변경은 테스트와 APK 생성까지 함께 확인한다. |
| Firebase BoM 34.6.0, firebase-messaging, Google Services 4.4.4 | 단일 버전표로 SDK를 맞춘다. 앱 루트의 클라이언트 설정이 있을 때 Google Services 플러그인이 Android 리소스를 생성한다. |
| WorkManager 2.10.5 | 프로세스 수명을 넘어 등록 요청을 유지하고 연결 조건 및 지수 백오프를 처리한다. |
| 플랫폼 HTTPS·JSONObject, 앱 전용 SharedPreferences | 작은 등록 JSON 1건, 설치 상태 1건에 맞는다. 별도 DB나 네트워크 프레임워크를 요구하지 않는다. |

[AGP 호환표](https://developer.android.com/build/releases/agp-8-13-0-release-notes) · [Firebase Android 설정](https://firebase.google.com/docs/android/setup) · [WorkManager 릴리스](https://developer.android.com/jetpack/androidx/releases/work)

## 실행 경로

- 앱 시작 시 `StarterApp`이 채널을 확보한다. 런처 최초 생성, 재시도 버튼, 회원 변경 및 FCM 토큰 변경 시 `SyncWorker`가 같은 이름의 네트워크 작업을 예약한다. 설정 없는 빌드는 토큰 요청을 건너뛴다.
- 워커는 최신 토큰을 조회한 후 `Installation`에서 설치와 회원의 스냅샷을 얻는다. 등록 URL이 없으면 토큰 취득까지만 한다. `StarterApp.registrationClient()`가 서버 구현을 조립한다.
- 설치 상태 변경 시 단조 증가하는 revision을 저장한다. 만료된 응답이 새 상태를 덮지 못하게 클라이언트와 서버 양쪽에서 비교한다. 백업·기기 이전에서 식별 상태를 제외한다. 단일 앱 프로세스를 전제로 한다.
- `PushService → AppMessages / MessageRules → PushMessage → Notifications`가 짧은 수신 콜백 안에서 표시를 끝낸다. 트레이를 SDK가 처리한 혼합 메시지와 직접 만든 알림은 `TapRouter`에서 앱 화면으로 연결한다.
- 앱별 화면·문구·라우팅은 `feature/`, 채널과 FCM 진입점은 `push/`, 설치 상태는 `identity/`, 등록 전송은 `server/`에 둔다. SDK나 업무 서버의 원본 객체를 앱 화면에 전달하지 않는다.
