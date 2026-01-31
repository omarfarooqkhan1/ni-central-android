package com.pro.centralelectronics.model;

public class CartItem {
  public int productId; // Add product ID
  public String name;
  public double price;
  public String imageUrl;
  public int quantity;

  public CartItem(int productId, String name, double price, String imageUrl, int quantity) {
    this.productId = productId;
    this.name = name;
    this.price = price;
    this.imageUrl = imageUrl;
    this.quantity = quantity;
  }

  // Legacy constructor for backward compatibility
  public CartItem(String name, double price, String imageUrl, int quantity) {
    this.productId = name.hashCode() % 1000 + 1; // Generate pseudo ID from name
    this.name = name;
    this.price = price;
    this.imageUrl = imageUrl;
    this.quantity = quantity;
  }
}
