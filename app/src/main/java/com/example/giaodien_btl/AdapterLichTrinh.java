package com.example.giaodien_btl;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.RecyclerView;
import com.example.giaodien_btl.databinding.LayoutItemLichTrinhBinding;
import java.util.List;

public class AdapterLichTrinh extends RecyclerView.Adapter<AdapterLichTrinh.LichTrinhViewHolder> {

    private final List<CongViec> danhSachCongViec;

    public AdapterLichTrinh(List<CongViec> danhSachCongViec) {
        this.danhSachCongViec = danhSachCongViec;
    }

    @NonNull
    @Override
    public LichTrinhViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutItemLichTrinhBinding binding = LayoutItemLichTrinhBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new LichTrinhViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull LichTrinhViewHolder holder, int position) {
        CongViec congViec = danhSachCongViec.get(position);
        holder.bind(congViec);
    }

    @Override
    public int getItemCount() {
        return danhSachCongViec.size();
    }

    public static class LichTrinhViewHolder extends RecyclerView.ViewHolder {
        private final LayoutItemLichTrinhBinding binding;

        public LichTrinhViewHolder(LayoutItemLichTrinhBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(CongViec congViec) {
            binding.textItemTime.setText(congViec.getThoiGian());
            binding.textScheduleTitle.setText(congViec.getTieuDe());
            
            // Đặt màu cho dot dựa trên mức độ ưu tiên
            int dotColor;
            switch (congViec.getDoUuTienEnum()) {
                case CAO:
                    dotColor = ContextCompat.getColor(itemView.getContext(), R.color.tag_mental_text);
                    break;
                case TRUNG_BINH:
                    dotColor = ContextCompat.getColor(itemView.getContext(), R.color.blue_primary);
                    break;
                case THAP:
                default:
                    dotColor = ContextCompat.getColor(itemView.getContext(), R.color.tag_work_text);
                    break;
            }
            binding.dotPriority.setBackgroundTintList(ColorStateList.valueOf(dotColor));

            itemView.setOnClickListener(v -> {
                Bundle bundle = new Bundle();
                bundle.putSerializable("congViec", congViec);
                Navigation.findNavController(v).navigate(R.id.action_FragmentLichTrinh_to_FragmentChiTietCV, bundle);
            });
        }
    }
}