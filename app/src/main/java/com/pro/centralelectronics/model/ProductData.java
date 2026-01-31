package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ProductData {
    @SerializedName("data")
    private List<ProductModel> data;

    public List<ProductModel> getData() {
        return data;
    }
}
