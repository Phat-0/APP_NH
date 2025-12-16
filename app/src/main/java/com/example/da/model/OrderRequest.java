package com.example.da.model;

public class OrderRequest {
    private String tai_khoan;   // có thể null
    private Integer ma_dat;     // tablet: null
    private int so_ban;
    private String loai;        // "taicho" / "online"
    private String ten_nguoi_dat;
    private String thoi_gian;   // "yyyy-MM-dd HH:mm:ss"
    private String trang_thai;  // "draft" / "confirmed" ...
    public OrderRequest(String tai_khoan,
                        Integer ma_dat,
                        int so_ban,
                        String loai,
                        String ten_nguoi_dat,
                        String thoi_gian,
                        String trang_thai) {
        this.tai_khoan = tai_khoan;
        this.ma_dat = ma_dat;
        this.so_ban = so_ban;
        this.loai = loai;
        this.ten_nguoi_dat = ten_nguoi_dat;
        this.thoi_gian = thoi_gian;
        this.trang_thai = trang_thai;
    }
}
