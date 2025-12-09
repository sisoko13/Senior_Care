# 사용자 수동 설정 가이드

프로젝트를 실행하기 전에 아래 항목들을 순서대로 완료해야 합니다.

---

## 1. 필수 사전 설정 (반드시 완료)

### 1.1 Android Studio SDK 설치

1. Android Studio 설치 ([다운로드](https://developer.android.com/studio))
2. SDK Manager에서 설치:
   - Android 14.0 (API 34)
   - Android 8.0 (API 26)
   - Android SDK Build-Tools
   - Android Emulator
   - Android SDK Platform-Tools
   - Google Play services

### 1.2 JDK 17 설치

- [Adoptium JDK 17](https://adoptium.net/) 설치
- 환경 변수 설정:
  ```powershell
  setx JAVA_HOME "C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot" /M
  ```

### 1.3 환경 변수 설정

```powershell
# ANDROID_HOME 설정
setx ANDROID_HOME "C:\Users\{사용자명}\AppData\Local\Android\Sdk" /M

# Path에 추가
setx PATH "%PATH%;%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\emulator" /M
```

---

## 2. Firebase 프로젝트 설정 (필수)

### 2.1 Firebase 프로젝트 생성

1. [Firebase Console](https://console.firebase.google.com/) 접속
2. 프로젝트 추가 → "SeniorCare" 이름으로 생성
3. Google Analytics 활성화 (권장)

### 2.2 Android 앱 등록

**Parent App 등록:**
1. "Android 앱 추가" 클릭
2. 패키지 이름: `com.seniorcare.parent`
3. 앱 닉네임: `시니어케어 (부모용)`
4. `google-services.json` 다운로드
5. 파일을 `client/parent-app/` 폴더에 저장

**Child App 등록:**
1. "Android 앱 추가" 클릭
2. 패키지 이름: `com.seniorcare.child`
3. 앱 닉네임: `시니어케어 (보호자용)`
4. `google-services.json` 다운로드
5. 파일을 `client/child-app/` 폴더에 저장

### 2.3 Firebase Cloud Messaging 활성화

1. Firebase Console → 프로젝트 설정 → Cloud Messaging
2. Cloud Messaging API 활성화

---

## 3. Google Maps API 설정 (필수)

### 3.1 API 키 생성

1. [Google Cloud Console](https://console.cloud.google.com/) 접속
2. 프로젝트 생성 또는 선택
3. "API 및 서비스" → "라이브러리"
4. "Maps SDK for Android" 검색 후 활성화
5. "사용자 인증 정보" → "사용자 인증 정보 만들기" → "API 키"
6. API 키 복사

### 3.2 API 키 적용

`local.properties` 파일에 추가:
```properties
MAPS_API_KEY=여기에_발급받은_API_키_입력
```

또는 각 앱의 `AndroidManifest.xml`에서 직접 수정:
```xml
<meta-data
    android:name="com.google.android.geo.API_KEY"
    android:value="여기에_발급받은_API_키_입력" />
```

---

## 4. 공공 데이터 API 키 발급 (날씨/미세먼지 알림용)

### 4.1 에어코리아 API 키 발급

1. [공공데이터포털](https://www.data.go.kr/) 회원가입
2. "한국환경공단_에어코리아_대기오염정보" 검색
3. 활용 신청 후 API 키 발급

### 4.2 기상청 단기예보 API 키 발급

1. [공공데이터포털](https://www.data.go.kr/) 접속
2. "기상청_단기예보" 검색
3. 활용 신청 후 API 키 발급

### 4.3 API 키 적용

앱 내 설정에서 입력하거나, `Constants.java`에 추가:
```java
public static final String AIRKOREA_API_KEY = "발급받은_키";
public static final String WEATHER_API_KEY = "발급받은_키";
```

---

## 5. 서버 설정 (선택 - 서버 구현 시)

### 5.1 백엔드 서버 URL 설정

`client/common/src/main/java/com/seniorcare/common/util/Constants.java` 수정:
```java
public static final String BASE_URL = "https://your-server-url.com/api/";
```

### 5.2 서버 구현 필요 항목

| 엔드포인트 | 설명 |
|-----------|------|
| POST /auth/login | 로그인 |
| POST /auth/register | 회원가입 |
| POST /location | 위치 업데이트 |
| POST /alerts | 긴급 알림 전송 |
| GET /users/{id} | 사용자 정보 조회 |
| POST /fcm/register | FCM 토큰 등록 |

---

## 6. 에뮬레이터 설정

### 6.1 AVD 생성

1. Android Studio → Tools → Device Manager
2. "Create Device" 클릭
3. 권장 설정:
   - Device: Pixel 6
   - System Image: API 34 (Android 14)
   - RAM: 2048MB 이상

### 6.2 에뮬레이터 실행 테스트

```bash
# 에뮬레이터 목록 확인
emulator -list-avds

# 에뮬레이터 실행
emulator -avd Pixel_6_API_34
```

---

## 7. 빌드 및 실행

### 7.1 프로젝트 빌드

```bash
# 프로젝트 루트에서
./gradlew clean build
```

### 7.2 개별 앱 빌드

```bash
# Parent App
./gradlew :client:parent-app:assembleDebug

# Child App
./gradlew :client:child-app:assembleDebug
```

### 7.3 APK 설치

```bash
# 에뮬레이터에 설치
adb install client/parent-app/build/outputs/apk/debug/parent-app-debug.apk
adb install client/child-app/build/outputs/apk/debug/child-app-debug.apk
```

---

## 8. 테스트 체크리스트

### 8.1 Parent App 테스트

- [ ] 회원가입/로그인
- [ ] SOS 버튼 롱프레스 (2초)
- [ ] 위치 서비스 시작
- [ ] 낙상 감지 서비스 시작
- [ ] 복약 알림 등록
- [ ] 설정 화면 동작

### 8.2 Child App 테스트

- [ ] 회원가입/로그인
- [ ] 부모 연결
- [ ] 부모 상태 조회
- [ ] 푸시 알림 수신
- [ ] 지도에서 위치 확인

---

## 9. 문제 해결

### 9.1 Gradle Sync 실패

```bash
./gradlew --stop
./gradlew clean build --refresh-dependencies
```

### 9.2 Firebase 초기화 오류

- `google-services.json` 파일 위치 확인
- 패키지명 일치 확인

### 9.3 Maps API 오류

- API 키가 올바른지 확인
- Google Cloud Console에서 Maps SDK 활성화 확인
- API 키 제한 설정 확인 (Android 앱 제한)

---

## 10. 추가 개발 필요 항목

### 10.1 서버 구현 필요

| 기능 | 설명 | 우선순위 |
|-----|------|---------|
| 인증 API | 로그인/회원가입/토큰 갱신 | 높음 |
| 위치 API | 실시간 위치 저장/조회 | 높음 |
| 알림 API | 긴급 알림 전송/이력 조회 | 높음 |
| FCM 서버 | 푸시 알림 발송 | 높음 |
| 사용자 연결 API | 부모-자녀 연결 | 중간 |
| 복약 API | 복약 정보 동기화 | 중간 |
| 안전구역 API | Geofencing 데이터 관리 | 낮음 |

### 10.2 앱 추가 구현 필요

| 기능 | 설명 | 파일 |
|-----|------|------|
| 안전구역 설정 | 지도에서 안전구역 설정 | SafeZoneActivity.java |
| 부모 연결 | 코드 기반 연결 | LinkParentActivity.java |
| 위치 지도 | 부모 위치 실시간 표시 | LocationMapActivity.java |
| 알림 상세 | 알림 상세 정보 표시 | AlertDetailActivity.java |

---

## 요약: 최소 실행 요구사항

1. ✅ JDK 17 설치
2. ✅ Android SDK 설치 (Android Studio)
3. ✅ Firebase 프로젝트 생성 및 `google-services.json` 배치
4. ✅ Google Maps API 키 발급 및 적용
5. ✅ 에뮬레이터 생성

위 5가지 항목을 완료하면 앱 빌드 및 기본 실행이 가능합니다.
