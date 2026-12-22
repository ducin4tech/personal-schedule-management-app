package com.example.giaodien_btl;

import android.content.Context;
import android.content.SharedPreferences;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class QuanLyDuLieu {
    private static QuanLyDuLieu instance;
    private final AppDatabase database;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final SharedPreferences sharedPreferences;

    private QuanLyDuLieu(Context context) {
        database = AppDatabase.getInstance(context);
        sharedPreferences = context.getSharedPreferences("ToDoPrefs", Context.MODE_PRIVATE);
    }

    public static synchronized QuanLyDuLieu getInstance(Context context) {
        if (instance == null) {
            instance = new QuanLyDuLieu(context);
        }
        return instance;
    }

    public void execute(Runnable runnable) {
        executor.execute(runnable);
    }

    public AppDao dao() {
        return database.appDao();
    }

    // Quản lý phiên đăng nhập
    public void setUserId(int userId) {
        sharedPreferences.edit().putInt("userId", userId).apply();
    }

    public int getUserId() {
        return sharedPreferences.getInt("userId", -1);
    }

    public void logout() {
        sharedPreferences.edit().remove("userId").apply();
    }

    // Khởi tạo dữ liệu hệ thống theo sơ đồ (Phase 1)
    public void initializeSystemData() {
        execute(() -> {
            // 1. Tạo 3 tài khoản mẫu nếu chưa có
            if (dao().getUserByUsername("admin") == null) {
                // Tài khoản Admin (admin / admin123)
                dao().insertUser(new NguoiDung("admin", "admin123", "Quản trị viên", "admin@todo.com", "0123456789", 0, ""));
                // Tài khoản Người dùng 1 (user1 / user123)
                dao().insertUser(new NguoiDung("user1", "user123", "Nguyễn Văn Người Dùng", "user1@gmail.com", "0987654321", 0, ""));
                // Tài khoản Người dùng 2 (user2 / user123)
                dao().insertUser(new NguoiDung("user2", "user123", "Trần Thị Tester", "user2@yahoo.com", "0111222333", 0, ""));
            }

            // 2. Khởi tạo danh mục mặc định cho BẤT KỲ user nào đang đăng nhập nếu họ chưa có danh mục
            //    (trước đây chỉ áp dụng cho đúng 3 username admin/user1/user2 -> user tự đăng ký sẽ không có danh mục để chọn)
            int currentUserId = getUserId();
            if (currentUserId != -1) {
                if (dao().getCategoriesByUserSync(currentUserId).isEmpty()) {
                    dao().insertCategory(new DanhMuc("Sức khỏe", "#F0F2FF", "ic_health", currentUserId));
                    dao().insertCategory(new DanhMuc("Công việc", "#E8F5E9", "ic_work", currentUserId));
                    dao().insertCategory(new DanhMuc("Tâm trí", "#FCE4EC", "ic_mental", currentUserId));
                    dao().insertCategory(new DanhMuc("Khác", "#F5F5F5", "ic_other", currentUserId));
                }
            }
        });
    }

    public void themCongViec(CongViec cv) {
        cv.setIdNguoiDung(getUserId());
        execute(() -> dao().insertTask(cv));
    }
}