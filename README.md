# KabarKini — Latihan Pertemuan 9 (Networking)

Ben Majesty Adrah Nesta · 01082240016 · S1 Informatika

Aplikasi berita yang mengambil data dari [NewsAPI](https://newsapi.org) dengan
Retrofit + OkHttp + kotlinx.serialization, gambar dengan Coil.

## Menjalankan

1. Daftar gratis di https://newsapi.org/register untuk mendapat API key.
2. Tambahkan ke `local.properties` (file ini **tidak** ikut di-push):
   ```
   NEWS_API_KEY=isi_key_kamu_di_sini
   ```
3. Gradle JDK: 17. Lalu Run `app`.

Tanpa key, aplikasi tetap jalan dan menampilkan pesan "API key tidak valid atau belum diisi".

## Yang dikerjakan

- **Tugas 1** – headline per kategori (chip), pencarian dengan debounce 500 ms,
  state loading / error + "Coba Lagi" / kosong, gambar artikel dengan placeholder.
- **Tugas 2** – layar detail artikel. Navigasi hanya mengirim URL (di-encode);
  artikel diambil dari cache repository. Tombol "Baca Selengkapnya" membuka browser.
- **Tugas 3** – pull-to-refresh (`PullToRefreshBox`): daftar lama tetap tampil
  selama memuat ulang, juga bisa ditarik di layar error/kosong.

## Struktur

```
data/      model, remote (Retrofit + DTO), mapper DTO→domain, NetworkError, NewsRepository
di/        AppContainer (DI manual)
ui/news    NewsRoute (ViewModel) → NewsScreen (presentasional)
ui/detail  ArticleDetailRoute → ArticleDetailScreen
util/      parse tanggal ISO, waktu relatif
```

## Test

`./gradlew :app:testDebugUnitTest` — mapper, util, pesan error, Retrofit dengan
MockWebServer, NewsViewModel (debounce, retry, refresh), ArticleDetailViewModel.
