package com.example.giaodien_btl;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.giaodien_btl.databinding.LayoutDanhSachCvBinding;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FragmentDanhSach extends Fragment {

    private LayoutDanhSachCvBinding binding;
    private AdapterCongViec adapter;
    private List<CongViec> danhSach = new ArrayList<>(); // danh sách đang hiển thị (đã lọc nếu có)
    private List<CongViec> danhSachGoc = new ArrayList<>(); // danh sách đầy đủ, chưa lọc
    private Map<Integer, DanhMuc> mapDanhMuc = new HashMap<>();

    // Danh mục đang được lọc: null nghĩa là hiển thị tất cả
    private String danhMucDangLoc = null;

    private static final String TEN_SUC_KHOE = "Sức khỏe";
    private static final String TEN_CONG_VIEC = "Công việc";
    private static final String TEN_TAM_TRI = "Tâm trí";
    private static final String TEN_KHAC = "Khac_Placeholder"; // giá trị nội bộ cho nhóm "Others"

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = LayoutDanhSachCvBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        caiDatRecyclerView();
        caiDatNgayHomNay();
        caiDatDanhMuc();
        caiDatSuKienBamVaoTheDanhMuc();
        taiDuLieu();
    }

    // Gán sự kiện click cho 4 ô danh mục ở trang chủ để lọc công việc theo danh mục
    private void caiDatSuKienBamVaoTheDanhMuc() {
        binding.cardHealth.setOnClickListener(v -> chonLocDanhMuc(TEN_SUC_KHOE));
        binding.cardWork.setOnClickListener(v -> chonLocDanhMuc(TEN_CONG_VIEC));
        binding.cardMental.setOnClickListener(v -> chonLocDanhMuc(TEN_TAM_TRI));
        binding.cardOthers.setOnClickListener(v -> chonLocDanhMuc(TEN_KHAC));
    }

    // Bấm lại vào ô đang được chọn sẽ bỏ lọc (hiển thị tất cả công việc)
    private void chonLocDanhMuc(String tenDanhMuc) {
        if (tenDanhMuc.equals(danhMucDangLoc)) {
            danhMucDangLoc = null;
        } else {
            danhMucDangLoc = tenDanhMuc;
        }
        capNhatHighlightThe();
        apDungLoc();
    }

    // Đổi viền của ô đang được chọn để người dùng biết đang lọc theo danh mục nào
    private void capNhatHighlightThe() {
        int khongVien = 0;
        int coVien = getResources().getDisplayMetrics().density > 0
                ? Math.round(2 * getResources().getDisplayMetrics().density) : 2;

        binding.cardHealth.setStrokeWidth(TEN_SUC_KHOE.equals(danhMucDangLoc) ? coVien : khongVien);
        binding.cardWork.setStrokeWidth(TEN_CONG_VIEC.equals(danhMucDangLoc) ? coVien : khongVien);
        binding.cardMental.setStrokeWidth(TEN_TAM_TRI.equals(danhMucDangLoc) ? coVien : khongVien);
        binding.cardOthers.setStrokeWidth(TEN_KHAC.equals(danhMucDangLoc) ? coVien : khongVien);
    }

    // Lọc danh sách gốc theo danh mục đang chọn rồi cập nhật lại RecyclerView
    private void apDungLoc() {
        danhSach.clear();

        if (danhMucDangLoc == null) {
            danhSach.addAll(danhSachGoc);
        } else {
            for (CongViec cv : danhSachGoc) {
                if (tenNhomDanhMuc(cv).equals(danhMucDangLoc)) {
                    danhSach.add(cv);
                }
            }
        }

        adapter.notifyDataSetChanged();
    }

    // Trả về nhóm danh mục (Sức khỏe / Công việc / Tâm trí / Khác) của một công việc,
    // dùng chung logic với phần đếm thống kê để đảm bảo lọc và đếm luôn khớp nhau.
    private String tenNhomDanhMuc(CongViec cv) {
        DanhMuc danhMuc = cv.getIdDanhMuc() != null ? mapDanhMuc.get(cv.getIdDanhMuc()) : null;
        String tenDanhMuc = danhMuc != null ? danhMuc.getTenDanhMuc() : null;

        if (tenDanhMuc == null) {
            return TEN_KHAC;
        } else if (tenDanhMuc.equalsIgnoreCase(TEN_SUC_KHOE)) {
            return TEN_SUC_KHOE;
        } else if (tenDanhMuc.equalsIgnoreCase(TEN_CONG_VIEC)) {
            return TEN_CONG_VIEC;
        } else if (tenDanhMuc.equalsIgnoreCase(TEN_TAM_TRI)) {
            return TEN_TAM_TRI;
        } else {
            return TEN_KHAC;
        }
    }

    private void caiDatNgayHomNay() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        java.text.SimpleDateFormat sdfDate = new java.text.SimpleDateFormat("dd 'Th'M", new java.util.Locale("vi", "VN"));
        binding.textDate.setText(sdfDate.format(calendar.getTime()));
    }

    private void caiDatDanhMuc() {
        int userId = QuanLyDuLieu.getInstance(getContext()).getUserId();
        QuanLyDuLieu.getInstance(getContext()).dao().getCategoriesByUser(userId).observe(getViewLifecycleOwner(), categories -> {
            mapDanhMuc.clear();
            for (DanhMuc dm : categories) {
                mapDanhMuc.put(dm.getId(), dm);
            }
            // Danh mục có thể tải xong sau danh sách công việc, nên tính lại thống kê và bộ lọc ở đây luôn
            apDungLoc();
            capNhatThongKeDanhMuc(danhSachGoc);
        });
    }

    private void taiDuLieu() {
        int userId = QuanLyDuLieu.getInstance(getContext()).getUserId();
        QuanLyDuLieu.getInstance(getContext()).dao().getTasksByUser(userId).observe(getViewLifecycleOwner(), tasks -> {
            danhSachGoc.clear();
            danhSachGoc.addAll(tasks);

            apDungLoc();
            capNhatThongKeDanhMuc(tasks);
        });
    }

    // Đếm số công việc theo ĐÚNG danh mục thật (idDanhMuc) người dùng đã chọn khi tạo việc,
    // thay vì đoán mò dựa trên chữ trong tiêu đề công việc.
    private void capNhatThongKeDanhMuc(List<CongViec> tasks) {
        int health = 0, work = 0, mental = 0, others = 0;

        for (CongViec cv : tasks) {
            String nhom = tenNhomDanhMuc(cv);
            if (nhom.equals(TEN_SUC_KHOE)) {
                health++;
            } else if (nhom.equals(TEN_CONG_VIEC)) {
                work++;
            } else if (nhom.equals(TEN_TAM_TRI)) {
                mental++;
            } else {
                others++;
            }
        }

        binding.textCountHealth.setText(getString(R.string.count_health, health));
        binding.textCountWork.setText(getString(R.string.count_work, work));
        binding.textCountMental.setText(getString(R.string.count_mental, mental));
        binding.textCountOthers.setText(getString(R.string.count_others, others));
    }

    private void caiDatRecyclerView() {
        adapter = new AdapterCongViec(danhSach);
        binding.recyclerViewTasks.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerViewTasks.setAdapter(adapter);

        caiDatHanhDongVuot();
    }

    private void caiDatHanhDongVuot() {
        ItemTouchHelper.SimpleCallback simpleCallback = new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                CongViec cv = danhSach.get(position);

                android.content.Context appContext = requireContext().getApplicationContext();
                TienIchNhacNho.huyNhacNho(appContext, cv.getId());

                QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                    QuanLyDuLieu.getInstance(getContext()).dao().deleteTask(cv);
                });

                Snackbar.make(binding.recyclerViewTasks, "Đã xóa công việc", Snackbar.LENGTH_LONG)
                        .setAction("Hoàn tác", v -> {
                            QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                                QuanLyDuLieu.getInstance(getContext()).dao().insertTask(cv);
                            });
                        }).show();
            }
        };

        new ItemTouchHelper(simpleCallback).attachToRecyclerView(binding.recyclerViewTasks);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}