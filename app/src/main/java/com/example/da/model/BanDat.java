// model/BanDat.java
package com.example.da.model;

public class BanDat {
    private int ma_dat;
    private String tai_khoan;
    private String ten;
    private String thoi_gian;
    private String ghi_chu;
    private int so_ban;
    private Integer ma_don; // ma_don gắn kèm (nếu có gọi món trước)

    // Getters & Setters
    public int getMa_dat() {
        return ma_dat;
    }

    public String getTai_khoan() {
        return tai_khoan;
    }

    public String getTen() {
        return ten;
    }

    public String getThoi_gian() {
        return thoi_gian;
    }

    public String getGhi_chu() {
        return ghi_chu;
    }

    public int getSo_ban() {
        return so_ban;
    }

    public Integer getMa_don() {
        return ma_don;
    }
}