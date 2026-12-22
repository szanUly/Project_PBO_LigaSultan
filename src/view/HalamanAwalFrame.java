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
import java.io.File;

public class HalamanAwalFrame extends JFrame {
    private static final String PATH_LOGO = "lib/logo.jpeg";

    private static final Color WARNA_GELAP = new Color(58, 45, 38); 
    private static final Color WARNA_TAUPE = new Color(117, 94, 78);
    private static final Color WARNA_AMBER = new Color(181, 107, 20); 
    private static final Color WARNA_AMBER_HOVER = new Color(204, 124, 28);
    private static final Color WARNA_INPUT_GELAP = new Color(46, 35, 29); 
    private static final Color WARNA_PLACEHOLDER = new Color(185, 175, 168);

    private LelangDAO dao;

    private JTextField txtNamaSultan;
    private JPasswordField txtPassword;
    private JButton btnBukaDaftar;
    private JButton btnLogin;
    private JButton btnLihatPemenang;

    private JPanel kartuDaftar;
    private JTextField txtDaftarNama;
    private JPasswordField txtDaftarPassword;
    private JPasswordField txtConfirmPassword;
    private JButton btnBuatAkunBaru;

    public HalamanAwalFrame() {
        this.dao = new LelangDAOImpl();

        setTitle("LigaSultan - Live Auction");
        setSize(1050, 620);
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        File fileLogo = new File(PATH_LOGO);
        if (fileLogo.exists()) {
            setIconImage(new ImageIcon(PATH_LOGO).getImage());
        }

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

        JPanel panelHeader = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        panelHeader.setBackground(WARNA_GELAP);
        panelHeader.setPreferredSize(new Dimension(0, 58));

        JComponent logoKecil = buatLogoAtauBadge(32, 14, Color.BLACK);
        JLabel lblBrandAtas = new JLabel("LigaSultan");
        lblBrandAtas.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblBrandAtas.setForeground(Color.WHITE);

        panelHeader.add(logoKecil);
        panelHeader.add(lblBrandAtas);
        add(panelHeader, BorderLayout.NORTH);

        JPanel panelBg = new JPanel(new GridBagLayout());
        panelBg.setBackground(WARNA_TAUPE);

        JPanel panelKartuWrapper = new JPanel(new GridBagLayout());
        panelKartuWrapper.setOpaque(false);

        JPanel kartuLogin = new JPanel();
        kartuLogin.setLayout(new BoxLayout(kartuLogin, BoxLayout.Y_AXIS));
        kartuLogin.setBackground(WARNA_GELAP);
        kartuLogin.setBorder(new EmptyBorder(30, 36, 32, 36));
        kartuLogin.setPreferredSize(new Dimension(410, 410));

        JPanel panelLogo = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        panelLogo.setBackground(WARNA_GELAP);
        panelLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JComponent logoBesar = buatLogoAtauBadge(72, 26, Color.WHITE);

        JPanel panelTeksLogo = new JPanel();
        panelTeksLogo.setLayout(new BoxLayout(panelTeksLogo, BoxLayout.Y_AXIS));
        panelTeksLogo.setBackground(WARNA_GELAP);

        JLabel lblTitle = new JLabel("LigaSultan");
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 30));
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Live Gladiator Auction para Sultans");
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(235, 228, 220));

        panelTeksLogo.add(lblTitle);
        panelTeksLogo.add(Box.createVerticalStrut(2));
        panelTeksLogo.add(lblSubtitle);

        panelLogo.add(logoBesar);
        panelLogo.add(panelTeksLogo);

        txtNamaSultan = buatTextFieldPlaceholder("Masukkan nama", WARNA_INPUT_GELAP, WARNA_PLACEHOLDER);
        txtPassword = buatPasswordFieldPlaceholder("Masukkan password", WARNA_INPUT_GELAP, WARNA_PLACEHOLDER);

        JPanel panelTombolAksi = new JPanel(new GridLayout(1, 2, 12, 0));
        panelTombolAksi.setBackground(WARNA_GELAP);
        panelTombolAksi.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        panelTombolAksi.setPreferredSize(new Dimension(338, 40));

        btnBukaDaftar = buatTombolAmber("Daftar", 40);
        btnLogin = buatTombolAmber("Login", 40);
        panelTombolAksi.add(btnBukaDaftar);
        panelTombolAksi.add(btnLogin);

        btnLihatPemenang = buatTombolAmber("Lihat Pemenang", 42);

        kartuLogin.add(panelLogo);
        kartuLogin.add(Box.createVerticalStrut(26));
        kartuLogin.add(buatWrapLabel("Nama Sultan / Admin"));
        kartuLogin.add(Box.createVerticalStrut(8));
        kartuLogin.add(txtNamaSultan);
        kartuLogin.add(Box.createVerticalStrut(14));
        kartuLogin.add(txtPassword);
        kartuLogin.add(Box.createVerticalStrut(22));
        kartuLogin.add(panelTombolAksi);
        kartuLogin.add(Box.createVerticalStrut(10));
        kartuLogin.add(btnLihatPemenang);

        kartuDaftar = new JPanel();
        kartuDaftar.setLayout(new BoxLayout(kartuDaftar, BoxLayout.Y_AXIS));
        kartuDaftar.setBackground(WARNA_GELAP);
        kartuDaftar.setBorder(new EmptyBorder(30, 36, 32, 36));
        kartuDaftar.setPreferredSize(new Dimension(410, 410));
        kartuDaftar.setVisible(false);

        JLabel lblJudulDaftar = new JLabel("Daftar Akun Baru");
        lblJudulDaftar.setFont(new Font("SansSerif", Font.BOLD, 28));
        lblJudulDaftar.setForeground(Color.WHITE);
        lblJudulDaftar.setAlignmentX(Component.CENTER_ALIGNMENT);

        txtDaftarNama = buatTextFieldPlaceholder("Masukkan nama", WARNA_INPUT_GELAP, WARNA_PLACEHOLDER);
        txtDaftarPassword = buatPasswordFieldPlaceholder("Buat password", WARNA_INPUT_GELAP, WARNA_PLACEHOLDER);
        txtConfirmPassword = buatPasswordFieldPlaceholder("Confirm password", WARNA_INPUT_GELAP, WARNA_PLACEHOLDER);
        btnBuatAkunBaru = buatTombolAmber("Buat akun baru", 42);

        kartuDaftar.add(lblJudulDaftar);
        kartuDaftar.add(Box.createVerticalStrut(26));
        kartuDaftar.add(buatWrapLabel("Nama Sultan"));
        kartuDaftar.add(Box.createVerticalStrut(8));
        kartuDaftar.add(txtDaftarNama);
        kartuDaftar.add(Box.createVerticalStrut(12));
        kartuDaftar.add(txtDaftarPassword);
        kartuDaftar.add(Box.createVerticalStrut(12));
        kartuDaftar.add(txtConfirmPassword);
        kartuDaftar.add(Box.createVerticalGlue());
        kartuDaftar.add(btnBuatAkunBaru);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 0, 0);
        panelKartuWrapper.add(kartuLogin, gbc);

        gbc.gridx = 1;
        gbc.insets = new Insets(0, 48, 0, 0);
        panelKartuWrapper.add(kartuDaftar, gbc);

        panelBg.add(panelKartuWrapper);
        add(panelBg, BorderLayout.CENTER);

        JPanel panelFooter = new JPanel();
        panelFooter.setBackground(WARNA_GELAP);
        panelFooter.setPreferredSize(new Dimension(0, 48));
        add(panelFooter, BorderLayout.SOUTH);

        
        btnBukaDaftar.addActionListener(e -> {
            boolean tampil = !kartuDaftar.isVisible();
            kartuDaftar.setVisible(tampil);
            panelKartuWrapper.revalidate();
            panelKartuWrapper.repaint();
            if (tampil) {
                txtDaftarNama.requestFocusInWindow();
            }
        });

        btnLogin.addActionListener(e -> {
            String nama = txtNamaSultan.getText().trim();
            String pass = new String(txtPassword.getPassword()).trim();
            if (nama.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Nama dan Password wajib diisi!");
                return;
            }
            String hasil = dao.login(nama, pass);
            if ("ADMIN_SUKSES".equals(hasil)) {
                new AdminFrame().setVisible(true);
                dispose();
            } else if ("LOGIN_SUKSES".equals(hasil)) {
                new ArenaLelangFrame(nama).setVisible(true);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, hasil, "Login Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnBuatAkunBaru.addActionListener(e -> {
            String nama = txtDaftarNama.getText().trim();
            String pass = new String(txtDaftarPassword.getPassword()).trim();
            String confirm = new String(txtConfirmPassword.getPassword()).trim();

            if (nama.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Semua kolom pendaftaran wajib diisi!",
                        "Pendaftaran Gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (!pass.equals(confirm)) {
                JOptionPane.showMessageDialog(this, "Password dan konfirmasi password tidak sama!",
                        "Pendaftaran Gagal", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String hasil = dao.daftarPembeli(nama, pass);
            if ("DAFTAR_SUKSES".equals(hasil)) {
                JOptionPane.showMessageDialog(this,
                        "Akun baru berhasil dibuat! Silakan login dengan akun Anda.",
                        "Pendaftaran Berhasil", JOptionPane.INFORMATION_MESSAGE);
                txtNamaSultan.setText(nama);
                txtPassword.setText("");
                txtDaftarNama.setText("");
                txtDaftarPassword.setText("");
                txtConfirmPassword.setText("");
                kartuDaftar.setVisible(false);
                panelKartuWrapper.revalidate();
                panelKartuWrapper.repaint();
                txtPassword.requestFocusInWindow();
            } else {
                JOptionPane.showMessageDialog(this, hasil, "Pendaftaran Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });

        btnLihatPemenang.addActionListener(e -> {
            new DaftarPemenangFrame(this).setVisible(true);
            setVisible(false);
        });
    }

    private JPanel buatWrapLabel(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setFont(new Font("SansSerif", Font.BOLD, 12));
        lbl.setForeground(Color.WHITE);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(WARNA_GELAP);
        wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE, 20));
        wrap.add(lbl, BorderLayout.WEST);
        return wrap;
    }

    private JComponent buatLogoAtauBadge(int ukuran, int fontSizeFallback, Color warnaTeksFallback) {
        File fileLogo = new File(PATH_LOGO);
        if (fileLogo.exists()) {
            ImageIcon iconAsli = new ImageIcon(PATH_LOGO);
            Image imgScaled = iconAsli.getImage().getScaledInstance(ukuran, ukuran, Image.SCALE_SMOOTH);
            JLabel lblLogo = new JLabel(new ImageIcon(imgScaled));
            lblLogo.setPreferredSize(new Dimension(ukuran, ukuran));
            return lblLogo;
        }
        return buatBadgeRounded("LS", ukuran, fontSizeFallback, warnaTeksFallback);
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
        tf.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tf.setBorder(new EmptyBorder(10, 14, 10, 14));
        tf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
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
        pf.setFont(new Font("SansSerif", Font.PLAIN, 14));
        pf.setBorder(new EmptyBorder(10, 14, 10, 14));
        pf.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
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

    private JButton buatTombolAmber(String teks, int tinggi) {
        JButton btn = new JButton(teks);
        btn.setBackground(WARNA_AMBER);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("SansSerif", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));
        btn.setPreferredSize(new Dimension(338, tinggi));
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