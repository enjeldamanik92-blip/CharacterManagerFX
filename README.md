# CharacterManagerFX — v0.8 Event & Layering Notes

## Perilaku Buatan Sendiri: Toggle Urutkan Berdasarkan ATK (`handleSort`)
- **Event:** `ActionEvent` via `onAction="#handleSort"` pada `Button` `fx:id="sortButton"` di header.
- **Lapisan:**
  - **View (`CharacterView.fxml`):** Menyediakan tombol `Urut ATK`.
  - **Controller (`CharacterController.java`):** Membalik flag `sortByAttackDesc`, mengubah label tombol (`Urut ATK` / `Urut: ATK ↓`), lalu mengurutkan salinan daftar tampilan memakai `Comparator.comparingInt(Character::getAttackPower).reversed()` tanpa mengubah urutan asli di Model.
  - **Model (`CharacterManager.java`):** Tetap menjadi sumber kebenaran data dan tidak dimutasi oleh urutan tampilan.

## Tabel Uji (17 Kasus)
| No | Aksi | Hasil Diharapkan | Hasil Nyata | Konsep Event yang Diuji |
|---|---|---|---|---|
| 1 | Buka aplikasi awal | Daftar kosong, `0 dari 0`, `saveButton` & `deleteButton` nonaktif | *(isi setelah run)* | Lifecycle FXMLLoader & `initialize()` |
| 2 | Ketik 1 huruf di `nameField` | Counter `1/20`, `saveButton` aktif, error hilang | *(isi setelah run)* | `ChangeListener` pada `textProperty()` |
| 3 | Hapus isi `nameField` hingga kosong | Counter `0/20`, `saveButton` nonaktif | *(isi setelah run)* | `ChangeListener` & state binding |
| 4 | Ketik >20 karakter di `nameField` | Counter merah `n/20`, validasi saat simpan menolak | *(isi setelah run)* | `ChangeListener` & validasi boundary |
| 5 | Tekan `Enter` di `nameField` (valid) | Karakter tersimpan, form reset, kartu muncul | *(isi setelah run)* | `ActionEvent` (`onAction="#handleSave"`) |
| 6 | Klik `Simpan` dengan nama duplikat | Pesan error "Nama sudah dipakai", list tidak berubah | *(isi setelah run)* | `ActionEvent` & delegasi Model |
| 7 | Tekan `Esc` di `nameField` | Form reset, pesan bersih, seleksi batal | *(isi setelah run)* | `KeyEvent` (`onKeyPressed`, `KeyCode.ESCAPE`) |
| 8 | Klik `Reset` | Form & pesan kosong, fokus ke `nameField` | *(isi setelah run)* | `ActionEvent` (`onAction="#handleReset"`) |
| 9 | Hover masuk ke kartu non-aktif | Warna kartu berubah ke hover | *(isi setelah run)* | `MouseEvent` (`setOnMouseEntered`) |
| 10 | Hover keluar dari kartu non-aktif | Warna kembali normal | *(isi setelah run)* | `MouseEvent` (`setOnMouseExited`) |
| 11 | Klik 1x kartu | Kartu terpilih (biru), `deleteButton` aktif | *(isi setelah run)* | `MouseEvent` (`setOnMouseClicked`) |
| 12 | Hover masuk/keluar kartu terpilih | Warna terpilih tidak tertimpa hover | *(isi setelah run)* | Guard state pada hover handler |
| 13 | Klik 1x lagi kartu yang sama | Seleksi batal, `deleteButton` nonaktif | *(isi setelah run)* | Toggle selection on click |
| 14 | Klik ganda kartu | Nama tersalin ke `nameField`, fokus pindah, kartu tetap terpilih | *(isi setelah run)* | `MouseEvent` (`getClickCount() == 2`) |
| 15 | Klik `Hapus Terpilih` | Karakter terhapus via `removeCharacter()`, `deleteButton` nonaktif | *(isi setelah run)* | `ActionEvent` & mutasi Model |
| 16 | Pilih role di `filterCombo` *(kasus sendiri)* | Tampil sesuai `findByType()`, `countLabel` `"n dari total"` | *(isi setelah run)* | `ActionEvent` (`onAction="#handleFilter"`) |
| 17 | Klik `Urut ATK` lalu klik lagi *(kasus sendiri)* | Tampilan toggle ATK menurun / urutan Model tanpa NPE | *(isi setelah run)* | `ActionEvent` (`onAction="#handleSort"`) |