package com.seniorcare.common.firebase;

import android.content.Context;
import android.util.Log;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

/**
 * Firestore 데이터 관리자
 */
public class FirebaseDataManager {
    private static final String TAG = "FirebaseDataManager";
    private static FirebaseDataManager instance;

    private final FirebaseFirestore db;
    private final Context context;

    // Collection names
    private static final String COLLECTION_USERS = "users";
    private static final String COLLECTION_LOCATIONS = "locations";
    private static final String COLLECTION_ALERTS = "alerts";
    private static final String COLLECTION_CONNECTIONS = "connections";
    private static final String COLLECTION_MEDICATIONS = "medications";
    private static final String COLLECTION_MEDICATION_RECORDS = "medication_records";

    private FirebaseDataManager(Context context) {
        this.context = context.getApplicationContext();
        this.db = FirebaseFirestore.getInstance();
    }

    public static FirebaseDataManager getInstance(Context context) {
        if (instance == null) {
            synchronized (FirebaseDataManager.class) {
                if (instance == null) {
                    instance = new FirebaseDataManager(context);
                }
            }
        }
        return instance;
    }

    /**
     * 사용자 데이터 저장
     */
    public interface SaveCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public void saveUserData(String userId, String phoneNumber, String name,
                           String userType, SaveCallback callback) {
        Map<String, Object> user = new HashMap<>();
        user.put("userId", userId);
        user.put("phoneNumber", phoneNumber);
        user.put("name", name);
        user.put("userType", userType);
        user.put("createdAt", System.currentTimeMillis());
        user.put("updatedAt", System.currentTimeMillis());

        db.collection(COLLECTION_USERS)
            .document(userId)
            .set(user)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "User data saved successfully");
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error saving user data", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 사용자 데이터 가져오기
     */
    public interface GetUserCallback {
        void onSuccess(String name, String userType);
        void onFailure(String error);
    }

    public void getUserData(String userId, GetUserCallback callback) {
        db.collection(COLLECTION_USERS)
            .document(userId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String name = documentSnapshot.getString("name");
                    String userType = documentSnapshot.getString("userType");
                    callback.onSuccess(name != null ? name : "", userType != null ? userType : "PARENT");
                } else {
                    callback.onFailure("User not found");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error getting user data", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 사용자 전체 정보 가져오기 (전화번호 포함)
     */
    public interface GetUserDetailCallback {
        void onSuccess(String name, String phoneNumber, String userType);
        void onFailure(String error);
    }

    public void getUserDetail(String userId, GetUserDetailCallback callback) {
        db.collection(COLLECTION_USERS)
            .document(userId)
            .get()
            .addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String name = documentSnapshot.getString("name");
                    String phoneNumber = documentSnapshot.getString("phoneNumber");
                    String userType = documentSnapshot.getString("userType");
                    callback.onSuccess(
                        name != null ? name : "",
                        phoneNumber != null ? phoneNumber : "",
                        userType != null ? userType : "PARENT"
                    );
                } else {
                    callback.onFailure("User not found");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error getting user detail", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 위치 정보 저장
     */
    public void saveLocation(String userId, double latitude, double longitude,
                           float accuracy, String address, SaveCallback callback) {
        Map<String, Object> location = new HashMap<>();
        location.put("userId", userId);
        location.put("latitude", latitude);
        location.put("longitude", longitude);
        location.put("accuracy", accuracy);
        location.put("address", address);
        location.put("timestamp", System.currentTimeMillis());

        db.collection(COLLECTION_LOCATIONS)
            .add(location)
            .addOnSuccessListener(documentReference -> {
                Log.d(TAG, "Location saved: " + documentReference.getId());
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error saving location", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 최근 위치 정보 가져오기
     */
    public interface GetLocationCallback {
        void onSuccess(double latitude, double longitude, float accuracy, String address, long timestamp);
        void onFailure(String error);
    }

    public void getLatestLocation(String userId, GetLocationCallback callback) {
        db.collection(COLLECTION_LOCATIONS)
            .whereEqualTo("userId", userId)
            .orderBy("timestamp", com.google.firebase.firestore.Query.Direction.DESCENDING)
            .limit(1)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                if (!queryDocumentSnapshots.isEmpty()) {
                    Map<String, Object> data = queryDocumentSnapshots.getDocuments().get(0).getData();
                    if (data != null) {
                        double lat = data.get("latitude") != null ? (double) data.get("latitude") : 0.0;
                        double lng = data.get("longitude") != null ? (double) data.get("longitude") : 0.0;
                        float accuracy = data.get("accuracy") != null ?
                            ((Number) data.get("accuracy")).floatValue() : 0.0f;
                        String address = data.get("address") != null ? (String) data.get("address") : "";
                        long timestamp = data.get("timestamp") != null ? (long) data.get("timestamp") : 0L;

                        callback.onSuccess(lat, lng, accuracy, address, timestamp);
                    } else {
                        callback.onFailure("No location data");
                    }
                } else {
                    callback.onFailure("No location found");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error getting location", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 알림 저장
     */
    public void saveAlert(String userId, String type, String title, String message,
                        String severity, SaveCallback callback) {
        Map<String, Object> alert = new HashMap<>();
        alert.put("userId", userId);
        alert.put("type", type);
        alert.put("title", title);
        alert.put("message", message);
        alert.put("severity", severity);
        alert.put("timestamp", System.currentTimeMillis());
        alert.put("isRead", false);

        db.collection(COLLECTION_ALERTS)
            .add(alert)
            .addOnSuccessListener(documentReference -> {
                Log.d(TAG, "Alert saved: " + documentReference.getId());
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error saving alert", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 부모-자녀 연결 요청 생성 (자녀가 부모님 전화번호로 요청)
     */
    public void createConnectionRequest(String childId, String parentPhoneNumber, SaveCallback callback) {
        // 먼저 전화번호로 부모 찾기
        db.collection(COLLECTION_USERS)
            .whereEqualTo("phoneNumber", parentPhoneNumber)
            .whereEqualTo("userType", "PARENT")
            .limit(1)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                if (!queryDocumentSnapshots.isEmpty()) {
                    String parentId = queryDocumentSnapshots.getDocuments().get(0).getId();

                    // 연결 요청 생성
                    Map<String, Object> connection = new HashMap<>();
                    connection.put("parentId", parentId);
                    connection.put("childId", childId);
                    connection.put("status", "PENDING");
                    connection.put("createdAt", System.currentTimeMillis());

                    db.collection(COLLECTION_CONNECTIONS)
                        .add(connection)
                        .addOnSuccessListener(documentReference -> {
                            Log.d(TAG, "Connection request created: " + documentReference.getId());
                            callback.onSuccess();
                        })
                        .addOnFailureListener(e -> {
                            Log.e(TAG, "Error creating connection request", e);
                            callback.onFailure(e.getMessage());
                        });
                } else {
                    callback.onFailure("부모님을 찾을 수 없습니다");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error finding parent", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 연결 요청 수락 (부모님이 수락)
     */
    public void acceptConnectionRequest(String connectionId, SaveCallback callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", "ACCEPTED");
        updates.put("acceptedAt", System.currentTimeMillis());

        db.collection(COLLECTION_CONNECTIONS)
            .document(connectionId)
            .update(updates)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Connection accepted");
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error accepting connection", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 대기 중인 연결 요청 가져오기 (부모님 앱에서 사용)
     */
    public interface GetPendingConnectionsCallback {
        void onSuccess(java.util.List<Map<String, Object>> connections);
        void onFailure(String error);
    }

    public void getPendingConnections(String parentId, GetPendingConnectionsCallback callback) {
        db.collection(COLLECTION_CONNECTIONS)
            .whereEqualTo("parentId", parentId)
            .whereEqualTo("status", "PENDING")
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                java.util.List<Map<String, Object>> connections = new java.util.ArrayList<>();
                queryDocumentSnapshots.forEach(doc -> {
                    Map<String, Object> data = new HashMap<>(doc.getData());
                    data.put("connectionId", doc.getId());
                    connections.add(data);
                });
                callback.onSuccess(connections);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error getting pending connections", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 연결된 부모/자녀 ID 가져오기
     */
    public interface GetConnectionCallback {
        void onSuccess(String connectedUserId);
        void onFailure(String error);
    }

    public void getConnectedUser(String userId, String userType, GetConnectionCallback callback) {
        String field = userType.equals("PARENT") ? "parentId" : "childId";
        String targetField = userType.equals("PARENT") ? "childId" : "parentId";

        db.collection(COLLECTION_CONNECTIONS)
            .whereEqualTo(field, userId)
            .whereEqualTo("status", "ACCEPTED")
            .limit(1)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                if (!queryDocumentSnapshots.isEmpty()) {
                    String connectedId = queryDocumentSnapshots.getDocuments()
                        .get(0).getString(targetField);
                    callback.onSuccess(connectedId != null ? connectedId : "");
                } else {
                    callback.onFailure("No connection found");
                }
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error getting connection", e);
                callback.onFailure(e.getMessage());
            });
    }

    // ============ 복약 관리 ============

    /**
     * 복약 정보 저장 (자녀가 부모님 복약 등록)
     */
    public void saveMedication(String parentId, String childId, String name, String dosage,
                             java.util.List<String> times, java.util.List<String> days,
                             SaveCallback callback) {
        Map<String, Object> medication = new HashMap<>();
        medication.put("parentId", parentId);
        medication.put("childId", childId);
        medication.put("name", name);
        medication.put("dosage", dosage);
        medication.put("times", times);
        medication.put("days", days);
        medication.put("isActive", true);
        medication.put("createdAt", System.currentTimeMillis());
        medication.put("updatedAt", System.currentTimeMillis());

        db.collection(COLLECTION_MEDICATIONS)
            .add(medication)
            .addOnSuccessListener(documentReference -> {
                Log.d(TAG, "Medication saved: " + documentReference.getId());
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error saving medication", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 부모님 복약 목록 가져오기
     */
    public interface GetMedicationsCallback {
        void onSuccess(java.util.List<Map<String, Object>> medications);
        void onFailure(String error);
    }

    public void getParentMedications(String parentId, GetMedicationsCallback callback) {
        db.collection(COLLECTION_MEDICATIONS)
            .whereEqualTo("parentId", parentId)
            .whereEqualTo("isActive", true)
            .get()
            .addOnSuccessListener(queryDocumentSnapshots -> {
                java.util.List<Map<String, Object>> medications = new java.util.ArrayList<>();
                queryDocumentSnapshots.forEach(doc -> {
                    Map<String, Object> data = new HashMap<>(doc.getData());
                    data.put("medicationId", doc.getId());
                    medications.add(data);
                });
                callback.onSuccess(medications);
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error getting medications", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 복약 기록 저장 (부모님이 복용 확인)
     */
    public void recordMedicationTaken(String medicationId, String parentId, SaveCallback callback) {
        Map<String, Object> record = new HashMap<>();
        record.put("medicationId", medicationId);
        record.put("userId", parentId);  // userId 필드로 저장 (MedicationRecord 모델과 일치)
        record.put("timestamp", System.currentTimeMillis());  // timestamp 필드로 저장
        record.put("taken", true);  // taken boolean으로 저장

        db.collection(COLLECTION_MEDICATION_RECORDS)
            .add(record)
            .addOnSuccessListener(documentReference -> {
                Log.d(TAG, "Medication record saved: " + documentReference.getId() +
                          ", userId: " + parentId);
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error saving medication record", e);
                callback.onFailure(e.getMessage());
            });
    }

    /**
     * 복약 삭제
     */
    public void deleteMedication(String medicationId, SaveCallback callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("isActive", false);
        updates.put("updatedAt", System.currentTimeMillis());

        db.collection(COLLECTION_MEDICATIONS)
            .document(medicationId)
            .update(updates)
            .addOnSuccessListener(aVoid -> {
                Log.d(TAG, "Medication deleted");
                callback.onSuccess();
            })
            .addOnFailureListener(e -> {
                Log.e(TAG, "Error deleting medication", e);
                callback.onFailure(e.getMessage());
            });
    }
}
