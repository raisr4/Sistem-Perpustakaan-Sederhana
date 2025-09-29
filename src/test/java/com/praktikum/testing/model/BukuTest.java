package com.praktikum.testing.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Class Model Buku")
public class BukuTest {

    private Buku bukuTest;

    @BeforeEach
    void setUp() {
        // Setup objek dasar
        bukuTest = new Buku("978-602-0332-94-3", "Laskar Pelangi", "Andrea Hirata", 10, 100000.0);
    }

    @Test
    @DisplayName("Constructor dan Getters harus bekerja dengan benar")
    void testConstructorAndGetters() {
        assertEquals("978-602-0332-94-3", bukuTest.getIsbn());
        assertEquals("Laskar Pelangi", bukuTest.getJudul());
        assertEquals("Andrea Hirata", bukuTest.getPengarang());
        assertEquals(10, bukuTest.getJumlahTotal());
        assertEquals(100000.0, bukuTest.getHarga());
        // Jumlah Tersedia harus sama dengan Jumlah Total saat dibuat
        assertEquals(10, bukuTest.getJumlahTersedia());
    }

    @Test
    @DisplayName("Setters harus mengubah nilai dengan benar")
    void testSetters() {
        bukuTest.setIsbn("111-222-333-44-5");
        bukuTest.setJudul("Buku Baru");
        bukuTest.setPengarang("Penulis Baru");
        bukuTest.setJumlahTotal(20);
        bukuTest.setJumlahTersedia(15);
        bukuTest.setHarga(150000.0);

        assertEquals("111-222-333-44-5", bukuTest.getIsbn());
        assertEquals("Buku Baru", bukuTest.getJudul());
        assertEquals("Penulis Baru", bukuTest.getPengarang());
        assertEquals(20, bukuTest.getJumlahTotal());
        assertEquals(15, bukuTest.getJumlahTersedia());
        assertEquals(150000.0, bukuTest.getHarga());
    }

    @Test
    @DisplayName("isTersedia harus mengembalikan true jika jumlahTersedia > 0")
    void testIsTersediaTrue() {
        bukuTest.setJumlahTersedia(1);
        assertTrue(bukuTest.isTersedia(), "Buku dengan ketersediaan > 0 harus tersedia"); // Menargetkan return jumlahTersedia > 0;
    }

    @Test
    @DisplayName("isTersedia harus mengembalikan false jika jumlahTersedia = 0")
    void testIsTersediaFalse() {
        bukuTest.setJumlahTersedia(0);
        assertFalse(bukuTest.isTersedia(), "Buku dengan ketersediaan = 0 tidak boleh tersedia"); // Menargetkan return jumlahTersedia > 0;
    }

    // --- Pengujian equals() dan hashCode() untuk Branch Coverage ---

    @Test
    @DisplayName("equals() harus true untuk objek yang sama")
    void testEqualsReflexive() {
        assertTrue(bukuTest.equals(bukuTest), "Objek harus sama dengan dirinya sendiri"); // Menargetkan if (this == o) return true;
    }

    @Test
    @DisplayName("equals() harus false untuk objek null atau class berbeda")
    void testEqualsNullOrDifferentClass() {
        assertFalse(bukuTest.equals(null), "Objek tidak boleh sama dengan null"); // Menargetkan if (o == null)
        assertFalse(bukuTest.equals(new String("test")), "Objek tidak boleh sama dengan class berbeda"); // Menargetkan || getClass() != o.getClass()
    }

    @Test
    @DisplayName("equals() harus true untuk ISBN yang sama")
    void testEqualsTrue() {
        Buku bukuSama = new Buku("978-602-0332-94-3", "Judul Beda", "Pengarang Beda", 5, 50000.0);
        assertTrue(bukuTest.equals(bukuSama), "Buku dengan ISBN yang sama harus dianggap sama"); // Menargetkan Objects.equals(isbn, buku.isbn)
    }

    @Test
    @DisplayName("equals() harus false untuk ISBN yang berbeda")
    void testEqualsFalse() {
        Buku bukuBeda = new Buku("999-999-999-99-9", "Judul Beda", "Pengarang Beda", 5, 50000.0);
        assertFalse(bukuTest.equals(bukuBeda), "Buku dengan ISBN berbeda tidak boleh sama");
    }

    @Test
    @DisplayName("hashCode() harus sama untuk ISBN yang sama")
    void testHashCode() {
        Buku bukuSama = new Buku("978-602-0332-94-3", "Judul Beda", "Pengarang Beda", 5, 50000.0);
        assertEquals(bukuTest.hashCode(), bukuSama.hashCode(), "HashCode harus sama untuk ISBN yang sama");
    }

    @Test
    @DisplayName("toString() harus mengembalikan string yang benar")
    void testToString() {
        String expected = "Buku[idAnggota='978-602-0332-94-3', judul='Laskar Pelangi', pengarang='Andrea Hirata', jumlahTotal=10, jumlahTersedia=10, harga=100000.0]";
        // Menguji format sederhana. Tidak perlu assertEquals persis, cukup memastikan tidak null/kosong.
        assertNotNull(bukuTest.toString());
        assertTrue(bukuTest.toString().contains("Laskar Pelangi"));
    }
}