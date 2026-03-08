package com.israt.hrmngt.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.israt.hrmngt.R;
import com.israt.hrmngt.models.Attendance;
import java.util.List;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.ViewHolder> {
    private List<Attendance> list;
    public AttendanceAdapter(List<Attendance> list) { this.list = list; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_attendance, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Attendance att = list.get(position);
        holder.tvDate.setText(att.getDate());
        holder.tvTime.setText("In: " + att.getCheckInTime() + " - Out: " + att.getCheckOutTime());
        holder.tvStatus.setText(att.getStatus());
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvTime, tvStatus;
        ViewHolder(View v) {
            super(v);
            tvDate = v.findViewById(R.id.tvAttDate);
            tvTime = v.findViewById(R.id.tvAttTime);
            tvStatus = v.findViewById(R.id.tvAttStatus);
        }
    }
}