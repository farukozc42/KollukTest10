# Kolluk Test — Android Studio projesi

Koyu temalı, çevrimdışı çalışan çoktan seçmeli çalışma uygulaması. Soru havuzu `app/src/main/assets/questions.json` dosyasındadır.

## Derleme
1. Android Studio'da bu klasörü açın.
2. Gradle senkronizasyonunu tamamlayın (Android SDK 35 ve JDK 17 gerekir).
3. Build > Build Bundle(s) / APK(s) > Build APK(s) seçin.
4. APK: `app/build/outputs/apk/debug/app-debug.apk`

## Kaynak notu
PDF'de 282 soru kökü ve 281 adet `Doğru Cevap` satırı tespit edilmiştir. 191. sıradaki soru ("Kolluk birimlerinin toplantı ve gösteri yürüyüşlerine müdahalesinde...") için PDF'de cevap anahtarı satırı bulunmadığından uygulamada doğru cevap boş bırakılmış ve puanlamaya dahil edilmemiştir. PDF içeriği değiştirilmemiştir.
