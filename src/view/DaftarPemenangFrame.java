package view;

import dao.LelangDAO;
import dao.LelangDAOImpl;
import model.BarangLelang;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;

public class DaftarPemenangFrame extends JFrame {
    private static final Color WARNA_GELAP = new Color(58, 45, 38);
    private static final Color WARNA_TAUPE = new Color(117, 94, 78);
    private static final Color WARNA_TAUPE_HOVER = new Color(138, 112, 94);
    private static final Color WARNA_AMBER = new Color(181, 107, 20);
    private static final Color WARNA_AMBER_HOVER = new Color(204, 124, 28);
    private static final Color WARNA_SELEKSI = new Color(145, 118, 98);
    private static final Color WARNA_TEKS_GELAP = new Color(20, 20, 20);

    private LelangDAO dao;
    private JTable tblPemenang;
    private DefaultTableModel modelPemenang;
    private JButton btnRefresh;
    private JButton btnTutup;
    private JFrame frameSebelumnya;

    public DaftarPemenangFrame() {
        this(null);
    }

    public DaftarPemenangFrame(JFrame frameSebelumnya) {
        this.frameSebelumnya = frameSebelumnya;
        this.dao = new LelangDAOImpl();

        setTitle("Daftar Pemenang Lelang");
        setSize(1050, 620);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(WARNA_TAUPE);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int konfirmasi = JOptionPane.showConfirmDialog(
                        DaftarPemenangFrame.this,
                        "Yakin mau menutup Daftar Pemenang?",
                        "Konfirmasi Tutup",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                if (konfirmasi == JOptionPane.YES_OPTION) {
                    kembali();
                }
            }
        });

        modelPemenang = new DefaultTableModel(
                new String[] { "ID", "Nama Barang", "Kategori", "Harga Akhir", "Pemenang" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblPemenang = new JTable(modelPemenang);
        tblPemenang.setBackground(WARNA_TAUPE);
        tblPemenang.setForeground(WARNA_TEKS_GELAP);
        tblPemenang.setSelectionBackground(WARNA_SELEKSI);
        tblPemenang.setSelectionForeground(WARNA_TEKS_GELAP);
        tblPemenang.setRowHeight(34);
        tblPemenang.setShowGrid(false);
        tblPemenang.setIntercellSpacing(new Dimension(0, 0));
        tblPemenang.setFont(new Font("SansSerif", Font.PLAIN, 14));

        // Header kolom gaya kotak taupe di atas latar cokelat tua
        JTableHeader header = tblPemenang.getTableHeader();
        header.setBackground(WARNA_GELAP);
        header.setPreferredSize(new Dimension(0, 52));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = new JLabel(value != null ? value.toString() : "", SwingConstants.CENTER);
                lbl.setOpaque(true);
                lbl.setBackground(WARNA_TAUPE);
                lbl.setForeground(WARNA_TEKS_GELAP);
                lbl.setFont(new Font("SansSerif", Font.BOLD, 14));
                lbl.setBorder(BorderFactory.createMatteBorder(8, 10, 8, 10, WARNA_GELAP));
                return lbl;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer();
        cellRenderer.setBackground(WARNA_TAUPE);
        cellRenderer.setForeground(WARNA_TEKS_GELAP);
        cellRenderer.setBorder(new EmptyBorder(0, 14, 0, 14));
        tblPemenang.setDefaultRenderer(Object.class, cellRenderer);

        tblPemenang.getColumnModel().getColumn(0).setMaxWidth(80);
        tblPemenang.getColumnModel().getColumn(0).setPreferredWidth(60);

        JScrollPane scroll = new JScrollPane(tblPemenang);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(WARNA_TAUPE);
        scroll.setBackground(WARNA_GELAP);
        add(scroll, BorderLayout.CENTER);

        JPanel panelBawah = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 10));
        panelBawah.setBackground(WARNA_GELAP);
        btnRefresh = buatTombol("Refresh", WARNA_TAUPE, WARNA_TAUPE_HOVER);
        btnTutup = buatTombol(frameSebelumnya != null ? "Kembali" : "Tutup", WARNA_AMBER, WARNA_AMBER_HOVER);
        panelBawah.add(btnRefresh);
        panelBawah.add(btnTutup);
        add(panelBawah, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> muatDataPemenang());
        btnTutup.addActionListener(e -> kembali());

        muatDataPemenang();
    }

    private void kembali() {
        if (frameSebelumnya != null) {
            frameSebelumnya.setVisible(true);
        }
        dispose();
    }

    private JButton buatTombol(String teks, Color bg, Color hover) {
        JButton btn = new JButton(teks);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 12));
        btn.setPreferredSize(new Dimension(110, 34));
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

    private void muatDataPemenang() {
        modelPemenang.setRowCount(0);
        List<BarangLelang> list = dao.ambilBarangSelesai();
        for (BarangLelang b : list) {
            modelPemenang.addRow(new Object[] {
                    b.getIdBarang(),
                    b.getNamaBarang(),
                    b.getKategori(),
                    String.format("Rp %,.0f", b.getHargaTertinggi()),
                    b.getPemenangSementara()
            });
        }
    }
}