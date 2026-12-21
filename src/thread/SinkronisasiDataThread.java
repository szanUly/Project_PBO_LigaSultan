package thread;

import dao.LelangDAO;
import model.BarangLelang;
import model.RiwayatBid;
import view.ArenaLelangFrame;
import javax.swing.*;
import java.util.List;

public class SinkronisasiDataThread extends Thread {
    private LelangDAO dao;
    private ArenaLelangFrame frame;
    private volatile boolean berjalan = true;

    public SinkronisasiDataThread(LelangDAO dao, ArenaLelangFrame frame) {
        this.dao = dao;
        this.frame = frame;
    }

    @Override
    public void run() {
        while (berjalan) {
            try {
                List<BarangLelang> listBarang = dao.ambilSemuaBarang();
                int idTerpilih = frame.getIdBarangTerpilih();
                String namaSultan = frame.getNamaSultan();
                List<RiwayatBid> listRiwayat = idTerpilih > 0 ? dao.ambilRiwayatBid(idTerpilih) : List.of();
                int jumlahBidSaya = idTerpilih > 0 ? dao.hitungJumlahBidPembeli(idTerpilih, namaSultan) : 0;

                SwingUtilities
                        .invokeLater(() -> frame.perbaruiTampilanDariThread(listBarang, listRiwayat, jumlahBidSaya));
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                break;
            }
        }
    }

    public void hentikan() {
        this.berjalan = false;
        this.interrupt();
    }
}