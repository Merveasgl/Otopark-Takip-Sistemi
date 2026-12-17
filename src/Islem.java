public class Islem{
    private String tur;
    private String plaka;
    private long zaman;

    public Islem (String tur, String plaka){
        this.tur = tur;
        this.plaka = plaka;
        this.zaman = System.currentTimeMillis();
    }

    public String getTur() {
        return tur;
    }
    public String getPlaka() {
        return plaka;
    }
    public long getZaman() {
        return zaman;
    }

   @Override
    public String toString() {
        return tur + " - " + plaka;
   }
}
