package com.pro.centralelectronics.model;

import com.google.gson.annotations.SerializedName;

public class OrderRequest {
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
    
    @SerializedName("payment_method")
    private String paymentMethod;
    
    @SerializedName("notes")
    private String notes;
    
    // Payment method specific fields
    @SerializedName("card_number")
    private String cardNumber;
    
    @SerializedName("card_holder_name")
    private String cardHolderName;
    
    @SerializedName("card_expiry")
    private String cardExpiry;
    
    @SerializedName("card_cvv")
    private String cardCvv;
    
    @SerializedName("paypal_username")
    private String paypalUsername;

    @SerializedName("cart_items")
    private java.util.List<CartItemRequest> cartItems;

    // Constructor
    public OrderRequest() {}

    // Getters and Setters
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

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCardNumber() { return cardNumber; }
    public void setCardNumber(String cardNumber) { this.cardNumber = cardNumber; }

    public String getCardHolderName() { return cardHolderName; }
    public void setCardHolderName(String cardHolderName) { this.cardHolderName = cardHolderName; }

    public String getCardExpiry() { return cardExpiry; }
    public void setCardExpiry(String cardExpiry) { this.cardExpiry = cardExpiry; }

    public String getCardCvv() { return cardCvv; }
    public void setCardCvv(String cardCvv) { this.cardCvv = cardCvv; }

    public String getPaypalUsername() { return paypalUsername; }
    public void setPaypalUsername(String paypalUsername) { this.paypalUsername = paypalUsername; }

    public java.util.List<CartItemRequest> getCartItems() { return cartItems; }
    public void setCartItems(java.util.List<com.pro.centralelectronics.model.CartItem> cartItems) {
        this.cartItems = new java.util.ArrayList<>();
        for (com.pro.centralelectronics.model.CartItem item : cartItems) {
            CartItemRequest cartItemRequest = new CartItemRequest();
            cartItemRequest.setProductId(item.productId);
            cartItemRequest.setQuantity(item.quantity);
            cartItemRequest.setPrice(item.price);
            this.cartItems.add(cartItemRequest);
        }
    }

    // Inner class for cart item request
    public static class CartItemRequest {
        @SerializedName("product_id")
        private int productId;
        
        @SerializedName("quantity")
        private int quantity;
        
        @SerializedName("price")
        private double price;

        public int getProductId() { return productId; }
        public void setProductId(int productId) { this.productId = productId; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getPrice() { return price; }
        public void setPrice(double price) { this.price = price; }
    }
}