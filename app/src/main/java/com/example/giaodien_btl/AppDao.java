package com.example.giaodien_btl;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.lifecycle.LiveData;
import java.util.List;

@Dao
public interface AppDao {

    // Người dùng
    @Insert
    void insertUser(NguoiDung user);

    @Query("SELECT * FROM nguoi_dung WHERE taiKhoan = :username AND matKhau = :password")
    NguoiDung login(String username, String password);

    @Query("SELECT * FROM nguoi_dung WHERE id = :id")
    NguoiDung getUserById(int id);

    @Query("SELECT * FROM nguoi_dung WHERE taiKhoan = :username")
    NguoiDung getUserByUsername(String username);

    @Update
    void updateUser(NguoiDung user);

    // Danh mục
    @Insert
    void insertCategory(DanhMuc category);

    @Query("SELECT * FROM danh_muc WHERE idNguoiDung = :userId")
    List<DanhMuc> getCategoriesByUserSync(int userId);

    @Query("SELECT * FROM danh_muc WHERE idNguoiDung = :userId")
    LiveData<List<DanhMuc>> getCategoriesByUser(int userId);

    // Công việc
    @Insert
    long insertTask(CongViec task);

    @Update
    void updateTask(CongViec task);

    @Delete
    void deleteTask(CongViec task);

    @Query("SELECT * FROM cong_viec WHERE idNguoiDung = :userId ORDER BY id DESC")
    LiveData<List<CongViec>> getTasksByUser(int userId);

    @Query("SELECT * FROM cong_viec WHERE idNguoiDung = :userId ORDER BY id DESC")
    List<CongViec> getTasksByUserSync(int userId);

    @Query("SELECT * FROM cong_viec WHERE idNguoiDung = :userId AND idDanhMuc = :catId")
    LiveData<List<CongViec>> getTasksByCategory(int userId, int catId);

    // Công việc con
    @Insert
    void insertSubTask(CongViecCon subTask);

    @Update
    void updateSubTask(CongViecCon subTask);

    @Delete
    void deleteSubTask(CongViecCon subTask);

    @Query("SELECT * FROM cong_viec_con WHERE idCongViec = :taskId")
    List<CongViecCon> getSubTasks(int taskId);

    @Query("SELECT * FROM cong_viec_con WHERE idCongViec = :taskId")
    LiveData<List<CongViecCon>> getSubTasksLiveData(int taskId);

    // Ghi chú
    @Insert
    void insertNote(GhiChu note);

    @Delete
    void deleteNote(GhiChu note);

    @Query("SELECT * FROM ghi_chu WHERE idCongViec = :taskId")
    LiveData<List<GhiChu>> getNotesByTask(int taskId);

    @Query("SELECT * FROM ghi_chu WHERE idCongViec = :taskId AND noiDung LIKE '%' || :query || '%'")
    List<GhiChu> searchNotesSync(int taskId, String query);
}