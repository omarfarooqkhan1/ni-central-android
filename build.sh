#!/bin/bash

echo "🚀 Building Central Electronics Android App"
echo "=========================================="

# Check if Docker is available
if command -v docker &> /dev/null; then
    echo "📦 Using Docker to build the app..."
    
    # Build using Docker
    docker-compose up --build android-build
    
    if [ $? -eq 0 ]; then
        echo "✅ Build successful! APK location:"
        echo "   📱 app/build/outputs/apk/debug/app-debug.apk"
    else
        echo "❌ Build failed!"
        exit 1
    fi
    
elif command -v ./gradlew &> /dev/null; then
    echo "🔧 Using local Gradle wrapper..."
    
    # Make gradlew executable
    chmod +x gradlew
    
    # Build the project
    ./gradlew clean assembleDebug
    
    if [ $? -eq 0 ]; then
        echo "✅ Build successful! APK location:"
        echo "   📱 app/build/outputs/apk/debug/app-debug.apk"
    else
        echo "❌ Build failed!"
        exit 1
    fi
    
else
    echo "❌ Neither Docker nor Gradle wrapper found!"
    echo "Please install Docker or set up Android SDK"
    exit 1
fi

echo ""
echo "🎉 Build complete!"
echo ""
echo "📋 Next steps:"
echo "1. Install the APK on your Android device:"
echo "   adb install app/build/outputs/apk/debug/app-debug.apk"
echo ""
echo "2. Or copy the APK to your device and install manually"