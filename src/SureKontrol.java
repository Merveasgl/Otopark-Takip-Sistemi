import java.time.LocalDateTime;
import java.util.List;

public class SureKontrol {
    private final Telegram telegram;
    private final BildirimLog log;

    public SureKontrol(Telegram telegram, BildirimLog log) {
        this.telegram = telegram;
        this.log = log;
    }


    public int kontrolEt(List<ParkArac> araclar) {
        LocalDateTime simdi = SimulasyonSaat.now();
        int gonderilenSayisi = 0;

        for (ParkArac arac : araclar) {

            if (arac.isBildirimGonderildi()) {
                continue;
            }
            if (!arac.suresiDolduMu(simdi)) {
                continue;
            }
            boolean basarili = telegram.sureDolduBildir(arac.getPlaka()) ;
            log.push(new BildirimKaydi(simdi, arac.getPlaka(), "SURE_DOLDU", basarili)) ;

            if (basarili) {
                arac.setBildirimGonderildi(true);
                gonderilenSayisi++;
            }
        }

        return gonderilenSayisi;
    }

    public int saatIlerletVeKontrolEt(List<ParkArac> araclar) {
        SimulasyonSaat.fastForwardOneHour();
        return kontrolEt(araclar);
    }
    public boolean BildirimTesti(){
        boolean basarili = telegram.mesajGonder("Otopark sistemi test mesajı");
        log.push(new BildirimKaydi(SimulasyonSaat.now(), " - ", "TEST", basarili));
        return basarili;
    }
    public boolean yikamaBitti(String plaka) {
        boolean basarili = telegram.yikamaBittiBildir(plaka);
        log.push(new BildirimKaydi(SimulasyonSaat.now(), plaka, "YIKAMA_BITTI",basarili)) ;
        return basarili;
    }
    public BildirimLog getLog() {
        return log;
    }
}
