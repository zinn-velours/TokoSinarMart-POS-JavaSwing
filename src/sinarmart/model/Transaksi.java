package sinarmart.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Transaksi {
    private static int urutanHarian = 0;
    private static String tanggalTerakhir = "";

    private final String idUnik;
    private final String nomorTransaksi;
    private final LocalDateTime waktu;
    private final String namaKasir;
    private final List<DetailTransaksi> daftarDetail;
    private Pembayaran pembayaran;
    private boolean statusLunas;
    private String statusKirim;

    public Transaksi(String namaKasir) {
        this.idUnik = UUID.randomUUID().toString();
        this.waktu = LocalDateTime.now();
        this.nomorTransaksi = generateNomorTransaksi(this.waktu);
        this.namaKasir = namaKasir;
        this.daftarDetail = new ArrayList<>();
        this.statusLunas = false;
        this.statusKirim = "Menunggu kirim";
    }

    private static synchronized String generateNomorTransaksi(LocalDateTime waktu) {
        String tgl = waktu.format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        if (!tgl.equals(tanggalTerakhir)) {
            tanggalTerakhir = tgl;
            urutanHarian = 0;
        }
        urutanHarian++;
        return String.format("TRX-%s-%04d", tgl, urutanHarian);
    }

    public static void resetCounterUntukTest() {
        urutanHarian = 0;
        tanggalTerakhir = "";
    }

    private void pastikanBelumLunas() {
        if (statusLunas) {
            throw new IllegalStateException("Transaksi lunas (" + nomorTransaksi + ") tidak boleh diubah atau dihapus! (Aturan 6)");
        }
    }

    public void tambahBarang(Barang barang, int jumlah) {
        pastikanBelumLunas();
        for (DetailTransaksi d : daftarDetail) {
            if (d.getBarang().getKode().equals(barang.getKode())) {
                int totalJumlahBaru = d.getJumlah() + jumlah;
                d.setJumlah(totalJumlahBaru);
                return;
            }
        }
        daftarDetail.add(new DetailTransaksi(barang, jumlah));
    }

    public void ubahJumlahBarang(int index, int jumlahBaru) {
        pastikanBelumLunas();
        if (index >= 0 && index < daftarDetail.size()) {
            daftarDetail.get(index).setJumlah(jumlahBaru);
        }
    }

    public void hapusBarang(int index) {
        pastikanBelumLunas();
        if (index >= 0 && index < daftarDetail.size()) {
            daftarDetail.remove(index);
        }
    }

    public double hitungSubtotal() {
        double sub = 0;
        for (DetailTransaksi d : daftarDetail) {
            sub += d.hitungSubtotal();
        }
        return sub;
    }

    public double hitungDiskon() {
        double sub = hitungSubtotal();
        if (sub > 100000) {
            return Math.round(sub * 0.05);
        }
        return 0;
    }

    public double hitungTotal() {
        return hitungSubtotal() - hitungDiskon();
    }

    public void prosesPembayaran(Pembayaran pembayaran) {
        pastikanBelumLunas();
        if (daftarDetail.isEmpty()) {
            throw new IllegalStateException("Keranjang belanja masih kosong!");
        }
        for (DetailTransaksi d : daftarDetail) {
            if (!d.getBarang().cekStok(d.getJumlah())) {
                throw new IllegalArgumentException("Stok tidak cukup untuk: " + d.getBarang().getNama());
            }
        }
        pembayaran.validasiDanProses(hitungTotal());

        for (DetailTransaksi d : daftarDetail) {
            d.getBarang().kurangiStok(d.getJumlah());
        }
        this.pembayaran = pembayaran;
        this.statusLunas = true;
    }

    public String getIdUnik() { return idUnik; }
    public String getNomorTransaksi() { return nomorTransaksi; }
    public LocalDateTime getWaktu() { return waktu; }
    public String getNamaKasir() { return namaKasir; }
    public List<DetailTransaksi> getDaftarDetail() { return daftarDetail; }
    public Pembayaran getPembayaran() { return pembayaran; }
    public boolean isStatusLunas() { return statusLunas; }
    public String getStatusKirim() { return statusKirim; }
    public void setStatusKirim(String statusKirim) { this.statusKirim = statusKirim; }
}