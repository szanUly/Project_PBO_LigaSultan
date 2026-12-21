package view;

import dao.LelangDAO;
import dao.LelangDAOImpl;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicSplitPaneDivider;
import javax.swing.plaf.basic.BasicSplitPaneUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import model.BarangLelang;
import model.RiwayatBid;
import thread.ProsesBidRunnable;
import thread.SinkronisasiDataThread;

public class ArenaLelangFrame extends JFrame {

    private static final int MAKS_TOKEN_PER_BARANG = 10;
    private static final DateTimeFormatter FORMAT_WAKTU = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final Color WARNA_GELAP = new Color(58, 45, 38); // #3A2D26
    private static final Color WARNA_TAUPE = new Color(117, 94, 78); // #755E4E
    private static final Color WARNA_TAUPE_HOVER = new Color(138, 112, 94);
    private static final Color WARNA_AMBER = new Color(181, 107, 20); // #B56B14
    private static final Color WARNA_AMBER_HOVER = new Color(204, 124, 28);
    private static final Color WARNA_TABEL_BG = new Color(216, 216, 216); // #D8D8D8
    private static final Color WARNA_SELEKSI = new Color(185, 165, 148);
    private static final Color WARNA_TEKS_GELAP = new Color(25, 25, 25);

    private String namaSultan;
    private int sisaToken = MAKS_TOKEN_PER_BARANG;
    private double nominalTawaranAktif = 0;
    private boolean sedangMemperbaruiTabel = false;
    private LelangDAO dao;
    private List<BarangLelang> daftarBarang = new ArrayList<>();
    private BarangLelang barangTerpilih;
    private SinkronisasiDataThread syncThread;

    private JTable tblKatalog;
    private DefaultTableModel modelKatalog;
    private JTable tblRiwayat;
    private DefaultTableModel modelRiwayat;

    private JLabel lblHargaTertinggi;
    private JLabel lblPemenangSementara;
    private JLabel lblJumlahBidSaya;
    private JLabel lblSisaToken;
    private JLabel lblNominalTawaran;

    private JButton btnQuickBid;
    private JButton btnTambahKelipatan;
    private JButton btnKurangKelipatan;
    private JButton btnAjukanTawaran;

    public ArenaLelangFrame(String namaSultan) {
        this.namaSultan = namaSultan;
        this.dao = new LelangDAOImpl();

        setTitle("Arena Lelang - " + namaSultan);
        setSize(1120, 620);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(WARNA_GELAP);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int konfirmasi = JOptionPane.showConfirmDialog(
                        ArenaLelangFrame.this,
                        "Yakin mau keluar dari aplikasi LigaSultan?",
                        "Konfirmasi Keluar",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                if (konfirmasi == JOptionPane.YES_OPTION) {
                    if (syncThread != null) {
                        syncThread.hentikan();
                    }
                    System.exit(0);
                }
            }
        });

        // Header atas (cokelat tua)
        JPanel panelAtas = new JPanel(new FlowLayout(FlowLayout.LEFT, 18, 12));
        panelAtas.setBackground(WARNA_GELAP);
        panelAtas.setPreferredSize(new Dimension(0, 62));

        JLabel lblSultan = new JLabel("Sultan: " + namaSultan);
        lblSultan.setFont(new Font("SansSerif", Font.BOLD, 16));
        lblSultan.setForeground(Color.WHITE);

        lblSisaToken = new JLabel("Sisa Token Barang Ini: -");
        lblSisaToken.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblSisaToken.setForeground(Color.WHITE);

        lblJumlahBidSaya = new JLabel("Total Bid Anda di Barang Ini: 0");
        lblJumlahBidSaya.setFont(new Font("SansSerif", Font.PLAIN, 15));
        lblJumlahBidSaya.setForeground(new Color(235, 228, 220));

        JButton btnPemenang = buatTombol("Daftar Pemenang", WARNA_TAUPE, WARNA_TAUPE_HOVER, 155, 36, 12);
        JButton btnKembali = buatTombol("Keluar", WARNA_AMBER, WARNA_AMBER_HOVER, 130, 36, 12);

        panelAtas.add(lblSultan);
        panelAtas.add(lblSisaToken);
        panelAtas.add(lblJumlahBidSaya);
        panelAtas.add(Box.createHorizontalStrut(10));
        panelAtas.add(btnPemenang);
        panelAtas.add(btnKembali);
        add(panelAtas, BorderLayout.NORTH);

        // Tabel Katalog & Riwayat
        modelKatalog = new DefaultTableModel(new String[]{"ID", "Nama Barang", "Kategori", "Harga Tertinggi",
            "Pemenang", "Sisa Waktu", "Status", "Info Spesifik"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblKatalog = new JTable(modelKatalog);
        gayaTabel(tblKatalog);

        modelRiwayat = new DefaultTableModel(new String[]{"Penawar", "Nominal", "Waktu"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        tblRiwayat = new JTable(modelRiwayat);
        gayaTabel(tblRiwayat);

        JScrollPane scrollKatalog = buatScrollPane(tblKatalog);
        JScrollPane scrollRiwayat = buatScrollPane(tblRiwayat);

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollKatalog, scrollRiwayat);
        splitPane.setDividerLocation(770);
        splitPane.setDividerSize(8);
        splitPane.setBorder(new EmptyBorder(0, 8, 8, 8));
        splitPane.setBackground(WARNA_TAUPE);
        splitPane.setUI(new BasicSplitPaneUI() {
            @Override
            public BasicSplitPaneDivider createDefaultDivider() {
                return new BasicSplitPaneDivider(this) {
                    @Override
                    public void paint(Graphics g) {
                        g.setColor(WARNA_TAUPE);
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                };
            }
        });

        JPanel panelTengah = new JPanel(new BorderLayout());
        panelTengah.setBackground(WARNA_TAUPE);
        panelTengah.add(splitPane, BorderLayout.CENTER);
        add(panelTengah, BorderLayout.CENTER);

        // Panel bawah (cokelat tua)
        JPanel panelBawah = new JPanel(new GridLayout(2, 1, 0, 6));
        panelBawah.setBackground(WARNA_GELAP);
        panelBawah.setBorder(new EmptyBorder(8, 12, 12, 12));

        JPanel panelInfo = new JPanel(new FlowLayout(FlowLayout.LEFT, 28, 2));
        panelInfo.setBackground(WARNA_GELAP);

        lblHargaTertinggi = new JLabel("Harga Tertinggi: Rp 0");
        lblHargaTertinggi.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblHargaTertinggi.setForeground(Color.WHITE);

        lblPemenangSementara = new JLabel("Pemenang Sementara: -");
        lblPemenangSementara.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblPemenangSementara.setForeground(Color.WHITE);

        lblNominalTawaran = new JLabel("Tawaran Anda: Rp 0");
        lblNominalTawaran.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblNominalTawaran.setForeground(Color.WHITE);

        panelInfo.add(lblHargaTertinggi);
        panelInfo.add(lblPemenangSementara);
        panelInfo.add(lblNominalTawaran);

        JPanel panelTombol = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        panelTombol.setBackground(WARNA_GELAP);

        btnQuickBid = buatTombol("Quick Bid (Minimal)", WARNA_TAUPE, WARNA_TAUPE_HOVER, 175, 42, 12);
        btnKurangKelipatan = buatTombol("-", WARNA_TAUPE, WARNA_TAUPE_HOVER, 90, 42, 26);
        btnTambahKelipatan = buatTombol("+", WARNA_TAUPE, WARNA_TAUPE_HOVER, 90, 42, 26);
        btnAjukanTawaran = buatTombol("Ajukan Tawaran", WARNA_TAUPE, WARNA_TAUPE_HOVER, 175, 42, 12);

        panelTombol.add(btnQuickBid);
        panelTombol.add(btnKurangKelipatan);
        panelTombol.add(btnTambahKelipatan);
        panelTombol.add(btnAjukanTawaran);

        panelBawah.add(panelInfo);
        panelBawah.add(panelTombol);
        add(panelBawah, BorderLayout.SOUTH);

        tblKatalog.getSelectionModel().addListSelectionListener(e -> {
            if (sedangMemperbaruiTabel || e.getValueIsAdjusting()) {
                return;
            }
            if (tblKatalog.getSelectedRow() >= 0) {
                int id = (int) modelKatalog.getValueAt(tblKatalog.getSelectedRow(), 0);
                for (BarangLelang b : daftarBarang) {
                    if (b.getIdBarang() == id) {
                        barangTerpilih = b;
                        nominalTawaranAktif = b.hitungMinimalBidBerikutnya();
                        int jumlahBid = dao.hitungJumlahBidPembeli(b.getIdBarang(), namaSultan);
                        sisaToken = Math.max(0, MAKS_TOKEN_PER_BARANG - jumlahBid);
                        lblSisaToken.setText("Sisa Token Barang Ini: " + sisaToken + "/10");
                        lblJumlahBidSaya.setText("Total Bid Anda di Barang Ini: " + jumlahBid);
                        lblHargaTertinggi
                                .setText("Harga Tertinggi: Rp " + String.format("%,.0f", b.getHargaTertinggi()));
                        lblPemenangSementara.setText("Pemenang Sementara: " + b.getPemenangSementara());
                        lblNominalTawaran.setText("Tawaran Anda: Rp " + String.format("%,.0f", nominalTawaranAktif));
                        validasiTombolMinus();
                        break;
                    }
                }
            }
        });

        btnTambahKelipatan.addActionListener(e -> tambahKelipatan());
        btnKurangKelipatan.addActionListener(e -> kurangKelipatan());

        btnQuickBid.addActionListener(e -> {
            if (barangTerpilih == null) {
                return;
            }
            double minimal = barangTerpilih.hitungMinimalBidBerikutnya();
            eksekusiBid(minimal, minimal);
        });

        btnAjukanTawaran.addActionListener(e -> {
            if (barangTerpilih == null) {
                return;
            }
            double minimal = barangTerpilih.hitungMinimalBidBerikutnya();
            eksekusiBid(nominalTawaranAktif, minimal);
        });

        btnPemenang.addActionListener(e -> new DaftarPemenangFrame().setVisible(true));
        btnKembali.addActionListener(e -> {
            if (syncThread != null) {
                syncThread.hentikan();
            }
            new HalamanAwalFrame().setVisible(true);
            dispose();
        });

        syncThread = new SinkronisasiDataThread(dao, this);
        syncThread.start();
    }

    private void gayaTabel(JTable tabel) {
        tabel.setBackground(WARNA_TABEL_BG);
        tabel.setForeground(WARNA_TEKS_GELAP);
        tabel.setSelectionBackground(WARNA_SELEKSI);
        tabel.setSelectionForeground(WARNA_TEKS_GELAP);
        tabel.setRowHeight(28);
        tabel.setShowGrid(false);
        tabel.setIntercellSpacing(new Dimension(0, 1));
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JTableHeader header = tabel.getTableHeader();
        header.setBackground(WARNA_TAUPE);
        header.setForeground(WARNA_TEKS_GELAP);
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setPreferredSize(new Dimension(0, 34));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer();
        headerRenderer.setBackground(WARNA_TAUPE);
        headerRenderer.setForeground(WARNA_TEKS_GELAP);
        headerRenderer.setFont(new Font("SansSerif", Font.BOLD, 12));
        headerRenderer.setBorder(new EmptyBorder(0, 8, 0, 8));
        header.setDefaultRenderer(headerRenderer);
    }

    private JScrollPane buatScrollPane(JTable tabel) {
        JScrollPane scroll = new JScrollPane(tabel);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(WARNA_TABEL_BG);
        scroll.setBackground(WARNA_TAUPE);
        return scroll;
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
                if (btn.isEnabled()) {
                    btn.setBackground(hover);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    private String formatSisaWaktu(BarangLelang b) {
        if ("SELESAI".equalsIgnoreCase(b.getStatus())) {
            return b.getBatasWaktu();
        }
        try {
            String raw = b.getBatasWaktu().replace(".0", "");
            LocalDateTime batas = LocalDateTime.parse(raw, FORMAT_WAKTU);
            LocalDateTime sekarang = LocalDateTime.now();
            Duration durasi = Duration.between(sekarang, batas);
            long totalDetik = durasi.getSeconds();
            if (totalDetik <= 0) {
                return b.getBatasWaktu();
            }
            long jam = totalDetik / 3600;
            long menit = (totalDetik % 3600) / 60;
            long detik = totalDetik % 60;
            return String.format("%02d:%02d:%02d", jam, menit, detik);
        } catch (Exception e) {
            return b.getBatasWaktu();
        }
    }

    private void eksekusiBid(double nominal, double minimal) {
        if (sisaToken <= 0) {
            JOptionPane.showMessageDialog(this, "Token Anda di barang ini sudah habis (0/10)!");
            return;
        }
        if (barangTerpilih.getPemenangSementara().equalsIgnoreCase(namaSultan)) {
            tampilkanPeringatanBidTerakhir();
            return;
        }
        new Thread(new ProsesBidRunnable(dao, this, barangTerpilih.getIdBarang(), namaSultan, nominal, minimal))
                .start();
    }

    private void tambahKelipatan() {
        if (barangTerpilih == null) {
            return;
        }
        double selisih = barangTerpilih.hitungMinimalBidBerikutnya() - barangTerpilih.getHargaTertinggi();
        nominalTawaranAktif += selisih;
        lblNominalTawaran.setText("Tawaran Anda: Rp " + String.format("%,.0f", nominalTawaranAktif));
        validasiTombolMinus();
    }

    private void kurangKelipatan() {
        if (barangTerpilih == null) {
            return;
        }
        double minimal = barangTerpilih.hitungMinimalBidBerikutnya();
        double selisih = minimal - barangTerpilih.getHargaTertinggi();
        if (nominalTawaranAktif - selisih >= minimal) {
            nominalTawaranAktif -= selisih;
        } else {
            nominalTawaranAktif = minimal;
        }
        lblNominalTawaran.setText("Tawaran Anda: Rp " + String.format("%,.0f", nominalTawaranAktif));
        validasiTombolMinus();
    }

    private void validasiTombolMinus() {
        if (barangTerpilih == null) {
            btnKurangKelipatan.setEnabled(false);
            return;
        }
        btnKurangKelipatan.setEnabled(nominalTawaranAktif > barangTerpilih.hitungMinimalBidBerikutnya());
    }

    public void perbaruiTampilanDariThread(List<BarangLelang> listBarang, List<RiwayatBid> listRiwayat,
            int jumlahBidSaya) {
        sedangMemperbaruiTabel = true;
        try {
            int selectedId = getIdBarangTerpilih();
            this.daftarBarang = listBarang;

            modelKatalog.setRowCount(0);
            int rowToSelect = -1;
            for (int i = 0; i < listBarang.size(); i++) {
                BarangLelang b = listBarang.get(i);
                modelKatalog.addRow(new Object[]{
                    b.getIdBarang(),
                    b.getNamaBarang(),
                    b.getKategori(),
                    String.format("Rp %,.0f", b.getHargaTertinggi()),
                    b.getPemenangSementara(),
                    formatSisaWaktu(b),
                    b.getStatus(),
                    b.getInfoSpesifik()
                });
                if (b.getIdBarang() == selectedId) {
                    rowToSelect = i;
                    barangTerpilih = b;
                }
            }
            if (rowToSelect >= 0) {
                tblKatalog.setRowSelectionInterval(rowToSelect, rowToSelect);
                lblHargaTertinggi
                        .setText("Harga Tertinggi: Rp " + String.format("%,.0f", barangTerpilih.getHargaTertinggi()));
                lblPemenangSementara.setText("Pemenang Sementara: " + barangTerpilih.getPemenangSementara());
                double minimalBid = barangTerpilih.hitungMinimalBidBerikutnya();
                if (nominalTawaranAktif < minimalBid) {
                    nominalTawaranAktif = minimalBid;
                    lblNominalTawaran.setText("Tawaran Anda: Rp " + String.format("%,.0f", nominalTawaranAktif));
                }
                sisaToken = Math.max(0, MAKS_TOKEN_PER_BARANG - jumlahBidSaya);
                lblSisaToken.setText("Sisa Token Barang Ini: " + sisaToken + "/10");
                validasiTombolMinus();
            }

            modelRiwayat.setRowCount(0);
            for (RiwayatBid r : listRiwayat) {
                modelRiwayat.addRow(new Object[]{
                    r.getNamaPenawar(),
                    String.format("Rp %,.0f", r.getNominalBid()),
                    r.getWaktuBid()
                });
            }
            lblJumlahBidSaya.setText("Total Bid Anda di Barang Ini: " + jumlahBidSaya);
        } finally {
            sedangMemperbaruiTabel = false;
        }
    }

    public void tampilkanPeringatanBidTerakhir() {
        JOptionPane.showMessageDialog(this, "Anda masih menjadi penawar tertinggi saat ini!", "Peringatan",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void kurangiToken() {
        if (sisaToken > 0) {
            sisaToken--;
        }
        lblSisaToken.setText("Sisa Token Barang Ini: " + sisaToken + "/10");
    }

    public int getIdBarangTerpilih() {
        return barangTerpilih != null ? barangTerpilih.getIdBarang() : -1;
    }

    public String getNamaSultan() {
        return namaSultan;
    }
}
