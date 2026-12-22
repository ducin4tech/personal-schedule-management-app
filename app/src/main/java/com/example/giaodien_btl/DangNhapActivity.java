package com.example.giaodien_btl;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.giaodien_btl.databinding.LayoutDangNhapBinding;

public class DangNhapActivity extends AppCompatActivity {

    private LayoutDangNhapBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Khởi tạo 3 tài khoản hệ thống (Admin, User1, User2) - Phase 1
        QuanLyDuLieu.getInstance(this).initializeSystemData();

        // Ép buộc quay về trang đăng nhập bằng cách xóa phiên cũ (Nếu bạn muốn luôn bắt đầu từ Login)
        // QuanLyDuLieu.getInstance(this).logout(); 

        /* 
        // Tạm thời tắt tính năng tự động đăng nhập để bạn kiểm tra trang Login
        int loggedInUserId = QuanLyDuLieu.getInstance(this).getUserId();
        if (loggedInUserId != -1) {
            goToMainActivity();
            return;
        }
        */

        binding = LayoutDangNhapBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Xử lý sự kiện Đăng nhập
        binding.btnLogin.setOnClickListener(v -> {
            String username = binding.editUsername.getText().toString().trim();
            String password = binding.editPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập tài khoản và mật khẩu", Toast.LENGTH_SHORT).show();
                return;
            }

            QuanLyDuLieu.getInstance(this).execute(() -> {
                // Kiểm tra thông tin trong Database
                NguoiDung user = QuanLyDuLieu.getInstance(this).dao().login(username, password);
                
                runOnUiThread(() -> {
                    if (user != null) {
                        // Lưu phiên đăng nhập
                        QuanLyDuLieu.getInstance(this).setUserId(user.getId());
                        Toast.makeText(this, "Đăng nhập thành công! Chào " + user.getHoTen(), Toast.LENGTH_SHORT).show();
                        goToMainActivity();
                    } else {
                        Toast.makeText(this, "Tài khoản hoặc mật khẩu không chính xác", Toast.LENGTH_SHORT).show();
                    }
                });
            });
        });

        // Chuyển sang trang Đăng ký
        binding.btnGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(DangNhapActivity.this, DangKyActivity.class);
            startActivity(intent);
        });
        
        binding.btnForgotPassword.setOnClickListener(v -> 
            Toast.makeText(this, "Chức năng đang phát triển", Toast.LENGTH_SHORT).show()
        );
    }

    private void goToMainActivity() {
        Intent intent = new Intent(DangNhapActivity.this, ManHinhChinhActivity.class);
        startActivity(intent);
        finish();
    }
}