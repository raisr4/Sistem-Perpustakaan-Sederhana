package com.praktikum.testing.repository;

import com.praktikum.testing.model.Buku;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Test Mock Repository Buku - Manual Mock Implementation")
public class MockRepositoryBukuTest {

    private MockRepositoryBuku mockRepository;
    private Buku buku1;
    private Buku buku2;
    private Buku buku3;

    @BeforeEach
    void setUp() {
        // Reset mock repository sebelum setiap test
        mockRepository = new MockRepositoryBuku();
        mockRepository.bersihkan(); // Pastikan repository kosong

        // Setup data
        buku1 = new Buku("1234567890", "Pemrograman Java", "John Doe", 5, 150000.0);
        buku2 = new Buku("0987654321", "Algoritma dan Struktur Data", "Jane Smith", 3, 120000.0);
        buku3 = new Buku("1111111111", "Java Advanced", "John Doe", 4, 180000.0);
    }

    // =======================================================
    // Test Metode simpan()
    // =======================================================

    @Test
    @DisplayName("Simpan buku baru - harus berhasil")
    void testSimpanBukuBaru() {
        // Act
        boolean hasil = mockRepository.simpan(buku1);

        // Assert
        assertTrue(hasil, "Harus berhasil menyimpan buku baru");
        assertEquals(1, mockRepository.ukuran(), "Repository harus berisi 1 buku");
        assertTrue(mockRepository.mengandung("1234567890"), "Repository harus mengandung buku1");
    }

    @Test
    @DisplayName("Simpan buku null - harus gagal")
    void testSimpanBukuNull() {
        // Act
        boolean hasil = mockRepository.simpan(null);

        // Assert
        assertFalse(hasil, "Harus gagal menyimpan buku null");
        assertEquals(0, mockRepository.ukuran(), "Repository harus tetap kosong");
    }

    @Test
    @DisplayName("Simpan buku dengan ISBN null - harus gagal")
    void testSimpanBukuDenganIsbnNull() {
        // Arrange
        Buku bukuInvalid = new Buku(null, "Judul Tanpa ISBN", "Pengarang", 1, 1.0);

        // Act
        boolean hasil = mockRepository.simpan(bukuInvalid);

        // Assert
        assertFalse(hasil, "Harus gagal menyimpan buku null");
        assertEquals(0, mockRepository.ukuran(), "Repository harus tetap kosong");
    }

    @Test
    @DisplayName("Simpan buku duplikat - harus overwrite")
    void testSimpanBukuDuplikat() {
        // Arrange
        mockRepository.simpan(buku1); // Simpan buku pertama

        // Buat buku dengan ISBN sama tapi data berbeda
        Buku bukuUpdated = new Buku("1234567890", "Java Programming Updated", "John Doe Updated", 5, 200000.0);

        // Act - Simpan buku dengan ISBN yang sama
        boolean hasil = mockRepository.simpan(bukuUpdated);

        // Assert
        assertTrue(hasil, "Harus berhasil menyimpan (overwrite)");
        assertEquals(1, mockRepository.ukuran(), "Repository harus tetap berisi 1 buku");

        // Verify data terupdate
        Optional<Buku> bukuTerupdate = mockRepository.cariByIsbn("1234567890");
        assertTrue(bukuTerupdate.isPresent());
        assertEquals("Java Programming Updated", bukuTerupdate.get().getJudul());
    }

    // =======================================================
    // Test Metode cariByIsbn()
    // =======================================================

    @Test
    @DisplayName("Cari buku by ISBN - ditemukan")
    void testCariByIsbnBukuDitemukan() {
        // Arrange
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);

        // Act
        Optional<Buku> hasil = mockRepository.cariByIsbn("0987654321");

        // Assert
        assertTrue(hasil.isPresent(), "Harus menemukan buku");
        assertEquals("Jane Smith", hasil.get().getPengarang());
    }

    @Test
    @DisplayName("Cari buku by ISBN - buku tidak ditemukan")
    void testCariByIsbnBukuTidakDitemukan() {
        // Arrange
        mockRepository.simpan(buku1);

        // Act
        Optional<Buku> hasil = mockRepository.cariByIsbn("9999999999");

        // Assert
        assertFalse(hasil.isPresent(), "Harus mengembalikan Optional.empty()");
    }

    @Test
    @DisplayName("Cari buku by ISBN null - harus empty")
    void testCariByIsbnNull() {
        // Act
        Optional<Buku> hasil = mockRepository.cariByIsbn(null);

        // Assert
        assertFalse(hasil.isPresent(), "Harus mengembalikan Optional.empty() untuk ISBN null");
    }

    // =======================================================
    // Test Metode hapus()
    // =======================================================

    @Test
    @DisplayName("Hapus buku yang ada - harus berhasil")
    void testHapusBukuYangAda() {
        // Arrange
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);
        assertEquals(2, mockRepository.ukuran());

        // Act
        boolean hasil = mockRepository.hapus("1234567890");

        // Assert
        assertTrue(hasil, "Harus berhasil menghapus");
        assertEquals(1, mockRepository.ukuran(), "Repository tersisa 1 buku");
        assertFalse(mockRepository.mengandung("1234567890"), "Buku sudah dihapus");
        assertTrue(mockRepository.mengandung("0987654321"), "Buku2 masih harus ada");
    }

    @Test
    @DisplayName("Hapus buku yang tidak ada - harus gagal")
    void testHapusBukuYangTidakAda() {
        // Arrange
        mockRepository.simpan(buku1);

        // Act
        boolean hasil = mockRepository.hapus("9999999999");

        // Assert
        assertFalse(hasil, "Harus gagal menghapus buku yang tidak ada");
        assertEquals(1, mockRepository.ukuran(), "Repository harus tetap berisi 1 buku");
    }

    @Test
    @DisplayName("Hapus dengan ISBN null - harus gagal")
    void testHapusDenganIsbnNull() {
        // Act
        boolean hasil = mockRepository.hapus(null);

        // Assert
        assertFalse(hasil, "Harus gagal untuk ISBN null");
    }

    // =======================================================
    // Test Metode updateJumlahTersedia()
    // =======================================================

    @Test
    @DisplayName("Update jumlah tersedia - valid update")
    void testUpdateJumlahTersediaValid() {
        // Arrange
        buku1.setJumlahTersedia(5); // JumlahTotal = 5, JumlahTersedia = 5
        mockRepository.simpan(buku1);

        // Act
        boolean hasil = mockRepository.updateJumlahTersedia("1234567890", 3);

        // Assert
        assertTrue(hasil, "Harus berhasil update");
        Optional<Buku> bukuUpdated = mockRepository.cariByIsbn("1234567890");
        assertTrue(bukuUpdated.isPresent());
        assertEquals(3, bukuUpdated.get().getJumlahTersedia(), "Jumlah tersedia harus terupdate");
    }

    @Test
    @DisplayName("Update jumlah tersedia - melebihi jumlah total harus gagal")
    void testUpdateJumlahTersediaMelebihiTotal() {
        // Arrange
        buku1.setJumlahTersedia(5);
        mockRepository.simpan(buku1);

        // Act
        boolean hasil = mockRepository.updateJumlahTersedia("1234567890", 10);

        // Assert
        assertFalse(hasil, "Harus gagal update karena melebihi jumlah total");
        Optional<Buku> bukuUpdated = mockRepository.cariByIsbn("1234567890");
        assertEquals(5, bukuUpdated.get().getJumlahTersedia(), "Data tidak boleh berubah");
    }

    @Test
    @DisplayName("Update jumlah tersedia - jumlah negatif harus gagal")
    void testUpdateJumlahTersediaNegatif() {
        // Arrange
        mockRepository.simpan(buku1);

        // Act
        boolean hasil = mockRepository.updateJumlahTersedia("1234567890", -1);

        // Assert
        assertFalse(hasil, "Harus gagal untuk jumlah negatif");
    }

    // =======================================================
    // Test Metode cariSemua()
    // =======================================================

    @Test
    @DisplayName("Cari semua buku - repository kosong")
    void testCariSemuaRepositoryKosong() {
        // Act
        List<Buku> list = mockRepository.cariSemua();

        // Assert
        assertTrue(list.isEmpty(), "Harus empty list untuk repository kosong");
    }

    @Test
    @DisplayName("Cari semua buku - repository berisi beberapa buku")
    void testCariSemuaRepositoryBerisi() {
        // Arrange
        mockRepository.simpan(buku1);
        mockRepository.simpan(buku2);
        mockRepository.simpan(buku3);

        // Act
        List<Buku> list = mockRepository.cariSemua();

        // Assert
        assertEquals(3, list.size());
        assertTrue(list.contains(buku1));
        assertTrue(list.contains(buku2));
        assertTrue(list.contains(buku3));
    }
}