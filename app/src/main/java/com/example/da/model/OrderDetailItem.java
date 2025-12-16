package com.example.da.model;

public class OrderDetailItem {
    private int ma_mon;
    private int so_luong;
    private double gia;
    private String ghi_chu;
    public OrderDetailItem(int ma_mon, int so_luong, double gia, String ghi_chu) {
        this.ma_mon = ma_mon;
        this.so_luong = so_luong;
        this.gia = gia;
        this.ghi_chu = ghi_chu;
    }
    public int getMa_mon() { return ma_mon; }
    public int getSo_luong() { return so_luong; }
    public double getGia() { return gia; }
    public String getGhi_chu() { return ghi_chu; }
}
