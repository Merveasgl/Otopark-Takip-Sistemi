import java.time.LocalDateTime;


public class SureKontrol {
    private final Telegram telegram;
    private final BildirimLog log;

    public SureKontrol(Telegram telegram, BildirimLog log) {
        this.telegram = telegram;
        this.log = log;
    }


    public int kontrolEt(SureStack araclar) {
        LocalDateTime simdi = SimulasyonSaat.now();
        ParkArac[] liste = araclar.tumAraclar();
        if (liste.length == 0) {
            return 0;
        }

        String mesaj = "Otopark ucret durumu: ";
        for (ParkArac arac : liste) {
            mesaj += "\n" + arac.getPlaka() + ": " + arac.kalisYazisi(simdi ) + ", " + arac.ucret(simdi) + " TL";
        }
        boolean basarili = telegram.mesajGonder(mesaj);

        for (ParkArac arac : liste) {
            log.push(new BildirimKaydi(simdi, arac.getPlaka(), "UCRET " + arac.ucret(simdi) + " TL", basarili));
        }
        return basarili ? liste.length : 0;
    }



    public int saatIlerletVeKontrolEt(SureStack araclar) {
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
