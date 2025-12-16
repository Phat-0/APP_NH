package com.example.da;

import java.util.Map;

import com.example.da.model.CartItem;

public class CartHolder {
    private static Map<Integer, CartItem> cartMap;

    public static void setCartMap(Map<Integer, CartItem> map) {
        cartMap = map;
    }

    public static Map<Integer, CartItem> getCartMap() {
        return cartMap;
    }

    public static void clear() {
        if (cartMap != null) cartMap.clear();
    }
}
