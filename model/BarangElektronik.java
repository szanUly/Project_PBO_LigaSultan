package model;

public class BarangElektronik extends BarangLelang {
    private String kondisi;
    private String kelengkapanGaransi;
    private final double KELIPATAN_MINIMAL = 25000;

    public BarangElektronik(int id, String nama, double hargaAwal, double hargaTertinggi, String pemenang,
            String batasWaktu, String status, String kondisi, String kelengkapanGaransi) {
        super(id, nama, hargaAwal, hargaTertinggi, pemenang, batasWaktu, status);
        this.kondisi = kondisi;
        this.kelengkapanGaransi = kelengkapanGaransi;
    }

    @Override
    public double hitungMinimalBidBerikutnya() {
        return getHargaTertinggi() + KELIPATAN_MINIMAL;
    }

    @Override
    public String getKategori() {
        return "ELEKTRONIK";
    }

    @Override
    public String getInfoSpesifik() {
        return "Kondisi: " + kondisi + " | Garansi: " + kelengkapanGaransi;
    }

    public String getKondisi() {
        return kondisi;
    }

    public String getKelengkapanGaransi() {
        return kelengkapanGaransi;
    }
}