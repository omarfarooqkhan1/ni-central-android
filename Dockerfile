# Use official Android build image
FROM cimg/android:2024.01.1

# Set working directory
WORKDIR /app

# Copy project files
COPY . .

# Make gradlew executable
RUN chmod +x gradlew

# Accept Android SDK licenses
RUN yes | sdkmanager --licenses

# Build the APK
RUN ./gradlew assembleDebug

# Expose the APK
VOLUME ["/app/app/build/outputs/apk"]

CMD ["./gradlew", "assembleDebug"]