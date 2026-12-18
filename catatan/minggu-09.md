# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan

Minggu ini saya mengerjakan tiga bagian. Pertama, saya mengubah konstruktor `PeminjamanBentrokException`, `KuotaHabisException`, dan `StatusTidakSahException` agar pesannya benar-benar menjelaskan penyebab kegagalan, yaitu memuat kode aset, id peminjam beserta kuotanya, dan status asal-tujuan. Kedua, saya mengisi `Peminjaman.ubahStatus` supaya hanya perpindahan yang ada di `docs/aturan-bisnis.md` yang diterima, sedangkan perpindahan lain melempar `StatusTidakSahException` tanpa mengubah status objek. Ketiga, saya mengisi `JadwalPeminjaman.ajukan` dengan pemeriksaan bentrok dan kuota laptop sebelum data ditambahkan ke daftar. Saya juga mencatat keputusan A-07 di `docs/asumsi.md` dan menulis tesnya di `mahasiswa/StatusKuotaTest.java`. Saat dijalankan, seluruh tes `week9` lulus (9/9) dan tes minggu 1-9 juga lulus.

## Keputusan desain

- Validasi perpindahan status saya taruh di dalam `Peminjaman`, bukan di luar, karena status adalah keadaan internal objek. Dengan begitu objek tidak bisa masuk ke kondisi tidak sah walaupun nanti dipanggil dari tempat lain.
- Saya memakai `switch` expression dengan daftar perpindahan yang sah. Menurut saya ini lebih mudah dibaca dan dicek dibanding menyimpan aturan di `Map`, karena semua kemungkinan status terlihat dalam satu tempat.
- Urutan pemeriksaan di `ajukan` saya buat **bentrok dulu, baru kuota**. Alasannya, bentrok adalah pelanggaran jadwal yang paling spesifik, jadi pesan kesalahannya lebih membantu. Data baru hanya dimasukkan setelah kedua pemeriksaan lolos, sehingga jadwal tetap konsisten saat terjadi kegagalan.
- Untuk keputusan A-07, saya memilih **DITOLAK dan DIBATALKAN tidak menempati jadwal** karena peminjaman itu tidak akan pernah terjadi, sedangkan **DIAJUKAN tetap menempati jadwal tetapi tidak dihitung dalam kuota**. Alasannya, pengajuan yang belum disetujui belum benar-benar memakai jatah laptop, tetapi tetap harus mencegah dua pengajuan pada waktu yang sama.
- Kuota hanya menghitung laptop milik peminjam yang sama dengan status `DISETUJUI` atau `DIPINJAM`, sesuai aturan bisnis. Ruang dan alat lab tidak terkena kuota.

## Kendala

Kendala pertama saya adalah membedakan "menolak perpindahan" dengan "mengubah status lalu membatalkannya". Awalnya saya sempat menulis assignment status lebih dulu baru memeriksa, dan itu berbahaya karena kalau exception dilempar, status objek sudah terlanjur berubah. Saya perbaiki dengan memeriksa dulu, baru melakukan `this.status = baru` di akhir, sehingga saat gagal objek tetap pada status lama.

Kendala kedua ada di `ajukan`. Saya sempat bingung menentukan mana yang diperiksa lebih dulu, bentrok atau kuota. Setelah saya telusuri, bentrok harus lebih dulu karena menyangkut aset yang sama, sedangkan kuota menyangkut peminjam. Saya juga harus memastikan `daftar.add` tidak pernah dieksekusi kalau salah satu pemeriksaan gagal, supaya jadwal tidak berubah.

Kendala ketiga adalah menguji `ubahStatus`. Untuk membuat objek berada di status `DIPINJAM` atau `TERLAMBAT`, saya tidak bisa langsung mengubah status, karena perpindahan yang tidak sah justru akan melempar exception. Jadi saya membuat helper yang menempuh jalur sah, misalnya `DIAJUKAN -> DISETUJUI -> DIPINJAM`, baru kemudian menguji perpindahan berikutnya.

## Penggunaan AI

- Alat yang dipakai: Claude
- Bagian yang dibantu AI: menjelaskan pola exception domain dan `switch` expression, memeriksa ulang urutan validasi di `JadwalPeminjaman.ajukan`, serta membantu menyusun kerangka tes transisi status dan kuota.
- Prompt utama:
  - "Jelaskan cara mendesain exception domain supaya pesannya menyebut status asal dan tujuan, tanpa mengubah status objek saat gagal."
  - "Periksa apakah urutan pemeriksaan bentrok dan kuota di method ajukan sudah benar, dan apakah jadwal bisa berubah saat exception dilempar."
  - "Buatkan kerangka tes JUnit untuk transisi status yang sah dan tidak sah, lalu untuk kasus kuota laptop."
- Yang saya ubah atau tolak dari saran AI:
  - AI sempat menyarankan menyimpan tabel perpindahan status di `Map` statis. Saya menolaknya karena `switch` expression lebih sederhana dan semua aturan langsung terlihat.
- Satu hal yang saya pahami lebih baik sekarang: exception bukan hanya alat untuk menampilkan pesan error, tetapi juga cara menjaga agar objek tidak pernah berada di keadaan yang tidak sah. Karena itu, validasi harus selesai sebelum data atau status diubah.
