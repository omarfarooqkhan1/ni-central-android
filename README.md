# NI Central Electronics - Android App

A comprehensive e-commerce Android application for Central Electronics, featuring user authentication, product browsing, shopping cart, order management, and user settings.

## 📱 Features

### Authentication & User Management
- **User Registration** with email verification via OTP
- **Secure Login** with token-based authentication
- **OTP Verification** for account activation
- **User Settings** with profile management and sign out

### Product & Shopping
- **Product Catalog** with category-based filtering
- **Search Functionality** across all products
- **Shopping Cart** with add/remove/update quantities
- **Product Details** with images and specifications

### Order Management
- **Comprehensive Checkout** with multiple payment methods:
  - Bank Transfer with IBAN and reference generation
  - Card Payment with automatic formatting
  - PayPal integration
- **Order Confirmation** with detailed order summary
- **Order History** with status tracking
- **Order Details** with dynamic data from backend API

### User Interface
- **Material Design** components throughout
- **Responsive Layouts** optimized for various screen sizes
- **Loading States** and error handling
- **Status Indicators** with color-coded order statuses

## 🏗️ Architecture

### Design Pattern
- **MVP (Model-View-Presenter)** architecture
- **Repository Pattern** for data management
- **Singleton Pattern** for API client and token management

### Key Components

#### Models
- `User` - User authentication and profile data
- `Product` - Product information and catalog data
- `CartItem` - Shopping cart item management
- `Order` - Order data with items and shipping details
- `ApiResponse<T>` - Standardized API response wrapper

#### Network Layer
- **Retrofit 2** for REST API communication
- **OkHttp** for HTTP client with interceptors
- **Gson** for JSON serialization/deserialization
- **Token Management** with automatic header injection

#### UI Components
- **RecyclerView Adapters** for lists (Products, Categories, Orders, Cart)
- **Custom Views** for enhanced user experience
- **Material Components** for consistent design
- **Glide** for efficient image loading

#### Activities & Screens
```
SplashActivity → LoginActivity/SignupActivity → OtpActivity → MainActivity
                                                                    ↓
ProductListActivity ← → CartActivity → CheckoutActivity → OrderConfirmationActivity
                                                                    ↓
SettingsActivity ← → OrderHistoryActivity → OrderDetailsActivity
```

### Backend Integration
- **Laravel REST API** backend
- **JWT Authentication** for secure API access
- **Real-time Data** synchronization
- **Error Handling** with user-friendly messages

## 🛠️ Technical Stack

### Android
- **Language**: Java
- **Min SDK**: 21 (Android 5.0)
- **Target SDK**: 34 (Android 14)
- **Build System**: Gradle

### Libraries & Dependencies
- **Retrofit 2** - HTTP client for API communication
- **Glide** - Image loading and caching
- **Material Components** - UI components following Material Design
- **RecyclerView** - Efficient list displays
- **CardView** - Card-based layouts
- **Gson** - JSON parsing

### Backend
- **Laravel 10** - PHP framework for REST API
- **MySQL** - Database management
- **JWT** - Authentication tokens
- **Sanctum** - API authentication

## 📁 Project Structure

```
app/
├── src/main/java/com/pro/centralelectronics/
│   ├── adapter/           # RecyclerView adapters
│   ├── model/            # Data models
│   ├── network/          # API client and services
│   ├── utils/            # Utility classes (TokenManager, etc.)
│   ├── MainActivity.java # Main dashboard
│   ├── LoginActivity.java
│   ├── SignupActivity.java
│   ├── OtpActivity.java
│   ├── ProductListActivity.java
│   ├── CartActivity.java
│   ├── CheckoutActivity.java
│   ├── OrderConfirmationActivity.java
│   ├── OrderHistoryActivity.java
│   ├── OrderDetailsActivity.java
│   └── SettingsActivity.java
├── src/main/res/
│   ├── layout/           # XML layouts
│   ├── drawable/         # Icons and graphics
│   ├── values/           # Colors, strings, styles
│   └── mipmap/           # App icons
└── AndroidManifest.xml
```

## 🔧 Setup & Configuration

### Prerequisites
- Android Studio Arctic Fox or later
- JDK 8 or higher
- Android SDK with API level 21+

### API Configuration
Update the base URL in `ApiClient.java`:
```java
private static final String BASE_URL = "https://your-api-domain.com/api/";
```

### Build Configuration
The app uses standard Android Gradle build configuration with:
- Compile SDK: 34
- Min SDK: 21
- Target SDK: 34

## 🚀 Key Features Implementation

### Authentication Flow
1. **Splash Screen** → Check existing authentication
2. **Login/Signup** → User credentials validation
3. **OTP Verification** → Email verification via 6-digit code
4. **Token Storage** → Secure token management with SharedPreferences

### Shopping Experience
1. **Product Browsing** → Category filtering and search
2. **Cart Management** → Add/remove items with quantity control
3. **Checkout Process** → Multiple payment methods with validation
4. **Order Tracking** → Real-time order status updates

### Order Management
1. **Order Creation** → Comprehensive checkout with address validation
2. **Order Confirmation** → Detailed order summary with payment instructions
3. **Order History** → List of all user orders with status indicators
4. **Order Details** → Dynamic data display with product information

## 📱 User Interface

### Design Principles
- **Material Design 3** guidelines
- **Consistent Color Scheme** with primary brand colors
- **Intuitive Navigation** with clear user flows
- **Responsive Design** for various screen sizes

### Key UI Components
- **Custom Status Indicators** for order tracking
- **Dynamic Forms** with real-time validation
- **Image Galleries** with efficient loading
- **Loading States** with progress indicators

## 🔒 Security Features

- **Token-based Authentication** with automatic refresh
- **Secure API Communication** with HTTPS
- **Input Validation** on all forms
- **Error Handling** without exposing sensitive data

## 📊 Performance Optimizations

- **Image Caching** with Glide
- **Efficient List Rendering** with RecyclerView
- **Network Request Optimization** with Retrofit
- **Memory Management** with proper lifecycle handling

## 🎯 Future Enhancements

- Push notifications for order updates
- Offline mode with local database
- Social media authentication
- Advanced search filters
- Wishlist functionality
- Product reviews and ratings

---

**Note**: This is a proprietary application developed for Central Electronics. All rights reserved.

## 📞 Contact

For technical inquiries or support, please contact the development team.

---
*Built with ❤️ for Central Electronics*