# 🌱 Bitki Sağlığı Kontrol Merkezi

Bitkileri tek bir panelden (kontrol merkezi mantığıyla) izleyen Android uygulaması. Kullanıcı bitkinin yaprağının fotoğrafını çeker; telefonda çalışan **MobileNetV2 tabanlı transfer learning** modeli bitkiyi **sağlıklı / susuz / hastalıklı** olarak sınıflandırır. Her bitki için sulama takvimi tutulur, sulama süresi aşıldığında bildirim gönderilir.

> BİL403 – Mobil Sistemlerde Uygulama Geliştirme, Final Projesi (Ostim Teknik Üniversitesi, 2026 Güz)

## Özellikler

- **Kontrol merkezi:** Toplam / sulanacak / dikkat gereken bitki sayıları ve tüm bitkilerin durum kartları
- **Yaprak analizi:** Kameradan veya galeriden fotoğraf → cihaz üzerinde (internetsiz) MobileNetV2 çıkarımı, 3 sınıfın olasılıkları ve bakım önerisi
- **Sulama takvimi:** Her bitki için sulama aralığı, kalan süre / gecikme göstergesi, "Suladım" düğmesi
- **Bildirim:** WorkManager ile 15 dakikada bir arka plan kontrolü; 🔔 düğmesiyle anında kontrol
- **Geçmiş:** Her analiz Room veritabanında tarihçe olarak saklanır

## Kullanılan Teknolojiler

| Alan | Teknoloji |
|---|---|
| Dil | Kotlin |
| Arayüz | Jetpack Compose, Material 3 |
| Mimari | MVVM, ViewModel, StateFlow, Repository |
| Veritabanı | Room 2.8.5 (KSP) |
| Yapay zekâ | LiteRT (TensorFlow Lite) 1.4.2, MobileNetV2 |
| Arka plan | WorkManager |
| Model eğitimi | TensorFlow/Keras, Kaggle (NVIDIA T4 GPU) |

## Proje Yapısı

```
app/src/main/
├── assets/
│   ├── bitki_model.tflite      # Eğitilmiş MobileNetV2 modeli
│   └── labels.txt              # hastalikli, saglikli, susuz
└── java/com/rabia/bitkisagligi/
    ├── MainActivity.kt         # Giriş noktası, ekranlar arası geçiş
    ├── data/                   # Room: Entity, DAO, Database, Repository
    ├── ml/PlantClassifier.kt   # TFLite ile sınıflandırma
    ├── work/                   # WorkManager + bildirimler
    └── ui/                     # ViewModel, ekranlar, tema
```

## Model

- **Temel ağ:** ImageNet ağırlıklı MobileNetV2 + yeni sınıflandırma katmanı
- **Eğitim:** 2 aşama (dondurulmuş gövde → son 30 katmanla fine-tuning), veri artırma, Dropout, early stopping
- **Veri:** [Plum Leaf Fruit Disease Classification](https://huggingface.co/datasets/Project-AgML/plum_leaf_fruit_disease_classification) (CC BY 4.0) — Healthy Leaf → sağlıklı, Wilted Leaf → susuz, Bacterial Spot + Shot Hole → hastalıklı; sınıf başına 1.500 görüntü, %70/%15/%15 ayrım
- **Girdi:** 224×224×3, 0–255 piksel (ölçekleme modelin içinde)
- **Boyut:** ~2,5 MB
- Eğitim notebook'u: `model/bitki_sagligi_model.ipynb`

## Kurulum ve Çalıştırma

1. Depoyu klonlayın:
   ```
   git clone https://github.com/zcrabi/BitkiSagligi.git
   ```
2. Android Studio ile `BitkiSagligi` klasörünü açın (**File → Open**).
3. Gradle senkronizasyonunun bitmesini bekleyin (**Sync Now**).
4. Bir emülatör (API 26+) seçin veya USB hata ayıklaması açık bir telefon bağlayın.
5. **Run ▶** ile uygulamayı çalıştırın.
6. İlk açılışta bildirim iznini verin (Android 13+).

**Gereksinimler:** Android Studio (AGP 9 destekli sürüm), JDK 17+, minSdk 26.

## Demo İpucu

Bitki eklerken **"1 dk (demo)"** sulama aralığını seçin, 1 dakika bekleyip ana ekrandaki 🔔 düğmesine basın; sulama bildirimi hemen gelir.

## Sınırlılıklar

Veri setinin artırılmış alt kümesi aynı fotoğrafların dönüştürülmüş kopyalarını içerdiğinden test başarısı iyimser olabilir. Model tek bir bitki türünün yapraklarıyla eğitildiğinden diğer türlerde başarısı düşebilir.

## Geliştiriciler

- Rabia Yazıcı – 230206022
- Defne Uyar – 230206051
