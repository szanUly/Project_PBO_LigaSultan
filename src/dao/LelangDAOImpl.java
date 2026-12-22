package dao;

import model.BarangElektronik;
import model.BarangKendaraan;
import model.BarangLelang;
import model.Pembeli;
import model.RiwayatBid;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LelangDAOImpl implements LelangDAO {
    private static final int MAKS_TOKEN_PER_BARANG = 10;

    private String hashSHA256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hashBytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Gagal melakukan hash password", e);
        }
    }

    @Override
    public String loginAtauDaftar(String nama, String password) {
        try (Connection conn = KoneksiDB.getConnection()) {
            // 1. Cek tabel admin terlebih dahulu (wajib pakai hash SHA-256, tidak
            // auto-daftar)
            String sqlAdmin = "SELECT password FROM admin WHERE nama_admin = ?";
            try (PreparedStatement psAdmin = conn.prepareStatement(sqlAdmin)) {
                psAdmin.setString(1, nama);
                ResultSet rsAdmin = psAdmin.executeQuery();
                if (rsAdmin.next()) {
                    String passHashDb = rsAdmin.getString("password");
                    if (!passHashDb.equals(hashSHA256(password))) {
                        return "Password salah untuk akun " + nama + "!";
                    }
                    return "ADMIN_SUKSES";
                }
            }

            // 2. Jika bukan admin, lanjut cek / auto-daftar di tabel pembeli
            String sqlCek = "SELECT password, status_akun FROM pembeli WHERE nama_pembeli = ?";
            try (PreparedStatement psCek = conn.prepareStatement(sqlCek)) {
                psCek.setString(1, nama);
                ResultSet rs = psCek.executeQuery();
                if (rs.next()) {
                    String passDb = rs.getString("password");
                    String status = rs.getString("status_akun");
                    if ("DIBLOKIR".equalsIgnoreCase(status)) {
                        return "Akun Anda sedang diblokir oleh Admin.";
                    }
                    if (!passDb.equals(password)) {
                        return "Password salah untuk akun " + nama + "!";
                    }
                    return "LOGIN_SUKSES";
                } else {
                    String sqlIns = "INSERT INTO pembeli (nama_pembeli, password, status_akun) VALUES (?, ?, 'AKTIF')";
                    try (PreparedStatement psIns = conn.prepareStatement(sqlIns)) {
                        psIns.setString(1, nama);
                        psIns.setString(2, password);
                        psIns.executeUpdate();
                    }
                    return "DAFTAR_SUKSES";
                }
            }
        } catch (SQLException e) {
            return "Error database: " + e.getMessage();
        }
    }

    private BarangLelang mapBarang(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_barang");
        String nama = rs.getString("nama_barang");
        String kategori = rs.getString("kategori");
        double hargaAwal = rs.getDouble("harga_awal");
        double hargaTertinggi = rs.getDouble("harga_tertinggi");
        String pemenang = rs.getString("pemenang_sementara");
        String batasWaktu = rs.getString("batas_waktu");
        String status = rs.getString("status");

        if ("KENDARAAN".equalsIgnoreCase(kategori)) {
            return new BarangKendaraan(id, nama, hargaAwal, hargaTertinggi, pemenang, batasWaktu, status,
                    rs.getString("jenis_kendaraan"), rs.getString("kelengkapan_surat"));
        } else {
            return new BarangElektronik(id, nama, hargaAwal, hargaTertinggi, pemenang, batasWaktu, status,
                    rs.getString("kondisi"), rs.getString("kelengkapan_garansi"));
        }
    }

    @Override
    public List<BarangLelang> ambilSemuaBarang() {
        List<BarangLelang> list = new ArrayList<>();
        String sqlAutoSelesai = "UPDATE barang_lelang SET status = 'SELESAI' WHERE status = 'BERJALAN' AND batas_waktu <= NOW()";
        String sql = "SELECT * FROM barang_lelang ORDER BY id_barang DESC";
        try (Connection conn = KoneksiDB.getConnection()) {
            try (PreparedStatement psUpd = conn.prepareStatement(sqlAutoSelesai)) {
                psUpd.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapBarang(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<BarangLelang> ambilBarangSelesai() {
        List<BarangLelang> list = new ArrayList<>();
        String sql = "SELECT * FROM barang_lelang WHERE status = 'SELESAI' ORDER BY id_barang DESC";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapBarang(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public String prosesBid(int idBarang, String namaPenawar, double nominalBaru, double minimalValid) {
        Connection conn = null;
        try {
            conn = KoneksiDB.getConnection();
            conn.setAutoCommit(false);

            String cekPembeli = "SELECT status_akun FROM pembeli WHERE nama_pembeli = ? FOR UPDATE";
            try (PreparedStatement psCek = conn.prepareStatement(cekPembeli)) {
                psCek.setString(1, namaPenawar);
                ResultSet rsP = psCek.executeQuery();
                if (rsP.next() && "DIBLOKIR".equalsIgnoreCase(rsP.getString("status_akun"))) {
                    conn.rollback();
                    return "Akun Anda sedang diblokir oleh Admin.";
                }
            }

            String sqlHitungToken = "SELECT COUNT(*) FROM riwayat_bid WHERE id_barang = ? AND nama_penawar = ? FOR UPDATE";
            try (PreparedStatement psTok = conn.prepareStatement(sqlHitungToken)) {
                psTok.setInt(1, idBarang);
                psTok.setString(2, namaPenawar);
                ResultSet rsTok = psTok.executeQuery();
                if (rsTok.next() && rsTok.getInt(1) >= MAKS_TOKEN_PER_BARANG) {
                    conn.rollback();
                    return "Token Anda untuk barang ini sudah habis (maksimal 10 bid per barang).";
                }
            }

            String sqlLock = "SELECT harga_tertinggi, status FROM barang_lelang WHERE id_barang = ? FOR UPDATE";
            double hargaDb;
            String statusDb;
            try (PreparedStatement psLock = conn.prepareStatement(sqlLock)) {
                psLock.setInt(1, idBarang);
                ResultSet rs = psLock.executeQuery();
                if (!rs.next()) {
                    conn.rollback();
                    return "Barang tidak ditemukan.";
                }
                hargaDb = rs.getDouble("harga_tertinggi");
                statusDb = rs.getString("status");
            }

            if (!"BERJALAN".equalsIgnoreCase(statusDb)) {
                conn.rollback();
                return "Lelang sudah selesai.";
            }

            if (nominalBaru < minimalValid || nominalBaru <= hargaDb) {
                conn.rollback();
                return "Nominal kalah cepat! Harga terbaru sudah Rp " + String.format("%,.0f", hargaDb);
            }

            try (PreparedStatement psUpd = conn.prepareStatement(
                    "UPDATE barang_lelang SET harga_tertinggi = ?, pemenang_sementara = ? WHERE id_barang = ?")) {
                psUpd.setDouble(1, nominalBaru);
                psUpd.setString(2, namaPenawar);
                psUpd.setInt(3, idBarang);
                psUpd.executeUpdate();
            }

            try (PreparedStatement psRiwayat = conn.prepareStatement(
                    "INSERT INTO riwayat_bid (id_barang, nama_penawar, nominal_bid, waktu_bid) VALUES (?, ?, ?, NOW())")) {
                psRiwayat.setInt(1, idBarang);
                psRiwayat.setString(2, namaPenawar);
                psRiwayat.setDouble(3, nominalBaru);
                psRiwayat.executeUpdate();
            }

            conn.commit();
            return "SUKSES";
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return "Error database: " + e.getMessage();
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public int hitungJumlahBidPembeli(int idBarang, String namaPenawar) {
        String sql = "SELECT COUNT(*) FROM riwayat_bid WHERE id_barang = ? AND nama_penawar = ?";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            ps.setString(2, namaPenawar);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    @Override
    public List<RiwayatBid> ambilRiwayatBid(int idBarang) {
        List<RiwayatBid> list = new ArrayList<>();
        String sql = "SELECT * FROM riwayat_bid WHERE id_barang = ? ORDER BY id_bid DESC";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new RiwayatBid(
                        rs.getInt("id_bid"),
                        rs.getInt("id_barang"),
                        rs.getString("nama_penawar"),
                        rs.getDouble("nominal_bid"),
                        rs.getString("waktu_bid")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public List<RiwayatBid> ambilRiwayatBidPembeli(int idBarang, String namaPenawar) {
        List<RiwayatBid> list = new ArrayList<>();
        String sql = "SELECT * FROM riwayat_bid WHERE id_barang = ? AND nama_penawar = ? ORDER BY id_bid DESC";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            ps.setString(2, namaPenawar);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new RiwayatBid(
                        rs.getInt("id_bid"),
                        rs.getInt("id_barang"),
                        rs.getString("nama_penawar"),
                        rs.getDouble("nominal_bid"),
                        rs.getString("waktu_bid")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean tambahBarang(BarangLelang barang) {
        String sql = "INSERT INTO barang_lelang (nama_barang, kategori, harga_awal, harga_tertinggi, pemenang_sementara, batas_waktu, status, kondisi, kelengkapan_garansi, jenis_kendaraan, kelengkapan_surat) VALUES (?, ?, ?, ?, '-', ?, 'BERJALAN', ?, ?, ?, ?)";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getNamaBarang());
            ps.setString(2, barang.getKategori());
            ps.setDouble(3, barang.getHargaAwal());
            ps.setDouble(4, barang.getHargaAwal());
            ps.setString(5, barang.getBatasWaktu());

            if (barang instanceof BarangElektronik) {
                BarangElektronik e = (BarangElektronik) barang;
                ps.setString(6, e.getKondisi());
                ps.setString(7, e.getKelengkapanGaransi());
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            } else if (barang instanceof BarangKendaraan) {
                BarangKendaraan k = (BarangKendaraan) barang;
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setString(8, k.getJenisKendaraan());
                ps.setString(9, k.getKelengkapanSurat());
            } else {
                ps.setNull(6, Types.VARCHAR);
                ps.setNull(7, Types.VARCHAR);
                ps.setNull(8, Types.VARCHAR);
                ps.setNull(9, Types.VARCHAR);
            }
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean hapusBarang(int idBarang) {
        String sql = "DELETE FROM barang_lelang WHERE id_barang = ?";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean perpanjangWaktuLelang(int idBarang, String batasWaktuBaru) {
        String sql = "UPDATE barang_lelang SET batas_waktu = ?, status = 'BERJALAN' WHERE id_barang = ?";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, batasWaktuBaru);
            ps.setInt(2, idBarang);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean resetPaksaLelang(int idBarang) {
        Connection conn = null;
        try {
            conn = KoneksiDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psDel = conn.prepareStatement("DELETE FROM riwayat_bid WHERE id_barang = ?")) {
                psDel.setInt(1, idBarang);
                psDel.executeUpdate();
            }

            try (PreparedStatement psUpd = conn.prepareStatement(
                    "UPDATE barang_lelang SET harga_tertinggi = harga_awal, pemenang_sementara = '-', status = 'BERJALAN' WHERE id_barang = ?")) {
                psUpd.setInt(1, idBarang);
                psUpd.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @Override
    public boolean selesaikanLelang(int idBarang) {
        String sql = "UPDATE barang_lelang SET status = 'SELESAI', batas_waktu = NOW() WHERE id_barang = ?";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idBarang);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Pembeli> ambilSemuaPembeli() {
        List<Pembeli> list = new ArrayList<>();
        String sql = "SELECT id_pembeli, nama_pembeli, password, status_akun FROM pembeli ORDER BY id_pembeli DESC";
        try (Connection conn = KoneksiDB.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Pembeli(
                        rs.getInt("id_pembeli"),
                        rs.getString("nama_pembeli"),
                        rs.getString("password"),
                        10,
                        rs.getString("status_akun")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    @Override
    public boolean kelolaPembeli(Pembeli pembeli, String aksi) {
        try (Connection conn = KoneksiDB.getConnection()) {
            if ("TAMBAH".equalsIgnoreCase(aksi)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pembeli (nama_pembeli, password, status_akun) VALUES (?, ?, ?)")) {
                    ps.setString(1, pembeli.getNamaPembeli());
                    ps.setString(2, pembeli.getPassword());
                    ps.setString(3, pembeli.getStatusAkun());
                    return ps.executeUpdate() > 0;
                }
            } else if ("UPDATE".equalsIgnoreCase(aksi)) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE pembeli SET password = ?, status_akun = ? WHERE id_pembeli = ?")) {
                    ps.setString(1, pembeli.getPassword());
                    ps.setString(2, pembeli.getStatusAkun());
                    ps.setInt(3, pembeli.getIdPembeli());
                    return ps.executeUpdate() > 0;
                }
            } else if ("HAPUS".equalsIgnoreCase(aksi)) {
                try (PreparedStatement ps = conn.prepareStatement("DELETE FROM pembeli WHERE id_pembeli = ?")) {
                    ps.setInt(1, pembeli.getIdPembeli());
                    return ps.executeUpdate() > 0;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
}