import java.io.FileInputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Properties;

public class SimulasyonYoneticisi {
    private static final DateTimeFormatter GIRIS_FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    private final OtoparkBagliListe liste;
    private final GeriAlma geriAlma;
    private final SureKontrol sureKontrol;
    private final SureStack araclar = new SureStack();
    private final SimulasyonPaneli panel;

    public SimulasyonYoneticisi(OtoparkBagliListe liste, Runnable ekraniYenile) {
        this.liste = liste;
        this.geriAlma = new GeriAlma(liste);
        this.sureKontrol = new SureKontrol(telegramOlustur(), new BildirimLog());
        this.panel = new SimulasyonPaneli(sureKontrol, geriAlma, araclar);
        this.panel.setGeriAlSonrasi(() -> {
            araclariGuncelle();
            ekraniYenile.run();
        });
        araclariGuncelle();
    }
    public SimulasyonPaneli getPanel(){
        return panel;
    }
    public boolean aracEkle(String plaka, String parkYeriNo, String aracSahibi, String girisSaati){
        boolean eklendi = geriAlma.aracEkle(plaka, parkYeriNo, aracSahibi, girisSaati);
        araclariGuncelle();
        return eklendi;
    }
    public boolean aracSil(String plaka){
        boolean silindi = geriAlma.aracSil(plaka);
        araclariGuncelle();
        return silindi;
    }
    public void yikamaBitti(String plaka){
        sureKontrol.yikamaBitti(plaka);
        panel.yenile();
    }

    private void araclariGuncelle() {
        araclar.temizle();
        ParkDugum gezici = liste.bas;
        while ( gezici != null) {
            try {
                LocalDateTime giris = LocalDateTime.parse(gezici.girisSaati, GIRIS_FORMAT);
                araclar.push(new ParkArac(gezici.plaka, giris));
            } catch (DateTimeParseException e) {
                System.out.println("Giris saati okunamadi: " + gezici.plaka);
            }
            gezici = gezici.sonraki;
        }
        panel.yenile();
    }
    private Telegram telegramOlustur() {
        Properties ayar = new Properties();
        try (FileInputStream dosya = new FileInputStream("config.properties")) {
            ayar.load(dosya);
        } catch (Exception e) {
            System.out.println("config.properties okunamadi: " + e.getMessage());
        }
        return new Telegram(
                ayar.getProperty("telegram.token", ""),
                ayar.getProperty("telegram.chatid", ""));
    }
}










