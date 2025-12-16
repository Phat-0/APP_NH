package com.example.da.model;

import com.example.da.model.OrderDetailItem;

import java.util.List;

public class OrderDetailsBulkRequest {
    private int ma_don;
    private List<OrderDetailItem> items;
    public OrderDetailsBulkRequest(int ma_don, List<OrderDetailItem> items) {
        this.ma_don = ma_don;
        this.items = items;
    }
    public int getMa_don() { return ma_don; }
    public List<OrderDetailItem> getItems() { return items; }
}
