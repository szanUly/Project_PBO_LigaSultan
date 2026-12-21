package model;

public class RiwayatBid {
    private int idBid;
    private int idBarang;
    private String namaPenawar;
    private double nominalBid;
    private String waktuBid;

    public RiwayatBid(int idBid, int idBarang, String namaPenawar, double nominalBid, String waktuBid) {
        this.idBid = idBid;
        this.idBarang = idBarang;
        this.namaPenawar = namaPenawar;
        this.nominalBid = nominalBid;
        this.waktuBid = waktuBid;
    }

    public int getIdBid() {
        return idBid;
    }

    public int getIdBarang() {
        return idBarang;
    }

    public String getNamaPenawar() {
        return namaPenawar;
    }

    public double getNominalBid() {
        return nominalBid;
    }

    public String getWaktuBid() {
        return waktuBid;
    }
}
