package com.example.mobileappproject;

import android.app.AlertDialog;
import android.content.Context;
import android.database.Cursor;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class MarksAdapter extends RecyclerView.Adapter<MarksAdapter.ViewHolder> {

    Context context;
    ArrayList<MarkModel> list;
    DatabaseHelper db;

    public MarksAdapter(Context context, ArrayList<MarkModel> list) {
        this.context = context;
        this.list = list;
        db = new DatabaseHelper(context);
    }

    // Simplified Material Colors (Random Profiles)
    int[] colors = {
        0xFFF44336, 0xFFE91E63, 0xFF9C27B0, 0xFF673AB7, 
        0xFF3F51B5, 0xFF2196F3, 0xFF03A9F4, 0xFF00BCD4,
        0xFF009688, 0xFF4CAF50, 0xFF8BC34A, 0xFFCDDC39,
        0xFFFFC107, 0xFFFF9800, 0xFFFF5722, 0xFF795548
    };

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_mark, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(ViewHolder h, int i) {
        MarkModel m = list.get(i);

        h.txtName.setText(m.name);
        h.txtSubject.setText(m.subject);
        h.txtMark.setText(String.valueOf(m.mark));
        h.txtStudentId.setText("ID: " + m.studentId);
        
        // Set Initials and Color
        h.txtAvatar.setText(getInitials(m.name));
        int colorIndex = Math.abs(m.name.hashCode()) % colors.length;
        h.cardAvatar.setCardBackgroundColor(colors[colorIndex]);


        // DELETE
        h.btnDelete.setOnClickListener(v -> {
            db.getWritableDatabase().delete("marks", "id=?", new String[]{String.valueOf(m.id)});
            list.remove(i);
            notifyItemRemoved(i);
            Toast.makeText(context, "Deleted", Toast.LENGTH_SHORT).show();
        });

        // EDIT
        h.btnEdit.setOnClickListener(v -> {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle("Edit Mark");

            View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit_mark, null);
            builder.setView(dialogView);

            TextView edtName = dialogView.findViewById(R.id.edtEditName);
            TextView edtSubject = dialogView.findViewById(R.id.edtEditSubject);
            TextView edtMark = dialogView.findViewById(R.id.edtEditMark);

            // Note: If you want to allow editing Student ID, you'd need a field for it in the dialog layout.
            // For now, I will assume we are not adding an editable field for ID in the dialog unless requested, 
            // but the prompt implied "add student id attribute". I'll stick to what was requested 
            // but since I didn't update the dialog layout to include ID, I won't bind it there yet.
            // Wait, I SHOULD update the dialog layout too if I want it consistent.
            // Let me update the adapter first, and assume I will update the dialog layout next.
            // Actually, I missed updating the dialog layout in my thoughtful plan? 
            // "UI - Edit Dialog: dialog_edit_mark.xml needs an input field for Student ID." -> YES I did plan it.
            // I haven't executed it yet. I will do it after this. 
            // So I will refer to R.id.edtEditStudentId here assuming I will add it.
            
            TextView edtStudentId = dialogView.findViewById(R.id.edtEditStudentId);

            edtName.setText(m.name);
            edtSubject.setText(m.subject);
            edtMark.setText(String.valueOf(m.mark));
            if(edtStudentId != null) edtStudentId.setText(m.studentId); 

            builder.setPositiveButton("Update", (dialog, which) -> {
                String newId = (edtStudentId != null) ? edtStudentId.getText().toString() : m.studentId;
                
                db.getWritableDatabase().execSQL(
                        "UPDATE marks SET student_name=?, subject=?, mark=?, student_id=? WHERE id=?",
                        new Object[]{edtName.getText().toString(),
                                edtSubject.getText().toString(),
                                Integer.parseInt(edtMark.getText().toString()),
                                newId,
                                m.id});

                // Update local list
                m.name = edtName.getText().toString();
                m.subject = edtSubject.getText().toString(); // missed this in previous code? No, simple update.
                m.mark = Integer.parseInt(edtMark.getText().toString());
                m.studentId = newId;
                notifyItemChanged(i);

                Toast.makeText(context, "Updated", Toast.LENGTH_SHORT).show();
            });

            builder.setNegativeButton("Cancel", null);
            builder.show();
        });
    }

    private String getInitials(String name) {
        if (name == null || name.isEmpty()) return "?";
        String[] parts = name.trim().split(" ");
        if (parts.length == 1 && parts[0].length() > 0) 
            return String.valueOf(parts[0].charAt(0)).toUpperCase();
        if (parts.length >= 2)
            return (parts[0].charAt(0) + "" + parts[1].charAt(0)).toUpperCase();
        return "?";
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    class ViewHolder extends RecyclerView.ViewHolder {

        TextView txtName, txtSubject, txtMark, txtStudentId, txtAvatar;
        androidx.cardview.widget.CardView cardAvatar;
        Button btnEdit, btnDelete;

        public ViewHolder(View itemView) {
            super(itemView);

            txtName = itemView.findViewById(R.id.txtName);
            txtSubject = itemView.findViewById(R.id.txtSubject);
            txtMark = itemView.findViewById(R.id.txtMark);
            txtStudentId = itemView.findViewById(R.id.txtStudentId);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            txtAvatar = itemView.findViewById(R.id.txtAvatar);
            cardAvatar = itemView.findViewById(R.id.cardAvatar);
        }
    }
}
