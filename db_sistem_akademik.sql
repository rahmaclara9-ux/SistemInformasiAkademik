-- Database Sistem Informasi Akademik SMP
-- Disusun berdasarkan struktur tabel pada jurnal:
-- "Perancangan Sistem Informasi Sistem Akademik Berbasis Web pada SMP 2 Klari" (2021)
-- Struktur dibuat sederhana untuk kebutuhan pengumpulan database.

CREATE DATABASE IF NOT EXISTS db_sistem_akademik
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_general_ci;

USE db_sistem_akademik;

SET FOREIGN_KEY_CHECKS = 0;

DROP TABLE IF EXISTS tb_nilai;
DROP TABLE IF EXISTS tb_siswa;
DROP TABLE IF EXISTS tb_kelas;
DROP TABLE IF EXISTS tb_pelajaran;
DROP TABLE IF EXISTS tb_guru;
DROP TABLE IF EXISTS tb_admin;

SET FOREIGN_KEY_CHECKS = 1;

-- 1. Tabel Admin
CREATE TABLE tb_admin (
    Kode_admin CHAR(4) NOT NULL,
    Nama_admin VARCHAR(100) NOT NULL,
    Username VARCHAR(100) NOT NULL,
    Password VARCHAR(100) NOT NULL,
    PRIMARY KEY (Kode_admin),
    UNIQUE KEY uq_admin_username (Username)
) ENGINE=InnoDB;

-- 2. Tabel Guru
CREATE TABLE tb_guru (
    Kode_guru CHAR(4) NOT NULL,
    Nama_guru VARCHAR(100) NOT NULL,
    Nip VARCHAR(25),
    Alamat VARCHAR(100),
    Kelamin ENUM('L','P'),
    Status_aktif ENUM('No','Yes') DEFAULT 'Yes',
    PRIMARY KEY (Kode_guru)
) ENGINE=InnoDB;

-- 3. Tabel Kelas
CREATE TABLE tb_kelas (
    Kode_kelas CHAR(4) NOT NULL,
    Tahun_ajar VARCHAR(25),
    Kelas VARCHAR(10),
    Nama_kelas VARCHAR(100),
    Kd_guru CHAR(4),
    Status_aktif ENUM('No','Yes') DEFAULT 'Yes',
    PRIMARY KEY (Kode_kelas),
    CONSTRAINT fk_kelas_guru
      FOREIGN KEY (Kd_guru) REFERENCES tb_guru (Kode_guru)
      ON UPDATE CASCADE ON DELETE SET NULL
) ENGINE=InnoDB;

-- 4. Tabel Pelajaran
CREATE TABLE tb_pelajaran (
    Kode_pelajaran CHAR(4) NOT NULL,
    Nama_pelajaran VARCHAR(100) NOT NULL,
    Keterangan VARCHAR(100),
    PRIMARY KEY (Kode_pelajaran)
) ENGINE=InnoDB;

-- 5. Tabel Siswa
CREATE TABLE tb_siswa (
    Kode_siswa CHAR(4) NOT NULL,
    Nis VARCHAR(25),
    Nama_siswa VARCHAR(100) NOT NULL,
    Kelamin ENUM('L','P'),
    Agama VARCHAR(100),
    Tanggal_lahir DATE,
    Tempat_lahir VARCHAR(100),
    Alamat VARCHAR(100),
    No_telepon VARCHAR(100),
    Tahun_angkatan VARCHAR(4),
    Foto VARCHAR(100),
    Status_aktif ENUM('Yes','No') DEFAULT 'Yes',
    PRIMARY KEY (Kode_siswa),
    UNIQUE KEY uq_siswa_nis (Nis)
) ENGINE=InnoDB;

-- 6. Tabel Nilai
CREATE TABLE tb_nilai (
    Id VARCHAR(50) NOT NULL,
    Semester VARCHAR(25),
    Kode_pelajaran CHAR(4) NOT NULL,
    Kode_guru CHAR(4) NOT NULL,
    Kode_kelas CHAR(4) NOT NULL,
    Kode_siswa CHAR(4) NOT NULL,
    Nilai_tugas1 VARCHAR(25),
    Nilai_tugas2 VARCHAR(25),
    Nilai_uts VARCHAR(25),
    Nilai_uas VARCHAR(25),
    Keterangan VARCHAR(100),
    PRIMARY KEY (Id),
    CONSTRAINT fk_nilai_pelajaran
      FOREIGN KEY (Kode_pelajaran) REFERENCES tb_pelajaran (Kode_pelajaran)
      ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_nilai_guru
      FOREIGN KEY (Kode_guru) REFERENCES tb_guru (Kode_guru)
      ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_nilai_kelas
      FOREIGN KEY (Kode_kelas) REFERENCES tb_kelas (Kode_kelas)
      ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_nilai_siswa
      FOREIGN KEY (Kode_siswa) REFERENCES tb_siswa (Kode_siswa)
      ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB;
