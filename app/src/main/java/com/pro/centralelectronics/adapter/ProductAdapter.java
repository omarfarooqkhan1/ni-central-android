package com.pro.centralelectronics.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.pro.centralelectronics.ProductListActivity;
import com.pro.centralelectronics.R;
import com.pro.centralelectronics.model.ProductModel;

import java.util.ArrayList;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {

  Context context;
  ArrayList<ProductModel> list;

  public ProductAdapter(Context context, ArrayList<ProductModel> list) {
    this.context = context;
    this.list = list;
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    View view = LayoutInflater.from(context).inflate(R.layout.item_product, parent, false);
    return new ViewHolder(view);
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    ProductModel model = list.get(position);

    Glide.with(context).load(model.getImageUrl()).centerCrop().into(holder.image);

    holder.title.setText(model.getTitle());
    holder.name.setText(model.getName());
    holder.rating.setText(model.getRating());
    holder.price.setText(model.getPrice());

    holder.itemView.setOnClickListener(
        v -> {
          Intent intent = new Intent(context, ProductListActivity.class);
          context.startActivity(intent);
        });
  }

  @Override
  public int getItemCount() {
    return list.size();
  }

  static class ViewHolder extends RecyclerView.ViewHolder {

    ImageView image;
    TextView title, name, rating, price;

    public ViewHolder(@NonNull View itemView) {
      super(itemView);
      image = itemView.findViewById(R.id.productImage);
      title = itemView.findViewById(R.id.productTitle);
      name = itemView.findViewById(R.id.productName);
      rating = itemView.findViewById(R.id.productRating);
      price = itemView.findViewById(R.id.productPrice);
    }
  }
}
