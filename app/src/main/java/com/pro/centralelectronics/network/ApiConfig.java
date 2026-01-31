package com.pro.centralelectronics.network;

public class ApiConfig {
    // Change this to your actual server IP/domain
    public static final String BASE_URL = "http://10.0.2.2:8000/api/"; // For Android Emulator
    // public static final String BASE_URL = "http://192.168.1.100:8000/api/"; // For Physical Device
    // public static final String BASE_URL = "https://your-domain.com/api/"; // For Production
    
    public static final int CONNECT_TIMEOUT = 30; // seconds
    public static final int READ_TIMEOUT = 30; // seconds
    public static final int WRITE_TIMEOUT = 30; // seconds
}