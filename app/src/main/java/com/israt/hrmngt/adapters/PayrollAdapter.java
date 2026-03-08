package com.israt.hrmngt.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.israt.hrmngt.R;
import com.israt.hrmngt.models.Payroll;

import java.util.List;

public class PayrollAdapter extends RecyclerView.Adapter<PayrollAdapter.PayrollViewHolder> {

    private List<Payroll> payrollList;

    public PayrollAdapter(List<Payroll> payrollList) {
        this.payrollList = payrollList;
    }

    @NonNull
    @Override
    public PayrollViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payroll, parent, false);
        return new PayrollViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PayrollViewHolder holder, int position) {
        Payroll payroll = payrollList.get(position);
        holder.tvName.setText(payroll.getEmployeeName());
        holder.tvMonth.setText("Month: " + payroll.getMonth());
        holder.tvSalary.setText("$" + String.format("%.2f", payroll.getNetSalary()));
    }

    @Override
    public int getItemCount() {
        return payrollList.size();
    }

    static class PayrollViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvMonth, tvSalary;

        public PayrollViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvPayrollEmpName);
            tvMonth = itemView.findViewById(R.id.tvPayrollMonth);
            tvSalary = itemView.findViewById(R.id.tvPayrollNetSalary);
        }
    }
}