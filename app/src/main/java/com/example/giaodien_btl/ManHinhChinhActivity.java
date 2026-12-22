package com.example.giaodien_btl;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TimePicker;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.navigation.NavController;
import androidx.navigation.fragment.NavHostFragment;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;

import com.example.giaodien_btl.databinding.LayoutManHinhChinhBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;

import java.util.Locale;

public class ManHinhChinhActivity extends AppCompatActivity {

    private AppBarConfiguration appBarConfiguration;
    private LayoutManHinhChinhBinding binding;
    private NavController navController;

    private final ActivityResultLauncher<String> xinQuyenThongBao =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                // Không bắt buộc xử lý gì thêm: nếu người dùng từ chối, thông báo nhắc nhở
                // sẽ không hiển thị được nhưng app vẫn hoạt động bình thường.
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = LayoutManHinhChinhBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        TienIchNhacNho.taoKenhThongBao(this);
        xinQuyenThongBaoNeuCan();
        xinQuyenBaoThucChinhXacNeuCan();

        ViewCompat.setOnApplyWindowInsetsListener(binding.main, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        setSupportActionBar(binding.toolbar);

        NavHostFragment navHostFragment = (NavHostFragment) getSupportFragmentManager()
                .findFragmentById(R.id.nav_host_fragment_content_main);
        
        if (navHostFragment != null) {
            navController = navHostFragment.getNavController();
            
            NavigationUI.setupWithNavController(binding.bottomNavigation, navController);
            
            appBarConfiguration = new AppBarConfiguration.Builder(
                    R.id.FragmentDanhSach, R.id.FragmentLichTrinh, R.id.FragmentThongKe, R.id.FragmentCaNhan)
                    .build();
            NavigationUI.setupActionBarWithNavController(this, navController, appBarConfiguration);

            navController.addOnDestinationChangedListener((controller, destination, arguments) -> {
                if (destination.getId() == R.id.FragmentCaNhan || destination.getId() == R.id.FragmentThongKe) {
                    binding.fab.hide();
                } else {
                    binding.fab.show();
                }
            });
        }

        binding.fab.setOnClickListener(view -> {
            if (navController != null) {
                navController.navigate(R.id.FragmentThemCongViec);
            }
        });

        // Khởi tạo dữ liệu hệ thống (Phase 1)
        QuanLyDuLieu.getInstance(this).initializeSystemData();
        khoiTaoDuLieuTest();
    }

    private void xinQuyenThongBaoNeuCan() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            xinQuyenThongBao.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    private void xinQuyenBaoThucChinhXacNeuCan() {
        // Quyền "Alarms & reminders" (SCHEDULE_EXACT_ALARM) không cấp được qua popup runtime
        // như quyền thông báo - phải dẫn người dùng sang màn Settings của hệ thống để tự bật.
        if (!TienIchNhacNho.coQuyenDatBaoThucChinhXac(this)) {
            new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                    .setTitle("Cho phép đặt báo thức chính xác")
                    .setMessage("Để nhắc nhở công việc hiện đúng giờ đã đặt, vui lòng cấp quyền " +
                            "\"Alarms & reminders\" cho ứng dụng trong màn Cài đặt tiếp theo.")
                    .setCancelable(true)
                    .setPositiveButton("Đi tới Cài đặt", (dialog, which) ->
                            TienIchNhacNho.moManHinhXinQuyenBaoThuc(this))
                    .setNegativeButton("Bỏ qua", null)
                    .show();
        }
    }

    private void khoiTaoDuLieuTest() {
        QuanLyDuLieu ql = QuanLyDuLieu.getInstance(this);
        ql.execute(() -> {
            int userId = ql.getUserId();
            NguoiDung user = ql.dao().getUserById(userId);
            
            // Chỉ tự động thêm dữ liệu mẫu cho 3 tài khoản hệ thống (admin, user1, user2)
            // Các tài khoản mới đăng ký sẽ để trống hoàn toàn
            if (user != null && (user.getTaiKhoan().equals("admin") || 
                user.getTaiKhoan().equals("user1") || 
                user.getTaiKhoan().equals("user2"))) {
                
                // Chỉ thêm nếu tài khoản mẫu này đang trống việc
                if (ql.dao().getTasksByUserSync(userId).isEmpty()) {
                    ql.dao().insertTask(new CongViec("Làm bài tập lớn Android", "08:00", CongViec.DoUuTien.CAO, false, userId));
                    ql.dao().insertTask(new CongViec("Đi tập gym", "17:30", CongViec.DoUuTien.TRUNG_BINH, true, userId));
                    ql.dao().insertTask(new CongViec("Mua đồ ăn tối", "18:45", CongViec.DoUuTien.THAP, false, userId));
                }
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_theme_toggle) {
            doiGiaoDienSangToi();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void doiGiaoDienSangToi() {
        int currentMode = AppCompatDelegate.getDefaultNightMode();
        if (currentMode == AppCompatDelegate.MODE_NIGHT_YES) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        if (navController != null) {
            return NavigationUI.navigateUp(navController, appBarConfiguration)
                    || super.onSupportNavigateUp();
        }
        return super.onSupportNavigateUp();
    }
}