public class Islem{
    private final String tur;
    private final String plaka;
    private final String parkYeriNo;
    private final String aracSahibi;
    private final String girisSaati;
    private long zaman;

    public Islem (String tur, String plaka, String parkYeriNo, String aracSahibi, String girisSaati){
        this.tur = tur;
        this.plaka = plaka;
        this.parkYeriNo = parkYeriNo;
        this.aracSahibi = aracSahibi;
        this.girisSaati = girisSaati;
        this.zaman = System.currentTimeMillis();
    }

    public String getTur() {
        return tur;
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

    public String getGirisSaati() {
        return girisSaati;
    }

    public long getZaman() {

        return zaman;
    }

   @Override
    public String toString() {
        return tur + " - " + plaka + " - " + parkYeriNo;
   }
}
