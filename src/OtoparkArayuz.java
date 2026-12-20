
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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
    private static final String GECMIS_DOSYA_YOLU = "islemGecmisi.txt";
    private OtoparkBagliListe otopark = new OtoparkBagliListe(10);
    private PlakaHashTablosu plakaHash = new PlakaHashTablosu();
    private SorgulamaServisi sorgulamaServisi =
            new SorgulamaServisi(otopark, plakaHash);
    // Tamamlanan park islemlerini tutar
    private ArrayList<ParkIslemKaydi> islemGecmisi = new ArrayList<>();
    // Toplam otopark gelirini tutar
    private long toplamGelir = 0;
    private Map<String, Label> parkKutulari = new HashMap<>();
    private Label lblDoluluk = new Label("Doluluk: 0 / 10");
    private Label lblGelir = new Label("Toplam Gelir: 0 TL");
    private Label lblAracSayisi = new Label("Aktif Araç: 0");   
    private Label lblDurum = new Label("");

    // Selin'in oto yikama kuyrugu bilesenleri
    private OtoYikamaKuyruk yikamaKuyrugu = new OtoYikamaKuyruk();
    private ListView<String> yikamaListesi = new ListView<>();
    private Label lblYikamaDurum = new Label("Sirada arac yok.");

    private TextField txtPlaka;
    private TextField txtParkYeri;
    private SimulasyonYoneticisi yonetici;
    private Stage simulasyonPenceresi;
    private TextField txtSahip;
    private TextField txtSaat;

    @Override
    public void start(Stage stage) {
        otopark.dosyadanYukle(DOSYA_YOLU);
        // Dosyadan yuklenen araclari hash tablosuna ekle
        ParkDugum mevcut = otopark.getBas();

        while (mevcut != null) {
            plakaHash.ekle(mevcut);
            mevcut = mevcut.sonraki;
        }

        BorderPane anaPanel = new BorderPane();
        anaPanel.setPadding(new Insets(15));
        anaPanel.setStyle("-fx-background-color: #121212;");

        // Ust bar: Baslik ve doluluk sayaci
        Label baslik = new Label("Otopark Doluluk ve Arac Takip Sistemi");
        baslik.setStyle("-fx-text-fill: #ffffff; -fx-font-size: 20px; -fx-font-weight: bold;");

        lblDoluluk.setStyle("-fx-text-fill: #81c784; -fx-font-size: 14px; -fx-font-weight: bold;");

        Region bosluk = new Region();
        HBox.setHgrow(bosluk, Priority.ALWAYS);

        HBox ustBar = new HBox(10, baslik, bosluk, lblDoluluk, lblAracSayisi, lblGelir);
        lblAracSayisi.setStyle("-fx-text-fill: #64b5f6; -fx-font-size: 13px; -fx-font-weight: bold;");
        lblGelir.setStyle("-fx-text-fill: #ffca28; -fx-font-size: 13px; -fx-font-weight: bold;");
        ustBar.setAlignment(Pos.CENTER_LEFT);
        ustBar.setPadding(new Insets(0, 5, 15, 5));
        anaPanel.setTop(ustBar);
        Button btnOtoparkGecmis = new Button("Otopark İşlem Geçmişi");
        btnOtoparkGecmis.setStyle("-fx-background-color: #3949ab; -fx-text-fill: white; -fx-font-weight: bold;");
        ustBar.getChildren().add(btnOtoparkGecmis);
        // Ortalama park suresi butonu
        Button btnOrtalamaSure = new Button("Ortalama Park Suresi");
        btnOrtalamaSure.setStyle(
            "-fx-background-color: #00897b; -fx-text-fill: white; -fx-font-weight: bold;"
        );
        ustBar.getChildren().add(btnOrtalamaSure);
        yonetici = new SimulasyonYoneticisi(otopark, () -> {
            otopark.dosyayaKaydet(DOSYA_YOLU);
            plakaHashYenile();
            izgarayiGuncelle();
        });
        Button btnSimulasyon = new Button("Simulasyon ve Bildirimler");
        btnSimulasyon.setStyle("-fx-background-color: #64b5f6; -fx-text-fill: black; -fx-font-weight: bold;");
        ustBar.getChildren().add(btnSimulasyon);
        btnSimulasyon.setOnAction(e -> simulasyonPaneliniAc(stage));

        btnOrtalamaSure.setOnAction(e -> {
            if (islemGecmisi.isEmpty()) {
                new Alert(Alert.AlertType.INFORMATION,
                    "Henuz tamamlanmis park islemi yok.").showAndWait();
                return;
            }

            long toplamDakika = 0;

            for (ParkIslemKaydi kayit : islemGecmisi) {
                toplamDakika += kayit.getKalisDakikasi();
            }

            long ortalama = toplamDakika / islemGecmisi.size();
            long saat = ortalama / 60;
            long dakika = ortalama % 60;

            Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
            bilgi.setTitle("Ortalama Park Suresi");
            bilgi.setHeaderText("Tamamlanan Islemlerin Ortalamasi");
            bilgi.setContentText(
                "Ortalama park suresi: " + saat + " saat " + dakika + " dakika"
            );
            bilgi.showAndWait();
        });

        btnOtoparkGecmis.setOnAction(e -> {
            StringBuilder metin = new StringBuilder();

            // Islem gecmisini kopyala
            ArrayList<ParkIslemKaydi> siraliGecmis =
                new ArrayList<>(islemGecmisi);

            // Ucrete gore buyukten kucuge sirala
            siraliGecmis.sort((a, b) ->
                Long.compare(b.getUcret(), a.getUcret())
            );

            for (ParkIslemKaydi kayit : siraliGecmis) {
                metin.append("Plaka: ").append(kayit.getPlaka())
                    .append("\nPark Yeri: ").append(kayit.getParkYeriNo())
                    .append("\nGiriş: ").append(kayit.getGirisZamani())
                    .append("\nÇıkış: ").append(kayit.getCikisZamani())
                    .append("\nÜcret: ").append(kayit.getUcret()).append(" TL")
                    .append("\n----------------------\n");
            }

            if (siraliGecmis.isEmpty()) {
                metin.append("Henüz tamamlanmış otopark işlemi yok.");
            }

            Alert uyari = new Alert(Alert.AlertType.INFORMATION);
            uyari.setTitle("Otopark İşlem Geçmişi");
            uyari.setHeaderText("Ücrete Göre Sıralanmış İşlemler");
            uyari.setContentText(metin.toString());
            uyari.getDialogPane().setMinWidth(450);
            uyari.showAndWait();
        });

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
        txtSaat = kutuOlustur("Giris Saati (Otomatik)");
        txtSaat.setEditable(false);

        Button btnEkle = new Button("Arac Ekle");
        btnEkle.setMaxWidth(Double.MAX_VALUE);
        btnEkle.setStyle("-fx-background-color: #2e7d32; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");

        Button btnSil = new Button("Arac Sil");
        // Plaka sorgulama butonu
        Button btnPlakaAra = new Button("Plakaya Gore Ara");
        btnPlakaAra.setMaxWidth(Double.MAX_VALUE);
        btnPlakaAra.setStyle("-fx-background-color: #3949ab; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");
        
        // Aktif araclari listeleme butonu
        Button btnAktifListele = new Button("Aktif Araclari Listele");
        btnAktifListele.setMaxWidth(Double.MAX_VALUE);
        btnAktifListele.setStyle("-fx-background-color: #00897b; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding:8;");

        // Tarih araligina gore sorgulama butonu
        Button btnTarihAra = new Button("Tarihe Gore Islem Ara");
        btnTarihAra.setMaxWidth(Double.MAX_VALUE);
        btnTarihAra.setStyle("-fx-background-color: #6a1b9a; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");
        
        // Park yeri sorgulama butonu
        Button btnParkYeriAra = new Button("Park Yerine Gore Ara");
        btnParkYeriAra.setMaxWidth(Double.MAX_VALUE);
        btnParkYeriAra.setStyle("-fx-background-color: #3949ab; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");
        btnSil.setMaxWidth(Double.MAX_VALUE);
        btnSil.setStyle("-fx-background-color: #c62828; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8;");

        lblDurum.setWrapText(true);
        lblDurum.setStyle("-fx-text-fill: #b0bec5; -fx-font-size: 12px;");

        btnEkle.setOnAction(e -> aracEkleIslemi());
        btnSil.setOnAction(e -> aracSilIslemi());
        // Plakaya gore arac sorgulama
        btnPlakaAra.setOnAction(e -> {
            String plaka = txtPlaka.getText().trim().toUpperCase();

            if (plaka.isEmpty()) {
                durumGoster("Lutfen sorgulanacak plakayi girin.", "#ef5350");
                return;
            }

            ParkDugum arac = sorgulamaServisi.plakaAra(plaka);

            if (arac != null) {
                Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
                bilgi.setTitle("Plaka Sorgulama");
                bilgi.setHeaderText("Arac Bulundu");
                bilgi.setContentText(
                    "Plaka: " + arac.plaka +
                    "\nPark Yeri: " + arac.parkYeriNo +
                    "\nArac Sahibi: " + arac.aracSahibi +
                    "\nGiris Saati: " + arac.girisSaati
                );
                bilgi.showAndWait();
            } else {
                durumGoster("Bu plaka otoparkta bulunamadi.", "#ef5350");
            }
        });

        // Park yerine gore arac sorgulama
        btnParkYeriAra.setOnAction(e -> {
            String yer = txtParkYeri.getText().trim().toUpperCase();

            if (yer.isEmpty()) {
                durumGoster("Lutfen park yeri girin.", "#ef5350");
                return;
            }

            ParkDugum arac = sorgulamaServisi.parkYeriAra(yer);

            if (arac != null) {
                Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
                bilgi.setTitle("Park Yeri Sorgulama");
                bilgi.setHeaderText("Arac Bulundu");
                bilgi.setContentText(
                    "Park Yeri: " + arac.parkYeriNo +
                    "\nPlaka: " + arac.plaka +
                    "\nArac Sahibi: " + arac.aracSahibi +
                    "\nGiris Saati: " + arac.girisSaati
                );
                bilgi.showAndWait();
            } else {
                durumGoster("Bu park yerinde arac bulunamadi.", "#ef5350");
            }
        });

        // Aktif araclari listeleme
        btnAktifListele.setOnAction(e -> {
            ArrayList<ParkDugum> siraliAraclar = new ArrayList<>();

            ParkDugum gezici = otopark.getBas();

            while (gezici != null) {
                siraliAraclar.add(gezici);
                gezici = gezici.sonraki;
            }

            DateTimeFormatter format =
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

            siraliAraclar.sort((a, b) ->
                LocalDateTime.parse(a.girisSaati, format)
                .compareTo(LocalDateTime.parse(b.girisSaati, format))
            );

            StringBuilder metin = new StringBuilder();

            for (ParkDugum arac : siraliAraclar) {
                metin.append("Plaka: ").append(arac.plaka)
                    .append("\nPark Yeri: ").append(arac.parkYeriNo)
                    .append("\nArac Sahibi: ").append(arac.aracSahibi)
                    .append("\nGiris Saati: ").append(arac.girisSaati)
                    .append("\n-------------------------\n");
            }

            if (siraliAraclar.isEmpty()) {
                metin.append("Otoparkta aktif arac bulunmuyor.");
            }

            Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
            bilgi.setTitle("Aktif Araclar");
            bilgi.setHeaderText("Giris Saatine Gore Sirali Araclar");
            bilgi.setContentText(metin.toString());
            bilgi.getDialogPane().setMinWidth(400);
            bilgi.showAndWait();
        });
        btnTarihAra.setOnAction(e -> {
            javafx.scene.control.TextInputDialog baslangicDialog =
                new javafx.scene.control.TextInputDialog();
            baslangicDialog.setTitle("Tarih Sorgulama");
            baslangicDialog.setHeaderText("Baslangic tarihini girin");
            baslangicDialog.setContentText("Tarih (gg.AA.yyyy):");

            java.util.Optional<String> baslangic =
                baslangicDialog.showAndWait();
            if (!baslangic.isPresent()) return;

            javafx.scene.control.TextInputDialog bitisDialog =
                new javafx.scene.control.TextInputDialog();
            bitisDialog.setTitle("Tarih Sorgulama");
            bitisDialog.setHeaderText("Bitis tarihini girin");
            bitisDialog.setContentText("Tarih (gg.AA.yyyy):");

            java.util.Optional<String> bitis = bitisDialog.showAndWait();
            if (!bitis.isPresent()) return;

            try {
                DateTimeFormatter format =
                    DateTimeFormatter.ofPattern("dd.MM.yyyy");

                java.time.LocalDate ilkTarih =
                    java.time.LocalDate.parse(baslangic.get(), format);
                java.time.LocalDate sonTarih =
                    java.time.LocalDate.parse(bitis.get(), format);

                if (sonTarih.isBefore(ilkTarih)) {
                    new Alert(Alert.AlertType.WARNING,
                        "Bitis tarihi baslangic tarihinden once olamaz.")
                        .showAndWait();
                    return;
                }

                StringBuilder metin = new StringBuilder();
                int sayac = 0;

                for (ParkIslemKaydi kayit : islemGecmisi) {
                    java.time.LocalDate cikis =
                        kayit.getCikisZamani().toLocalDate();

                    if (!cikis.isBefore(ilkTarih) &&
                        !cikis.isAfter(sonTarih)) {

                        metin.append("Plaka: ").append(kayit.getPlaka())
                            .append("\nPark Yeri: ").append(kayit.getParkYeriNo())
                            .append("\nGiris: ").append(kayit.getGirisZamani())
                            .append("\nCikis: ").append(kayit.getCikisZamani())
                            .append("\nUcret: ").append(kayit.getUcret())
                            .append(" TL\n----------------------\n");

                        sayac++;
                    }
                }

                if (sayac == 0) {
                    metin.append("Bu tarih araliginda islem bulunamadi.");
                }

                Alert bilgi = new Alert(Alert.AlertType.INFORMATION);
                bilgi.setTitle("Tarih Araligina Gore Islemler");
                bilgi.setHeaderText("Bulunan Islem Sayisi: " + sayac);
                bilgi.setContentText(metin.toString());
                bilgi.getDialogPane().setMinWidth(450);
                bilgi.showAndWait();

            } catch (java.time.format.DateTimeParseException ex) {
                new Alert(Alert.AlertType.ERROR,
                    "Tarih formati hatali! Ornek: 20.12.2026")
                    .showAndWait();
            }
        });
        formPaneli.getChildren().addAll(
            formBaslik, txtPlaka, txtParkYeri, txtSahip, txtSaat,
            btnEkle, btnSil, btnPlakaAra, btnParkYeriAra, btnAktifListele, btnTarihAra, lblDurum
        );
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
            String plaka = txtYikamaPlaka.getText().trim();

            // 1. Bos plaka kontrolu
            if (plaka.isEmpty()) {
                lblYikamaDurum.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 12px;");
                lblYikamaDurum.setText("Lütfen plaka giriniz.");
                return;
            }

            // 2. Resmi TR Plaka kontrolu (buyuk harf, tek bosluk, 1-3 harf + 2-4 rakam)
            if (!gecerliPlakaMi(plaka)) {
                lblYikamaDurum.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 12px;");
                lblYikamaDurum.setText("Geçersiz plaka! Büyük harf ve tek boşlukla yazın (Örn: 23 SY 101 veya 23 ABC 1234).");
                return;
            }

            // 3. Ayni plaka zaten sirada mi kontrolu
            if (yikamaKuyrugu.kuyruktaVarMi(plaka)) {
                lblYikamaDurum.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 12px;");
                lblYikamaDurum.setText(plaka + " zaten yıkama sırasında!");
                return;
            }

            yikamaKuyrugu.ekle(plaka);
            txtYikamaPlaka.clear();
            yikamaListesiniYenile();
            lblYikamaDurum.setStyle("-fx-text-fill: #81c784; -fx-font-size: 12px;");
            lblYikamaDurum.setText(plaka + " sıraya eklendi. Toplam: " + yikamaKuyrugu.getElemanSayisi());
        });

        btnYikamaCikar.setOnAction(e -> {
            AracDugum ilk = yikamaKuyrugu.ilkArac();
            if (ilk == null) {
                lblYikamaDurum.setStyle("-fx-text-fill: #ef5350; -fx-font-size: 12px;");
                lblYikamaDurum.setText("Yıkanacak araç yok.");
                return;
            }
            long sure = yikamaKuyrugu.gecenSaniye(ilk);
            if (sure < 1) {
                sure = 1;
            }
            double ucret = yikamaKuyrugu.ucretHesapla(ilk, 2.0);
            AracDugum cikan = yikamaKuyrugu.cikar();
            yikamaKuyrugu.kayitYaz(cikan.plaka, sure, ucret);
            yonetici.yikamaBitti(cikan.plaka);
            yikamaListesiniYenile();
            lblYikamaDurum.setStyle("-fx-text-fill: #81c784; -fx-font-size: 12px;");
            lblYikamaDurum.setText("Yıkandı: " + cikan.plaka + " (" + sure + " sn - " + ucret + " TL)");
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

        gecmisiDosyadanYukle();
        izgarayiGuncelle();

        Scene sahne = new Scene(anaPanel, 1140, 640);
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
        String saat = SimulasyonSaat.now().format(
            java.time.format.DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
        );
        txtSaat.setText(saat);

        // 1. Bos alan kontrolu
        if (plaka.isEmpty() || parkYeri.isEmpty() || sahip.isEmpty() || saat.isEmpty()) {
            durumGoster("Lütfen tüm alanları doldurun.", "#ef5350");
            return;
        }

        // 2. Resmi TR Plaka kontrolu
        if (!gecerliPlakaMi(plaka)) {
            durumGoster("Geçersiz plaka! Büyük harf ve tek boşlukla yazın (Örn: 44 AB 123 veya 44 ABC 1234).", "#ef5350");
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

        // 6. Ekleme ve mukerrerlik (ayni plaka / dolu yer) kontrolu
        boolean eklendi = yonetici.aracEkle(plaka, parkYeri, sahip, saat);
        if (eklendi) {
            ParkDugum eklenenArac = otopark.aracAra(plaka);
            plakaHash.ekle(eklenenArac);

            otopark.dosyayaKaydet(DOSYA_YOLU);
            izgarayiGuncelle();
            formuTemizle();
            durumGoster(plaka + " (" + parkYeri + ") eklendi.", "#81c784");
        } else {
            durumGoster("Eklenemedi: Bu plaka zaten otoparkta veya " + parkYeri + " dolu.", "#ef5350");
        }
    }

    private void aracSilIslemi() {
        String plaka = txtPlaka.getText().trim().toUpperCase();

        if (plaka.isEmpty()) {
            durumGoster("Silmek için plaka girin.", "#ef5350");
            return;
        }

        ParkDugum arac = otopark.aracAra(plaka);

        if (arac == null) {
            durumGoster("Bu plaka otoparkta bulunamadı: " + plaka, "#ef5350");
            return;
        }

        try {
            DateTimeFormatter format =
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

            LocalDateTime girisZamani =
                LocalDateTime.parse(arac.girisSaati, format);

            LocalDateTime cikisZamani = SimulasyonSaat.now();

            ParkIslemKaydi kayit = new ParkIslemKaydi(
                arac.plaka,
                arac.parkYeriNo,
                arac.aracSahibi,
                girisZamani,
                cikisZamani
            );

            boolean silindi = yonetici.aracSil(plaka);

            if (silindi) {
                plakaHash.sil(plaka);
                islemGecmisi.add(kayit);
                toplamGelir += kayit.getUcret();

                gecmisiDosyayaKaydet();
                otopark.dosyayaKaydet(DOSYA_YOLU);
                izgarayiGuncelle();
                formuTemizle();

                durumGoster(
                    plaka + " çıkış yaptı. Otopark ücreti: "
                    + kayit.getUcret() + " TL",
                    "#81c784"
                );
            } else {
                durumGoster("Araç silinemedi: " + plaka, "#ef5350");
            }

        } catch (java.time.format.DateTimeParseException e) {
            durumGoster("Giriş saati formatı hatalı!", "#ef5350");
        }
    }

    private boolean gecerliPlakaMi(String plaka) {
        // 01-81 il kodu + tek bosluk + (1 harf 4 rakam | 2 harf 3-4 rakam | 3 harf 2-4 rakam)
        if (!plaka.matches("^(0[1-9]|[1-7][0-9]|8[01]) ([A-PR-VYZ]{1} \\d{4}|[A-PR-VYZ]{2} \\d{3,4}|[A-PR-VYZ]{3} \\d{2,4})$")) {
            return false;
        }
        // Sondaki sayi kismi tamamen sifir olamaz (Orn: 44 AB 000, 44 A 0000)
        String[] parcalar = plaka.split(" ");
        if (parcalar.length == 3 && parcalar[2].matches("^0+$")) {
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

    private void simulasyonPaneliniAc(Stage anaPencere) {
        if ( simulasyonPenceresi == null) {
            simulasyonPenceresi = new Stage();
            simulasyonPenceresi.setTitle("Simulasyon ve Bildirimler");
            simulasyonPenceresi.initOwner(anaPencere);
            simulasyonPenceresi.setScene(new Scene(yonetici.getPanel(), 470, 640));
        }
            yonetici.getPanel().yenile();
            simulasyonPenceresi.show();
            simulasyonPenceresi.toFront();
        }
        private void plakaHashYenile(){

        plakaHash = new PlakaHashTablosu();
        ParkDugum mevcut = otopark.getBas();
        while (mevcut != null) {
            plakaHash.ekle(mevcut);
            mevcut = mevcut.sonraki;
        }
        sorgulamaServisi = new SorgulamaServisi(otopark, plakaHash);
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
        lblAracSayisi.setText("Aktif Araç: " + otopark.getAracSayisi());
        lblGelir.setText("Toplam Gelir: " + toplamGelir + " TL");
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

    private void gecmisiDosyayaKaydet() {
        try (java.io.PrintWriter yazici =
                new java.io.PrintWriter(GECMIS_DOSYA_YOLU)) {

            for (ParkIslemKaydi kayit : islemGecmisi) {
                yazici.println(
                    kayit.getPlaka() + ";" +
                    kayit.getParkYeriNo() + ";" +
                    kayit.getAracSahibi() + ";" +
                    kayit.getGirisZamani() + ";" +
                    kayit.getCikisZamani() + ";" +
                    kayit.getKalisDakikasi() + ";" +
                    kayit.getUcret()
                );
            }

        } catch (Exception e) {
            System.out.println("Gecmis kaydedilemedi: " + e.getMessage());
        }
    }

    private void gecmisiDosyadanYukle() {
        java.io.File dosya = new java.io.File(GECMIS_DOSYA_YOLU);

        if (!dosya.exists()) {
            return;
        }

        try (java.util.Scanner okuyucu = new java.util.Scanner(dosya)) {
            while (okuyucu.hasNextLine()) {
                String[] parcalar = okuyucu.nextLine().split(";");

                if (parcalar.length != 7) {
                    continue;
                }

                ParkIslemKaydi kayit = new ParkIslemKaydi(
                    parcalar[0],
                    parcalar[1],
                    parcalar[2],
                    java.time.LocalDateTime.parse(parcalar[3]),
                    java.time.LocalDateTime.parse(parcalar[4])
                );

                islemGecmisi.add(kayit);
                toplamGelir += kayit.getUcret();
            }
        } catch (Exception e) {
            System.out.println("Gecmis okunamadi: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
