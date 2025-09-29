package com.praktikum.testing.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Anggota {
    private final String idAnggota;
    private final String nama;
    private final String email;
    private final String telepon;
    private TipeAnggota tipeAnggota;
    private final List<String> idBukuDipinjam;
    private boolean aktif;

    public enum TipeAnggota {
        MAHASISWA, DOSEN, UMUM
    }

    public Anggota(String idAnggota, String nama, String email, String telepon, TipeAnggota tipeAnggota) {
        this.idAnggota = idAnggota;
        this.nama = nama;
        this.email = email;
        this.telepon = telepon;
        this.tipeAnggota = tipeAnggota;
        this.idBukuDipinjam = new ArrayList<>();
        this.aktif = true;
    }

    // Getters dan Setters
    public String getIdAnggota() {
        return idAnggota;
    }

    public String getNama() {
        return nama;
    }

    public String getEmail() {
        return email;
    }

    public String getTelepon() {
        return telepon;
    }

    public TipeAnggota getTipeAnggota() {
        return tipeAnggota;
    }

    public void setTipeAnggota(TipeAnggota tipeAnggota) {
        this.tipeAnggota = tipeAnggota;
    }

    public List<String> getIdBukuDipinjam() {
        return idBukuDipinjam;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public int getJumlahBukuDipinjam() {
        return idBukuDipinjam.size();
    }

    public int getBatasPinjam() {
        return switch (tipeAnggota) {
            case MAHASISWA -> 3;
            case DOSEN -> 10;
            case UMUM -> 5;
        };
    }

    public boolean bolehPinjamLagi() {
        return aktif && (getJumlahBukuDipinjam() < getBatasPinjam());
    }

    public void tambahBukuDipinjam(String idBuku) {
        if (!idBukuDipinjam.contains(idBuku)) {
            idBukuDipinjam.add(idBuku);
        }
    }

    public void hapusBukuDipinjam(String idBuku) {
        idBukuDipinjam.remove(idBuku);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Anggota anggota = (Anggota) o;
        return Objects.equals(idAnggota, anggota.idAnggota);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idAnggota);
    }

    @Override
    public String toString() {
        return String.format(
                "Anggota[idAnggota='%s', nama='%s', email='%s', telepon='%s', tipeAnggota='%s', jumlahBukuDipinjam=%d, aktif=%b]",
                idAnggota,
                nama,
                email,
                telepon,
                tipeAnggota,
                idBukuDipinjam.size(),
                aktif
        );
    }
}