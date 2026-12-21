package model;

public class Pembeli {
    private int idPembeli;
    private String namaPembeli;
    private String password;
    private int sisaToken;
    private String statusAkun;

    public Pembeli(int idPembeli, String namaPembeli, int sisaToken, String statusAkun) {
        this.idPembeli = idPembeli;
        this.namaPembeli = namaPembeli;
        this.password = "";
        this.sisaToken = sisaToken;
        this.statusAkun = statusAkun;
    }

    public Pembeli(int idPembeli, String namaPembeli, String password, int sisaToken, String statusAkun) {
        this.idPembeli = idPembeli;
        this.namaPembeli = namaPembeli;
        this.password = password;
        this.sisaToken = sisaToken;
        this.statusAkun = statusAkun;
    }

    public int getIdPembeli() {
        return idPembeli;
    }

    public String getNamaPembeli() {
        return namaPembeli;
    }

    public String getPassword() {
        return password;
    }

    public int getSisaToken() {
        return sisaToken;
    }

    public void setSisaToken(int token) {
        this.sisaToken = token;
    }

    public String getStatusAkun() {
        return statusAkun;
    }

    public void setStatusAkun(String status) {
        this.statusAkun = status;
    }
}
