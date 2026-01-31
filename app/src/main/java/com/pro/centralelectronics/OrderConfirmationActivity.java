package com.pro.centralelectronics;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OrderConfirmationActivity extends AppCompatActivity {

    private TextView tvOrderNumber, tvOrderDate, tvPaymentMethod, tvTotalAmount;
    private TextView tvBankIban, tvBankReference, tvShippingAddress;
    private MaterialCardView cardBankDetails;
    private MaterialButton btnViewOrders, btnContinueShopping;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirmation);

        initViews();
        setupClickListeners();
        displayOrderDetails();
    }

    private void initViews() {
        tvOrderNumber = findViewById(R.id.tvOrderNumber);
        tvOrderDate = findViewById(R.id.tvOrderDate);
        tvPaymentMethod = findViewById(R.id.tvPaymentMethod);
        tvTotalAmount = findViewById(R.id.tvTotalAmount);
        tvBankIban = findViewById(R.id.tvBankIban);
        tvBankReference = findViewById(R.id.tvBankReference);
        tvShippingAddress = findViewById(R.id.tvShippingAddress);
        cardBankDetails = findViewById(R.id.cardBankDetails);
        btnViewOrders = findViewById(R.id.btnViewOrders);
        btnContinueShopping = findViewById(R.id.btnContinueShopping);
    }

    private void setupClickListeners() {
        btnViewOrders.setOnClickListener(v -> {
            Intent intent = new Intent(OrderConfirmationActivity.this, OrderHistoryActivity.class);
            startActivity(intent);
            finish();
        });

        btnContinueShopping.setOnClickListener(v -> {
            Intent intent = new Intent(OrderConfirmationActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void displayOrderDetails() {
        // Get order details from intent
        Intent intent = getIntent();
        String orderNumber = intent.getStringExtra("order_number");
        String paymentMethod = intent.getStringExtra("payment_method");
        String totalAmount = intent.getStringExtra("total_amount");
        String shippingAddress = intent.getStringExtra("shipping_address");
        String bankIban = intent.getStringExtra("bank_iban");
        String bankReference = intent.getStringExtra("bank_reference");

        // Set order details
        if (orderNumber != null) {
            tvOrderNumber.setText("#" + orderNumber);
        }

        // Set current date
        SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        tvOrderDate.setText(dateFormat.format(new Date()));

        // Set payment method
        if (paymentMethod != null) {
            String displayPaymentMethod = "";
            switch (paymentMethod) {
                case "bank_transfer":
                    displayPaymentMethod = "Bank Transfer";
                    cardBankDetails.setVisibility(View.VISIBLE);
                    break;
                case "card":
                    displayPaymentMethod = "Card Payment";
                    break;
                case "paypal":
                    displayPaymentMethod = "PayPal";
                    break;
                default:
                    displayPaymentMethod = paymentMethod;
            }
            tvPaymentMethod.setText(displayPaymentMethod);
        }

        // Set total amount
        if (totalAmount != null) {
            tvTotalAmount.setText(totalAmount);
        }

        // Set shipping address
        if (shippingAddress != null) {
            tvShippingAddress.setText(shippingAddress);
        }

        // Set bank details if bank transfer
        if ("bank_transfer".equals(paymentMethod)) {
            if (bankIban != null) {
                tvBankIban.setText("IBAN: " + bankIban);
            }
            if (bankReference != null) {
                tvBankReference.setText("Reference: " + bankReference);
            }
        }
    }

    @Override
    public void onBackPressed() {
        // Prevent going back to checkout
        Intent intent = new Intent(OrderConfirmationActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }
}