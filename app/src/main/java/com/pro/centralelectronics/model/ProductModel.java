package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;

public class ProductModel {

    @SerializedName("imageUrl")
    private String imageUrl;

    @SerializedName("title")
    private String title;

    @SerializedName("name")
    private String name;

    @SerializedName("rating")
    private String rating;

    @SerializedName("price")
    private String price;

    @SerializedName("category")
    private String category;

    @SerializedName("reviews")
    private int reviews;

    @SerializedName("id")
    private int id;

    @SerializedName("category_full")
    private CategoryModel category_full;

    public ProductModel() {
        // No-arg constructor for GSON
    }

    public ProductModel(String imageUrl, String name, String category, String rating, String price) {
        this.imageUrl = imageUrl;
        this.name = name;
        this.category = category;
        this.rating = rating;
        this.price = price;
    }

    // Getters
    public String getImageUrl() {
        // Return the image URL from the nested category object if the primary one is null
        if (imageUrl == null && category_full != null) {
            return category_full.getImageUrl();
        }
        return imageUrl;
    }

    public String getTitle() {
        return title;
    }

    public String getName() {
        return name;
    }

    public String getRating() {
        return rating;
    }

    public String getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public int getReviews() {
        return reviews;
    }

    public int getId() {
        return id;
    }

    public CategoryModel getCategoryFull() {
        return category_full;
    }
}
