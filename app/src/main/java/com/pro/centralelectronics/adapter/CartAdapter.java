package com.pro.centralelectronics.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.pro.centralelectronics.R;
import com.pro.centralelectronics.model.CartItem;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private Context context;
    private List<CartItem> cartList;
    private Runnable onCartChange; // callback for total update

    public CartAdapter(Context context, List<CartItem> cartList, Runnable onCartChange) {
        this.context = context;
        this.cartList = cartList;
        this.onCartChange = onCartChange;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = cartList.get(position);

        Glide.with(context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_product)
                .error(R.drawable.ic_product)
                .into(holder.imgProduct);

        holder.txtName.setText(item.name);
        holder.txtPrice.setText(String.format(Locale.US, "€%.2f", item.price));
        holder.txtQty.setText(String.valueOf(item.quantity));

        // Plus button
        holder.btnPlus.setOnClickListener(v -> {
            item.quantity++;
            notifyItemChanged(position);
            onCartChange.run();
        });

        // Minus button
        holder.btnMinus.setOnClickListener(v -> {
            if(item.quantity > 1){
                item.quantity--;
                notifyItemChanged(position);
                onCartChange.run();
            }
        });

        // Delete button
        holder.btnDelete.setOnClickListener(v -> {
            cartList.remove(position);
            notifyItemRemoved(position);
            notifyItemRangeChanged(position, cartList.size());
            onCartChange.run();
        });
    }

    @Override
    public int getItemCount() {
        return cartList.size();
    }

    static class CartViewHolder extends RecyclerView.ViewHolder {

        ImageView imgProduct, btnDelete;
        TextView txtName, txtPrice, txtQty;
        MaterialButton btnPlus, btnMinus;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            imgProduct = itemView.findViewById(R.id.imgProduct);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            txtName = itemView.findViewById(R.id.txtName);
            txtPrice = itemView.findViewById(R.id.txtPrice);
            txtQty = itemView.findViewById(R.id.txtQty);
            btnPlus = itemView.findViewById(R.id.btnPlus);
            btnMinus = itemView.findViewById(R.id.btnMinus);
        }
    }
}