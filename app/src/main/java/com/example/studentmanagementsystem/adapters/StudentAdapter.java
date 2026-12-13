package com.example.studentmanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.models.Person;
import com.example.studentmanagementsystem.models.Student;

import java.util.ArrayList;

/** Shows the student list in a RecyclerView. */
public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.VH> {
    public interface OnStudentClickListener { void onStudentClick(Student student); }

    private ArrayList<Student> students;
    private final OnStudentClickListener listener;

    public StudentAdapter(ArrayList<Student> students, OnStudentClickListener listener) {
        this.students = students;
        this.listener = listener;
    }

    public void setData(ArrayList<Student> students) { this.students = students; notifyDataSetChanged(); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Student s = students.get(position);
        Person p = s;                              // a Student treated as a Person (polymorphism)
        h.avatar.setText(p.getAvatarText());
        h.name.setText(p.getName());
        h.info.setText(p.getDisplayInfo());
        h.itemView.setOnClickListener(v -> listener.onStudentClick(s));
    }

    @Override
    public int getItemCount() { return students.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView avatar, name, info;
        VH(View v) {
            super(v);
            avatar = v.findViewById(R.id.tv_avatar);
            name = v.findViewById(R.id.tv_name);
            info = v.findViewById(R.id.tv_info);
        }
    }
}
