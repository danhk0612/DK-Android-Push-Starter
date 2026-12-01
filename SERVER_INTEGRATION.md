# 자체 서버 연결

서버는 어느 언어로 작성해도 된다. 기본 구현은 `res/values/config.xml`의 전체 `registration_url`에 **HTTPS PUT**으로 JSON 하나를 보낸다. 경로 예시는 `https://push.example.invalid/api/push/installations`다. 빈 URL에서는 등록 요청을 보내지 않는다. 아래 값은 형식 설명용이다.

| 값 | 수명과 의미 |
|---|---|
| appId | Android Application ID. 다른 앱의 등록 공간을 분리한다. |
| installationId | 로컬 앱 데이터 안에 생성한 무작위 UUID. 같은 설치의 로그인/로그아웃·토큰 회전·앱 업데이트 동안 유지한다. 데이터 삭제·재설치 시 새로 만든다. |
| fcmToken | 해당 Firebase 프로젝트가 현재 설치에 발송할 때 쓰는 변경 가능한 전달 주소. |
| memberId | 앱 세션이 가리키는 회원. 익명 또는 로그아웃은 명시적인 JSON null이다. |
| registrationId | 서버가 성공 응답으로 발급하는 설치 등록 ID. 최초 요청은 null이고 이후 갱신에 반환한다. 단독 인증 수단으로 쓸 수 없다. |
| revision | 토큰 또는 회원이 바뀔 때 설치에서 증가하는 정수. 늦게 도착한 요청의 순서를 판단한다. |

## 요청과 응답

```json
{
  "appId": "io.github.dkpush.starter",
  "installationId": "11111111-1111-4111-8111-111111111111",
  "fcmToken": "EXAMPLE_FCM_TOKEN",
  "memberId": null,
  "registrationId": null,
  "revision": 1
}
```

서버는 같은 `(appId, installationId)`에 하나의 등록을 upsert하고 JSON 응답을 반환한다. 성공 코드는 200 또는 첫 생성 시 201을 권장한다. 성공 본문에는 비어 있지 않은 문자열 ID가 필요하다.

```json
{"registrationId":"example-installation-record"}
```

- 같은 revision의 동일 요청을 다시 받아도 동일한 ID를 반환한다. 서버가 발급한 ID를 다음 요청에서 돌려주는 것은 중복 등록 조건이 아니다. DB의 설치 키를 유일하게 두고 revision 비교, 토큰 교체와 회원 연결을 한 트랜잭션에서 처리한다.
- 현재 저장된 revision보다 오래된 요청은 기존 상태를 보존한다. 토큰 교체 시 이전 토큰을 발송 대상에서 제거한다. 회원 A→B 또는 null이면 이전 회원의 발송 대상에서도 제거한다.
- 서버에서 앱과 호출자 권한을 검증한다. 회원용은 검증한 인증 세션에서 회원을 결정한다. 클라이언트의 memberId나 UUID만 신뢰해 다른 회원에게 연결하지 않는다. 초기 기본 계약에는 인증 헤더가 없다. 공개 운영 서비스에는 서비스에 맞는 설치 소유권 확인 및 인증을 연결한다.
- 네트워크 오류·토큰 조회 실패·HTTP 408/429/5xx는 WorkManager의 연결 조건과 지수 백오프로 재시도한다. 다른 비성공 응답·잘못된 성공 JSON은 ‘요청 거절’로 표시한다. 인증 또는 서버 설정 수정 후 다시 시도한다. 리디렉션을 따라가지 않는다.
- 서비스 서버를 교체할 때 기존 설치가 이전 registrationId를 보낼 수 있다. 설치별 등록을 마이그레이션하거나, 검증한 설치 키로 새 ID를 발급해 응답한다.
- 서버 발송기는 앱에 넣지 않는다. Firebase Admin SDK 또는 HTTP v1 권한은 서버에만 둔다. FCM이 유효하지 않다고 반환한 토큰은 정리한다.

## 로그인, 인증 및 계약 교체

1. 회원이 없는 앱은 기본값 null을 유지한다. 로그인 성공 또는 계정 전환 시 인증 세션 저장을 마친 뒤 `Installation.setMember(context, memberId)`를 호출한다. 로그아웃 시 `Installation.setMember(context, null)`로 등록 갱신을 예약한다.
2. `ServerContract.headers(request)`를 재정의해 **해당 스냅샷과 일치하는** 앱 세션의 접근 토큰으로 Authorization 헤더를 제공한다. 요청 사이에 계정이 바뀌면 이전 회원 작업을 새 회원의 인증정보로 보내지 않는다. 토큰 갱신 후 앱에서 재등록을 예약할 수 있다.
3. 로그아웃 시 네트워크가 끊겨 있으면 원격 해제는 지연된다. 민감한 회원 알림이 있는 앱은 서버의 로그아웃 트랜잭션에서 즉시 연결을 해제하고, 설치 자격으로도 익명 갱신이 가능한 규격을 정한다. 서버에서 최신 세션을 독립적으로 검증한다.
4. JSON API의 메서드·헤더·요청 매핑·성공 응답은 `ServerContract`의 `method / headers / body / serverId`를 변경한다. 예를 들어 POST + device_token + result.key 조합을 이 네 메서드에 국한할 수 있다. `RegistrationTest.forkCanChangeMethodAuthAndBothSchemas`에 대체 계약 예제가 있다.
5. GET 쿼리, 폼 전송, 별도 토큰 교환 등 JSON 요청 본문과 다른 규격은 `RegistrationClient`를 구현하고 `StarterApp.registrationClient()`에서 반환한다. URL을 활성화한 상태에서 사용한다. 토큰 취득과 FCM 수신 코드는 재사용한다.

실제 서버에서 첫 등록, 동일 설치 재시도, 인증 만료, 회원 A→B→null, 잘못된 응답 및 네트워크 복구를 확인한다. 응답 ID가 안정적인지, 발송 대상이 최신 토큰·회원 하나에만 연결되는지 서버에서 확인한다.
