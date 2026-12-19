import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class SimulasyonYoneticisi {
    private final OtoparkBagliListe liste;
    private final GeriAlma geriAlma;
    private final SureKontrol sureKontrol;
    private final SureStack sureler = new SureStack();
    private final SureStack araclar = new SureStack();
    private final SimulasyonPaneli panel;
    private static final int EN_AZ_SURE = 1;
    private static final int EN_FAZLA_SURE = 24;


    public SimulasyonYoneticisi(OtoparkBagliListe liste, Runnable ekraniYenile) {
        this.liste = liste;
        this.geriAlma = new GeriAlma(liste);
        this.sureKontrol = new SureKontrol(telegramOlustur(), new BildirimLog());
        this.panel = new SimulasyonPaneli(sureKontrol, geriAlma, araclar);
        this.panel.setGeriAlSonrasi(() -> {
            araclariGuncelle();
            ekraniYenile.run();
        });
    }
        public SimulasyonPaneli getPanel() {
            return panel;
        }
        public boolean sureGecerliMi(String sure) {
            if (sure == null) {
                return false;
            }
            try {
                int saat = Integer.parseInt(sure.trim()) ;
                return saat >= EN_AZ_SURE && saat <= EN_FAZLA_SURE;
            } catch (NumberFormatException e) {
                return false;
            }
        }
        public boolean aracEkle(String plaka, String parkYeriNo, String aracSahibi, String girisSaati, String sure) {
            if ( !sureGecerliMi(sure)) {
                return false;
            }
            boolean eklendi = geriAlma.aracEkle(plaka, parkYeriNo, aracSahibi, girisSaati);
            if (eklendi) {
                int dakika = Integer.parseInt(sure.trim()) * 60;
                sureler.push(new ParkArac(plaka, dakika));
                araclariGuncelle();
            }
            return eklendi;
        }
        public boolean aracSil(String plaka) {
            boolean silindi = geriAlma.aracSil(plaka);
            araclariGuncelle();
            return silindi;
        }
        public void yikamaBitti(String plaka) {
            sureKontrol.yikamaBitti(plaka);
            panel.yenile();
        }
        private void araclariGuncelle(){
            araclar.temizle();
            ParkDugum gezici = liste.bas;
            while (gezici != null) {
                ParkArac arac = sureler.bul(gezici.plaka);
                if (arac != null) {
                    araclar.push(arac);
                }
                gezici = gezici.sonraki;
            }
        }
        private Telegram telegramOlustur() {
            Properties ayar = new Properties();
            try (FileInputStream dosya = new FileInputStream("config.properties")){
                ayar.load(dosya);
            } catch (Exception e) {
                System.out.println("config.properties okunamadı: " + e.getMessage());
            }
            return new Telegram(
                    ayar.getProperty("telegram.token", ""),
                    ayar.getProperty("telegram.chatid", ""));
        }
    }
















