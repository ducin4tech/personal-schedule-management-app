package com.example.giaodien_btl;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.giaodien_btl.databinding.LayoutDangKyBinding;

import java.util.regex.Pattern;

public class DangKyActivity extends AppCompatActivity {

    private LayoutDangKyBinding binding;

    // Chỉ chấp nhận email dạng ...@gmail.com (không chấp nhận các đuôi khác)
    private static final Pattern GMAIL_PATTERN =
            Pattern.compile("^[a-zA-Z0-9._%+-]+@gmail\\.com$");
    // Số điện thoại phải đủ đúng 10 chữ số
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = LayoutDangKyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.btnRegister.setOnClickListener(v -> {
            String fullName = binding.editFullName.getText().toString().trim();
            String email = binding.editEmail.getText().toString().trim();
            String phone = binding.editPhone.getText().toString().trim();
            String username = binding.editUsername.getText().toString().trim();
            String password = binding.editPassword.getText().toString().trim();
            String confirmPass = binding.editConfirmPassword.getText().toString().trim();

            if (fullName.isEmpty() || username.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin bắt buộc", Toast.LENGTH_SHORT).show();
                return;
            }

            if (email.isEmpty()) {
                binding.editEmail.setError("Vui lòng nhập gmail");
                binding.editEmail.requestFocus();
                return;
            }
            if (!GMAIL_PATTERN.matcher(email).matches()) {
                binding.editEmail.setError("Gmail phải có định dạng @gmail.com");
                binding.editEmail.requestFocus();
                return;
            }

            if (phone.isEmpty()) {
                binding.editPhone.setError("Vui lòng nhập số điện thoại");
                binding.editPhone.requestFocus();
                return;
            }
            if (!PHONE_PATTERN.matcher(phone).matches()) {
                binding.editPhone.setError("Số điện thoại phải đủ 10 chữ số");
                binding.editPhone.requestFocus();
                return;
            }

            if (password.length() < 6) {
                binding.editPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
                binding.editPassword.requestFocus();
                return;
            }

            if (!password.equals(confirmPass)) {
                Toast.makeText(this, "Mật khẩu nhập lại không khớp", Toast.LENGTH_SHORT).show();
                return;
            }

            QuanLyDuLieu.getInstance(this).execute(() -> {
                // Kiểm tra tài khoản đã tồn tại chưa
                if (QuanLyDuLieu.getInstance(this).dao().getUserByUsername(username) != null) {
                    runOnUiThread(() -> Toast.makeText(this, "Tên tài khoản đã tồn tại", Toast.LENGTH_SHORT).show());
                    return;
                }

                NguoiDung newUser = new NguoiDung(username, password, fullName, email, phone, 0, "");
                QuanLyDuLieu.getInstance(this).dao().insertUser(newUser);
                
                runOnUiThread(() -> {
                    Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
                    finish(); // Quay lại trang đăng nhập
                });
            });
        });

        binding.btnBackToLogin.setOnClickListener(v -> finish());
    }
}