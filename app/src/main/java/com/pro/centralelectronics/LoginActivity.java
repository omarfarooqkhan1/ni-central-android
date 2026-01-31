package com.pro.centralelectronics;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.gson.Gson;

import com.pro.centralelectronics.model.ApiResponse;
import com.pro.centralelectronics.model.AuthResponse;
import com.pro.centralelectronics.model.LoginRequest;
import com.pro.centralelectronics.network.ApiClient;
import com.pro.centralelectronics.network.ApiService;
import com.pro.centralelectronics.utils.TokenManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    EditText etEmail, etPassword;
    View tvEmail, tvPassword;
    Button btnLogin, btnGoogle;
    TextView tvSignup, tvPassError, tvEmailError;
    
    private ApiService apiService;
    private static final String TAG = "LoginActivity";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialize API service
        apiService = ApiClient.getApiService(this);
        
        // Check if user is already logged in
        if (TokenManager.isLoggedIn(this)) {
            navigateToMain();
            return;
        }

        initViews();
        setupClickListeners();
    }

    private void initViews() {
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        tvEmail = findViewById(R.id.tvEmail);
        tvPassword = findViewById(R.id.tvPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogle = findViewById(R.id.btnGoogle);
        tvSignup = findViewById(R.id.tvSignup);
        tvPassError = findViewById(R.id.tvPasswordError);
        tvEmailError = findViewById(R.id.tvEmailError);
    }

    private void setupClickListeners() {
        btnLogin.setOnClickListener(v -> performLogin());
        
        btnGoogle.setOnClickListener(v -> {
            // For now, navigate directly to main (Google login not implemented)
            Toast.makeText(this, "Google login not implemented yet", Toast.LENGTH_SHORT).show();
            navigateToMain();
        });

        tvSignup.setOnClickListener(v -> 
            startActivity(new Intent(LoginActivity.this, SignupActivity.class)));
    }

    private void performLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Reset error states
        resetErrorStates();

        // Validate inputs
        if (!validateInputs(email, password)) {
            return;
        }

        // Show loading state
        btnLogin.setEnabled(false);
        btnLogin.setText("Logging in...");

        // Make API call
        LoginRequest loginRequest = new LoginRequest(email, password);
        Call<ApiResponse<AuthResponse>> call = apiService.login(loginRequest);
        
        call.enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<AuthResponse> authResponseApiResponse = response.body();
                    Log.d(TAG, "Login response: " + response.code() + ", body: " + new Gson().toJson(authResponseApiResponse));

                    if (authResponseApiResponse.isSuccess() && authResponseApiResponse.getData() != null) {
                        AuthResponse authResponse = authResponseApiResponse.getData();
                        
                        if (authResponse.getToken() != null && !authResponse.getToken().isEmpty()) {
                            // Login successful - user is verified
                            TokenManager.saveToken(LoginActivity.this, authResponse.getToken());

                            if (authResponse.getUser() != null) {
                                TokenManager.saveUserInfo(LoginActivity.this,
                                        authResponse.getUser().getId(),
                                        authResponse.getUser().getName(),
                                        authResponse.getUser().getEmail());
                            }

                            Toast.makeText(LoginActivity.this, "Login successful!", Toast.LENGTH_SHORT).show();
                            ApiClient.resetClient();
                            navigateToMain();
                        } else {
                            // Unexpected response - no token but success
                            showError("Login failed: Invalid response from server");
                        }
                    } else {
                        // Login failed or requires verification
                        if (response.code() == 422 && authResponseApiResponse.getData() != null) {
                            AuthResponse authResponse = authResponseApiResponse.getData();
                            if (authResponse.getUserId() > 0 || authResponse.requiresVerification()) {
                                // Email verification required - navigate to OTP screen
                                Log.d(TAG, "Email verification required. Starting OtpActivity.");
                                String message = authResponseApiResponse.getMessage() != null ? 
                                    authResponseApiResponse.getMessage() : "Please verify your email first";
                                Toast.makeText(LoginActivity.this, message, Toast.LENGTH_LONG).show();
                                
                                Intent intent = new Intent(LoginActivity.this, OtpActivity.class);
                                intent.putExtra("email", email);
                                intent.putExtra("user_id", authResponse.getUserId());
                                startActivity(intent);
                                finish();
                            } else {
                                // Other error
                                String errorMessage = authResponseApiResponse.getMessage() != null ? 
                                    authResponseApiResponse.getMessage() : "Login failed";
                                showError(errorMessage);
                            }
                        } else {
                            // Other login failure
                            String errorMessage = authResponseApiResponse.getMessage() != null ? 
                                authResponseApiResponse.getMessage() : "Login failed";
                            showError(errorMessage);
                        }
                    }
                } else {
                    // Handle error response
                    String errorMessage = "Login failed";
                    if (response.code() == 401) {
                        errorMessage = "Invalid email or password";
                    } else if (response.code() == 422) {
                        errorMessage = "Please check your credentials";
                    }
                    showError(errorMessage);
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Login");
                
                Log.e(TAG, "Login error: " + t.getMessage());
                showError("Network error. Please check your connection.");
            }
        });
    }

    private boolean validateInputs(String email, String password) {
        boolean hasError = false;

        if (TextUtils.isEmpty(email)) {
            showEmailError("Email is required");
            hasError = true;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showEmailError("Please enter a valid email");
            hasError = true;
        }

        if (TextUtils.isEmpty(password)) {
            showPasswordError("Password is required");
            hasError = true;
        } else if (password.length() < 6) {
            showPasswordError("Password must be at least 6 characters");
            hasError = true;
        }

        return !hasError;
    }

    private void resetErrorStates() {
        tvEmail.setBackgroundColor(Color.parseColor("#BDBDBD"));
        tvPassword.setBackgroundColor(Color.parseColor("#BDBDBD"));
        tvEmailError.setVisibility(View.GONE);
        tvPassError.setVisibility(View.GONE);
    }

    private void showEmailError(String message) {
        tvEmail.setBackgroundColor(Color.RED);
        tvEmailError.setText(message);
        tvEmailError.setVisibility(View.VISIBLE);
    }

    private void showPasswordError(String message) {
        tvPassword.setBackgroundColor(Color.RED);
        tvPassError.setText(message);
        tvPassError.setVisibility(View.VISIBLE);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    private void navigateToMain() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        finish();
    }
}
