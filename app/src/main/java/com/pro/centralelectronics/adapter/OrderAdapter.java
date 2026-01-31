package com.pro.centralelectronics.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.pro.centralelectronics.R;
import com.pro.centralelectronics.model.Order;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

    private Context context;
    private List<Order> orderList;
    private OnOrderClickListener listener;

    public interface OnOrderClickListener {
        void onOrderClick(Order order);
    }

    public OrderAdapter(Context context, List<Order> orderList, OnOrderClickListener listener) {
        this.context = context;
        this.orderList = orderList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new OrderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order order = orderList.get(position);
        holder.bind(order);
    }

    @Override
    public int getItemCount() {
        return orderList.size();
    }

    class OrderViewHolder extends RecyclerView.ViewHolder {
        private TextView tvOrderNumber, tvOrderDate, tvOrderStatus, tvOrderItems;
        private TextView tvPaymentMethod, tvTotalAmount;
        private MaterialButton btnViewDetails;

        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            
            tvOrderNumber = itemView.findViewById(R.id.tvOrderNumber);
            tvOrderDate = itemView.findViewById(R.id.tvOrderDate);
            tvOrderStatus = itemView.findViewById(R.id.tvOrderStatus);
            tvOrderItems = itemView.findViewById(R.id.tvOrderItems);
            tvPaymentMethod = itemView.findViewById(R.id.tvPaymentMethod);
            tvTotalAmount = itemView.findViewById(R.id.tvTotalAmount);
            btnViewDetails = itemView.findViewById(R.id.btnViewDetails);
        }

        public void bind(Order order) {
            // Set order number
            tvOrderNumber.setText("#" + order.getOrderNumber());
            
            // Set order date
            SimpleDateFormat dateFormat = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
            try {
                // For now, use current date - in a real app, parse order.getCreatedAt()
                tvOrderDate.setText(dateFormat.format(new Date()));
            } catch (Exception e) {
                tvOrderDate.setText(dateFormat.format(new Date()));
            }
            
            // Set order status
            String status = order.getStatus();
            tvOrderStatus.setText(capitalizeFirst(status));
            setStatusBackground(tvOrderStatus, status);
            
            // Set order items summary
            if (order.getItems() != null && !order.getItems().isEmpty()) {
                int itemCount = 0;
                StringBuilder itemsText = new StringBuilder();
                
                for (Order.OrderItem item : order.getItems()) {
                    itemCount += item.getQuantity();
                    if (itemsText.length() > 0) {
                        itemsText.append(", ");
                    }
                    itemsText.append(item.getProductName());
                }
                
                String summary = itemCount + " item" + (itemCount > 1 ? "s" : "") + " • " + itemsText.toString();
                if (summary.length() > 60) {
                    summary = summary.substring(0, 57) + "...";
                }
                tvOrderItems.setText(summary);
            } else {
                tvOrderItems.setText("No items");
            }
            
            // Set payment method
            String paymentMethod = order.getPaymentMethod();
            if (paymentMethod != null) {
                switch (paymentMethod) {
                    case "bank_transfer":
                        tvPaymentMethod.setText("Bank Transfer");
                        break;
                    case "card":
                        tvPaymentMethod.setText("Card Payment");
                        break;
                    case "paypal":
                        tvPaymentMethod.setText("PayPal");
                        break;
                    default:
                        tvPaymentMethod.setText(capitalizeFirst(paymentMethod));
                }
            }
            
            // Set total amount
            tvTotalAmount.setText(String.format(Locale.getDefault(), "€%.2f", order.getTotal()));
            
            // Set click listener
            btnViewDetails.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onOrderClick(order);
                }
            });
        }

        private String capitalizeFirst(String text) {
            if (text == null || text.isEmpty()) return text;
            return text.substring(0, 1).toUpperCase() + text.substring(1).toLowerCase();
        }

        private void setStatusBackground(TextView textView, String status) {
            int backgroundResource;
            switch (status.toLowerCase()) {
                case "processing":
                    backgroundResource = R.drawable.status_processing;
                    break;
                case "confirmed":
                    backgroundResource = R.drawable.status_confirmed;
                    break;
                case "shipped":
                    backgroundResource = R.drawable.status_shipped;
                    break;
                case "delivered":
                    backgroundResource = R.drawable.status_delivered;
                    break;
                case "cancelled":
                    backgroundResource = R.drawable.status_cancelled;
                    break;
                case "pending":
                    backgroundResource = R.drawable.status_pending;
                    break;
                default:
                    backgroundResource = R.drawable.status_pending;
            }
            textView.setBackgroundResource(backgroundResource);
        }
    }
}