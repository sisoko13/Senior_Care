# 시니어케어 (SeniorCare) 프로젝트 문서

## 프로젝트 개요

### 프로젝트명
**시니어케어 (SeniorCare)** - 어르신 안전 관리 Android 애플리케이션

### 팀 구성
- **팀장**: 이석호
- **팀원**: 최현식, 고운별

### 프로젝트 기간
2025년 개발 진행

---

## 1. 제안서 발표, 중간 발표 내용을 모두 포함하고 개발 결과, 시연까지 담음

### 1.1 프로젝트 배경 및 필요성

#### 사회적 배경
- 한국 고령화 사회 진입 (65세 이상 인구 증가)
- 독거 노인 가구 증가
- 어르신 안전사고 증가 (낙상, 치매로 인한 실종 등)
- 가족 구성원의 어르신 돌봄 부담 증가

#### 기술적 배경
- 스마트폰 보급률 증가
- IoT 및 센서 기술 발달
- 실시간 위치 추적 기술 활용 가능
- Firebase를 통한 실시간 데이터 동기화 가능

### 1.2 프로젝트 목표

1. **실시간 안전 모니터링**: 어르신의 위치와 상태를 실시간으로 파악
2. **긴급 상황 대응**: SOS 기능으로 즉각적인 도움 요청 가능
3. **건강 관리 지원**: 복약 관리 및 건강 상태 모니터링
4. **보호자 안심**: 자녀/보호자가 언제든지 부모님 상태 확인 가능

### 1.3 주요 기능

#### 부모님(어르신) 앱
1. **SOS 긴급 호출**
   - 한 번의 터치로 긴급 상황 알림
   - 자동으로 현재 위치 전송
   - 보호자에게 실시간 알림

2. **안전 구역 설정**
   - 안전 지역(집, 병원 등) 설정
   - 안전 구역 이탈 시 자동 알림

3. **복약 알림**
   - 복용 시간 알림
   - 복약 기록 자동 저장

4. **낙상 감지**
   - 센서를 통한 낙상 자동 감지
   - 자동 SOS 발송

#### 자녀(보호자) 앱
1. **실시간 위치 확인**
   - Google Maps를 통한 부모님 위치 표시
   - 안전 구역 설정 및 관리

2. **알림 모니터링**
   - SOS, 낙상, 구역 이탈 등 모든 알림 수신
   - 긴급도에 따른 알림 분류

3. **복약 현황 확인**
   - 복약 준수율 확인
   - 미복약 알림 수신

4. **활동 이력 조회**
   - 최근 30일 활동 기록
   - 알림 내역 확인

---

## 2. 제안 앱의 주제 및 목적

### 2.1 앱 주제
**어르신 안전 및 건강 관리 통합 플랫폼**

### 2.2 핵심 가치
1. **안전**: 실시간 위치 추적 및 긴급 상황 대응
2. **건강**: 복약 관리 및 건강 상태 모니터링
3. **안심**: 가족 간 실시간 연결로 안심 제공
4. **편의**: 직관적인 UI로 어르신도 쉽게 사용 가능

### 2.3 목적
- 어르신의 독립적인 생활 지원
- 가족의 돌봄 부담 경감
- 긴급 상황 발생 시 신속한 대응 가능
- 건강 관리를 통한 삶의 질 향상

---

## 3. 기존 유사 앱의 사전조사

### 3.1 국내 경쟁 앱

#### 3.1.1 효도폰 앱
- **장점**: 간단한 UI, 통화 기능 중심
- **단점**: 위치 추적 정확도 낮음, 복약 관리 미흡

#### 3.1.2 시니어케어 (타사)
- **장점**: 다양한 기능 제공
- **단점**: 복잡한 사용법, 어르신 접근성 낮음

### 3.2 해외 경쟁 앱

#### 3.2.1 Life360
- **장점**: 정확한 GPS 추적, 가족 그룹 관리
- **단점**: 한국어 미지원, 국내 환경 미최적화

#### 3.2.2 Medisafe
- **장점**: 뛰어난 복약 관리 기능
- **단점**: 위치 추적 기능 없음, 어르신 특화 기능 부족

### 3.3 차별점

본 프로젝트의 **시니어케어**는:
1. **한국 어르신 특화**: 국내 사용자 환경에 최적화
2. **통합 솔루션**: 위치 추적 + 건강 관리 + 긴급 대응
3. **접근성**: 큰 글씨, 간단한 UI
4. **실시간 동기화**: Firebase 기반 즉각적인 데이터 공유
5. **무료 서비스**: 부담 없는 이용

---

## 4. 제안 앱의 필요성(차별화)

### 4.1 기술적 차별화

#### 4.1.1 Firebase 실시간 동기화
```
- Firestore: 실시간 데이터베이스로 즉각적인 정보 공유
- Firebase Auth: 안전한 사용자 인증 (익명 인증 지원)
- FCM: 실시간 푸시 알림
```

#### 4.1.2 Google Maps API 통합
```
- 정확한 위치 추적
- 안전 구역 시각화
- 최적화된 경로 표시
```

### 4.2 사용자 경험 차별화

#### 어르신 친화적 디자인
- **큰 글씨**: 가독성 향상
- **단순한 네비게이션**: 3-4개 메인 기능만 노출
- **명확한 색상**: 빨강(긴급), 초록(정상) 등 직관적 구분
- **음성 안내**: (향후 추가 예정)

#### 보호자 편의성
- **대시보드 뷰**: 한눈에 부모님 상태 파악
- **알림 우선순위**: 긴급도에 따른 알림 분류
- **이력 조회**: 최근 30일 활동 패턴 분석

### 4.3 비즈니스 차별화

1. **무료 기본 서비스**: 핵심 기능 무료 제공
2. **확장 가능성**:
   - 프리미엄 기능 (건강 데이터 분석, AI 추천)
   - 병원/요양원 연계 서비스
   - 지역 커뮤니티 연결

---

## 5. 레이아웃 구성 및 필수 기능 소개

### 5.1 부모님 앱 (Parent App)

#### 5.1.1 메인 화면
```
┌─────────────────────────────┐
│   시니어케어 (부모님)        │
├─────────────────────────────┤
│                             │
│   [  SOS 긴급 호출  ]       │  <- 큰 빨간 버튼
│                             │
│   ┌─────┐  ┌─────┐         │
│   │위치 │  │복약 │         │
│   │전송 │  │알림 │         │
│   └─────┘  └─────┘         │
│                             │
│   ┌─────────────────┐       │
│   │ 현재 상태: 정상  │       │
│   │ 마지막 위치 전송 │       │
│   │ 2시간 전        │       │
│   └─────────────────┘       │
│                             │
└─────────────────────────────┘
```

#### 5.1.2 주요 기능
1. **SOS 버튼**:
   - 크기: 화면의 1/3
   - 색상: 빨강 (#F44336)
   - 기능: 한 번 터치로 즉시 보호자에게 알림 + 위치 전송

2. **위치 전송**:
   - GPS 기반 실시간 위치
   - 배터리 최적화 (5분 간격 업데이트)

3. **복약 알림**:
   - 설정 시간에 알림
   - 복용 확인 버튼

### 5.2 자녀 앱 (Child App)

#### 5.2.1 메인 대시보드
```
┌─────────────────────────────┐
│  최현식님 ▼         [설정]  │
├─────────────────────────────┤
│ 연결된 부모님                │
│                             │
│ ┌─────────────────────────┐ │
│ │ 🟢 엄마 (이석호)         │ │
│ │ 상태: 정상               │ │
│ │ 위치: 서울시 강남구...   │ │
│ │                         │ │
│ │ [위치확인] [복약현황]   │ │
│ └─────────────────────────┘ │
│                             │
│ 최근 알림                    │
│ ┌─────────────────────────┐ │
│ │ 🔴 SOS 발생 - 1시간 전  │ │
│ │ 📍 안전구역 이탈 - 3시간│ │
│ └─────────────────────────┘ │
│                             │
│ [+] 부모님 추가             │
└─────────────────────────────┘
```

#### 5.2.2 위치 확인 화면
```
┌─────────────────────────────┐
│  ← 엄마 위치                │
├─────────────────────────────┤
│                             │
│   ┌─────────────────────┐   │
│   │                     │   │
│   │   Google Map        │   │
│   │                     │   │
│   │       📍           │   │
│   │    (현재위치)       │   │
│   │                     │   │
│   │   ○ 안전구역        │   │
│   │                     │   │
│   └─────────────────────┘   │
│                             │
│ 📍 서울시 강남구 테헤란로... │
│ 🕐 2분 전 업데이트          │
│                             │
│ [안전구역 설정]             │
└─────────────────────────────┘
```

#### 5.2.3 복약 현황 화면
```
┌─────────────────────────────┐
│  ← 엄마 복약 현황           │
├─────────────────────────────┤
│ 이번 주 복약률: 85%         │
│ ▓▓▓▓▓▓▓▓▓░░░ 85%          │
│                             │
│ 오늘 복약                    │
│ ✅ 아침 약 (09:00) - 완료   │
│ ⏰ 점심 약 (12:00) - 예정   │
│ ⬜ 저녁 약 (18:00) - 대기   │
│                             │
│ 이번 주 기록                 │
│ 월 ✅✅⬜  화 ✅✅✅        │
│ 수 ✅⬜✅  목 ✅✅✅        │
│ 금 ✅✅⬜  토 ⬜⬜⬜        │
│ 일 ⬜⬜⬜                   │
│                             │
└─────────────────────────────┘
```

#### 5.2.4 활동 이력 화면
```
┌─────────────────────────────┐
│  ← 엄마 활동 이력           │
├─────────────────────────────┤
│ 최근 30일                    │
│                             │
│ 2025-01-15 14:30           │
│ 🔴 SOS 알림                 │
│ 위치: 서울시 강남구...      │
│ [해결됨]                    │
│                             │
│ 2025-01-15 09:15           │
│ 📍 안전구역 이탈            │
│ 위치: 서울시 서초구...      │
│                             │
│ 2025-01-14 18:00           │
│ 💊 복약 미준수              │
│ 저녁 약 복용 안 함          │
│                             │
│ 2025-01-14 10:30           │
│ 🌡️ 날씨 알림               │
│ 폭염 주의보                 │
│                             │
└─────────────────────────────┘
```

### 5.3 필수 기능 상세

#### 5.3.1 인증 및 회원가입
- Firebase Authentication
- 전화번호 기반 회원가입
- 익명 인증 지원 (테스트용)

#### 5.3.2 연결 관리
- QR 코드 스캔으로 부모-자녀 연결
- 연결 코드 입력 방식 지원
- 다중 보호자 지원

#### 5.3.3 실시간 알림
- Firebase Cloud Messaging (FCM)
- 알림 타입:
  - 🔴 SOS (최우선)
  - 🚨 낙상 감지
  - 📍 안전구역 이탈/진입
  - 💊 복약 미준수
  - 🌡️ 날씨 경고

---

## 6. 구현 결과 및 시연 (동영상, 에뮬레이터, 실제 폰 등 준비)

### 6.1 개발 환경

#### 6.1.1 기술 스택
```
- 언어: Java
- 개발 도구: Android Studio 2024.2
- 최소 SDK: Android 8.0 (API 26)
- 타겟 SDK: Android 14 (API 34)
- 빌드 시스템: Gradle 8.13
```

#### 6.1.2 주요 라이브러리
```gradle
dependencies {
    // Firebase
    implementation 'com.google.firebase:firebase-auth:22.3.1'
    implementation 'com.google.firebase:firebase-firestore:24.10.1'
    implementation 'com.google.firebase:firebase-messaging:23.4.0'

    // Google Maps
    implementation 'com.google.android.gms:play-services-maps:18.2.0'
    implementation 'com.google.android.gms:play-services-location:21.1.0'

    // UI Components
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
    implementation 'com.google.android.material:material:1.11.0'

    // Room Database
    implementation 'androidx.room:room-runtime:2.6.1'
    annotationProcessor 'androidx.room:room-compiler:2.6.1'
}
```

### 6.2 프로젝트 구조

```
android/
├── client/
│   ├── parent-app/          # 부모님(어르신) 앱
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/seniorcare/parent/
│   │   │   │   │   ├── ui/
│   │   │   │   │   │   ├── activity/
│   │   │   │   │   │   │   ├── MainActivity.java
│   │   │   │   │   │   │   ├── SOSActivity.java
│   │   │   │   │   │   │   ├── LocationActivity.java
│   │   │   │   │   │   │   └── MedicationActivity.java
│   │   │   │   │   │   └── adapter/
│   │   │   │   │   ├── service/
│   │   │   │   │   │   ├── LocationService.java
│   │   │   │   │   │   ├── FCMService.java
│   │   │   │   │   │   └── FallDetectionService.java
│   │   │   │   │   └── util/
│   │   │   │   └── res/
│   │   │   │       ├── layout/
│   │   │   │       ├── values/
│   │   │   │       └── drawable/
│   │   └── build.gradle
│   │
│   ├── child-app/           # 자녀(보호자) 앱
│   │   ├── src/
│   │   │   ├── main/
│   │   │   │   ├── java/com/seniorcare/child/
│   │   │   │   │   ├── ui/
│   │   │   │   │   │   ├── activity/
│   │   │   │   │   │   │   ├── MainActivity.java
│   │   │   │   │   │   │   ├── ParentDetailActivity.java
│   │   │   │   │   │   │   ├── LocationMapActivity.java
│   │   │   │   │   │   │   ├── MedicationHistoryActivity.java
│   │   │   │   │   │   │   ├── ActivityHistoryActivity.java
│   │   │   │   │   │   │   └── AlertDetailActivity.java
│   │   │   │   │   │   └── adapter/
│   │   │   │   │   │       ├── ParentListAdapter.java
│   │   │   │   │   │       ├── AlertAdapter.java
│   │   │   │   │   │       └── ActivityAlertAdapter.java
│   │   │   │   │   └── service/
│   │   │   │   │       └── FCMService.java
│   │   │   │   └── res/
│   │   └── build.gradle
│   │
│   └── common/              # 공통 모듈
│       ├── src/main/java/com/seniorcare/common/
│       │   ├── model/
│       │   │   ├── User.java
│       │   │   ├── Alert.java
│       │   │   ├── Location.java
│       │   │   ├── Medication.java
│       │   │   └── MedicationRecord.java
│       │   ├── firebase/
│       │   │   ├── FirebaseAuthManager.java
│       │   │   └── FirebaseDataManager.java
│       │   ├── network/
│       │   └── util/
│       │       └── PreferenceManager.java
│       └── build.gradle
│
├── build.gradle
├── settings.gradle
├── gradle.properties
└── local.properties
```

### 6.3 주요 구현 내용

#### 6.3.1 Firebase 인증 시스템

**FirebaseAuthManager.java**
```java
public class FirebaseAuthManager {
    private final FirebaseAuth auth;

    // 익명 인증 자동 로그인
    public void ensureAuthentication(AuthCallback callback) {
        if (auth.getCurrentUser() == null) {
            auth.signInAnonymously()
                .addOnSuccessListener(result -> callback.onSuccess())
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
        } else {
            callback.onSuccess();
        }
    }

    // 전화번호 기반 회원가입
    public void register(String phoneNumber, String password,
                        String name, String userType, RegisterCallback callback) {
        String email = phoneNumberToEmail(phoneNumber);
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user = auth.getCurrentUser();
                    // Firestore에 사용자 정보 저장
                    saveUserData(user, name, userType, callback);
                }
            });
    }
}
```

#### 6.3.2 실시간 위치 추적

**LocationService.java**
```java
public class LocationService extends Service {
    private FusedLocationProviderClient fusedLocationClient;
    private LocationCallback locationCallback;

    @Override
    public void onCreate() {
        super.onCreate();
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // 5분마다 위치 업데이트
        LocationRequest locationRequest = LocationRequest.create()
            .setInterval(5 * 60 * 1000)  // 5분
            .setPriority(LocationRequest.PRIORITY_HIGH_ACCURACY);

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(LocationResult result) {
                Location location = result.getLastLocation();
                uploadLocationToFirestore(location);
                checkSafeZone(location);
            }
        };
    }

    private void uploadLocationToFirestore(Location location) {
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        Map<String, Object> data = new HashMap<>();
        data.put("userId", getCurrentUserId());
        data.put("latitude", location.getLatitude());
        data.put("longitude", location.getLongitude());
        data.put("timestamp", System.currentTimeMillis());

        firestore.collection("locations").add(data);
    }
}
```

#### 6.3.3 SOS 긴급 알림

**SOSActivity.java**
```java
public class SOSActivity extends AppCompatActivity {

    private void sendSOSAlert() {
        // 현재 위치 가져오기
        fusedLocationClient.getLastLocation()
            .addOnSuccessListener(location -> {
                // Firestore에 SOS 알림 저장
                Alert alert = new Alert();
                alert.setAlertType(Alert.TYPE_SOS);
                alert.setParentId(getCurrentUserId());
                alert.setLatitude(location.getLatitude());
                alert.setLongitude(location.getLongitude());
                alert.setTimestamp(System.currentTimeMillis());
                alert.setMessage("SOS 긴급 호출");

                firestore.collection("alerts")
                    .add(alert)
                    .addOnSuccessListener(doc -> {
                        // FCM으로 보호자에게 즉시 알림
                        sendFCMNotification(alert);
                        Toast.makeText(this, "긴급 알림 전송 완료",
                                     Toast.LENGTH_SHORT).show();
                    });
            });
    }
}
```

#### 6.3.4 복약 관리

**MedicationHistoryActivity.java**
```java
public class MedicationHistoryActivity extends AppCompatActivity {

    private void loadMedicationRecords() {
        firestore.collection("medication_records")
            .whereEqualTo("userId", parentId)
            .get()
            .addOnSuccessListener(querySnapshot -> {
                List<MedicationRecord> records = new ArrayList<>();
                int takenCount = 0;
                int totalCount = 0;

                // 이번 주 데이터 필터링 (클라이언트 측)
                long weekStart = getWeekStartTimestamp();

                for (DocumentSnapshot doc : querySnapshot.getDocuments()) {
                    MedicationRecord record = doc.toObject(MedicationRecord.class);
                    if (record.getTimestamp() >= weekStart) {
                        records.add(record);
                        totalCount++;
                        if (record.isTaken()) {
                            takenCount++;
                        }
                    }
                }

                // 복약률 계산
                int compliance = totalCount > 0 ?
                               (takenCount * 100 / totalCount) : 0;
                binding.tvCompliance.setText(compliance + "%");

                adapter.setRecords(records);
            });
    }
}
```

### 6.4 구현 결과

#### 6.4.1 완성된 기능 목록

**부모님 앱 (Parent App)**
- ✅ 회원가입 및 로그인
- ✅ SOS 긴급 호출
- ✅ 실시간 위치 전송
- ✅ 복약 알림 수신
- ✅ FCM 푸시 알림
- ✅ 백그라운드 위치 추적

**자녀 앱 (Child App)**
- ✅ 회원가입 및 로그인
- ✅ 부모님 연결 관리
- ✅ 실시간 위치 확인 (Google Maps)
- ✅ 복약 현황 조회 및 통계
- ✅ 활동 이력 조회 (최근 30일)
- ✅ 알림 수신 및 관리
- ✅ Firebase 익명 인증 자동 로그인

**Firebase 백엔드**
- ✅ Firestore 데이터베이스 구조
- ✅ Firestore 보안 규칙 설정
- ✅ Firebase Authentication (익명 + 이메일)
- ✅ Firebase Cloud Messaging (FCM)

#### 6.4.2 해결한 주요 이슈

**이슈 1: Firestore PERMISSION_DENIED**
```
문제: Firestore 접근 시 권한 거부 오류
원인: Firebase Auth 인증 없이 Firestore 접근
해결: MainActivity에 익명 인증 자동 로그인 추가
```

**이슈 2: Firestore Composite Index**
```
문제: 복합 쿼리 시 인덱스 필요 오류
원인: whereEqualTo + whereGreaterThan + orderBy 조합
해결: 클라이언트 측 필터링으로 변경하여 인덱스 불필요
```

**이슈 3: 위치 권한 관리**
```
문제: Android 10+ 백그라운드 위치 권한
해결: 포그라운드 서비스로 위치 추적 구현
```

### 6.5 시연 준비

#### 6.5.1 에뮬레이터 시연
```
기기: Pixel 5 API 34 (Android 14)
해상도: 1080 x 2340
테스트 계정:
  - 부모님: 01012345678 / test1234
  - 자녀: 01087654321 / test1234
```

#### 6.5.2 시연 시나리오

**시나리오 1: 초기 설정 및 연결**
1. 자녀 앱 회원가입
2. 부모님 앱 회원가입
3. QR 코드로 부모-자녀 연결

**시나리오 2: SOS 긴급 호출**
1. 부모님 앱에서 SOS 버튼 클릭
2. 자녀 앱에서 즉시 알림 수신
3. 위치 지도에서 부모님 현재 위치 확인

**시나리오 3: 복약 관리**
1. 부모님 앱에서 복약 알림 수신
2. 복용 확인 버튼 클릭
3. 자녀 앱에서 복약 현황 확인

**시나리오 4: 위치 추적**
1. 부모님 앱 백그라운드 실행
2. 자녀 앱에서 실시간 위치 확인
3. 안전 구역 설정
4. 안전 구역 이탈 시 알림 수신

#### 6.5.3 시연 영상 구성

```
1부: 프로젝트 소개 (2분)
  - 배경 및 필요성
  - 주요 기능 소개

2부: 부모님 앱 시연 (3분)
  - 회원가입 및 로그인
  - SOS 긴급 호출
  - 위치 전송

3부: 자녀 앱 시연 (3분)
  - 대시보드 확인
  - 실시간 위치 확인
  - 복약 현황 조회
  - 활동 이력 확인

4부: 실시간 연동 시연 (2분)
  - 부모님 앱에서 SOS 발송
  - 자녀 앱에서 알림 수신
  - 즉각적인 대응

총 시연 시간: 약 10분
```

### 6.6 빌드 및 배포

#### 6.6.1 APK 생성
```bash
# Debug APK
./gradlew :client:parent-app:assembleDebug
./gradlew :client:child-app:assembleDebug

# Release APK (서명 필요)
./gradlew :client:parent-app:assembleRelease
./gradlew :client:child-app:assembleRelease
```

#### 6.6.2 출력 파일
```
parent-app-debug.apk (약 15MB)
child-app-debug.apk (약 18MB)
```

#### 6.6.3 설치 방법
```bash
# 에뮬레이터 설치
adb install -r client/parent-app/build/outputs/apk/debug/parent-app-debug.apk
adb install -r client/child-app/build/outputs/apk/debug/child-app-debug.apk

# 실제 기기 설치
adb devices  # 기기 연결 확인
adb install -r [apk 경로]
```

---

## 7. 프로젝트 진행 결과 (전체 테스크, 개발 일정, 팀원 역할 등)

### 7.1 개발 일정

#### Phase 1: 기획 및 설계 (2주)
```
Week 1-2:
✅ 프로젝트 기획 및 제안서 작성
✅ UI/UX 디자인
✅ 기술 스택 선정
✅ Firebase 프로젝트 생성
✅ 데이터베이스 스키마 설계
```

#### Phase 2: 부모님 앱 개발 (3주)
```
Week 3:
✅ 프로젝트 초기 설정
✅ 회원가입/로그인 화면
✅ Firebase Auth 연동

Week 4:
✅ SOS 긴급 호출 기능
✅ 위치 추적 서비스
✅ FCM 푸시 알림

Week 5:
✅ 복약 알림 기능
✅ UI 개선
✅ 버그 수정
```

#### Phase 3: 자녀 앱 개발 (3주)
```
Week 6:
✅ 프로젝트 초기 설정
✅ 회원가입/로그인 화면
✅ 메인 대시보드

Week 7:
✅ Google Maps 연동
✅ 실시간 위치 표시
✅ 안전 구역 설정

Week 8:
✅ 복약 현황 조회
✅ 활동 이력 조회
✅ 알림 관리
```

#### Phase 4: 통합 및 테스트 (2주)
```
Week 9:
✅ 부모-자녀 앱 연동 테스트
✅ 실시간 알림 테스트
✅ 위치 동기화 테스트

Week 10:
✅ 버그 수정
✅ 성능 최적화
✅ UI/UX 개선
✅ 최종 테스트
```

### 7.2 팀원 역할 분담

#### 7.2.1 이석호 (팀장)
**담당 업무:**
- 프로젝트 총괄 및 일정 관리
- Firebase 백엔드 설계 및 구현
- Firestore 데이터베이스 설계
- Firebase 보안 규칙 설정
- 부모님 앱 SOS 기능 개발
- 실시간 알림 시스템 구현 (FCM)
- 코드 리뷰 및 품질 관리

**주요 성과:**
- Firebase 프로젝트 구조 설계 완료
- Firestore 7개 컬렉션 설계 및 구현
- FCM 실시간 알림 시스템 구축
- Firebase Auth 익명 인증 시스템 구현

#### 7.2.2 최현식 (팀원)
**담당 업무:**
- 자녀(보호자) 앱 전체 개발
- Google Maps API 연동
- 위치 추적 및 시각화
- 복약 현황 조회 기능
- 활동 이력 조회 기능
- UI/UX 디자인 및 구현
- 레이아웃 최적화

**주요 성과:**
- 자녀 앱 6개 주요 화면 개발 완료
- Google Maps 실시간 위치 표시 구현
- 복약 통계 시각화 (준수율 그래프)
- 직관적인 대시보드 UI 설계

#### 7.2.3 고운별 (팀원)
**담당 업무:**
- 부모님(어르신) 앱 개발
- 위치 추적 서비스 구현
- 백그라운드 서비스 최적화
- 복약 알림 기능
- Common 모듈 개발 (공통 코드)
- 데이터 모델 설계
- 테스트 및 디버깅

**주요 성과:**
- 부모님 앱 어르신 친화적 UI 구현
- 백그라운드 위치 서비스 구현
- Common 모듈 5개 모델 클래스 개발
- FirebaseAuthManager, FirebaseDataManager 구현

### 7.3 전체 테스크 현황

#### 7.3.1 완료된 작업 (Completed)

**백엔드 (Firebase)**
- ✅ Firebase 프로젝트 생성 및 설정
- ✅ Firestore 데이터베이스 구조 설계
- ✅ Firestore 보안 규칙 작성 및 적용
- ✅ Firebase Authentication 설정
- ✅ Firebase Cloud Messaging (FCM) 설정
- ✅ Google Maps API 키 발급 및 설정

**부모님 앱**
- ✅ 프로젝트 초기 설정
- ✅ 회원가입/로그인 화면
- ✅ 메인 화면
- ✅ SOS 긴급 호출 기능
- ✅ 위치 추적 서비스
- ✅ 복약 알림 기능
- ✅ FCM 푸시 알림 수신
- ✅ 백그라운드 서비스 구현

**자녀 앱**
- ✅ 프로젝트 초기 설정
- ✅ 회원가입/로그인 화면
- ✅ 메인 대시보드
- ✅ 부모님 상세 화면
- ✅ Google Maps 위치 표시
- ✅ 안전 구역 설정 (UI)
- ✅ 복약 현황 조회
- ✅ 활동 이력 조회
- ✅ 알림 상세 화면
- ✅ FCM 푸시 알림 수신
- ✅ Firebase 익명 인증 자동 로그인

**Common 모듈**
- ✅ User 모델
- ✅ Alert 모델
- ✅ Location 모델
- ✅ Medication 모델
- ✅ MedicationRecord 모델
- ✅ FirebaseAuthManager
- ✅ FirebaseDataManager
- ✅ PreferenceManager

**테스트 및 디버깅**
- ✅ Firestore PERMISSION_DENIED 이슈 해결
- ✅ Firestore Composite Index 이슈 해결
- ✅ 위치 권한 관리
- ✅ 에뮬레이터 테스트
- ✅ APK 빌드 및 설치 테스트

#### 7.3.2 개발 중단 또는 향후 개선 사항

**향후 추가 예정 기능**
- ⏳ 낙상 감지 (가속도 센서)
- ⏳ 안전 구역 이탈/진입 자동 알림
- ⏳ 음성 안내 기능
- ⏳ 건강 데이터 연동 (심박수, 걸음 수)
- ⏳ AI 기반 패턴 분석
- ⏳ 보호자 다중 연결
- ⏳ 병원/요양원 연계 기능
- ⏳ 커뮤니티 기능

**개선 필요 사항**
- ⚠️ 배터리 소모 최적화
- ⚠️ 오프라인 모드 지원
- ⚠️ 데이터 동기화 충돌 해결
- ⚠️ UI/UX 접근성 향상
- ⚠️ 다국어 지원

### 7.4 프로젝트 통계

#### 7.4.1 코드 통계
```
총 파일 수: 48개
총 라인 수: 약 6,500줄

Java 파일:
  - 부모님 앱: 12개 (약 2,000줄)
  - 자녀 앱: 18개 (약 3,000줄)
  - Common: 8개 (약 1,200줄)

XML 파일:
  - 레이아웃: 24개
  - 리소스: 6개

Gradle 파일: 5개
```

#### 7.4.2 Firebase 리소스
```
Firestore 컬렉션: 7개
  - users
  - connections
  - medications
  - medication_records
  - locations
  - safe_zones
  - alerts

총 문서 수 (테스트): 약 150개
스토리지 사용량: 약 50MB
```

#### 7.4.3 개발 시간
```
총 개발 기간: 10주 (약 2.5개월)
총 작업 시간: 약 400시간
  - 기획/설계: 80시간
  - 개발: 250시간
  - 테스트: 50시간
  - 문서화: 20시간
```

### 7.5 회고 및 개선점

#### 7.5.1 잘된 점
1. **체계적인 프로젝트 구조**: Common 모듈을 통한 코드 재사용
2. **Firebase 활용**: 실시간 동기화로 빠른 개발
3. **팀워크**: 명확한 역할 분담과 소통
4. **문제 해결**: Firestore 권한 문제 등 빠른 해결

#### 7.5.2 아쉬운 점
1. **테스트 부족**: 단위 테스트 미작성
2. **문서화 지연**: 개발 중 문서화 부족
3. **일정 지연**: 초기 계획 대비 1주 지연
4. **배터리 최적화**: 위치 추적으로 인한 배터리 소모

#### 7.5.3 배운 점
1. **Firebase 실전 경험**: Firestore, Auth, FCM 활용
2. **Android 백그라운드 서비스**: 위치 추적 구현
3. **Google Maps API**: 지도 연동 및 커스터마이징
4. **팀 협업**: Git, 코드 리뷰, 이슈 관리

---

## 8. 기술 문서

### 8.1 데이터베이스 스키마

#### 8.1.1 users 컬렉션
```javascript
{
  userId: String,          // Firebase Auth UID
  phoneNumber: String,     // 전화번호
  name: String,           // 이름
  userType: String,       // "PARENT" | "CHILD"
  createdAt: Long,        // 가입 시간 (timestamp)
  fcmToken: String        // FCM 토큰
}
```

#### 8.1.2 connections 컬렉션
```javascript
{
  connectionId: String,   // 고유 ID
  parentId: String,       // 부모님 userId
  childId: String,        // 자녀 userId
  status: String,         // "ACTIVE" | "PENDING" | "INACTIVE"
  createdAt: Long,        // 연결 시간
  updatedAt: Long         // 수정 시간
}
```

#### 8.1.3 locations 컬렉션
```javascript
{
  locationId: String,     // 고유 ID
  userId: String,         // 부모님 userId
  latitude: Double,       // 위도
  longitude: Double,      // 경도
  address: String,        // 주소 (옵션)
  timestamp: Long,        // 측정 시간
  accuracy: Float         // GPS 정확도 (옵션)
}
```

#### 8.1.4 safe_zones 컬렉션
```javascript
{
  zoneId: String,         // 고유 ID
  userId: String,         // 부모님 userId
  name: String,           // 안전구역 이름 (예: "집", "병원")
  latitude: Double,       // 중심 위도
  longitude: Double,      // 중심 경도
  radius: Double,         // 반경 (미터)
  createdAt: Long         // 생성 시간
}
```

#### 8.1.5 alerts 컬렉션
```javascript
{
  alertId: String,        // 고유 ID
  parentId: String,       // 부모님 userId
  parentName: String,     // 부모님 이름
  alertType: String,      // "SOS" | "FALL" | "ZONE_EXIT" | "MEDICATION_MISSED" 등
  latitude: Double,       // 발생 위도
  longitude: Double,      // 발생 경도
  address: String,        // 발생 주소
  message: String,        // 알림 메시지
  timestamp: Long,        // 발생 시간
  isResolved: Boolean,    // 해결 여부
  isRead: Boolean,        // 읽음 여부
  resolvedAt: Long        // 해결 시간 (옵션)
}
```

#### 8.1.6 medications 컬렉션
```javascript
{
  medicationId: String,   // 고유 ID
  userId: String,         // 부모님 userId
  name: String,           // 약 이름
  dosage: String,         // 용량
  times: Array<String>,   // 복용 시간 ["09:00", "12:00", "18:00"]
  startDate: Long,        // 시작일
  endDate: Long,          // 종료일 (옵션)
  enabled: Boolean        // 활성화 여부
}
```

#### 8.1.7 medication_records 컬렉션
```javascript
{
  recordId: String,       // 고유 ID
  userId: String,         // 부모님 userId
  medicationId: String,   // 약 ID
  medicationName: String, // 약 이름
  timestamp: Long,        // 복용 예정 시간
  taken: Boolean,         // 복용 여부
  takenAt: Long,          // 실제 복용 시간 (옵션)
  notes: String           // 메모 (옵션)
}
```

### 8.2 Firestore 보안 규칙

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {

    function isAuthenticated() {
      return request.auth != null;
    }

    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }

    // 사용자 정보
    match /users/{userId} {
      allow read: if isAuthenticated();
      allow write: if isOwner(userId);
    }

    // 연결 정보
    match /connections/{connectionId} {
      allow read: if isAuthenticated();
      allow create: if isAuthenticated();
      allow update, delete: if isAuthenticated() &&
        (resource.data.parentId == request.auth.uid ||
         resource.data.childId == request.auth.uid);
    }

    // 약 정보
    match /medications/{medicationId} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated();
    }

    // 복약 기록
    match /medication_records/{recordId} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated();
    }

    // 위치 정보
    match /locations/{locationId} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated();
    }

    // 안전 구역
    match /safe_zones/{zoneId} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated();
    }

    // 알림
    match /alerts/{alertId} {
      allow read: if isAuthenticated();
      allow write: if isAuthenticated();
    }
  }
}
```

### 8.3 API 및 통신

#### 8.3.1 Firebase Cloud Messaging (FCM)

**알림 페이로드 구조**
```json
{
  "to": "FCM_TOKEN",
  "notification": {
    "title": "SOS 긴급 알림",
    "body": "엄마님께서 긴급 호출을 보내셨습니다.",
    "sound": "default",
    "priority": "high"
  },
  "data": {
    "type": "SOS",
    "alertId": "alert_123",
    "parentId": "user_456",
    "parentName": "엄마",
    "latitude": "37.5665",
    "longitude": "126.9780",
    "timestamp": "1704067200000"
  }
}
```

**FCMService.java 구현**
```java
public class FCMService extends FirebaseMessagingService {

    @Override
    public void onMessageReceived(RemoteMessage message) {
        Map<String, String> data = message.getData();
        String type = data.get("type");

        switch (type) {
            case "SOS":
                showSOSNotification(data);
                break;
            case "FALL":
                showFallNotification(data);
                break;
            case "ZONE_EXIT":
                showZoneExitNotification(data);
                break;
            case "MEDICATION_MISSED":
                showMedicationNotification(data);
                break;
        }
    }

    private void showSOSNotification(Map<String, String> data) {
        NotificationCompat.Builder builder =
            new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_sos)
                .setContentTitle("🔴 SOS 긴급 알림")
                .setContentText(data.get("parentName") + "님이 긴급 호출")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat.from(this)
            .notify(NOTIFICATION_ID, builder.build());
    }
}
```

#### 8.3.2 Google Maps API

**지도 초기화**
```java
public class LocationMapActivity extends AppCompatActivity
    implements OnMapReadyCallback {

    private GoogleMap googleMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SupportMapFragment mapFragment =
            (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);
    }

    @Override
    public void onMapReady(GoogleMap map) {
        this.googleMap = map;

        // 부모님 위치 마커 추가
        LatLng parentLocation = new LatLng(latitude, longitude);
        googleMap.addMarker(new MarkerOptions()
            .position(parentLocation)
            .title(parentName + "님 위치")
            .icon(BitmapDescriptorFactory.defaultMarker(
                BitmapDescriptorFactory.HUE_RED)));

        // 카메라 이동
        googleMap.moveCamera(CameraUpdateFactory
            .newLatLngZoom(parentLocation, 15));

        // 안전 구역 표시
        loadSafeZones();
    }
}
```

### 8.4 빌드 설정

#### build.gradle (Project)
```gradle
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:8.7.3'
        classpath 'com.google.gms:google-services:4.4.0'
    }
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}
```

#### build.gradle (Module: child-app)
```gradle
plugins {
    id 'com.android.application'
    id 'com.google.gms.google-services'
}

android {
    namespace 'com.seniorcare.child'
    compileSdk 34

    defaultConfig {
        applicationId "com.seniorcare.child"
        minSdk 26
        targetSdk 34
        versionCode 1
        versionName "1.0"

        // Google Maps API Key
        manifestPlaceholders = [
            MAPS_API_KEY: project.findProperty('MAPS_API_KEY') ?: ''
        ]
    }

    buildFeatures {
        viewBinding true
        dataBinding true
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }
}

dependencies {
    // Common 모듈
    implementation project(':client:common')

    // AndroidX
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
    implementation 'com.google.android.material:material:1.11.0'

    // Firebase
    implementation platform('com.google.firebase:firebase-bom:32.7.1')
    implementation 'com.google.firebase:firebase-auth'
    implementation 'com.google.firebase:firebase-firestore'
    implementation 'com.google.firebase:firebase-messaging'

    // Google Maps
    implementation 'com.google.android.gms:play-services-maps:18.2.0'
    implementation 'com.google.android.gms:play-services-location:21.1.0'
}
```

---

## 9. 사용자 매뉴얼

### 9.1 부모님 앱 사용법

#### 9.1.1 처음 시작하기

1. **앱 설치**
   - Google Play Store에서 "시니어케어 부모" 검색
   - 또는 제공받은 APK 파일 설치

2. **회원가입**
   - 전화번호 입력
   - 비밀번호 설정 (6자 이상)
   - 이름 입력
   - "부모님" 선택

3. **자녀와 연결**
   - 메인 화면의 "연결 코드" 확인
   - 자녀에게 연결 코드 전달
   - 또는 QR 코드 보여주기

#### 9.1.2 SOS 긴급 호출

1. 메인 화면의 큰 빨간 버튼 누르기
2. 확인 창에서 "확인" 버튼
3. 자동으로 위치와 함께 알림 전송
4. 자녀에게 즉시 알림 도착

#### 9.1.3 복약 알림

1. 설정한 시간에 알림 수신
2. 알림 터치하여 앱 열기
3. "복용 완료" 버튼 누르기
4. 자동으로 기록 저장

### 9.2 자녀 앱 사용법

#### 9.2.1 처음 시작하기

1. **앱 설치 및 회원가입**
   - Google Play Store에서 "시니어케어 자녀" 검색
   - 회원가입: 전화번호, 비밀번호, 이름 입력
   - "자녀" 선택

2. **부모님 연결**
   - 메인 화면의 "[+] 부모님 추가" 버튼
   - 부모님이 제공한 연결 코드 입력
   - 또는 QR 코드 스캔

#### 9.2.2 실시간 위치 확인

1. 메인 화면에서 부모님 카드 터치
2. "위치 확인" 버튼 클릭
3. 지도에서 실시간 위치 확인
4. 마지막 업데이트 시간 확인

#### 9.2.3 복약 현황 확인

1. 부모님 상세 화면에서 "복약 현황" 버튼
2. 이번 주 복약률 확인
3. 오늘 복약 일정 확인
4. 이번 주 기록 달력 확인

#### 9.2.4 활동 이력 조회

1. 부모님 상세 화면에서 "활동 이력" 버튼
2. 최근 30일 알림 및 이벤트 확인
3. 각 이력 터치로 상세 정보 확인

### 9.3 문제 해결 (FAQ)

#### Q1: 위치가 업데이트되지 않아요
```
A:
1. 부모님 앱의 위치 권한 확인
   - 설정 > 앱 > 시니어케어 > 권한 > 위치 > "항상 허용"
2. GPS 켜져 있는지 확인
3. 인터넷 연결 확인 (Wi-Fi 또는 데이터)
```

#### Q2: 알림이 오지 않아요
```
A:
1. 알림 권한 확인
   - 설정 > 앱 > 시니어케어 > 알림 > 모두 허용
2. 배터리 절전 모드 해제
   - 설정 > 배터리 > 배터리 최적화 > 시니어케어 제외
3. 인터넷 연결 확인
```

#### Q3: 부모님과 연결이 안 돼요
```
A:
1. 연결 코드 확인 (대소문자 구분)
2. 부모님 앱이 켜져 있는지 확인
3. 인터넷 연결 확인
4. 앱 재시작 후 재시도
```

#### Q4: 복약 기록이 안 보여요
```
A:
1. 부모님이 복용 확인 버튼을 눌렀는지 확인
2. 인터넷 연결 확인
3. 화면 아래로 당겨서 새로고침
```

---

## 10. 향후 개선 방향

### 10.1 단기 개선 계획 (3개월)

1. **낙상 감지 기능 추가**
   - 가속도 센서 활용
   - AI 기반 낙상 패턴 인식
   - 자동 SOS 발송

2. **안전 구역 자동 알림**
   - Geofencing API 활용
   - 안전 구역 이탈/진입 시 자동 알림

3. **음성 안내 기능**
   - TTS (Text-to-Speech) 활용
   - 어르신을 위한 음성 안내

4. **배터리 최적화**
   - 위치 업데이트 간격 조정
   - 배터리 소모 최소화

### 10.2 중기 개선 계획 (6개월)

1. **건강 데이터 연동**
   - Google Fit API 연동
   - 심박수, 걸음 수, 수면 데이터
   - 건강 트렌드 분석

2. **AI 기반 패턴 분석**
   - 일상 활동 패턴 학습
   - 이상 패턴 감지 및 알림
   - 예측 기반 건강 관리

3. **다중 보호자 지원**
   - 여러 자녀가 동시에 연결
   - 보호자 그룹 채팅
   - 역할 분담 기능

4. **웨어러블 연동**
   - 스마트워치 앱 개발
   - 간편한 SOS 호출
   - 실시간 건강 모니터링

### 10.3 장기 개선 계획 (1년)

1. **병원/요양원 연계**
   - 의료기관 데이터 연동
   - 진료 일정 관리
   - 처방전 관리

2. **지역 커뮤니티 기능**
   - 주변 어르신 커뮤니티
   - 지역 돌봄 서비스 연계
   - 자원봉사자 매칭

3. **AI 챗봇**
   - 어르신 말벗 기능
   - 건강 상담
   - 복약 안내

4. **보험사 연계**
   - 활동 데이터 기반 보험료 할인
   - 긴급 상황 시 보험 처리
   - 건강 리포트 제공

---

## 11. 결론

### 11.1 프로젝트 성과

시니어케어 프로젝트는 고령화 사회의 실질적인 문제를 해결하기 위한 통합 솔루션입니다.

**주요 성과:**
1. ✅ 어르신 안전을 위한 실시간 모니터링 시스템 구축
2. ✅ 긴급 상황 대응을 위한 SOS 기능 구현
3. ✅ 복약 관리를 통한 건강 관리 지원
4. ✅ 가족 간 실시간 연결로 안심 제공
5. ✅ Firebase 기반 확장 가능한 아키텍처 구축

### 11.2 기술적 성취

1. **Firebase 실전 활용**: Firestore, Auth, FCM 완전 통합
2. **Android 백그라운드 서비스**: 효율적인 위치 추적
3. **Google Maps API**: 실시간 위치 시각화
4. **모듈화 설계**: Common 모듈로 코드 재사용성 향상

### 11.3 사회적 가치

본 프로젝트는 단순한 앱 개발을 넘어:
- **어르신의 독립성 보장**: 안전하게 혼자 생활 가능
- **가족의 안심 제공**: 언제든지 부모님 상태 확인
- **긴급 상황 대응**: 신속한 도움 요청 가능
- **건강 관리 지원**: 복약 준수율 향상

### 11.4 팀 협업

**이석호 (팀장)**, **최현식**, **고운별** 세 명의 팀원이:
- 명확한 역할 분담으로 효율적인 개발
- 체계적인 일정 관리로 10주 내 완성
- 적극적인 소통으로 문제 해결
- 코드 리뷰로 품질 향상

### 11.5 마무리

시니어케어는 **기술로 사회 문제를 해결**하는 의미 있는 프로젝트입니다. 향후 지속적인 개선을 통해 더 많은 어르신과 가족에게 안전과 안심을 제공하고자 합니다.

---

## 부록

### A. 주요 참고 자료

1. **Android 공식 문서**
   - https://developer.android.com

2. **Firebase 공식 문서**
   - https://firebase.google.com/docs

3. **Google Maps Platform**
   - https://developers.google.com/maps

4. **Material Design Guidelines**
   - https://material.io/design

### B. 라이선스

본 프로젝트는 교육 목적으로 개발되었습니다.
- Apache License 2.0
- 상업적 사용 시 별도 협의 필요

### C. 연락처

**프로젝트 팀**
- 팀장: 이석호
- 팀원: 최현식, 고운별

**문의**
- 프로젝트 GitHub: [링크 추가 필요]
- 이메일: [이메일 추가 필요]

---

**문서 작성일**: 2025년 1월
**문서 버전**: 1.0
**작성자**: 시니어케어 개발팀 (이석호, 최현식, 고운별)
