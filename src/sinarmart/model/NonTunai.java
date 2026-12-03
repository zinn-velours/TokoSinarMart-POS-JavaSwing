package sinarmart.model;

public class NonTunai extends Pembayaran {
    private String nomorReferensi;

    public NonTunai(String metode, double totalTagihan, String nomorReferensi) {
        super(metode, totalTagihan);
        this.nomorReferensi = nomorReferensi;
    }

    @Override
    public void validasiDanProses(double totalTagihan) {
        if (nominalBayar < totalTagihan) {
            throw new IllegalArgumentException("Pembayaran " + metode + " belum sesuai total tagihan.");
        }
        this.lunas = true;
    }

    @Override
    public double getKembalian() {
        return 0;
    }

    public String getNomorReferensi() { return nomorReferensi; }
}