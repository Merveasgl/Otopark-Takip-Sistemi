import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class OtoparkArayuz extends Application {

    private static final String DOSYA_YOLU = "otopark.otk";
    private final OtoparkBagliListe otopark = new OtoparkBagliListe(10);
    private final Map<String, VBox> parkKutulari = new HashMap<>();
    private final Map<String, Label> parkDetayEtiketleri = new HashMap<>();

    private TextField plakaAlani;
    private TextField parkYeriAlani;
    private TextField sahipAlani;
    private TextField saatAlani;
    private Label durumEtiketi;
    private Label dolulukEtiketi;

    @Override
    public void start(Stage stage) {
        otopark.dosyadanYukle(DOSYA_YOLU);

        BorderPane anaPanel = new BorderPane();
        anaPanel.setStyle("-fx-background-color: #0f172a;");

        // Üst Başlık
        HBox ustBar = new HBox(15);
        ustBar.setPadding(new Insets(18, 24, 18, 24));
        ustBar.setAlignment(Pos.CENTER_LEFT);
        ustBar.setStyle("-fx-background-color: #1e293b; -fx-border-color: #334155; -fx-border-width: 0 0 1 0;");

        Label baslik = new Label("OTOPARK TAKİP SİSTEMİ");
        baslik.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: 20px; -fx-font-weight: bold;");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        dolulukEtiketi = new Label();
        dolulukEtiketi.setStyle("-fx-background-color: #334155; -fx-text-fill: #38bdf8; -fx-font-size: 14px; "
                + "-fx-font-weight: bold; -fx-padding: 6 14 6 14; -fx-background-radius: 8;");

        ustBar.getChildren().addAll(baslik, bosluk, dolulukEtiketi);
        anaPanel.setTop(ustBar);

        // Sol Form Paneli
        VBox solPanel = new VBox(12);
        solPanel.setPadding(new Insets(24));
        solPanel.setPrefWidth(290);
        solPanel.setStyle("-fx-background-color: #1e293b; -fx-border-color: #334155; -fx-border-width: 0 1 0 0;");

        Label formBaslik = new Label("Araç İşlemleri");
        formBaslik.setStyle("-fx-text-fill: #e2e8f0; -fx-font-size: 16px; -fx-font-weight: bold;");

        plakaAlani = kutuOlustur("Plaka (örn: 23 ABC 123)");
        parkYeriAlani = kutuOlustur("Park Yeri (örn: A-01)");
        sahipAlani = kutuOlustur("Araç Sahibi");
        saatAlani = kutuOlustur("Giriş Saati (örn: 14:30)");
        saatAlani.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));

        Button ekleButon = new Button("Araç Ekle");
        ekleButon.setMaxWidth(Double.MAX_VALUE);
        ekleButon.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-padding: 10; -fx-background-radius: 8; -fx-cursor: hand;");
        ekleButon.setOnAction(e -> aracEkleIslemi());

        Button silButon = new Button("Plaka ile Çıkış Yap");
        silButon.setMaxWidth(Double.MAX_VALUE);
        silButon.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold; "
                + "-fx-padding: 10; -fx-background-radius: 8; -fx-cursor: hand;");
        silButon.setOnAction(e -> aracSilIslemi());

        durumEtiketi = new Label("Hazır. Bir park kutusuna tıklayarak seçebilirsiniz.");
        durumEtiketi.setWrapText(true);
        durumEtiketi.setStyle("-fx-text-fill: #94a3b8; -fx-font-size: 12px; -fx-padding: 8 0 0 0;");

        solPanel.getChildren().addAll(
                formBaslik, plakaAlani, parkYeriAlani, sahipAlani, saatAlani,
                ekleButon, silButon, durumEtiketi
        );
        anaPanel.setLeft(solPanel);

        // Orta Park Izgarası (A-01 -> A-10)
        GridPane izgara = new GridPane();
        izgara.setHgap(16);
        izgara.setVgap(16);
        izgara.setPadding(new Insets(28));
        izgara.setAlignment(Pos.CENTER);

        for (int i = 0; i < 10; i++) {
            String kod = String.format("A-%02d", i + 1);
            VBox kutu = new VBox(8);
            kutu.setPrefSize(145, 130);
            kutu.setAlignment(Pos.CENTER);
            kutu.setPadding(new Insets(12));

            Label kodEtiketi = new Label(kod);
            kodEtiketi.setStyle("-fx-text-fill: #f8fafc; -fx-font-size: 16px; -fx-font-weight: bold;");

            Label detayEtiketi = new Label("BOŞ");
            detayEtiketi.setWrapText(true);
            detayEtiketi.setAlignment(Pos.CENTER);
            detayEtiketi.setStyle("-fx-text-fill: #86efac; -fx-font-size: 12px;");

            kutu.getChildren().addAll(kodEtiketi, detayEtiketi);

            kutu.setOnMouseClicked(e -> {
                ParkDugum arac = parkYerindekiAraciBul(kod);
                if (arac == null) {
                    parkYeriAlani.setText(kod);
                    durumGuncelle(kod + " seçildi. Bilgileri girip Araç Ekle'ye basın.", "#38bdf8");
                } else {
                    plakaAlani.setText(arac.plaka);
                    parkYeriAlani.setText(arac.parkYeriNo);
                    durumGuncelle(arac.plaka + " seçildi. Çıkış için 'Plaka ile Çıkış Yap' butonuna basın.", "#fbbf24");
                }
            });

            parkKutulari.put(kod, kutu);
            parkDetayEtiketleri.put(kod, detayEtiketi);
            izgara.add(kutu, i % 5, i / 5);
        }

        anaPanel.setCenter(izgara);
        izgarayiGuncelle();

        Scene scene = new Scene(anaPanel, 1100, 520);
        stage.setTitle("Otopark Takip Sistemi");
        stage.setScene(scene);
        stage.show();
    }

    private void aracEkleIslemi() {
        String plaka = plakaAlani.getText().trim().toUpperCase();
        String parkYeri = parkYeriAlani.getText().trim().toUpperCase();
        String sahip = sahipAlani.getText().trim();
        String saat = saatAlani.getText().trim();

        if (plaka.isEmpty() || parkYeri.isEmpty() || sahip.isEmpty() || saat.isEmpty()) {
            durumGuncelle("Lütfen tüm alanları doldurun.", "#f87171");
            return;
        }

        if (!parkKutulari.containsKey(parkYeri)) {
            durumGuncelle("Geçersiz park yeri! A-01 ile A-10 arasında olmalı.", "#f87171");
            return;
        }

        boolean eklendi = otopark.aracEkle(plaka, parkYeri, sahip, saat);
        if (eklendi) {
            otopark.dosyayaKaydet(DOSYA_YOLU);
            izgarayiGuncelle();
            formuTemizle();
            durumGuncelle(plaka + " (" + parkYeri + ") eklendi ve kaydedildi.", "#4ade80");
        } else {
            durumGuncelle("Eklenemedi: Plaka veya park yeri dolu olabilir.", "#f87171");
        }
    }

    private void aracSilIslemi() {
        String plaka = plakaAlani.getText().trim().toUpperCase();
        if (plaka.isEmpty()) {
            durumGuncelle("Çıkış yapılacak aracın plakasını girin veya kutusuna tıklayın.", "#f87171");
            return;
        }

        boolean silindi = otopark.aracSil(plaka);
        if (silindi) {
            otopark.dosyayaKaydet(DOSYA_YOLU);
            izgarayiGuncelle();
            formuTemizle();
            durumGuncelle(plaka + " otoparktan çıkış yaptı.", "#fbbf24");
        } else {
            durumGuncelle("Bu plaka otoparkta bulunamadı: " + plaka, "#f87171");
        }
    }

    private void izgarayiGuncelle() {
        // Önce tüm kutuları boş (yeşil kenarlı) yap
        for (String kod : parkKutulari.keySet()) {
            parkKutulari.get(kod).setStyle("-fx-background-color: #1e293b; -fx-border-color: #22c55e; "
                    + "-fx-border-width: 2; -fx-background-radius: 12; -fx-border-radius: 12; -fx-cursor: hand;");
            Label detay = parkDetayEtiketleri.get(kod);
            detay.setText("BOŞ");
            detay.setStyle("-fx-text-fill: #86efac; -fx-font-size: 12px; -fx-font-weight: bold;");
        }

        // Bağlı listedeki dolu araçları kırmızı olarak işaretle
        ParkDugum mevcut = otopark.getBas();
        while (mevcut != null) {
            String kod = mevcut.parkYeriNo.toUpperCase();
            if (parkKutulari.containsKey(kod)) {
                parkKutulari.get(kod).setStyle("-fx-background-color: #3f1d24; -fx-border-color: #ef4444; "
                        + "-fx-border-width: 2; -fx-background-radius: 12; -fx-border-radius: 12; -fx-cursor: hand;");
                Label detay = parkDetayEtiketleri.get(kod);
                detay.setText(mevcut.plaka + "\n" + mevcut.aracSahibi + "\n" + mevcut.girisSaati);
                detay.setStyle("-fx-text-fill: #fecaca; -fx-font-size: 12px;");
            }
            mevcut = mevcut.sonraki;
        }

        dolulukEtiketi.setText("Doluluk: " + otopark.getMevcutSayi() + " / " + otopark.getKapasite());
    }

    private ParkDugum parkYerindekiAraciBul(String parkYeri) {
        ParkDugum mevcut = otopark.getBas();
        while (mevcut != null) {
            if (mevcut.parkYeriNo.equalsIgnoreCase(parkYeri)) {
                return mevcut;
            }
            mevcut = mevcut.sonraki;
        }
        return null;
    }

    private TextField kutuOlustur(String ipucu) {
        TextField alan = new TextField();
        alan.setPromptText(ipucu);
        alan.setStyle("-fx-background-color: #0f172a; -fx-text-fill: #f8fafc; -fx-prompt-text-fill: #64748b; "
                + "-fx-border-color: #334155; -fx-border-radius: 8; -fx-background-radius: 8; -fx-padding: 9;");
        return alan;
    }

    private void formuTemizle() {
        plakaAlani.clear();
        parkYeriAlani.clear();
        sahipAlani.clear();
        saatAlani.setText(LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
    }

    private void durumGuncelle(String mesaj, String renk) {
        durumEtiketi.setText(mesaj);
        durumEtiketi.setStyle("-fx-text-fill: " + renk + "; -fx-font-size: 12px; -fx-padding: 8 0 0 0;");
    }

    public static void main(String[] args) {
        launch(args);
    }
}