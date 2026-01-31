package com.pro.centralelectronics;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.gson.Gson;
import com.pro.centralelectronics.model.ApiResponse;
import com.pro.centralelectronics.model.CartItem;
import com.pro.centralelectronics.model.Order;
import com.pro.centralelectronics.model.OrderRequest;
import com.pro.centralelectronics.network.ApiClient;
import com.pro.centralelectronics.network.ApiService;
import com.pro.centralelectronics.utils.TokenManager;

import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {

    private static final String TAG = "CheckoutActivity";
    
    // UI Components
    private EditText etShippingName, etShippingPhone, etShippingAddress, etShippingCity, 
                     etShippingState, etShippingPostalCode;
    private Spinner spinnerShippingCountry;
    private EditText etCardNumber, etCardHolderName, etCardExpiry, etCardCvv, etPaypalUsername;
    private TextView txtOrderSummary, txtTotalAmount, tvIban, tvReference;
    private RadioGroup rgPaymentMethod;
    private LinearLayout llCardFields, llPaypalFields, llBankTransferFields;
    private MaterialButton btnPlaceOrder;
    private ImageView btnBack;

    private String selectedPaymentMethod = "bank_transfer"; // Default option
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        // Initialize API service
        apiService = ApiClient.getApiService(this);

        initViews();
        setupCountrySpinner();
        setupListeners();
        updateOrderSummary();
        prefillUserInfo();
        generateUniqueReference(); // Generate initial reference
    }

    private void initViews() {
        // Address fields
        etShippingName = findViewById(R.id.etShippingName);
        etShippingPhone = findViewById(R.id.etShippingPhone);
        etShippingAddress = findViewById(R.id.etShippingAddress);
        etShippingCity = findViewById(R.id.etShippingCity);
        etShippingState = findViewById(R.id.etShippingState);
        etShippingPostalCode = findViewById(R.id.etShippingPostalCode);
        spinnerShippingCountry = findViewById(R.id.spinnerShippingCountry);
        
        // Payment fields
        etCardNumber = findViewById(R.id.etCardNumber);
        etCardHolderName = findViewById(R.id.etCardHolderName);
        etCardExpiry = findViewById(R.id.etCardExpiry);
        etCardCvv = findViewById(R.id.etCardCvv);
        etPaypalUsername = findViewById(R.id.etPaypalUsername);
        
        // Other UI components
        txtOrderSummary = findViewById(R.id.txtOrderSummary);
        txtTotalAmount = findViewById(R.id.txtTotalAmount);
        tvIban = findViewById(R.id.tvIban);
        tvReference = findViewById(R.id.tvReference);
        rgPaymentMethod = findViewById(R.id.rgPaymentMethod);
        llCardFields = findViewById(R.id.llCardFields);
        llPaypalFields = findViewById(R.id.llPaypalFields);
        llBankTransferFields = findViewById(R.id.llBankTransferFields);
        btnPlaceOrder = findViewById(R.id.btnPlaceOrder);
        btnBack = findViewById(R.id.btnBack);
    }

    private void setupCountrySpinner() {
        String[] countries = {
            "Afghanistan", "Albania", "Algeria", "Andorra", "Angola", "Antigua and Barbuda", 
            "Argentina", "Armenia", "Australia", "Austria", "Azerbaijan", "Bahamas", "Bahrain", 
            "Bangladesh", "Barbados", "Belarus", "Belgium", "Belize", "Benin", "Bhutan", 
            "Bolivia", "Bosnia and Herzegovina", "Botswana", "Brazil", "Brunei", "Bulgaria", 
            "Burkina Faso", "Burundi", "Cabo Verde", "Cambodia", "Cameroon", "Canada", 
            "Central African Republic", "Chad", "Chile", "China", "Colombia", "Comoros", 
            "Congo", "Costa Rica", "Croatia", "Cuba", "Cyprus", "Czech Republic", 
            "Democratic Republic of the Congo", "Denmark", "Djibouti", "Dominica", 
            "Dominican Republic", "Ecuador", "Egypt", "El Salvador", "Equatorial Guinea", 
            "Eritrea", "Estonia", "Eswatini", "Ethiopia", "Fiji", "Finland", "France", 
            "Gabon", "Gambia", "Georgia", "Germany", "Ghana", "Greece", "Grenada", 
            "Guatemala", "Guinea", "Guinea-Bissau", "Guyana", "Haiti", "Honduras", 
            "Hungary", "Iceland", "India", "Indonesia", "Iran", "Iraq", "Ireland", 
            "Israel", "Italy", "Ivory Coast", "Jamaica", "Japan", "Jordan", "Kazakhstan", 
            "Kenya", "Kiribati", "Kuwait", "Kyrgyzstan", "Laos", "Latvia", "Lebanon", 
            "Lesotho", "Liberia", "Libya", "Liechtenstein", "Lithuania", "Luxembourg", 
            "Madagascar", "Malawi", "Malaysia", "Maldives", "Mali", "Malta", "Marshall Islands", 
            "Mauritania", "Mauritius", "Mexico", "Micronesia", "Moldova", "Monaco", 
            "Mongolia", "Montenegro", "Morocco", "Mozambique", "Myanmar", "Namibia", 
            "Nauru", "Nepal", "Netherlands", "New Zealand", "Nicaragua", "Niger", 
            "Nigeria", "North Korea", "North Macedonia", "Norway", "Oman", "Pakistan", 
            "Palau", "Palestine", "Panama", "Papua New Guinea", "Paraguay", "Peru", 
            "Philippines", "Poland", "Portugal", "Qatar", "Romania", "Russia", "Rwanda", 
            "Saint Kitts and Nevis", "Saint Lucia", "Saint Vincent and the Grenadines", 
            "Samoa", "San Marino", "Sao Tome and Principe", "Saudi Arabia", "Senegal", 
            "Serbia", "Seychelles", "Sierra Leone", "Singapore", "Slovakia", "Slovenia", 
            "Solomon Islands", "Somalia", "South Africa", "South Korea", "South Sudan", 
            "Spain", "Sri Lanka", "Sudan", "Suriname", "Sweden", "Switzerland", "Syria", 
            "Taiwan", "Tajikistan", "Tanzania", "Thailand", "Timor-Leste", "Togo", 
            "Tonga", "Trinidad and Tobago", "Tunisia", "Turkey", "Turkmenistan", "Tuvalu", 
            "Uganda", "Ukraine", "United Arab Emirates", "United Kingdom", "United States", 
            "Uruguay", "Uzbekistan", "Vanuatu", "Vatican City", "Venezuela", "Vietnam", 
            "Yemen", "Zambia", "Zimbabwe"
        };
        
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, 
            android.R.layout.simple_spinner_item, countries);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerShippingCountry.setAdapter(adapter);
        
        // Set Ireland as default (index 76 in alphabetical order)
        int irelandIndex = java.util.Arrays.asList(countries).indexOf("Ireland");
        if (irelandIndex != -1) {
            spinnerShippingCountry.setSelection(irelandIndex);
        }
    }

    private void setupListeners() {
        btnBack.setOnClickListener(v -> finish());

        rgPaymentMethod.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.rbBankTransfer) {
                selectedPaymentMethod = "bank_transfer";
                llBankTransferFields.setVisibility(View.VISIBLE);
                llCardFields.setVisibility(View.GONE);
                llPaypalFields.setVisibility(View.GONE);
                generateUniqueReference(); // Generate new reference for this order
            } else if (checkedId == R.id.rbCardPayment) {
                selectedPaymentMethod = "card";
                llBankTransferFields.setVisibility(View.GONE);
                llCardFields.setVisibility(View.VISIBLE);
                llPaypalFields.setVisibility(View.GONE);
            } else if (checkedId == R.id.rbPaypal) {
                selectedPaymentMethod = "paypal";
                llBankTransferFields.setVisibility(View.GONE);
                llCardFields.setVisibility(View.GONE);
                llPaypalFields.setVisibility(View.VISIBLE);
            }
        });

        // Format card number input
        etCardNumber.addTextChangedListener(new TextWatcher() {
            private boolean isFormatting = false;
            
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isFormatting) return;
                
                isFormatting = true;
                String text = s.toString().replaceAll("\\s", "");
                StringBuilder formatted = new StringBuilder();
                
                for (int i = 0; i < text.length(); i++) {
                    if (i > 0 && i % 4 == 0) {
                        formatted.append(" ");
                    }
                    formatted.append(text.charAt(i));
                }
                
                s.replace(0, s.length(), formatted.toString());
                isFormatting = false;
            }
        });

        // Format card expiry input (MM/YY) - Simple and working approach
        etCardExpiry.addTextChangedListener(new TextWatcher() {
            private boolean isUpdating = false;
            
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                if (isUpdating) return;
                
                isUpdating = true;
                
                // Get only digits
                String digits = s.toString().replaceAll("\\D", "");
                
                // Limit to 4 digits
                if (digits.length() > 4) {
                    digits = digits.substring(0, 4);
                }
                
                // Format based on length
                String formatted = "";
                if (digits.length() == 0) {
                    formatted = "";
                } else if (digits.length() <= 2) {
                    formatted = digits;
                } else {
                    formatted = digits.substring(0, 2) + "/" + digits.substring(2);
                }
                
                // Set the formatted text
                etCardExpiry.setText(formatted);
                etCardExpiry.setSelection(formatted.length());
                
                isUpdating = false;
            }
        });

        btnPlaceOrder.setOnClickListener(v -> {
            if (validateInputs()) {
                placeOrder();
            }
        });
    }

    private void prefillUserInfo() {
        // Pre-fill user name and email from TokenManager
        String userName = TokenManager.getUserName(this);
        String userEmail = TokenManager.getUserEmail(this);
        
        if (!TextUtils.isEmpty(userName)) {
            etShippingName.setText(userName);
        }
    }

    private void updateOrderSummary() {
        if (CartActivity.cartList == null || CartActivity.cartList.isEmpty()) {
            txtOrderSummary.setText("No items in cart");
            txtTotalAmount.setText("Total: €0.00");
            btnPlaceOrder.setEnabled(false);
            return;
        }

        int itemCount = 0;
        double totalAmount = 0.0;

        for (CartItem item : CartActivity.cartList) {
            itemCount += item.quantity;
            totalAmount += item.quantity * item.price;
        }

        txtOrderSummary.setText(String.format(Locale.US, "%d items", itemCount));
        txtTotalAmount.setText(String.format(Locale.US, "Total: €%.2f", totalAmount));
        btnPlaceOrder.setEnabled(true);
    }

    private void generateUniqueReference() {
        // Generate a unique reference number for bank transfer
        long timestamp = System.currentTimeMillis();
        int userId = TokenManager.getUserId(this);
        String reference = String.format("CE-%d-%06d", 
            java.util.Calendar.getInstance().get(java.util.Calendar.YEAR),
            (timestamp % 1000000) + (userId > 0 ? userId : 1));
        tvReference.setText(reference);
    }

    private boolean validateInputs() {
        // Validate shipping address
        if (TextUtils.isEmpty(etShippingName.getText().toString().trim())) {
            etShippingName.setError("Name is required");
            etShippingName.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(etShippingPhone.getText().toString().trim())) {
            etShippingPhone.setError("Phone number is required");
            etShippingPhone.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(etShippingAddress.getText().toString().trim())) {
            etShippingAddress.setError("Address is required");
            etShippingAddress.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(etShippingCity.getText().toString().trim())) {
            etShippingCity.setError("City is required");
            etShippingCity.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(etShippingState.getText().toString().trim())) {
            etShippingState.setError("State is required");
            etShippingState.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(etShippingPostalCode.getText().toString().trim())) {
            etShippingPostalCode.setError("Postal code is required");
            etShippingPostalCode.requestFocus();
            return false;
        }

        // Country is selected from spinner, so it's always valid

        // Validate payment method specific fields
        if ("card".equals(selectedPaymentMethod)) {
            String cardNumber = etCardNumber.getText().toString().trim().replaceAll("\\s", "");
            if (TextUtils.isEmpty(cardNumber) || cardNumber.length() < 13) {
                etCardNumber.setError("Valid card number is required");
                etCardNumber.requestFocus();
                return false;
            }

            if (TextUtils.isEmpty(etCardHolderName.getText().toString().trim())) {
                etCardHolderName.setError("Card holder name is required");
                etCardHolderName.requestFocus();
                return false;
            }

            String cardExpiry = etCardExpiry.getText().toString().trim();
            if (TextUtils.isEmpty(cardExpiry) || cardExpiry.length() != 5 || !cardExpiry.contains("/")) {
                etCardExpiry.setError("Valid expiry date is required (MM/YY)");
                etCardExpiry.requestFocus();
                return false;
            }

            String cardCvv = etCardCvv.getText().toString().trim();
            if (TextUtils.isEmpty(cardCvv) || cardCvv.length() < 3) {
                etCardCvv.setError("Valid CVV is required");
                etCardCvv.requestFocus();
                return false;
            }
        } else if ("paypal".equals(selectedPaymentMethod)) {
            if (TextUtils.isEmpty(etPaypalUsername.getText().toString().trim())) {
                etPaypalUsername.setError("PayPal email/username is required");
                etPaypalUsername.requestFocus();
                return false;
            }
        }

        return true;
    }

    private void placeOrder() {
        // Show loading state
        btnPlaceOrder.setEnabled(false);
        btnPlaceOrder.setText("Placing Order...");

        // Create order request
        OrderRequest orderRequest = new OrderRequest();
        
        // Set shipping info
        orderRequest.setShippingName(etShippingName.getText().toString().trim());
        orderRequest.setShippingEmail(TokenManager.getUserEmail(this));
        orderRequest.setShippingPhone(etShippingPhone.getText().toString().trim());
        orderRequest.setShippingAddress(etShippingAddress.getText().toString().trim());
        orderRequest.setShippingCity(etShippingCity.getText().toString().trim());
        orderRequest.setShippingState(etShippingState.getText().toString().trim());
        orderRequest.setShippingPostalCode(etShippingPostalCode.getText().toString().trim());
        orderRequest.setShippingCountry(spinnerShippingCountry.getSelectedItem().toString());
        
        // Set payment method
        orderRequest.setPaymentMethod(selectedPaymentMethod);
        
        // Set payment method specific fields
        if ("card".equals(selectedPaymentMethod)) {
            orderRequest.setCardNumber(etCardNumber.getText().toString().trim().replaceAll("\\s", ""));
            orderRequest.setCardHolderName(etCardHolderName.getText().toString().trim());
            orderRequest.setCardExpiry(etCardExpiry.getText().toString().trim());
            orderRequest.setCardCvv(etCardCvv.getText().toString().trim());
        } else if ("paypal".equals(selectedPaymentMethod)) {
            orderRequest.setPaypalUsername(etPaypalUsername.getText().toString().trim());
        }

        // Convert cart items to the format expected by backend
        orderRequest.setCartItems(CartActivity.cartList);

        // Make API call
        Call<ApiResponse<Order>> call = apiService.createOrder(orderRequest);
        call.enqueue(new Callback<ApiResponse<Order>>() {
            @Override
            public void onResponse(Call<ApiResponse<Order>> call, Response<ApiResponse<Order>> response) {
                btnPlaceOrder.setEnabled(true);
                btnPlaceOrder.setText("Place Order");

                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<Order> apiResponse = response.body();
                    Log.d(TAG, "Order response: " + new Gson().toJson(apiResponse));

                    if (apiResponse.isSuccess() && apiResponse.getData() != null) {
                        Order order = apiResponse.getData();
                        
                        // Show success message
                        String message = apiResponse.getMessage() != null ? 
                            apiResponse.getMessage() : "Order placed successfully!";
                        Toast.makeText(CheckoutActivity.this, message, Toast.LENGTH_LONG).show();
                        
                        // Clear cart
                        CartActivity.cartList.clear();
                        
                        // Navigate to order confirmation screen
                        Intent intent = new Intent(CheckoutActivity.this, OrderConfirmationActivity.class);
                        intent.putExtra("order_number", order.getOrderNumber());
                        intent.putExtra("payment_method", selectedPaymentMethod);
                        intent.putExtra("total_amount", txtTotalAmount.getText().toString());
                        
                        // Build shipping address string
                        String shippingAddress = String.format("%s\n%s, %s %s\n%s", 
                            etShippingAddress.getText().toString().trim(),
                            etShippingCity.getText().toString().trim(),
                            etShippingState.getText().toString().trim(),
                            etShippingPostalCode.getText().toString().trim(),
                            spinnerShippingCountry.getSelectedItem().toString());
                        intent.putExtra("shipping_address", shippingAddress);
                        
                        // Add bank details if bank transfer
                        if ("bank_transfer".equals(selectedPaymentMethod)) {
                            intent.putExtra("bank_iban", tvIban.getText().toString());
                            intent.putExtra("bank_reference", tvReference.getText().toString());
                        }
                        
                        startActivity(intent);
                        finish();
                        
                    } else {
                        String errorMessage = apiResponse.getMessage() != null ? 
                            apiResponse.getMessage() : "Failed to place order";
                        Toast.makeText(CheckoutActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                    }
                } else {
                    // Handle error response
                    String errorMessage = "Failed to place order";
                    if (response.code() == 422) {
                        errorMessage = "Please check your information and try again";
                    } else if (response.code() == 400) {
                        errorMessage = "Cart is empty or invalid";
                    }
                    Toast.makeText(CheckoutActivity.this, errorMessage, Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<Order>> call, Throwable t) {
                btnPlaceOrder.setEnabled(true);
                btnPlaceOrder.setText("Place Order");
                
                Log.e(TAG, "Order placement error: " + t.getMessage());
                Toast.makeText(CheckoutActivity.this, "Network error. Please check your connection.", Toast.LENGTH_LONG).show();
            }
        });
    }
}
