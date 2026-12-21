package dao;

import model.BarangLelang;
import model.Pembeli;
import model.RiwayatBid;
import java.util.List;

public interface LelangDAO {
    String loginAtauDaftar(String namaPembeli, String password);

    String loginAdmin(String namaAdmin, String password);

    List<BarangLelang> ambilSemuaBarang();

    List<BarangLelang> ambilBarangSelesai();

    String prosesBid(int idBarang, String namaPenawar, double nominalBaru, double minimalValid);

    int hitungJumlahBidPembeli(int idBarang, String namaPenawar);

    List<RiwayatBid> ambilRiwayatBid(int idBarang);

    List<RiwayatBid> ambilRiwayatBidPembeli(int idBarang, String namaPenawar);

    boolean tambahBarang(BarangLelang barang);

    boolean hapusBarang(int idBarang);

    boolean perpanjangWaktuLelang(int idBarang, String batasWaktuBaru);

    boolean resetPaksaLelang(int idBarang);

    boolean selesaikanLelang(int idBarang);

    List<Pembeli> ambilSemuaPembeli();

    boolean kelolaPembeli(Pembeli pembeli, String aksi);
}