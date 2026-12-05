package com.example.hotel111;

// Model class: holds the data for one food item
public class Food {
    int id;
    String name;
    String emoji;
    int price;
    String category;
    String description;

    public Food(int id, String name, String emoji, int price, String category, String description) {
        this.id = id;
        this.name = name;
        this.emoji = emoji;
        this.price = price;
        this.category = category;
        this.description = description;
    }
}
