package com.example.smartcampus;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class AdminIssuesActivity extends AppCompatActivity {

    private RecyclerView rvIssues;
    private IssuesAdapter adapter;
    private List<IssueModel> issueList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_issues);

        rvIssues = findViewById(R.id.rv_admin_issues);
        rvIssues.setLayoutManager(new LinearLayoutManager(this));
        issueList = new ArrayList<>();
        adapter = new IssuesAdapter(issueList);
        rvIssues.setAdapter(adapter);

        fetchIssues();
    }

    private void fetchIssues() {
        DatabaseReference issuesRef = FirebaseDatabase.getInstance().getReference("facility_issues");
        issuesRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                issueList.clear();
                for (DataSnapshot snap : snapshot.getChildren()) {
                    String desc = snap.child("description").getValue(String.class);
                    String status = snap.child("status").getValue(String.class);
                    String base64Img = snap.child("image_data_base64").getValue(String.class);

                    if (desc != null) {
                        // Put new issues at the top of the list!
                        issueList.add(0, new IssueModel(desc, status, base64Img));
                    }
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(AdminIssuesActivity.this, "Failed to load issues.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    // ==========================================
    // NESTED MODEL & ADAPTER FOR QUICK PROTOTYPING
    // ==========================================
    class IssueModel {
        String desc, status, base64Image;
        public IssueModel(String desc, String status, String base64Image) {
            this.desc = desc; this.status = status; this.base64Image = base64Image;
        }
    }

    class IssuesAdapter extends RecyclerView.Adapter<IssuesAdapter.ViewHolder> {
        List<IssueModel> list;
        public IssuesAdapter(List<IssueModel> list) { this.list = list; }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_issue_card, parent, false);
            return new ViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            IssueModel model = list.get(position);
            holder.tvDesc.setText(model.desc);
            holder.tvStatus.setText(model.status);

            // Change color based on status
            if ("Resolved".equalsIgnoreCase(model.status)) {
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#4CAF50")); // Green
            } else {
                holder.tvStatus.setTextColor(android.graphics.Color.parseColor("#D32F2F")); // Red
            }

            // Decode the massive text string back into a real image!
            if (model.base64Image != null && !model.base64Image.isEmpty()) {
                try {
                    byte[] decodedString = Base64.decode(model.base64Image, Base64.DEFAULT);
                    Bitmap decodedByte = BitmapFactory.decodeByteArray(decodedString, 0, decodedString.length);
                    holder.ivImage.setImageBitmap(decodedByte);
                } catch (Exception e) {
                    holder.ivImage.setImageResource(android.R.drawable.ic_menu_gallery);
                }
            }
        }

        @Override
        public int getItemCount() { return list.size(); }

        class ViewHolder extends RecyclerView.ViewHolder {
            ImageView ivImage; TextView tvDesc, tvStatus;
            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                ivImage = itemView.findViewById(R.id.iv_ticket_image);
                tvDesc = itemView.findViewById(R.id.tv_ticket_desc);
                tvStatus = itemView.findViewById(R.id.tv_ticket_status);
            }
        }
    }
}