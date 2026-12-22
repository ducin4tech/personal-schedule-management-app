package com.example.giaodien_btl;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import java.io.Serializable;
import java.util.List;

@Entity(tableName = "cong_viec",
        foreignKeys = {
            @ForeignKey(entity = NguoiDung.class, parentColumns = "id", childColumns = "idNguoiDung", onDelete = ForeignKey.CASCADE),
            @ForeignKey(entity = DanhMuc.class, parentColumns = "id", childColumns = "idDanhMuc", onDelete = ForeignKey.SET_NULL)
        })
public class CongViec implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int idNguoiDung;
    private Integer idDanhMuc; // Cho phép null nếu không chọn danh mục
    private String tieuDe;
    private String moTa;
    private long thoiGianBatDau; // Dùng cho Lịch trình
    private long thoiGianNhacNho; // Dùng cho Báo thức
    @ColumnInfo(name = "doUuTien")
    private int mucDoUuTien; // 0: THAP, 1: TRUNG_BINH, 2: CAO
    private boolean daHoanThanh;
    private long ngayTao;

    private String thoiGianHienThi; // Lưu chuỗi giờ (VD: "08:00") vào database

    @Ignore
    public CongViec(String tieuDe, String thoiGianHienThi, DoUuTien doUuTienOld, boolean daHoanThanh) {
        this.tieuDe = tieuDe;
        this.thoiGianHienThi = thoiGianHienThi;
        this.daHoanThanh = daHoanThanh;
        // Ánh xạ độ ưu tiên cũ sang int
        switch (doUuTienOld) {
            case CAO: this.mucDoUuTien = 2; break;
            case TRUNG_BINH: this.mucDoUuTien = 1; break;
            default: this.mucDoUuTien = 0; break;
        }
        this.ngayTao = System.currentTimeMillis();
    }

    @Ignore
    public CongViec(String tieuDe, String thoiGianHienThi, DoUuTien doUuTienOld, boolean daHoanThanh, int idNguoiDung) {
        this(tieuDe, thoiGianHienThi, doUuTienOld, daHoanThanh);
        this.idNguoiDung = idNguoiDung;
    }

    // Constructor cho Room
    public CongViec() {}

    public enum DoUuTien { CAO, TRUNG_BINH, THAP }

    // Getters và Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdNguoiDung() { return idNguoiDung; }
    public void setIdNguoiDung(int idNguoiDung) { this.idNguoiDung = idNguoiDung; }
    public Integer getIdDanhMuc() { return idDanhMuc; }
    public void setIdDanhMuc(Integer idDanhMuc) { this.idDanhMuc = idDanhMuc; }
    public String getTieuDe() { return tieuDe; }
    public void setTieuDe(String tieuDe) { this.tieuDe = tieuDe; }
    public String getMoTa() { return moTa; }
    public void setMoTa(String moTa) { this.moTa = moTa; }
    public long getThoiGianBatDau() { return thoiGianBatDau; }
    public void setThoiGianBatDau(long thoiGianBatDau) { this.thoiGianBatDau = thoiGianBatDau; }
    public long getThoiGianNhacNho() { return thoiGianNhacNho; }
    public void setThoiGianNhacNho(long thoiGianNhacNho) { this.thoiGianNhacNho = thoiGianNhacNho; }
    public int getMucDoUuTien() { return mucDoUuTien; }
    public void setMucDoUuTien(int mucDoUuTien) { this.mucDoUuTien = mucDoUuTien; }
    public boolean isDaHoanThanh() { return daHoanThanh; }
    public void setDaHoanThanh(boolean daHoanThanh) { this.daHoanThanh = daHoanThanh; }
    public long getNgayTao() { return ngayTao; }
    public void setNgayTao(long ngayTao) { this.ngayTao = ngayTao; }

    public String getThoiGianHienThi() { return thoiGianHienThi; }
    public void setThoiGianHienThi(String thoiGianHienThi) { this.thoiGianHienThi = thoiGianHienThi; }

    public DoUuTien getDoUuTienEnum() {
        switch (mucDoUuTien) {
            case 2: return DoUuTien.CAO;
            case 1: return DoUuTien.TRUNG_BINH;
            default: return DoUuTien.THAP;
        }
    }
    public String getThoiGian() { return java.util.Objects.requireNonNullElse(thoiGianHienThi, "00:00"); }
}