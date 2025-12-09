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
import com.seniorcare.common.model.MedicationRecord;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 복약 기록 RecyclerView 어댑터
 */
public class MedicationRecordAdapter extends RecyclerView.Adapter<MedicationRecordAdapter.ViewHolder> {

    private List<MedicationRecord> records = new ArrayList<>();
    private SimpleDateFormat dateFormat = new SimpleDateFormat("MM월 dd일 HH:mm", Locale.KOREA);

    public void setRecords(List<MedicationRecord> records) {
        this.records = records;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medication_record, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MedicationRecord record = records.get(position);

        holder.tvMedicationName.setText(record.getMedicationName());
        holder.tvTime.setText(formatTimestamp(record.getTimestamp()));

        if (record.isTaken()) {
            holder.tvStatusBadge.setText("복용완료");
            holder.tvStatusBadge.setBackgroundColor(Color.parseColor("#4CAF50"));
            holder.ivStatus.setColorFilter(Color.parseColor("#4CAF50"));
        } else {
            holder.tvStatusBadge.setText("미복용");
            holder.tvStatusBadge.setBackgroundColor(Color.parseColor("#F44336"));
            holder.ivStatus.setColorFilter(Color.parseColor("#F44336"));
        }
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    private String formatTimestamp(long timestamp) {
        return dateFormat.format(new Date(timestamp));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivStatus;
        TextView tvMedicationName;
        TextView tvTime;
        TextView tvStatusBadge;

        ViewHolder(View itemView) {
            super(itemView);
            ivStatus = itemView.findViewById(R.id.iv_status);
            tvMedicationName = itemView.findViewById(R.id.tv_medication_name);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvStatusBadge = itemView.findViewById(R.id.tv_status_badge);
        }
    }
}
