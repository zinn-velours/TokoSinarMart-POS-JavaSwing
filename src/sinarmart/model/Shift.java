package sinarmart.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Shift {
    private String namaKasir;
    private LocalDateTime waktuBuka;
    private LocalDateTime waktuTutup;
    private double modalAwal;
    private double totalTunai;
    private double totalNonTunai;
    private int jumlahTransaksi;
    private double uangFisik;
    private double selisih;
    private boolean terbuka;

    private Shift(String namaKasir, double modalAwal) {
        this.namaKasir = namaKasir;
        this.waktuBuka = LocalDateTime.now();
        this.modalAwal = modalAwal;
        this.terbuka = true;
    }

    public static Shift buka(String namaKasir, double modalAwal, List<Shift> daftarShift) {
        if (namaKasir == null || namaKasir.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kasir wajib diisi!");
        }
        if (modalAwal < 0) {
            throw new IllegalArgumentException("Modal awal tidak boleh negatif!");
        }
        for (Shift s : daftarShift) {
            if (s.isTerbuka() && s.getNamaKasir().equalsIgnoreCase(namaKasir.trim())) {
                throw new IllegalStateException("Kasir '" + namaKasir + "' masih memiliki shift yang terbuka! (Aturan 9)");
            }
        }
        Shift shiftBaru = new Shift(namaKasir.trim(), modalAwal);
        daftarShift.add(shiftBaru);
        return shiftBaru;
    }

    public void catatTransaksi(Transaksi trx) {
        if (!terbuka) {
            throw new IllegalStateException("Shift sudah ditutup dan terkunci!");
        }
        if (trx.getPembayaran() instanceof Tunai) {
            totalTunai += trx.hitungTotal();
        } else {
            totalNonTunai += trx.hitungTotal();
        }
        jumlahTransaksi++;
    }

    public void tutupShift(double uangFisikDiLaci) {
        if (!terbuka) {
            throw new IllegalStateException("Shift sudah ditutup sebelumnya.");
        }
        this.uangFisik = uangFisikDiLaci;
        double uangSeharusnya = modalAwal + totalTunai;
        this.selisih = uangFisikDiLaci - uangSeharusnya;
        this.waktuTutup = LocalDateTime.now();
        this.terbuka = false;
    }

    public double getUangSeharusnya() {
        return modalAwal + totalTunai;
    }

    public String getNamaKasir() { return namaKasir; }
    public double getModalAwal() { return modalAwal; }
    public double getTotalTunai() { return totalTunai; }
    public double getTotalNonTunai() { return totalNonTunai; }
    public int getJumlahTransaksi() { return jumlahTransaksi; }
    public double getUangFisik() { return uangFisik; }
    public double getSelisih() { return selisih; }
    public boolean isTerbuka() { return terbuka; }
    public String getInfoWaktuBuka() {
        return waktuBuka.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
    }
}