import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;





public class BildirimKaydi {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd.MM.yyyy  HH:mm");

    private final LocalDateTime zaman;
    private final String plaka;
    private final String tip;
    private final boolean basarili;


    public BildirimKaydi (LocalDateTime zaman, String plaka, String tip,boolean basarili){
        this.zaman = zaman;
        this.plaka = plaka;
        this.tip = tip;
        this.basarili = basarili;
    }

    public LocalDateTime getZaman(){
        return zaman;
    }
    public String getPlaka() {
        return plaka;
    }
    public String getTip() {
        return tip;
    }
    public boolean isBasarili() {
        return basarili;
    }

    @Override
    public String toString(){
        String durum = basarili ? "Gönderildi" : "GÖNDERİLEMEDİ";
        return "[" + zaman.format(FORMAT) + "] " + plaka + " - " + tip + " - " + durum;
    }

}

