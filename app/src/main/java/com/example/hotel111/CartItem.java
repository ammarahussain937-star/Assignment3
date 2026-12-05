package com.example.hotel111;

// Model class: one row of the cart table
public class CartItem {
    int id;
    String name;
    String emoji;
    int price;
    int quantity;

    public CartItem(int id, String name, String emoji, int price, int quantity) {
        this.id = id;
        this.name = name;
        this.emoji = emoji;
        this.price = price;
        this.quantity = quantity;
    }

    public int total() {
        return price * quantity;
    }

    // ArrayAdapter calls toString() to get the text for each list row
    @Override
    public String toString() {
        return emoji + "  " + name + "  x" + quantity + "\nRs. " + total();
    }
}
