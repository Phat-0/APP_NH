package com.example.da.model;

public class CartItem {
    private MonAn mon;
    private int quantity;
    private String note;
    public CartItem(MonAn mon, int quantity) {
        this.mon = mon;
        this.quantity = quantity;
    }
    public MonAn getMon() {
        return mon;
    }
    public int getQuantity() {
        return quantity;
    }
    public void setQuantity(int q) {
        this.quantity = q;
    }
    public double getTotalPrice() {
        return mon.getGia() * quantity;
    }
    public String getNote() {
        return note;
    }
    public void setNote(String note) {
        this.note = note;
    }
}
