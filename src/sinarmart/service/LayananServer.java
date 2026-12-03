package sinarmart.service;

import sinarmart.model.Transaksi;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LayananServer {
    private boolean online = true;
    private boolean simulasiResponsHilang = false;
    private final Set<String> idTransaksiDiterima = new HashSet<>();
    private final List<Transaksi> dataServer = new ArrayList<>();
    private final List<String> logServer = new ArrayList<>();

    public String terimaTransaksi(Transaksi trx) throws Exception {
        if (!online) {
            logServer.add("[GAGAL] Koneksi terputus saat menerima " + trx.getNomorTransaksi());
            throw new Exception("Koneksi ke Layanan Server terputus (OFFLINE).");
        }

        if (idTransaksiDiterima.contains(trx.getIdUnik())) {
            logServer.add("[ABAIKAN DUPLIKAT] Kunci unik sudah ada: " + trx.getIdUnik() + " (" + trx.getNomorTransaksi() + ")");
            return "DUPLIKAT_DIABAIKAN";
        }

        idTransaksiDiterima.add(trx.getIdUnik());
        dataServer.add(trx);
        logServer.add("[TERIMA BARU] " + trx.getNomorTransaksi() + " | ID: " + trx.getIdUnik() + " | Total: Rp" + (long) trx.hitungTotal());

        if (simulasiResponsHilang) {
            logServer.add("[TIMEOUT] Data tersimpan di server, tetapi respons ke kasir hilang!");
            throw new Exception("Timeout: Respons server tidak diterima kasir.");
        }

        return "OK_TERSIMPAN";
    }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }
    public boolean isSimulasiResponsHilang() { return simulasiResponsHilang; }
    public void setSimulasiResponsHilang(boolean simulasi) { this.simulasiResponsHilang = simulasi; }
    public List<Transaksi> getDataServer() { return dataServer; }
    public List<String> getLogServer() { return logServer; }
}