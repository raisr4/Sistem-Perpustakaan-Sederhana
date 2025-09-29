package com.praktikum.testing.util;

import com.praktikum.testing.model.Buku;
import com.praktikum.testing.model.Anggota;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Validasi Utils")
public class ValidationUtilsTest {

    // --- (BAGIAN INI TETAP, HANYA DIPINDAHKAN KE ATAS UNTUK KETERATURAN) ---

    @Test
    @DisplayName("Email null harus mengembalikan false")
    void testEmailNull() {
        assertFalse(ValidationUtils.isValidEmail(null));
    }

    @DisplayName("Email valid harus mengembalikan true")
    @Test
    void testEmailValid() {
        assertTrue(ValidationUtils.isValidEmail("mahasiswa@univ.ac.id"));
        assertTrue(ValidationUtils.isValidEmail("test@gmail.com"));
        assertTrue(ValidationUtils.isValidEmail("user733@domain.org"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "email-tanpa-at.com", "email@", "@domain.com"})
    @DisplayName("Email tidak valid harus mengembalikan false")
    void testEmailTidakValid(String emailTidakValid) {
        assertFalse(ValidationUtils.isValidEmail(emailTidakValid));
    }

    @DisplayName("Nomor telepon valid harus mengembalikan true")
    @Test
    void testNomorTeleponValid() {
        assertTrue(ValidationUtils.isValidNomorTelepon("081234567890"));
        assertTrue(ValidationUtils.isValidNomorTelepon("+628123456789"));
        assertTrue(ValidationUtils.isValidNomorTelepon("0812-3456-7890"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "123456789", "07123456789", "081234", "07123456789012345"})
    @DisplayName("Nomor telepon tidak valid harus mengembalikan false")
    void testNomorTeleponTidakValid(String teleponTidakValid) {
        assertFalse(ValidationUtils.isValidNomorTelepon(teleponTidakValid));
    }

    @Test
    @DisplayName("String valid harus mengembalikan true")
    void testStringValid() {
        assertTrue(ValidationUtils.isValidString("teks"));
        assertTrue(ValidationUtils.isValidString("teks dengan spasi"));
        assertFalse(ValidationUtils.isValidString(""));
        assertFalse(ValidationUtils.isValidString(" "));
        assertFalse(ValidationUtils.isValidString(null));
    }

    @Test
    @DisplayName("Angka positif dan non-negatif harus valid")
    void testValidasiAngka() {
        // isAngkaPositif
        assertTrue(ValidationUtils.isAngkaPositif(1.0));
        assertTrue(ValidationUtils.isAngkaPositif(100.0));
        assertFalse(ValidationUtils.isAngkaPositif(0.0));
        assertFalse(ValidationUtils.isAngkaPositif(-1.0));

        // isAngkaNonNegatif
        assertTrue(ValidationUtils.isAngkaNonNegatif(0.0));
        assertTrue(ValidationUtils.isAngkaNonNegatif(1.0));
        assertFalse(ValidationUtils.isAngkaNonNegatif(-0.1));
        assertFalse(ValidationUtils.isAngkaNonNegatif(-1.0));
    }

    @Test
    @DisplayName("ISBN valid harus mengembalikan true")
    void testISBNValid() {
        assertTrue(ValidationUtils.isValidISBN("1234567890"));
        assertTrue(ValidationUtils.isValidISBN("1234567890123"));
        assertTrue(ValidationUtils.isValidISBN("123-456-789-0"));
    }

    // --- (PENAMBAHAN/PERBAIKAN FOKUS UNTUK MENINGKATKAN COVERAGE) ---

    // Menguji Anggota null, ID kosong, Nama kosong, Email tidak valid, Telepon tidak valid
    @Test
    @DisplayName("Anggota tidak valid harus mengembalikan false")
    void testAnggotaTidakValid() {
        // Anggota null
        assertFalse(ValidationUtils.isValidAnggota(null));

        Anggota anggota;

        // ID Anggota tidak valid (misalnya kosong atau null)
        anggota = new Anggota(null, "John Doe", "john@univ.ac.id", "081234567890", Anggota.TipeAnggota.MAHASISWA);
        assertFalse(ValidationUtils.isValidAnggota(anggota), "ID Anggota null harus gagal");

        // Nama Anggota tidak valid
        anggota = new Anggota("A001", "", "john@univ.ac.id", "081234567890", Anggota.TipeAnggota.MAHASISWA);
        assertFalse(ValidationUtils.isValidAnggota(anggota), "Nama kosong harus gagal");

        // Email Anggota tidak valid (misalnya tanpa @)
        anggota = new Anggota("A001", "John Doe", "john.com", "081234567890", Anggota.TipeAnggota.MAHASISWA);
        assertFalse(ValidationUtils.isValidAnggota(anggota), "Email tidak valid harus gagal");

        // Nomor Telepon Anggota tidak valid (misalnya terlalu pendek)
        anggota = new Anggota("A001", "John Doe", "john@univ.ac.id", "123", Anggota.TipeAnggota.MAHASISWA);
        assertFalse(ValidationUtils.isValidAnggota(anggota), "Nomor telepon tidak valid harus gagal");

        // Tipe Anggota null
        anggota = new Anggota("A001", "John Doe", "john@univ.ac.id", "081234567890", null);
        assertFalse(ValidationUtils.isValidAnggota(anggota), "Tipe Anggota null harus gagal"); // Menargetkan if (anggota.getTipeAnggota() == null)
    }

    @Test
    @DisplayName("Anggota valid harus mengembalikan true")
    void testAnggotaValid() {
        Anggota anggota = new Anggota("A001", "John Doe", "john@univ.ac.id",
                "081234567890", Anggota.TipeAnggota.MAHASISWA);
        assertTrue(ValidationUtils.isValidAnggota(anggota));
    }


    @Test
    @DisplayName("Buku valid harus mengembalikan true")
    void testBukuValid() {
        Buku buku = new Buku("1234567890", "Pemrograman Java", "John Doe", 5, 150000.0);
        assertTrue(ValidationUtils.isValidBuku(buku));
    }

    // Gabungan semua skenario kegagalan Buku dalam satu Test untuk kerapian
    @Test
    @DisplayName("Buku dengan data tidak valid (semua skenario) harus mengembalikan false")
    void testBukuSemuaSkenarioTidakValid() {
        // Skenario 1: Buku null
        assertFalse(ValidationUtils.isValidBuku(null), "Buku null harus gagal");

        // Skenario 2: ISBN tidak valid
        Buku bukuIsbnTidakValid = new Buku("123", "Judul", "Pengarang", 5, 100000.0);
        assertFalse(ValidationUtils.isValidBuku(bukuIsbnTidakValid), "ISBN tidak valid harus gagal");

        // Skenario 3: Judul kosong
        Buku bukuJudulKosong = new Buku("1234567890", "", "Pengarang", 5, 100000.0);
        assertFalse(ValidationUtils.isValidBuku(bukuJudulKosong), "Judul kosong harus gagal"); // Menargetkan isValidString(buku.getJudul())

        // Skenario 4: Pengarang null
        Buku bukuPengarangNull = new Buku("1234567890", "Judul", null, 5, 100000.0);
        assertFalse(ValidationUtils.isValidBuku(bukuPengarangNull), "Pengarang null harus gagal"); // Menargetkan isValidString(buku.getPengarang())

        // Skenario 5: Jumlah total negatif (sudah ada, dimasukkan ke sini)
        Buku bukuJumlahNegatif = new Buku("1234567890", "Judul", "Pengarang", -5, 100000.0);
        assertFalse(ValidationUtils.isValidBuku(bukuJumlahNegatif), "Jumlah total negatif harus gagal");

        // Skenario 6: Jumlah total nol
        Buku bukuJumlahNol = new Buku("1234567890", "Judul", "Pengarang", 0, 100000.0);
        assertFalse(ValidationUtils.isValidBuku(bukuJumlahNol), "Jumlah total nol harus gagal"); // Menargetkan buku.getJumlahTotal() > 0

        // Skenario 7: Harga negatif
        Buku bukuHargaNegatif = new Buku("1234567890", "Judul", "Pengarang", 5, -100000.0);
        assertFalse(ValidationUtils.isValidBuku(bukuHargaNegatif), "Harga negatif harus gagal");

        // Skenario 8: Jumlah tersedia lebih dari jumlah total
        Buku bukuTersediaLebih = new Buku("1234567890", "Judul", "Pengarang", 5, 100000.0);
        bukuTersediaLebih.setJumlahTersedia(6);
        assertFalse(ValidationUtils.isValidBuku(bukuTersediaLebih), "Jml tersedia > Jml total harus gagal");

        // Skenario 9: Jumlah tersedia negatif
        Buku bukuTersediaNegatif = new Buku("1234567890", "Judul", "Pengarang", 5, 100000.0);
        bukuTersediaNegatif.setJumlahTersedia(-1);
        assertFalse(ValidationUtils.isValidBuku(bukuTersediaNegatif), "Jml tersedia negatif harus gagal"); // Menargetkan buku.getJumlahTersedia() < 0
    }
}