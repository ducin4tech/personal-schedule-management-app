package com.example.giaodien_btl;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.giaodien_btl.databinding.LayoutLichTrinhBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class FragmentLichTrinh extends Fragment {

    // Số ô ngày hiển thị trong dải chọn ngày (không hard code nội dung, chỉ hard code SỐ LƯỢNG ô UI)
    private static final int SO_NGAY_HIEN_THI = 5;
    // Vị trí của "hôm nay" trong dải ngày (0-based). Với 5 ô: 2 ngày trước, hôm nay, 2 ngày sau
    private static final int VI_TRI_HOM_NAY = 2;

    private LayoutLichTrinhBinding binding;
    private AdapterLichTrinh adapter;
    private List<CongViec> danhSachHienThi = new ArrayList<>();
    private List<CongViec> danhSachTatCa = new ArrayList<>();

    private final Calendar ngayDuocChon = Calendar.getInstance();
    private LinearLayout[] dayContainers;
    private TextView[] dayNameViews;
    private TextView[] dayNumberViews;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = LayoutLichTrinhBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        caiDatRecyclerView();
        caiDatDaiNgay();
        hienThiLichTrinh();
    }

    private void caiDatRecyclerView() {
        adapter = new AdapterLichTrinh(danhSachHienThi);
        binding.recyclerViewSchedule.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewSchedule.setAdapter(adapter);
    }

    // Sinh 5 ô ngày dựa trên ngày thật của hệ thống (không hard code chuỗi thứ/ngày cụ thể nào)
    private void caiDatDaiNgay() {
        dayContainers = new LinearLayout[]{
                binding.dayContainer0, binding.dayContainer1, binding.dayContainer2,
                binding.dayContainer3, binding.dayContainer4
        };
        dayNameViews = new TextView[]{
                binding.textDayName0, binding.textDayName1, binding.textDayName2,
                binding.textDayName3, binding.textDayName4
        };
        dayNumberViews = new TextView[]{
                binding.textDayNumber0, binding.textDayNumber1, binding.textDayNumber2,
                binding.textDayNumber3, binding.textDayNumber4
        };

        SimpleDateFormat sdfThu = new SimpleDateFormat("EEE", Locale.getDefault());

        for (int i = 0; i < SO_NGAY_HIEN_THI; i++) {
            Calendar ngay = Calendar.getInstance();
            ngay.add(Calendar.DAY_OF_MONTH, i - VI_TRI_HOM_NAY);

            dayNameViews[i].setText(sdfThu.format(ngay.getTime()).toUpperCase(Locale.getDefault()));
            dayNumberViews[i].setText(String.valueOf(ngay.get(Calendar.DAY_OF_MONTH)));

            final Calendar ngayCuaONay = ngay;
            dayContainers[i].setOnClickListener(v -> chonNgay(ngayCuaONay));
        }

        // Mặc định chọn hôm nay
        chonNgay(Calendar.getInstance());
    }

    private void chonNgay(Calendar ngay) {
        ngayDuocChon.setTime(ngay.getTime());

        // Cập nhật tiêu đề ngày ở trên cùng theo đúng ngày đang chọn
        SimpleDateFormat sdfDate = new SimpleDateFormat("dd MMM", Locale.getDefault());
        binding.textCalendarDate.setText(sdfDate.format(ngayDuocChon.getTime()));

        // Tô sáng đúng ô đang được chọn, bỏ tô các ô khác
        for (int i = 0; i < SO_NGAY_HIEN_THI; i++) {
            Calendar ngayCuaO = Calendar.getInstance();
            ngayCuaO.add(Calendar.DAY_OF_MONTH, i - VI_TRI_HOM_NAY);
            boolean duocChon = laCungNgay(ngayCuaO, ngayDuocChon);

            dayContainers[i].setBackgroundResource(duocChon ? R.drawable.bg_day_selected : 0);
            int mau = ContextCompat.getColor(requireContext(), duocChon ? R.color.chu_tieuh_de : R.color.chu_phu);
            dayNameViews[i].setTextColor(mau);
            dayNumberViews[i].setTextColor(mau);
            dayNameViews[i].setTypeface(null, duocChon ? Typeface.BOLD : Typeface.NORMAL);
            dayNumberViews[i].setTypeface(null, duocChon ? Typeface.BOLD : Typeface.NORMAL);
        }

        locLichTrinhTheoNgay();
    }

    private boolean laCungNgay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }

    private void hienThiLichTrinh() {
        int userId = QuanLyDuLieu.getInstance(getContext()).getUserId();
        QuanLyDuLieu.getInstance(getContext()).dao().getTasksByUser(userId).observe(getViewLifecycleOwner(), tasks -> {
            danhSachTatCa.clear();
            danhSachTatCa.addAll(tasks);
            locLichTrinhTheoNgay();
        });
    }

    // Chỉ hiển thị công việc có "Ngày thực hiện" (thoiGianBatDau) đúng bằng ngày đang được chọn
    private void locLichTrinhTheoNgay() {
        if (binding == null) return;

        List<CongViec> ketQua = new ArrayList<>();
        for (CongViec cv : danhSachTatCa) {
            if (cv.getThoiGianBatDau() <= 0) continue; // công việc cũ chưa có ngày -> không thuộc lịch trình

            Calendar ngayCuaTask = Calendar.getInstance();
            ngayCuaTask.setTimeInMillis(cv.getThoiGianBatDau());

            if (laCungNgay(ngayCuaTask, ngayDuocChon)) {
                ketQua.add(cv);
            }
        }

        Collections.sort(ketQua, new Comparator<CongViec>() {
            @Override
            public int compare(CongViec o1, CongViec o2) {
                return o1.getThoiGian().compareTo(o2.getThoiGian());
            }
        });

        danhSachHienThi.clear();
        danhSachHienThi.addAll(ketQua);
        adapter.notifyDataSetChanged();

        binding.textEmptySchedule.setVisibility(danhSachHienThi.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void gotoDetail(CongViec cv) {
        Bundle bundle = new Bundle();
        bundle.putSerializable("congViec", cv);
        Navigation.findNavController(getView()).navigate(R.id.action_FragmentLichTrinh_to_FragmentChiTietCV, bundle);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
