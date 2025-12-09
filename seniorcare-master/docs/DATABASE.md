# 데이터베이스 설계 문서

## 1. 개요

시니어 안전관리 앱의 데이터베이스 스키마를 정의합니다.

### 데이터베이스 정보

| 항목 | 값 |
|------|-----|
| DBMS | PostgreSQL 15 |
| 캐시 | Redis 7 |
| 문자셋 | UTF-8 |
| 타임존 | Asia/Seoul (UTC+9) |

---

## 2. ERD (Entity Relationship Diagram)

```
┌─────────────────┐       ┌─────────────────┐
│     users       │       │   connections   │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │───┐   │ id (PK)         │
│ phone_number    │   │   │ parent_id (FK)  │──┐
│ password_hash   │   │   │ child_id (FK)   │──┤
│ name            │   │   │ status          │  │
│ birth_date      │   └──▶│ created_at      │  │
│ user_type       │       │ connected_at    │  │
│ emergency_contact│       └─────────────────┘  │
│ fcm_token       │                            │
│ created_at      │◀───────────────────────────┘
│ updated_at      │
└─────────────────┘
         │
         │ 1:N
         ▼
┌─────────────────┐       ┌─────────────────┐
│    locations    │       │   safe_zones    │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │       │ id (PK)         │
│ user_id (FK)    │       │ user_id (FK)    │
│ latitude        │       │ name            │
│ longitude       │       │ latitude        │
│ accuracy        │       │ longitude       │
│ altitude        │       │ radius          │
│ speed           │       │ zone_type       │
│ bearing         │       │ notify_on_exit  │
│ battery_level   │       │ notify_on_enter │
│ created_at      │       │ created_at      │
└─────────────────┘       └─────────────────┘

┌─────────────────┐       ┌─────────────────┐
│     alerts      │       │   medications   │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │       │ id (PK)         │
│ parent_id (FK)  │       │ user_id (FK)    │
│ alert_type      │       │ name            │
│ latitude        │       │ dosage          │
│ longitude       │       │ times           │
│ address         │       │ days            │
│ message         │       │ instruction     │
│ audio_file_url  │       │ memo            │
│ is_resolved     │       │ image_url       │
│ created_at      │       │ is_active       │
│ resolved_at     │       │ created_at      │
└─────────────────┘       └─────────────────┘

┌─────────────────┐       ┌─────────────────┐
│ medication_logs │       │    check_ins    │
├─────────────────┤       ├─────────────────┤
│ id (PK)         │       │ id (PK)         │
│ medication_id(FK)│       │ user_id (FK)    │
│ user_id (FK)    │       │ status          │
│ scheduled_time  │       │ message         │
│ taken_at        │       │ check_in_date   │
│ status          │       │ responded_at    │
│ created_at      │       │ created_at      │
└─────────────────┘       └─────────────────┘

┌─────────────────┐
│  alert_reads    │
├─────────────────┤
│ id (PK)         │
│ alert_id (FK)   │
│ child_id (FK)   │
│ read_at         │
└─────────────────┘
```

---

## 3. 테이블 상세

### 3.1 users (사용자)

```sql
CREATE TABLE users (
    id              VARCHAR(36) PRIMARY KEY,
    phone_number    VARCHAR(20) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    name            VARCHAR(50) NOT NULL,
    birth_date      DATE,
    user_type       VARCHAR(10) NOT NULL,  -- 'PARENT' or 'CHILD'
    emergency_contact VARCHAR(20),
    profile_image   VARCHAR(500),
    fcm_token       VARCHAR(500),
    is_active       BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 인덱스
CREATE INDEX idx_users_phone_number ON users(phone_number);
CREATE INDEX idx_users_user_type ON users(user_type);
```

| 컬럼 | 타입 | 필수 | 설명 |
|------|------|------|------|
| id | VARCHAR(36) | O | UUID |
| phone_number | VARCHAR(20) | O | 전화번호 (고유) |
| password_hash | VARCHAR(255) | O | 비밀번호 해시 (bcrypt) |
| name | VARCHAR(50) | O | 이름 |
| birth_date | DATE | X | 생년월일 |
| user_type | VARCHAR(10) | O | PARENT / CHILD |
| emergency_contact | VARCHAR(20) | X | 긴급연락처 |
| profile_image | VARCHAR(500) | X | 프로필 이미지 URL |
| fcm_token | VARCHAR(500) | X | FCM 토큰 |
| is_active | BOOLEAN | O | 활성화 상태 |
| created_at | TIMESTAMP | O | 생성일시 |
| updated_at | TIMESTAMP | O | 수정일시 |

---

### 3.2 connections (부모-자식 연결)

```sql
CREATE TABLE connections (
    id              VARCHAR(36) PRIMARY KEY,
    parent_id       VARCHAR(36) NOT NULL REFERENCES users(id),
    child_id        VARCHAR(36) NOT NULL REFERENCES users(id),
    status          VARCHAR(20) NOT NULL,  -- 'PENDING', 'CONNECTED', 'DISCONNECTED'
    invite_code     VARCHAR(10),
    invite_expires_at TIMESTAMP,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    connected_at    TIMESTAMP,
    disconnected_at TIMESTAMP,

    UNIQUE(parent_id, child_id)
);

-- 인덱스
CREATE INDEX idx_connections_parent_id ON connections(parent_id);
CREATE INDEX idx_connections_child_id ON connections(child_id);
CREATE INDEX idx_connections_status ON connections(status);
CREATE INDEX idx_connections_invite_code ON connections(invite_code);
```

| 컬럼 | 타입 | 필수 | 설명 |
|------|------|------|------|
| id | VARCHAR(36) | O | UUID |
| parent_id | VARCHAR(36) | O | 부모 사용자 ID (FK) |
| child_id | VARCHAR(36) | O | 자식 사용자 ID (FK) |
| status | VARCHAR(20) | O | PENDING / CONNECTED / DISCONNECTED |
| invite_code | VARCHAR(10) | X | 초대 코드 (6자리) |
| invite_expires_at | TIMESTAMP | X | 초대 코드 만료시간 |
| created_at | TIMESTAMP | O | 생성일시 |
| connected_at | TIMESTAMP | X | 연결일시 |
| disconnected_at | TIMESTAMP | X | 연결해제일시 |

---

### 3.3 locations (위치 정보)

```sql
CREATE TABLE locations (
    id              VARCHAR(36) PRIMARY KEY,
    user_id         VARCHAR(36) NOT NULL REFERENCES users(id),
    latitude        DECIMAL(10, 8) NOT NULL,
    longitude       DECIMAL(11, 8) NOT NULL,
    accuracy        DECIMAL(6, 2),
    altitude        DECIMAL(8, 2),
    speed           DECIMAL(6, 2),
    bearing         DECIMAL(5, 2),
    battery_level   SMALLINT,
    address         VARCHAR(500),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 인덱스 (시간순 조회 최적화)
CREATE INDEX idx_locations_user_created ON locations(user_id, created_at DESC);

-- 파티셔닝 (날짜별)
-- 30일 이후 자동 삭제를 위한 파티션 테이블 권장
```

| 컬럼 | 타입 | 필수 | 설명 |
|------|------|------|------|
| id | VARCHAR(36) | O | UUID |
| user_id | VARCHAR(36) | O | 사용자 ID (FK) |
| latitude | DECIMAL(10,8) | O | 위도 |
| longitude | DECIMAL(11,8) | O | 경도 |
| accuracy | DECIMAL(6,2) | X | 정확도 (미터) |
| altitude | DECIMAL(8,2) | X | 고도 (미터) |
| speed | DECIMAL(6,2) | X | 속도 (m/s) |
| bearing | DECIMAL(5,2) | X | 방향 (도) |
| battery_level | SMALLINT | X | 배터리 잔량 (%) |
| address | VARCHAR(500) | X | 주소 (역지오코딩) |
| created_at | TIMESTAMP | O | 생성일시 |

---

### 3.4 safe_zones (안전구역)

```sql
CREATE TABLE safe_zones (
    id              VARCHAR(36) PRIMARY KEY,
    user_id         VARCHAR(36) NOT NULL REFERENCES users(id),
    name            VARCHAR(100) NOT NULL,
    latitude        DECIMAL(10, 8) NOT NULL,
    longitude       DECIMAL(11, 8) NOT NULL,
    radius          INT NOT NULL,  -- 미터 단위
    zone_type       VARCHAR(10) NOT NULL,  -- 'SAFE' or 'DANGER'
    notify_on_exit  BOOLEAN DEFAULT TRUE,
    notify_on_enter BOOLEAN DEFAULT FALSE,
    is_active       BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 인덱스
CREATE INDEX idx_safe_zones_user_id ON safe_zones(user_id);
```

| 컬럼 | 타입 | 필수 | 설명 |
|------|------|------|------|
| id | VARCHAR(36) | O | UUID |
| user_id | VARCHAR(36) | O | 사용자 ID (FK) |
| name | VARCHAR(100) | O | 구역 이름 |
| latitude | DECIMAL(10,8) | O | 중심 위도 |
| longitude | DECIMAL(11,8) | O | 중심 경도 |
| radius | INT | O | 반경 (미터) |
| zone_type | VARCHAR(10) | O | SAFE / DANGER |
| notify_on_exit | BOOLEAN | O | 이탈 시 알림 |
| notify_on_enter | BOOLEAN | O | 진입 시 알림 |
| is_active | BOOLEAN | O | 활성화 상태 |
| created_at | TIMESTAMP | O | 생성일시 |
| updated_at | TIMESTAMP | O | 수정일시 |

---

### 3.5 alerts (알림/이벤트)

```sql
CREATE TABLE alerts (
    id              VARCHAR(36) PRIMARY KEY,
    parent_id       VARCHAR(36) NOT NULL REFERENCES users(id),
    alert_type      VARCHAR(20) NOT NULL,  -- 'SOS', 'FALL', 'INACTIVITY', 'ZONE_EXIT', 'ZONE_ENTER'
    latitude        DECIMAL(10, 8),
    longitude       DECIMAL(11, 8),
    address         VARCHAR(500),
    message         TEXT,
    audio_file_url  VARCHAR(500),
    is_resolved     BOOLEAN DEFAULT FALSE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolved_at     TIMESTAMP
);

-- 인덱스
CREATE INDEX idx_alerts_parent_id ON alerts(parent_id);
CREATE INDEX idx_alerts_type ON alerts(alert_type);
CREATE INDEX idx_alerts_created_at ON alerts(created_at DESC);
```

| 컬럼 | 타입 | 필수 | 설명 |
|------|------|------|------|
| id | VARCHAR(36) | O | UUID |
| parent_id | VARCHAR(36) | O | 부모 사용자 ID (FK) |
| alert_type | VARCHAR(20) | O | 알림 유형 |
| latitude | DECIMAL(10,8) | X | 발생 위도 |
| longitude | DECIMAL(11,8) | X | 발생 경도 |
| address | VARCHAR(500) | X | 발생 주소 |
| message | TEXT | X | 추가 메시지 |
| audio_file_url | VARCHAR(500) | X | 녹음 파일 URL |
| is_resolved | BOOLEAN | O | 해결 여부 |
| created_at | TIMESTAMP | O | 발생일시 |
| resolved_at | TIMESTAMP | X | 해결일시 |

#### alert_type 값

| 값 | 설명 |
|----|------|
| SOS | 긴급 SOS |
| FALL | 낙상 감지 |
| INACTIVITY | 무활동 감지 |
| ZONE_EXIT | 안전구역 이탈 |
| ZONE_ENTER | 위험구역 진입 |
| SMISHING | 스미싱 의심 |
| MEDICATION_MISSED | 복약 미완료 |

---

### 3.6 alert_reads (알림 읽음 상태)

```sql
CREATE TABLE alert_reads (
    id          VARCHAR(36) PRIMARY KEY,
    alert_id    VARCHAR(36) NOT NULL REFERENCES alerts(id),
    child_id    VARCHAR(36) NOT NULL REFERENCES users(id),
    read_at     TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE(alert_id, child_id)
);

-- 인덱스
CREATE INDEX idx_alert_reads_alert_id ON alert_reads(alert_id);
CREATE INDEX idx_alert_reads_child_id ON alert_reads(child_id);
```

---

### 3.7 medications (복약 정보)

```sql
CREATE TABLE medications (
    id              VARCHAR(36) PRIMARY KEY,
    user_id         VARCHAR(36) NOT NULL REFERENCES users(id),
    name            VARCHAR(100) NOT NULL,
    dosage          VARCHAR(50) NOT NULL,
    times           VARCHAR(200) NOT NULL,  -- JSON: ["08:00", "20:00"]
    days            VARCHAR(100) NOT NULL,  -- JSON: ["MON", "TUE", ...]
    instruction     VARCHAR(100),           -- 식전, 식후, 취침전
    memo            TEXT,
    image_url       VARCHAR(500),
    is_active       BOOLEAN DEFAULT TRUE,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 인덱스
CREATE INDEX idx_medications_user_id ON medications(user_id);
CREATE INDEX idx_medications_is_active ON medications(is_active);
```

| 컬럼 | 타입 | 필수 | 설명 |
|------|------|------|------|
| id | VARCHAR(36) | O | UUID |
| user_id | VARCHAR(36) | O | 사용자 ID (FK) |
| name | VARCHAR(100) | O | 약물명 |
| dosage | VARCHAR(50) | O | 복용량 |
| times | VARCHAR(200) | O | 복용 시간 (JSON 배열) |
| days | VARCHAR(100) | O | 복용 요일 (JSON 배열) |
| instruction | VARCHAR(100) | X | 복용 방법 |
| memo | TEXT | X | 메모 |
| image_url | VARCHAR(500) | X | 약물 이미지 URL |
| is_active | BOOLEAN | O | 활성화 상태 |
| created_at | TIMESTAMP | O | 생성일시 |
| updated_at | TIMESTAMP | O | 수정일시 |

---

### 3.8 medication_logs (복약 기록)

```sql
CREATE TABLE medication_logs (
    id              VARCHAR(36) PRIMARY KEY,
    medication_id   VARCHAR(36) NOT NULL REFERENCES medications(id),
    user_id         VARCHAR(36) NOT NULL REFERENCES users(id),
    scheduled_date  DATE NOT NULL,
    scheduled_time  TIME NOT NULL,
    status          VARCHAR(20) NOT NULL,  -- 'TAKEN', 'MISSED', 'SKIPPED'
    taken_at        TIMESTAMP,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 인덱스
CREATE INDEX idx_medication_logs_user_date ON medication_logs(user_id, scheduled_date);
CREATE INDEX idx_medication_logs_medication ON medication_logs(medication_id);
```

| 컬럼 | 타입 | 필수 | 설명 |
|------|------|------|------|
| id | VARCHAR(36) | O | UUID |
| medication_id | VARCHAR(36) | O | 복약 정보 ID (FK) |
| user_id | VARCHAR(36) | O | 사용자 ID (FK) |
| scheduled_date | DATE | O | 예정 날짜 |
| scheduled_time | TIME | O | 예정 시간 |
| status | VARCHAR(20) | O | TAKEN / MISSED / SKIPPED |
| taken_at | TIMESTAMP | X | 실제 복용 시간 |
| created_at | TIMESTAMP | O | 생성일시 |

---

### 3.9 check_ins (안부 체크인)

```sql
CREATE TABLE check_ins (
    id              VARCHAR(36) PRIMARY KEY,
    user_id         VARCHAR(36) NOT NULL REFERENCES users(id),
    check_in_date   DATE NOT NULL,
    status          VARCHAR(20),  -- 'GOOD', 'NORMAL', 'BAD'
    message         TEXT,
    responded_at    TIMESTAMP,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    UNIQUE(user_id, check_in_date)
);

-- 인덱스
CREATE INDEX idx_check_ins_user_date ON check_ins(user_id, check_in_date DESC);
```

| 컬럼 | 타입 | 필수 | 설명 |
|------|------|------|------|
| id | VARCHAR(36) | O | UUID |
| user_id | VARCHAR(36) | O | 사용자 ID (FK) |
| check_in_date | DATE | O | 체크인 날짜 |
| status | VARCHAR(20) | X | GOOD / NORMAL / BAD |
| message | TEXT | X | 추가 메시지 |
| responded_at | TIMESTAMP | X | 응답 시간 |
| created_at | TIMESTAMP | O | 생성일시 |

---

### 3.10 refresh_tokens (리프레시 토큰)

```sql
CREATE TABLE refresh_tokens (
    id              VARCHAR(36) PRIMARY KEY,
    user_id         VARCHAR(36) NOT NULL REFERENCES users(id),
    token_hash      VARCHAR(255) NOT NULL,
    device_id       VARCHAR(100),
    expires_at      TIMESTAMP NOT NULL,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    revoked_at      TIMESTAMP
);

-- 인덱스
CREATE INDEX idx_refresh_tokens_user_id ON refresh_tokens(user_id);
CREATE INDEX idx_refresh_tokens_token_hash ON refresh_tokens(token_hash);
```

---

## 4. Redis 캐시 설계

### 4.1 캐시 키 패턴

| 키 패턴 | TTL | 용도 |
|---------|-----|------|
| `user:{userId}` | 30분 | 사용자 정보 캐시 |
| `location:{parentId}:current` | 1분 | 현재 위치 캐시 |
| `connections:{userId}` | 10분 | 연결 목록 캐시 |
| `medications:{userId}:today` | 1시간 | 오늘 복약 일정 |
| `checkin:{userId}:{date}` | 24시간 | 오늘 체크인 상태 |
| `session:{token}` | 15분 | 세션 정보 |

### 4.2 실시간 상태 저장

```
# 사용자 현재 상태
HSET status:{parentId}
    status "NORMAL"
    latitude "37.5665"
    longitude "126.9780"
    battery "85"
    lastActive "2024-01-15T09:30:00Z"

# 상태 만료
EXPIRE status:{parentId} 300  # 5분
```

---

## 5. 데이터 보존 정책

| 데이터 유형 | 보존 기간 | 삭제 방법 |
|-------------|----------|----------|
| 위치 정보 | 30일 | 자동 삭제 (파티션 drop) |
| 알림 정보 | 90일 | 자동 삭제 |
| 복약 기록 | 1년 | 자동 삭제 |
| 체크인 기록 | 90일 | 자동 삭제 |
| 녹음 파일 | 7일 | 자동 삭제 |
| 사용자 정보 | 탈퇴 후 30일 | 배치 삭제 |

### 자동 삭제 스크립트

```sql
-- 위치 정보 삭제 (30일 이전)
DELETE FROM locations
WHERE created_at < NOW() - INTERVAL '30 days';

-- 알림 정보 삭제 (90일 이전)
DELETE FROM alerts
WHERE created_at < NOW() - INTERVAL '90 days';
```

---

## 6. 인덱스 전략

### 6.1 주요 인덱스

| 테이블 | 인덱스 | 용도 |
|--------|--------|------|
| users | phone_number | 로그인 조회 |
| locations | (user_id, created_at DESC) | 위치 이력 조회 |
| alerts | (parent_id, created_at DESC) | 알림 목록 조회 |
| medication_logs | (user_id, scheduled_date) | 일별 복약 조회 |

### 6.2 복합 인덱스

```sql
-- 위치 이력 조회 최적화
CREATE INDEX idx_locations_user_date
ON locations(user_id, created_at DESC)
INCLUDE (latitude, longitude, address);
```

---

## 7. 백업 전략

| 유형 | 주기 | 보존 기간 |
|------|------|----------|
| 전체 백업 | 매일 02:00 | 30일 |
| 증분 백업 | 1시간 | 7일 |
| WAL 아카이브 | 실시간 | 7일 |

---

## 8. 클라이언트 로컬 DB (SQLite)

### 8.1 부모 앱 로컬 테이블

```sql
-- 복약 정보 로컬 캐시
CREATE TABLE medications_local (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    dosage TEXT NOT NULL,
    times TEXT NOT NULL,  -- JSON
    days TEXT NOT NULL,   -- JSON
    instruction TEXT,
    synced_at INTEGER
);

-- 복약 기록 (오프라인 지원)
CREATE TABLE medication_logs_local (
    id TEXT PRIMARY KEY,
    medication_id TEXT NOT NULL,
    scheduled_time TEXT NOT NULL,
    taken_at INTEGER,
    status TEXT NOT NULL,
    is_synced INTEGER DEFAULT 0
);

-- 위치 버퍼 (오프라인 시 저장)
CREATE TABLE location_buffer (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    latitude REAL NOT NULL,
    longitude REAL NOT NULL,
    accuracy REAL,
    battery_level INTEGER,
    timestamp INTEGER NOT NULL,
    is_synced INTEGER DEFAULT 0
);
```

### 8.2 자식 앱 로컬 테이블

```sql
-- 부모 정보 캐시
CREATE TABLE parents_local (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    phone_number TEXT,
    profile_image TEXT,
    synced_at INTEGER
);

-- 알림 목록 캐시
CREATE TABLE alerts_local (
    id TEXT PRIMARY KEY,
    parent_id TEXT NOT NULL,
    alert_type TEXT NOT NULL,
    message TEXT,
    latitude REAL,
    longitude REAL,
    is_read INTEGER DEFAULT 0,
    created_at INTEGER NOT NULL
);
```
