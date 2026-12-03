package sinarmart.service;

import sinarmart.model.Transaksi;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AntreanKirim {
    private final List<Transaksi> riwayatLokal = new ArrayList<>();
    private final String pathFileJson;

    public AntreanKirim(String pathFileJson) {
        this.pathFileJson = pathFileJson;
    }

    public void simpanDanAntrekan(Transaksi trx, LayananServer server) {
        riwayatLokal.add(trx);
        simpanKeJsonLokal();
        kirimSatuTransaksi(trx, server);
    }

    private void kirimSatuTransaksi(Transaksi trx, LayananServer server) {
        try {
            server.terimaTransaksi(trx);
            trx.setStatusKirim("Terkirim");
        } catch (Exception e) {
            trx.setStatusKirim("Menunggu kirim");
        }
        simpanKeJsonLokal();
    }

    public int kirimUlangSemua(LayananServer server) {
        int berhasil = 0;
        for (Transaksi trx : riwayatLokal) {
            if ("Menunggu kirim".equals(trx.getStatusKirim())) {
                try {
                    server.terimaTransaksi(trx);
                    trx.setStatusKirim("Terkirim");
                    berhasil++;
                } catch (Exception ignored) {
                }
            }
        }
        simpanKeJsonLokal();
        return berhasil;
    }

    public void simpanKeJsonLokal() {
        File file = new File(pathFileJson);
        if (file.getParentFile() != null && !file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        StringBuilder json = new StringBuilder("[\n");
        for (int i = 0; i < riwayatLokal.size(); i++) {
            Transaksi t = riwayatLokal.get(i);
            json.append("  {\n");
            json.append("    \"idUnik\": \"").append(t.getIdUnik()).append("\",\n");
            json.append("    \"nomorTransaksi\": \"").append(t.getNomorTransaksi()).append("\",\n");
            json.append("    \"kasir\": \"").append(t.getNamaKasir()).append("\",\n");
            json.append("    \"total\": ").append((long) t.hitungTotal()).append(",\n");
            json.append("    \"statusKirim\": \"").append(t.getStatusKirim()).append("\"\n");
            json.append("  }").append(i < riwayatLokal.size() - 1 ? "," : "").append("\n");
        }
        json.append("]");
        try (FileWriter fw = new FileWriter(file)) {
            fw.write(json.toString());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Transaksi> getRiwayatLokal() {
        return riwayatLokal;
    }
}