## TP19

### Screenshot
1. **Counter nama aktif** — `nameCounter` memperbarui jumlah karakter (`n/20`), warna merah jika `> 20`, dan `saveButton` aktif saat ada teks:
   ![Counter nama aktif](docs/01-counter-aktif.png)
2. **Kartu hover** — kartu non-aktif berubah gaya ke `STYLE_CARD_HOVER` saat kursor masuk:
   ![Kartu hover](docs/02-card-hover.png)
3. **Kartu terpilih dengan status detail** — kartu aktif berwarna `STYLE_CARD_SELECTED`, `deleteButton` aktif, dan `statusLabel` menampilkan detail seleksi:
   ![Kartu terpilih dengan status detail](docs/03-card-selected.png)
4. **Filter aktif dengan header `"n dari total"`** — `filterCombo` memilih role tertentu dan `countLabel` menampilkan `"n dari total"`:
   ![Filter aktif dengan header n dari total](docs/04-filter-count.png)

### Tabel Uji (Bagian B)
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
| 16 | Pilih role di `filterCombo` | Tampil sesuai `findByType()`, `countLabel` `"n dari total"` | *(isi setelah run)* | `ActionEvent` (`onAction="#handleFilter"`) |
| 17 | Klik `Urut ATK` lalu klik lagi | Toggle urutan ATK menurun / bawaan Model tanpa NPE | *(isi setelah run)* | `ActionEvent` (`onAction="#handleSort"`) |

### Regresi Matriks v0.7
| Fitur / Skenario v0.7 | Hasil | Perbaikan / Catatan |
|---|---|---|
| Tambah karakter & reset form | Lulus | Tetap didelegasikan ke `CharacterManager` tanpa mengubah alur validasi |
| Validasi nama & pesan error | Lulus | `validateName()`, `showError()`, dan `clearMessage()` dipertahankan |
| Daftar kartu & ringkasan rata-rata level | Lulus | `refreshList()` kini menyertakan filter role dan salinan *sort* ATK tanpa memutasi urutan di Model |
| Kontrol hapus karakter terpilih | Perbaikan | Ditambahkan `deleteButton`, `handleDelete()`, dan `updateDeleteButtonState()` agar tombol terkunci saat belum ada kartu terpilih |

### Peta Handler
| Event | Node | Cara Mendaftar | Method |
|---|---|---|---|
| `ActionEvent` | `filterCombo` (`ComboBox<String>`) | FXML (`onAction="#handleFilter"`) | `handleFilter()` |
| `ActionEvent` | `sortButton` (`Button`) | FXML (`onAction="#handleSort"`) | `handleSort()` |
| `ActionEvent` | `nameField` (`TextField`) | FXML (`onAction="#handleSave"`) | `handleSave()` |
| `KeyEvent` | `nameField` (`TextField`) | FXML (`onKeyPressed="#handleNameKey"`) | `handleNameKey(KeyEvent)` |
| `ChangeListener<String>` | `nameField.textProperty()` | Java (`addListener(nameTextListener)`) | `nameTextListener` (`updateNameCounterAndButton`, `clearMessage`) |
| `ActionEvent` | `saveButton` (`Button`) | FXML (`onAction="#handleSave"`) | `handleSave()` |
| `ActionEvent` | `resetButton` (`Button`) | FXML (`onAction="#handleReset"`) | `handleReset()` |
| `ActionEvent` | `deleteButton` (`Button`) | FXML (`onAction="#handleDelete"`) | `handleDelete()` |
| `MouseEvent` (enter) | `card` (`Label` dinamis) | Java (`setOnMouseEntered`) | lambda di `createCard(Character)` |
| `MouseEvent` (exited) | `card` (`Label` dinamis) | Java (`setOnMouseExited`) | lambda di `createCard(Character)` |
| `MouseEvent` (clicked) | `card` (`Label` dinamis) | Java (`setOnMouseClicked`) | lambda di `createCard(Character)` |

### Dokumen Bagian D
- Google Docs Bagian D: [https://docs.google.com/document/d/1BWiK7AdiFO6sruK-zHglX--VWQWW95740AEjSwzl7mc/edit?usp=sharing]
