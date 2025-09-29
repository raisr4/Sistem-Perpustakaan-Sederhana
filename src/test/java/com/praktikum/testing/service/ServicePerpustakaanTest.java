package com.praktikum.testing.service;

import com.praktikum.testing.model.Anggota;
import com.praktikum.testing.model.Buku;
import com.praktikum.testing.repository.RepositoryBuku;
import com.praktikum.testing.util.ValidationUtils; // Tambahkan import ini
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Class ServicePerpustakaanTest")
public class ServicePerpustakaanTest {

    @Mock
    private RepositoryBuku mockRepositoryBuku;

    @Mock
    private KalkulatorDenda mockKalkulatorDenda;

    private ServicePerpustakaan servicePerpustakaan;
    private Buku bukuTest;
    private Anggota anggotaTest;

    // Anggota yang sengaja dibuat tidak valid untuk test
    private Anggota anggotaTidakValid;

    @BeforeEach
    void setup() {
        servicePerpustakaan = new ServicePerpustakaan(mockRepositoryBuku, mockKalkulatorDenda);
        bukuTest = new Buku("1234567890", "Pemrograman Java", "John Doe", 5, 150000.0);
        anggotaTest = new Anggota("A001", "John Student", "john@student.ac.id",
                "081234567890", Anggota.TipeAnggota.MAHASISWA);

        // Anggota tidak valid karena email tidak valid (untuk test ValidationUtils.isValidAnggota)
        anggotaTidakValid = new Anggota("A002", "Invalid User", "email_invalid",
                "081234567890", Anggota.TipeAnggota.MAHASISWA);
    }

    @Test
    @DisplayName("Tambah buku berhasil ketika semua data valid dan buku belum ada")
    void testTambahBukuBerhasil() {
        // Arrange
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.empty());
        when(mockRepositoryBuku.simpan(bukuTest)).thenReturn(true);

        // Act
        boolean hasil = servicePerpustakaan.tambahBuku(bukuTest);

        // Assert
        assertTrue(hasil, "Harus berhasil menambah buku");
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku).simpan(bukuTest);
    }

    @Test
    @DisplayName("Tambah buku gagal ketika buku sudah ada")
    void testTambahBukuGagalBukuSudahAda() {
        // Arrange
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));

        // Act
        boolean hasil = servicePerpustakaan.tambahBuku(bukuTest);

        // Assert
        assertFalse(hasil, "Tidak boleh menambah buku yang sudah ada");
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku, never()).simpan(any(Buku.class));
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Tambah buku gagal ketika ISBN buku sudah ada, namun gagal simpan (for completeness)")
    void testTambahBukuGagalSimpanKarenaSudahAda() {
        // Arrange: Buku sudah ada, tapi kita pastikan simpan tidak dipanggil
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));

        // Act
        boolean hasil = servicePerpustakaan.tambahBuku(bukuTest);

        // Assert
        assertFalse(hasil);
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku, never()).simpan(any(Buku.class));
    }


    @Test
    @DisplayName("Tambah buku gagal ketika data tidak valid")
    void testTambahBukuGagalDataTidakValid() {
        // Arrange
        // Menggunakan buku yang tidak valid (untuk memicu branch ValidationUtils.isValidBuku(buku))
        Buku bukuTidakValid = new Buku("123", "", " ", 0, -100.0);

        // Act
        boolean hasil = servicePerpustakaan.tambahBuku(bukuTidakValid);

        // Assert
        assertFalse(hasil, "Tidak boleh menambah buku dengan data tidak valid");
        verifyNoInteractions(mockRepositoryBuku);
    }

    @Test
    @DisplayName("Hapus buku berhasil ketika tidak ada yang dipinjam")
    void testHapusBukuBerhasil() {
        // Arrange
        bukuTest.setJumlahTersedia(5); // Semua salinan tersedia
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));
        when(mockRepositoryBuku.hapus("1234567890")).thenReturn(true);

        // Act
        boolean hasil = servicePerpustakaan.hapusBuku("1234567890");

        // Assert
        assertTrue(hasil, "Harus berhasil menghapus buku");
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku).hapus("1234567890");
    }

    @Test
    @DisplayName("Hapus buku gagal ketika ada yang dipinjam")
    void testHapusBukuGagalAdaYangDipinjam() {
        // Arrange
        bukuTest.setJumlahTersedia(3); // (5 total - 3 tersedia = 2 dipinjam) (Memicu branch if (buku.getJumlahTersedia() < buku.getJumlahTotal()) )
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));

        // Act
        boolean hasil = servicePerpustakaan.hapusBuku("1234567890");

        // Assert
        assertFalse(hasil, "Tidak boleh menghapus buku yang sedang dipinjam");
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku, never()).hapus(anyString());
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Hapus buku gagal ketika ISBN tidak valid")
    void testHapusBukuGagalISBNTidakValid() {
        // Act
        boolean hasil = servicePerpustakaan.hapusBuku("123"); // ISBN 123 tidak valid

        // Assert
        assertFalse(hasil, "Hapus harus gagal karena ISBN tidak valid"); // Memicu branch if (!ValidationUtils.isValidISBN(isbn))
        verifyNoInteractions(mockRepositoryBuku);
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Hapus buku gagal ketika buku tidak ditemukan")
    void testHapusBukuGagalBukuTidakDitemukan() {
        // Arrange
        when(mockRepositoryBuku.cariByIsbn("9999999999")).thenReturn(Optional.empty());

        // Act
        boolean hasil = servicePerpustakaan.hapusBuku("9999999999");

        // Assert
        assertFalse(hasil, "Hapus harus gagal karena buku tidak ditemukan"); // Memicu branch if (!buku.isPresent())
        verify(mockRepositoryBuku).cariByIsbn("9999999999");
        verify(mockRepositoryBuku, never()).hapus(anyString());
    }

    @Test
    @DisplayName("Cari buku by ISBN berhasil")
    void testCariBukuByIsbnBerhasil() {
        // Arrange
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));

        // Act
        Optional<Buku> hasil = servicePerpustakaan.cariBukuByIsbn("1234567890");

        // Assert
        assertTrue(hasil.isPresent(), "Harus menemukan buku");
        assertEquals("Pemrograman Java", hasil.get().getJudul());
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Cari buku by ISBN gagal karena ISBN tidak valid")
    void testCariBukuByIsbnGagalInvalidISBN() {
        // Act
        Optional<Buku> hasil = servicePerpustakaan.cariBukuByIsbn("123"); // ISBN 123 tidak valid

        // Assert
        assertFalse(hasil.isPresent(), "Harus Optional.empty() jika ISBN tidak valid"); // Memicu branch if (!ValidationUtils.isValidISBN(isbn))
        verify(mockRepositoryBuku, never()).cariByIsbn(anyString());
    }


    @Test
    @DisplayName("Cari buku by judul berhasil")
    void testCariBukuByJudul() {
        // Arrange
        List<Buku> daftarBuku = Arrays.asList(bukuTest);
        when(mockRepositoryBuku.cariByJudul("Java")).thenReturn(daftarBuku);

        // Act
        List<Buku> hasil = servicePerpustakaan.cariBukuByJudul("Java");

        // Assert
        assertEquals(1, hasil.size());
        assertEquals("Pemrograman Java", hasil.get(0).getJudul());
        verify(mockRepositoryBuku).cariByJudul("Java");
    }

    // **TEST CASE BARU UNTUK METHOD COVERAGE**
    @Test
    @DisplayName("Cari buku by pengarang berhasil")
    void testCariBukuByPengarang() {
        // Arrange
        List<Buku> daftarBuku = Arrays.asList(bukuTest);
        when(mockRepositoryBuku.cariByPengarang("John Doe")).thenReturn(daftarBuku);

        // Act
        List<Buku> hasil = servicePerpustakaan.cariBukuByPengarang("John Doe");

        // Assert
        assertEquals(1, hasil.size());
        assertEquals("John Doe", hasil.get(0).getPengarang());
        verify(mockRepositoryBuku).cariByPengarang("John Doe");
    }

    @Test
    @DisplayName("Pinjam buku berhasil ketika semua kondisi terpenuhi")
    void testPinjamBukuBerhasil() {
        // Arrange
        bukuTest.setJumlahTersedia(1);
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));
        when(mockRepositoryBuku.updateJumlahTersedia("1234567890", 0)).thenReturn(true);

        // Act
        boolean hasil = servicePerpustakaan.pinjamBuku("1234567890", anggotaTest);

        // Assert
        assertTrue(hasil, "Harus berhasil meminjam buku");
        assertTrue(anggotaTest.getIdBukuDipinjam().contains("1234567890"));
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku).updateJumlahTersedia("1234567890", 0);
    }

    @Test
    @DisplayName("Pinjam buku gagal ketika buku tidak tersedia")
    void testPinjamBukuGagalTidakTersedia() {
        // Arrange
        bukuTest.setJumlahTersedia(0); // Tidak ada yang tersedia (Memicu branch !bukuOpt.get().isTersedia())
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));

        // Act
        boolean hasil = servicePerpustakaan.pinjamBuku("1234567890", anggotaTest);

        // Assert
        assertFalse(hasil, "Tidak boleh meminjam buku yang tidak tersedia");
        assertFalse(anggotaTest.getIdBukuDipinjam().contains("1234567890"));
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku, never()).updateJumlahTersedia(anyString(), anyInt());
    }

    @Test
    @DisplayName("Pinjam buku gagal ketika anggota tidak aktif")
    void testPinjamBukuGagalAnggotaTidakAktif() {
        // Arrange
        anggotaTest.setAktif(false); // (Memicu branch !anggota.isAktif())

        // Act
        boolean hasil = servicePerpustakaan.pinjamBuku("1234567890", anggotaTest);

        // Assert
        assertFalse(hasil, "Anggota tidak aktif tidak boleh meminjam buku");
        verifyNoInteractions(mockRepositoryBuku);
    }

    @Test
    @DisplayName("Pinjam buku gagal ketika batas pinjam tercapai")
    void testPinjamBukuGagalBatasPinjamTercapai() {
        // Arrange - Mahasiswa sudah pinjam 3 buku (batas maksimal) (Memicu branch !anggota.bolehPinjamLagi())
        anggotaTest.tambahBukuDipinjam("1111111111");
        anggotaTest.tambahBukuDipinjam("2222222222");
        anggotaTest.tambahBukuDipinjam("3333333333");

        // Act
        boolean hasil = servicePerpustakaan.pinjamBuku("1234567890", anggotaTest);

        // Assert
        assertFalse(hasil, "Tidak boleh meminjam ketika batas pinjam tercapai");
        verifyNoInteractions(mockRepositoryBuku);
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Pinjam buku gagal ketika anggota TIDAK valid (ValidationUtils)")
    void testPinjamBukuGagalAnggotaTidakValid() {
        // Act
        boolean hasil = servicePerpustakaan.pinjamBuku("1234567890", anggotaTidakValid);

        // Assert
        assertFalse(hasil, "Pinjam harus gagal karena anggota tidak valid"); // Memicu branch !ValidationUtils.isValidAnggota(anggota)
        verifyNoInteractions(mockRepositoryBuku);
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Pinjam buku gagal ketika buku tidak ditemukan di repository")
    void testPinjamBukuGagalBukuTidakDitemukan() {
        // Arrange: Mock repository mengembalikan Optional.empty()
        when(mockRepositoryBuku.cariByIsbn("9999999999")).thenReturn(Optional.empty());

        // Act
        boolean hasil = servicePerpustakaan.pinjamBuku("9999999999", anggotaTest);

        // Assert
        assertFalse(hasil, "Pinjam harus gagal karena buku tidak ditemukan"); // Memicu branch !bukuOpt.isPresent()
        verify(mockRepositoryBuku).cariByIsbn("9999999999");
        verify(mockRepositoryBuku, never()).updateJumlahTersedia(anyString(), anyInt());
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Pinjam buku berhasil namun gagal update jumlah tersedia")
    void testPinjamBukuGagalUpdateTersedia() {
        // Arrange: Pinjam berhasil, tapi mock updateQuantity mengembalikan false
        bukuTest.setJumlahTersedia(1);
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));
        when(mockRepositoryBuku.updateJumlahTersedia(eq("1234567890"), anyInt())).thenReturn(false); // Memicu branch !updateBerhasil

        // Act
        boolean hasil = servicePerpustakaan.pinjamBuku("1234567890", anggotaTest);

        // Assert
        assertFalse(hasil, "Pinjam harus gagal karena gagal update di repository");
        // Pastikan buku tidak ditambahkan ke list pinjaman anggota
        assertFalse(anggotaTest.getIdBukuDipinjam().contains("1234567890"));
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku).updateJumlahTersedia("1234567890", 0);
    }

    @Test
    @DisplayName("Kembalikan buku berhasil")
    void testKembalikanBukuBerhasil() {
        // Arrange
        anggotaTest.tambahBukuDipinjam("1234567890");
        bukuTest.setJumlahTersedia(2);
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));
        when(mockRepositoryBuku.updateJumlahTersedia("1234567890", 3)).thenReturn(true);

        // Act
        boolean hasil = servicePerpustakaan.kembalikanBuku("1234567890", anggotaTest);

        // Assert
        assertTrue(hasil, "Harus berhasil mengembalikan buku");
        assertFalse(anggotaTest.getIdBukuDipinjam().contains("1234567890"));
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku).updateJumlahTersedia("1234567890", 3);
    }

    @Test
    @DisplayName("Kembalikan buku gagal ketika anggota tidak meminjam buku tersebut")
    void testKembalikanBukuGagalTidakMeminjam() {
        // Arrange
        // Anggota tidak meminjam "1234567890" (Memicu branch !anggota.getIdBukuDipinjam().contains(isbn))

        // Act
        boolean hasil = servicePerpustakaan.kembalikanBuku("1234567890", anggotaTest);

        // Assert
        assertFalse(hasil, "Tidak boleh mengembalikan buku yang tidak dipinjam");
        verifyNoInteractions(mockRepositoryBuku);
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Kembalikan buku gagal ketika ISBN TIDAK valid")
    void testKembalikanBukuGagalISBNTidakValid() {
        // Act
        boolean hasil = servicePerpustakaan.kembalikanBuku("123", anggotaTest); // ISBN "123" tidak valid

        // Assert
        assertFalse(hasil, "Pengembalian harus gagal karena ISBN tidak valid"); // Memicu branch !ValidationUtils.isValidISBN(isbn)
        verifyNoInteractions(mockRepositoryBuku);
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Kembalikan buku gagal ketika Anggota null")
    void testKembalikanBukuGagalAnggotaNull() {
        // Act
        boolean hasil = servicePerpustakaan.kembalikanBuku("1234567890", null);

        // Assert
        assertFalse(hasil, "Pengembalian harus gagal karena anggota null"); // Memicu branch anggota == null
        verifyNoInteractions(mockRepositoryBuku);
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Kembalikan buku gagal ketika buku tidak ditemukan di repository")
    void testKembalikanBukuGagalBukuTidakDitemukan() {
        // Arrange: Anggota sudah meminjam buku ini
        anggotaTest.tambahBukuDipinjam("9999999999");
        when(mockRepositoryBuku.cariByIsbn("9999999999")).thenReturn(Optional.empty());

        // Act
        boolean hasil = servicePerpustakaan.kembalikanBuku("9999999999", anggotaTest);

        // Assert
        assertFalse(hasil, "Pengembalian harus gagal karena buku tidak ditemukan"); // Memicu branch !bukuOpt.isPresent()
        // Verifikasi bahwa hapusBukuDipinjam di Anggota tidak dipanggil
        assertTrue(anggotaTest.getIdBukuDipinjam().contains("9999999999"), "Buku tidak boleh dihapus dari list pinjaman");
        verify(mockRepositoryBuku).cariByIsbn("9999999999");
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Kembalikan buku berhasil namun gagal update jumlah tersedia")
    void testKembalikanBukuGagalUpdateTersedia() {
        // Arrange: Anggota sudah meminjam buku ini
        anggotaTest.tambahBukuDipinjam("1234567890");
        bukuTest.setJumlahTersedia(2);
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));

        // Mock updateQuantity mengembalikan false
        when(mockRepositoryBuku.updateJumlahTersedia(eq("1234567890"), anyInt())).thenReturn(false); // Memicu branch !updateBerhasil

        // Act
        boolean hasil = servicePerpustakaan.kembalikanBuku("1234567890", anggotaTest);

        // Assert
        assertFalse(hasil, "Pengembalian harus gagal karena gagal update di repository");
        // Verifikasi bahwa hapusBukuDipinjam TIDAK dipanggil
        assertTrue(anggotaTest.getIdBukuDipinjam().contains("1234567890"), "Buku tidak boleh dihapus dari list pinjaman");
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
        verify(mockRepositoryBuku).updateJumlahTersedia("1234567890", 3);
    }


    @Test
    @DisplayName("Cek ketersediaan buku")
    void testBukuTersedia() {
        // Arrange - Buku tersedia (Memicu branch buku.get().isTersedia())
        bukuTest.setJumlahTersedia(1);
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));

        // Act & Assert
        assertTrue(servicePerpustakaan.bukuTersedia("1234567890"));

        // Arrange - Buku tidak tersedia (Memicu branch !buku.get().isTersedia())
        bukuTest.setJumlahTersedia(0);

        // Act & Assert
        assertFalse(servicePerpustakaan.bukuTersedia("1234567890"));
    }

    // **TEST CASE BARU UNTUK BRANCH COVERAGE**
    @Test
    @DisplayName("Cek ketersediaan buku gagal ketika buku tidak ditemukan")
    void testBukuTersediaGagalBukuTidakDitemukan() {
        // Arrange
        when(mockRepositoryBuku.cariByIsbn("9999999999")).thenReturn(Optional.empty());

        // Act & Assert
        assertFalse(servicePerpustakaan.bukuTersedia("9999999999")); // Memicu branch !bukuOpt.isPresent()
    }


    @Test
    @DisplayName("Get jumlah tersedia")
    void testGetJumlahTersedia() {
        // Arrange
        bukuTest.setJumlahTersedia(5);
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuTest));

        // Act
        int jumlah = servicePerpustakaan.getJumlahTersedia("1234567890");

        // Assert
        assertEquals(5, jumlah);
        verify(mockRepositoryBuku).cariByIsbn("1234567890");
    }

    @Test
    @DisplayName("Get jumlah tersedia untuk buku yang tidak ada")
    void testGetJumlahTersediaBukuTidakAda() {
        // Arrange
        when(mockRepositoryBuku.cariByIsbn("9999999999")).thenReturn(Optional.empty());

        // Act
        int jumlah = servicePerpustakaan.getJumlahTersedia("9999999999");

        // Assert
        assertEquals(0, jumlah);
        verify(mockRepositoryBuku).cariByIsbn("9999999999");
    }
    // di ServicePerpustakaanTest.java
    @Test
    @DisplayName("Hitung rating rata-rata buku harus 0.0 jika buku tidak ditemukan")
    void testHitungRatingRataRataBukuTidakAda() {
        // 1. Arrange: Siapkan skenario buku tidak ada.
        // Ketika method cariByIsbn dipanggil dengan ISBN sembarang, kembalikan Optional.empty().
        when(mockRepositoryBuku.cariByIsbn("9999999999")).thenReturn(Optional.empty());

        // 2. Act: Panggil method yang belum ada
        // IDE Anda akan menunjukkan error karena method ini belum dibuat.
        double rating = servicePerpustakaan.hitungRatingRataRata("9999999999");

        // 3. Assert: Pastikan hasilnya sesuai harapan (0.0 jika buku tidak ada)
        // 0.1 adalah delta (toleransi error) untuk perbandingan double.
        assertEquals(0.0, rating, 0.1, "Rating harus 0.0 jika buku tidak ada.");
    }

    @Test
    @DisplayName("Hitung rating rata-rata buku harus mengembalikan 4.5 jika buku ditemukan")
    void testHitungRatingRataRataBukuAda() {
        // Arrange: Siapkan buku yang ada.
        Buku bukuDitemukan = new Buku("1234567890", "Java", "Doe", 5, 150000.0);
        when(mockRepositoryBuku.cariByIsbn("1234567890")).thenReturn(Optional.of(bukuDitemukan));

        // Act: Panggil method
        double rating = servicePerpustakaan.hitungRatingRataRata("1234567890");

        // Assert: Sesuai dengan nilai yang Anda hardcode di Service (4.5)
        assertEquals(4.5, rating, 0.1, "Rating harus 4.5 jika buku ditemukan.");
    }
}