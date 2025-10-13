plugins {
    // Versi boleh kamu sesuaikan kalau Android Studio menyarankan yang lebih baru
    id("com.android.application") version "8.6.0" apply false
    id("org.jetbrains.kotlin.android") version "2.0.20" apply false

    // Tambahkan ini supaya plugin ditemukan:
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.20" apply false
}
