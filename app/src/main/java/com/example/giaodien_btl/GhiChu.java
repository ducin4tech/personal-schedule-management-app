package com.example.giaodien_btl;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
import java.io.Serializable;

@Entity(tableName = "ghi_chu",
        foreignKeys = {@ForeignKey(entity = CongViec.class,
                parentColumns = "id",
                childColumns = "idCongViec",
                onDelete = ForeignKey.CASCADE)})
public class GhiChu implements Serializable {
    @PrimaryKey(autoGenerate = true)
    private int idAuto; // Dùng int auto cho Room
    private String id; // UUID từ code cũ
    private int idCongViec;
    private String noiDung;
    private long thoiGian;

    public GhiChu(String id, String noiDung, long thoiGian) {
        this.id = id;
        this.noiDung = noiDung;
        this.thoiGian = thoiGian;
    }

    // Constructor cho Room
    public GhiChu() {}

    public int getIdAuto() { return idAuto; }
    public void setIdAuto(int idAuto) { this.idAuto = idAuto; }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public int getIdCongViec() { return idCongViec; }
    public void setIdCongViec(int idCongViec) { this.idCongViec = idCongViec; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
    public long getThoiGian() { return thoiGian; }
    public void setThoiGian(long thoiGian) { this.thoiGian = thoiGian; }
}