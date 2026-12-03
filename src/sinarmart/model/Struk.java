package sinarmart.model;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.Set;

public class Struk {
    private static final Set<String> strukTercetak = new HashSet<>();
    private final Transaksi transaksi;
    private final String isiStruk;

    private Struk(Transaksi transaksi, String isiStruk) {
        this.transaksi = transaksi;
        this.isiStruk = isiStruk;
    }

    public static Struk buatDariTransaksi(Transaksi trx) {
        if (!trx.isStatusLunas()) {
            throw new IllegalStateException("Struk hanya dapat dibuat untuk transaksi yang sudah lunas.");
        }
        StringBuilder sb = new StringBuilder();
        sb.append("        TOKO SINAR MART\n");
        sb.append("   Jl. Mawar No. 12, Kota Contoh\n");
        sb.append("----------------------------------\n");
        sb.append(String.format("No   : %s\n", trx.getNomorTransaksi()));
        sb.append(String.format("Tgl  : %s\n", trx.getWaktu().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
        sb.append(String.format("Kasir: %s\n", trx.getNamaKasir()));
        sb.append("----------------------------------\n");

        for (DetailTransaksi d : trx.getDaftarDetail()) {
            String nama = d.getBarang().getNama();
            if (nama.length() > 14) nama = nama.substring(0, 14);
            sb.append(String.format("%-14s %2d x %,6.0f %,7.0f\n",
                    nama, d.getJumlah(), d.getHargaSatuan(), d.hitungSubtotal()));
        }

        sb.append("----------------------------------\n");
        sb.append(String.format("Subtotal                   %,7.0f\n", trx.hitungSubtotal()));
        if (trx.hitungDiskon() > 0) {
            sb.append(String.format("Diskon 5%%                  %,7.0f\n", -trx.hitungDiskon()));
        }
        sb.append(String.format("TOTAL                      %,7.0f\n", trx.hitungTotal()));
        sb.append(String.format("%-10s                 %,7.0f\n",
                trx.getPembayaran().getMetode(), trx.getPembayaran().getNominalBayar()));
        sb.append(String.format("Kembali                    %,7.0f\n", trx.getPembayaran().getKembalian()));
        sb.append("----------------------------------\n");
        sb.append("  Terima kasih, selamat belanja\n");

        return new Struk(trx, sb.toString());
    }

    public File simpanKeFileTxt(String folderOutput) throws IOException {
        File dir = new File(folderOutput);
        if (!dir.exists()) dir.mkdirs();

        File file = new File(dir, "struk_" + transaksi.getNomorTransaksi() + ".txt");
        if (strukTercetak.contains(transaksi.getIdUnik()) && file.exists()) {
            return file;
        }
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(isiStruk);
        }
        strukTercetak.add(transaksi.getIdUnik());
        return file;
    }

    public String getIsiStruk() { return isiStruk; }
}