package sinarmart.model;

public class DetailTransaksi {
    private Barang barang;
    private int jumlah;
    private double hargaSatuan;

    public DetailTransaksi(Barang barang, int jumlah) {
        if (!barang.cekStok(jumlah)) {
            throw new IllegalArgumentException("Stok tidak cukup untuk " + barang.getNama() + " (Tersedia: " + barang.getStok() + ")");
        }
        this.barang = barang;
        this.jumlah = jumlah;
        this.hargaSatuan = barang.getHargaJual();
    }

    public double hitungSubtotal() {
        return hargaSatuan * jumlah;
    }

    public void setJumlah(int jumlahBaru) {
        if (jumlahBaru <= 0) {
            throw new IllegalArgumentException("Jumlah barang minimal 1.");
        }
        if (!barang.cekStok(jumlahBaru)) {
            throw new IllegalArgumentException("Stok tidak mencukupi untuk mengubah jumlah menjadi " + jumlahBaru);
        }
        this.jumlah = jumlahBaru;
    }

    public Barang getBarang() { return barang; }
    public int getJumlah() { return jumlah; }
    public double getHargaSatuan() { return hargaSatuan; }
}