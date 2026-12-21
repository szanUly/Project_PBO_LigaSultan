package thread;

import dao.LelangDAO;
import view.ArenaLelangFrame;
import javax.swing.*;

public class ProsesBidRunnable implements Runnable {
    private LelangDAO dao;
    private ArenaLelangFrame frame;
    private int idBarang;
    private String namaPenawar;
    private double nominalBid;
    private double minimalValid;

    public ProsesBidRunnable(LelangDAO dao, ArenaLelangFrame frame, int idBarang, String nama, double nominal,
            double minimal) {
        this.dao = dao;
        this.frame = frame;
        this.idBarang = idBarang;
        this.namaPenawar = nama;
        this.nominalBid = nominal;
        this.minimalValid = minimal;
    }

    @Override
    public void run() {
        String hasil = dao.prosesBid(idBarang, namaPenawar, nominalBid, minimalValid);
        SwingUtilities.invokeLater(() -> {
            if ("SUKSES".equals(hasil)) {
                frame.kurangiToken();
                JOptionPane.showMessageDialog(frame,
                        "Tawaran berhasil diajukan sebesar Rp " + String.format("%,.0f", nominalBid));
            } else {
                JOptionPane.showMessageDialog(frame, hasil, "Bid Gagal", JOptionPane.WARNING_MESSAGE);
            }
        });
    }
}