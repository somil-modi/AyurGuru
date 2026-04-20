package com.mi.ayurguru;

import java.util.ArrayList;
import java.util.List;

public class CartManager {

    public static List<CartItem> cartItems = new ArrayList<>();

    public static class CartItem {
        public String name;
        public int price;
        public int quantity;

        public CartItem(String name, int price) {
            this.name = name;
            this.price = price;
            this.quantity = 1;
        }
    }

    public static void addItem(String name, int price) {
        for (CartItem item : cartItems) {
            if (item.name.equals(name)) {
                item.quantity++;
                return;
            }
        }
        cartItems.add(new CartItem(name, price));
    }

    public static int getSubtotal() {
        int total = 0;
        for (CartItem item : cartItems) {
            total += (item.price * item.quantity);
        }
        return total;
    }

    public static int getTotalItemsCount() {
        int count = 0;
        for (CartItem item : cartItems) {
            count += item.quantity;
        }
        return count;
    }

    public static void clearCart() {
        cartItems.clear();
    }
}