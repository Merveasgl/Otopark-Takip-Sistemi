import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

public class OtoYikamaKuyruk {
    private AracDugum bas;   // ilk yikanacak arac
    private AracDugum son;   // siradaki son arac
    private int elemanSayisi;

    public OtoYikamaKuyruk() {    // Kuyruk ilk olustugunda ici bostur
        this.bas = null;
        this.son = null;
        this.elemanSayisi = 0;
    }

    public boolean bosMu() {    // Sirada arac var mi yok mu kontrolu
        return bas == null;
    }

    public void ekle(String plaka) {     // Siranin sonuna yeni arac ekleme
        AracDugum yeniArac = new AracDugum(plaka);
        if (bosMu()) {
            bas = yeniArac;
            son = yeniArac;
        } else {
            son.sonraki = yeniArac;
            son = yeniArac;
        }
        elemanSayisi++;
        sesCal("bildirim.wav");
    }

    public AracDugum cikar() {     // Siranin basindaki araci yikamaya alip siradan cikarma
        if (bosMu()) {
            System.out.println("Kuyruk bos, yikanacak arac yok.");
            return null;
        }
        AracDugum cikanArac = bas;
        bas = bas.sonraki;
        if (bas == null) {
            son = null;
        }
        elemanSayisi--;
        sesCal("bildirim.wav");
        return cikanArac;
    }

    public AracDugum ilkArac() {
        return bas;
    }

    public int getElemanSayisi() {
        return elemanSayisi;
    }

    // Kuyrukta ayni plaka zaten bekliyor mu kontrolu
    public boolean kuyruktaVarMi(String plaka) {
        AracDugum gecici = bas;
        while (gecici != null) {
            if (gecici.plaka.equalsIgnoreCase(plaka)) {
                return true;
            }
            gecici = gecici.sonraki;
        }
        return false;
    }

    public long gecenSaniye(AracDugum arac) {
        if (arac == null) {
            return 0;
        }
        long simdi = System.currentTimeMillis();
        return (simdi - arac.girisZamani) / 1000;
    }

    public double ucretHesapla(AracDugum arac, double saniyeUcreti) {
        if (arac == null) {
            return 0.0;
        }
        long saniye = gecenSaniye(arac);
        if (saniye < 1) {
            saniye = 1; // en az 1 birim ucret
        }
        return saniye * saniyeUcreti;
    }

    // Yikama tamamlandiginda bilgileri txt dosyasina kaydeder
    public void kayitYaz(String plaka, long sure, double ucret) {
        try {
            FileWriter yazici = new FileWriter("yikama_gecmisi.txt", true);
            yazici.write("Plaka: " + plaka + " | Sure: " + sure + " sn | Ucret: " + ucret + " TL\n");
            yazici.close();
        } catch (IOException e) {
            System.out.println("Dosyaya yazma hatasi olustu.");
        }
    }

    // Kaydedilen gecmis islemleri txt dosyasindan okur
    public String gecmisiOku() {
        String metin = "";
        try {
            File dosya = new File("yikama_gecmisi.txt");
            if (!dosya.exists()) {
                return "Henuz kayit yok.";
            }
            Scanner okuyucu = new Scanner(dosya);
            while (okuyucu.hasNextLine()) {
                metin += okuyucu.nextLine() + "\n";
            }
            okuyucu.close();
        } catch (Exception e) {
            return "Dosya okuma hatasi.";
        }
        return metin;
    }

    // Kisa bildirim sesi calar
    public void sesCal(String dosyaYolu) {
        try {
            File sesDosyasi = new File(dosyaYolu);
            if (sesDosyasi.exists()) {
                AudioInputStream sesAkisi = AudioSystem.getAudioInputStream(sesDosyasi);
                Clip klip = AudioSystem.getClip();
                klip.open(sesAkisi);
                klip.start();
            }
        } catch (Exception e) {
            // Ses dosyasi yoksa program calismaya devam eder
        }
    }
}
