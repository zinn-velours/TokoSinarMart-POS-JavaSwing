package sinarmart.model;

public abstract class Pembayaran {
    protected double nominalBayar;
    protected String metode;
    protected boolean lunas;

    public Pembayaran(String metode, double nominalBayar) {
        this.metode = metode;
        this.nominalBayar = nominalBayar;
        this.lunas = false;
    }

    public abstract void validasiDanProses(double totalTagihan);
    public abstract double getKembalian();

    public double getNominalBayar() { return nominalBayar; }
    public String getMetode() { return metode; }
    public boolean isLunas() { return lunas; }
}