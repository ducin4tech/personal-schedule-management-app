package com.example.giaodien_btl;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "nguoi_dung")
public class NguoiDung {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String taiKhoan;
    private String matKhau;
    private String hoTen;
    private String email;
    private String soDienThoai;
    private long ngaySinh;
    private String anhDaiDien;

    public NguoiDung(String taiKhoan, String matKhau, String hoTen, String email, String soDienThoai, long ngaySinh, String anhDaiDien) {
        this.taiKhoan = taiKhoan;
        this.matKhau = matKhau;
        this.hoTen = hoTen;
        this.email = email;
        this.soDienThoai = soDienThoai;
        this.ngaySinh = ngaySinh;
        this.anhDaiDien = anhDaiDien;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTaiKhoan() { return taiKhoan; }
    public void setTaiKhoan(String taiKhoan) { this.taiKhoan = taiKhoan; }
    public String getMatKhau() { return matKhau; }
    public void setMatKhau(String matKhau) { this.matKhau = matKhau; }
    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSoDienThoai() { return soDienThoai; }
    public void setSoDienThoai(String soDienThoai) { this.soDienThoai = soDienThoai; }
    public long getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(long ngaySinh) { this.ngaySinh = ngaySinh; }
    public String getAnhDaiDien() { return anhDaiDien; }
    public void setAnhDaiDien(String anhDaiDien) { this.anhDaiDien = anhDaiDien; }
}