package com.israt.hrmngt.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.israt.hrmngt.R;
import com.israt.hrmngt.models.Department;
import java.util.List;

public class DepartmentAdapter extends RecyclerView.Adapter<DepartmentAdapter.ViewHolder> {
    private List<Department> list;
    private OnDepartmentClickListener listener;

    public interface OnDepartmentClickListener {
        void onDepartmentClick(Department department);
        void onDepartmentLongClick(Department department);
    }

    public DepartmentAdapter(List<Department> list, OnDepartmentClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_department, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Department dept = list.get(position);
        holder.tvName.setText(dept.getName());
        holder.tvDesc.setText(dept.getDescription());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onDepartmentClick(dept);
        });
        
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) listener.onDepartmentLongClick(dept);
            return true;
        });
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDesc;
        ViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvDeptName);
            tvDesc = v.findViewById(R.id.tvDeptDesc);
        }
    }
}