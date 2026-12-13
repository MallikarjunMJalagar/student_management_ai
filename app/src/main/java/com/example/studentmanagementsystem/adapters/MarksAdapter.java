package com.example.studentmanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.models.MarksRecord;

import java.util.ArrayList;
import java.util.Locale;

public class MarksAdapter extends RecyclerView.Adapter<MarksAdapter.VH> {
    public interface Listener { void onDelete(MarksRecord record); }

    private ArrayList<MarksRecord> records;
    private final Listener listener;

    public MarksAdapter(ArrayList<MarksRecord> records, Listener listener) { this.records = records; this.listener = listener; }
    public void setData(ArrayList<MarksRecord> records) { this.records = records; notifyDataSetChanged(); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_marks, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final MarksRecord r = records.get(position);
        h.course.setText(r.getCourseName());
        h.score.setText(String.format(Locale.US, "%.0f / %.0f  (%.1f%%)", r.getMarksObtained(), r.getMaxMarks(), r.calculatePercentage()));
        h.grade.setText(r.getGrade());
        h.delete.setOnClickListener(v -> listener.onDelete(r));
    }

    @Override
    public int getItemCount() { return records.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView course, score, grade;
        View delete;
        VH(View v) {
            super(v);
            course = v.findViewById(R.id.tv_course);
            score = v.findViewById(R.id.tv_score);
            grade = v.findViewById(R.id.tv_grade);
            delete = v.findViewById(R.id.ib_delete);
        }
    }
}
