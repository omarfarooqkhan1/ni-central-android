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
import com.pro.centralelectronics.model.ErrorResponse;
import com.pro.centralelectronics.model.RegisterRequest;
import com.pro.centralelectronics.network.ApiClient;
import com.pro.centralelectronics.network.ApiService;
import com.pro.centralelectronics.utils.TokenManager;

import java.io.IOException;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SignupActivity extends AppCompatActivity {

  EditText tvEmail, tvPassword,tvFullName;

  View viewEmail, viewPassword,viewFullName;

  Button btnSignup, btnGoogle;

  TextView txtPassError, txtEmailError, txtNameError;

  private ApiService apiService;
  private static final String TAG = "SignupActivity";

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_signup);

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
    tvEmail = findViewById(R.id.tvEmail);
    tvPassword = findViewById(R.id.tvPassword);
    tvFullName = findViewById(R.id.tvFullName);

    viewEmail = findViewById(R.id.viewEmail);
    viewPassword = findViewById(R.id.viewPassword);
    viewFullName = findViewById(R.id.viewFullName);

    btnSignup = findViewById(R.id.btnSignUp);
    btnGoogle = findViewById(R.id.btnGoogleSign);

    txtPassError = findViewById(R.id.txtPasswordError);
    txtEmailError = findViewById(R.id.txtEmailError);
    txtNameError  = findViewById(R.id.txtNameError);
  }

  private void setupClickListeners() {
    btnSignup.setOnClickListener(v -> performRegistration());

    btnGoogle.setOnClickListener(v -> {
      // For now, navigate directly to main (Google signup not implemented)
      Toast.makeText(this, "Google signup not implemented yet", Toast.LENGTH_SHORT).show();
      navigateToMain();
    });
  }

  private void performRegistration() {
    String email = tvEmail.getText().toString().trim();
    String password = tvPassword.getText().toString().trim();
    String name = tvFullName.getText().toString().trim();

    // Reset error states
    resetErrorStates();

    // Validate inputs
    if (!validateInputs(email, password, name)) {
      return;
    }

    // Show loading state
    btnSignup.setEnabled(false);
    btnSignup.setText("Creating Account...");

    // Make API call
    RegisterRequest registerRequest = new RegisterRequest(name, email, password, password);
    Call<ApiResponse<AuthResponse>> call = apiService.register(registerRequest);

    call.enqueue(new Callback<ApiResponse<AuthResponse>>() {
      @Override
      public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
        btnSignup.setEnabled(true);
        btnSignup.setText("Sign Up");

        if (response.isSuccessful() && response.body() != null) {
          ApiResponse<AuthResponse> apiResponse = response.body();
          Log.d(TAG, "ApiResponse: " + new Gson().toJson(apiResponse));

          if (apiResponse.isSuccess() && apiResponse.getData() != null) {
            AuthResponse authResponse = apiResponse.getData();
            
            // Check if we have a token (registration complete)
            if (authResponse.getToken() != null && !authResponse.getToken().isEmpty() && authResponse.getUser() != null) {
              // Registration complete with token - user is verified
              Log.d(TAG, "Registration complete with token. Navigating to MainActivity.");
              TokenManager.saveToken(SignupActivity.this, authResponse.getToken());
              TokenManager.saveUserInfo(SignupActivity.this, authResponse.getUser().getId(), authResponse.getUser().getName(), authResponse.getUser().getEmail());
              navigateToMain();
            } else if (authResponse.getUserId() > 0 || authResponse.requiresVerification()) {
              // Registration successful but OTP verification required
              Log.d(TAG, "Registration successful. OTP verification required. Starting OtpActivity.");
              String message = (apiResponse.getMessage() != null) ? apiResponse.getMessage() : "Account created! Please check your email for verification.";
              Toast.makeText(SignupActivity.this, message, Toast.LENGTH_LONG).show();
              Intent intent = new Intent(SignupActivity.this, OtpActivity.class);
              intent.putExtra("email", email);
              intent.putExtra("user_id", authResponse.getUserId());
              startActivity(intent);
              finish();
            } else {
              // Unexpected response format
              Log.w(TAG, "Unexpected response format from server");
              showError("Unexpected response from server. Please try again.");
            }
          } else {
            // Handle API error response
            String errorMessage = apiResponse.getMessage() != null ? apiResponse.getMessage() : "Registration failed";
            showError(errorMessage);
          }
        } else {
          // Handle error response
            if (response.errorBody() != null) {
                try {
                    String errorString = response.errorBody().string();
                    ErrorResponse errorResponse = new Gson().fromJson(errorString, ErrorResponse.class);
                    showError(errorResponse.getFirstError());
                } catch (IOException e) {
                    showError("An unexpected error occurred.");
                }
            } else {
                showError("Registration failed");
            }
        }
      }

      @Override
      public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
        btnSignup.setEnabled(true);
        btnSignup.setText("Sign Up");

        Log.e(TAG, "Registration error: " + t.getMessage());
        showError("Network error. Please check your connection.");
      }
    });
  }

  private boolean validateInputs(String email, String password, String name) {
    boolean hasError = false;

    if (TextUtils.isEmpty(email)) {
      showEmailError("Email is required");
      hasError = true;
    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
      showEmailError("Please enter a valid email");
      hasError = true;
    } else if (password.length() < 6) {
      showPasswordError("Password must be at least 6 characters");
      hasError = true;
    }

    if (TextUtils.isEmpty(name)) {
      showNameError("Full Name is required");
      hasError = true;
    } else if (name.length() < 2) {
      showNameError("Name must be at least 2 characters");
      hasError = true;
    }

    return !hasError;
  }

  private void resetErrorStates() {
    viewEmail.setBackgroundColor(Color.parseColor("#BDBDBD"));
    viewPassword.setBackgroundColor(Color.parseColor("#BDBDBD"));
    viewFullName.setBackgroundColor(Color.parseColor("#BDBDBD"));
    txtEmailError.setVisibility(View.GONE);
    txtPassError.setVisibility(View.GONE);
    txtNameError.setVisibility(View.GONE);
  }

  private void showEmailError(String message) {
    viewEmail.setBackgroundColor(Color.RED);
    txtEmailError.setText(message);
    txtEmailError.setVisibility(View.VISIBLE);
  }

  private void showPasswordError(String message) {
    viewPassword.setBackgroundColor(Color.RED);
    txtPassError.setText(message);
    txtPassError.setVisibility(View.VISIBLE);
  }

  private void showNameError(String message) {
    viewFullName.setBackgroundColor(Color.RED);
    txtNameError.setText(message);
    txtNameError.setVisibility(View.VISIBLE);
  }

  private void showError(String message) {
    Toast.makeText(this, message, Toast.LENGTH_LONG).show();
  }

  private void navigateToMain() {
    startActivity(new Intent(SignupActivity.this, MainActivity.class));
    finish();
  }
}
