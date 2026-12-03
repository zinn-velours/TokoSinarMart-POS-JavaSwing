package sinarmart.model;

public class Barang {
    private String kode;
    private String nama;
    private String kategori;
    private String satuan;
    private double hargaBeli;
    private double hargaJual;
    private int stok;
    private int stokMinimum;
    private boolean aktif;

    public Barang(String kode, String nama, String kategori, String satuan,
                  double hargaBeli, double hargaJual, int stok, int stokMinimum, boolean aktif) {
        if (hargaJual < hargaBeli) {
            throw new IllegalArgumentException("Harga jual tidak boleh lebih rendah dari harga beli (Aturan 1).");
        }
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.satuan = satuan;
        this.hargaBeli = hargaBeli;
        this.hargaJual = hargaJual;
        this.stok = stok;
        this.stokMinimum = stokMinimum;
        this.aktif = aktif;
    }

    public boolean cekStok(int jumlah) {
        return aktif && jumlah > 0 && this.stok >= jumlah;
    }

    public void kurangiStok(int jumlah) {
        if (!cekStok(jumlah)) {
            throw new IllegalArgumentException("Stok barang '" + nama + "' tidak mencukupi! Sisa stok: " + stok);
        }
        this.stok -= jumlah;
    }

    public void tambahStok(int jumlah) {
        if (jumlah > 0) this.stok += jumlah;
    }

    public boolean stokMenipis() {
        return this.stok <= this.stokMinimum;
    }

    public String getKode() { return kode; }
    public String getNama() { return nama; }
    public String getKategori() { return kategori; }
    public String getSatuan() { return satuan; }
    public double getHargaBeli() { return hargaBeli; }
    public double getHargaJual() { return hargaJual; }
    public int getStok() { return stok; }
    public int getStokMinimum() { return stokMinimum; }
    public boolean isAktif() { return aktif; }

    @Override
    public String toString() {
        return kode + " - " + nama + " (Rp" + (long) hargaJual + " | Stok: " + stok + ")";
    }
}