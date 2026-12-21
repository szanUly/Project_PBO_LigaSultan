package model;

public class BarangKendaraan extends BarangLelang {
    private String jenisKendaraan;
    private String kelengkapanSurat;
    private final double PERSENTASE_KENAIKAN = 0.05;

    public BarangKendaraan(int id, String nama, double hargaAwal, double hargaTertinggi, String pemenang,
            String batasWaktu, String status, String jenisKendaraan, String kelengkapanSurat) {
        super(id, nama, hargaAwal, hargaTertinggi, pemenang, batasWaktu, status);
        this.jenisKendaraan = jenisKendaraan;
        this.kelengkapanSurat = kelengkapanSurat;
    }

    @Override
    public double hitungMinimalBidBerikutnya() {
        double tambahan = Math.ceil((getHargaTertinggi() * PERSENTASE_KENAIKAN) / 1000.0) * 1000.0;
        return getHargaTertinggi() + Math.max(tambahan, 50000);
    }

    @Override
    public String getKategori() {
        return "KENDARAAN";
    }

    @Override
    public String getInfoSpesifik() {
        return "Jenis: " + jenisKendaraan + " | Surat: " + kelengkapanSurat;
    }

    public String getJenisKendaraan() {
        return jenisKendaraan;
    }

    public String getKelengkapanSurat() {
        return kelengkapanSurat;
    }
}