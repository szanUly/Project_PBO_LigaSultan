package view;

import dao.LelangDAO;
import dao.LelangDAOImpl;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class HalamanAwalFrame extends JFrame {
    private static final Color WARNA_GELAP = new Color(58, 45, 38); // #3A2D26
    private static final Color WARNA_TAUPE = new Color(117, 94, 78); // #755E4E
    private static final Color WARNA_AMBER = new Color(181, 107, 20); // #B56B14
    private static final Color WARNA_AMBER_HOVER = new Color(204, 124, 28);
    private static final Color WARNA_INPUT_GELAP = new Color(46, 35, 29); // #2E231D
    private static final Color WARNA_PLACEHOLDER = new Color(185, 175, 168);

    private LelangDAO dao;
    private JTextField txtNamaSultan;
    private JPasswordField txtPassword;
    private JTextField txtNamaAdmin;
    private JPasswordField txtPasswordAdmin;
    private JButton btnMasukArena;
    private JButton btnLihatPemenang;
    private JButton btnAdmin;

    public HalamanAwalFrame() {
        this.dao = new LelangDAOImpl();

        setTitle("LigaSultan - Live Auction");
        setSize(1050, 620);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                int konfirmasi = JOptionPane.showConfirmDialog(
                        HalamanAwalFrame.this,
                        "Yakin mau keluar dari aplikasi LigaSultan?",
                        "Konfirmasi Keluar",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE);
                if (konfirmasi == JOptionPane.YES_OPTION) {
                    System.exit(0);
                }
            }
        });

        // Header atas (cokelat tua)
        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        panelHeader.setBackground(WARNA_GELAP);
        panelHeader.setPreferredSize(new Dimension(0, 58));

        JPanel badgeKecil = buatBadgeRounded("LS", 32, 14, Color.BLACK);
        JLabel lblBrandAtas = new JLabel("LigaSultan");
        lblBrandAtas.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblBrandAtas.setForeground(Color.WHITE);

        panelHeader.add(badgeKecil);
        panelHeader.add(lblBrandAtas);
        add(panelHeader, BorderLayout.NORTH);

        // Area tengah (cokelat taupe) dengan kartu di tengah
        JPanel panelBg = new JPanel(new GridBagLayout());
        panelBg.setBackground(WARNA_TAUPE);

        JPanel kartu = new JPanel();
        kartu.setLayout(new BoxLayout(kartu, BoxLayout.Y_AXIS));
        kartu.setBackground(WARNA_GELAP);
        kartu.setBorder(new EmptyBorder(18, 36, 20, 36));
        kartu.setPreferredSize(new Dimension(410, 466));

        // Logo & judul di dalam kartu
        JPanel panelLogo = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        panelLogo.setBackground(WARNA_GELAP);
        panelLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel badgeBesar = buatBadgeRounded("LS", 60, 22, Color.WHITE);

        JPanel panelTeksLogo = new JPanel();
        panelTeksLogo.setLayout(new BoxLayout(panelTeksLogo, BoxLayout.Y_AXIS));
        panelTeksLogo.setBackground(WARNA_GELAP);

        JLabel lblTitle = new JLabel("LigaSultan");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Live Gladiator Auction para Sultans");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(235, 228, 220));

        panelTeksLogo.add(lblTitle);
        panelTeksLogo.add(Box.createVerticalStrut(2));
        panelTeksLogo.add(lblSubtitle);

        panelLogo.add(badgeBesar);
        panelLogo.add(panelTeksLogo);

        // Label Nama Sultan
        JLabel lblNama = new JLabel("Nama Sultan");
        lblNama.setFont(new Font("SansSerif", Font.BOLD, 12));
        lblNama.setForeground(Color.WHITE);

        JPanel wrapLabel = new JPanel(new BorderLayout());
        wrapLabel.setBackground(WARNA_GELAP);
        wrapLabel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        wrapLabel.add(lblNama, BorderLayout.WEST);

        // Field Pembeli
        txtNamaSultan = buatTextFieldPlaceholder("Masukkan nama", WARNA_INPUT_GELAP, WARNA_PLACEHOLDER);
        txtPassword = buatPasswordFieldPlaceholder("Password", WARNA_AMBER, new Color(245, 225, 200));

        // Tombol Pembeli
        btnMasukArena = buatTombolAmber("Masuk / Daftar ke Arena");
        btnLihatPemenang = buatTombolAmber("Daftar Pemenang");

        // Field & Tombol Admin
        txtNamaAdmin = buatTextFieldPlaceholder("Masukkan nama admin", WARNA_INPUT_GELAP, WARNA_PLACEHOLDER);
        txtPasswordAdmin = buatPasswordFieldPlaceholder("Masukkan password", WARNA_AMBER, new Color(245, 225, 200));
        btnAdmin = buatTombolAmber("Panel Admin");

        kartu.add(panelLogo);
        kartu.add(Box.createVerticalStrut(14));
        kartu.add(wrapLabel);
        kartu.add(Box.createVerticalStrut(4));
        kartu.add(txtNamaSultan);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(txtPassword);
        kartu.add(Box.createVerticalStrut(10));
        kartu.add(btnMasukArena);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(btnLihatPemenang);
        kartu.add(Box.createVerticalStrut(18));
        kartu.add(txtNamaAdmin);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(txtPasswordAdmin);
        kartu.add(Box.createVerticalStrut(8));
        kartu.add(btnAdmin);

        panelBg.add(kartu);
        add(panelBg, BorderLayout.CENTER);

        // Footer bawah (cokelat tua)
        JPanel panelFooter = new JPanel();
        panelFooter.setBackground(WARNA_GELAP);
        panelFooter.setPreferredSize(new Dimension(0, 48));
        add(panelFooter, BorderLayout.SOUTH);

        // Aksi tombol pembeli
        btnMasukArena.addActionListener(e -> {
            String nama = txtNamaSultan.getText().trim();
            String pass = new String(txtPassword.getPassword()).trim();
            if (nama.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama dan Password wajib diisi!");
                return;
            }
            String hasil = dao.loginAtauDaftar(nama, pass);
            if ("LOGIN_SUKSES".equals(hasil)) {
                new ArenaLelangFrame(nama).setVisible(true);
                dispose();
            } else if ("DAFTAR_SUKSES".equals(hasil)) {
                JOptionPane.showMessageDialog(this, "Akun baru berhasil dibuat! Selamat datang, " + nama);
                new ArenaLelangFrame(nama).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, hasil, "Login Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnLihatPemenang.addActionListener(e -> new DaftarPemenangFrame().setVisible(true));

        // Aksi tombol login admin
        btnAdmin.addActionListener(e -> {
            String namaAdmin = txtNamaAdmin.getText().trim();
            String passAdmin = new String(txtPasswordAdmin.getPassword()).trim();
            if (namaAdmin.isEmpty() || passAdmin.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama dan Password admin wajib diisi!");
                return;
            }
            String hasil = dao.loginAdmin(namaAdmin, passAdmin);
            if ("LOGIN_SUKSES".equals(hasil)) {
                new AdminFrame().setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, hasil, "Login Admin Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });
    }

    private JTextField buatTextFieldPlaceholder(String placeholder, Color bg, Color warnaPlaceholder) {
        JTextField tf = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(warnaPlaceholder);
                    g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, 14, y);
                    g2.dispose();
                }
            }
        };
        tf.setBackground(bg);
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        tf.setBorder(new EmptyBorder(8, 14, 8, 14));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return tf;
    }

    private JPasswordField buatPasswordFieldPlaceholder(String placeholder, Color bg, Color warnaPlaceholder) {
        JPasswordField pf = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getPassword().length == 0) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(warnaPlaceholder);
                    g2.setFont(getFont().deriveFont(Font.PLAIN, 13f));
                    FontMetrics fm = g2.getFontMetrics();
                    int y = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();
                    g2.drawString(placeholder, 14, y);
                    g2.dispose();
                }
            }
        };
        pf.setBackground(bg);
        pf.setForeground(Color.WHITE);
        pf.setCaretColor(Color.WHITE);
        pf.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pf.setBorder(new EmptyBorder(8, 14, 8, 14));
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        return pf;
    }

    private JPanel buatBadgeRounded(String teks, int ukuran, int fontSize, Color warnaTeks) {
        JPanel panel = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(WARNA_AMBER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(ukuran, ukuran));
        JLabel lbl = new JLabel(teks);
        lbl.setFont(new Font("SansSerif", Font.BOLD, fontSize));
        lbl.setForeground(warnaTeks);
        panel.add(lbl);
        return panel;
    }

    private JButton buatTombolAmber(String teks) {
        JButton btn = new JButton(teks);
        btn.setBackground(WARNA_AMBER);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setPreferredSize(new Dimension(338, 36));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(WARNA_AMBER_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                btn.setBackground(WARNA_AMBER);
            }
        });
        return btn;
    }
}