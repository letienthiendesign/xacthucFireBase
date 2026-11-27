plugins {
    // Khai báo plugin Android Application trực tiếp
    id("com.android.application") version "8.3.0" apply false
    // Khai báo plugin Kotlin Android trực tiếp với phiên bản ổn định
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
    // Khai báo plugin Google Services cho Firebase
    id("com.google.gms.google-services") version "4.4.1" apply false
}