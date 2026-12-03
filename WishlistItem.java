package org.example;

public class WishlistItem {
    public String name, description;
    public double price;
// MODUL 5, MENYIMPAN INFORMASI
    public WishlistItem(String name, double price, String description) {
        this.name = name;
        this.price = price;
        this.description = description;
    }
}
