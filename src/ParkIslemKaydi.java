import java.time.Duration;
import java.time.LocalDateTime;

public class ParkIslemKaydi {

    private String plaka;
    private String parkYeriNo;
    private String aracSahibi;
    private LocalDateTime girisZamani;
    private LocalDateTime cikisZamani;
    private long kalisDakikasi;
    private long ucret;

    public ParkIslemKaydi(String plaka, String parkYeriNo,
                          String aracSahibi, LocalDateTime girisZamani,
                          LocalDateTime cikisZamani) {

        this.plaka = plaka;
        this.parkYeriNo = parkYeriNo;
        this.aracSahibi = aracSahibi;
        this.girisZamani = girisZamani;
        this.cikisZamani = cikisZamani;

        this.kalisDakikasi = Math.max(
            0, Duration.between(girisZamani, cikisZamani).toMinutes()
        );

        long saat = (kalisDakikasi + 59) / 60;
        this.ucret = Math.max(1, saat) * 50;
    }

    public String getPlaka() {
        return plaka;
    }

    public String getParkYeriNo() {
        return parkYeriNo;
    }

    public String getAracSahibi() {
        return aracSahibi;
    }

    public LocalDateTime getGirisZamani() {
        return girisZamani;
    }

    public LocalDateTime getCikisZamani() {
        return cikisZamani;
    }

    public long getKalisDakikasi() {
        return kalisDakikasi;
    }

    public long getUcret() {
        return ucret;
    }
}
