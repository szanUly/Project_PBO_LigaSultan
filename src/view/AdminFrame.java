package view;

import dao.LelangDAO;
import dao.LelangDAOImpl;
import model.BarangElektronik;
import model.BarangKendaraan;
import model.BarangLelang;
import model.Pembeli;
import model.RiwayatBid;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumn;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminFrame extends JFrame {
    private static final Color WARNA_GELAP = new Color(58, 45, 38); // #3A2D26
    private static final Color WARNA_GELAP_HOVER = new Color(78, 61, 52);
    private static final Color WARNA_TAUPE = new Color(117, 94, 78); // #755E4E
    private static final Color WARNA_TAUPE_HOVER = new Color(138, 112, 94);
    private static final Color WARNA_AMBER = new Color(181, 107, 20); // #B56B14
    private static final Color WARNA_AMBER_HOVER = new Color(204, 124, 28);
    private static final Color WARNA_INPUT = new Color(216, 216, 216); // #D8D8D8
    private static final Color WARNA_SELEKSI = new Color(145, 118, 98);
    private static final Color WARNA_TEKS_GELAP = new Color(20, 20, 20);

    private LelangDAO dao;
    private List<Pembeli> daftarPembeli;

    private JTextField txtNamaBarang;
    private JComboBox<String> cmbKategori;
    private JComboBox<String> cmbJenisKendaraan;
    private JTextField txtKelengkapanSurat;
    private JTextField txtHargaAwal;
    private JTextField txtJam;
    private JTextField txtMenit;
    private JTextField txtDetik;

    private JTable tblDaftarLelang;
    private DefaultTableModel modelLelang;
    private JTable tblHistoriBidPembeli;
    private DefaultTableModel modelHistori;
    private JTable tblDaftarPembeli;
    private DefaultTableModel modelPembeli;

    private JButton btnTambahBarang;
    private JButton btnHapusBarang;
    private JButton btnPerpanjangWaktu;
    private JButton btnResetPaksa;
    private JButton btnSelesaikanLelang;
    private JButton btnKelolaPembeli;
    private JButton btnKeluar;

    private JButton tabKelolaBarang;
    private JButton tabHistoriBid;
    private JButton tabKelolaPembeli;
    private CardLayout cardLayout;
    private JPanel panelKonten;

    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public AdminFrame() {
        this.dao = new LelangDAOImpl();

        setTitle("Panel Admin - LigaSultan");
        setSize(1050, 680);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(WARNA_GELAP);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int konfirmasi = JOptionPane.showConfirmDialog(
                        AdminFrame.this,
                        "Yakin mau keluar dari aplikasi LigaSultan?",
                        "Konfirmasi Keluar",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                if (konfirmasi == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });

        // Header atas dengan tab menyatu di kiri & tombol Kembali di kanan
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(WARNA_GELAP);
        panelHeader.setPreferredSize(new Dimension(0, 62));

        JPanel panelTabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelTabs.setBackground(WARNA_GELAP);
        panelTabs.setBorder(new EmptyBorder(24, 12, 0, 0));

        tabKelolaBarang = buatTombolTab("Kelola Barang", true);
        tabHistoriBid = buatTombolTab("Histori Bid", false);
        tabKelolaPembeli = buatTombolTab("Kelola Pembeli", false);

        panelTabs.add(tabKelolaBarang);
        panelTabs.add(tabHistoriBid);
        panelTabs.add(tabKelolaPembeli);

        JPanel panelKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 12));
        panelKanan.setBackground(WARNA_GELAP);
        btnKeluar = buatTombol("Kembali ke Halaman Awal", WARNA_AMBER, WARNA_AMBER_HOVER, 210, 38, 13);
        panelKanan.add(btnKeluar);

        panelHeader.add(panelTabs, BorderLayout.WEST);
        panelHeader.add(panelKanan, BorderLayout.EAST);
        add(panelHeader, BorderLayout.NORTH);

        // Panel konten dengan CardLayout
        cardLayout = new CardLayout();
        panelKonten = new JPanel(cardLayout);
        panelKonten.setBackground(WARNA_TAUPE);

        // === TAB 1: KELOLA BARANG ===
        JPanel panelLelang = new JPanel(new BorderLayout());
        panelLelang.setBackground(WARNA_TAUPE);

        JPanel formWrapper = new JPanel(new BorderLayout(0, 8));
        formWrapper.setBackground(WARNA_TAUPE);
        formWrapper.setBorder(new EmptyBorder(8, 10, 8, 10));

        JLabel lblJudulForm = new JLabel("Tambah Barang Lelang");
        lblJudulForm.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblJudulForm.setForeground(Color.WHITE);
        formWrapper.add(lblJudulForm, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(6, 2, 10, 4));
        form.setBackground(WARNA_TAUPE);

        txtNamaBarang = buatTextField();
        cmbKategori = buatComboBox(new String[] { "ELEKTRONIK", "KENDARAAN" });
        cmbJenisKendaraan = buatComboBox(new String[] { "Motor", "Mobil", "Lainnya" });
        txtKelengkapanSurat = buatTextField();
        txtHargaAwal = buatTextField();

        JPanel panelDurasi = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelDurasi.setBackground(WARNA_TAUPE);
        txtJam = buatTextFieldDurasi();
        txtMenit = buatTextFieldDurasi();
        txtDetik = buatTextFieldDurasi();
        panelDurasi.add(buatLabelPutih("Jam:"));
        panelDurasi.add(txtJam);
        panelDurasi.add(buatLabelPutih("Menit:"));
        panelDurasi.add(txtMenit);
        panelDurasi.add(buatLabelPutih("Detik:"));
        panelDurasi.add(txtDetik);

        form.add(buatLabelPutih("Nama Barang:"));
        form.add(txtNamaBarang);
        form.add(buatLabelPutih("Kategori:"));
        form.add(cmbKategori);
        form.add(buatLabelPutih("Jenis Kendaraan (jika Kendaraan):"));
        form.add(cmbJenisKendaraan);
        form.add(buatLabelPutih("Surat / Garansi:"));
        form.add(txtKelengkapanSurat);
        form.add(buatLabelPutih("Harga Awal:"));
        form.add(txtHargaAwal);
        form.add(buatLabelPutih("Durasi Lelang (isi 1, 2, atau semua):"));
        form.add(panelDurasi);

        formWrapper.add(form, BorderLayout.CENTER);

        // Baris tombol aksi barang (cokelat tua)
        JPanel panelBtnLelang = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 8));
        panelBtnLelang.setBackground(WARNA_TAUPE);
        panelBtnLelang.setBorder(BorderFactory.createMatteBorder(4, 0, 0, 0, WARNA_GELAP));

        btnTambahBarang = buatTombol("Tambah Barang", WARNA_GELAP, WARNA_GELAP_HOVER, 145, 34, 12);
        btnHapusBarang = buatTombol("Hapus", WARNA_GELAP, WARNA_GELAP_HOVER, 125, 34, 12);
        btnPerpanjangWaktu = buatTombol("Perpanjang Waktu", WARNA_GELAP, WARNA_GELAP_HOVER, 150, 34, 12);
        btnResetPaksa = buatTombol("Reset Paksa", WARNA_GELAP, WARNA_GELAP_HOVER, 135, 34, 12);
        btnSelesaikanLelang = buatTombol("Selesaikan Lelang", WARNA_GELAP, WARNA_GELAP_HOVER, 150, 34, 12);

        panelBtnLelang.add(btnTambahBarang);
        panelBtnLelang.add(btnHapusBarang);
        panelBtnLelang.add(btnPerpanjangWaktu);
        panelBtnLelang.add(btnResetPaksa);
        panelBtnLelang.add(btnSelesaikanLelang);

        JPanel panelAtasLelang = new JPanel(new BorderLayout());
        panelAtasLelang.setBackground(WARNA_TAUPE);
        panelAtasLelang.add(formWrapper, BorderLayout.CENTER);
        panelAtasLelang.add(panelBtnLelang, BorderLayout.SOUTH);

        modelLelang = new DefaultTableModel(
                new String[] { "ID", "Nama", "Kategori", "Harga Tertinggi", "Pemenang", "Batas Waktu", "Status" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblDaftarLelang = new JTable(modelLelang);
        gayaTabelTaupe(tblDaftarLelang, false);

        panelLelang.add(panelAtasLelang, BorderLayout.NORTH);
        panelLelang.add(buatScrollPaneTaupe(tblDaftarLelang), BorderLayout.CENTER);

        // === TAB 2: HISTORI BID ===
        JPanel panelHistori = new JPanel(new BorderLayout());
        panelHistori.setBackground(WARNA_TAUPE);

        modelHistori = new DefaultTableModel(new String[] { "ID Bid", "Penawar", "Nominal", "Waktu" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblHistoriBidPembeli = new JTable(modelHistori);
        gayaTabelTaupe(tblHistoriBidPembeli, true);

        JButton btnCekHistori = buatTombol("Muat Histori Bid per Barang", WARNA_TAUPE, WARNA_TAUPE_HOVER, 260, 36, 13);
        JPanel wrapBtnHistori = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        wrapBtnHistori.setBackground(WARNA_TAUPE);
        wrapBtnHistori.add(btnCekHistori);

        panelHistori.add(wrapBtnHistori, BorderLayout.NORTH);
        panelHistori.add(buatScrollPaneTaupe(tblHistoriBidPembeli), BorderLayout.CENTER);

        // === TAB 3: KELOLA PEMBELI (tanpa kolom Password) ===
        JPanel panelPembeli = new JPanel(new BorderLayout());
        panelPembeli.setBackground(WARNA_TAUPE);

        modelPembeli = new DefaultTableModel(new String[] { "ID", "Nama Pembeli", "Status Akun" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 2;
            }
        };
        tblDaftarPembeli = new JTable(modelPembeli);
        gayaTabelTaupe(tblDaftarPembeli, false);

        TableColumn statusColumn = tblDaftarPembeli.getColumnModel().getColumn(2);
        JComboBox<String> cmbStatusAkun = new JComboBox<>(new String[] { "AKTIF", "DIBLOKIR" });
        statusColumn.setCellEditor(new DefaultCellEditor(cmbStatusAkun));

        modelPembeli.addTableModelListener(e -> {
            if (e.getColumn() == 2) {
                int row = e.getFirstRow();
                if (row < 0 || daftarPembeli == null || row >= daftarPembeli.size()) {
                    return;
                }
                Pembeli asli = daftarPembeli.get(row);
                String statusBaru = (String) modelPembeli.getValueAt(row, 2);
                Pembeli p = new Pembeli(asli.getIdPembeli(), asli.getNamaPembeli(), asli.getPassword(), 10, statusBaru);
                if (dao.kelolaPembeli(p, "UPDATE")) {
                    daftarPembeli.set(row, p);
                    JOptionPane.showMessageDialog(this,
                            "Status akun " + asli.getNamaPembeli() + " diubah menjadi " + statusBaru);
                }
            }
        });

        // Baris atas tab Kelola Pembeli: teks di tengah, tombol Edit Password di kanan
        JPanel panelAtasPembeli = new JPanel(new BorderLayout());
        panelAtasPembeli.setBackground(WARNA_TAUPE);
        panelAtasPembeli.setBorder(new EmptyBorder(8, 12, 8, 12));

        JLabel lblJudulPembeli = new JLabel("Ubah Status Pembeli Terpilih", SwingConstants.CENTER);
        lblJudulPembeli.setFont(new Font("SansSerif", Font.BOLD, 14));
        lblJudulPembeli.setForeground(Color.WHITE);

        btnKelolaPembeli = buatTombol("Edit Password", WARNA_AMBER, WARNA_AMBER_HOVER, 140, 34, 12);

        panelAtasPembeli.add(Box.createHorizontalStrut(140), BorderLayout.WEST);
        panelAtasPembeli.add(lblJudulPembeli, BorderLayout.CENTER);
        panelAtasPembeli.add(btnKelolaPembeli, BorderLayout.EAST);

        panelPembeli.add(panelAtasPembeli, BorderLayout.NORTH);
        panelPembeli.add(buatScrollPaneTaupe(tblDaftarPembeli), BorderLayout.CENTER);

        panelKonten.add(panelLelang, "BARANG");
        panelKonten.add(panelHistori, "HISTORI");
        panelKonten.add(panelPembeli, "PEMBELI");
        add(panelKonten, BorderLayout.CENTER);

        // Footer bawah (cokelat tua)
        JPanel panelFooter = new JPanel();
        panelFooter.setBackground(WARNA_GELAP);
        panelFooter.setPreferredSize(new Dimension(0, 52));
        add(panelFooter, BorderLayout.SOUTH);

        // Listener pindah tab
        tabKelolaBarang.addActionListener(e -> pilihTab("BARANG", tabKelolaBarang));
        tabHistoriBid.addActionListener(e -> pilihTab("HISTORI", tabHistoriBid));
        tabKelolaPembeli.addActionListener(e -> pilihTab("PEMBELI", tabKelolaPembeli));

        // Aksi tombol
        btnKeluar.addActionListener(e -> {
            new HalamanAwalFrame().setVisible(true);
            dispose();
        });

        btnTambahBarang.addActionListener(e -> {
            try {
                String nama = txtNamaBarang.getText().trim();
                if (nama.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nama barang wajib diisi!", "Input Salah",
                            JOptionPane.WARNING_MESSAGE);
                    txtNamaBarang.requestFocus();
                    return;
                }

                String kat = (String) cmbKategori.getSelectedItem();
                double harga = Double.parseDouble(txtHargaAwal.getText().trim());
                String info = txtKelengkapanSurat.getText().trim();

                int jam = txtJam.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtJam.getText().trim());
                int menit = txtMenit.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtMenit.getText().trim());
                int detik = txtDetik.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtDetik.getText().trim());

                long totalDetik = (jam * 3600L) + (menit * 60L) + detik;
                if (totalDetik <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Isi minimal salah satu (Jam, Menit, atau Detik) lebih dari 0!");
                    return;
                }

                String waktu = LocalDateTime.now().plusSeconds(totalDetik).format(FORMAT_WAKTU);

                BarangLelang barang;
                if ("KENDARAAN".equals(kat)) {
                    barang = new BarangKendaraan(0, nama, harga, harga, "-", waktu, "BERJALAN",
                            (String) cmbJenisKendaraan.getSelectedItem(), info);
                } else {
                    barang = new BarangElektronik(0, nama, harga, harga, "-", waktu, "BERJALAN",
                            "Bekas", info);
                }
                if (dao.tambahBarang(barang)) {
                    JOptionPane.showMessageDialog(this, "Barang ditambahkan!");
                    txtNamaBarang.setText("");
                    txtHargaAwal.setText("");
                    txtKelengkapanSurat.setText("");
                    txtJam.setText("");
                    txtMenit.setText("");
                    txtDetik.setText("");
                    muatDaftarLelang();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Input tidak valid: " + ex.getMessage());
            }
        });

        btnHapusBarang.addActionListener(e -> {
            int row = tblDaftarLelang.getSelectedRow();
            if (row < 0)
                return;
            int id = (int) modelLelang.getValueAt(row, 0);
            if (dao.hapusBarang(id))
                muatDaftarLelang();
        });

        btnPerpanjangWaktu.addActionListener(e -> {
            int row = tblDaftarLelang.getSelectedRow();
            if (row < 0)
                return;
            int id = (int) modelLelang.getValueAt(row, 0);

            JPanel panelInput = new JPanel(new FlowLayout(FlowLayout.LEFT));
            JTextField fJam = new JTextField(4);
            JTextField fMenit = new JTextField(4);
            JTextField fDetik = new JTextField(4);
            panelInput.add(new JLabel("Jam:"));
            panelInput.add(fJam);
            panelInput.add(new JLabel("Menit:"));
            panelInput.add(fMenit);
            panelInput.add(new JLabel("Detik:"));
            panelInput.add(fDetik);

            int result = JOptionPane.showConfirmDialog(this, panelInput, "Perpanjang Durasi Lelang",
                    JOptionPane.OK_CANCEL_OPTION);
            if (result == JOptionPane.OK_OPTION) {
                try {
                    int jam = fJam.getText().trim().isEmpty() ? 0 : Integer.parseInt(fJam.getText().trim());
                    int menit = fMenit.getText().trim().isEmpty() ? 0 : Integer.parseInt(fMenit.getText().trim());
                    int detik = fDetik.getText().trim().isEmpty() ? 0 : Integer.parseInt(fDetik.getText().trim());
                    long totalDetik = (jam * 3600L) + (menit * 60L) + detik;
                    if (totalDetik <= 0) {
                        JOptionPane.showMessageDialog(this, "Durasi harus lebih dari 0 detik!");
                        return;
                    }
                    String waktuBaru = LocalDateTime.now().plusSeconds(totalDetik).format(FORMAT_WAKTU);
                    if (dao.perpanjangWaktuLelang(id, waktuBaru))
                        muatDaftarLelang();
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(this, "Masukkan angka yang valid!");
                }
            }
        });

        btnResetPaksa.addActionListener(e -> {
            int row = tblDaftarLelang.getSelectedRow();
            if (row < 0)
                return;
            int id = (int) modelLelang.getValueAt(row, 0);
            if (dao.resetPaksaLelang(id))
                muatDaftarLelang();
        });

        btnSelesaikanLelang.addActionListener(e -> {
            int row = tblDaftarLelang.getSelectedRow();
            if (row < 0)
                return;
            int id = (int) modelLelang.getValueAt(row, 0);
            if (dao.selesaikanLelang(id))
                muatDaftarLelang();
        });

        btnCekHistori.addActionListener(e -> muatHistoriBidPembeli());

        // Edit password tanpa menampilkan password lama
        btnKelolaPembeli.addActionListener(e -> {
            int row = tblDaftarPembeli.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Pilih pembeli terlebih dahulu!", "Peringatan",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            Pembeli asli = daftarPembeli.get(row);
            String status = (String) modelPembeli.getValueAt(row, 2);

            JPasswordField pfBaru = new JPasswordField(18);
            JPanel panelPass = new JPanel(new FlowLayout(FlowLayout.LEFT));
            panelPass.add(new JLabel("Password baru untuk " + asli.getNamaPembeli() + ":"));
            panelPass.add(pfBaru);

            int result = JOptionPane.showConfirmDialog(this, panelPass, "Edit Password",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result == JOptionPane.OK_OPTION) {
                String passBaru = new String(pfBaru.getPassword()).trim();
                if (passBaru.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Password baru tidak boleh kosong!", "Input Salah",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }
                Pembeli p = new Pembeli(asli.getIdPembeli(), asli.getNamaPembeli(), passBaru, 10, status);
                if (dao.kelolaPembeli(p, "UPDATE")) {
                    JOptionPane.showMessageDialog(this,
                            "Password untuk " + asli.getNamaPembeli() + " berhasil diubah!");
                    muatDaftarPembeli();
                }
            }
        });

        muatDaftarLelang();
        muatDaftarPembeli();
    }

    private void pilihTab(String namaCard, JButton aktif) {
        cardLayout.show(panelKonten, namaCard);
        JButton[] semua = { tabKelolaBarang, tabHistoriBid, tabKelolaPembeli };
        for (JButton b : semua) {
            boolean isAktif = (b == aktif);
            b.setBackground(isAktif ? WARNA_TAUPE : WARNA_GELAP);
            b.setFont(new Font("SansSerif", isAktif ? Font.BOLD : Font.PLAIN, 13));
        }
    }

    private JButton buatTombolTab(String teks, boolean aktif) {
        JButton btn = new JButton(teks);
        btn.setBackground(aktif ? WARNA_TAUPE : WARNA_GELAP);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", aktif ? Font.BOLD : Font.PLAIN, 13));
        btn.setPreferredSize(new Dimension(145, 38));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton buatTombol(String teks, Color bg, Color hover, int lebar, int tinggi, int fontSize) {
        JButton btn = new JButton(teks);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        btn.setPreferredSize(new Dimension(lebar, tinggi));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    private JLabel buatLabelPutih(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setForeground(Color.WHITE);
        lbl.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return lbl;
    }

    private JTextField buatTextField() {
        JTextField tf = new JTextField();
        tf.setBackground(WARNA_INPUT);
        tf.setForeground(WARNA_TEKS_GELAP);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(WARNA_GELAP, 1),
                new EmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    private JTextField buatTextFieldDurasi() {
        JTextField tf = buatTextField();
        tf.setPreferredSize(new Dimension(56, 26));
        return tf;
    }

    private JComboBox<String> buatComboBox(String[] items) {
        JComboBox<String> cmb = new JComboBox<>(items);
        cmb.setBackground(WARNA_INPUT);
        cmb.setForeground(WARNA_TEKS_GELAP);
        cmb.setFont(new Font("SansSerif", Font.PLAIN, 13));
        return cmb;
    }

    private void gayaTabelTaupe(JTable tabel, boolean centerText) {
        tabel.setBackground(WARNA_TAUPE);
        tabel.setForeground(WARNA_TEKS_GELAP);
        tabel.setSelectionBackground(WARNA_SELEKSI);
        tabel.setSelectionForeground(WARNA_TEKS_GELAP);
        tabel.setRowHeight(28);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 0));
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 13));

        JTableHeader header = tabel.getTableHeader();
        header.setBackground(WARNA_TAUPE);
        header.setPreferredSize(new Dimension(0, 32));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(WARNA_TAUPE);
        headerRenderer.setForeground(WARNA_TEKS_GELAP);
        headerRenderer.setFont(new Font("SansSerif", Font.BOLD, 12));
        headerRenderer.setHorizontalAlignment(centerText ? SwingConstants.CENTER : SwingConstants.LEFT);
        headerRenderer.setBorder(new EmptyBorder(0, 12, 0, 12));
        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBackground(WARNA_TAUPE);
        cellRenderer.setForeground(WARNA_TEKS_GELAP);
        cellRenderer.setHorizontalAlignment(centerText ? SwingConstants.CENTER : SwingConstants.LEFT);
        cellRenderer.setBorder(new EmptyBorder(0, 12, 0, 12));
        tabel.setDefaultRenderer(Object.class, cellRenderer);
    }

    private JScrollPane buatScrollPaneTaupe(JTable tabel) {
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(WARNA_TAUPE);
        scroll.setBackground(WARNA_TAUPE);
        return scroll;
    }

    private void muatDaftarLelang() {
        modelLelang.setRowCount(0);
        List<BarangLelang> list = dao.ambilSemuaBarang();
        for (BarangLelang b : list) {
            modelLelang.addRow(new Object[] {
                    b.getIdBarang(), b.getNamaBarang(), b.getKategori(),
                    String.format("Rp %,.0f", b.getHargaTertinggi()),
                    b.getPemenangSementara(), b.getBatasWaktu(), b.getStatus()
            });
        }
    }

    private void muatHistoriBidPembeli() {
        String idStr = JOptionPane.showInputDialog(this, "Masukkan ID Barang:");
        if (idStr == null || idStr.trim().isEmpty())
            return;

        try {
            int idBarang = Integer.parseInt(idStr.trim());
            modelHistori.setRowCount(0);
            List<RiwayatBid> list = dao.ambilRiwayatBid(idBarang);

            if (list.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Belum ada riwayat bid untuk ID Barang " + idBarang);
                return;
            }

            for (RiwayatBid r : list) {
                modelHistori.addRow(new Object[] {
                        r.getIdBid(), r.getNamaPenawar(),
                        String.format("Rp %,.0f", r.getNominalBid()), r.getWaktuBid()
                });
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID Barang harus berupa angka!", "Input Salah",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void muatDaftarPembeli() {
        modelPembeli.setRowCount(0);
        daftarPembeli = dao.ambilSemuaPembeli();
        for (Pembeli p : daftarPembeli) {
            modelPembeli.addRow(new Object[] { p.getIdPembeli(), p.getNamaPembeli(), p.getStatusAkun() });
        }
    }
}