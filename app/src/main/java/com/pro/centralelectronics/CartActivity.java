package com.pro.centralelectronics;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.pro.centralelectronics.adapter.CartAdapter;
import com.pro.centralelectronics.model.CartItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartActivity extends AppCompatActivity {

  RecyclerView cartRecycler;
  public static CartAdapter cartAdapter;
  public static List<CartItem> cartList = new ArrayList<>();
  TextView txtTotal;
  ImageView btnBack;
  MaterialButton btnCheckout;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_cart);

    btnBack = findViewById(R.id.btnBack);
    btnCheckout = findViewById(R.id.btnCheckout);

    btnBack.setOnClickListener(v -> finish());

    btnCheckout.setOnClickListener(v -> {
        startActivity(new Intent(CartActivity.this, CheckoutActivity.class));
    });

    cartRecycler = findViewById(R.id.cartRecycler);
    txtTotal = findViewById(R.id.txtTotal);

    cartAdapter = new CartAdapter(this, cartList, this::updateTotal);
    cartRecycler.setLayoutManager(new LinearLayoutManager(this));
    cartRecycler.setAdapter(cartAdapter);

    updateTotal();
  }

  private void updateTotal() {

    if (cartList.isEmpty()) {
      Intent intent = new Intent(CartActivity.this, StartShopingActivity.class);
      intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
      startActivity(intent);
      finish();
      return;
    }

    double total = 0;
    for (CartItem item : cartList) {
      total += item.price * item.quantity;
    }

    String formatted = String.format(Locale.US, "%.2f", total);
    txtTotal.setText("€" + formatted);
  }
}
