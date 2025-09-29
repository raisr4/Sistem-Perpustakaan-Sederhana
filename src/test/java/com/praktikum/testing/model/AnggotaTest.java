package com.praktikum.testing.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Class Model Anggota")
public class AnggotaTest {

    private Anggota anggotaMhs;
    private Anggota anggotaDosen;

    @BeforeEach
    void setUp() {
        anggotaMhs = new Anggota("A001", "Ani", "ani@mail.com", "081234", Anggota.TipeAnggota.MAHASISWA);
        anggotaDosen = new Anggota("A002", "Budi", "budi@mail.com", "081235", Anggota.TipeAnggota.DOSEN);
    }

    @Test
    @DisplayName("Constructor, Getters, dan Setter dasar harus bekerja")
    void testBasicProperties() {
        assertEquals("A001", anggotaMhs.getIdAnggota());
        assertEquals("Ani", anggotaMhs.getNama());
        assertTrue(anggotaMhs.isAktif()); // Default aktif = true
        anggotaMhs.setAktif(false);
        assertFalse(anggotaMhs.isAktif());

        // Cek set/get Tipe Anggota
        anggotaMhs.setTipeAnggota(Anggota.TipeAnggota.UMUM);
        assertEquals(Anggota.TipeAnggota.UMUM, anggotaMhs.getTipeAnggota());
    }

    // --- Pengujian Logika Batas Pinjam (Branch Coverage) ---

    @Test
    @DisplayName("getBatasPinjam harus sesuai TipeAnggota")
    void testGetBatasPinjam() {
        assertEquals(3, anggotaMhs.getBatasPinjam(), "Mahasiswa harus 3");
        assertEquals(10, anggotaDosen.getBatasPinjam(), "Dosen harus 10");

        Anggota anggotaUmum = new Anggota("A003", "Cica", "cica@mail.com", "081236", Anggota.TipeAnggota.UMUM);
        assertEquals(5, anggotaUmum.getBatasPinjam(), "Umum harus 5");
    }

    @Test
    @DisplayName("bolehPinjamLagi harus true jika aktif dan pinjaman < batas")
    void testBolehPinjamLagiTrue() {
        assertTrue(anggotaMhs.bolehPinjamLagi());
    }

    @Test
    @DisplayName("bolehPinjamLagi harus false jika tidak aktif")
    void testBolehPinjamLagiTidakAktif() {
        anggotaMhs.setAktif(false);
        assertFalse(anggotaMhs.bolehPinjamLagi());
    }

    @Test
    @DisplayName("bolehPinjamLagi harus false jika batas tercapai")
    void testBolehPinjamLagiBatasTercapai() {
        anggotaMhs.tambahBukuDipinjam("B1");
        anggotaMhs.tambahBukuDipinjam("B2");
        anggotaMhs.tambahBukuDipinjam("B3");

        assertEquals(3, anggotaMhs.getJumlahBukuDipinjam());
        assertFalse(anggotaMhs.bolehPinjamLagi());
    }

    @Test
    @DisplayName("tambahBukuDipinjam dan hapusBukuDipinjam harus bekerja")
    void testKelolaBukuDipinjam() {
        anggotaMhs.tambahBukuDipinjam("B4");
        anggotaMhs.tambahBukuDipinjam("B5");
        assertEquals(2, anggotaMhs.getJumlahBukuDipinjam());
        assertTrue(anggotaMhs.getIdBukuDipinjam().contains("B4"));

        anggotaMhs.tambahBukuDipinjam("B4"); // coba tambah duplikat
        assertEquals(2, anggotaMhs.getJumlahBukuDipinjam(), "Buku duplikat tidak boleh ditambahkan");

        anggotaMhs.hapusBukuDipinjam("B4");
        assertEquals(1, anggotaMhs.getJumlahBukuDipinjam());
        assertFalse(anggotaMhs.getIdBukuDipinjam().contains("B4"));
    }

    // --- Pengujian equals() dan hashCode() ---

    @Test
    @DisplayName("equals() harus true untuk ID Anggota yang sama")
    void testEqualsTrue() {
        Anggota anggotaSama = new Anggota("A001", "Nama Beda", "emailbeda@mail.com", "00000", Anggota.TipeAnggota.DOSEN);
        assertTrue(anggotaMhs.equals(anggotaSama));
    }

    @Test
    @DisplayName("equals() harus false jika ID berbeda atau objek lain")
    void testEqualsFalse() {
        assertFalse(anggotaMhs.equals(anggotaDosen)); // beda ID
        assertFalse(anggotaMhs.equals(null));         // dibanding null
        assertFalse(anggotaMhs.equals("String"));     // dibanding tipe lain
    }

    @Test
    @DisplayName("hashCode() harus sama jika ID sama")
    void testHashCode() {
        Anggota anggotaSama = new Anggota("A001", "Nama Lain", "xxx@mail.com", "99999", Anggota.TipeAnggota.UMUM);
        assertEquals(anggotaMhs.hashCode(), anggotaSama.hashCode());
    }

    // --- Pengujian toString() ---

    @Test
    @DisplayName("toString() harus menampilkan informasi lengkap")
    void testToString() {
        anggotaMhs.tambahBukuDipinjam("B10");
        anggotaMhs.setAktif(true);

        String result = anggotaMhs.toString();
        assertNotNull(result);
        assertTrue(result.contains("A001"));
        assertTrue(result.contains("Ani"));
        assertTrue(result.contains("ani@mail.com"));
        assertTrue(result.contains("081234"));
        assertTrue(result.contains("MAHASISWA"));
        assertTrue(result.contains("1"));    // jumlah buku dipinjam
        assertTrue(result.contains("true")); // aktif
    }
}
