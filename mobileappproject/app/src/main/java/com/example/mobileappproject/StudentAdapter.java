package com.example.mobileappproject; // Refreshed package declaration

import android.app.AlertDialog;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> {

    Context context;
    ArrayList<StudentModel> list;
    DatabaseHelper db;

    public StudentAdapter(Context context, ArrayList<StudentModel> list) {
        this.context = context;
        this.list = list;
        db = new DatabaseHelper(context);
    }

    // Simplified Material Colors
    int[] colors = {
        0xFFF44336, 0xFFE91E63, 0xFF9C27B0, 0xFF673AB7, 
        0xFF3F51B5, 0xFF2196F3, 0xFF03A9F4, 0xFF00BCD4,
        0xFF009688, 0xFF4CAF50, 0xFF8BC34A, 0xFFCDDC39,
        0xFFFFC107, 0xFFFF9800, 0xFFFF5722, 0xFF795548
    };

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_student, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int i) {
        StudentModel s = list.get(i);

        h.txtName.setText(s.name);
        h.txtId.setText("ID: " + s.rollNo);

        // Set Initials
        h.txtAvatar.setText(getInitials(s.name));
        
        // Set Random Color (Consistent by Name Hash)
        int colorIndex = Math.abs(s.name.hashCode()) % colors.length;
        h.cardAvatar.setCardBackgroundColor(colors[colorIndex]);

        h.btnAddMark.setOnClickListener(v -> {
            showAddMarkDialog(s);
        });
    }
    
    // Helper for initials
    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split(" ");
        if (parts.length == 1 && parts[0].length() > 0) 
            return String.valueOf(parts[0].charAt(0)).toUpperCase();
        if (parts.length >= 2)
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        return "?";
    }

    private void showAddMarkDialog(StudentModel s) {
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle("Grade: " + s.name);

        View view = LayoutInflater.from(context).inflate(R.layout.dialog_edit_mark, null); 
        builder.setView(view);

        TextView edtName = view.findViewById(R.id.edtEditName);
        TextView edtId = view.findViewById(R.id.edtEditStudentId);
        EditText edtSubject = view.findViewById(R.id.edtEditSubject);
        EditText edtMark = view.findViewById(R.id.edtEditMark);

        // Pre-fill and Disable Name/ID
        if (edtName != null) {
            edtName.setText(s.name); // This might be null if view not found?
            edtName.setEnabled(false);
        }
        if (edtId != null) {
            edtId.setText(s.rollNo);
            edtId.setEnabled(false);
        }
        
        // Focus on Subject
        edtSubject.requestFocus();

        builder.setPositiveButton("Save", (dialog, which) -> {
            String subject = edtSubject.getText().toString();
            String markStr = edtMark.getText().toString();

            if (subject.isEmpty() || markStr.isEmpty()) {
                Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean success = db.addMark(s.name, subject, Integer.parseInt(markStr), s.rollNo);
            if(success) {
                Toast.makeText(context, "Mark Added", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(context, "Error adding mark", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtName, txtId, txtAvatar;
        androidx.cardview.widget.CardView cardAvatar;
        Button btnAddMark;

        public ViewHolder(View itemView) {
            super(itemView);
            txtName = itemView.findViewById(R.id.txtStudentName);
            txtId = itemView.findViewById(R.id.txtStudentId);
            btnAddMark = itemView.findViewById(R.id.btnAddMark);
            txtAvatar = itemView.findViewById(R.id.txtAvatar);
            cardAvatar = itemView.findViewById(R.id.cardAvatar);
        }
    }
}
