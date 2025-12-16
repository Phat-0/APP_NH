package com.example.da.model;

public class CheckoutRequest {
    private int so_ban;
    private String gio_ra;
    public CheckoutRequest(int so_ban, String gio_ra) {
        this.so_ban = so_ban;
        this.gio_ra = gio_ra;
    }
    public int getSo_ban() { return so_ban; }
    public String getGio_ra() { return gio_ra; }
}
