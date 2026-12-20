import java.time.LocalDateTime;
import java.time.Duration;


public class ParkArac {
    private final String plaka;
    private final LocalDateTime girisZamani;


    public ParkArac(String plaka, LocalDateTime girisZamani) {
        this.plaka = plaka;
        this.girisZamani = girisZamani ;

        }


        public String getPlaka(){
        return plaka;
    }
    public long kalisDakikasi(LocalDateTime simdi) {
        return Math.max(0, Duration.between(girisZamani, simdi).toMinutes());
    }
    public String kalisYazisi(LocalDateTime simdi) {
        long dakika = kalisDakikasi(simdi) ;
        return ( dakika / 60) + " saat " + (dakika % 60) + " dk ";
    }
    public long ucret(LocalDateTime simdi) {
        return new ParkIslemKaydi(plaka, "", "", girisZamani, simdi).getUcret();
    }

    }

