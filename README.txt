SISTEM INFORMASI AKADEMIK SMP - NETBEANS

Isi:
- Project Java Swing (Maven) untuk dibuka di NetBeans.
- Tab CRUD sederhana untuk Admin, Guru, Siswa, Kelas, Pelajaran, dan Nilai.
- Database db_sistem_akademik.sql.

CARA MENJALANKAN:
1. Jalankan Apache dan MySQL dari XAMPP.
2. Buka phpMyAdmin, lalu Import file db_sistem_akademik.sql.
3. Buka NetBeans -> File -> Open Project.
4. Pilih folder SistemInformasiAkademik.
5. Pastikan koneksi MySQL menggunakan:
   Host     : localhost
   Port     : 3306
   Database : db_sistem_akademik
   Username : root
   Password : (kosong)
6. Jika MySQL kamu memakai username/password lain, ubah nilai USER dan PASSWORD
   di src/main/java/akademik/Koneksi.java.
7. Jalankan project (Run Project / F6). Maven akan mengambil MySQL Connector/J.

CATATAN:
- Project ini menggunakan Java Swing dan Maven.
- Fitur tambah, ubah, hapus, dan refresh tersedia pada masing-masing tab.
- Masukkan data master terlebih dahulu (Guru, Siswa, Kelas, Pelajaran)
  sebelum memasukkan data Nilai agar relasi foreign key terpenuhi.
- Kolom tanggal pada Siswa gunakan format YYYY-MM-DD.
