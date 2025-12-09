# 프로젝트 현황 (Project Status)

> 마지막 업데이트: 2025-11-30

---

## 1. 프로젝트 개요

**프로젝트명**: 시니어케어 (SeniorCare)
**목적**: 노인 안전 케어 Android 앱 (부모용 + 보호자용)
**제약사항**:
- Java + Android XML만 사용 (Kotlin, Jetpack Compose 금지)
- 온디바이스 처리 우선
- VSCode 환경 지원

---

## 2. 프로젝트 구조

```
c:\Users\HS\Desktop\android\
│
├── docs/                          # 문서
│   ├── README.md                  # 프로젝트 개요
│   ├── ARCHITECTURE.md            # 시스템 아키텍처
│   ├── FEATURES.md                # 기능 명세
│   ├── API_SPEC.md                # API 설계
│   ├── DATABASE.md                # DB 설계
│   ├── VSCODE_SETUP.md            # VSCode 설정 가이드
│   ├── USER_SETUP_GUIDE.md        # 사용자 설정 가이드
│   └── PROJECT_STATUS.md          # 현재 문서
│
├── client/
│   ├── common/                    # 공통 모듈 ✅ 완료
│   ├── parent-app/                # 부모(시니어) 앱 ✅ 완료
│   └── child-app/                 # 자녀(보호자) 앱 ✅ 완료
│
├── build.gradle                   # 루트 빌드 설정
├── settings.gradle                # 멀티모듈 설정
├── gradle.properties              # Gradle 속성
├── gradlew.bat                    # Gradle Wrapper (Windows)
└── local.properties               # 로컬 설정 (API 키)
```

---

## 3. 완료된 작업

### 3.1 Common 모듈 (`client/common/`)

| 파일 | 설명 |
|------|------|
| `model/User.java` | 사용자 엔티티 |
| `model/Location.java` | 위치 엔티티 |
| `model/Medication.java` | 복약 엔티티 |
| `model/Alert.java` | 알림 엔티티 |
| `model/SafeZone.java` | 안전구역 엔티티 |
| `network/ApiService.java` | 백엔드 API 인터페이스 |
| `network/ApiClient.java` | Retrofit 클라이언트 |
| `network/AirKoreaService.java` | 에어코리아 API 인터페이스 ✅ |
| `network/AirKoreaClient.java` | 에어코리아 클라이언트 ✅ |
| `network/request/*` | API 요청 모델들 |
| `network/response/*` | API 응답 모델들 |
| `network/response/AirQualityResponse.java` | 대기질 응답 모델 ✅ |
| `util/Constants.java` | 상수 정의 |
| `util/PreferenceManager.java` | SharedPreferences 관리 |
| `database/Converters.java` | Room TypeConverters |

### 3.2 Parent App (`client/parent-app/`)

**Activity 클래스:**
| 파일 | 설명 | 상태 |
|------|------|------|
| `MainActivity.java` | 메인 화면 (SOS 버튼) | ✅ 완료 |
| `LoginActivity.java` | 로그인 | ✅ 완료 |
| `RegisterActivity.java` | 회원가입 | ✅ 완료 |
| `SOSActivity.java` | SOS 긴급 화면 | ✅ 완료 |
| `MedicationActivity.java` | 복약 관리 | ✅ 완료 |
| `SettingsActivity.java` | 설정 | ✅ 완료 |
| `FallDetectedActivity.java` | 낙상 감지 확인 | ✅ 완료 |

**Service 클래스:**
| 파일 | 설명 | 상태 |
|------|------|------|
| `LocationService.java` | 위치 추적 (Foreground) | ✅ 완료 |
| `FallDetectionService.java` | 낙상 감지 (가속도 센서) | ✅ 완료 |
| `InactivityService.java` | 무활동 감지 (WorkManager) | ✅ 완료 |
| `WeatherAlertService.java` | 날씨/미세먼지 알림 | ✅ 완료 |

**Receiver 클래스:**
| 파일 | 설명 | 상태 |
|------|------|------|
| `SmsReceiver.java` | 스미싱 감지 | ✅ 완료 |
| `MedicationAlarmReceiver.java` | 복약 알림 | ✅ 완료 |
| `BootReceiver.java` | 부팅 시 서비스 재시작 | ✅ 완료 |

**레이아웃:**
- `activity_main.xml`, `activity_login.xml`, `activity_register.xml`
- `activity_sos.xml`, `activity_medication.xml`, `activity_settings.xml`
- `activity_fall_detected.xml`, `dialog_add_medication.xml`, `item_medication.xml`

**리소스:**
- `values/strings.xml` - 한글 문자열
- `values/colors.xml` - 색상 정의
- `values/themes.xml` - Material 테마
- `drawable/` - 아이콘들 (ic_back, ic_location, ic_shield 등)

### 3.3 Child App (`client/child-app/`)

**Activity 클래스:**
| 파일 | 설명 | 상태 |
|------|------|------|
| `MainActivity.java` | 메인 (부모 목록) | ✅ 완료 |
| `LoginActivity.java` | 로그인 | ✅ 완료 |
| `ParentDetailActivity.java` | 부모 상세 정보 | ✅ 완료 |
| `RegisterActivity.java` | 회원가입 | ✅ 완료 |
| `LinkParentActivity.java` | 부모 연결 (코드 입력) | ✅ 완료 |
| `LocationMapActivity.java` | 위치 지도 (Google Maps) | ✅ 완료 |
| `AlertDetailActivity.java` | 알림 상세 | ✅ 완료 |
| `SettingsActivity.java` | 설정 | ✅ 완료 |

**Service 클래스:**
| 파일 | 설명 | 상태 |
|------|------|------|
| `FCMService.java` | Firebase 푸시 알림 | ✅ 완료 |

**레이아웃:**
- `activity_main.xml`, `activity_login.xml`, `activity_parent_detail.xml`
- `activity_register.xml`, `activity_link_parent.xml`, `activity_location_map.xml`
- `activity_alert_detail.xml`, `activity_settings.xml`
- `item_parent.xml`

---

## 4. API 키 현황

### 4.1 에어코리아 API ✅ 발급완료

```
End Point: https://apis.data.go.kr/B552584/ArpltnInforInqireSvc
API Key (Decoding): xHGx4P15GgATiOVRGyyytCwIyrAlPUrOh292IXsZYerAtM8a7a4Zq4eCqy1seWU5mswewCeoAMw/A5W+9xATIQ==
활용기간: 2025-11-30 ~ 2027-11-30
```

**사용 가능 기능:**
1. 측정소별 실시간 측정정보 조회
2. 시도별 실시간 측정정보 조회
3. 대기질 예보통보 조회
4. 초미세먼지 주간예보 조회
5. 통합대기환경지수 나쁨 이상 측정소 목록조회

### 4.2 기상청 단기예보 API ❌ 미발급

**신청 필요:**
- 공공데이터포털 → "기상청_단기예보" 검색 → 활용 신청

**필요한 데이터:**
- 기온 (TMP) → 한파/폭염 알림
- 강수확률 (POP) → 비 예보
- 풍속 (WSD) → 강풍 주의

### 4.3 Firebase ❌ 미설정

**필요 작업:**
1. Firebase Console에서 프로젝트 생성
2. `google-services.json` 다운로드
3. 각 앱 폴더에 배치

### 4.4 Google Maps API ❌ 미발급

**필요 작업:**
1. Google Cloud Console에서 API 키 발급
2. `local.properties`에 `MAPS_API_KEY` 추가

---

## 5. 미완료 작업 (TODO)

### 5.1 필수 - 사용자 작업

| 작업 | 설명 |
|------|------|
| Firebase 설정 | 프로젝트 생성, google-services.json 배치 |
| Google Maps API | API 키 발급, local.properties 설정 |
| Android Studio | 프로젝트 열어서 Gradle Sync |

### 5.2 백엔드 서버 구현

현재 앱은 API 호출 코드만 있고 실제 서버가 없음:
- 인증 API (로그인/회원가입)
- 위치 API (저장/조회)
- 알림 API (전송/이력)
- FCM 서버 (푸시 발송)

---

## 6. 주요 파일 경로

### Gradle 설정
```
build.gradle (root)         - 버전 관리
settings.gradle             - 모듈 정의
client/common/build.gradle  - 공통 모듈
client/parent-app/build.gradle
client/child-app/build.gradle
```

### API 키 설정 위치
```
local.properties            - MAPS_API_KEY
AirKoreaClient.java         - 에어코리아 API_KEY (하드코딩됨)
Constants.java              - BASE_URL 등
```

### AndroidManifest
```
client/parent-app/src/main/AndroidManifest.xml
client/child-app/src/main/AndroidManifest.xml
```

---

## 7. 빌드 방법

```bash
# Android Studio에서 열기 권장
# 또는 터미널에서:

# Gradle Wrapper 다운로드 (Android Studio가 자동 생성)
# 직접 실행 시:
gradlew.bat :client:parent-app:assembleDebug
gradlew.bat :client:child-app:assembleDebug
```

---

## 8. 다음 단계 권장 순서

1. **Firebase 프로젝트 설정** (FCM 푸시용)
   - Firebase Console에서 프로젝트 생성
   - google-services.json 다운로드 및 각 앱 폴더에 배치

2. **Google Maps API 발급** (위치 표시용)
   - Google Cloud Console에서 API 키 발급
   - local.properties에 MAPS_API_KEY 추가

3. **Android Studio에서 프로젝트 열고 Gradle Sync**
   - gradle-wrapper.jar 자동 생성
   - 의존성 다운로드

4. **백엔드 서버 구현** (또는 Firebase로 대체)
   - 인증 API (JWT 기반)
   - 위치 저장/조회 API
   - 알림 전송 API
   - FCM 푸시 서버

5. **테스트 및 디버깅**
   - 에뮬레이터 또는 실제 디바이스에서 앱 실행
   - 각 기능 테스트
   - 버그 수정
