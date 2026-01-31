package com.pro.centralelectronics.model;

public class StoreItemModel {

  private int productId;
  private String title;
  private String category;
  private double rating;
  private int reviews;
  private double price;
  private String imageUrl;

  public StoreItemModel(String title, String category, double rating, int reviews, double price, String imageUrl) {
    this.title = title;
    this.category = category;
    this.rating = rating;
    this.reviews = reviews;
    this.price = price;
    this.imageUrl = imageUrl;
  }

  public int getProductId() {
    return productId;
  }

  public void setProductId(int productId) {
    this.productId = productId;
  }

  public String getTitle() {
    return title;
  }

  public String getCategory() {
    return category;
  }

  public double getRating() {
    return rating;
  }

  public int getReviews() {
    return reviews;
  }

  public double getPrice() {
    return price;
  }

  public String getImageUrl() {
    return imageUrl;
  }
}
