package com.example.giaodien_btl;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "danh_muc")
public class DanhMuc {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String tenDanhMuc;
    private String maMau;
    private String tenIcon;
    private int idNguoiDung; // FK

    public DanhMuc(String tenDanhMuc, String maMau, String tenIcon, int idNguoiDung) {
        this.tenDanhMuc = tenDanhMuc;
        this.maMau = maMau;
        this.tenIcon = tenIcon;
        this.idNguoiDung = idNguoiDung;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTenDanhMuc() { return tenDanhMuc; }
    public void setTenDanhMuc(String tenDanhMuc) { this.tenDanhMuc = tenDanhMuc; }
    public String getMaMau() { return maMau; }
    public void setMaMau(String maMau) { this.maMau = maMau; }
    public String getTenIcon() { return tenIcon; }
    public void setTenIcon(String tenIcon) { this.tenIcon = tenIcon; }
    public int getIdNguoiDung() { return idNguoiDung; }
    public void setIdNguoiDung(int idNguoiDung) { this.idNguoiDung = idNguoiDung; }
}