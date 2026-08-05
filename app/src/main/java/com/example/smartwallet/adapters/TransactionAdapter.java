package com.example.smartwallet.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartwallet.R;
import com.example.smartwallet.models.Transaction;
import com.example.smartwallet.utils.FormatUtils;

import java.util.List;

public class TransactionAdapter extends RecyclerView.Adapter<TransactionAdapter.ViewHolder> {

    private final Context context;
    private final List<Transaction> list;

    public TransactionAdapter(Context context, List<Transaction> list) {
        this.context = context;
        this.list    = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_transaction, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Transaction t = list.get(position);
        boolean isIncome = t.isIncome();

        // Icon letter
        String cat = t.getCategory() != null ? t.getCategory() : "?";
        h.tvIcon.setText(String.valueOf(cat.charAt(0)).toUpperCase());
        h.tvIcon.setBackgroundTintList(
                ContextCompat.getColorStateList(context,
                        isIncome ? R.color.green_light : R.color.red_light));
        h.tvIcon.setTextColor(ContextCompat.getColor(context,
                isIncome ? R.color.income_green : R.color.expense_red));

        h.tvDescription.setText(t.getDescription());
        h.tvCategory.setText(cat);
        h.tvDate.setText(FormatUtils.formatDate(t.getCreatedAt()));

        String prefix = isIncome ? "+ " : "- ";
        h.tvAmount.setText(prefix + FormatUtils.formatKES(t.getAmount()));
        h.tvAmount.setTextColor(ContextCompat.getColor(context,
                isIncome ? R.color.income_green : R.color.expense_red));
    }

    @Override
    public int getItemCount() { return list.size(); }

    public void updateList(List<Transaction> newList) {
        list.clear();
        list.addAll(newList);
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIcon, tvDescription, tvCategory, tvAmount, tvDate;

        ViewHolder(@NonNull View v) {
            super(v);
            tvIcon        = v.findViewById(R.id.tvIcon);
            tvDescription = v.findViewById(R.id.tvDescription);
            tvCategory    = v.findViewById(R.id.tvCategory);
            tvAmount      = v.findViewById(R.id.tvAmount);
            tvDate        = v.findViewById(R.id.tvDate);
        }
    }
}
