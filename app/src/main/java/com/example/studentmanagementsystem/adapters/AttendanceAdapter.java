package com.example.studentmanagementsystem.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.models.AttendanceRecord;

import java.util.ArrayList;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.VH> {
    public interface Listener { void onDelete(AttendanceRecord record); }

    private ArrayList<AttendanceRecord> records;
    private final Listener listener;

    public AttendanceAdapter(ArrayList<AttendanceRecord> records, Listener listener) { this.records = records; this.listener = listener; }
    public void setData(ArrayList<AttendanceRecord> records) { this.records = records; notifyDataSetChanged(); }

    @NonNull @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        final AttendanceRecord r = records.get(position);
        h.date.setText(r.getDate());
        h.day.setText("Attendance record");
        h.status.setText(r.getStatus());
        h.status.setTextColor(Color.parseColor(r.isPresent() ? "#2ECC71" : "#E74C3C"));
        h.delete.setOnClickListener(v -> listener.onDelete(r));
    }

    @Override
    public int getItemCount() { return records.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView date, day, status;
        View delete;
        VH(View v) {
            super(v);
            date = v.findViewById(R.id.tv_date);
            day = v.findViewById(R.id.tv_day);
            status = v.findViewById(R.id.tv_status);
            delete = v.findViewById(R.id.ib_delete);
        }
    }
}
