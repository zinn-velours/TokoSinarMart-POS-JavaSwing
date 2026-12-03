package sinarmart.test;

import sinarmart.model.*;
import sinarmart.service.*;
import java.util.ArrayList;
import java.util.List;

public class KasirUnitTest {
    public static void main(String[] args) throws Exception {
        test1_HitungDiskonBukti1();
        test2_BelanjaTepat100RibuTanpaDiskon();
        test3_TolakStokKurang();
        test4_TolakTunaiKurang();
        test5_TolakShiftGandaKasirSama();
        test6_TolakUbahTransaksiLunas();
        test7_KirimUlangIdempotenTidakGanda();
        System.out.println("\n=== SEMUA 7 UNIT TEST BERHASIL (LULUS 100%) ===");
    }

    public static void test1_HitungDiskonBukti1() {
        Transaksi.resetCounterUntukTest();
        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(new Barang("B1", "Beras 5 kg", "Sembako", "Karung", 60000, 68000, 10, 2, true), 1);
        trx.tambahBarang(new Barang("B2", "Minyak 1 L", "Sembako", "Botol", 15000, 18000, 10, 2, true), 2);
        trx.tambahBarang(new Barang("B3", "Teh Botol", "Minuman", "Botol", 3500, 5000, 10, 2, true), 3);

        assert trx.hitungSubtotal() == 119000 : "Subtotal salah";
        assert trx.hitungDiskon() == 5950 : "Diskon 5% salah";
        assert trx.hitungTotal() == 113050 : "Total salah";
        trx.prosesPembayaran(new Tunai(120000));
        assert trx.getPembayaran().getKembalian() == 6950 : "Kembalian salah";
        System.out.println("[PASS] test1_HitungDiskonBukti1");
    }

    public static void test2_BelanjaTepat100RibuTanpaDiskon() {
        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(new Barang("B4", "Paket", "Sembako", "Pkt", 40000, 50000, 10, 2, true), 2);
        assert trx.hitungSubtotal() == 100000;
        assert trx.hitungDiskon() == 0 : "Tepat 100.000 tidak boleh dapat diskon!";
        assert trx.hitungTotal() == 100000;
        System.out.println("[PASS] test2_BelanjaTepat100RibuTanpaDiskon");
    }

    public static void test3_TolakStokKurang() {
        Transaksi trx = new Transaksi("Rina");
        Barang b = new Barang("B1", "Beras", "Sembako", "Kg", 10000, 12000, 2, 1, true);
        boolean ditolak = false;
        try {
            trx.tambahBarang(b, 5);
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        assert ditolak : "Seharusnya menolak stok kurang";
        System.out.println("[PASS] test3_TolakStokKurang");
    }

    public static void test4_TolakTunaiKurang() {
        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(new Barang("B1", "Beras", "Sembako", "Kg", 50000, 60000, 5, 1, true), 1);
        boolean ditolak = false;
        try {
            trx.prosesPembayaran(new Tunai(50000));
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        assert ditolak : "Seharusnya menolak tunai kurang";
        System.out.println("[PASS] test4_TolakTunaiKurang");
    }

    public static void test5_TolakShiftGandaKasirSama() {
        List<Shift> shifts = new ArrayList<>();
        Shift.buka("Rina", 200000, shifts);
        boolean ditolak = false;
        try {
            Shift.buka("Rina", 150000, shifts);
        } catch (IllegalStateException e) {
            ditolak = true;
        }
        assert ditolak : "Seharusnya menolak shift kedua oleh kasir sama";
        System.out.println("[PASS] test5_TolakShiftGandaKasirSama");
    }

    public static void test6_TolakUbahTransaksiLunas() {
        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(new Barang("B1", "Beras", "Sembako", "Kg", 50000, 60000, 5, 1, true), 1);
        trx.prosesPembayaran(new Tunai(60000));
        boolean ditolak = false;
        try {
            trx.hapusBarang(0);
        } catch (IllegalStateException e) {
            ditolak = true;
        }
        assert ditolak : "Seharusnya menolak perubahan transaksi lunas";
        System.out.println("[PASS] test6_TolakUbahTransaksiLunas");
    }

    public static void test7_KirimUlangIdempotenTidakGanda() throws Exception {
        LayananServer server = new LayananServer();
        AntreanKirim antrean = new AntreanKirim("output/test_lokal.json");
        Transaksi trx = new Transaksi("Rina");
        trx.tambahBarang(new Barang("B1", "Beras", "Sembako", "Kg", 50000, 60000, 5, 1, true), 1);
        trx.prosesPembayaran(new Tunai(60000));

        server.setSimulasiResponsHilang(true);
        antrean.simpanDanAntrekan(trx, server);
        assert "Menunggu kirim".equals(trx.getStatusKirim());
        assert server.getDataServer().size() == 1;

        server.setSimulasiResponsHilang(false);
        antrean.kirimUlangSemua(server);
        assert "Terkirim".equals(trx.getStatusKirim());
        assert server.getDataServer().size() == 1 : "Transaksi tidak boleh ganda di server!";
        System.out.println("[PASS] test7_KirimUlangIdempotenTidakGanda");
    }
}