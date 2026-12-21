package model;

public abstract class BarangLelang {
    private int idBarang;
    private String namaBarang;
    private double hargaAwal;
    private double hargaTertinggi;
    private String pemenangSementara;
    private String batasWaktu;
    private String status;

    public BarangLelang(int id, String nama, double hargaAwal, double hargaTertinggi, String pemenang,
            String batasWaktu, String status) {
        this.idBarang = id;
        this.namaBarang = nama;
        this.hargaAwal = hargaAwal;
        this.hargaTertinggi = hargaTertinggi;
        this.pemenangSementara = pemenang;
        this.batasWaktu = batasWaktu;
        this.status = status;
    }

    public abstract double hitungMinimalBidBerikutnya();

    public abstract String getKategori();

    public abstract String getInfoSpesifik();

    public int getIdBarang() {
        return idBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public double getHargaAwal() {
        return hargaAwal;
    }

    public double getHargaTertinggi() {
        return hargaTertinggi;
    }

    public void setHargaTertinggi(double harga) {
        this.hargaTertinggi = harga;
    }

    public String getPemenangSementara() {
        return pemenangSementara;
    }

    public void setPemenangSementara(String nama) {
        this.pemenangSementara = nama;
    }

    public String getBatasWaktu() {
        return batasWaktu;
    }

    public void setBatasWaktu(String waktu) {
        this.batasWaktu = waktu;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}