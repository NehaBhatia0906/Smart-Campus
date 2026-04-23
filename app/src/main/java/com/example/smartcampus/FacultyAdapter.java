package com.example.smartcampus;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ServerValue;
import com.google.firebase.database.ValueEventListener;

import java.util.HashMap;
import java.util.List;

public class FacultyAdapter extends RecyclerView.Adapter<FacultyAdapter.ViewHolder> {

    private List<FacultyModel> facultyList;
    private Context context;
    private String studentName; // To attach to the ticket

    public FacultyAdapter(Context context, List<FacultyModel> facultyList, String studentName) {
        this.context = context;
        this.facultyList = facultyList;
        this.studentName = studentName;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_faculty_card, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FacultyModel model = facultyList.get(position);

        holder.tvName.setText(model.name);
        holder.tvDetails.setText(model.designation + " | " + model.cabin);

        // Handle Availability Status
        if (model.is_in_cabin) {
            holder.tvStatus.setText("In Cabin");
            holder.tvStatus.setTextColor(Color.parseColor("#2E7D32")); // Green
            holder.statusDot.setBackgroundColor(Color.parseColor("#4CAF50")); // Green Dot (Fallback if drawable missing)
            holder.btnBook.setEnabled(true);
            holder.btnBook.setText("Book Office Hour");
            holder.btnBook.setBackgroundColor(Color.parseColor("#152873")); // Navy Blue
        } else {
            holder.tvStatus.setText("Unavailable");
            holder.tvStatus.setTextColor(Color.parseColor("#D32F2F")); // Red
            holder.statusDot.setBackgroundColor(Color.parseColor("#F44336")); // Red Dot
            holder.btnBook.setEnabled(false);
            holder.btnBook.setText("Currently Unavailable");
            holder.btnBook.setBackgroundColor(Color.parseColor("#9E9E9E")); // Gray
        }

        holder.btnBook.setOnClickListener(v -> showBookingDialog(model));
    }

    @Override
    public int getItemCount() {
        return facultyList.size();
    }

    private void showBookingDialog(FacultyModel model) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_book_appointment, null);
        builder.setView(dialogView);

        AlertDialog dialog = builder.create();

        EditText etReason = dialogView.findViewById(R.id.et_meeting_reason);
        Button btnConfirm = dialogView.findViewById(R.id.btn_confirm_request);
        ((TextView) dialogView.findViewById(R.id.tv_prof_name)).setText("with " + model.name);

        btnConfirm.setOnClickListener(v -> {
            String reason = etReason.getText().toString().trim();
            if (reason.isEmpty()) {
                etReason.setError("Please enter a reason");
                return;
            }

            // 🚨 THIS IS THE "LIVE FLEX" CODE 🚨
            String studentUid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            DatabaseReference requestRef = FirebaseDatabase.getInstance().getReference("appointment_requests").push();

            HashMap<String, Object> ticket = new HashMap<>();
            ticket.put("studentUid", studentUid);
            ticket.put("studentName", studentName);
            ticket.put("profId", model.id);
            ticket.put("profName", model.name);
            ticket.put("reason", reason);
            ticket.put("status", "pending");
            ticket.put("timestamp", ServerValue.TIMESTAMP);

            requestRef.setValue(ticket).addOnSuccessListener(aVoid -> {
                dialog.dismiss();
                Toast.makeText(context, "Request Sent to " + model.name + "!", Toast.LENGTH_LONG).show();
            });
        });

        dialog.show();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDetails, tvStatus;
        View statusDot;
        Button btnBook;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_faculty_name);
            tvDetails = itemView.findViewById(R.id.tv_faculty_details);
            tvStatus = itemView.findViewById(R.id.tv_faculty_status);
            statusDot = itemView.findViewById(R.id.status_dot);
            btnBook = itemView.findViewById(R.id.btn_book_hour);
        }
    }

    private void listenForApproval(String requestId) {
        // Point exactly to the ticket that was just created
        DatabaseReference ticketRef = FirebaseDatabase.getInstance().getReference("appointment_requests").child(requestId);

        ticketRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    String status = snapshot.child("status").getValue(String.class);
                    String profName = snapshot.child("profName").getValue(String.class);

                    // If the professor (or you, in the demo) changes it to "approved"
                    if ("approved".equals(status)) {
                        new AlertDialog.Builder(context)
                                .setTitle("✅ Meeting Confirmed!")
                                .setMessage(profName + " has approved your request. Head to their cabin now.")
                                .setPositiveButton("Got it", null)
                                .setCancelable(false)
                                .show();

                        // Stop listening so the popup doesn't keep appearing
                        ticketRef.removeEventListener(this);
                    }
                    // Let's add a decline option just in case!
                    else if ("declined".equals(status)) {
                        new AlertDialog.Builder(context)
                                .setTitle("❌ Meeting Declined")
                                .setMessage(profName + " is currently busy. Please try again later.")
                                .setPositiveButton("Okay", null)
                                .show();

                        ticketRef.removeEventListener(this);
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });
    }
}