package com.example.giaodien_btl;

import android.content.res.ColorStateList;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import com.example.giaodien_btl.databinding.LayoutDongCongViecBinding;
import java.util.List;

public class AdapterCongViec extends RecyclerView.Adapter<AdapterCongViec.CongViecViewHolder> {

    private final List<CongViec> danhSachCongViec;

    public AdapterCongViec(List<CongViec> danhSachCongViec) {
        this.danhSachCongViec = danhSachCongViec;
    }

    @NonNull
    @Override
    public CongViecViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutDongCongViecBinding binding = LayoutDongCongViecBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new CongViecViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CongViecViewHolder holder, int position) {
        CongViec congViec = danhSachCongViec.get(position);
        holder.bind(congViec);
    }

    @Override
    public int getItemCount() {
        return danhSachCongViec.size();
    }

    public static class CongViecViewHolder extends RecyclerView.ViewHolder {
        private final LayoutDongCongViecBinding binding;

        public CongViecViewHolder(LayoutDongCongViecBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CongViec congViec) {
            binding.textTaskTitle.setText(congViec.getTieuDe());
            binding.checkboxComplete.setChecked(congViec.isDaHoanThanh());
            
            String tagText;
            int tagBgColor;
            int tagTextColor;

            switch (congViec.getDoUuTienEnum()) {
                case CAO:
                    tagText = "CAO";
                    tagBgColor = ContextCompat.getColor(itemView.getContext(), R.color.tag_mental_bg);
                    tagTextColor = ContextCompat.getColor(itemView.getContext(), R.color.tag_mental_text);
                    break;
                case TRUNG_BINH:
                    tagText = "TRUNG BÌNH";
                    tagBgColor = ContextCompat.getColor(itemView.getContext(), R.color.tag_work_bg);
                    tagTextColor = ContextCompat.getColor(itemView.getContext(), R.color.tag_work_text);
                    break;
                case THAP:
                default:
                    tagText = "THẤP";
                    tagBgColor = ContextCompat.getColor(itemView.getContext(), R.color.tag_health_bg);
                    tagTextColor = ContextCompat.getColor(itemView.getContext(), R.color.tag_health_text);
                    break;
            }

            binding.textTagName.setText(tagText);
            binding.cardTag.setCardBackgroundColor(tagBgColor);
            binding.textTagName.setTextColor(tagTextColor);

            if (congViec.isDaHoanThanh()) {
                binding.textTaskTitle.setPaintFlags(binding.textTaskTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                binding.textTaskTitle.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.chu_phu));
                binding.checkboxComplete.setButtonTintList(ColorStateList.valueOf(ContextCompat.getColor(itemView.getContext(), R.color.cong_viec_icon)));
            } else {
                binding.textTaskTitle.setPaintFlags(binding.textTaskTitle.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
                binding.textTaskTitle.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.chu_tieuh_de));
                binding.checkboxComplete.setButtonTintList(ColorStateList.valueOf(ContextCompat.getColor(itemView.getContext(), R.color.chu_phu)));
            }
            
            binding.checkboxComplete.setOnClickListener(v -> {
                boolean isChecked = binding.checkboxComplete.isChecked();
                congViec.setDaHoanThanh(isChecked);
                
                // Cập nhật vào Database để các trang khác (Thống kê) nhận được thay đổi
                QuanLyDuLieu.getInstance(v.getContext()).execute(() -> {
                    QuanLyDuLieu.getInstance(v.getContext()).dao().updateTask(congViec);
                });

                bind(congViec);
            });

            // FIX: Thêm sự kiện nhấn vào dòng công việc để chuyển sang trang Chi tiết
            itemView.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putSerializable("congViec", congViec);
                Navigation.findNavController(v).navigate(R.id.action_FragmentDanhSach_to_FragmentChiTietCV, bundle);
            });
        }
    }
}