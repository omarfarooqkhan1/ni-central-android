package com.pro.centralelectronics;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.pro.centralelectronics.model.ApiResponse;
import com.pro.centralelectronics.model.AuthResponse;
import com.pro.centralelectronics.model.OtpRequest;
import com.pro.centralelectronics.model.ResendOtpRequest;
import com.pro.centralelectronics.network.ApiClient;
import com.pro.centralelectronics.network.ApiService;
import com.pro.centralelectronics.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpActivity extends AppCompatActivity {

    private static final String TAG = "OtpActivity";
    private EditText etOtp;
    private MaterialButton btnVerify;
    private TextView tvResend, txtOtpError;
    private View viewOtp;
    private ApiService apiService;
    private String email;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate: OtpActivity started.");
        setContentView(R.layout.activity_otp);

        apiService = ApiClient.getApiService(this);

        etOtp = findViewById(R.id.etOtp);
        btnVerify = findViewById(R.id.btnVerify);
        tvResend = findViewById(R.id.tvResend);
        txtOtpError = findViewById(R.id.txtOtpError);
        viewOtp = findViewById(R.id.viewOtp);

        email = getIntent().getStringExtra("email");
        userId = getIntent().getIntExtra("user_id", -1);

        if (userId == -1) {
            Log.e(TAG, "No user_id provided to OtpActivity");
            Toast.makeText(this, "Error: Missing user information", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnVerify.setOnClickListener(v -> {
            String otp = etOtp.getText().toString().trim();
            if (otp.isEmpty()) {
                showOtpError("OTP is required");
                return;
            }
            if (otp.length() != 6) {
                showOtpError("Please enter a 6-digit code");
                return;
            }
            resetErrorState();
            verifyOtp(userId, otp);
        });

        tvResend.setOnClickListener(v -> {
            resendOtp();
        });
    }

    private void showOtpError(String message) {
        viewOtp.setBackgroundColor(android.graphics.Color.RED);
        txtOtpError.setText(message);
        txtOtpError.setVisibility(android.view.View.VISIBLE);
        etOtp.requestFocus();
    }

    private void resetErrorState() {
        viewOtp.setBackgroundColor(android.graphics.Color.parseColor("#BDBDBD"));
        txtOtpError.setVisibility(android.view.View.GONE);
    }

    private void verifyOtp(int userId, String otp) {
        OtpRequest otpRequest = new OtpRequest(userId, otp);
        Call<ApiResponse<AuthResponse>> call = apiService.verifyOtp(otpRequest);
        call.enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AuthResponse authResponse = response.body().getData();
                    if (authResponse != null && authResponse.getToken() != null) {
                        TokenManager.saveToken(OtpActivity.this, authResponse.getToken());
                        AuthResponse.User user = authResponse.getUser();
                        if (user != null) {
                            TokenManager.saveUserInfo(OtpActivity.this, user.getId(), user.getName(), user.getEmail());
                        }
                        Toast.makeText(OtpActivity.this, "OTP verified successfully", Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(OtpActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                    } else {
                        Toast.makeText(OtpActivity.this, "Invalid response from server", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    String errorMessage = "Invalid OTP";
                    if (response.body() != null && response.body().getMessage() != null) {
                        errorMessage = response.body().getMessage();
                    }
                    Toast.makeText(OtpActivity.this, errorMessage, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                Toast.makeText(OtpActivity.this, "An error occurred", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void resendOtp() {
        // Create a simple request with just user_id
        ResendOtpRequest resendRequest = new ResendOtpRequest(userId);
        Call<ApiResponse<String>> call = apiService.resendOtp(resendRequest);
        
        call.enqueue(new Callback<ApiResponse<String>>() {
            @Override
            public void onResponse(Call<ApiResponse<String>> call, Response<ApiResponse<String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    String message = response.body().getMessage() != null ? 
                        response.body().getMessage() : "Verification code sent to your email";
                    Toast.makeText(OtpActivity.this, message, Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(OtpActivity.this, "Failed to resend OTP", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<String>> call, Throwable t) {
                Toast.makeText(OtpActivity.this, "Network error", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
