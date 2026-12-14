package com.example.finalexam;
public class Product {
    public long id;
    public String ownerEmail;
    public String name;
    public String type;
    public int quantity;
    public double price;
    public String imageUri;
    public double discountPercent = 0;
    public String discountStartDate;
    public String discountEndDate;
    public boolean discountActive = false;
    public Product() {
    }
    public Product(String ownerEmail, String name, String type, int quantity, double price, String imageUri) {
        this.ownerEmail = ownerEmail;
        this.name = name;
        this.type = type;
        this.quantity = quantity;
        this.price = price;
        this.imageUri = imageUri;
    }
    public double getDiscountPrice() {
        double discount = price * discountPercent / 100;
        return price - discount;
    }
}
