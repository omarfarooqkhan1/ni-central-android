package com.pro.centralelectronics;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.pro.centralelectronics.adapter.CategoryAdapter;
import com.pro.centralelectronics.adapter.ProductAdapter;
import com.pro.centralelectronics.model.ApiResponse;
import com.pro.centralelectronics.model.CategoryModel;
import com.pro.centralelectronics.model.ProductData;
import com.pro.centralelectronics.model.ProductModel;
import com.pro.centralelectronics.network.ApiClient;
import com.pro.centralelectronics.network.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    RecyclerView rvCategory, rvProducts;
    ArrayList<CategoryModel> categoryList;
    ArrayList<ProductModel> productList;
    ImageView myImage, startShopping, btnSettings;
    Button btnShop;
    MaterialButton btnOrderHistory;
    TextView shopingCartCount, viewAll;
    CardView searchCard;
    RelativeLayout chatOverlay;
    ImageView btnCloseChat, imgChat;

    private ApiService apiService;
    private static final String TAG = "MainActivity";

    int cartCount = CartActivity.cartList.size();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize API service
        apiService = ApiClient.getApiService(this);

        initViews();
        setupClickListeners();
        loadDataFromAPI();
    }

    private void initViews() {
        searchCard = findViewById(R.id.searchCard);
        chatOverlay = findViewById(R.id.chatOverlay);
        btnCloseChat = findViewById(R.id.btnCloseChat);
        imgChat = findViewById(R.id.imgChat);
        shopingCartCount = findViewById(R.id.shopingCartCount);
        btnShop = findViewById(R.id.btnShop);
        btnSettings = findViewById(R.id.btnSettings);
        btnOrderHistory = findViewById(R.id.btnOrderHistory);
        viewAll = findViewById(R.id.viewAll);
        startShopping = findViewById(R.id.startShopping);
        myImage = findViewById(R.id.myImage);
        rvCategory = findViewById(R.id.rvCategory);
        rvProducts = findViewById(R.id.rvProducts);

        // Initialize lists
        categoryList = new ArrayList<>();
        productList = new ArrayList<>();

        // Setup RecyclerViews
        rvCategory.setLayoutManager(new GridLayoutManager(this, 2));
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));

        updateCartCount();

        // Load banner image
        Glide.with(this)
                .load("https://i.ibb.co/jkSZ6Y99/upload.jpg")
                .placeholder(R.drawable.ic_splash)
                .into(myImage);
    }

    private void setupClickListeners() {
        imgChat.setOnClickListener(v -> {
            chatOverlay.setVisibility(View.VISIBLE);
            imgChat.setVisibility(View.GONE);
            searchCard.setVisibility(View.GONE);
        });

        btnCloseChat.setOnClickListener(v -> {
            chatOverlay.setVisibility(View.GONE);
            imgChat.setVisibility(View.VISIBLE);
            searchCard.setVisibility(View.VISIBLE);
        });

        btnShop.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProductListActivity.class);
            startActivity(intent);
        });

        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });

        btnOrderHistory.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, OrderHistoryActivity.class);
            startActivity(intent);
        });

        viewAll.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProductListActivity.class);
            startActivity(intent);
        });

        startShopping.setOnClickListener(v -> {
            if (CartActivity.cartList.size() > 0) {
                startActivity(new Intent(MainActivity.this, CartActivity.class));
            } else {
                startActivity(new Intent(MainActivity.this, StartShopingActivity.class));
            }
        });
    }

    private void loadDataFromAPI() {
        loadCategories();
        loadProducts();
    }

    private void loadCategories() {
        Call<ApiResponse<List<CategoryModel>>> call = apiService.getCategories();
        call.enqueue(new Callback<ApiResponse<List<CategoryModel>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<CategoryModel>>> call, Response<ApiResponse<List<CategoryModel>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<CategoryModel>> apiResponse = response.body();
                    if (apiResponse.getData() != null) {
                        categoryList.clear();
                        categoryList.addAll(apiResponse.getData());
                        rvCategory.setAdapter(new CategoryAdapter(MainActivity.this, categoryList));
                        Log.d(TAG, "Categories loaded: " + categoryList.size());
                    }
                } else {
                    Log.e(TAG, "Failed to load categories: " + response.code());
                    loadFallbackCategories();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CategoryModel>>> call, Throwable t) {
                Log.e(TAG, "Error loading categories: " + t.getMessage());
                loadFallbackCategories();
                Toast.makeText(MainActivity.this, "Network error. Using offline data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadProducts() {
        Call<ApiResponse<ProductData>> call = apiService.getProducts(6, null, null);
        call.enqueue(new Callback<ApiResponse<ProductData>>() {
            @Override
            public void onResponse(Call<ApiResponse<ProductData>> call, Response<ApiResponse<ProductData>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<ProductData> apiResponse = response.body();
                    if (apiResponse.getData() != null && apiResponse.getData().getData() != null) {
                        List<ProductModel> products = apiResponse.getData().getData();
                        productList.clear();
                        productList.addAll(products);
                        rvProducts.setAdapter(new ProductAdapter(MainActivity.this, productList));
                        Log.d(TAG, "Products loaded: " + productList.size());
                    } else {
                        Log.w(TAG, "No products found in response");
                        loadFallbackProducts();
                    }
                } else {
                    Log.e(TAG, "Failed to load products: " + response.code());
                    loadFallbackProducts();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ProductData>> call, Throwable t) {
                Log.e(TAG, "Error loading products: " + t.getMessage());
                loadFallbackProducts();
                Toast.makeText(MainActivity.this, "Network error. Using offline data.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadFallbackCategories() {
        // Fallback categories if API fails
        categoryList.clear();
        categoryList.add(new CategoryModel("https://i.ibb.co/rGty0FJq/upload.jpg", "Washing Machine"));
        categoryList.add(new CategoryModel("https://i.ibb.co/jZBQ3zLz/upload.jpg", "Refrigerator"));
        categoryList.add(new CategoryModel("https://i.ibb.co/DHHYtgMB/upload.jpg", "Dishwasher"));
        categoryList.add(new CategoryModel("https://i.ibb.co/CsH1rPw1/upload.jpg", "Others"));
        rvCategory.setAdapter(new CategoryAdapter(this, categoryList));
    }

    private void loadFallbackProducts() {
        // Fallback products if API fails
        productList.clear();
        productList.add(new ProductModel(
                "https://i.ibb.co/ccXLhrqg/upload.jpg",
                "Samsung Front Load",
                "Washing Machine",
                "⭐ 4.5 (98)",
                "€499.99"));
        productList.add(new ProductModel(
                "https://i.ibb.co/Kcc1LLjL/upload.jpg",
                "Samsung Front Load",
                "Washing Machine",
                "⭐ 7.5 (100)",
                "€499.99"));
        productList.add(new ProductModel(
                "https://i.ibb.co/Kcc1LLjL/upload.jpg",
                "Samsung Front Load",
                "Washing Machine",
                "⭐ 2.5 (50)",
                "€499.99"));
        rvProducts.setAdapter(new ProductAdapter(this, productList));
    }

    private void updateCartCount() {
        cartCount = CartActivity.cartList.size();
        if (cartCount > 0) {
            shopingCartCount.setText(String.valueOf(cartCount));
            shopingCartCount.setVisibility(TextView.VISIBLE);
        } else {
            shopingCartCount.setVisibility(TextView.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartCount();
    }
}
