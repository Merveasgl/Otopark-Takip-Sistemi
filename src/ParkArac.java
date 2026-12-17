import java.time.LocalDateTime;
import java.util.Properties;


public class ParkArac {
    private final String plaka;
    private final LocalDateTime bitisZamani;
    private boolean bildirimGonderildi;

    public ParkArac(String plaka, int sureDakika) {
        this.plaka = plaka;
        this.bitisZamani = SimulasyonSaat.now().plusMinutes(sureDakika) ;
        this.bildirimGonderildi = false;
        }

        public String getPlaka(){
        return plaka;
    }
    public boolean suresiDolduMu(LocalDateTime simdi) {
        return !simdi.isBefore(bitisZamani) ;
    }
    public boolean isBildirimGonderildi() {
        return bildirimGonderildi;
    }

    public void setBildirimGonderildi(boolean bildirimGonderildi) {
        this.bildirimGonderildi = bildirimGonderildi;
    }
}
