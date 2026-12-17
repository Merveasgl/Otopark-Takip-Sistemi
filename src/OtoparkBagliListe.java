import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class OtoparkBagliListe {
    public ParkDugum bas;
    public ParkDugum son;
    public int kapasite;
    public int aracSayisi;

    public OtoparkBagliListe(int kapasite) {
        this.bas = null;
        this.son = null;
        this.kapasite = kapasite;
        this.aracSayisi = 0;
    }

    public boolean plakaVarMi(String plaka) {
        ParkDugum mevcut = bas;
        while (mevcut != null) {
            if (mevcut.plaka.equalsIgnoreCase(plaka)) {
                return true;
            }
            mevcut = mevcut.sonraki;
        }
        return false;
    }

    public boolean aracEkle(String plaka, String parkYeriNo, String aracSahibi, String girisSaati) {
        if (aracSayisi >= kapasite) {
            System.out.println("Otopark dolu! Yeni arac eklenemez.");
            return false;
        }

        if (plakaVarMi(plaka)) {
            System.out.println("Bu plaka zaten otoparkta: " + plaka);
            return false;
        }

        ParkDugum mevcut = bas;
        while (mevcut != null) {
            if (mevcut.parkYeriNo.equalsIgnoreCase(parkYeriNo)) {
                System.out.println("Bu park yeri dolu: " + parkYeriNo);
                return false;
            }
            mevcut = mevcut.sonraki;
        }

        ParkDugum yeniDugum = new ParkDugum(plaka, parkYeriNo, aracSahibi, girisSaati);

        if (bas == null) {
            bas = yeniDugum;
            son = yeniDugum;
        } else {
            son.sonraki = yeniDugum;
            yeniDugum.onceki = son;
            son = yeniDugum;
        }

        aracSayisi++;
        System.out.println("Arac eklendi: " + plaka + " -> " + parkYeriNo);
        return true;
    }

    public boolean aracSil(String plaka) {
        if (bas == null) {
            System.out.println("Otopark zaten bos.");
            return false;
        }

        ParkDugum mevcut = bas;
        while (mevcut != null && !mevcut.plaka.equalsIgnoreCase(plaka)) {
            mevcut = mevcut.sonraki;
        }

        if (mevcut == null) {
            System.out.println("Arac bulunamadi: " + plaka);
            return false;
        }

        if (mevcut == bas && mevcut == son) {
            bas = null;
            son = null;
        } else if (mevcut == bas) {
            bas = bas.sonraki;
            bas.onceki = null;
        } else if (mevcut == son) {
            son = son.onceki;
            son.sonraki = null;
        } else {
            mevcut.onceki.sonraki = mevcut.sonraki;
            mevcut.sonraki.onceki = mevcut.onceki;
        }

        aracSayisi--;
        System.out.println("Arac cikis yapti: " + plaka);
        return true;
    }

    public ParkDugum aracAra(String plaka) {
        ParkDugum mevcut = bas;
        while (mevcut != null) {
            if (mevcut.plaka.equalsIgnoreCase(plaka)) {
                return mevcut;
            }
            mevcut = mevcut.sonraki;
        }
        return null;
    }

    public void listeyiYazdir() {
        if (bas == null) {
            System.out.println("Otoparkta arac yok.");
            return;
        }

        ParkDugum mevcut = bas;
        while (mevcut != null) {
            System.out.println("[" + mevcut.parkYeriNo + "] " + mevcut.plaka + " - " + mevcut.aracSahibi + " (" + mevcut.girisSaati + ")");
            mevcut = mevcut.sonraki;
        }
    }

    public void listele() {
        listeyiYazdir();
    }

    public void dosyayaKaydet(String dosyaYolu) {
        try (BufferedWriter yazici = new BufferedWriter(new FileWriter(dosyaYolu))) {
            ParkDugum mevcut = bas;
            while (mevcut != null) {
                yazici.write(mevcut.plaka + ";" + mevcut.parkYeriNo + ";" + mevcut.aracSahibi + ";" + mevcut.girisSaati);
                yazici.newLine();
                mevcut = mevcut.sonraki;
            }
        } catch (IOException e) {
            System.out.println("Dosya kaydetme hatasi: " + e.getMessage());
        }
    }

    public void dosyadanYukle(String dosyaYolu) {
        File dosya = new File(dosyaYolu);
        if (!dosya.exists()) {
            return;
        }

        try (BufferedReader okuyucu = new BufferedReader(new FileReader(dosya))) {
            String satir;
            while ((satir = okuyucu.readLine()) != null) {
                if (satir.trim().isEmpty()) {
                    continue;
                }
                String[] parcalar = satir.split(";");
                if (parcalar.length == 4) {
                    aracEkle(parcalar[0], parcalar[1], parcalar[2], parcalar[3]);
                }
            }
        } catch (IOException e) {
            System.out.println("Dosya okuma hatasi: " + e.getMessage());
        }
    }

    public ParkDugum getBas() {
        return bas;
    }

    public int getAracSayisi() {
        return aracSayisi;
    }

    public int getMevcutSayi() {
        return aracSayisi;
    }

    public int getKapasite() {
        return kapasite;
    }
}