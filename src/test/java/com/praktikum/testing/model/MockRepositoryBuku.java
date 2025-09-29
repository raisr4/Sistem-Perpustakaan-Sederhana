package com.praktikum.testing.repository;

import com.praktikum.testing.model.Buku;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Mock implementation dari RepositoryBuku untuk keperluan testing
 * Menggunakan in-memory storage dengan ConcurrentHashMap
 * Catatan: Ini hanya untuk demo! Dalam test yang sebenarnya,
 * sebaiknya gunakan Mockito untuk mocking repository.
 */
public class MockRepositoryBuku implements RepositoryBuku { // Mengimplementasikan interface RepositoryBuku

    // Penyimpanan data buku di memori
    private final ConcurrentHashMap<String, Buku> bukuMap = new ConcurrentHashMap<>();

    // Utility methods untuk testing (ditambahkan dari cuplikan Anda)
    public void bersihkan() {
        bukuMap.clear();
    }

    public int ukuran() {
        return bukuMap.size();
    }

    public boolean mengandung(String isbn) {
        return bukuMap.containsKey(isbn);
    }

    // =======================================================
    // Implementasi Metode RepositoryBuku
    // =======================================================

    @Override
    public boolean simpan(Buku buku) {
        if (buku == null || buku.getIsbn() == null) {
            return false;
        }
        // Simulasi operasi simpan/update ke database
        bukuMap.put(buku.getIsbn(), buku);
        return true;
    }

    @Override
    public Optional<Buku> cariByIsbn(String isbn) {
        if (isbn == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(bukuMap.get(isbn));
    }

    @Override
    public List<Buku> cariByJudul(String judul) {
        if (judul == null || judul.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String judulCari = judul.trim().toLowerCase();

        return bukuMap.values().stream()
                .filter(buku -> buku.getJudul().toLowerCase().contains(judulCari))
                .collect(Collectors.toList());
    }

    @Override
    public List<Buku> cariByPengarang(String pengarang) {
        if (pengarang == null || pengarang.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String pengarangCari = pengarang.trim().toLowerCase();

        return bukuMap.values().stream()
                .filter(buku -> buku.getPengarang().toLowerCase().contains(pengarangCari))
                .collect(Collectors.toList());
    }

    @Override
    public boolean hapus(String isbn) {
        if (isbn == null) {
            return false;
        }
        Buku bukuDihapus = bukuMap.remove(isbn);
        return bukuDihapus != null;
    }

    @Override
    public boolean updateJumlahTersedia(String isbn, int jumlahTersediaBaru) {
        if (isbn == null || jumlahTersediaBaru < 0) {
            return false;
        }
        Buku buku = bukuMap.get(isbn);
        if (buku == null) {
            return false;
        }

        // Cek apakah jumlah tersedia baru valid
        if (jumlahTersediaBaru > buku.getJumlahTotal()) {
            return false;
        }

        buku.setJumlahTersedia(jumlahTersediaBaru);
        return true;
    }

    @Override
    public List<Buku> cariSemua() {
        return new ArrayList<>(bukuMap.values());
    }
}