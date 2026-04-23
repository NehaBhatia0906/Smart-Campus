package com.example.smartcampus;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {

    private List<SubjectModel> subjectList;

    public AttendanceAdapter(List<SubjectModel> subjectList) {
        this.subjectList = subjectList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // This links to the beautiful XML card you just created!
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SubjectModel subject = subjectList.get(position);

        holder.tvSubject.setText(subject.subjectName);
        holder.tvFraction.setText(subject.totalAttended + "/" + subject.totalConducted + " Classes");

        // Prevent division by zero
        if (subject.totalConducted == 0) {
            holder.tvPercentage.setText("N/A");
            holder.tvStatus.setText("Classes haven't started yet.");
            holder.tvStatus.setTextColor(Color.GRAY);
            return;
        }

        // 1. Calculate Percentage
        double percentage = ((double) subject.totalAttended / subject.totalConducted) * 100;
        holder.tvPercentage.setText(String.format("%.0f%%", percentage));

        // 2. The Safe/Danger Bunk Calculator Math
        double target = 0.75; // VESIT 75% Rule

        if (percentage >= 75.0) {
            // SAFE STATUS
            int safeToMiss = (int) Math.floor((subject.totalAttended / target) - subject.totalConducted);

            holder.tvPercentage.setTextColor(Color.parseColor("#4CAF50")); // Green
            holder.tvStatus.setTextColor(Color.parseColor("#388E3C")); // Dark Green

            if (safeToMiss == 0) {
                holder.tvStatus.setText("Borderline: Cannot miss next class");
                holder.tvStatus.setTextColor(Color.parseColor("#F57C00")); // Orange
            } else {
                holder.tvStatus.setText("Safe: You can miss " + safeToMiss + " more classes");
            }
        } else {
            // DANGER STATUS
            int requiredToAttend = (int) Math.ceil(((target * subject.totalConducted) - subject.totalAttended) / (1.0 - target));

            holder.tvPercentage.setTextColor(Color.parseColor("#D32F2F")); // Red
            holder.tvStatus.setTextColor(Color.parseColor("#D32F2F")); // Red
            holder.tvStatus.setText("Danger: Must attend next " + requiredToAttend + " classes");
        }
    }

    @Override
    public int getItemCount() {
        return subjectList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubject, tvPercentage, tvFraction, tvStatus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Linking the IDs from your XML
            tvSubject = itemView.findViewById(R.id.tv_card_subject);
            tvPercentage = itemView.findViewById(R.id.tv_card_percentage);
            tvFraction = itemView.findViewById(R.id.tv_card_fraction);
            tvStatus = itemView.findViewById(R.id.tv_card_status);
        }
    }
}