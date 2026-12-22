package com.example.giaodien_btl;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class AdapterSubTask extends RecyclerView.Adapter<AdapterSubTask.SubTaskViewHolder> {

    private final List<CongViecCon> list;
    private final OnSubTaskClickListener listener;

    public interface OnSubTaskClickListener {
        void onCheckChanged(CongViecCon subTask, boolean isChecked);
    }

    public AdapterSubTask(List<CongViecCon> list, OnSubTaskClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SubTaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.layout_item_subtask, parent, false);
        return new SubTaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubTaskViewHolder holder, int position) {
        CongViecCon item = list.get(position);
        holder.textView.setText(item.getNoiDung());
        holder.checkBox.setChecked(item.isDaHoanThanh());
        
        if (item.isDaHoanThanh()) {
            holder.textView.setPaintFlags(holder.textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.chu_phu));
        } else {
            holder.textView.setPaintFlags(holder.textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            holder.textView.setTextColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.chu_tieuh_de));
        }

        holder.checkBox.setOnClickListener(v -> listener.onCheckChanged(item, holder.checkBox.isChecked()));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class SubTaskViewHolder extends RecyclerView.ViewHolder {
        TextView textView;
        CheckBox checkBox;

        public SubTaskViewHolder(@NonNull View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.text_subtask_content);
            checkBox = itemView.findViewById(R.id.check_subtask);
        }
    }
}