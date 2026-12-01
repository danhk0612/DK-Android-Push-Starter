# FCM 메시지와 클릭

아래는 신뢰할 수 있는 발송 서버에서 사용하는 FCM HTTP v1 **요청 본문**이다. Firebase 콘솔의 기본 알림 발송은 시스템 표시 경로를 시험하는 데 쓸 수 있다. 앱 템플릿과 자체 액션은 data-only 메시지로 점검한다. `data` 값은 모두 문자열이다.

```json
{
  "message": {
    "token": "TARGET_TOKEN_FROM_YOUR_TEST_SERVER",
    "android": {"priority": "high"},
    "data": {"id":"sample-42","type":"update","item":"공지","action":"open_message"}
  }
}
```

```json
{
  "message": {
    "token": "TARGET_TOKEN_FROM_YOUR_TEST_SERVER",
    "notification": {"title":"공지","body":"새 공지가 있습니다."},
    "data": {"id":"sample-43","title":"공지","body":"새 공지가 있습니다.","action":"open_message"}
  }
}
```

두 번째 예시에서 data를 제거하면 notification-only를 시험할 수 있다. 백그라운드 혼합 메시지의 탭 시 앱에 전달할 내용은 data에도 넣는다. 기본 런처 경로를 이용하므로 별도 click_action을 지정할 필요가 없다.

| 키 | 기본 해석 |
|---|---|
| id | 앱 메시지 ID → FCM messageId → 임의 UUID. 직접 표시한 같은 ID의 알림은 트레이에서 교체한다. |
| type | 기본 notice. update + item 조합은 앱에서 제목과 본문을 만든다. |
| title, body | data의 명시적 문구 → FCM notification 문구 → 해당 종류 템플릿. 본문만 있으면 앱 이름이 제목이다. 표시할 내용이 없으면 생략한다. |
| action | 기본 open_message는 상태 화면의 ‘열어 본 알림’에 제목과 본문을 표시한다. home 또는 알 수 없는 액션은 홈을 연다. 외부 URL/임의 Activity 실행을 허용하지 않는다. |
| 기타 data | 내부 PushMessage.data에 원본 문자열 맵을 보관한다. 포크에서 템플릿이나 화면 인자로 사용한다. |

## 앱 상태별 경로

| FCM 종류 | 화면 활성 | 백그라운드 또는 OS가 일반적으로 프로세스를 정리한 상태 |
|---|---|---|
| notification-only | SDK 콜백 → 앱 표시 → 탭하면 내용 | SDK/시스템이 표시 → 탭하면 기본 홈 |
| data-only | 콜백 → 메시지 규칙 → 앱 표시·클릭 처리 | 전달 시 서비스에서 같은 규칙 실행. 일반 우선순위는 Doze 등으로 지연될 수 있음 |
| notification + data | 하나의 콜백에서 변환·표시 | SDK가 표시하고 탭 시 런처 extras의 data를 변환. 앱 템플릿이 트레이의 시스템 문구를 바꾸지는 않음 |

Android 13 이상에서는 앱을 연 뒤 ‘알림 설정’으로 런타임 권한을 허용한다. 거부하거나 앱/채널 알림을 꺼 두면 표시가 제한된다. 토큰 발급 여부와 표시는 별개다. 시스템의 **강제 중지** 이후에는 앱을 수동 실행한 다음 검증한다. 최근 앱에서 스와이프, OS의 일반 프로세스 정리, 설정에서 강제 중지는 구분한다. 절전·제조사 정책·네트워크·FCM 보관 기한에 따라 즉시 전달을 보장할 수 없다. high 우선순위는 시급하고 사용자에게 실제 표시할 메시지에 사용한다.

## 기기 검증 순서

1. Google Play 서비스가 있는 Android 기기 또는 Google APIs 이미지에 실제 프로젝트를 설정한 앱을 설치한다. 서버에서 해당 설치의 테스트 토큰을 확보한다.
2. 앱 화면 활성 → 홈 버튼으로 백그라운드 → 백그라운드에서 `adb shell am kill <applicationId>`로 일반 프로세스 정리의 세 상태에서 두 예제 및 notification-only를 각각 보낸다. 트레이, 탭 이동과 중복 표시 여부를 위 표와 비교한다.
3. 같은 id의 data-only를 제목을 바꾸어 두 번 보낸다. 두 번째 문구로 한 항목이 남아야 한다. 다른 id 두 개는 각각 자기 내용을 연다.
4. API 33 이상에서 허용·거부, 앱/채널 차단, 재허용을 시험한다. 제한 중에는 표시되지 않고 재허용 후 **새로 발송한** 알림이 보여야 한다.
5. 강제 중지, 다시 실행, 네트워크 복구 후 각각 새 고유 ID로 발송한다. 권한, 앱 상태, 메시지 종류, 탭 결과만 기록하고 실제 토큰을 이슈나 로그에 올리지 않는다.

[Firebase Android 수신 동작](https://firebase.google.com/docs/cloud-messaging/android/receive-messages) · [전달 우선순위](https://firebase.google.com/docs/cloud-messaging/android-message-priority) · [Android 알림 권한](https://developer.android.com/develop/ui/views/notifications/notification-permission)
