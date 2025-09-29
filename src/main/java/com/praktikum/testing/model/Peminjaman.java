package com.praktikum.testing.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Peminjaman {
    private final String idPeminjaman;
    private final LocalDate tanggalPinjam;
    private final LocalDate tanggalJatuhTempo;
    private LocalDate tanggalKembali;
    private boolean sudahDikembalikan;

    public Peminjaman(String idPeminjaman, String isbnBuku,
                      LocalDate tanggalPinjam, LocalDate tanggalJatuhTempo) {
        this.idPeminjaman = idPeminjaman;
        this.tanggalPinjam = tanggalPinjam;
        this.tanggalJatuhTempo = tanggalJatuhTempo;
        this.sudahDikembalikan = false;
    }

    // Getters dan Setters
    public String getIdPeminjaman() {
        return idPeminjaman;
    }

    public LocalDate getTanggalKembali() {
        return tanggalKembali;
    }

    public void setTanggalKembali(LocalDate tanggalKembali) {
        this.tanggalKembali = tanggalKembali;
    }

    public boolean isSudahDikembalikan() {
        return sudahDikembalikan;
    }

    public void setSudahDikembalikan(boolean sudahDikembalikan) {
        this.sudahDikembalikan = sudahDikembalikan;
    }

    public boolean isTerlambat() {
        if (sudahDikembalikan) {
            return tanggalKembali.isAfter(tanggalJatuhTempo);
        }
        return LocalDate.now().isAfter(tanggalJatuhTempo);
    }

    public long getHariTerlambat() {
        if (sudahDikembalikan) {
            // Jika sudah dikembalikan, hitung hari keterlambatan antara jatuh tempo dan tanggal kembali
            return tanggalKembali.isAfter(tanggalJatuhTempo)
                    ? ChronoUnit.DAYS.between(tanggalJatuhTempo, tanggalKembali)
                    : 0;
        }

        // Jika belum dikembalikan, hitung hari keterlambatan antara jatuh tempo dan hari ini
        LocalDate hariIni = LocalDate.now();
        return hariIni.isAfter(tanggalJatuhTempo)
                ? ChronoUnit.DAYS.between(tanggalJatuhTempo, hariIni)
                : 0;
    }

    public long getDurasiPeminjaman() {
        LocalDate tanggalAkhir = sudahDikembalikan ? tanggalKembali : LocalDate.now();
        return ChronoUnit.DAYS.between(tanggalPinjam, tanggalAkhir);
    }

}