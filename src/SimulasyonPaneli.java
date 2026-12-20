
import java.time.format.DateTimeFormatter;


import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.VBox;




public class SimulasyonPaneli extends VBox {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private final SureKontrol kontrol;
    private final GeriAlma geriAlma;
    private final SureStack araclar;

    private final Label lblSaat = new Label();
    private final Label lblDurum = new Label("Hazır");
    private final ListView<String> logListesi = new ListView<>();
    private final ListView<String> ucretListesi = new ListView<>();
    private Runnable geriAlSonrasi = () -> {};
    public SimulasyonPaneli(SureKontrol kontrol, GeriAlma geriAlma, SureStack araclar) {
        this.kontrol = kontrol;
        this.geriAlma = geriAlma;
        this.araclar = araclar;

        setSpacing(12);
        setPadding(new Insets(15));
        setPrefWidth(380);
        setStyle("-fx-background-color: #0d1b3e; -fx-background-radius: 8;");

        Label baslik = new Label("Simülasyon Paneli");
        baslik.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");
        lblSaat.setStyle("-fx-text-fill: #81c784; -fx-font-size: 14px;");
        lblDurum.setStyle("-fx-text-fill: #b0bec5;");
        lblDurum.setWrapText(true);
        logListesi.setStyle("-fx-control-inner-background: #16264f;");
        ucretListesi.setStyle("-fx-control-inner-background: #16264f;");
        ucretListesi.setMinHeight(150);
        Label lblUcret = new Label("Otoparktaki araclar (guncel ucret)");
        lblUcret.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        Label lblLog = new Label("Bildirim gecmisi");
        lblLog.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        Button btnSaat = butonOlustur("+1 Saat İleri Sar", "#64b5f6");
        Button btnTest = butonOlustur("Bildirim Testi", "#ffb74d");
        Button btnGeriAl = butonOlustur("Geri Al", "#e57373");

        btnSaat.setOnAction(e -> saatIlerlet());
        btnTest.setOnAction(e -> bildirimTesti());
        btnGeriAl.setOnAction(e -> geriAl());


        getChildren().addAll(baslik, lblSaat, btnSaat, btnTest, btnGeriAl, lblDurum, lblUcret, ucretListesi, lblLog, logListesi);
        yenile();

    }
    private void saatIlerlet() {
        int sayi = kontrol.saatIlerletVeKontrolEt(araclar);
        lblDurum.setText("Saat ilerletildi. Ucret bildirimi giden arac: " + sayi);
        yenile();

    }

    private void bildirimTesti() {
        boolean basarili = kontrol.BildirimTesti();
        lblDurum.setText(basarili ? "Test mesajı gönderildi." : "Test mesajı gönderilemedi!");
        yenile();
    }
    private void geriAl() {
        Islem islem = geriAlma.geriAl();
        lblDurum.setText(islem == null ? "Geri alınacak işlem yok." : "Geri alındı: " + islem);
        geriAlSonrasi.run();
    }

    public void setGeriAlSonrasi(Runnable geriAlSonrasi){

        this.geriAlSonrasi = geriAlSonrasi;
    }
    public void yenile() {
        lblSaat.setText("Sistem saati: " + SimulasyonSaat.now().format(FORMAT));
        logListesi.getItems().clear();

        for (BildirimKaydi kayit : kontrol.getLog().tumKayitlar()){
            logListesi.getItems().add(kayit.toString());
        }
        ucretListesi.getItems().clear();
        for (ParkArac arac : araclar.tumAraclar()) {
            ucretListesi.getItems().add(arac.getPlaka() + "  |  " + arac.kalisYazisi(SimulasyonSaat.now()) + "  |  " + arac.ucret(SimulasyonSaat.now()) + " TL");
        }
    }

    private Button butonOlustur(String yazi, String renk) {
        Button buton = new Button(yazi);
        buton.setMaxWidth(Double.MAX_VALUE);
        buton.setStyle("-fx-background-color: " + renk + "; -fx-text-fill: black; -fx-font-weight: bold; -fx-padding: 8;");
        return buton;
    }
}











