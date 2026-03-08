package com.israt.hrmngt.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.israt.hrmngt.R;
import com.israt.hrmngt.models.AdvanceSalary;
import java.util.List;

public class AdvanceSalaryAdapter extends RecyclerView.Adapter<AdvanceSalaryAdapter.ViewHolder> {
    private List<AdvanceSalary> list;
    public AdvanceSalaryAdapter(List<AdvanceSalary> list) { this.list = list; }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_advance_salary, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        AdvanceSalary adv = list.get(position);
        holder.tvName.setText(adv.getEmployeeName());
        holder.tvAmount.setText("Amount: $" + String.format("%.2f", adv.getAmount()));
        holder.tvStatus.setText("Status: " + adv.getStatus());
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvAmount, tvStatus;
        ViewHolder(View v) {
            super(v);
            tvName = v.findViewById(R.id.tvAdvEmpName);
            tvAmount = v.findViewById(R.id.tvAdvAmount);
            tvStatus = v.findViewById(R.id.tvAdvStatus);
        }
    }
}