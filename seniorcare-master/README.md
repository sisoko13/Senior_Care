# 시니어 안전관리 앱 (Senior Safety Care)

> 고령층 보호자의 안전을 실시간으로 모니터링하고, 위험 상황 발생 시 보호자에게 즉시 알림을 전송하는 종합 안전관리 플랫폼

## 프로젝트 개요

### 목적
- 독거노인 및 고령층의 안전사고 예방
- 위험 상황 발생 시 신속한 대응 체계 구축
- 가족 간 실시간 소통 및 안심 서비스 제공

### 대상 사용자
- **부모 클라이언트 (시니어)**: 65세 이상 고령층, 독거노인, 건강관리가 필요한 성인
- **자식 클라이언트 (보호자)**: 부모님의 안전을 원격으로 확인하고자 하는 가족/보호자

---

## 시스템 구성

```
┌─────────────────────────────────────────────────────────────┐
│                         서버 (Server)                        │
│  ┌─────────────┐  ┌─────────────┐  ┌─────────────────────┐  │
│  │  API Server │  │  FCM/Push   │  │  실시간 통신 서버   │  │
│  │  (REST API) │  │   Service   │  │   (WebSocket)       │  │
│  └─────────────┘  └─────────────┘  └─────────────────────┘  │
└─────────────────────────────────────────────────────────────┘
                              │
                              │ HTTPS / WebSocket
                              │
        ┌─────────────────────┴─────────────────────┐
        │                                           │
        ▼                                           ▼
┌───────────────────┐                   ┌───────────────────┐
│  부모 클라이언트   │                   │  자식 클라이언트   │
│  (Parent App)     │                   │  (Child App)      │
│                   │                   │                   │
│  - 스마트폰 앱    │                   │  - 스마트폰 앱    │
└───────────────────┘                   └───────────────────┘
```

---

## 주요 기능

### 부모 클라이언트 (시니어용) - 스마트폰 전용

| 기능 | 설명 | 구현 방식 | 우선순위 |
|------|------|----------|----------|
| 낙상 감지 | 폰 센서(가속도계)를 활용한 낙상 자동 감지 | 가속도/자이로 센서 | 높음 |
| 무활동 감지 | 일정 시간 폰 사용/움직임 없을 경우 알림 | 화면 상태 + 센서 | 높음 |
| 긴급 SOS | 위급 상황 시 원터치/볼륨버튼 긴급 호출 | 버튼 이벤트 | 높음 |
| 자동 녹음 | 긴급 상황 발생 시 주변 소리 자동 녹음 | MediaRecorder | 중간 |
| 스미싱 감지 | 의심 문자/링크 자동 탐지 및 경고 | SMS BroadcastReceiver | 중간 |
| 실시간 위치 공유 | GPS 기반 현재 위치 실시간 전송 | FusedLocationProvider | 높음 |
| 안전구역 설정 | 지오펜싱 기반 안전/위험 구역 관리 | Geofencing API | 중간 |
| 귀가 안내 | 목적지까지 안전 경로 안내 | Google Maps API | 낮음 |
| 복약 관리 | 복용 약물 등록 및 복약 시간 알림 | AlarmManager + Notification | 높음 |
| 날씨 기반 안전 알림 | 미세먼지/한파/폭염 경보 알림 | 공공 API + 온디바이스 처리 | 중간 |

### 자식 클라이언트 (보호자용)

| 기능 | 설명 | 우선순위 |
|------|------|----------|
| 보호자 관리 | 다중 보호 대상자 등록 및 관리 | 높음 |
| 일일 안부 체크인 | 매일 정해진 시간 안부 확인 요청/응답 | 높음 |
| 상태 실시간 동기화 | 부모님 상태 실시간 모니터링 대시보드 | 높음 |
| 위험 알림 수신 | 긴급 상황 발생 시 푸시 알림 수신 | 높음 |
| 위치 이력 조회 | 부모님 이동 경로 히스토리 확인 | 중간 |
| 활동 리포트 | 폰 사용 패턴, 이동 거리 등 주간 리포트 | 낮음 |

---

## 기술 스택

### 클라이언트 (Android) - 필수 준수사항

| 구분 | 기술 | 비고 |
|------|------|------|
| **언어** | Java | ⚠️ Kotlin 사용 금지 |
| **UI** | XML Layout | ⚠️ Jetpack Compose 사용 금지 |
| **최소 SDK** | Android 8.0 (API 26) | |
| **타겟 SDK** | Android 14 (API 34) | |
| **아키텍처** | MVP 패턴 | |

### 주요 라이브러리
- Retrofit + OkHttp (네트워크)
- SQLite / Room (Local DB)
- Google Play Services Location (위치)
- Google Maps SDK (지도)
- Firebase Cloud Messaging (푸시 알림)

### 서버
- **프레임워크**: Spring Boot 3.x (Java)
- **데이터베이스**: PostgreSQL + Redis (캐시)
- **인증**: JWT
- **푸시 알림**: Firebase Cloud Messaging (FCM)
- **실시간 통신**: WebSocket (STOMP)
- **인프라**: Docker

---

## 개발 환경

### 지원 IDE

| IDE | 용도 | 설정 |
|-----|------|------|
| Android Studio | 주 개발 환경 | Hedgehog 2023.1.1+ |
| **VSCode** | 보조 개발 + 시뮬레이션 | Android 확장 설치 |

### VSCode에서 Android 개발 설정

> VSCode에서도 Android 에뮬레이터 실행 및 앱 빌드가 가능합니다.

자세한 설정 방법은 [VSCode 설정 가이드](docs/VSCODE_SETUP.md) 참조

---

## 프로젝트 구조

```
android/
├── README.md                    # 프로젝트 개요
├── docs/                        # 문서
│   ├── ARCHITECTURE.md          # 시스템 아키텍처
│   ├── FEATURES.md              # 기능 명세서
│   ├── API_SPEC.md              # API 설계 문서
│   ├── DATABASE.md              # 데이터베이스 설계
│   └── VSCODE_SETUP.md          # VSCode 설정 가이드
├── server/                      # 서버 프로젝트
│   └── (Spring Boot 프로젝트)
└── client/                      # 클라이언트 프로젝트
    ├── parent-app/              # 부모용 앱 (Android)
    ├── child-app/               # 자식용 앱 (Android)
    └── common/                  # 공통 모듈
```

---

## 설치 및 실행

### 요구사항
- Android Studio Hedgehog (2023.1.1) 이상
- JDK 17
- Gradle 8.x

### 클라이언트 빌드
```bash
# 부모 앱 빌드
cd client/parent-app
./gradlew assembleDebug

# 자식 앱 빌드
cd client/child-app
./gradlew assembleDebug
```

### 서버 실행
```bash
cd server
./gradlew bootRun
```

---

## 제약사항

- ⚠️ **Java + XML만 사용** (Kotlin, Jetpack Compose 사용 금지)
- ⚠️ **스마트워치 기능 제외** (현재 워치 미보유)
- 모든 기능은 스마트폰 단독으로 구현
- 서버 Python 환경 의존성 관리는 **uv** 사용

---

## 라이선스

이 프로젝트는 [MIT License](LICENSE)를 따릅니다.

---

## 문서 목록

- [시스템 아키텍처](docs/ARCHITECTURE.md)
- [기능 명세서](docs/FEATURES.md)
- [API 설계 문서](docs/API_SPEC.md)
- [데이터베이스 설계](docs/DATABASE.md)
- [VSCode 설정 가이드](docs/VSCODE_SETUP.md)
