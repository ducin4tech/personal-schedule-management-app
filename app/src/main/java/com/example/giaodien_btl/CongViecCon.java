package com.example.giaodien_btl;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;

@Entity(tableName = "cong_viec_con",
        foreignKeys = {@ForeignKey(entity = CongViec.class,
                parentColumns = "id",
                childColumns = "idCongViec",
                onDelete = ForeignKey.CASCADE)})
public class CongViecCon {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private int idCongViec;
    private String noiDung;
    private boolean daHoanThanh;

    public CongViecCon(int idCongViec, String noiDung, boolean daHoanThanh) {
        this.idCongViec = idCongViec;
        this.noiDung = noiDung;
        this.daHoanThanh = daHoanThanh;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdCongViec() { return idCongViec; }
    public void setIdCongViec(int idCongViec) { this.idCongViec = idCongViec; }
    public String getNoiDung() { return noiDung; }
    public void setNoiDung(String noiDung) { this.noiDung = noiDung; }
    public boolean isDaHoanThanh() { return daHoanThanh; }
    public void setDaHoanThanh(boolean daHoanThanh) { this.daHoanThanh = daHoanThanh; }
}