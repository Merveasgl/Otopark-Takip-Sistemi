
public class TestSorgulamaServisi {

    public static void main(String[] args) {

        OtoparkBagliListe liste = new OtoparkBagliListe(10);

        liste.aracEkle("44 AB 123", "A-01", "Ali", "10:00");
        liste.aracEkle("34 CD 456", "A-02", "Ayse", "11:00");

        PlakaHashTablosu hash = new PlakaHashTablosu();

        ParkDugum d = liste.bas;

        while (d != null) {
            hash.ekle(d);
            d = d.sonraki;
        }

        SorgulamaServisi sorgu =
            new SorgulamaServisi(liste, hash);

        ParkDugum arac = sorgu.plakaAra("44 AB 123");
        System.out.println("Plaka arama: " +
            (arac == null ? "Yok" : arac.parkYeriNo));

        ParkDugum yer = sorgu.parkYeriAra("A-02");
        System.out.println("Park yeri arama: " +
            (yer == null ? "Bos" : yer.plaka));

        System.out.println("Arac sayisi: " + sorgu.aracSayisi());
    }
}
