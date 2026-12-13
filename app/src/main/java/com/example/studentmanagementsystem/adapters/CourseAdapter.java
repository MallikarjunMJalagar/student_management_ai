package com.example.studentmanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.models.Course;

import java.util.ArrayList;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.VH> {
    public interface Listener { void onEdit(Course c); void onDelete(Course c); }

    private ArrayList<Course> courses;
    private final Listener listener;

    public CourseAdapter(ArrayList<Course> courses, Listener listener) { this.courses = courses; this.listener = listener; }
    public void setData(ArrayList<Course> courses) { this.courses = courses; notifyDataSetChanged(); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final Course c = courses.get(position);
        h.title.setText(c.getCode() + " - " + c.getName());
        h.meta.setText(c.getDepartment());
        h.credits.setText(c.getCredits() + " cr");
        h.edit.setOnClickListener(v -> listener.onEdit(c));
        h.delete.setOnClickListener(v -> listener.onDelete(c));
    }

    @Override
    public int getItemCount() { return courses.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, meta, credits;
        View edit, delete;
        VH(View v) {
            super(v);
            title = v.findViewById(R.id.tv_course_title);
            meta = v.findViewById(R.id.tv_course_meta);
            credits = v.findViewById(R.id.tv_credits);
            edit = v.findViewById(R.id.ib_edit);
            delete = v.findViewById(R.id.ib_delete);
        }
    }
}
