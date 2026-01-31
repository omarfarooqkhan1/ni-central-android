package com.pro.centralelectronics;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

public class StartShopingActivity extends AppCompatActivity {

  ImageView backArrow, cartImage, logo;
  Button startShopping;

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    setContentView(R.layout.activity_strat_shoping);

    backArrow = findViewById(R.id.backArrow);
    logo = findViewById(R.id.logo);
    cartImage = findViewById(R.id.cartImage);
    startShopping = findViewById(R.id.startShopping);

    backArrow.setOnClickListener(v -> finish());

    startShopping.setOnClickListener(
        v -> {
          Intent intent = new Intent(StartShopingActivity.this, ProductListActivity.class);
          intent.putExtra("FROM", "START");
          startActivity(intent);
        });
  }
}
