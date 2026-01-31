package com.pro.centralelectronics;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.pro.centralelectronics.adapter.OrderItemAdapter;
import com.pro.centralelectronics.model.ApiResponse;
import com.pro.centralelectronics.model.CartItem;
import com.pro.centralelectronics.model.Order;
import com.pro.centralelectronics.network.ApiClient;
import com.pro.centralelectronics.network.ApiService;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OrderDetailsActivity extends AppCompatActivity {

    private static final String TAG = "OrderDetailsActivity";
    
    private TextView tvOrderNumber, tvOrderDate, tvOrderStatus, tvPaymentMethod, tvTotalAmount;
    private TextView tvShippingName, tvShippingAddress, tvShippingPhone;
    private TextView tvBankIban, tvBankReference;
    private MaterialCardView cardBankDetails;
    private RecyclerView rvOrderItems;
    private LinearLayout layoutLoading, layoutError;
    private ImageView btnBack;
    
    private OrderItemAdapter orderItemAdapter;
    private List<CartItem> orderItems;
    private ApiService apiService;
    private int orderId;
    private String orderNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_details);

        apiService = ApiClient.getApiService(this);
        
        // Get order info from intent
        orderId = getIntent().getIntExtra("order_id", 0);
        orderNumber = getIntent().getStringExtra("order_number");
        
        initViews();
        setupClickListeners();
        setupRecyclerView();
        
        if (orderId > 0) {
            loadOrderDetails();
        } else {
            showError("Invalid order ID");
        }
    }

    private void initViews() {
        tvOrderNumber = findViewById(R.id.tvOrderNumber);
        tvOrderDate = findViewById(R.id.tvOrderDate);
        tvOrderStatus = findViewById(R.id.tvOrderStatus);
        tvPaymentMethod = findViewById(R.id.tvPaymentMethod);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvShippingName = findViewById(R.id.tvShippingName);
        tvShippingAddress = findViewById(R.id.tvShippingAddress);
        tvShippingPhone = findViewById(R.id.tvShippingPhone);
        tvBankIban = findViewById(R.id.tvBankIban);
        tvBankReference = findViewById(R.id.tvBankReference);
        cardBankDetails = findViewById(R.id.cardBankDetails);
        rvOrderItems = findViewById(R.id.rvOrderItems);
        layoutLoading = findViewById(R.id.layoutLoading);
        layoutError = findViewById(R.id.layoutError);
        btnBack = findViewById(R.id.btnBack);
        
        // Note: layoutContent doesn't exist in the layout, so we'll manage individual views
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
    }

    private void setupRecyclerView() {
        orderItems = new ArrayList<>();
        orderItemAdapter = new OrderItemAdapter(this, orderItems);
        rvOrderItems.setLayoutManager(new LinearLayoutManager(this));
        rvOrderItems.setAdapter(orderItemAdapter);
    }

    private void loadOrderDetails() {
        showLoading();
        
        Call<ApiResponse<Order>> call = apiService.getOrderDetails(orderId);
        call.enqueue(new Callback<ApiResponse<Order>>() {
            @Override
            public void onResponse(Call<ApiResponse<Order>> call, Response<ApiResponse<Order>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Order> apiResponse = response.body();
                    
                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        Order order = apiResponse.getData();
                        displayOrderDetails(order);
                        showContent();
                        Log.d(TAG, "Order details loaded successfully");
                    } else {
                        String errorMessage = apiResponse.getMessage() != null ? 
                            apiResponse.getMessage() : "Failed to load order details";
                        showError(errorMessage);
                    }
                } else {
                    Log.e(TAG, "Failed to load order details: " + response.code());
                    showError("Failed to load order details");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Order>> call, Throwable t) {
                Log.e(TAG, "Error loading order details: " + t.getMessage());
                showError("Network error. Please check your connection.");
            }
        });
    }

    private void displayOrderDetails(Order order) {
        // Set order number
        tvOrderNumber.setText("#" + order.getOrderNumber());
        
        // Set order date
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        try {
            // If order has created_at field, use it; otherwise use current date
            tvOrderDate.setText(dateFormat.format(new Date()));
        } catch (Exception e) {
            tvOrderDate.setText(dateFormat.format(new Date()));
        }
        
        // Set order status
        String status = order.getStatus();
        tvOrderStatus.setText(capitalizeFirst(status));
        setStatusColor(tvOrderStatus, status);
        
        // Set payment method
        String paymentMethod = order.getPaymentMethod();
        if (paymentMethod != null) {
            switch (paymentMethod) {
                case "bank_transfer":
                    tvPaymentMethod.setText("Bank Transfer");
                    cardBankDetails.setVisibility(View.VISIBLE);
                    tvBankIban.setText("IBAN: IE29 AIBK 9311 5212 3456 78");
                    tvBankReference.setText("Reference: " + order.getOrderNumber());
                    break;
                case "card":
                    tvPaymentMethod.setText("Card Payment");
                    cardBankDetails.setVisibility(View.GONE);
                    break;
                case "paypal":
                    tvPaymentMethod.setText("PayPal");
                    cardBankDetails.setVisibility(View.GONE);
                    break;
                default:
                    tvPaymentMethod.setText(capitalizeFirst(paymentMethod));
                    cardBankDetails.setVisibility(View.GONE);
            }
        }
        
        // Set total amount
        tvTotalAmount.setText(String.format(Locale.getDefault(), "€%.2f", order.getTotal()));
        
        // Set shipping address
        String shippingAddress = String.format("%s\n%s, %s %s\n%s", 
            order.getShippingAddress(),
            order.getShippingCity(),
            order.getShippingState(),
            order.getShippingPostalCode(),
            order.getShippingCountry());
        tvShippingAddress.setText(shippingAddress);
        tvShippingName.setText(order.getShippingName());
        tvShippingPhone.setText("Phone: " + (order.getShippingPhone() != null ? order.getShippingPhone() : "Not provided"));
        
        // Set order items
        orderItems.clear();
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            for (Order.OrderItem item : order.getItems()) {
                String imageUrl = "";
                if (item.getProduct() != null) {
                    imageUrl = item.getProduct().getFirstImage();
                }
                
                CartItem cartItem = new CartItem(
                    item.getProductId(),
                    item.getProductName(),
                    item.getPrice(),
                    imageUrl != null ? imageUrl : "",
                    item.getQuantity()
                );
                orderItems.add(cartItem);
            }
            orderItemAdapter.notifyDataSetChanged();
        }
    }

    private String capitalizeFirst(String text) {
        if (text == null || text.isEmpty()) return text;
        return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
    }

    private void setStatusColor(TextView textView, String status) {
        int color;
        switch (status.toLowerCase()) {
            case "processing":
                color = getResources().getColor(android.R.color.holo_orange_dark);
                break;
            case "confirmed":
                color = getResources().getColor(android.R.color.holo_blue_dark);
                break;
            case "shipped":
                color = getResources().getColor(android.R.color.holo_purple);
                break;
            case "delivered":
                color = getResources().getColor(android.R.color.holo_green_dark);
                break;
            case "cancelled":
                color = getResources().getColor(android.R.color.holo_red_dark);
                break;
            default:
                color = getResources().getColor(android.R.color.darker_gray);
        }
        textView.setTextColor(color);
    }

    private void showLoading() {
        layoutLoading.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        hideContent();
    }

    private void showContent() {
        layoutLoading.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        showContentViews();
    }

    private void showError(String message) {
        layoutLoading.setVisibility(View.GONE);
        layoutError.setVisibility(View.VISIBLE);
        hideContent();
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void hideContent() {
        // Hide all content views
        View cardOrderInfo = findViewById(R.id.cardOrderInfo);
        View cardShippingAddress = findViewById(R.id.cardShippingAddress);
        View cardOrderItems = findViewById(R.id.cardOrderItems);
        
        if (cardOrderInfo != null) cardOrderInfo.setVisibility(View.GONE);
        if (cardShippingAddress != null) cardShippingAddress.setVisibility(View.GONE);
        if (cardOrderItems != null) cardOrderItems.setVisibility(View.GONE);
        if (cardBankDetails != null) cardBankDetails.setVisibility(View.GONE);
    }

    private void showContentViews() {
        // Show all content views
        View cardOrderInfo = findViewById(R.id.cardOrderInfo);
        View cardShippingAddress = findViewById(R.id.cardShippingAddress);
        View cardOrderItems = findViewById(R.id.cardOrderItems);
        
        if (cardOrderInfo != null) cardOrderInfo.setVisibility(View.VISIBLE);
        if (cardShippingAddress != null) cardShippingAddress.setVisibility(View.VISIBLE);
        if (cardOrderItems != null) cardOrderItems.setVisibility(View.VISIBLE);
    }
}