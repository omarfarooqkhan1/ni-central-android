package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;

public class CategoryModel {

    @SerializedName("imageUrl")
    private String imageUrl;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("id")
    private int id;

    public CategoryModel(String imageUrl, String name) {
        this.imageUrl = imageUrl;
        this.name = name;
    }

    // Default constructor for Gson
    public CategoryModel() {}

    public String getImageUrl() {
        return imageUrl;
    }

    public String getName() {
        return name;
    }
    
    public int getId() {
        return id;
    }
}
