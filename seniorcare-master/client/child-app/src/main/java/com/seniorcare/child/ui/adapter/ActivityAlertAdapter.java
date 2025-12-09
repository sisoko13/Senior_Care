package com.seniorcare.child.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.seniorcare.child.R;
import com.seniorcare.common.model.Alert;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 활동 알림 RecyclerView 어댑터
 */
public class ActivityAlertAdapter extends RecyclerView.Adapter<ActivityAlertAdapter.ViewHolder> {

    private List<Alert> alerts = new ArrayList<>();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MM월 dd일 HH:mm", Locale.KOREA);

    public void setAlerts(List<Alert> alerts) {
        this.alerts = alerts;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity_alert, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Alert alert = alerts.get(position);

        String type = alert.getType();
        holder.tvAlertType.setText(getAlertTypeText(type));
        holder.tvMessage.setText(alert.getMessage());
        holder.tvTime.setText(formatTimestamp(alert.getTimestamp()));

        // 알림 유형별 아이콘 및 색상
        int iconRes = R.drawable.ic_warning;
        int color = Color.parseColor("#FF9800");

        switch (type != null ? type : "") {
            case "SOS":
                iconRes = R.drawable.ic_warning;
                color = Color.parseColor("#F44336");
                break;
            case "FALL":
                iconRes = R.drawable.ic_warning;
                color = Color.parseColor("#F44336");
                break;
            case "INACTIVITY":
                iconRes = R.drawable.ic_warning;
                color = Color.parseColor("#FF9800");
                break;
            case "SAFE_ZONE":
                iconRes = R.drawable.ic_location;
                color = Color.parseColor("#FF9800");
                break;
            case "MEDICATION":
                iconRes = R.drawable.ic_medication;
                color = Color.parseColor("#FF9800");
                break;
            case "MEDICATION_TAKEN":
                iconRes = R.drawable.ic_medication;
                color = Color.parseColor("#4CAF50");
                break;
        }

        holder.ivAlertIcon.setImageResource(iconRes);
        holder.ivAlertIcon.setColorFilter(color);

        // 해결 여부 표시
        if (alert.isResolved()) {
            holder.tvStatusBadge.setVisibility(View.VISIBLE);
            holder.tvStatusBadge.setText("해결완료");
            holder.tvStatusBadge.setBackgroundColor(Color.parseColor("#4CAF50"));
        } else {
            holder.tvStatusBadge.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return alerts.size();
    }

    private String getAlertTypeText(String type) {
        if (type == null) return "알림";

        switch (type) {
            case "SOS":
                return "긴급 SOS";
            case "FALL":
                return "낙상 감지";
            case "INACTIVITY":
                return "무활동 감지";
            case "SAFE_ZONE":
                return "안전구역 이탈";
            case "MEDICATION":
                return "복약 미완료";
            case "MEDICATION_TAKEN":
                return "복약 완료";
            default:
                return "알림";
        }
    }

    private String formatTimestamp(long timestamp) {
        return dateFormat.format(new Date(timestamp));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivAlertIcon;
        TextView tvAlertType;
        TextView tvMessage;
        TextView tvTime;
        TextView tvStatusBadge;

        ViewHolder(View itemView) {
            super(itemView);
            ivAlertIcon = itemView.findViewById(R.id.iv_alert_icon);
            tvAlertType = itemView.findViewById(R.id.tv_alert_type);
            tvMessage = itemView.findViewById(R.id.tv_message);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvStatusBadge = itemView.findViewById(R.id.tv_status_badge);
        }
    }
}
