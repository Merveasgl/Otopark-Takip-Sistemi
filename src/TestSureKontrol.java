import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.io.FileInputStream;
import java.util.Properties;

public class TestSureKontrol {
    public static void main(String[] args){
        Properties ayar = new Properties();
        try (FileInputStream dosya = new FileInputStream("config.properties")){
            ayar.load(dosya);
        } catch (Exception e) {
            System.out.println("config.properties okunamadı:" + e.getMessage());
            return;
        }

        Telegram telegram = new Telegram(ayar.getProperty("telegram.token"), ayar.getProperty("telegram.chatid") );
        BildirimLog log = new BildirimLog();
        SureKontrol kontrol = new SureKontrol(telegram, log);

        List<ParkArac> araclar = new ArrayList<>();
        araclar.add(new ParkArac("44 ABC 123", 30));
        araclar.add(new ParkArac("34 XYZ 789", 90));
        araclar.add(new ParkArac("06 DEF 567", 180));

        System.out.println("Başlangıç: " + SimulasyonSaat.now());
        System.out.println("Gönderilen: " + kontrol.kontrolEt(araclar));

        System.out.println("\n--- Saat 1 saat ileri alınıyor ---");
        System.out.println("Gönderilen: " + kontrol.saatIlerletVeKontrolEt(araclar));
        System.out.println("Şu an: " + SimulasyonSaat.now());

        System.out.println("\nTekrar kontrol (aynı saat)");
        System.out.println("Gönderilen: " + kontrol.kontrolEt(araclar));

        System.out.println("\n----- BİLDİRİM LOGU (" + log.size() + "kayıt) -----");
        kontrol.yikamaBitti("44 ABC 123");
        log.yazdir();

        System.out.println("\nEn son bildirim (peek)" + log.peek());

        SimulasyonSaat.reset();
    }

}
