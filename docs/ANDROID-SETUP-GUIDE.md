# Hướng dẫn Setup Android App và Xây dựng Giao diện - Bus_Go

## 📋 Mục lục

1. [Yêu cầu hệ thống](#1-yêu-cầu-hệ-thống)
2. [Setup môi trường Android](#2-setup-môi-trường-android)
3. [Tạo Android Project](#3-tạo-android-project)
4. [Cấu trúc dự án chi tiết](#4-cấu-trúc-dự-án-chi-tiết)
5. [Cấu hình Dependencies](#5-cấu-hình-dependencies)
6. [Xây dựng giao diện các màn hình](#6-xây-dựng-giao-diện-các-màn-hình)
7. [Best Practices](#7-best-practices)
8. [Troubleshooting](#8-troubleshooting)

---

## 1. Yêu cầu hệ thống

### Phần cứng tối thiểu
- **RAM:** 8GB (khuyến nghị 16GB)
- **Ổ cứng:** 10GB trống (cho Android Studio và SDK)
- **CPU:** Intel Core i5 hoặc tương đương

### Phần mềm cần thiết
- **JDK:** Java Development Kit 17 (LTS)
- **Android Studio:** Hedgehog (2023.1.1) hoặc mới hơn
- **Android SDK:** API Level 26 - 34
- **Gradle:** 8.2.x (tự động với Android Studio)
- **Git:** 2.x

---

## 2. Setup môi trường Android

### Bước 1: Cài đặt JDK 17

#### Windows:
```bash
# Download từ: https://adoptium.net/
# Hoặc dùng Chocolatey:
choco install temurin17
```

#### macOS:
```bash
brew install openjdk@17

# Add to .zshrc hoặc .bash_profile:
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH=$JAVA_HOME/bin:$PATH
```

#### Linux (Ubuntu/Debian):
```bash
sudo apt update
sudo apt install openjdk-17-jdk

# Verify installation
java -version
```

### Bước 2: Cài đặt Android Studio

1. **Download Android Studio**
   - Truy cập: https://developer.android.com/studio
   - Download bản mới nhất cho hệ điều hành của bạn

2. **Cài đặt Android Studio**
   - Chạy file installer
   - Chọn "Standard" installation
   - Chấp nhận licenses
   - Đợi download SDK components

3. **Cấu hình Android Studio**
   ```
   File -> Settings (hoặc Preferences trên macOS)
   ├── Appearance & Behavior
   │   └── System Settings
   │       └── Android SDK
   │           ├── SDK Platforms: Android 8.0 (API 26) -> Android 14 (API 34)
   │           └── SDK Tools:
   │               ├── Android SDK Build-Tools
   │               ├── Android Emulator
   │               ├── Android SDK Platform-Tools
   │               ├── Google Play Services
   │               └── Intel x86 Emulator Accelerator (HAXM)
   ```

### Bước 3: Thiết lập Android Emulator

1. **Tạo AVD (Android Virtual Device)**
   ```
   Tools -> Device Manager -> Create Device

   Recommended configuration:
   - Device: Pixel 6
   - System Image: Android 14.0 (API 34) - Google APIs
   - RAM: 2048 MB
   - Internal Storage: 2048 MB
   ```

2. **Hoặc kết nối thiết bị thật**
   - Bật "Developer Options" trên điện thoại
   - Bật "USB Debugging"
   - Kết nối qua USB và chấp nhận debugging

### Bước 4: Thiết lập biến môi trường

#### Windows:
```bash
# Thêm vào System Environment Variables:
ANDROID_HOME=C:\Users\YourName\AppData\Local\Android\Sdk
Path=%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\tools;%Path%
```

#### macOS/Linux:
```bash
# Thêm vào ~/.zshrc hoặc ~/.bash_profile:
export ANDROID_HOME=$HOME/Library/Android/sdk  # macOS
# hoặc
export ANDROID_HOME=$HOME/Android/Sdk          # Linux

export PATH=$PATH:$ANDROID_HOME/emulator
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/tools
export PATH=$PATH:$ANDROID_HOME/tools/bin

# Reload
source ~/.zshrc  # hoặc source ~/.bash_profile
```

### Bước 5: Verify Installation

```bash
# Kiểm tra Java
java -version
# Expected: openjdk version "17.x.x"

# Kiểm tra Android SDK
adb version
# Expected: Android Debug Bridge version x.x.x

# Kiểm tra emulator
emulator -list-avds
# Expected: List các AVD đã tạo
```

---

## 3. Tạo Android Project

### Option 1: Tạo mới từ Android Studio

1. **Mở Android Studio**
   - Click "New Project"
   - Chọn "Empty Activity"
   - Click "Next"

2. **Cấu hình Project**
   ```
   Name: BusGo
   Package name: com.busgo
   Save location: /path/to/Bus_go_Te/android-app
   Language: Java
   Minimum SDK: API 26 (Android 8.0)
   Build configuration language: Groovy DSL (build.gradle)
   ```

3. **Click "Finish"** và đợi Gradle sync

### Option 2: Tạo từ Command Line

```bash
# Navigate to project root
cd /path/to/Bus_go_Te

# Create android-app directory
mkdir -p android-app
cd android-app

# Initialize với template
# (Cần Android Studio command line tools)
```

### Sau khi tạo project

```bash
# Cấu trúc thư mục sẽ như sau:
Bus_go_Te/
└── android-app/
    ├── app/
    │   ├── src/
    │   │   ├── main/
    │   │   │   ├── java/
    │   │   │   │   └── com/busgo/
    │   │   │   ├── res/
    │   │   │   └── AndroidManifest.xml
    │   │   └── test/
    │   └── build.gradle
    ├── gradle/
    ├── build.gradle
    ├── settings.gradle
    └── gradle.properties
```

---

## 4. Cấu trúc dự án chi tiết

### 4.1. Package Structure (MVVM Architecture)

```
app/src/main/java/com/busgo/
├── BusGoApplication.java              # Application class
│
├── ui/                                 # Presentation Layer (Activities/Fragments)
│   ├── auth/
│   │   ├── LoginActivity.java
│   │   ├── RegisterActivity.java
│   │   └── OTPActivity.java
│   ├── main/
│   │   ├── MainActivity.java
│   │   └── MainFragment.java
│   ├── home/
│   │   └── HomeFragment.java
│   ├── search/
│   │   ├── SearchResultActivity.java
│   │   └── FilterBottomSheet.java
│   ├── trip/
│   │   ├── TripDetailActivity.java
│   │   └── SeatSelectionActivity.java
│   ├── booking/
│   │   ├── BookingActivity.java
│   │   ├── PassengerInfoActivity.java
│   │   └── BookingSummaryActivity.java
│   ├── payment/
│   │   ├── PaymentActivity.java
│   │   └── PaymentResultActivity.java
│   ├── ticket/
│   │   ├── MyTicketsFragment.java
│   │   ├── TicketDetailActivity.java
│   │   └── QRCodeDialogFragment.java
│   ├── tracking/
│   │   └── TripTrackingActivity.java
│   ├── profile/
│   │   ├── ProfileFragment.java
│   │   └── EditProfileActivity.java
│   ├── wallet/
│   │   ├── WalletActivity.java
│   │   └── TopUpActivity.java
│   └── notification/
│       └── NotificationsFragment.java
│
├── viewmodel/                          # ViewModels
│   ├── AuthViewModel.java
│   ├── TripViewModel.java
│   ├── BookingViewModel.java
│   ├── PaymentViewModel.java
│   └── TicketViewModel.java
│
├── model/                              # Data Models (DTOs)
│   ├── User.java
│   ├── Trip.java
│   ├── Booking.java
│   ├── Ticket.java
│   ├── Payment.java
│   └── ApiResponse.java
│
├── network/                            # Network Layer
│   ├── ApiService.java                # Retrofit interface
│   ├── ApiClient.java                 # Retrofit builder
│   ├── AuthInterceptor.java           # JWT interceptor
│   └── NetworkHelper.java
│
├── repository/                         # Data Repository
│   ├── AuthRepository.java
│   ├── TripRepository.java
│   ├── BookingRepository.java
│   └── TicketRepository.java
│
├── database/                           # Local Database (Room)
│   ├── AppDatabase.java
│   ├── dao/
│   │   ├── UserDao.java
│   │   └── TicketDao.java
│   └── entity/
│       ├── UserEntity.java
│       └── TicketEntity.java
│
├── adapter/                            # RecyclerView Adapters
│   ├── TripAdapter.java
│   ├── TicketAdapter.java
│   └── SeatAdapter.java
│
├── util/                               # Utilities
│   ├── Constants.java
│   ├── DateUtils.java
│   ├── CurrencyUtils.java
│   ├── ValidationUtils.java
│   └── PermissionUtils.java
│
├── widget/                             # Custom Views
│   ├── SeatMapView.java
│   └── CustomSearchView.java
│
├── service/                            # Background Services
│   ├── LocationTrackingService.java
│   └── FCMService.java
│
└── di/                                 # Dependency Injection (Hilt)
    ├── AppModule.java
    ├── NetworkModule.java
    └── DatabaseModule.java
```

### 4.2. Resources Structure

```
app/src/main/res/
├── layout/                             # XML Layouts
│   ├── activity_login.xml
│   ├── activity_main.xml
│   ├── fragment_home.xml
│   ├── fragment_my_tickets.xml
│   ├── item_trip.xml
│   ├── item_ticket.xml
│   └── ...
│
├── drawable/                           # Images & Drawables
│   ├── ic_bus.xml
│   ├── ic_ticket.xml
│   ├── bg_button_primary.xml
│   └── ...
│
├── values/
│   ├── strings.xml                    # String resources
│   ├── colors.xml                     # Color palette
│   ├── styles.xml                     # Themes & Styles
│   ├── dimens.xml                     # Dimensions
│   └── themes.xml                     # Material themes
│
├── navigation/                         # Navigation graphs
│   └── main_nav_graph.xml
│
├── menu/                               # Menu resources
│   └── bottom_nav_menu.xml
│
└── anim/                               # Animations
    ├── fade_in.xml
    └── slide_up.xml
```

---

## 5. Cấu hình Dependencies

### 5.1. Project-level build.gradle

**File:** `android-app/build.gradle`

```gradle
// Top-level build file
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath 'com.android.tools.build:gradle:8.2.0'
        classpath 'com.google.gms:google-services:4.4.0'
        classpath 'com.google.dagger:hilt-android-gradle-plugin:2.50'
    }
}

plugins {
    id 'com.android.application' version '8.2.0' apply false
    id 'com.android.library' version '8.2.0' apply false
}

allprojects {
    repositories {
        google()
        mavenCentral()
    }
}

task clean(type: Delete) {
    delete rootProject.buildDir
}
```

### 5.2. App-level build.gradle

**File:** `android-app/app/build.gradle`

```gradle
plugins {
    id 'com.android.application'
    id 'com.google.gms.google-services'
    id 'com.google.dagger.hilt.android'
}

android {
    namespace 'com.busgo'
    compileSdk 34

    defaultConfig {
        applicationId "com.busgo"
        minSdk 26
        targetSdk 34
        versionCode 1
        versionName "1.0.0"

        testInstrumentationRunner "androidx.test.runner.AndroidJUnitRunner"

        // Backend API URL
        buildConfigField "String", "BASE_URL", "\"http://10.0.2.2:8080/api/v1/\""
        buildConfigField "String", "SOCKET_URL", "\"ws://10.0.2.2:8080/ws\""
    }

    buildTypes {
        release {
            minifyEnabled true
            shrinkResources true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
            buildConfigField "String", "BASE_URL", "\"https://api.busgo.vn/api/v1/\""
            buildConfigField "String", "SOCKET_URL", "\"wss://api.busgo.vn/ws\""
        }
        debug {
            applicationIdSuffix ".debug"
            debuggable true
            buildConfigField "String", "BASE_URL", "\"http://10.0.2.2:8080/api/v1/\""
        }
    }

    buildFeatures {
        viewBinding true
        dataBinding true
        buildConfig true
    }

    compileOptions {
        sourceCompatibility JavaVersion.VERSION_17
        targetCompatibility JavaVersion.VERSION_17
    }

    packagingOptions {
        resources {
            excludes += ['META-INF/DEPENDENCIES', 'META-INF/LICENSE', 'META-INF/LICENSE.txt',
                        'META-INF/NOTICE', 'META-INF/NOTICE.txt']
        }
    }
}

dependencies {
    // ========== AndroidX Core ==========
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.core:core:1.12.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    implementation 'androidx.recyclerview:recyclerview:1.3.2'
    implementation 'androidx.cardview:cardview:1.0.0'
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'

    // ========== Material Design ==========
    implementation 'com.google.android.material:material:1.11.0'

    // ========== Navigation Component ==========
    implementation 'androidx.navigation:navigation-fragment:2.7.6'
    implementation 'androidx.navigation:navigation-ui:2.7.6'

    // ========== Lifecycle Components ==========
    implementation 'androidx.lifecycle:lifecycle-viewmodel:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-livedata:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-runtime:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-extensions:2.2.0'
    annotationProcessor 'androidx.lifecycle:lifecycle-compiler:2.7.0'

    // ========== Room Database ==========
    implementation 'androidx.room:room-runtime:2.6.1'
    implementation 'androidx.room:room-rxjava3:2.6.1'
    annotationProcessor 'androidx.room:room-compiler:2.6.1'

    // ========== Retrofit + OkHttp (Networking) ==========
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.retrofit2:adapter-rxjava3:2.9.0'
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'

    // ========== RxJava (Reactive Programming) ==========
    implementation 'io.reactivex.rxjava3:rxjava:3.1.8'
    implementation 'io.reactivex.rxjava3:rxandroid:3.0.2'

    // ========== Dagger Hilt (Dependency Injection) ==========
    implementation 'com.google.dagger:hilt-android:2.50'
    annotationProcessor 'com.google.dagger:hilt-compiler:2.50'

    // ========== Glide (Image Loading) ==========
    implementation 'com.github.bumptech.glide:glide:4.16.0'
    annotationProcessor 'com.github.bumptech.glide:compiler:4.16.0'

    // ========== Firebase ==========
    implementation platform('com.google.firebase:firebase-bom:32.7.0')
    implementation 'com.google.firebase:firebase-messaging'
    implementation 'com.google.firebase:firebase-analytics'
    implementation 'com.google.firebase:firebase-auth'

    // ========== Google Play Services ==========
    implementation 'com.google.android.gms:play-services-maps:18.2.0'
    implementation 'com.google.android.gms:play-services-location:21.1.0'

    // ========== QR Code ==========
    implementation 'com.journeyapps:zxing-android-embedded:4.3.0'
    implementation 'com.google.zxing:core:3.5.2'

    // ========== Biometric Authentication ==========
    implementation 'androidx.biometric:biometric:1.1.0'

    // ========== Gson (JSON Parsing) ==========
    implementation 'com.google.code.gson:gson:2.10.1'

    // ========== Lottie Animations ==========
    implementation 'com.airbnb.android:lottie:6.3.0'

    // ========== Timber (Logging) ==========
    implementation 'com.jakewharton.timber:timber:5.0.1'

    // ========== Chuck (Network Debugger - Debug only) ==========
    debugImplementation 'com.github.chuckerteam.chucker:library:4.0.0'
    releaseImplementation 'com.github.chuckerteam.chucker:library-no-op:4.0.0'

    // ========== Testing ==========
    testImplementation 'junit:junit:4.13.2'
    testImplementation 'org.mockito:mockito-core:5.8.0'
    testImplementation 'androidx.arch.core:core-testing:2.2.0'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
    androidTestImplementation 'androidx.test:runner:1.5.2'
    androidTestImplementation 'androidx.test:rules:1.5.0'
}
```

### 5.3. gradle.properties

**File:** `android-app/gradle.properties`

```properties
# Project-wide Gradle settings
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
org.gradle.parallel=true
org.gradle.caching=true
org.gradle.configureondemand=true

# AndroidX
android.useAndroidX=true
android.enableJetifier=true

# Kotlin (if needed in future)
kotlin.code.style=official

# Build performance
android.defaults.buildfeatures.buildconfig=true
android.nonTransitiveRClass=false
```

### 5.4. settings.gradle

**File:** `android-app/settings.gradle`

```gradle
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}

rootProject.name = "BusGo"
include ':app'
```

---

## 6. Xây dựng giao diện các màn hình

### 6.1. Thiết lập Resources cơ bản

#### colors.xml

**File:** `app/src/main/res/values/colors.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Primary Colors -->
    <color name="primary">#FF6B35</color>
    <color name="primary_dark">#E55A2B</color>
    <color name="primary_light">#FF8556</color>
    <color name="accent">#4ECDC4</color>

    <!-- Background Colors -->
    <color name="background">#F7F9FC</color>
    <color name="surface">#FFFFFF</color>
    <color name="surface_variant">#F5F5F5</color>

    <!-- Text Colors -->
    <color name="text_primary">#1A1A1A</color>
    <color name="text_secondary">#6B7280</color>
    <color name="text_hint">#9CA3AF</color>
    <color name="text_disabled">#D1D5DB</color>

    <!-- Status Colors -->
    <color name="success">#10B981</color>
    <color name="warning">#F59E0B</color>
    <color name="error">#EF4444</color>
    <color name="info">#3B82F6</color>

    <!-- Semantic Colors -->
    <color name="available_seat">#E8F5E9</color>
    <color name="selected_seat">#FF6B35</color>
    <color name="booked_seat">#E0E0E0</color>

    <!-- Common -->
    <color name="white">#FFFFFF</color>
    <color name="black">#000000</color>
    <color name="transparent">#00000000</color>
    <color name="divider">#E5E7EB</color>
</resources>
```

#### strings.xml

**File:** `app/src/main/res/values/strings.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">Bus Go</string>

    <!-- Authentication -->
    <string name="login">Đăng nhập</string>
    <string name="register">Đăng ký</string>
    <string name="logout">Đăng xuất</string>
    <string name="phone_number">Số điện thoại</string>
    <string name="password">Mật khẩu</string>
    <string name="confirm_password">Xác nhận mật khẩu</string>
    <string name="full_name">Họ và tên</string>
    <string name="email">Email</string>
    <string name="forgot_password">Quên mật khẩu?</string>
    <string name="otp_verification">Xác thực OTP</string>

    <!-- Navigation -->
    <string name="home">Trang chủ</string>
    <string name="my_tickets">Vé của tôi</string>
    <string name="notifications">Thông báo</string>
    <string name="profile">Tài khoản</string>

    <!-- Search -->
    <string name="from">Điểm đi</string>
    <string name="to">Điểm đến</string>
    <string name="departure_date">Ngày đi</string>
    <string name="search_trips">Tìm chuyến</string>
    <string name="filter">Bộ lọc</string>
    <string name="sort_by">Sắp xếp theo</string>

    <!-- Trip Details -->
    <string name="departure_time">Giờ đi</string>
    <string name="arrival_time">Giờ đến</string>
    <string name="duration">Thời gian</string>
    <string name="available_seats">Ghế trống</string>
    <string name="price">Giá vé</string>
    <string name="select_seat">Chọn ghế</string>
    <string name="book_now">Đặt vé ngay</string>

    <!-- Booking -->
    <string name="passenger_info">Thông tin hành khách</string>
    <string name="payment_method">Phương thức thanh toán</string>
    <string name="booking_summary">Tóm tắt đặt vé</string>
    <string name="total_amount">Tổng tiền</string>
    <string name="confirm_booking">Xác nhận đặt vé</string>

    <!-- Payment -->
    <string name="payment">Thanh toán</string>
    <string name="payment_success">Thanh toán thành công</string>
    <string name="payment_failed">Thanh toán thất bại</string>
    <string name="vnpay">VNPay</string>
    <string name="momo">MoMo</string>
    <string name="zalopay">ZaloPay</string>
    <string name="wallet">Ví Bus Go</string>

    <!-- Ticket -->
    <string name="ticket_code">Mã vé</string>
    <string name="qr_code">Mã QR</string>
    <string name="show_qr">Hiển thị QR</string>
    <string name="cancel_ticket">Hủy vé</string>

    <!-- Common -->
    <string name="save">Lưu</string>
    <string name="cancel">Hủy</string>
    <string name="ok">OK</string>
    <string name="back">Quay lại</string>
    <string name="loading">Đang tải...</string>
    <string name="error">Lỗi</string>
    <string name="retry">Thử lại</string>
    <string name="no_data">Không có dữ liệu</string>
</resources>
```

#### dimens.xml

**File:** `app/src/main/res/values/dimens.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <!-- Spacing -->
    <dimen name="spacing_tiny">4dp</dimen>
    <dimen name="spacing_small">8dp</dimen>
    <dimen name="spacing_medium">16dp</dimen>
    <dimen name="spacing_large">24dp</dimen>
    <dimen name="spacing_xlarge">32dp</dimen>

    <!-- Text Sizes -->
    <dimen name="text_size_tiny">10sp</dimen>
    <dimen name="text_size_small">12sp</dimen>
    <dimen name="text_size_body">14sp</dimen>
    <dimen name="text_size_subtitle">16sp</dimen>
    <dimen name="text_size_title">18sp</dimen>
    <dimen name="text_size_headline">20sp</dimen>
    <dimen name="text_size_display">24sp</dimen>

    <!-- Corner Radius -->
    <dimen name="corner_radius_small">4dp</dimen>
    <dimen name="corner_radius_medium">8dp</dimen>
    <dimen name="corner_radius_large">12dp</dimen>
    <dimen name="corner_radius_xlarge">16dp</dimen>

    <!-- Elevation -->
    <dimen name="elevation_card">4dp</dimen>
    <dimen name="elevation_button">2dp</dimen>

    <!-- Button -->
    <dimen name="button_height">48dp</dimen>
    <dimen name="button_height_small">36dp</dimen>

    <!-- Icon Sizes -->
    <dimen name="icon_size_small">16dp</dimen>
    <dimen name="icon_size_medium">24dp</dimen>
    <dimen name="icon_size_large">32dp</dimen>

    <!-- Bottom Navigation -->
    <dimen name="bottom_nav_height">56dp</dimen>
</resources>
```

#### themes.xml

**File:** `app/src/main/res/values/themes.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources xmlns:tools="http://schemas.android.com/tools">
    <!-- Base application theme -->
    <style name="Base.Theme.BusGo" parent="Theme.Material3.Light.NoActionBar">
        <!-- Primary colors -->
        <item name="colorPrimary">@color/primary</item>
        <item name="colorPrimaryVariant">@color/primary_dark</item>
        <item name="colorOnPrimary">@color/white</item>

        <!-- Secondary colors -->
        <item name="colorSecondary">@color/accent</item>
        <item name="colorSecondaryVariant">@color/accent</item>
        <item name="colorOnSecondary">@color/white</item>

        <!-- Background colors -->
        <item name="android:colorBackground">@color/background</item>
        <item name="colorSurface">@color/surface</item>
        <item name="colorOnSurface">@color/text_primary</item>

        <!-- Status bar & navigation bar -->
        <item name="android:statusBarColor">@color/primary</item>
        <item name="android:navigationBarColor">@color/white</item>
        <item name="android:windowLightStatusBar" tools:targetApi="m">false</item>
        <item name="android:windowLightNavigationBar" tools:targetApi="o_mr1">true</item>
    </style>

    <style name="Theme.BusGo" parent="Base.Theme.BusGo" />

    <!-- Splash Screen Theme -->
    <style name="Theme.BusGo.Splash" parent="Theme.BusGo">
        <item name="android:windowBackground">@drawable/bg_splash</item>
        <item name="android:windowNoTitle">true</item>
        <item name="android:windowFullscreen">true</item>
    </style>

    <!-- Button Styles -->
    <style name="Widget.BusGo.Button.Primary" parent="Widget.Material3.Button">
        <item name="backgroundTint">@color/primary</item>
        <item name="android:textColor">@color/white</item>
        <item name="cornerRadius">@dimen/corner_radius_medium</item>
        <item name="android:minHeight">@dimen/button_height</item>
        <item name="android:textSize">@dimen/text_size_subtitle</item>
        <item name="android:textStyle">bold</item>
    </style>

    <style name="Widget.BusGo.Button.Outlined" parent="Widget.Material3.Button.OutlinedButton">
        <item name="strokeColor">@color/primary</item>
        <item name="android:textColor">@color/primary</item>
        <item name="cornerRadius">@dimen/corner_radius_medium</item>
        <item name="android:minHeight">@dimen/button_height</item>
    </style>

    <!-- Card Style -->
    <style name="Widget.BusGo.Card" parent="Widget.Material3.CardView.Elevated">
        <item name="cardCornerRadius">@dimen/corner_radius_large</item>
        <item name="cardElevation">@dimen/elevation_card</item>
        <item name="cardBackgroundColor">@color/surface</item>
    </style>

    <!-- TextInput Style -->
    <style name="Widget.BusGo.TextInputLayout" parent="Widget.Material3.TextInputLayout.OutlinedBox">
        <item name="boxStrokeColor">@color/primary</item>
        <item name="hintTextColor">@color/text_secondary</item>
        <item name="boxCornerRadiusTopStart">@dimen/corner_radius_medium</item>
        <item name="boxCornerRadiusTopEnd">@dimen/corner_radius_medium</item>
        <item name="boxCornerRadiusBottomStart">@dimen/corner_radius_medium</item>
        <item name="boxCornerRadiusBottomEnd">@dimen/corner_radius_medium</item>
    </style>
</resources>
```

### 6.2. Xây dựng màn hình Login (Ví dụ chi tiết)

#### Layout: activity_login.xml

**File:** `app/src/main/res/layout/activity_login.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    xmlns:tools="http://schemas.android.com/tools"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:background="@color/background"
    tools:context=".ui.auth.LoginActivity">

    <!-- Logo -->
    <ImageView
        android:id="@+id/ivLogo"
        android:layout_width="120dp"
        android:layout_height="120dp"
        android:layout_marginTop="@dimen/spacing_xlarge"
        android:src="@drawable/ic_bus_logo"
        android:contentDescription="@string/app_name"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <!-- Welcome Text -->
    <TextView
        android:id="@+id/tvWelcome"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="@dimen/spacing_medium"
        android:text="Chào mừng đến Bus Go"
        android:textSize="@dimen/text_size_headline"
        android:textColor="@color/text_primary"
        android:textStyle="bold"
        app:layout_constraintTop_toBottomOf="@id/ivLogo"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <!-- Subtitle -->
    <TextView
        android:id="@+id/tvSubtitle"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginTop="@dimen/spacing_small"
        android:text="Đặt vé xe khách nhanh chóng và tiện lợi"
        android:textSize="@dimen/text_size_body"
        android:textColor="@color/text_secondary"
        app:layout_constraintTop_toBottomOf="@id/tvWelcome"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

    <!-- Login Form -->
    <androidx.cardview.widget.CardView
        android:id="@+id/cardLoginForm"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="@dimen/spacing_large"
        android:layout_marginEnd="@dimen/spacing_large"
        android:layout_marginTop="@dimen/spacing_xlarge"
        app:cardCornerRadius="@dimen/corner_radius_large"
        app:cardElevation="@dimen/elevation_card"
        app:layout_constraintTop_toBottomOf="@id/tvSubtitle"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:padding="@dimen/spacing_large">

            <!-- Phone Number Input -->
            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilPhone"
                style="@style/Widget.BusGo.TextInputLayout"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:hint="@string/phone_number"
                app:startIconDrawable="@drawable/ic_phone"
                app:startIconTint="@color/primary">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etPhone"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:inputType="phone"
                    android:maxLength="10"/>
            </com.google.android.material.textfield.TextInputLayout>

            <!-- Password Input -->
            <com.google.android.material.textfield.TextInputLayout
                android:id="@+id/tilPassword"
                style="@style/Widget.BusGo.TextInputLayout"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/spacing_medium"
                android:hint="@string/password"
                app:startIconDrawable="@drawable/ic_lock"
                app:startIconTint="@color/primary"
                app:endIconMode="password_toggle">

                <com.google.android.material.textfield.TextInputEditText
                    android:id="@+id/etPassword"
                    android:layout_width="match_parent"
                    android:layout_height="wrap_content"
                    android:inputType="textPassword"/>
            </com.google.android.material.textfield.TextInputLayout>

            <!-- Forgot Password -->
            <TextView
                android:id="@+id/tvForgotPassword"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:layout_gravity="end"
                android:layout_marginTop="@dimen/spacing_small"
                android:text="@string/forgot_password"
                android:textColor="@color/primary"
                android:textSize="@dimen/text_size_body"
                android:padding="@dimen/spacing_small"/>

            <!-- Login Button -->
            <com.google.android.material.button.MaterialButton
                android:id="@+id/btnLogin"
                style="@style/Widget.BusGo.Button.Primary"
                android:layout_width="match_parent"
                android:layout_height="wrap_content"
                android:layout_marginTop="@dimen/spacing_large"
                android:text="@string/login"/>

        </LinearLayout>
    </androidx.cardview.widget.CardView>

    <!-- Divider with OR -->
    <LinearLayout
        android:id="@+id/llDivider"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="@dimen/spacing_large"
        android:layout_marginEnd="@dimen/spacing_large"
        android:layout_marginTop="@dimen/spacing_large"
        android:orientation="horizontal"
        android:gravity="center_vertical"
        app:layout_constraintTop_toBottomOf="@id/cardLoginForm"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <View
            android:layout_width="0dp"
            android:layout_height="1dp"
            android:layout_weight="1"
            android:background="@color/divider"/>

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="@dimen/spacing_medium"
            android:layout_marginEnd="@dimen/spacing_medium"
            android:text="HOẶC"
            android:textColor="@color/text_secondary"
            android:textSize="@dimen/text_size_small"/>

        <View
            android:layout_width="0dp"
            android:layout_height="1dp"
            android:layout_weight="1"
            android:background="@color/divider"/>
    </LinearLayout>

    <!-- Social Login Buttons -->
    <LinearLayout
        android:id="@+id/llSocialLogin"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="@dimen/spacing_large"
        android:layout_marginEnd="@dimen/spacing_large"
        android:layout_marginTop="@dimen/spacing_large"
        android:orientation="horizontal"
        android:gravity="center"
        app:layout_constraintTop_toBottomOf="@id/llDivider"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <!-- Google Login -->
        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnGoogleLogin"
            style="@style/Widget.BusGo.Button.Outlined"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginEnd="@dimen/spacing_small"
            android:text="Google"
            app:icon="@drawable/ic_google"/>

        <!-- Facebook Login -->
        <com.google.android.material.button.MaterialButton
            android:id="@+id/btnFacebookLogin"
            style="@style/Widget.BusGo.Button.Outlined"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:layout_marginStart="@dimen/spacing_small"
            android:text="Facebook"
            app:icon="@drawable/ic_facebook"/>
    </LinearLayout>

    <!-- Register Link -->
    <LinearLayout
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_marginBottom="@dimen/spacing_large"
        android:orientation="horizontal"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent">

        <TextView
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="Chưa có tài khoản? "
            android:textColor="@color/text_secondary"
            android:textSize="@dimen/text_size_body"/>

        <TextView
            android:id="@+id/tvRegister"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:text="@string/register"
            android:textColor="@color/primary"
            android:textSize="@dimen/text_size_body"
            android:textStyle="bold"/>
    </LinearLayout>

    <!-- Loading Progress -->
    <ProgressBar
        android:id="@+id/progressBar"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:visibility="gone"
        app:layout_constraintTop_toTopOf="parent"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintEnd_toEndOf="parent"/>

</androidx.constraintlayout.widget.ConstraintLayout>
```

#### Java Code: LoginActivity.java

**File:** `app/src/main/java/com/busgo/ui/auth/LoginActivity.java`

```java
package com.busgo.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.busgo.databinding.ActivityLoginBinding;
import com.busgo.ui.main.MainActivity;
import com.busgo.util.ValidationUtils;
import com.busgo.viewmodel.AuthViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LoginActivity extends AppCompatActivity {

    private ActivityLoginBinding binding;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize View Binding
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Initialize ViewModel
        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Setup UI
        setupListeners();
        observeViewModel();
    }

    private void setupListeners() {
        // Login Button Click
        binding.btnLogin.setOnClickListener(v -> {
            if (validateInputs()) {
                performLogin();
            }
        });

        // Forgot Password Click
        binding.tvForgotPassword.setOnClickListener(v -> {
            // TODO: Navigate to Forgot Password screen
            Toast.makeText(this, "Forgot Password", Toast.LENGTH_SHORT).show();
        });

        // Register Click
        binding.tvRegister.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterActivity.class));
        });

        // Google Login Click
        binding.btnGoogleLogin.setOnClickListener(v -> {
            // TODO: Implement Google Sign-In
            Toast.makeText(this, "Google Login", Toast.LENGTH_SHORT).show();
        });

        // Facebook Login Click
        binding.btnFacebookLogin.setOnClickListener(v -> {
            // TODO: Implement Facebook Sign-In
            Toast.makeText(this, "Facebook Login", Toast.LENGTH_SHORT).show();
        });
    }

    private boolean validateInputs() {
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // Validate phone number
        if (TextUtils.isEmpty(phone)) {
            binding.tilPhone.setError("Vui lòng nhập số điện thoại");
            return false;
        } else if (!ValidationUtils.isValidPhoneNumber(phone)) {
            binding.tilPhone.setError("Số điện thoại không hợp lệ");
            return false;
        } else {
            binding.tilPhone.setError(null);
        }

        // Validate password
        if (TextUtils.isEmpty(password)) {
            binding.tilPassword.setError("Vui lòng nhập mật khẩu");
            return false;
        } else if (password.length() < 6) {
            binding.tilPassword.setError("Mật khẩu phải có ít nhất 6 ký tự");
            return false;
        } else {
            binding.tilPassword.setError(null);
        }

        return true;
    }

    private void performLogin() {
        String phone = binding.etPhone.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        // Call ViewModel to perform login
        authViewModel.login(phone, password);
    }

    private void observeViewModel() {
        // Observe loading state
        authViewModel.getIsLoading().observe(this, isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.btnLogin.setEnabled(!isLoading);
        });

        // Observe login result
        authViewModel.getLoginResult().observe(this, result -> {
            if (result.isSuccess()) {
                Toast.makeText(this, "Đăng nhập thành công!", Toast.LENGTH_SHORT).show();
                navigateToMain();
            } else {
                Toast.makeText(this, result.getErrorMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
```

#### ViewModel: AuthViewModel.java

**File:** `app/src/main/java/com/busgo/viewmodel/AuthViewModel.java`

```java
package com.busgo.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.busgo.model.User;
import com.busgo.repository.AuthRepository;
import com.busgo.util.Result;

import javax.inject.Inject;

import dagger.hilt.android.lifecycle.HiltViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.disposables.CompositeDisposable;
import io.reactivex.rxjava3.schedulers.Schedulers;

@HiltViewModel
public class AuthViewModel extends ViewModel {

    private final AuthRepository authRepository;
    private final CompositeDisposable disposables = new CompositeDisposable();

    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Result<User>> loginResult = new MutableLiveData<>();

    @Inject
    public AuthViewModel(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public void login(String phoneNumber, String password) {
        isLoading.setValue(true);

        disposables.add(
            authRepository.login(phoneNumber, password)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    user -> {
                        isLoading.setValue(false);
                        loginResult.setValue(Result.success(user));
                    },
                    error -> {
                        isLoading.setValue(false);
                        loginResult.setValue(Result.error(error.getMessage()));
                    }
                )
        );
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<Result<User>> getLoginResult() {
        return loginResult;
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        disposables.clear();
    }
}
```

### 6.3. Danh sách các màn hình cần xây dựng

Theo CLAUDE.md, dưới đây là danh sách các màn hình cần implement:

#### 1. **Authentication Module**
- [ ] `LoginActivity.java` - Màn hình đăng nhập
- [ ] `RegisterActivity.java` - Màn hình đăng ký
- [ ] `OTPActivity.java` - Màn hình xác thực OTP
- [ ] `ForgotPasswordActivity.java` - Màn hình quên mật khẩu

#### 2. **Main Module**
- [ ] `MainActivity.java` - Main container với BottomNavigationView
- [ ] `HomeFragment.java` - Màn hình trang chủ (tìm kiếm chuyến)

#### 3. **Search & Trip Module**
- [ ] `SearchResultActivity.java` - Danh sách kết quả tìm kiếm
- [ ] `FilterBottomSheet.java` - Bottom sheet bộ lọc
- [ ] `TripDetailActivity.java` - Chi tiết chuyến xe
- [ ] `SeatSelectionActivity.java` - Chọn ghế ngồi

#### 4. **Booking Module**
- [ ] `BookingActivity.java` - Màn hình đặt vé
- [ ] `PassengerInfoActivity.java` - Thông tin hành khách
- [ ] `BookingSummaryActivity.java` - Tóm tắt đơn đặt

#### 5. **Payment Module**
- [ ] `PaymentActivity.java` - Chọn phương thức thanh toán
- [ ] `PaymentResultActivity.java` - Kết quả thanh toán

#### 6. **Ticket Module**
- [ ] `MyTicketsFragment.java` - Danh sách vé của tôi
- [ ] `TicketDetailActivity.java` - Chi tiết vé
- [ ] `QRCodeDialogFragment.java` - Dialog hiển thị mã QR

#### 7. **Tracking Module**
- [ ] `TripTrackingActivity.java` - Theo dõi chuyến xe real-time

#### 8. **Profile Module**
- [ ] `ProfileFragment.java` - Trang cá nhân
- [ ] `EditProfileActivity.java` - Chỉnh sửa thông tin

#### 9. **Wallet Module**
- [ ] `WalletActivity.java` - Ví tiền
- [ ] `TopUpActivity.java` - Nạp tiền

#### 10. **Notification Module**
- [ ] `NotificationsFragment.java` - Danh sách thông báo

---

## 7. Best Practices

### 7.1. Naming Conventions

```java
// Classes
LoginActivity.java          // Activity
HomeFragment.java          // Fragment
AuthViewModel.java         // ViewModel
TripAdapter.java          // RecyclerView Adapter
UserRepository.java       // Repository
ApiService.java           // Network Interface

// Resources
activity_login.xml        // Activity layout
fragment_home.xml         // Fragment layout
item_trip.xml            // RecyclerView item layout
ic_bus.xml               // Icon drawable
bg_button_primary.xml    // Background drawable

// IDs
@+id/btnLogin           // Button
@+id/tvWelcome          // TextView
@+id/etPhone            // EditText
@+id/ivLogo             // ImageView
@+id/rvTrips            // RecyclerView
```

### 7.2. Code Organization

```java
// Good: Organize imports
import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import com.busgo.databinding.ActivityLoginBinding;

// Bad: Wildcard imports
import android.view.*;
import androidx.appcompat.app.*;
```

### 7.3. View Binding Best Practices

```java
// Always initialize in onCreate
private ActivityLoginBinding binding;

@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    binding = ActivityLoginBinding.inflate(getLayoutInflater());
    setContentView(binding.getRoot());
}

// Always clean up in onDestroy
@Override
protected void onDestroy() {
    super.onDestroy();
    binding = null;
}
```

### 7.4. LiveData & ViewModel Pattern

```java
// ViewModel
public class TripViewModel extends ViewModel {
    private final MutableLiveData<List<Trip>> trips = new MutableLiveData<>();

    public LiveData<List<Trip>> getTrips() {
        return trips;
    }

    public void loadTrips() {
        // Load data
        trips.setValue(data);
    }
}

// Activity/Fragment
viewModel.getTrips().observe(this, trips -> {
    // Update UI
    adapter.setTrips(trips);
});
```

### 7.5. Error Handling

```java
// Always handle errors gracefully
try {
    // Risky operation
} catch (Exception e) {
    Log.e(TAG, "Error: " + e.getMessage(), e);
    Toast.makeText(this, "Đã có lỗi xảy ra", Toast.LENGTH_SHORT).show();
}
```

### 7.6. Memory Leaks Prevention

```java
// Dispose RxJava subscriptions
private CompositeDisposable disposables = new CompositeDisposable();

@Override
protected void onDestroy() {
    super.onDestroy();
    disposables.clear();
}

// Remove listeners
@Override
protected void onPause() {
    super.onPause();
    locationManager.removeUpdates(locationListener);
}
```

---

## 8. Troubleshooting

### 8.1. Gradle Build Issues

**Problem:** `Failed to resolve: androidx.appcompat:appcompat:1.6.1`

**Solution:**
```gradle
// Ensure repositories are correctly configured
repositories {
    google()
    mavenCentral()
}

// Sync project with Gradle files
// File -> Sync Project with Gradle Files
```

### 8.2. Cannot connect to Backend

**Problem:** Android app không kết nối được với backend localhost

**Solution:**
```java
// Use correct IP for emulator
buildConfigField "String", "BASE_URL", "\"http://10.0.2.2:8080/api/v1/\""

// Use correct IP for physical device
buildConfigField "String", "BASE_URL", "\"http://192.168.1.100:8080/api/v1/\""
```

### 8.3. ViewBinding not found

**Problem:** `Cannot resolve symbol 'ActivityLoginBinding'`

**Solution:**
```gradle
// Enable View Binding in build.gradle
android {
    buildFeatures {
        viewBinding true
    }
}

// Sync Gradle and Rebuild
// Build -> Rebuild Project
```

### 8.4. Hilt Dependency Injection Issues

**Problem:** `Hilt components not generated`

**Solution:**
```java
// 1. Add @HiltAndroidApp to Application class
@HiltAndroidApp
public class BusGoApplication extends Application {
}

// 2. Add to AndroidManifest.xml
<application
    android:name=".BusGoApplication"
    ...>
</application>

// 3. Rebuild project
```

---

## 📚 Tài liệu tham khảo

- **Android Developers:** https://developer.android.com/
- **Material Design 3:** https://m3.material.io/
- **Retrofit:** https://square.github.io/retrofit/
- **RxJava:** https://github.com/ReactiveX/RxJava
- **Dagger Hilt:** https://dagger.dev/hilt/
- **Glide:** https://github.com/bumptech/glide

---

## 🚀 Next Steps

1. ✅ Setup môi trường Android (JDK, Android Studio, SDK)
2. ✅ Tạo Android project với cấu trúc MVVM
3. ✅ Cấu hình dependencies và build.gradle
4. ✅ Thiết lập resources (colors, strings, dimens, themes)
5. 🔄 Xây dựng màn hình Login (đã có ví dụ)
6. ⏭️ Xây dựng các màn hình còn lại theo danh sách
7. ⏭️ Implement network layer (Retrofit + API integration)
8. ⏭️ Implement local database (Room)
9. ⏭️ Testing & Debugging
10. ⏭️ Build APK và deploy

---

**Chúc bạn xây dựng thành công ứng dụng Bus Go! 🚌🎉**

*Document version: 1.0.0*
*Last updated: 2026-01-09*
