package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class Order {
    @SerializedName("id")
    private int id;
    
    @SerializedName("order_number")
    private String orderNumber;
    
    @SerializedName("status")
    private String status;
    
    @SerializedName("payment_status")
    private String paymentStatus;
    
    @SerializedName("payment_method")
    private String paymentMethod;
    
    @SerializedName("total")
    private double total;
    
    @SerializedName("subtotal")
    private double subtotal;
    
    @SerializedName("shipping")
    private double shipping;
    
    @SerializedName("tax")
    private double tax;
    
    @SerializedName("shipping_name")
    private String shippingName;
    
    @SerializedName("shipping_email")
    private String shippingEmail;
    
    @SerializedName("shipping_phone")
    private String shippingPhone;
    
    @SerializedName("shipping_address")
    private String shippingAddress;
    
    @SerializedName("shipping_city")
    private String shippingCity;
    
    @SerializedName("shipping_state")
    private String shippingState;
    
    @SerializedName("shipping_postal_code")
    private String shippingPostalCode;
    
    @SerializedName("shipping_country")
    private String shippingCountry;
    
    @SerializedName("items")
    private List<OrderItem> items;
    
    @SerializedName("created_at")
    private String createdAt;
    
    @SerializedName("updated_at")
    private String updatedAt;

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getOrderNumber() { return orderNumber; }
    public void setOrderNumber(String orderNumber) { this.orderNumber = orderNumber; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getShipping() { return shipping; }
    public void setShipping(double shipping) { this.shipping = shipping; }

    public double getTax() { return tax; }
    public void setTax(double tax) { this.tax = tax; }

    public String getShippingName() { return shippingName; }
    public void setShippingName(String shippingName) { this.shippingName = shippingName; }

    public String getShippingEmail() { return shippingEmail; }
    public void setShippingEmail(String shippingEmail) { this.shippingEmail = shippingEmail; }

    public String getShippingPhone() { return shippingPhone; }
    public void setShippingPhone(String shippingPhone) { this.shippingPhone = shippingPhone; }

    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }

    public String getShippingCity() { return shippingCity; }
    public void setShippingCity(String shippingCity) { this.shippingCity = shippingCity; }

    public String getShippingState() { return shippingState; }
    public void setShippingState(String shippingState) { this.shippingState = shippingState; }

    public String getShippingPostalCode() { return shippingPostalCode; }
    public void setShippingPostalCode(String shippingPostalCode) { this.shippingPostalCode = shippingPostalCode; }

    public String getShippingCountry() { return shippingCountry; }
    public void setShippingCountry(String shippingCountry) { this.shippingCountry = shippingCountry; }

    public List<OrderItem> getItems() { return items; }
    public void setItems(List<OrderItem> items) { this.items = items; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    // Inner class for Order Items
    public static class OrderItem {
        @SerializedName("id")
        private int id;
        
        @SerializedName("product_id")
        private int productId;
        
        @SerializedName("product_name")
        private String productName;
        
        @SerializedName("price")
        private double price;
        
        @SerializedName("quantity")
        private int quantity;
        
        @SerializedName("subtotal")
        private double subtotal;
        
        @SerializedName("product")
        private Product product;

        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public int getProductId() { return productId; }
        public void setProductId(int productId) { this.productId = productId; }

        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getSubtotal() { return subtotal; }
        public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

        public Product getProduct() { return product; }
        public void setProduct(Product product) { this.product = product; }
    }

    // Simple Product class for order items
    public static class Product {
        @SerializedName("id")
        private int id;
        
        @SerializedName("name")
        private String name;
        
        @SerializedName("image")
        private String image;
        
        @SerializedName("images")
        private List<String> images;

        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }

        public String getName() { return name; }
        public void setName(String name) { this.name = name; }

        public String getImage() { return image; }
        public void setImage(String image) { this.image = image; }

        public List<String> getImages() { return images; }
        public void setImages(List<String> images) { this.images = images; }
        
        public String getFirstImage() {
            if (image != null && !image.isEmpty()) {
                return image;
            }
            if (images != null && !images.isEmpty()) {
                return images.get(0);
            }
            return null;
        }
    }
}