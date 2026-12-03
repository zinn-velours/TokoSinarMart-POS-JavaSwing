package sinarmart.ui;

import sinarmart.model.*;
import sinarmart.service.*;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class KasirAppGUI extends JFrame {
    private final List<Barang> katalogBarang = new ArrayList<>();
    private final List<Shift> daftarShift = new ArrayList<>();
    private Shift shiftAktif = null;
    private Transaksi transaksiAktif = null;

    private final LayananServer layananServer = new LayananServer();
    private final AntreanKirim antreanKirim = new AntreanKirim("output/transaksi_lokal.json");

    private JTextField txtNamaKasir, txtModalAwal, txtUangFisik;
    private JLabel lblStatusShift, lblStatusKoneksi;
    private JButton btnToggleKoneksi, btnKirimUlang;
    private JCheckBox chkResponsHilang;

    private JTextField txtCariBarang, txtJumlahBeli, txtNominalBayar;
    private JComboBox<Barang> cmbBarang;
    private JComboBox<String> cmbMetodeBayar;
    private JTable tblKeranjang, tblRiwayatLokal, tblDataServer;
    private DefaultTableModel modelKeranjang, modelRiwayat, modelServer;
    private JLabel lblNomorTrx, lblSubtotal, lblDiskon, lblTotal, lblKembalian;
    private JTextArea areaStruk;

    public KasirAppGUI() {
        initDataBarang();
        initComponents();
        refreshComboBarang("");
        updateStatusKoneksiUI();
    }

    private void initDataBarang() {
        katalogBarang.add(new Barang("BRG001", "Beras 5 kg", "Sembako", "Karung", 60000, 68000, 20, 5, true));
        katalogBarang.add(new Barang("BRG002", "Minyak 1 L", "Sembako", "Botol", 15000, 18000, 30, 5, true));
        katalogBarang.add(new Barang("BRG003", "Teh Botol", "Minuman", "Botol", 3500, 5000, 50, 10, true));
        katalogBarang.add(new Barang("BRG004", "Paket Sembako", "Sembako", "Paket", 42000, 50000, 15, 3, true));
        katalogBarang.add(new Barang("BRG005", "Kopi Renteng", "Minuman", "Pack", 28000, 33000, 25, 5, true));
        katalogBarang.add(new Barang("BRG006", "Gula Pasir 1 kg", "Sembako", "Bungkus", 14000, 17500, 2, 5, true));
    }

    private void initComponents() {
        setTitle("Aplikasi Kasir (POS) - Toko Sinar Mart");
        setSize(1220, 760);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8, 8));

        JPanel pnlAtas = new JPanel(new GridLayout(1, 2, 10, 5));
        pnlAtas.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        JPanel pnlShift = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlShift.setBorder(BorderFactory.createTitledBorder("Manajemen Shift Kasir"));
        txtNamaKasir = new JTextField("Rina", 8);
        txtModalAwal = new JTextField("200000", 8);
        JButton btnBukaShift = new JButton("Buka Shift");
        lblStatusShift = new JLabel("Status: Belum Buka Shift");
        lblStatusShift.setForeground(Color.RED);

        btnBukaShift.addActionListener(e -> aksiBukaShift());
        pnlShift.add(new JLabel("Kasir:"));
        pnlShift.add(txtNamaKasir);
        pnlShift.add(new JLabel("Modal:"));
        pnlShift.add(txtModalAwal);
        pnlShift.add(btnBukaShift);
        pnlShift.add(lblStatusShift);

        JPanel pnlJaringan = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlJaringan.setBorder(BorderFactory.createTitledBorder("Status Koneksi & Sinkronisasi Server"));
        lblStatusKoneksi = new JLabel(" ONLINE ");
        lblStatusKoneksi.setOpaque(true);
        lblStatusKoneksi.setFont(new Font("SansSerif", Font.BOLD, 12));

        btnToggleKoneksi = new JButton("Putus Koneksi");
        btnToggleKoneksi.addActionListener(e -> aksiToggleKoneksi());

        chkResponsHilang = new JCheckBox("Simulasi Respons Hilang");
        chkResponsHilang.addActionListener(e -> layananServer.setSimulasiResponsHilang(chkResponsHilang.isSelected()));

        btnKirimUlang = new JButton("Kirim Ulang Antrean");
        btnKirimUlang.addActionListener(e -> aksiKirimUlang());

        pnlJaringan.add(lblStatusKoneksi);
        pnlJaringan.add(btnToggleKoneksi);
        pnlJaringan.add(chkResponsHilang);
        pnlJaringan.add(btnKirimUlang);

        pnlAtas.add(pnlShift);
        pnlAtas.add(pnlJaringan);
        add(pnlAtas, BorderLayout.NORTH);

        JPanel pnlTengah = new JPanel(new GridLayout(1, 3, 10, 10));
        pnlTengah.setBorder(BorderFactory.createEmptyBorder(5, 8, 8, 8));

        JPanel pnlKiri = new JPanel(new BorderLayout(5, 5));
        pnlKiri.setBorder(BorderFactory.createTitledBorder("1. Transaksi & Keranjang Belanja"));

        JPanel pnlCari = new JPanel(new GridLayout(4, 1, 4, 4));
        lblNomorTrx = new JLabel("No. Transaksi: -");
        lblNomorTrx.setFont(new Font("SansSerif", Font.BOLD, 13));

        JPanel rowCari = new JPanel(new BorderLayout(4, 0));
        txtCariBarang = new JTextField();
        JButton btnCari = new JButton("Cari");
        btnCari.addActionListener(e -> refreshComboBarang(txtCariBarang.getText()));
        rowCari.add(new JLabel("Cari: "), BorderLayout.WEST);
        rowCari.add(txtCariBarang, BorderLayout.CENTER);
        rowCari.add(btnCari, BorderLayout.EAST);

        cmbBarang = new JComboBox<>();

        JPanel rowTambah = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        txtJumlahBeli = new JTextField("1", 4);
        JButton btnTambah = new JButton("+ Tambah ke Keranjang");
        btnTambah.addActionListener(e -> aksiTambahBarang());
        rowTambah.add(new JLabel("Qty:"));
        rowTambah.add(txtJumlahBeli);
        rowTambah.add(btnTambah);

        pnlCari.add(lblNomorTrx);
        pnlCari.add(rowCari);
        pnlCari.add(cmbBarang);
        pnlCari.add(rowTambah);

        modelKeranjang = new DefaultTableModel(new String[]{"Kode", "Nama", "Harga", "Qty", "Subtotal"}, 0);
        tblKeranjang = new JTable(modelKeranjang);

        JPanel pnlAksiItem = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnUbahQty = new JButton("Ubah Qty");
        JButton btnHapusItem = new JButton("Batalkan Barang");
        btnUbahQty.addActionListener(e -> aksiUbahQty());
        btnHapusItem.addActionListener(e -> aksiHapusBarang());
        pnlAksiItem.add(btnUbahQty);
        pnlAksiItem.add(btnHapusItem);

        pnlKiri.add(pnlCari, BorderLayout.NORTH);
        pnlKiri.add(new JScrollPane(tblKeranjang), BorderLayout.CENTER);
        pnlKiri.add(pnlAksiItem, BorderLayout.SOUTH);

        JPanel pnlKolomTengah = new JPanel(new BorderLayout(5, 5));
        pnlKolomTengah.setBorder(BorderFactory.createTitledBorder("2. Pembayaran & Cetak Struk"));

        JPanel pnlBayar = new JPanel(new GridLayout(7, 2, 4, 4));
        lblSubtotal = new JLabel("Rp 0");
        lblDiskon = new JLabel("Rp 0");
        lblTotal = new JLabel("Rp 0");
        lblTotal.setFont(new Font("SansSerif", Font.BOLD, 14));
        cmbMetodeBayar = new JComboBox<>(new String[]{"Tunai", "QRIS", "Transfer"});
        txtNominalBayar = new JTextField("0");
        lblKembalian = new JLabel("Rp 0");

        JButton btnBayar = new JButton("Bayar & Cetak Struk");
        btnBayar.setBackground(new Color(40, 167, 69));
        btnBayar.setForeground(Color.WHITE);
        btnBayar.addActionListener(e -> aksiBayarDanCetak());

        JButton btnUjiEditLunas = new JButton("Uji Edit Trx Lunas");
        btnUjiEditLunas.addActionListener(e -> aksiUjiEditTransaksiLunas());

        pnlBayar.add(new JLabel("Subtotal:")); pnlBayar.add(lblSubtotal);
        pnlBayar.add(new JLabel("Diskon (5% > 100rb):")); pnlBayar.add(lblDiskon);
        pnlBayar.add(new JLabel("TOTAL BELANJA:")); pnlBayar.add(lblTotal);
        pnlBayar.add(new JLabel("Metode Bayar:")); pnlBayar.add(cmbMetodeBayar);
        pnlBayar.add(new JLabel("Nominal Bayar:")); pnlBayar.add(txtNominalBayar);
        pnlBayar.add(new JLabel("Kembalian:")); pnlBayar.add(lblKembalian);
        pnlBayar.add(btnBayar); pnlBayar.add(btnUjiEditLunas);

        areaStruk = new JTextArea();
        areaStruk.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaStruk.setEditable(false);
        JScrollPane scrollStruk = new JScrollPane(areaStruk);
        scrollStruk.setBorder(BorderFactory.createTitledBorder("Pratinjau Struk (.txt)"));

        pnlKolomTengah.add(pnlBayar, BorderLayout.NORTH);
        pnlKolomTengah.add(scrollStruk, BorderLayout.CENTER);

        JPanel pnlKanan = new JPanel(new BorderLayout(5, 5));
        pnlKanan.setBorder(BorderFactory.createTitledBorder("3. Riwayat Lokal, Server & Tutup Shift"));

        JPanel pnlTabelStatus = new JPanel(new GridLayout(2, 1, 5, 5));
        modelRiwayat = new DefaultTableModel(new String[]{"No TRX", "Total", "Status Kirim"}, 0);
        tblRiwayatLokal = new JTable(modelRiwayat);
        JScrollPane spRiwayat = new JScrollPane(tblRiwayatLokal);
        spRiwayat.setBorder(BorderFactory.createTitledBorder("Riwayat Lokal Kasir"));

        modelServer = new DefaultTableModel(new String[]{"No TRX", "ID Unik", "Total"}, 0);
        tblDataServer = new JTable(modelServer);
        JScrollPane spServer = new JScrollPane(tblDataServer);
        spServer.setBorder(BorderFactory.createTitledBorder("Database Layanan Server"));

        pnlTabelStatus.add(spRiwayat);
        pnlTabelStatus.add(spServer);

        JPanel pnlTutupShift = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pnlTutupShift.setBorder(BorderFactory.createTitledBorder("Tutup Kasir / Shift"));
        txtUangFisik = new JTextField("308050", 8);
        JButton btnTutupShift = new JButton("Tutup Shift");
        btnTutupShift.addActionListener(e -> aksiTutupShift());
        pnlTutupShift.add(new JLabel("Uang Fisik Laci:"));
        pnlTutupShift.add(txtUangFisik);
        pnlTutupShift.add(btnTutupShift);

        pnlKanan.add(pnlTabelStatus, BorderLayout.CENTER);
        pnlKanan.add(pnlTutupShift, BorderLayout.SOUTH);

        pnlTengah.add(pnlKiri);
        pnlTengah.add(pnlKolomTengah);
        pnlTengah.add(pnlKanan);
        add(pnlTengah, BorderLayout.CENTER);
    }

    private void aksiBukaShift() {
        try {
            String kasir = txtNamaKasir.getText();
            double modal = Double.parseDouble(txtModalAwal.getText());
            shiftAktif = Shift.buka(kasir, modal, daftarShift);
            transaksiAktif = new Transaksi(shiftAktif.getNamaKasir());
            lblStatusShift.setText("Shift Aktif: " + shiftAktif.getNamaKasir() + " (Modal Rp" + (long) modal + ")");
            lblStatusShift.setForeground(new Color(0, 128, 0));
            refreshUI();
            JOptionPane.showMessageDialog(this, "Shift berhasil dibuka untuk kasir: " + kasir);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Buka Shift", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiTambahBarang() {
        try {
            if (shiftAktif == null || !shiftAktif.isTerbuka()) {
                throw new IllegalStateException("Silakan buka shift terlebih dahulu!");
            }
            Barang dipilih = (Barang) cmbBarang.getSelectedItem();
            int qty = Integer.parseInt(txtJumlahBeli.getText());
            if (dipilih != null) {
                transaksiAktif.tambahBarang(dipilih, qty);
                refreshUI();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validasi Barang", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUbahQty() {
        int row = tblKeranjang.getSelectedRow();
        if (row < 0) return;
        String input = JOptionPane.showInputDialog(this, "Masukkan jumlah baru:");
        if (input != null) {
            try {
                transaksiAktif.ubahJumlahBarang(row, Integer.parseInt(input));
                refreshUI();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Ubah Jumlah", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void aksiHapusBarang() {
        int row = tblKeranjang.getSelectedRow();
        if (row < 0) return;
        try {
            transaksiAktif.hapusBarang(row);
            refreshUI();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Hapus Barang", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiBayarDanCetak() {
        try {
            if (shiftAktif == null || !shiftAktif.isTerbuka()) {
                throw new IllegalStateException("Shift belum dibuka!");
            }
            String metode = (String) cmbMetodeBayar.getSelectedItem();
            double nominal = Double.parseDouble(txtNominalBayar.getText());

            Pembayaran pembayaran = "Tunai".equals(metode)
                    ? new Tunai(nominal)
                    : new NonTunai(metode, transaksiAktif.hitungTotal(), "REF-" + System.currentTimeMillis());

            transaksiAktif.prosesPembayaran(pembayaran);
            shiftAktif.catatTransaksi(transaksiAktif);

            Struk struk = Struk.buatDariTransaksi(transaksiAktif);
            File fileStruk = struk.simpanKeFileTxt("output");
            areaStruk.setText(struk.getIsiStruk());
            lblKembalian.setText(String.format("Rp %,.0f", pembayaran.getKembalian()));

            antreanKirim.simpanDanAntrekan(transaksiAktif, layananServer);

            JOptionPane.showMessageDialog(this,
                    "Pembayaran Berhasil!\nStruk tersimpan: " + fileStruk.getPath() +
                    "\nStatus Kirim: " + transaksiAktif.getStatusKirim());

            transaksiAktif = new Transaksi(shiftAktif.getNamaKasir());
            refreshComboBarang(txtCariBarang.getText());
            refreshUI();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Pembayaran Ditolak", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiUjiEditTransaksiLunas() {
        try {
            List<Transaksi> list = antreanKirim.getRiwayatLokal();
            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Belum ada transaksi lunas untuk diuji.");
                return;
            }
            Transaksi trxLunas = list.get(list.size() - 1);
            trxLunas.hapusBarang(0);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Penolakan Aturan 6 Berhasil", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiToggleKoneksi() {
        layananServer.setOnline(!layananServer.isOnline());
        updateStatusKoneksiUI();
    }

    private void aksiKirimUlang() {
        int terkirim = antreanKirim.kirimUlangSemua(layananServer);
        refreshUI();
        JOptionPane.showMessageDialog(this, "Proses kirim ulang selesai. Transaksi baru terkirim: " + terkirim);
    }

    private void aksiTutupShift() {
        try {
            if (shiftAktif == null || !shiftAktif.isTerbuka()) {
                throw new IllegalStateException("Tidak ada shift aktif yang bisa ditutup.");
            }
            double uangFisik = Double.parseDouble(txtUangFisik.getText());
            shiftAktif.tutupShift(uangFisik);

            String rekap = String.format(
                "SHIFT DITUTUP & TERKUNCI\nKasir: %s\nModal Awal: Rp%,.0f\nPenjualan Tunai: Rp%,.0f\nPenjualan Non-Tunai: Rp%,.0f\nUang Seharusnya: Rp%,.0f\nUang Fisik Laci: Rp%,.0f\nSelisih Kas: Rp%,.0f",
                shiftAktif.getNamaKasir(), shiftAktif.getModalAwal(), shiftAktif.getTotalTunai(),
                shiftAktif.getTotalNonTunai(), shiftAktif.getUangSeharusnya(),
                shiftAktif.getUangFisik(), shiftAktif.getSelisih()
            );
            lblStatusShift.setText("Shift Ditutup (Terkunci)");
            lblStatusShift.setForeground(Color.GRAY);
            JOptionPane.showMessageDialog(this, rekap, "Rekap Tutup Kasir", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Tutup Shift", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateStatusKoneksiUI() {
        if (layananServer.isOnline()) {
            lblStatusKoneksi.setText("  ONLINE  ");
            lblStatusKoneksi.setBackground(new Color(40, 167, 69));
            lblStatusKoneksi.setForeground(Color.WHITE);
            btnToggleKoneksi.setText("Simulasi Putus Koneksi");
        } else {
            lblStatusKoneksi.setText("  OFFLINE  ");
            lblStatusKoneksi.setBackground(new Color(220, 53, 69));
            lblStatusKoneksi.setForeground(Color.WHITE);
            btnToggleKoneksi.setText("Sambungkan Koneksi");
        }
    }

    private void refreshComboBarang(String keyword) {
        cmbBarang.removeAllItems();
        String key = keyword.toLowerCase().trim();
        for (Barang b : katalogBarang) {
            if (b.isAktif() && (b.getNama().toLowerCase().contains(key) || b.getKode().toLowerCase().contains(key))) {
                cmbBarang.addItem(b);
            }
        }
    }

    private void refreshUI() {
        if (transaksiAktif != null) {
            lblNomorTrx.setText("No. Transaksi: " + transaksiAktif.getNomorTransaksi());
            modelKeranjang.setRowCount(0);
            for (DetailTransaksi d : transaksiAktif.getDaftarDetail()) {
                modelKeranjang.addRow(new Object[]{
                    d.getBarang().getKode(),
                    d.getBarang().getNama(),
                    String.format("%,.0f", d.getHargaSatuan()),
                    d.getJumlah(),
                    String.format("%,.0f", d.hitungSubtotal())
                });
            }
            lblSubtotal.setText(String.format("Rp %,.0f", transaksiAktif.hitungSubtotal()));
            lblDiskon.setText(String.format("Rp %,.0f", transaksiAktif.hitungDiskon()));
            lblTotal.setText(String.format("Rp %,.0f", transaksiAktif.hitungTotal()));
        }

        modelRiwayat.setRowCount(0);
        for (Transaksi t : antreanKirim.getRiwayatLokal()) {
            modelRiwayat.addRow(new Object[]{
                t.getNomorTransaksi(),
                String.format("Rp %,.0f", t.hitungTotal()),
                t.getStatusKirim()
            });
        }

        modelServer.setRowCount(0);
        for (Transaksi t : layananServer.getDataServer()) {
            modelServer.addRow(new Object[]{
                t.getNomorTransaksi(),
                t.getIdUnik().substring(0, 8) + "...",
                String.format("Rp %,.0f", t.hitungTotal())
            });
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KasirAppGUI().setVisible(true));
    }
}