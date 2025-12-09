# API 설계 문서

## 1. 개요

시니어 안전관리 앱의 REST API 및 WebSocket 통신 규격을 정의합니다.

### 기본 정보

| 항목 | 값 |
|------|-----|
| Base URL | `https://api.seniorcare.com/v1` |
| 프로토콜 | HTTPS (TLS 1.3) |
| 인증 | JWT Bearer Token |
| 데이터 형식 | JSON |

### 공통 헤더

```
Authorization: Bearer {access_token}
Content-Type: application/json
Accept: application/json
X-Client-Version: 1.0.0
X-Device-Id: {device_uuid}
```

### 공통 응답 형식

#### 성공 응답
```json
{
    "success": true,
    "data": { ... },
    "timestamp": "2024-01-15T09:30:00Z"
}
```

#### 에러 응답
```json
{
    "success": false,
    "error": {
        "code": "AUTH_001",
        "message": "인증 토큰이 만료되었습니다.",
        "details": null
    },
    "timestamp": "2024-01-15T09:30:00Z"
}
```

---

## 2. 인증 API

### 2.1 회원가입

**POST** `/auth/register`

#### Request Body
```json
{
    "phoneNumber": "01012345678",
    "password": "password123!",
    "name": "홍길동",
    "birthDate": "1955-03-15",
    "userType": "PARENT",
    "emergencyContact": "01098765432",
    "fcmToken": "firebase_token_here"
}
```

| 필드 | 타입 | 필수 | 설명 |
|------|------|------|------|
| phoneNumber | String | O | 휴대폰 번호 (하이픈 없이) |
| password | String | O | 비밀번호 (8자 이상) |
| name | String | O | 이름 |
| birthDate | String | △ | 생년월일 (부모용만 필수) |
| userType | String | O | PARENT / CHILD |
| emergencyContact | String | △ | 긴급연락처 (부모용만) |
| fcmToken | String | O | FCM 푸시 토큰 |

#### Response (201 Created)
```json
{
    "success": true,
    "data": {
        "userId": "usr_abc123",
        "phoneNumber": "01012345678",
        "name": "홍길동",
        "userType": "PARENT",
        "accessToken": "eyJhbGciOiJIUzI1NiIs...",
        "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
        "expiresIn": 900
    }
}
```

---

### 2.2 로그인

**POST** `/auth/login`

#### Request Body
```json
{
    "phoneNumber": "01012345678",
    "password": "password123!",
    "fcmToken": "firebase_token_here"
}
```

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "userId": "usr_abc123",
        "name": "홍길동",
        "userType": "PARENT",
        "accessToken": "eyJhbGciOiJIUzI1NiIs...",
        "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
        "expiresIn": 900
    }
}
```

---

### 2.3 토큰 갱신

**POST** `/auth/refresh`

#### Request Body
```json
{
    "refreshToken": "eyJhbGciOiJIUzI1NiIs..."
}
```

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "accessToken": "eyJhbGciOiJIUzI1NiIs...",
        "refreshToken": "eyJhbGciOiJIUzI1NiIs...",
        "expiresIn": 900
    }
}
```

---

### 2.4 로그아웃

**POST** `/auth/logout`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "message": "로그아웃되었습니다."
    }
}
```

---

## 3. 사용자 API

### 3.1 프로필 조회

**GET** `/users/me`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "userId": "usr_abc123",
        "phoneNumber": "01012345678",
        "name": "홍길동",
        "birthDate": "1955-03-15",
        "userType": "PARENT",
        "emergencyContact": "01098765432",
        "profileImage": "https://cdn.seniorcare.com/profiles/abc123.jpg",
        "createdAt": "2024-01-01T00:00:00Z"
    }
}
```

---

### 3.2 프로필 수정

**PUT** `/users/me`

#### Request Body
```json
{
    "name": "홍길동",
    "emergencyContact": "01098765432",
    "profileImage": "base64_encoded_image"
}
```

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "userId": "usr_abc123",
        "name": "홍길동",
        "emergencyContact": "01098765432",
        "updatedAt": "2024-01-15T09:30:00Z"
    }
}
```

---

## 4. 보호자 연결 API

### 4.1 초대 코드 생성 (보호자용)

**POST** `/connections/invite`

#### Response (201 Created)
```json
{
    "success": true,
    "data": {
        "inviteCode": "ABC123",
        "expiresAt": "2024-01-16T09:30:00Z"
    }
}
```

---

### 4.2 초대 코드로 연결 요청 (부모용)

**POST** `/connections/request`

#### Request Body
```json
{
    "inviteCode": "ABC123"
}
```

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "connectionId": "conn_xyz789",
        "childName": "홍길순",
        "status": "PENDING"
    }
}
```

---

### 4.3 연결 요청 승인 (보호자용)

**PUT** `/connections/{connectionId}/approve`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "connectionId": "conn_xyz789",
        "parentId": "usr_abc123",
        "parentName": "홍길동",
        "status": "CONNECTED",
        "connectedAt": "2024-01-15T09:30:00Z"
    }
}
```

---

### 4.4 연결된 사용자 목록 조회

**GET** `/connections`

#### Response (200 OK) - 보호자용
```json
{
    "success": true,
    "data": {
        "connections": [
            {
                "connectionId": "conn_xyz789",
                "parent": {
                    "userId": "usr_abc123",
                    "name": "홍길동",
                    "birthDate": "1955-03-15",
                    "profileImage": "https://cdn.seniorcare.com/profiles/abc123.jpg"
                },
                "status": "CONNECTED",
                "connectedAt": "2024-01-15T09:30:00Z"
            }
        ],
        "total": 1
    }
}
```

---

### 4.5 연결 해제

**DELETE** `/connections/{connectionId}`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "message": "연결이 해제되었습니다."
    }
}
```

---

## 5. 위치 API

### 5.1 위치 정보 전송 (부모용)

**POST** `/locations`

#### Request Body
```json
{
    "latitude": 37.5665,
    "longitude": 126.9780,
    "accuracy": 10.5,
    "altitude": 30.0,
    "speed": 1.2,
    "bearing": 180.0,
    "batteryLevel": 85,
    "timestamp": "2024-01-15T09:30:00Z"
}
```

#### Response (201 Created)
```json
{
    "success": true,
    "data": {
        "locationId": "loc_123456",
        "receivedAt": "2024-01-15T09:30:01Z"
    }
}
```

---

### 5.2 현재 위치 조회 (보호자용)

**GET** `/locations/{parentId}/current`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "parentId": "usr_abc123",
        "location": {
            "latitude": 37.5665,
            "longitude": 126.9780,
            "accuracy": 10.5,
            "address": "서울특별시 중구 세종대로 110",
            "timestamp": "2024-01-15T09:30:00Z"
        },
        "status": "NORMAL",
        "batteryLevel": 85
    }
}
```

---

### 5.3 위치 이력 조회 (보호자용)

**GET** `/locations/{parentId}/history`

#### Query Parameters

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| date | String | O | 조회 날짜 (YYYY-MM-DD) |
| startTime | String | X | 시작 시간 (HH:mm) |
| endTime | String | X | 종료 시간 (HH:mm) |

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "parentId": "usr_abc123",
        "date": "2024-01-15",
        "locations": [
            {
                "latitude": 37.5665,
                "longitude": 126.9780,
                "address": "서울특별시 중구 세종대로 110",
                "timestamp": "2024-01-15T09:30:00Z",
                "stayDuration": 120
            }
        ],
        "totalDistance": 2500,
        "totalStops": 3
    }
}
```

---

## 6. 안전구역 API

### 6.1 안전구역 생성

**POST** `/safe-zones`

#### Request Body
```json
{
    "name": "집",
    "latitude": 37.5665,
    "longitude": 126.9780,
    "radius": 100,
    "type": "SAFE",
    "notifyOnExit": true,
    "notifyOnEnter": false
}
```

| 필드 | 타입 | 설명 |
|------|------|------|
| type | String | SAFE (안전구역) / DANGER (위험구역) |
| radius | Integer | 반경 (미터) |

#### Response (201 Created)
```json
{
    "success": true,
    "data": {
        "zoneId": "zone_abc123",
        "name": "집",
        "type": "SAFE",
        "createdAt": "2024-01-15T09:30:00Z"
    }
}
```

---

### 6.2 안전구역 목록 조회

**GET** `/safe-zones`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "zones": [
            {
                "zoneId": "zone_abc123",
                "name": "집",
                "latitude": 37.5665,
                "longitude": 126.9780,
                "radius": 100,
                "type": "SAFE",
                "notifyOnExit": true,
                "notifyOnEnter": false
            }
        ],
        "total": 1
    }
}
```

---

### 6.3 안전구역 삭제

**DELETE** `/safe-zones/{zoneId}`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "message": "안전구역이 삭제되었습니다."
    }
}
```

---

## 7. 알림/이벤트 API

### 7.1 긴급 알림 전송 (부모용)

**POST** `/alerts/emergency`

#### Request Body
```json
{
    "type": "SOS",
    "latitude": 37.5665,
    "longitude": 126.9780,
    "message": "긴급 상황입니다!",
    "audioFileUrl": "https://cdn.seniorcare.com/audio/abc123.aac"
}
```

| 타입 | 설명 |
|------|------|
| SOS | 긴급 SOS 버튼 |
| FALL | 낙상 감지 |
| INACTIVITY | 무활동 감지 |
| ZONE_EXIT | 안전구역 이탈 |
| ZONE_ENTER | 위험구역 진입 |

#### Response (201 Created)
```json
{
    "success": true,
    "data": {
        "alertId": "alert_xyz789",
        "type": "SOS",
        "notifiedTo": ["usr_child1", "usr_child2"],
        "createdAt": "2024-01-15T09:30:00Z"
    }
}
```

---

### 7.2 알림 목록 조회 (보호자용)

**GET** `/alerts`

#### Query Parameters

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| parentId | String | X | 특정 부모 필터 |
| type | String | X | 알림 유형 필터 |
| page | Integer | X | 페이지 번호 (기본 0) |
| size | Integer | X | 페이지 크기 (기본 20) |

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "alerts": [
            {
                "alertId": "alert_xyz789",
                "parentId": "usr_abc123",
                "parentName": "홍길동",
                "type": "SOS",
                "message": "긴급 상황입니다!",
                "location": {
                    "latitude": 37.5665,
                    "longitude": 126.9780,
                    "address": "서울특별시 중구 세종대로 110"
                },
                "audioFileUrl": "https://cdn.seniorcare.com/audio/abc123.aac",
                "isRead": false,
                "createdAt": "2024-01-15T09:30:00Z"
            }
        ],
        "page": 0,
        "size": 20,
        "totalElements": 1,
        "totalPages": 1
    }
}
```

---

### 7.3 알림 읽음 처리

**PUT** `/alerts/{alertId}/read`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "alertId": "alert_xyz789",
        "isRead": true,
        "readAt": "2024-01-15T09:35:00Z"
    }
}
```

---

## 8. 복약 관리 API

### 8.1 약물 등록

**POST** `/medications`

#### Request Body
```json
{
    "name": "혈압약",
    "dosage": "1정",
    "times": ["08:00", "20:00"],
    "days": ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"],
    "instruction": "식후 30분",
    "memo": "물과 함께 복용",
    "imageUrl": null
}
```

#### Response (201 Created)
```json
{
    "success": true,
    "data": {
        "medicationId": "med_abc123",
        "name": "혈압약",
        "times": ["08:00", "20:00"],
        "createdAt": "2024-01-15T09:30:00Z"
    }
}
```

---

### 8.2 약물 목록 조회

**GET** `/medications`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "medications": [
            {
                "medicationId": "med_abc123",
                "name": "혈압약",
                "dosage": "1정",
                "times": ["08:00", "20:00"],
                "days": ["MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"],
                "instruction": "식후 30분",
                "memo": "물과 함께 복용",
                "isActive": true
            }
        ],
        "total": 1
    }
}
```

---

### 8.3 복약 완료 기록

**POST** `/medications/{medicationId}/take`

#### Request Body
```json
{
    "scheduledTime": "08:00",
    "takenAt": "2024-01-15T08:05:00Z"
}
```

#### Response (201 Created)
```json
{
    "success": true,
    "data": {
        "recordId": "rec_xyz789",
        "medicationId": "med_abc123",
        "medicationName": "혈압약",
        "takenAt": "2024-01-15T08:05:00Z",
        "status": "TAKEN"
    }
}
```

---

### 8.4 오늘의 복약 현황 조회

**GET** `/medications/today`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "date": "2024-01-15",
        "schedule": [
            {
                "medicationId": "med_abc123",
                "name": "혈압약",
                "dosage": "1정",
                "scheduledTime": "08:00",
                "status": "TAKEN",
                "takenAt": "2024-01-15T08:05:00Z"
            },
            {
                "medicationId": "med_abc123",
                "name": "혈압약",
                "dosage": "1정",
                "scheduledTime": "20:00",
                "status": "PENDING",
                "takenAt": null
            }
        ],
        "summary": {
            "total": 2,
            "taken": 1,
            "missed": 0,
            "pending": 1
        }
    }
}
```

---

### 8.5 복약 이력 조회 (보호자용)

**GET** `/medications/{parentId}/history`

#### Query Parameters

| 파라미터 | 타입 | 필수 | 설명 |
|----------|------|------|------|
| startDate | String | O | 시작일 (YYYY-MM-DD) |
| endDate | String | O | 종료일 (YYYY-MM-DD) |

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "parentId": "usr_abc123",
        "period": {
            "startDate": "2024-01-08",
            "endDate": "2024-01-15"
        },
        "history": [
            {
                "date": "2024-01-15",
                "total": 4,
                "taken": 3,
                "missed": 1,
                "rate": 75.0
            }
        ],
        "overallRate": 85.0
    }
}
```

---

## 9. 체크인 API

### 9.1 체크인 응답 (부모용)

**POST** `/check-ins/respond`

#### Request Body
```json
{
    "status": "GOOD",
    "message": "오늘 컨디션 좋아요!"
}
```

| status | 설명 |
|--------|------|
| GOOD | 좋아요 |
| NORMAL | 보통이에요 |
| BAD | 안좋아요 |

#### Response (201 Created)
```json
{
    "success": true,
    "data": {
        "checkInId": "chk_abc123",
        "status": "GOOD",
        "respondedAt": "2024-01-15T09:05:00Z"
    }
}
```

---

### 9.2 오늘의 체크인 상태 조회 (보호자용)

**GET** `/check-ins/{parentId}/today`

#### Response (200 OK)
```json
{
    "success": true,
    "data": {
        "parentId": "usr_abc123",
        "parentName": "홍길동",
        "date": "2024-01-15",
        "status": "GOOD",
        "message": "오늘 컨디션 좋아요!",
        "respondedAt": "2024-01-15T09:05:00Z"
    }
}
```

---

## 10. WebSocket 이벤트

### 연결 정보

| 항목 | 값 |
|------|-----|
| Endpoint | `wss://api.seniorcare.com/ws` |
| Protocol | STOMP over WebSocket |
| 인증 | JWT (Connection Header) |

### 10.1 구독 토픽

| 토픽 | 구독자 | 설명 |
|------|--------|------|
| `/topic/location/{parentId}` | 보호자 | 부모 위치 업데이트 |
| `/topic/status/{parentId}` | 보호자 | 부모 상태 변경 |
| `/topic/alert/{childId}` | 보호자 | 긴급 알림 수신 |
| `/topic/medication/{parentId}` | 보호자 | 복약 상태 업데이트 |

### 10.2 메시지 형식

#### 위치 업데이트
```json
{
    "type": "LOCATION_UPDATE",
    "parentId": "usr_abc123",
    "data": {
        "latitude": 37.5665,
        "longitude": 126.9780,
        "accuracy": 10.5,
        "timestamp": "2024-01-15T09:30:00Z"
    }
}
```

#### 상태 변경
```json
{
    "type": "STATUS_CHANGE",
    "parentId": "usr_abc123",
    "data": {
        "previousStatus": "NORMAL",
        "currentStatus": "MOVING",
        "timestamp": "2024-01-15T09:30:00Z"
    }
}
```

#### 긴급 알림
```json
{
    "type": "EMERGENCY_ALERT",
    "alertId": "alert_xyz789",
    "parentId": "usr_abc123",
    "parentName": "홍길동",
    "data": {
        "alertType": "FALL",
        "latitude": 37.5665,
        "longitude": 126.9780,
        "message": "낙상이 감지되었습니다!",
        "timestamp": "2024-01-15T09:30:00Z"
    }
}
```

---

## 11. 에러 코드

### 인증 에러 (AUTH)

| 코드 | HTTP | 설명 |
|------|------|------|
| AUTH_001 | 401 | 인증 토큰이 만료되었습니다 |
| AUTH_002 | 401 | 유효하지 않은 토큰입니다 |
| AUTH_003 | 401 | 인증이 필요합니다 |
| AUTH_004 | 400 | 잘못된 로그인 정보입니다 |
| AUTH_005 | 409 | 이미 가입된 전화번호입니다 |

### 사용자 에러 (USER)

| 코드 | HTTP | 설명 |
|------|------|------|
| USER_001 | 404 | 사용자를 찾을 수 없습니다 |
| USER_002 | 400 | 잘못된 요청입니다 |
| USER_003 | 403 | 접근 권한이 없습니다 |

### 연결 에러 (CONN)

| 코드 | HTTP | 설명 |
|------|------|------|
| CONN_001 | 404 | 유효하지 않은 초대 코드입니다 |
| CONN_002 | 410 | 만료된 초대 코드입니다 |
| CONN_003 | 409 | 이미 연결되어 있습니다 |
| CONN_004 | 400 | 최대 연결 수를 초과했습니다 |

### 서버 에러 (SYS)

| 코드 | HTTP | 설명 |
|------|------|------|
| SYS_001 | 500 | 서버 내부 오류입니다 |
| SYS_002 | 503 | 서비스 점검 중입니다 |

---

## 12. Rate Limiting

| API 유형 | 제한 |
|----------|------|
| 일반 API | 100 req/min |
| 위치 전송 | 60 req/min |
| 긴급 알림 | 10 req/min |
| 인증 API | 10 req/min |

Rate Limit 초과 시 `429 Too Many Requests` 응답
