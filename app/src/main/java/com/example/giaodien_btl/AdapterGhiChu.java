package com.example.giaodien_btl;

import android.content.Intent;
import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.giaodien_btl.databinding.LayoutDongGhiChuBinding;
import java.util.List;

public class AdapterGhiChu extends RecyclerView.Adapter<AdapterGhiChu.GhiChuViewHolder> {

    private List<GhiChu> danhSachGhiChu;
    private OnNoteActionListener listener;

    public interface OnNoteActionListener {
        void onDelete(GhiChu ghiChu);
    }

    public AdapterGhiChu(List<GhiChu> danhSachGhiChu, OnNoteActionListener listener) {
        this.danhSachGhiChu = danhSachGhiChu;
        this.listener = listener;
    }

    @NonNull
    @Override
    public GhiChuViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutDongGhiChuBinding binding = LayoutDongGhiChuBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new GhiChuViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GhiChuViewHolder holder, int position) {
        holder.bind(danhSachGhiChu.get(position));
    }

    @Override
    public int getItemCount() {
        return danhSachGhiChu.size();
    }

    public void filterList(List<GhiChu> filteredList) {
        this.danhSachGhiChu = filteredList;
        notifyDataSetChanged();
    }

    class GhiChuViewHolder extends RecyclerView.ViewHolder {
        private final LayoutDongGhiChuBinding binding;

        public GhiChuViewHolder(LayoutDongGhiChuBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(GhiChu ghiChu) {
            binding.textNoteContent.setText(ghiChu.getNoiDung());
            String dateString = DateFormat.format("dd/MM/yyyy HH:mm", ghiChu.getThoiGian()).toString();
            binding.textNoteTime.setText(dateString);

            binding.btnDeleteNote.setOnClickListener(v -> listener.onDelete(ghiChu));

            binding.btnShareNote.setOnClickListener(v -> {
                Intent sendIntent = new Intent();
                sendIntent.setAction(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, ghiChu.getNoiDung());
                sendIntent.setType("text/plain");
                Intent shareIntent = Intent.createChooser(sendIntent, null);
                itemView.getContext().startActivity(shareIntent);
            });
        }
    }
}