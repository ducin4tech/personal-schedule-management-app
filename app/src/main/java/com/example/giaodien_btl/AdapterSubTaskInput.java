package com.example.giaodien_btl;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

// Danh sách các bước thực hiện (sub-task) người dùng vừa nhập trong form Thêm công việc,
// cho phép thêm NHIỀU bước trước khi lưu công việc chính, và xóa bớt nếu nhập nhầm.
public class AdapterSubTaskInput extends RecyclerView.Adapter<AdapterSubTaskInput.ViewHolder> {

    public interface OnRemoveListener {
        void onRemove(int position);
    }

    private final List<String> danhSachBuoc;
    private final OnRemoveListener onRemoveListener;

    public AdapterSubTaskInput(List<String> danhSachBuoc, OnRemoveListener onRemoveListener) {
        this.danhSachBuoc = danhSachBuoc;
        this.onRemoveListener = onRemoveListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.layout_item_subtask_input, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.textContent.setText(danhSachBuoc.get(position));
        holder.btnRemove.setOnClickListener(v -> onRemoveListener.onRemove(holder.getBindingAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return danhSachBuoc.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textContent;
        ImageButton btnRemove;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textContent = itemView.findViewById(R.id.text_subtask_input_content);
            btnRemove = itemView.findViewById(R.id.btn_remove_subtask);
        }
    }
}
