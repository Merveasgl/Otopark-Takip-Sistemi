import java.util.HashMap;
import java.util.Map;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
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
    private OtoparkBagliListe otopark = new OtoparkBagliListe(10);
    private Map<String, Label> parkKutulari = new HashMap<>();
    private Label lblDoluluk = new Label("Doluluk: 0 / 10");
    private Label lblDurum = new Label("");

    // Selin'in oto yikama kuyrugu bilesenleri
    private OtoYikamaKuyruk yikamaKuyrugu = new OtoYikamaKuyruk();
    private ListView<String> yikamaListesi = new ListView<>();
    private Label lblYikamaDurum = new Label("Sirada arac yok.");

    private TextField txtPlaka;
    private TextField txtParkYeri;
    private TextField txtSahip;
    private TextField txtSaat;

    @Override
    public void start(Stage stage) {
        otopark.dosyadanYukle(DOSYA_YOLU);

        BorderPane anaPanel = new BorderPane();
        anaPanel.setPadding(new Insets(15));
        anaPanel.setStyle("-fx-background-color: #121212;");

        // Ust bar: Baslik ve doluluk sayaci
        Label baslik = new Label("Otopark Doluluk ve Arac Takip Sistemi");
        baslik.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 20px; -fx-font-weight: bold;");

        lblDoluluk.setStyle("-fx-text-fill: #81c784; -fx-font-size: 14px; -fx-font-weight: bold;");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        HBox ustBar = new HBox(10, baslik, bosluk, lblDoluluk);
        ustBar.setAlignment(Pos.CENTER_LEFT);
        ustBar.setPadding(new Insets(0, 5, 15, 5));
        anaPanel.setTop(ustBar);

        // Sol kisim: Arac giris / silme formu (Nida)
        VBox formPaneli = new VBox(10);
        formPaneli.setPadding(new Insets(15));
        formPaneli.setPrefWidth(250);
        formPaneli.setStyle("-fx-background-color: #1e1e1e; -fx-background-radius: 8;");

        Label formBaslik = new Label("Arac Islemleri");
        formBaslik.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 15px; -fx-font-weight: bold;");

        txtPlaka = kutuOlustur("Plaka (Orn: 44 AB 123)");
        txtParkYeri = kutuOlustur("Park Yeri (Orn: A-01)");
        txtSahip = kutuOlustur("Arac Sahibi");
        txtSaat = kutuOlustur("Giris Saati (Orn: 10:00)");

        Button btnEkle = new Button("Arac Ekle");
        btnEkle.setMaxWidth(Double.MAX_VALUE);
        btnEkle.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");

        Button btnSil = new Button("Arac Sil");
        btnSil.setMaxWidth(Double.MAX_VALUE);
        btnSil.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");

        lblDurum.setWrapText(true);
        lblDurum.setStyle("-fx-text-fill: #b0bec5; -fx-font-size: 12px;");

        btnEkle.setOnAction(e -> aracEkleIslemi());
        btnSil.setOnAction(e -> aracSilIslemi());

        formPaneli.getChildren().addAll(formBaslik, txtPlaka, txtParkYeri, txtSahip, txtSaat, btnEkle, btnSil, lblDurum);
        anaPanel.setLeft(formPaneli);

        // Orta kisim: Park yeri izgarasi (A-01 ... A-10)
        GridPane parkIzgarasi = new GridPane();
        parkIzgarasi.setHgap(12);
        parkIzgarasi.setVgap(12);
        parkIzgarasi.setAlignment(Pos.CENTER);
        parkIzgarasi.setPadding(new Insets(0, 15, 0, 15));

        int yerNo = 1;
        for (int satir = 0; satir < 2; satir++) {
            for (int sutun = 0; sutun < 5; sutun++) {
                String kod = String.format("A-%02d", yerNo++);
                Label kutu = new Label(kod + "\nBOS");
                kutu.setPrefSize(95, 78);
                kutu.setAlignment(Pos.CENTER);
                kutu.setOnMouseClicked(e -> parkYeriSec(kod));
                parkKutulari.put(kod, kutu);
                parkIzgarasi.add(kutu, sutun, satir);
            }
        }
        anaPanel.setCenter(parkIzgarasi);

        // Sag kisim: Oto yikama kuyrugu modulu (Selin)
        VBox yikamaPaneli = new VBox(10);
        yikamaPaneli.setPadding(new Insets(15));
        yikamaPaneli.setPrefWidth(270);
        yikamaPaneli.setStyle("-fx-background-color: #1e1e1e; -fx-background-radius: 8;");

        Label yikamaBaslik = new Label("Oto Yikama Sirasi (FIFO)");
        yikamaBaslik.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 15px; -fx-font-weight: bold;");

        TextField txtYikamaPlaka = kutuOlustur("Yikama Plakasi (Orn: 23 SY 101)");

        Button btnYikamaEkle = new Button("Siraya Ekle");
        btnYikamaEkle.setMaxWidth(Double.MAX_VALUE);
        btnYikamaEkle.setStyle("-fx-background-color: #1565c0; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");

        yikamaListesi.setPrefHeight(160);
        yikamaListesi.setStyle("-fx-control-inner-background: #2c2c2c; -fx-text-fill: white;");

        Button btnYikamaCikar = new Button("Siradaki Araci Yika");
        btnYikamaCikar.setMaxWidth(Double.MAX_VALUE);
        btnYikamaCikar.setStyle("-fx-background-color: #ef6c00; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");

        Button btnGecmis = new Button("Yikama Gecmisini Gor");
        btnGecmis.setMaxWidth(Double.MAX_VALUE);
        btnGecmis.setStyle("-fx-background-color: #424242; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 7;");

        lblYikamaDurum.setWrapText(true);
        lblYikamaDurum.setStyle("-fx-text-fill: #b0bec5; -fx-font-size: 12px;");

        btnYikamaEkle.setOnAction(e -> {
            String plaka = txtYikamaPlaka.getText().trim().toUpperCase();

            // 1. Bos plaka kontrolu
            if (plaka.isEmpty()) {
                lblYikamaDurum.setText("Lutfen plaka giriniz.");
                return;
            }

            // 2. Uzunluk ve karakter kontrolu (5-12 karakter, sadece harf/rakam/bosluk)
            if (plaka.length() < 5 || plaka.length() > 12 || !plaka.matches("[A-Z0-9 ]+")) {
                lblYikamaDurum.setText("Gecersiz plaka! (5-12 karakter, harf/rakam)");
                return;
            }

            // 3. Ayni plaka zaten sirada mi kontrolu
            if (yikamaKuyrugu.kuyruktaVarMi(plaka)) {
                lblYikamaDurum.setText(plaka + " zaten yikama sirasinda!");
                return;
            }

            yikamaKuyrugu.ekle(plaka);
            txtYikamaPlaka.clear();
            yikamaListesiniYenile();
            lblYikamaDurum.setText(plaka + " siraya eklendi. Toplam: " + yikamaKuyrugu.getElemanSayisi());
        });

        btnYikamaCikar.setOnAction(e -> {
            AracDugum ilk = yikamaKuyrugu.ilkArac();
            if (ilk == null) {
                lblYikamaDurum.setText("Yikanacak arac yok.");
                return;
            }
            long sure = yikamaKuyrugu.gecenSaniye(ilk);
            if (sure < 1) {
                sure = 1;
            }
            double ucret = yikamaKuyrugu.ucretHesapla(ilk, 25.0);
            AracDugum cikan = yikamaKuyrugu.cikar();
            yikamaKuyrugu.kayitYaz(cikan.plaka, sure, ucret);
            yikamaListesiniYenile();
            lblYikamaDurum.setText("Yikandi: " + cikan.plaka + " (" + sure + " sn - " + ucret + " TL)");
        });

        btnGecmis.setOnAction(e -> {
            Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
            bilgi.setTitle("Yikama Gecmisi");
            bilgi.setHeaderText("Kaydedilen Yikama Islemleri (.txt)");
            bilgi.setContentText(yikamaKuyrugu.gecmisiOku());
            bilgi.showAndWait();
        });

        yikamaPaneli.getChildren().addAll(
            yikamaBaslik, txtYikamaPlaka, btnYikamaEkle, yikamaListesi, btnYikamaCikar, btnGecmis, lblYikamaDurum
        );
        anaPanel.setRight(yikamaPaneli);

        izgarayiGuncelle();

        Scene sahne = new Scene(anaPanel, 1140, 520);
        stage.setTitle("Otopark Takip Sistemi");
        stage.setScene(sahne);
        stage.show();
    }

private void aracEkleIslemi() {
        // 0. Kapasite kontrolu (Otopark tamamen doluysa hic ugrasma)
        if (otopark.getAracSayisi() >= otopark.getKapasite()) {
            durumGoster("Otopark tamamen dolu (" + otopark.getKapasite() + "/" + otopark.getKapasite() + ")!", "#ef5350");
            return;
        }

        String plaka = txtPlaka.getText().trim();
        String parkYeri = txtParkYeri.getText().trim();
        String sahip = txtSahip.getText().trim();
        String saat = txtSaat.getText().trim();

        // 1. Bos alan kontrolu
        if (plaka.isEmpty() || parkYeri.isEmpty() || sahip.isEmpty() || saat.isEmpty()) {
            durumGoster("Lütfen tüm alanları doldurun.", "#ef5350");
            return;
        }

        // 2. Resmi TR Plaka kontrolu
        if (!gecerliPlakaMi(plaka)) {
            durumGoster("Geçersiz plaka! Büyük harf ve tek boşlukla yazın (Örn: 44 AB 123).", "#ef5350");
            return;
        }

        // 3. Park yeri kontrolu (Sadece buyuk harfle A-01 ... A-10)
        if (!parkKutulari.containsKey(parkYeri)) {
            durumGoster("Geçersiz park yeri! Büyük harfle A-01 ile A-10 arası girin.", "#ef5350");
            return;
        }

        // 4. Arac sahibi kontrolu (Gercek Ad Soyad)
        if (!gecerliIsimMi(sahip)) {
            durumGoster("Geçersiz ad soyad! Baş harfleri büyük gerçek Ad Soyad girin (Örn: Ali Yılmaz).", "#ef5350");
            return;
        }

        // 5. Giris saati kontrolu (00:00 - 23:59)
        if (!saat.matches("^([01]\\d|2[0-3]):[0-5]\\d$")) {
            durumGoster("Geçersiz saat! 00:00 - 23:59 arası SS:DD formatında girin (Örn: 10:00).", "#ef5350");
            return;
        }

        // 6. Ekleme ve mukerrerlik (ayni plaka / dolu yer) kontrolu
        boolean eklendi = otopark.aracEkle(plaka, parkYeri, sahip, saat);
        if (eklendi) {
            otopark.dosyayaKaydet(DOSYA_YOLU);
            izgarayiGuncelle();
            formuTemizle();
            durumGoster(plaka + " (" + parkYeri + ") eklendi.", "#81c784");
        } else {
            durumGoster("Eklenemedi: Bu plaka zaten otoparkta veya " + parkYeri + " dolu.", "#ef5350");
        }
    }

    private void aracSilIslemi() {
        if (otopark.getAracSayisi() == 0) {
            durumGoster("Otopark zaten boş, silinecek araç yok.", "#ef5350");
            return;
        }

        String plaka = txtPlaka.getText().trim();
        if (plaka.isEmpty()) {
            durumGoster("Silmek için plaka girin veya dolu kutuya tıklayın.", "#ef5350");
            return;
        }

        if (!gecerliPlakaMi(plaka)) {
            durumGoster("Geçersiz plaka formatı! Örn: 44 AB 123", "#ef5350");
            return;
        }

        boolean silindi = otopark.aracSil(plaka);
        if (silindi) {
            otopark.dosyayaKaydet(DOSYA_YOLU);
            izgarayiGuncelle();
            formuTemizle();
            durumGoster(plaka + " otoparktan silindi.", "#81c784");
        } else {
            durumGoster("Bu plaka otoparkta bulunamadı: " + plaka, "#ef5350");
        }
    }

    private boolean gecerliPlakaMi(String plaka) {
        // 01-81 il kodu + (1 harf 4 rakam | 2 harf 3-4 rakam | 3 harf 2-3 rakam)
        // Q, W, X ve Turkce harfler (C, G, I, O, S, U haric) yasak; kucuk harf ve birlesik yazim yasak
        if (!plaka.matches("^(0[1-9]|[1-7][0-9]|8[01]) ([A-PR-VYZ]{1} \\d{4}|[A-PR-VYZ]{2} \\d{3,4}|[A-PR-VYZ]{3} \\d{2,3})$")) {
            return false;
        }
        // Sondaki sayi kismi tamamen sifir olamaz (Orn: 44 AB 000, 44 A 0000)
        String[] parcalar = plaka.split(" ");
        if (parcalar[2].matches("^0+$")) {
            return false;
        }
        return true;
    }

    private boolean gecerliIsimMi(String isim) {
        // En az 2, en fazla 4 kelime; tek bosluk; her kelime buyuk harfle baslayip kucuk devam etmeli (2-20 harf)
        if (!isim.matches("^[A-ZÇĞİÖŞÜ][a-zçğıöşü]{1,19}( [A-ZÇĞİÖŞÜ][a-zçğıöşü]{1,19}){1,3}$")) {
            return false;
        }
        String[] kelimeler = isim.split(" ");
        for (String kelime : kelimeler) {
            // Her kelimede en az 1 sesli harf olmali (Dxhj, Dghxj yasak)
            if (!kelime.matches(".*[aeıioöuüAEIİOÖUÜ].*")) {
                return false;
            }
            // Yan yana 3 ayni harf yasak (Aaa, Kkk)
            if (kelime.matches(".*([a-zA-ZçÇğĞıİöÖşŞüÜ])\\1\\1.*")) {
                return false;
            }
            // Yan yana 4 veya daha fazla sessiz harf yasak (Asdfg, Dghxj, Qwerty)
            if (kelime.matches(".*[bcçdfgğhjklmnprsştvyzBCÇDFGĞHJKLMNPRSŞTVYZ]{4,}.*")) {
                return false;
            }
            // Yan yana 3 veya daha fazla sesli harf yasak (Aei, Ouu)
            if (kelime.matches(".*[aeıioöuüAEIİOÖUÜ]{3,}.*")) {
                return false;
            }
        }
        return true;
    }

    private boolean gecerliIsimMi(String isim) {
        // Sadece tek boslukla ayrilmis en az 2 kelime, her kelime buyuk harfle baslayip kucuk devam etmeli
        if (!isim.matches("^[A-ZÇĞİÖŞÜ][a-zçğıöşü]{1,19}( [A-ZÇĞİÖŞÜ][a-zçğıöşü]{1,19})+$")) {
            return false;
        }
        String[] kelimeler = isim.split(" ");
        for (String kelime : kelimeler) {
            // Her kelimede en az 1 sesli harf olmali (dxhj, dghxj gibi girisleri engeller)
            if (!kelime.matches(".*[aeıioöuüAEIİOÖUÜ].*")) {
                return false;
            }
            // Yan yana 3 ayni harf yasak (Aaa, Kkk)
            if (kelime.matches(".*([a-zA-ZçÇğĞıİöÖşŞüÜ])\\1\\1.*")) {
                return false;
            }
            // Yan yana 4 veya daha fazla sessiz harf yasak (Asdfg, Dghxj)
            if (kelime.matches(".*[bcçdfgğhjklmnprsştvyzBCÇDFGĞHJKLMNPRSŞTVYZ]{4,}.*")) {
                return false;
            }
        }
        return true;
    }


    private void aracSilIslemi() {
        String plaka = txtPlaka.getText().trim().toUpperCase();
        if (plaka.isEmpty()) {
            durumGoster("Silmek icin plaka girin veya dolu kutuya tiklayin.", "#ef5350");
            return;
        }

        boolean silindi = otopark.aracSil(plaka);
        if (silindi) {
            otopark.dosyayaKaydet(DOSYA_YOLU);
            izgarayiGuncelle();
            formuTemizle();
            durumGoster(plaka + " otoparktan silindi.", "#81c784");
        } else {
            durumGoster("Bu plaka otoparkta bulunamadi: " + plaka, "#ef5350");
        }
    }

    private void parkYeriSec(String kod) {
        txtParkYeri.setText(kod);
        ParkDugum mevcut = otopark.getBas();
        while (mevcut != null) {
            if (mevcut.parkYeriNo.equalsIgnoreCase(kod)) {
                txtPlaka.setText(mevcut.plaka);
                txtSahip.setText(mevcut.aracSahibi);
                txtSaat.setText(mevcut.girisSaati);
                durumGoster(kod + " secildi (" + mevcut.plaka + ").", "#b0bec5");
                return;
            }
            mevcut = mevcut.sonraki;
        }
        txtPlaka.clear();
        txtSahip.clear();
        txtSaat.clear();
        durumGoster(kod + " bos. Yeni arac girebilirsiniz.", "#81c784");
    }

    private void izgarayiGuncelle() {
        for (Map.Entry<String, Label> entry : parkKutulari.entrySet()) {
            Label kutu = entry.getValue();
            kutu.setText(entry.getKey() + "\nBOS");
            kutu.setStyle("-fx-background-color: #1e2d24; -fx-text-fill: #81c784; "
                    + "-fx-border-color: #2e7d32; -fx-border-radius: 6; -fx-background-radius: 6; "
                    + "-fx-font-weight: bold; -fx-cursor: hand;");
        }

        ParkDugum mevcut = otopark.getBas();
        while (mevcut != null) {
            Label kutu = parkKutulari.get(mevcut.parkYeriNo.toUpperCase());
            if (kutu != null) {
                kutu.setText(mevcut.parkYeriNo + "\n" + mevcut.plaka);
                kutu.setStyle("-fx-background-color: #3a1f1f; -fx-text-fill: #ef9a9a; "
                        + "-fx-border-color: #c62828; -fx-border-radius: 6; -fx-background-radius: 6; "
                        + "-fx-font-weight: bold; -fx-cursor: hand;");
            }
            mevcut = mevcut.sonraki;
        }

        lblDoluluk.setText("Doluluk: " + otopark.getAracSayisi() + " / " + otopark.getKapasite());
    }

    private void yikamaListesiniYenile() {
        yikamaListesi.getItems().clear();
        AracDugum aktif = yikamaKuyrugu.ilkArac();
        int sira = 1;
        while (aktif != null) {
            yikamaListesi.getItems().add(sira + ". " + aktif.plaka);
            aktif = aktif.sonraki;
            sira++;
        }
    }

    private void formuTemizle() {
        txtPlaka.clear();
        txtParkYeri.clear();
        txtSahip.clear();
        txtSaat.clear();
    }

    private void durumGoster(String mesaj, String renk) {
        lblDurum.setText(mesaj);
        lblDurum.setStyle("-fx-text-fill: " + renk + "; -fx-font-size: 12px;");
    }

    private TextField kutuOlustur(String ipucu) {
        TextField tf = new TextField();
        tf.setPromptText(ipucu);
        tf.setStyle("-fx-background-color: #2c2c2c; -fx-text-fill: white; -fx-prompt-text-fill: #888888; -fx-padding: 8;");
        return tf;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
