package com.pro.centralelectronics.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import com.bumptech.glide.Glide;
import com.pro.centralelectronics.R;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.pro.centralelectronics.model.StoreItemModel;

import java.util.ArrayList;

public class StoreItemAdapter extends RecyclerView.Adapter<StoreItemAdapter.ItemViewHolder> {

    private Context context;
    private ArrayList<StoreItemModel> itemList;
    private CartListener cartListener;

    // Listener interface
    public interface CartListener {
        void onAddToCart(StoreItemModel item); // item pass kar raha hai
    }

    // Adapter constructor
    public StoreItemAdapter(Context context, ArrayList<StoreItemModel> itemList, CartListener listener) {
        this.context = context;
        this.itemList = itemList;
        this.cartListener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.row_store_item, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        StoreItemModel item = itemList.get(position);

        Glide.with(context)
                .load(item.getImageUrl())
                .placeholder(R.drawable.ic_launcher_foreground)
                .error(R.drawable.ic_launcher_foreground)
                .into(holder.imgItem);

        holder.txtItemTitle.setText(item.getTitle());
        holder.txtItemCategory.setText(item.getCategory());
        holder.txtItemRating.setText("⭐ " + item.getRating() + " (" + item.getReviews() + ")");
        holder.txtItemPrice.setText("€" + item.getPrice());

        // Add to Cart button click
        holder.btnAddCart.setOnClickListener(v -> {
            if(cartListener != null) {
                cartListener.onAddToCart(item); // item pass kar diya
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList.size();
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {

        ImageView imgItem;
        TextView txtItemTitle, txtItemCategory, txtItemRating, txtItemPrice;
        MaterialButton btnAddCart;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);

            imgItem = itemView.findViewById(R.id.imgItem);
            txtItemTitle = itemView.findViewById(R.id.txtItemTitle);
            txtItemCategory = itemView.findViewById(R.id.txtItemCategory);
            txtItemRating = itemView.findViewById(R.id.txtItemRating);
            txtItemPrice = itemView.findViewById(R.id.txtItemPrice);
            btnAddCart = itemView.findViewById(R.id.btnAddCart);
        }
    }
}