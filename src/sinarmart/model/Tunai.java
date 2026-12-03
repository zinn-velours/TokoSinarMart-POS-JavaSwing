package sinarmart.model;

public class Tunai extends Pembayaran {
    private double kembalian;

    public Tunai(double nominalBayar) {
        super("Tunai", nominalBayar);
    }

    @Override
    public void validasiDanProses(double totalTagihan) {
        if (nominalBayar < totalTagihan) {
            throw new IllegalArgumentException(
                String.format("Nominal tunai kurang! Total: Rp%,.0f, Dibayar: Rp%,.0f (Aturan 4)", totalTagihan, nominalBayar)
            );
        }
        this.kembalian = nominalBayar - totalTagihan;
        this.lunas = true;
    }

    @Override
    public double getKembalian() {
        return kembalian;
    }
}