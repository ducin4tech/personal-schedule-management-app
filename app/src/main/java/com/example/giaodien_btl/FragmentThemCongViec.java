package com.example.giaodien_btl;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.giaodien_btl.databinding.LayoutThemCongViecBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class FragmentThemCongViec extends Fragment {

    private LayoutThemCongViecBinding binding;
    private List<DanhMuc> categories = new ArrayList<>();
    private Integer selectedCategoryId = null;
    private final Calendar ngayThucHien = Calendar.getInstance();

    // Danh sách các bước thực hiện (sub-task) đang được thêm, chưa lưu vào DB
    private final List<String> danhSachBuocPending = new ArrayList<>();
    private AdapterSubTaskInput adapterSubTaskInput;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = LayoutThemCongViecBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        caiDatDanhMuc();
        caiDatChonNgay();
        caiDatDanhSachBuoc();
        caiDatGioNhacNhoMacDinh();

        binding.btnClose.setOnClickListener(v -> 
            NavHostFragment.findNavController(this).popBackStack()
        );

        binding.btnSaveTask.setOnClickListener(v -> {
            // Nếu người dùng gõ xong 1 bước nhưng quên bấm "Thêm"/Done trước khi Lưu,
            // tự động thêm bước đó vào danh sách để không bị mất khi lưu công việc.
            themBuocMoi();

            if (binding.editTaskName.getText() == null) return;
            String name = binding.editTaskName.getText().toString().trim();
            if (name.isEmpty()) {
                binding.editTaskName.setError("Vui lòng nhập tên công việc");
                return;
            }

            int hour = binding.timePickerReminder.getHour();
            int minute = binding.timePickerReminder.getMinute();
            String time = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);

            CongViec.DoUuTien priority = CongViec.DoUuTien.TRUNG_BINH;
            int checkedId = binding.togglePriority.getCheckedButtonId();
            if (checkedId == R.id.btn_priority_low) priority = CongViec.DoUuTien.THAP;
            else if (checkedId == R.id.btn_priority_high) priority = CongViec.DoUuTien.CAO;

            CongViec cv = new CongViec(name, time, priority, false);
            cv.setIdNguoiDung(QuanLyDuLieu.getInstance(getContext()).getUserId());
            cv.setIdDanhMuc(selectedCategoryId);

            // Lưu ngày thực hiện (kèm giờ nhắc nhở đã chọn) để Lịch trình lọc theo ngày
            Calendar ngayGio = (Calendar) ngayThucHien.clone();
            ngayGio.set(Calendar.HOUR_OF_DAY, hour);
            ngayGio.set(Calendar.MINUTE, minute);
            ngayGio.set(Calendar.SECOND, 0);
            ngayGio.set(Calendar.MILLISECOND, 0);
            cv.setThoiGianBatDau(ngayGio.getTimeInMillis());

            boolean batNhacNho = binding.switchReminder.isChecked();
            cv.setThoiGianNhacNho(batNhacNho ? ngayGio.getTimeInMillis() : 0);

            // Nếu bật nhắc nhở nhưng giờ đã chọn (ngày + giờ) đã trôi qua so với hiện tại,
            // AlarmManager sẽ không đặt được báo thức. Báo cho người dùng biết ngay,
            // thay vì lưu công việc xong mà không có báo thức nào cả (rất khó phát hiện lỗi).
            if (batNhacNho && ngayGio.getTimeInMillis() <= System.currentTimeMillis()) {
                Toast.makeText(getContext(),
                        "Giờ nhắc nhở (" + time + ") đã ở trong quá khứ so với hiện tại. " +
                        "Vui lòng chọn ngày/giờ trong tương lai để nhận được thông báo.",
                        Toast.LENGTH_LONG).show();
                return;
            }

            android.content.Context appContext = requireContext().getApplicationContext();
            
            QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                long taskId = QuanLyDuLieu.getInstance(getContext()).dao().insertTask(cv);

                // Lưu TẤT CẢ các bước đã thêm (công việc có thể có nhiều giai đoạn)
                for (String noiDungBuoc : danhSachBuocPending) {
                    CongViecCon sub = new CongViecCon((int) taskId, noiDungBuoc, false);
                    QuanLyDuLieu.getInstance(getContext()).dao().insertSubTask(sub);
                }

                if (batNhacNho) {
                    TienIchNhacNho.taoKenhThongBao(appContext);
                    TienIchNhacNho.datLichNhacNho(appContext, (int) taskId, name, ngayGio.getTimeInMillis());
                }

                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        String thongBaoThem = batNhacNho
                                ? "Đã thêm công việc, sẽ nhắc lúc " + time
                                : "Đã thêm công việc thành công";
                        Toast.makeText(getContext(), thongBaoThem, Toast.LENGTH_SHORT).show();
                        NavHostFragment.findNavController(this).navigate(R.id.action_FragmentThemCongViec_to_FragmentDanhSach);
                    });
                }
            });
        });
    }

    private void caiDatDanhSachBuoc() {
        adapterSubTaskInput = new AdapterSubTaskInput(danhSachBuocPending, position -> {
            danhSachBuocPending.remove(position);
            adapterSubTaskInput.notifyDataSetChanged();
        });
        binding.recyclerPendingSubtasks.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.recyclerPendingSubtasks.setAdapter(adapterSubTaskInput);
        // RecyclerView đặt wrap_content bên trong NestedScrollView: tắt animation mặc định
        // vì nó khiến item thêm từ lần thứ 2 trở đi không được đo lại kích thước kịp thời
        // và không hiển thị ra ngoài màn hình cho tới khi người dùng cuộn/tương tác lại.
        binding.recyclerPendingSubtasks.setItemAnimator(null);

        binding.btnAddSubtask.setOnClickListener(v -> themBuocMoi());

        // Cho phép bấm "Done" trên bàn phím để thêm bước nhanh, không cần bấm nút
        binding.editNewSubtask.setOnEditorActionListener((textView, actionId, event) -> {
            themBuocMoi();
            return true;
        });
    }

    private void themBuocMoi() {
        if (binding.editNewSubtask.getText() == null) return;
        String noiDung = binding.editNewSubtask.getText().toString().trim();
        if (noiDung.isEmpty()) return;

        danhSachBuocPending.add(noiDung);
        adapterSubTaskInput.notifyDataSetChanged();
        binding.recyclerPendingSubtasks.requestLayout();
        binding.editNewSubtask.setText("");
    }

    private void caiDatChonNgay() {
        capNhatTextNgay();

        binding.textSelectedDate.setOnClickListener(v -> {
            DatePickerDialog dialog = new DatePickerDialog(
                    requireContext(),
                    (view, year, month, dayOfMonth) -> {
                        ngayThucHien.set(Calendar.YEAR, year);
                        ngayThucHien.set(Calendar.MONTH, month);
                        ngayThucHien.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                        capNhatTextNgay();
                    },
                    ngayThucHien.get(Calendar.YEAR),
                    ngayThucHien.get(Calendar.MONTH),
                    ngayThucHien.get(Calendar.DAY_OF_MONTH)
            );
            dialog.show();
        });
    }

    /**
     * Đặt giờ mặc định cho TimePicker nhắc nhở là "hiện tại + 5 phút" thay vì đúng
     * giờ hiện tại. Đây chỉ là GIÁ TRỊ GỢI Ý lúc mở form - nếu người dùng tự chọn giờ khác
     * thì hệ thống dùng chính xác giờ đó, không cộng/bù thêm gì.
     * Mục đích: nếu người dùng bấm Lưu ngay mà quên chỉnh giờ, báo thức vẫn còn ở tương lai
     * (không bị coi là "đã qua" và bị AlarmManager âm thầm bỏ qua).
     */
    private void caiDatGioNhacNhoMacDinh() {
        Calendar goiY = Calendar.getInstance();
        goiY.add(Calendar.MINUTE, 5);
        binding.timePickerReminder.setHour(goiY.get(Calendar.HOUR_OF_DAY));
        binding.timePickerReminder.setMinute(goiY.get(Calendar.MINUTE));
    }

    private void capNhatTextNgay() {
        Calendar homNay = Calendar.getInstance();
        boolean laHomNay = homNay.get(Calendar.YEAR) == ngayThucHien.get(Calendar.YEAR)
                && homNay.get(Calendar.DAY_OF_YEAR) == ngayThucHien.get(Calendar.DAY_OF_YEAR);

        if (laHomNay) {
            binding.textSelectedDate.setText("Hôm nay");
        } else {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            binding.textSelectedDate.setText(sdf.format(ngayThucHien.getTime()));
        }
    }

    private void caiDatDanhMuc() {
        int userId = QuanLyDuLieu.getInstance(getContext()).getUserId();
        QuanLyDuLieu.getInstance(getContext()).dao().getCategoriesByUser(userId).observe(getViewLifecycleOwner(), list -> {
            categories = list;
            List<String> names = new ArrayList<>();
            for (DanhMuc d : list) names.add(d.getTenDanhMuc());
            
            ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, names);
            binding.spinnerCategory.setAdapter(adapter);
        });

        binding.spinnerCategory.setOnItemClickListener((parent, view, position, id) -> {
            selectedCategoryId = categories.get(position).getId();
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}