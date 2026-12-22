package com.example.giaodien_btl;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.giaodien_btl.databinding.LayoutThongKeBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FragmentThongKe extends Fragment {

    private LayoutThongKeBinding binding;

    // Ngày đang được xem thống kê (mặc định là hôm nay)
    private final Calendar ngayDuocChon = Calendar.getInstance();
    // Toàn bộ công việc của người dùng, cập nhật liên tục qua LiveData
    private List<CongViec> danhSachTatCa = new ArrayList<>();

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = LayoutThongKeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        capNhatTextNgay();

        binding.textReportSubtitle.setOnClickListener(v -> {
            DatePickerDialog dialog = new DatePickerDialog(
                    requireContext(),
                    (dpView, year, month, dayOfMonth) -> {
                        ngayDuocChon.set(Calendar.YEAR, year);
                        ngayDuocChon.set(Calendar.MONTH, month);
                        ngayDuocChon.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        capNhatTextNgay();
                        capNhatUI(locTheoNgayDuocChon(danhSachTatCa));
                    },
                    ngayDuocChon.get(Calendar.YEAR),
                    ngayDuocChon.get(Calendar.MONTH),
                    ngayDuocChon.get(Calendar.DAY_OF_MONTH)
            );
            dialog.show();
        });

        taiDuLieuThongKe();
    }

    private void capNhatTextNgay() {
        if (binding == null) return;
        Calendar homNay = Calendar.getInstance();
        boolean laHomNay = homNay.get(Calendar.YEAR) == ngayDuocChon.get(Calendar.YEAR)
                && homNay.get(Calendar.DAY_OF_YEAR) == ngayDuocChon.get(Calendar.DAY_OF_YEAR);

        if (laHomNay) {
            binding.textReportSubtitle.setText("Hôm nay ▾");
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            binding.textReportSubtitle.setText(sdf.format(ngayDuocChon.getTime()) + " ▾");
        }
    }

    private void taiDuLieuThongKe() {
        int userId = QuanLyDuLieu.getInstance(getContext()).getUserId();
        QuanLyDuLieu.getInstance(getContext()).dao().getTasksByUser(userId)
                .observe(getViewLifecycleOwner(), danhSach -> {
                    danhSachTatCa = danhSach;
                    capNhatUI(locTheoNgayDuocChon(danhSachTatCa));
                });
    }

    // Chỉ tính công việc của đúng ngày đang được chọn (mặc định hôm nay), giống cách
    // Lịch trình đang lọc, để không bị tính luôn cả việc của các ngày khác.
    // Ưu tiên dùng "Ngày thực hiện" (thoiGianBatDau); nếu công việc chưa có ngày này
    // (dữ liệu cũ/mẫu) thì dùng "Ngày tạo" (ngayTao) để không bị loại khỏi thống kê.
    private List<CongViec> locTheoNgayDuocChon(List<CongViec> nguon) {
        List<CongViec> ketQua = new ArrayList<>();
        for (CongViec cv : nguon) {
            long moc = cv.getThoiGianBatDau() > 0 ? cv.getThoiGianBatDau() : cv.getNgayTao();
            if (moc <= 0) continue;

            Calendar ngayCuaTask = Calendar.getInstance();
            ngayCuaTask.setTimeInMillis(moc);

            if (ngayCuaTask.get(Calendar.YEAR) == ngayDuocChon.get(Calendar.YEAR)
                    && ngayCuaTask.get(Calendar.DAY_OF_YEAR) == ngayDuocChon.get(Calendar.DAY_OF_YEAR)) {
                ketQua.add(cv);
            }
        }
        return ketQua;
    }

    private void capNhatUI(List<CongViec> danhSach) {
        if (getContext() == null) return;
        
        int tong = danhSach.size();
        int daXong = 0;
        
        // Xóa các hàng cũ (giữ lại header)
        int count = binding.tableCompleted.getChildCount();
        if (count > 2) {
            binding.tableCompleted.removeViews(2, count - 2);
        }

        for (CongViec cv : danhSach) {
            if (cv.isDaHoanThanh()) {
                daXong++;
                themHangVaoBang(cv);
            }
        }
        
        int phanTram = (tong > 0) ? (daXong * 100 / tong) : 0;
        int chuaXong = tong - daXong;
        
        binding.progressIndicator.setProgress(phanTram);
        binding.textPercentage.setText(String.format(Locale.getDefault(), "%d%%", phanTram));
        binding.textTotalTasks.setText(String.format(Locale.getDefault(), "Tổng: %d công việc", tong));
        binding.textCompletedCount.setText(String.format(Locale.getDefault(), "● Đã xong: %d", daXong));
        binding.textRemainingCount.setText(String.format(Locale.getDefault(), "● Chưa xong: %d", chuaXong));
        
        if (phanTram >= 80) {
            binding.textProductivityStatus.setText("Đánh giá: Rất tốt!");
            binding.textPersonalAnalysis.setText("Bạn đang làm việc cực kỳ hiệu quả. Hãy duy trì phong độ này!");
        } else if (phanTram >= 50) {
            binding.textProductivityStatus.setText("Đánh giá: Khá");
            binding.textPersonalAnalysis.setText("Bạn đã hoàn thành hơn một nửa kế hoạch. Cố gắng hoàn thành nốt nhé!");
        } else {
            binding.textProductivityStatus.setText("Đánh giá: Cần cố gắng");
            binding.textPersonalAnalysis.setText("Hãy tập trung hơn để hoàn thành các mục tiêu quan trọng trong ngày.");
        }
    }

    private void themHangVaoBang(CongViec cv) {
        if (getContext() == null) return;
        
        TableRow row = new TableRow(getContext());
        row.setPadding(0, 24, 0, 24);

        TextView txtName = new TextView(getContext());
        txtName.setText(cv.getTieuDe());
        txtName.setTextColor(ContextCompat.getColor(getContext(), R.color.chu_tieuh_de));
        txtName.setLayoutParams(new TableRow.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 3f));
        txtName.setPadding(24, 0, 0, 0);

        TextView txtTime = new TextView(getContext());
        txtTime.setText(cv.getThoiGian());
        txtTime.setTextColor(ContextCompat.getColor(getContext(), R.color.chu_phu));
        txtTime.setGravity(android.view.Gravity.CENTER);
        txtTime.setLayoutParams(new TableRow.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f));

        row.addView(txtName);
        row.addView(txtTime);
        
        binding.tableCompleted.addView(row);
        
        View line = new View(getContext());
        line.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 2));
        line.setBackgroundColor(android.graphics.Color.parseColor("#F0F0F0"));
        binding.tableCompleted.addView(line);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}