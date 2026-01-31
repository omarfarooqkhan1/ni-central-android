package com.pro.centralelectronics;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.pro.centralelectronics.model.ApiResponse;
import com.pro.centralelectronics.network.ApiClient;
import com.pro.centralelectronics.network.ApiService;
import com.pro.centralelectronics.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SettingsActivity extends AppCompatActivity {

    private ImageView btnBack;
    private TextView tvUserName, tvUserEmail, tvUserPhone;
    private MaterialCardView cardOrderHistory, cardSignOut;
    private MaterialButton btnSignOut;
    
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        apiService = ApiClient.getApiService(this);
        
        initViews();
        setupClickListeners();
        loadUserInfo();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        tvUserName = findViewById(R.id.tvUserName);
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvUserPhone = findViewById(R.id.tvUserPhone);
        cardOrderHistory = findViewById(R.id.cardOrderHistory);
        cardSignOut = findViewById(R.id.cardSignOut);
        btnSignOut = findViewById(R.id.btnSignOut);
    }

    private void setupClickListeners() {
        btnBack.setOnClickListener(v -> finish());
        
        cardOrderHistory.setOnClickListener(v -> {
            Intent intent = new Intent(SettingsActivity.this, OrderHistoryActivity.class);
            startActivity(intent);
        });
        
        cardSignOut.setOnClickListener(v -> showSignOutDialog());
        btnSignOut.setOnClickListener(v -> showSignOutDialog());
    }

    private void loadUserInfo() {
        // Load user info from TokenManager
        String userName = TokenManager.getUserName(this);
        String userEmail = TokenManager.getUserEmail(this);
        
        if (userName != null && !userName.isEmpty()) {
            tvUserName.setText(userName);
        } else {
            tvUserName.setText("User");
        }
        
        if (userEmail != null && !userEmail.isEmpty()) {
            tvUserEmail.setText(userEmail);
        } else {
            tvUserEmail.setText("No email available");
        }
        
        // Phone number might not be stored in TokenManager, so we'll show a placeholder
        tvUserPhone.setText("Phone not available");
    }

    private void showSignOutDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out?")
                .setPositiveButton("Sign Out", (dialog, which) -> signOut())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void signOut() {
        // Show loading state
        btnSignOut.setEnabled(false);
        btnSignOut.setText("Signing out...");
        
        Call<ApiResponse<Object>> call = apiService.logout();
        call.enqueue(new Callback<ApiResponse<Object>>() {
            @Override
            public void onResponse(Call<ApiResponse<Object>> call, Response<ApiResponse<Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(SettingsActivity.this, "Signed out successfully", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(SettingsActivity.this, "Sign out failed", Toast.LENGTH_SHORT).show();
                }
                forceLogout();
            }

            @Override
            public void onFailure(Call<ApiResponse<Object>> call, Throwable t) {
                Toast.makeText(SettingsActivity.this, "An error occurred during sign out", Toast.LENGTH_SHORT).show();
                forceLogout();
            }
        });
    }

    private void forceLogout() {
        // Clear all stored data
        TokenManager.clearAll(SettingsActivity.this);
        ApiClient.resetClient();
        
        // Clear cart
        CartActivity.cartList.clear();
        
        // Navigate to login screen
        Intent intent = new Intent(SettingsActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}