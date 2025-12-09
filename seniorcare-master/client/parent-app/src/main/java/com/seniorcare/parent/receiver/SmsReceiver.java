package com.seniorcare.parent.receiver;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsMessage;
import android.util.Log;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.seniorcare.common.util.PreferenceManager;
import com.seniorcare.parent.R;
import com.seniorcare.parent.ui.activity.MainActivity;

import java.util.regex.Pattern;

/**
 * SMS 스미싱 감지 리시버
 * - 수신된 SMS를 분석하여 스미싱 의심 문자 감지
 * - 온디바이스 패턴 매칭으로 실시간 감지
 */
public class SmsReceiver extends BroadcastReceiver {

    private static final String TAG = "SmsReceiver";
    private static final String CHANNEL_ID = "smishing_alert_channel";
    private static final int NOTIFICATION_ID = 3001;

    // 스미싱 의심 키워드 패턴
    private static final String[] SMISHING_KEYWORDS = {
            "택배.*배송.*확인",
            "카드.*승인.*취소",
            "계좌.*이체.*확인",
            "대출.*승인.*완료",
            "정부지원금.*신청",
            "국민지원금.*대상",
            "건강보험.*환급",
            "국세청.*환급",
            "법원.*출석",
            "경찰.*소환",
            "검찰.*수사",
            "당첨.*축하",
            "무료.*쿠폰",
            "긴급.*재난",
            "본인확인.*필요"
    };

    // URL 패턴
    private static final Pattern URL_PATTERN = Pattern.compile(
            "(https?://)?[a-zA-Z0-9가-힣.-]+\\.[a-zA-Z]{2,}(/[^\\s]*)?"
    );

    // 단축 URL 도메인
    private static final String[] SUSPICIOUS_DOMAINS = {
            "bit.ly", "goo.gl", "tinyurl.com", "t.co",
            "cutt.ly", "is.gd", "v.gd", "shorte.st"
    };

    @Override
    public void onReceive(Context context, Intent intent) {
        if (!"android.provider.Telephony.SMS_RECEIVED".equals(intent.getAction())) {
            return;
        }

        PreferenceManager preferenceManager = PreferenceManager.getInstance(context);
        if (!preferenceManager.getBoolean("smishing_detection_enabled", true)) {
            return;
        }

        Bundle bundle = intent.getExtras();
        if (bundle == null) return;

        Object[] pdus = (Object[]) bundle.get("pdus");
        if (pdus == null) return;

        String format = bundle.getString("format");

        for (Object pdu : pdus) {
            SmsMessage smsMessage;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                smsMessage = SmsMessage.createFromPdu((byte[]) pdu, format);
            } else {
                smsMessage = SmsMessage.createFromPdu((byte[]) pdu);
            }

            String sender = smsMessage.getOriginatingAddress();
            String messageBody = smsMessage.getMessageBody();

            Log.d(TAG, "SMS received from: " + sender);

            // 스미싱 분석
            SmishingAnalysisResult result = analyzeMessage(messageBody);

            if (result.isSuspicious) {
                Log.w(TAG, "Smishing detected! Reason: " + result.reason);
                showSmishingAlert(context, sender, messageBody, result.reason);
            }
        }
    }

    /**
     * 메시지 분석
     */
    private SmishingAnalysisResult analyzeMessage(String message) {
        SmishingAnalysisResult result = new SmishingAnalysisResult();
        int suspicionScore = 0;
        StringBuilder reasons = new StringBuilder();

        // 1. 스미싱 키워드 검사
        for (String keyword : SMISHING_KEYWORDS) {
            if (Pattern.compile(keyword, Pattern.CASE_INSENSITIVE).matcher(message).find()) {
                suspicionScore += 30;
                reasons.append("의심 키워드 포함, ");
                break;
            }
        }

        // 2. URL 포함 여부 검사
        if (URL_PATTERN.matcher(message).find()) {
            suspicionScore += 20;

            // 단축 URL 검사
            String lowerMessage = message.toLowerCase();
            for (String domain : SUSPICIOUS_DOMAINS) {
                if (lowerMessage.contains(domain)) {
                    suspicionScore += 30;
                    reasons.append("단축 URL 포함, ");
                    break;
                }
            }
        }

        // 3. 긴급성 강조 표현 검사
        if (message.contains("즉시") || message.contains("긴급") ||
                message.contains("당장") || message.contains("지금 바로")) {
            suspicionScore += 15;
            reasons.append("긴급성 강조, ");
        }

        // 4. 개인정보 요청 패턴 검사
        if (message.contains("비밀번호") || message.contains("주민등록") ||
                message.contains("계좌번호") || message.contains("카드번호")) {
            suspicionScore += 40;
            reasons.append("개인정보 요청, ");
        }

        // 5. 발신 번호 패턴 검사 (알 수 없는 번호)
        // 발신 번호가 특수한 형태일 경우 추가 점수

        result.isSuspicious = suspicionScore >= 50;
        result.score = suspicionScore;
        result.reason = reasons.length() > 0 ?
                reasons.substring(0, reasons.length() - 2) : "의심스러운 패턴";

        return result;
    }

    private void showSmishingAlert(Context context, String sender, String message, String reason) {
        createNotificationChannel(context);

        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra("show_smishing_warning", true);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        String alertMessage = "발신: " + sender + "\n사유: " + reason +
                "\n\n⚠️ 링크를 클릭하지 마세요!";

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_warning)
                .setContentTitle(context.getString(R.string.smishing_alert_title))
                .setContentText("의심스러운 문자가 감지되었습니다")
                .setStyle(new NotificationCompat.BigTextStyle().bigText(alertMessage))
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setColor(context.getResources().getColor(R.color.status_danger, null));

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        notificationManager.notify(NOTIFICATION_ID, builder.build());
    }

    private void createNotificationChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.smishing_channel),
                    NotificationManager.IMPORTANCE_HIGH
            );
            channel.setDescription(context.getString(R.string.smishing_channel_desc));

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }
    }

    /**
     * 분석 결과 클래스
     */
    private static class SmishingAnalysisResult {
        boolean isSuspicious = false;
        int score = 0;
        String reason = "";
    }
}
