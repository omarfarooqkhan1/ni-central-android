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
import com.pro.centralelectronics.model.CategoryModel;

import java.util.ArrayList;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

  Context context;
  ArrayList<CategoryModel> list;

  public CategoryAdapter(Context context, ArrayList<CategoryModel> list) {
    this.context = context;
    this.list = list;
  }

  @NonNull
  @Override
  public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
    View view = LayoutInflater.from(context).inflate(R.layout.item_category, parent, false);
    return new ViewHolder(view);
  }

  @Override
  public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
    CategoryModel model = list.get(position);

    Glide.with(context)
        .load(model.getImageUrl())
        .placeholder(R.drawable.ic_launcher_foreground)
        .error(R.drawable.ic_launcher_foreground)
        .centerCrop()
        .into(holder.image);

    holder.text.setText(model.getName());

    holder.itemView.setOnClickListener(
        v -> {
          Intent intent = new Intent(context, ProductListActivity.class);
          intent.putExtra("category", model.getName()); // category bhejo
          context.startActivity(intent);
        });
  }

  @Override
  public int getItemCount() {
    return list.size();
  }

  static class ViewHolder extends RecyclerView.ViewHolder {

    ImageView image;
    TextView text;

    public ViewHolder(@NonNull View itemView) {
      super(itemView);
      image = itemView.findViewById(R.id.img);
      text = itemView.findViewById(R.id.txt);
    }
  }
}
