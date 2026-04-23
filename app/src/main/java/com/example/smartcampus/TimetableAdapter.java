package com.example.smartcampus;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class TimetableAdapter extends RecyclerView.Adapter<TimetableAdapter.ViewHolder> {

    private List<TimetableModel> classList;

    public TimetableAdapter(List<TimetableModel> classList) {
        this.classList = classList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_timetable, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TimetableModel model = classList.get(position);

        holder.tvTime.setText(model.time);
        holder.tvSubject.setText(model.subject);
        holder.tvType.setText(model.type);

        // Handle breaks vs actual classes
        if (model.subject.equalsIgnoreCase("BREAK")) {
            holder.tvFacultyRoom.setText("Take a breather!");
            holder.tvType.setTextColor(Color.parseColor("#757575")); // Gray
        } else {
            holder.tvFacultyRoom.setText("Prof. " + model.faculty + " | Room: " + model.room);
            if (model.type.equalsIgnoreCase("Lab")) {
                holder.tvType.setTextColor(Color.parseColor("#1565C0")); // Blue for Lab
            } else {
                holder.tvType.setTextColor(Color.parseColor("#2E7D32")); // Green for Theory
            }
        }
    }

    @Override
    public int getItemCount() {
        return classList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTime, tvSubject, tvType, tvFacultyRoom;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvSubject = itemView.findViewById(R.id.tv_subject);
            tvType = itemView.findViewById(R.id.tv_type);
            tvFacultyRoom = itemView.findViewById(R.id.tv_faculty_room);
        }
    }
}