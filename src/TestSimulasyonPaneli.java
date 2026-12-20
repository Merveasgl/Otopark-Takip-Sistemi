import java.io.FileInputStream;
import java.util.Properties;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;


public class TestSimulasyonPaneli extends  Application {
    @Override
    public void start(Stage stage) throws Exception{
        Properties ayar = new Properties();
        try (FileInputStream dosya = new FileInputStream("config.properties")) {
            ayar.load(dosya);
        }
        Telegram telegram = new Telegram(ayar.getProperty("telegram.token"), ayar.getProperty("telegram.chatid"));

        SureKontrol kontrol = new SureKontrol(telegram, new BildirimLog());
        GeriAlma geriAlma = new GeriAlma(new OtoparkBagliListe(10));
        SureStack araclar = new SureStack();

        geriAlma.aracEkle("44 ABC 123", "A-01", "Ayse", "11.00");
        araclar.push(new ParkArac("44 ABC 123", SimulasyonSaat.now()));
        geriAlma.aracEkle("34 XYZ 789", "A-02", "Ali", "12.00");
        araclar.push(new ParkArac("34 XYZ 789", SimulasyonSaat.now().minusMinutes(90)));

        stage.setTitle("Simülasyon Paneli");
        stage.setScene(new Scene(new SimulasyonPaneli(kontrol, geriAlma, araclar)));
        stage.show();
    }
    public static void main(String[] args) {
        launch(args);
    }
}
