package com.israt.hrmngt.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.israt.hrmngt.R;
import com.israt.hrmngt.models.Employee;

import java.io.File;
import java.util.List;

public class EmployeeAdapter extends RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder> {

    private List<Employee> employeeList;
    private OnEmployeeClickListener listener;

    public interface OnEmployeeClickListener {
        void onEmployeeClick(Employee employee);
        void onEmployeeLongClick(Employee employee);
    }

    public EmployeeAdapter(List<Employee> employeeList, OnEmployeeClickListener listener) {
        this.employeeList = employeeList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public EmployeeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_employee, parent, false);
        return new EmployeeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmployeeViewHolder holder, int position) {
        Employee employee = employeeList.get(position);
        holder.tvName.setText(employee.getName());
        holder.tvPosition.setText(employee.getPosition() + " - " + employee.getDepartment());
        holder.tvSalary.setText("Salary: $" + String.format("%.2f", employee.getSalary()));

        // Load image using Glide from local path
        if (employee.getProfileImagePath() != null && !employee.getProfileImagePath().isEmpty()) {
            File imgFile = new File(employee.getProfileImagePath());
            if (imgFile.exists()) {
                Glide.with(holder.itemView.getContext())
                        .load(imgFile)
                        .placeholder(android.R.drawable.ic_menu_report_image)
                        .error(android.R.drawable.ic_menu_report_image)
                        .into(holder.ivProfile);
            } else {
                holder.ivProfile.setImageResource(android.R.drawable.ic_menu_report_image);
            }
        } else {
            holder.ivProfile.setImageResource(android.R.drawable.ic_menu_report_image);
        }

        holder.itemView.setOnClickListener(v -> listener.onEmployeeClick(employee));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onEmployeeLongClick(employee);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return employeeList.size();
    }

    static class EmployeeViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvPosition, tvSalary;
        ImageView ivProfile;

        public EmployeeViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvEmpName);
            tvPosition = itemView.findViewById(R.id.tvEmpPosition);
            tvSalary = itemView.findViewById(R.id.tvEmpSalary);
            ivProfile = itemView.findViewById(R.id.ivEmployeePhoto);
        }
    }
}