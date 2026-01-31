package com.pro.centralelectronics.network;

import com.pro.centralelectronics.model.ApiResponse;
import com.pro.centralelectronics.model.AuthResponse;
import com.pro.centralelectronics.model.CategoryModel;
import com.pro.centralelectronics.model.ProductData;
import com.pro.centralelectronics.model.LoginRequest;
import com.pro.centralelectronics.model.Order;
import com.pro.centralelectronics.model.OrderRequest;
import com.pro.centralelectronics.model.OtpRequest;
import com.pro.centralelectronics.model.RegisterRequest;
import com.pro.centralelectronics.model.ResendOtpRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {
    
    // Authentication endpoints
    @POST("login")
    Call<ApiResponse<AuthResponse>> login(@Body LoginRequest loginRequest);
    
    @POST("register")
    Call<ApiResponse<AuthResponse>> register(@Body RegisterRequest registerRequest);

    @POST("logout")
    Call<ApiResponse<Object>> logout();

    @POST("verify-email")
    Call<ApiResponse<AuthResponse>> verifyOtp(@Body OtpRequest otpRequest);

    @POST("resend-verification")
    Call<ApiResponse<String>> resendOtp(@Body ResendOtpRequest resendRequest);
    
    // Product and Category endpoints
    @GET("products")
    Call<ApiResponse<ProductData>> getProducts(
        @Query("per_page") int perPage,
        @Query("category_name") String category,
        @Query("search") String search
    );
    
    @GET("categories")
    Call<ApiResponse<List<CategoryModel>>> getCategories();
    
    // Order endpoints
    @POST("orders")
    Call<ApiResponse<Order>> createOrder(@Body OrderRequest orderRequest);
    
    @GET("orders")
    Call<ApiResponse<List<Order>>> getOrders();
    
    @GET("orders/{id}")
    Call<ApiResponse<Order>> getOrderDetails(@Path("id") int orderId);
    
    @POST("orders/validate-checkout")
    Call<ApiResponse<Object>> validateCheckout();
}