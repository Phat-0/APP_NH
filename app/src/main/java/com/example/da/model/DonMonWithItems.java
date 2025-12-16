// DonMonWithItems.java
package com.example.da.model;

import java.util.List;

public class DonMonWithItems {
    private int ma_don;
    private String tai_khoan;
    private int so_ban;
    private String thoi_gian;
    private String loai;
    private String ten_nguoi_dat;
    private String trang_thai;
    private List<DonMonItem> items;
    public int getMa_don() { return ma_don; }
    public String getTai_khoan() { return tai_khoan; }
    public int getSo_ban() { return so_ban; }
    public String getThoi_gian() { return thoi_gian; }
    public String getLoai() { return loai; }
    public String getTen_nguoi_dat() { return ten_nguoi_dat; }
    public String getTrang_thai() { return trang_thai; }
    public List<DonMonItem> getItems() { return items; }
    public void setMa_don(int ma_don) { this.ma_don = ma_don; }
    public void setTai_khoan(String tai_khoan) { this.tai_khoan = tai_khoan; }
    public void setSo_ban(int so_ban) { this.so_ban = so_ban; }
    public void setThoi_gian(String thoi_gian) { this.thoi_gian = thoi_gian; }
    public void setLoai(String loai) { this.loai = loai; }
    public void setTen_nguoi_dat(String ten_nguoi_dat) { this.ten_nguoi_dat = ten_nguoi_dat; }
    public void setTrang_thai(String trang_thai) { this.trang_thai = trang_thai; }
    public void setItems(List<DonMonItem> items) { this.items = items; }
}
