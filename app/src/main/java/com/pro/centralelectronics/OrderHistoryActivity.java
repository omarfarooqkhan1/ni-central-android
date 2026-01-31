package com.pro.centralelectronics;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.pro.centralelectronics.adapter.OrderAdapter;
import com.pro.centralelectronics.model.ApiResponse;
import com.pro.centralelectronics.model.Order;
import com.pro.centralelectronics.network.ApiClient;
import com.pro.centralelectronics.network.ApiService;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderHistoryActivity extends AppCompatActivity {

    private static final String TAG = "OrderHistoryActivity";
    
    private RecyclerView rvOrders;
    private LinearLayout layoutLoading, layoutEmpty, layoutError;
    private ImageView btnBack;
    private MaterialButton btnStartShopping, btnRetry;
    
    private OrderAdapter orderAdapter;
    private List<Order> orderList;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_history);

        apiService = ApiClient.getApiService(this);
        
        initViews();
        setupClickListeners();
        setupRecyclerView();
        loadOrders();
    }

    private void initViews() {
        rvOrders = findViewById(R.id.rvOrders);
        layoutLoading = findViewById(R.id.layoutLoading);
        layoutEmpty = findViewById(R.id.layoutEmpty);
        layoutError = findViewById(R.id.layoutError);
        btnBack = findViewById(R.id.btnBack);
        btnStartShopping = findViewById(R.id.btnStartShopping);
        btnRetry = findViewById(R.id.btnRetry);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        btnStartShopping.setOnClickListener(v -> {
            Intent intent = new Intent(OrderHistoryActivity.this, MainActivity.class);
            startActivity(intent);
            finish();
        });
        
        btnRetry.setOnClickListener(v -> loadOrders());
    }

    private void setupRecyclerView() {
        orderList = new ArrayList<>();
        orderAdapter = new OrderAdapter(this, orderList, this::onOrderClick);
        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.setAdapter(orderAdapter);
    }

    private void loadOrders() {
        showLoading();
        
        Call<ApiResponse<List<Order>>> call = apiService.getOrders();
        call.enqueue(new Callback<ApiResponse<List<Order>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<Order>>> call, Response<ApiResponse<List<Order>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<Order>> apiResponse = response.body();
                    
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        List<Order> orders = apiResponse.getData();
                        
                        if (orders.isEmpty()) {
                            showEmpty();
                        } else {
                            orderList.clear();
                            orderList.addAll(orders);
                            orderAdapter.notifyDataSetChanged();
                            showOrders();
                            Log.d(TAG, "Orders loaded successfully: " + orders.size());
                        }
                    } else {
                        showEmpty();
                    }
                } else {
                    Log.e(TAG, "Failed to load orders: " + response.code());
                    showError();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<Order>>> call, Throwable t) {
                Log.e(TAG, "Error loading orders: " + t.getMessage());
                showError();
            }
        });
    }

    private void onOrderClick(Order order) {
        // Navigate to order details screen
        Intent intent = new Intent(OrderHistoryActivity.this, OrderDetailsActivity.class);
        intent.putExtra("order_id", order.getId());
        intent.putExtra("order_number", order.getOrderNumber());
        startActivity(intent);
    }

    private void showLoading() {
        layoutLoading.setVisibility(View.VISIBLE);
        layoutEmpty.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        rvOrders.setVisibility(View.GONE);
    }

    private void showOrders() {
        layoutLoading.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        rvOrders.setVisibility(View.VISIBLE);
    }

    private void showEmpty() {
        layoutLoading.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        rvOrders.setVisibility(View.GONE);
    }

    private void showError() {
        layoutLoading.setVisibility(View.GONE);
        layoutEmpty.setVisibility(View.GONE);
        layoutError.setVisibility(View.VISIBLE);
        rvOrders.setVisibility(View.GONE);
        Toast.makeText(this, "Failed to load orders. Please try again.", Toast.LENGTH_SHORT).show();
    }
}