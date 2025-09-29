package com.praktikum.testing.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Class Model Peminjaman")
public class PeminjamanTest {

    private final LocalDate hariIni = LocalDate.now();
    private final LocalDate jatuhTempo = hariIni.minusDays(5);
    private Peminjaman peminjamanTest;

    // --- Constructor dan Getters/Setters ---

    @Test
    @DisplayName("Constructor dan Getters/Setters harus bekerja dengan benar")
    void testConstructorAndSetters() {
        Peminjaman p = new Peminjaman("P001", "B001", hariIni, hariIni.plusDays(7));

        // Test Constructor
        assertEquals("P001", p.getIdPeminjaman());
        assertFalse(p.isSudahDikembalikan(), "Awalnya harus belum dikembalikan"); // Default false

        // Test Setters
        p.setTanggalKembali(hariIni.plusDays(3)); // Menargetkan setTanggalKembali
        p.setSudahDikembalikan(true); // Menargetkan setSudahDikembalikan

        assertTrue(p.isSudahDikembalikan()); // Menargetkan isSudahDikembalikan
        assertEquals(hariIni.plusDays(3), p.getTanggalKembali());
    }

    // --- Pengujian Logika Keterlambatan (Branch Coverage) ---

    @Test
    @DisplayName("isTerlambat harus true ketika sudah dikembalikan dan TanggalKembali > JatuhTempo")
    void testIsTerlambatSudahDikembalikan() {
        // Arrange: Kembali 3 hari setelah jatuh tempo
        peminjamanTest = new Peminjaman("P002", "B002", hariIni.minusDays(10), jatuhTempo);
        peminjamanTest.setSudahDikembalikan(true);
        peminjamanTest.setTanggalKembali(jatuhTempo.plusDays(3)); // Kembali 3 hari terlambat

        // Act & Assert
        // Menargetkan if (sudahDikembalikan) { return tanggalKembali.isAfter(tanggalJatuhTempo); }
        assertTrue(peminjamanTest.isTerlambat(), "Harus terlambat karena sudah dikembalikan setelah jatuh tempo");
    }

    @Test
    @DisplayName("isTerlambat harus true ketika BELUM dikembalikan dan hari ini > JatuhTempo")
    void testIsTerlambatBelumDikembalikan() {
        // Arrange: Jatuh tempo 5 hari lalu, tapi belum dikembalikan (sudahDikembalikan=false)
        peminjamanTest = new Peminjaman("P003", "B003", hariIni.minusDays(15), jatuhTempo);

        // Act & Assert
        // Menargetkan return LocalDate.now().isAfter(tanggalJatuhTempo);
        assertTrue(peminjamanTest.isTerlambat(), "Harus terlambat karena hari ini sudah melewati jatuh tempo");
    }

    @Test
    @DisplayName("isTerlambat harus false ketika belum jatuh tempo")
    void testIsNotTerlambat() {
        LocalDate belumJatuhTempo = hariIni.plusDays(3);
        peminjamanTest = new Peminjaman("P004", "B004", hariIni, belumJatuhTempo);

        assertFalse(peminjamanTest.isTerlambat(), "Tidak boleh terlambat jika belum jatuh tempo");
    }

    // --- Pengujian Hari Terlambat dan Durasi (Branch Coverage) ---

    @Test
    @DisplayName("getHariTerlambat harus menghitung dengan benar jika SUDAH dikembalikan")
    void testGetHariTerlambatSudahDikembalikan() {
        // Arrange: Jatuh tempo 5 hari lalu. Kembali 3 hari setelahnya (2 hari terlambat)
        LocalDate tanggalJatuhTempo = hariIni.minusDays(5);
        LocalDate tanggalKembali = hariIni.minusDays(3);
        peminjamanTest = new Peminjaman("P005", "B005", hariIni.minusDays(10), tanggalJatuhTempo);
        peminjamanTest.setSudahDikembalikan(true);
        peminjamanTest.setTanggalKembali(tanggalKembali);

        // Act & Assert
        // Menargetkan if (sudahDikembalikan) { return ChronoUnit.DAYS.between(jatuhTempo, kembali); }
        assertEquals(2L, peminjamanTest.getHariTerlambat(), "Harus terlambat 2 hari");

        // Case tidak terlambat
        peminjamanTest.setTanggalKembali(tanggalJatuhTempo.minusDays(1)); // Kembali sebelum jatuh tempo
        assertEquals(0L, peminjamanTest.getHariTerlambat(), "Harus 0 hari terlambat jika kembali sebelum jatuh tempo"); // Menargetkan ? 0L :
    }

    @Test
    @DisplayName("getHariTerlambat harus menghitung dengan benar jika BELUM dikembalikan")
    void testGetHariTerlambatBelumDikembalikan() {
        // Arrange: Jatuh tempo 5 hari lalu. Belum dikembalikan.
        peminjamanTest = new Peminjaman("P006", "B006", hariIni.minusDays(10), jatuhTempo);
        peminjamanTest.setSudahDikembalikan(false); // Default

        // Act & Assert
        // Menargetkan return ChronoUnit.DAYS.between(jatuhTempo, LocalDate.now());
        assertEquals(5L, peminjamanTest.getHariTerlambat(), "Harus terlambat 5 hari (hingga hari ini)");

        // Case tidak terlambat (belum jatuh tempo)
        LocalDate belumJatuhTempo = hariIni.plusDays(2);
        Peminjaman p2 = new Peminjaman("P007", "B007", hariIni, belumJatuhTempo);
        assertEquals(0L, p2.getHariTerlambat(), "Harus 0 jika belum jatuh tempo"); // Menargetkan return 0L;
    }

    @Test
    @DisplayName("getDurasiPeminjaman harus menghitung durasi dengan benar")
    void testGetDurasiPeminjaman() {
        // 1. Sudah dikembalikan (durasi = TanggalKembali - TanggalPinjam)
        LocalDate tanggalPinjam = hariIni.minusDays(10);
        LocalDate tanggalKembali = hariIni.minusDays(5); // Durasi 5 hari
        peminjamanTest = new Peminjaman("P008", "B008", tanggalPinjam, hariIni.plusDays(10));
        peminjamanTest.setSudahDikembalikan(true);
        peminjamanTest.setTanggalKembali(tanggalKembali);

        // Menargetkan tanggalAkhir = sudahDikembalikan ? tanggalKembali : LocalDate.now();
        assertEquals(5L, peminjamanTest.getDurasiPeminjaman(), "Durasi pinjam harus 5 hari");

        // 2. Belum dikembalikan (durasi = HariIni - TanggalPinjam)
        peminjamanTest.setSudahDikembalikan(false);
        assertEquals(10L, peminjamanTest.getDurasiPeminjaman(), "Durasi pinjam harus 10 hari (sampai hari ini)");
    }
}