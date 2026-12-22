package com.example.giaodien_btl;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import com.example.giaodien_btl.databinding.LayoutCaNhanBinding;
import com.google.android.material.bottomsheet.BottomSheetDialog;

public class FragmentCaNhan extends Fragment {

    private LayoutCaNhanBinding binding;
    private NguoiDung currentUser;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater, ViewGroup container,
            Bundle savedInstanceState
    ) {
        binding = LayoutCaNhanBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        taiThongTinNguoiDung();

        // Xử lý sự kiện Đăng xuất (Phase 5)
        binding.btnLogout.setOnClickListener(v -> {
            QuanLyDuLieu.getInstance(getContext()).logout();
            Toast.makeText(getContext(), "Đã đăng xuất", Toast.LENGTH_SHORT).show();
            
            Intent intent = new Intent(getActivity(), DangNhapActivity.class);
            // Xóa hết các Activity khác để không quay lại được bằng nút Back
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        binding.btnEditProfile.setOnClickListener(v -> hienThiDialogChinhSua());

        binding.btnChangeAccount.setOnClickListener(v -> {
            QuanLyDuLieu.getInstance(getContext()).logout();
            Intent intent = new Intent(getActivity(), DangNhapActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
    }

    private void taiThongTinNguoiDung() {
        int userId = QuanLyDuLieu.getInstance(getContext()).getUserId();
        QuanLyDuLieu.getInstance(getContext()).execute(() -> {
            currentUser = QuanLyDuLieu.getInstance(getContext()).dao().getUserById(userId);
            if (currentUser != null && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    binding.textUserName.setText(currentUser.getHoTen());
                    binding.textUserEmail.setText(currentUser.getEmail());
                });
            }
        });
    }

    private void hienThiDialogChinhSua() {
        if (currentUser == null) return;

        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        View view = getLayoutInflater().inflate(R.layout.layout_chinh_sua_ca_nhan, null);

        EditText editName = view.findViewById(R.id.edit_full_name);
        EditText editEmail = view.findViewById(R.id.edit_email);
        EditText editPhone = view.findViewById(R.id.edit_phone);
        View btnSave = view.findViewById(R.id.btn_save_profile);

        editName.setText(currentUser.getHoTen());
        editEmail.setText(currentUser.getEmail());
        editPhone.setText(currentUser.getSoDienThoai());

        btnSave.setOnClickListener(v -> {
            String newName = editName.getText().toString().trim();
            String newEmail = editEmail.getText().toString().trim();
            String newPhone = editPhone.getText().toString().trim();

            if (newName.isEmpty()) {
                editName.setError("Không được để trống tên");
                return;
            }

            currentUser.setHoTen(newName);
            currentUser.setEmail(newEmail);
            currentUser.setSoDienThoai(newPhone);

            QuanLyDuLieu.getInstance(getContext()).execute(() -> {
                QuanLyDuLieu.getInstance(getContext()).dao().updateUser(currentUser);
                if (getActivity() != null) {
                    getActivity().runOnUiThread(() -> {
                        Toast.makeText(getContext(), "Cập nhật thành công", Toast.LENGTH_SHORT).show();
                        binding.textUserName.setText(newName);
                        binding.textUserEmail.setText(newEmail);
                        dialog.dismiss();
                    });
                }
            });
        });

        dialog.setContentView(view);
        dialog.show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}