package com.pro.centralelectronics;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.pro.centralelectronics.adapter.StoreItemAdapter;
import com.pro.centralelectronics.model.ApiResponse;
import com.pro.centralelectronics.model.CartItem;
import com.pro.centralelectronics.model.CategoryModel;
import com.pro.centralelectronics.model.ProductData;
import com.pro.centralelectronics.model.ProductModel;
import com.pro.centralelectronics.model.StoreItemModel;
import com.pro.centralelectronics.network.ApiClient;
import com.pro.centralelectronics.network.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductListActivity extends AppCompatActivity {

    RecyclerView rvProducts;
    ArrayList<StoreItemModel> productList;

    private LinearLayout categoryContainer;
    private HorizontalScrollView horizontalScrollView;

    ImageView btnBack, cartadd;
    TextView tvCartCount;

    StoreItemAdapter adapter;

    private ApiService apiService;
    private static final String TAG = "ProductListActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_list);

        apiService = ApiClient.getApiService(this);

        initViews();
        setupClickListeners();

        String category = getIntent().getStringExtra("category");
        loadCategoriesAndProducts(category);
    }

    private void initViews() {
        categoryContainer = findViewById(R.id.categoryContainer);
        horizontalScrollView = findViewById(R.id.horizontalScrollView);

        btnBack = findViewById(R.id.btnBack);
        cartadd = findViewById(R.id.cartadd);
        tvCartCount = findViewById(R.id.tvCartCount);

        rvProducts = findViewById(R.id.rvProducts);
        rvProducts.setLayoutManager(new GridLayoutManager(this, 2));

        productList = new ArrayList<>();
        adapter = new StoreItemAdapter(this, productList, this::addToCart);
        rvProducts.setAdapter(adapter);

        updateCartCount();
    }

    private void setupClickListeners() {
        cartadd.setOnClickListener(v -> {
            if (CartActivity.cartList.size() > 0) {
                startActivity(new Intent(ProductListActivity.this, CartActivity.class));
            } else {
                startActivity(new Intent(ProductListActivity.this, StartShopingActivity.class));
            }
        });

        btnBack.setOnClickListener(v -> finish());
    }

    private void loadCategoriesAndProducts(String initialCategory) {
        Call<ApiResponse<List<CategoryModel>>> call = apiService.getCategories();
        call.enqueue(new Callback<ApiResponse<List<CategoryModel>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<CategoryModel>>> call, Response<ApiResponse<List<CategoryModel>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<CategoryModel> categories = response.body().getData();
                    if (categories != null && !categories.isEmpty()) {
                        setupCategoryButtons(categories, initialCategory);
                        loadProductsFromAPI(initialCategory);
                    }
                } else {
                    Log.e(TAG, "Failed to load categories: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<CategoryModel>>> call, Throwable t) {
                Log.e(TAG, "Error loading categories: " + t.getMessage());
            }
        });
    }

    private void setupCategoryButtons(List<CategoryModel> categories, String initialCategory) {
        categoryContainer.removeAllViews();

        MaterialButton allButton = createCategoryButton("All");
        allButton.setOnClickListener(v -> loadProductsFromAPI(null));
        categoryContainer.addView(allButton);

        for (CategoryModel category : categories) {
            MaterialButton button = createCategoryButton(category.getName());
            button.setOnClickListener(v -> loadProductsFromAPI(category.getName()));
            categoryContainer.addView(button);
        }

        updateButtonSelection(initialCategory);
    }

    private MaterialButton createCategoryButton(String categoryName) {
        MaterialButton button = new MaterialButton(new android.view.ContextThemeWrapper(this, com.google.android.material.R.style.Widget_MaterialComponents_Button_OutlinedButton));
        button.setText(categoryName);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(8, 0, 8, 0);
        button.setLayoutParams(params);
        return button;
    }

    private void loadProductsFromAPI(String category) {
        updateButtonSelection(category);
        int productLimit = (category == null) ? 50 : 20;

        Log.d(TAG, "Loading products for category: " + category);
        Call<ApiResponse<ProductData>> call = apiService.getProducts(productLimit, category, null);
        call.enqueue(new Callback<ApiResponse<ProductData>>() {
            @Override
            public void onResponse(Call<ApiResponse<ProductData>> call, Response<ApiResponse<ProductData>> response) {
                Log.d(TAG, "API Response received. Code: " + response.code());
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<ProductData> apiResponse = response.body();
                    ProductData productData = apiResponse.getData();

                    if (productData != null && productData.getData() != null && !productData.getData().isEmpty()) {
                        productList.clear();

                        for (ProductModel product : productData.getData()) {
                            StoreItemModel storeItem = new StoreItemModel(
                                    product.getTitle() != null ? product.getTitle() : product.getName(),
                                    product.getCategory() != null ? product.getCategory() : "Electronics",
                                    product.getRating() != null ? parseRating(product.getRating()) : 4.0,
                                    product.getRating() != null ? parseReviews(product.getRating()) : 50,
                                    product.getPrice() != null ? parsePrice(product.getPrice()) : 299.99,
                                    product.getImageUrl() // This will now correctly use the nested URL
                            );
                            // Store the product ID in the StoreItemModel
                            storeItem.setProductId(product.getId());
                            productList.add(storeItem);
                        }
                        adapter.notifyDataSetChanged();
                        Log.d(TAG, "Products loaded for category: " + category + ", Count: " + productList.size());
                    } else {
                        productList.clear();
                        adapter.notifyDataSetChanged();
                        Log.d(TAG, "No products found for category: " + category);
                        Toast.makeText(ProductListActivity.this, "No products found for this category.", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Log.e(TAG, "Failed to load products from API: " + response.code());
                    Toast.makeText(ProductListActivity.this, "Failed to load products. Please try again.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<ProductData>> call, Throwable t) {
                Log.e(TAG, "Error loading products from API: " + t.getMessage());
                Toast.makeText(ProductListActivity.this, "Network error. Please try again.", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateButtonSelection(String category) {
        for (int i = 0; i < categoryContainer.getChildCount(); i++) {
            View child = categoryContainer.getChildAt(i);
            if (child instanceof MaterialButton) {
                MaterialButton button = (MaterialButton) child;
                String buttonCategoryName = button.getText().toString();

                if ((category == null && buttonCategoryName.equals("All")) || (buttonCategoryName.equals(category))) {
                    button.setSelected(true);
                } else {
                    button.setSelected(false);
                }
            }
        }
    }

    private double parseRating(String rating) {
        try {
            String cleanRating = rating.replaceAll("[^0-9.]", "").trim();
            if (!cleanRating.isEmpty()) return Double.parseDouble(cleanRating.split(" ")[0]);
        } catch (Exception e) {
            Log.w(TAG, "Error parsing rating: " + rating);
        }
        return 4.0;
    }

    private int parseReviews(String reviews) {
        try {
            String cleanReviews = reviews.replaceAll("[^0-9]", "").trim();
            if (!cleanReviews.isEmpty()) return Integer.parseInt(cleanReviews);
        } catch (Exception e) {
            Log.w(TAG, "Error parsing reviews: " + reviews);
        }
        return 50;
    }

    private double parsePrice(String price) {
        try {
            String cleanPrice = price.replaceAll("[^0-9.]", "").trim();
            if (!cleanPrice.isEmpty()) return Double.parseDouble(cleanPrice);
        } catch (Exception e) {
            Log.w(TAG, "Error parsing price: " + price);
        }
        return 299.99;
    }

    private void addToCart(StoreItemModel item) {
        CartActivity.cartList.add(new CartItem(item.getProductId(), item.getTitle(), item.getPrice(), item.getImageUrl(), 1));
        if (CartActivity.cartAdapter != null) {
            CartActivity.cartAdapter.notifyDataSetChanged();
        }
        updateCartCount();
        Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show();
    }

    private void updateCartCount() {
        int count = CartActivity.cartList.size();
        if (count > 0) {
            tvCartCount.setText(String.valueOf(count));
            tvCartCount.setVisibility(View.VISIBLE);
        } else {
            tvCartCount.setVisibility(View.GONE);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateCartCount();
    }
}
