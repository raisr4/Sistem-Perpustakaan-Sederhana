package com.praktikum.testing.service;

import com.praktikum.testing.model.Anggota;
import com.praktikum.testing.model.Peminjaman;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Nested; // Menggunakan Nested untuk kerapian
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Kalkulator Denda")
public class KalkulatorDendaTest {

    private KalkulatorDenda kalkulatorDenda;
    private Anggota anggotaMahasiswa;
    private Anggota anggotaDosen;
    private Anggota anggotaUmum;

    @BeforeEach
    void setup() {
        kalkulatorDenda = new KalkulatorDenda();
        anggotaMahasiswa = new Anggota("M001", "John Student", "john@email.id",
                "081234567890", Anggota.TipeAnggota.MAHASISWA);
        anggotaDosen = new Anggota("D001", "Dr. Faculty", "faculty@univ.ac.id",
                "081234567891", Anggota.TipeAnggota.DOSEN);
        anggotaUmum = new Anggota("U001", "Public User", "user@email.com",
                "081234567892", Anggota.TipeAnggota.UMUM);
    }

    // =======================================================
    // A. HITUNG DENDA (Fokus pada Logika Utama)
    // =======================================================

    @Nested
    @DisplayName("A. Hitung Denda (hitungDenda)")
    class HitungDendaTests {

        @Test
        @DisplayName("Tidak ada denda untuk peminjaman yang tidak terlambat")
        void testTidakAdaDendaUntukPeminjamanTidakTerlambat() {
            LocalDate tanggalPinjam = LocalDate.now().minusDays(5);
            LocalDate tanggalJatuhTempo = LocalDate.now().plusDays(5);

            Peminjaman peminjaman = new Peminjaman("P001", "1234567890",
                    tanggalPinjam, tanggalJatuhTempo);

            double dendaAktual = kalkulatorDenda.hitungDenda(peminjaman, anggotaMahasiswa);
            assertEquals(0.0, dendaAktual, "Denda harus 0 untuk peminjaman yang tidak terlambat");
        }

        @Test
        @DisplayName("Hitung denda mahasiswa 3 hari terlambat")
        void testHitungDendaMahasiswaTigaHariTerlambat() {
            LocalDate tanggalPinjam = LocalDate.now().minusDays(10);
            LocalDate tanggalJatuhTempo = LocalDate.now().minusDays(3); // 3 hari terlambat

            Peminjaman peminjaman = new Peminjaman("P001", "1234567890",
                    tanggalPinjam, tanggalJatuhTempo);

            double dendaAktual = kalkulatorDenda.hitungDenda(peminjaman, anggotaMahasiswa);
            // 3 hari * 1000 = 3000
            assertEquals(3000.0, dendaAktual, "3 hari * 1000 harus sama dengan 3000");
        }

        @Test
        @DisplayName("Hitung denda dosen 5 hari terlambat")
        void testHitungDendaDosen() {
            LocalDate tanggalPinjam = LocalDate.now().minusDays(12);
            LocalDate tanggalJatuhTempo = LocalDate.now().minusDays(5); // 5 hari terlambat

            Peminjaman peminjaman = new Peminjaman("P001", "1234567890",
                    tanggalPinjam, tanggalJatuhTempo);

            double dendaAktual = kalkulatorDenda.hitungDenda(peminjaman, anggotaDosen);
            // 5 hari * 2500 = 12500
            assertEquals(12500.0, dendaAktual, "5 hari * 2500 harus sama dengan 12500");
        }

        @Test
        @DisplayName("Hitung denda umum 10 hari terlambat")
        void testHitungDendaUmum() {
            LocalDate tanggalPinjam = LocalDate.now().minusDays(15);
            LocalDate tanggalJatuhTempo = LocalDate.now().minusDays(10); // 10 hari terlambat

            Peminjaman peminjaman = new Peminjaman("P001", "1234567890",
                    tanggalPinjam, tanggalJatuhTempo);

            double dendaAktual = kalkulatorDenda.hitungDenda(peminjaman, anggotaUmum);
            // 10 hari * 1500 = 15000
            assertEquals(15000.0, dendaAktual, "10 hari * 1500 harus sama dengan 15000");
        }

        @Test
        @DisplayName("Denda tidak boleh melebihi batas maksimal Mahasiswa (50000)")
        void testDendaTidakMelebihiBatasMaksimalMahasiswa() {
            // Peminjaman sangat terlambat (100 hari)
            LocalDate tanggalPinjam = LocalDate.now().minusDays(107);
            LocalDate tanggalJatuhTempo = LocalDate.now().minusDays(100); // 100 hari terlambat

            Peminjaman peminjaman = new Peminjaman("P001", "1234567890",
                    tanggalPinjam, tanggalJatuhTempo);

            double dendaAktual = kalkulatorDenda.hitungDenda(peminjaman, anggotaMahasiswa);
            // Seharusnya 100 hari * 1000 = 100000.0, tapi maks mahasiswa 50000.0
            assertEquals(50000.0, dendaAktual, "Denda tidak boleh melebihi batas maksimal mahasiswa");
        }

        @Test
        @DisplayName("Exception untuk parameter null")
        void testExceptionParameterNull() {
            // Peminjaman null
            assertThrows(IllegalArgumentException.class, () ->
                            kalkulatorDenda.hitungDenda(null, anggotaMahasiswa),
                    "Harus throw exception untuk peminjaman null");

            // Anggota null
            Peminjaman peminjaman = new Peminjaman("P001", "1234567890",
                    LocalDate.now(), LocalDate.now().plusDays(1));

            assertThrows(IllegalArgumentException.class, () ->
                            kalkulatorDenda.hitungDenda(peminjaman, null),
                    "Harus throw exception untuk anggota null");
        }
    }

    // =======================================================
    // B. PENGATURAN TARIF & MAKSIMAL (Fokus pada Switch Case)
    // =======================================================

    @Nested
    @DisplayName("B. Tarif dan Maksimal Denda")
    class TarifMaksimalTests {

        @Test
        @DisplayName("Get tarif denda harian sesuai tipe anggota")
        void testGetTarifDendaHarian() {
            assertEquals(1000.0, kalkulatorDenda.getTarifDendaHarian(Anggota.TipeAnggota.MAHASISWA));
            assertEquals(2500.0, kalkulatorDenda.getTarifDendaHarian(Anggota.TipeAnggota.DOSEN));
            assertEquals(1500.0, kalkulatorDenda.getTarifDendaHarian(Anggota.TipeAnggota.UMUM));

            // Menargetkan exception untuk Anggota.TipeAnggota null (untuk coverage)
            assertThrows(IllegalArgumentException.class, () ->
                    kalkulatorDenda.getTarifDendaHarian(null), "Harus throw exception untuk tipe anggota null");
        }

        @Test
        @DisplayName("Get denda maksimal sesuai tipe anggota")
        void testGetDendaMaksimal() {
            assertEquals(50000.0, kalkulatorDenda.getDendaMaximal(Anggota.TipeAnggota.MAHASISWA));
            assertEquals(100000.0, kalkulatorDenda.getDendaMaximal(Anggota.TipeAnggota.DOSEN));
            assertEquals(75000.0, kalkulatorDenda.getDendaMaximal(Anggota.TipeAnggota.UMUM));

            // Menargetkan exception untuk Anggota.TipeAnggota null (untuk coverage)
            assertThrows(IllegalArgumentException.class, () ->
                    kalkulatorDenda.getDendaMaximal(null), "Harus throw exception untuk tipe anggota null");
        }
    }

    // =======================================================
    // C. PENGUJIAN DESKRIPSI (Fokus pada Branch Coverage)
    // =======================================================

    @Nested
    @DisplayName("C. Deskripsi Denda (getDeskripsiDenda)")
    class DeskripsiDendaTests {

        @Test
        @DisplayName("Denda nol atau negatif harus mengembalikan 'Tidak ada denda'")
        void testGetDeskripsiDendaNolAtauNegatif() {
            // Test Denda Nol
            assertEquals("Tidak ada denda", kalkulatorDenda.getDeskripsiDenda(0.0), "Denda 0.0 harus 'Tidak ada denda'");
            // Test Denda Negatif (cabang yang sering terlewat)
            assertEquals("Tidak ada denda", kalkulatorDenda.getDeskripsiDenda(-1000.0), "Denda negatif harus 'Tidak ada denda'");
        }

        @Test
        @DisplayName("Deskripsi denda harus menguji semua batas kategori")
        void testDeskripsiDendaBatasKategori() {
            // Test Batas 1: Denda Ringan (0 < Denda < 10000)
            assertEquals("Denda ringan", kalkulatorDenda.getDeskripsiDenda(1.0), "Denda 1.0 harus 'Denda ringan'");
            assertEquals("Denda ringan", kalkulatorDenda.getDeskripsiDenda(9999.99), "Denda 9999.99 harus 'Denda ringan'");

            // Test Batas 2: Denda Sedang (10000 <= Denda < 50000)
            assertEquals("Denda sedang", kalkulatorDenda.getDeskripsiDenda(10000.0), "Tepat 10000 harus 'Denda sedang'");
            assertEquals("Denda sedang", kalkulatorDenda.getDeskripsiDenda(49999.99), "Di bawah 50000 harus 'Denda sedang'");

            // Test Batas 3: Denda Berat (Denda >= 50000)
            assertEquals("Denda berat", kalkulatorDenda.getDeskripsiDenda(50000.0), "Tepat 50000 harus 'Denda berat'");
            assertEquals("Denda berat", kalkulatorDenda.getDeskripsiDenda(150000.0), "Di atas 50000 harus 'Denda berat'");
        }
    }

    // =======================================================
    // D. UTILITAS (Fokus pada adaDenda)
    // =======================================================

    @Nested
    @DisplayName("D. Utilitas (adaDenda)")
    class UtilitasTests {

        @Test
        @DisplayName("Cek ada denda")
        void testAdaDenda() {
            // Peminjaman terlambat (harus True)
            LocalDate tanggalJatuhTempoTerlambat = LocalDate.now().minusDays(1);
            Peminjaman peminjamanTerlambat = new Peminjaman("P001", "1234567890",
                    LocalDate.now().minusDays(5), tanggalJatuhTempoTerlambat);

            assertTrue(kalkulatorDenda.adaDenda(peminjamanTerlambat), "Peminjaman terlambat harus ada denda");

            // Peminjaman tidak terlambat (harus False)
            Peminjaman peminjamanTidakTerlambat = new Peminjaman("P002",
                    "1234567890", LocalDate.now().minusDays(5),
                    LocalDate.now().plusDays(1));

            assertFalse(kalkulatorDenda.adaDenda(peminjamanTidakTerlambat), "Peminjaman tidak terlambat harus tidak ada denda");

            // Peminjaman null (harus False)
            assertFalse(kalkulatorDenda.adaDenda(null), "Peminjaman null harus tidak ada denda");
        }
    }
}