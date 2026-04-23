package com.example.smartcampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AcademicsAdapter extends RecyclerView.Adapter<AcademicsAdapter.ViewHolder> {

    private List<SemesterResultModel> resultList;

    public AcademicsAdapter(List<SemesterResultModel> resultList) {
        this.resultList = resultList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_semester_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        SemesterResultModel model = resultList.get(position);
        holder.tvSemesterName.setText(model.semesterName);
        holder.tvSgpa.setText(model.sgpa);
        holder.tvCgpa.setText(model.cgpa);
        holder.tvPercentage.setText("(" + model.percentage + "%)"); // Stamps the percentage
    }

    @Override
    public int getItemCount() {
        return resultList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSemesterName, tvSgpa, tvCgpa, tvPercentage;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSemesterName = itemView.findViewById(R.id.tv_semester_name);
            tvSgpa = itemView.findViewById(R.id.tv_sgpa);
            tvCgpa = itemView.findViewById(R.id.tv_cgpa);
            tvPercentage = itemView.findViewById(R.id.tv_percentage); // Connects to XML
        }
    }
}