package com.seniorcare.common.firebase;

import android.content.Context;
import android.util.Log;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.UserProfileChangeRequest;
import com.seniorcare.common.network.response.AuthResponse;

/**
 * Firebase Authentication 관리자
 */
public class FirebaseAuthManager {
    private static final String TAG = "FirebaseAuthManager";
    private static FirebaseAuthManager instance;

    private final FirebaseAuth auth;
    private final Context context;

    private FirebaseAuthManager(Context context) {
        this.context = context.getApplicationContext();
        this.auth = FirebaseAuth.getInstance();
    }

    public static FirebaseAuthManager getInstance(Context context) {
        if (instance == null) {
            synchronized (FirebaseAuthManager.class) {
                if (instance == null) {
                    instance = new FirebaseAuthManager(context);
                }
            }
        }
        return instance;
    }

    /**
     * 회원가입
     */
    public interface RegisterCallback {
        void onSuccess(AuthResponse response);
        void onFailure(String error);
    }

    public void register(String phoneNumber, String password, String name,
                        String userType, RegisterCallback callback) {
        // Firebase는 이메일 기반 인증이므로 전화번호를 이메일 형식으로 변환
        String email = phoneNumberToEmail(phoneNumber);

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user = auth.getCurrentUser();
                    if (user != null) {
                        // 사용자 프로필 업데이트
                        UserProfileChangeRequest profileUpdates = new UserProfileChangeRequest.Builder()
                                .setDisplayName(name)
                                .build();

                        user.updateProfile(profileUpdates)
                            .addOnCompleteListener(profileTask -> {
                                if (profileTask.isSuccessful()) {
                                    // Firestore에 사용자 정보 저장
                                    FirebaseDataManager dataManager = FirebaseDataManager.getInstance(context);
                                    dataManager.saveUserData(user.getUid(), phoneNumber, name, userType,
                                        new FirebaseDataManager.SaveCallback() {
                                            @Override
                                            public void onSuccess() {
                                                // AuthResponse 생성 (비동기)
                                                createAuthResponse(user, phoneNumber, name, userType,
                                                    response -> callback.onSuccess(response));
                                            }

                                            @Override
                                            public void onFailure(String error) {
                                                callback.onFailure(error);
                                            }
                                        });
                                } else {
                                    callback.onFailure("프로필 업데이트 실패");
                                }
                            });
                    }
                } else {
                    String error = task.getException() != null ?
                        task.getException().getMessage() : "회원가입 실패";
                    callback.onFailure(error);
                }
            });
    }

    /**
     * 로그인
     */
    public interface LoginCallback {
        void onSuccess(AuthResponse response);
        void onFailure(String error);
    }

    public void login(String phoneNumber, String password, LoginCallback callback) {
        String email = phoneNumberToEmail(phoneNumber);

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    FirebaseUser user = auth.getCurrentUser();
                    if (user != null) {
                        // Firestore에서 사용자 정보 가져오기
                        FirebaseDataManager dataManager = FirebaseDataManager.getInstance(context);
                        dataManager.getUserData(user.getUid(), new FirebaseDataManager.GetUserCallback() {
                            @Override
                            public void onSuccess(String name, String userType) {
                                createAuthResponse(user, phoneNumber, name, userType,
                                    response -> callback.onSuccess(response));
                            }

                            @Override
                            public void onFailure(String error) {
                                // Firestore 조회 실패 시에도 기본 정보로 응답
                                String name = user.getDisplayName() != null ? user.getDisplayName() : "";
                                createAuthResponse(user, phoneNumber, name, "PARENT",
                                    response -> callback.onSuccess(response));
                            }
                        });
                    }
                } else {
                    String error = task.getException() != null ?
                        task.getException().getMessage() : "로그인 실패";
                    callback.onFailure(error);
                }
            });
    }

    /**
     * 로그아웃
     */
    public void logout() {
        auth.signOut();
    }

    /**
     * 현재 사용자 가져오기
     */
    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    /**
     * 로그인 여부 확인
     */
    public boolean isLoggedIn() {
        return auth.getCurrentUser() != null;
    }

    /**
     * 전화번호를 이메일 형식으로 변환
     * 예: 01012345678 -> 01012345678@seniorcare.local
     */
    private String phoneNumberToEmail(String phoneNumber) {
        return phoneNumber.replaceAll("[^0-9]", "") + "@seniorcare.local";
    }

    /**
     * AuthResponse 생성 (콜백 방식)
     */
    private interface AuthResponseCallback {
        void onResponse(AuthResponse response);
    }

    private void createAuthResponse(FirebaseUser user, String phoneNumber,
                                    String name, String userType, AuthResponseCallback callback) {
        AuthResponse response = new AuthResponse();
        response.setUserId(user.getUid());
        response.setPhoneNumber(phoneNumber);
        response.setName(name);
        response.setUserType(userType);
        response.setRefreshToken("");
        response.setExpiresIn(3600);

        // Firebase ID 토큰을 비동기로 가져온 후 콜백 호출
        user.getIdToken(false).addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                response.setAccessToken(task.getResult().getToken());
            } else {
                // 토큰 가져오기 실패 시 더미 토큰 설정
                response.setAccessToken("firebase_token_" + user.getUid());
            }
            callback.onResponse(response);
        });
    }
}
