
public class SorgulamaServisi {

    private OtoparkBagliListe liste;
    private PlakaHashTablosu hash;

    public SorgulamaServisi(OtoparkBagliListe liste,
                            PlakaHashTablosu hash) {
        this.liste = liste;
        this.hash = hash;
    }

    // Plakaya gore arac bulur
    public ParkDugum plakaAra(String plaka) {
        return hash.ara(plaka);
    }

    // Park yerine gore arac bulur
    public ParkDugum parkYeriAra(String yer) {
        if (yer == null) return null;

        ParkDugum d = liste.bas;

        while (d != null) {
            if (d.parkYeriNo != null &&
                d.parkYeriNo.equalsIgnoreCase(yer.trim())) {
                return d;
            }
            d = d.sonraki;
        }
        return null;
    }

    // Aktif araclari sayar
    public int aracSayisi() {
        int sayac = 0;
        ParkDugum d = liste.bas;

        while (d != null) {
            sayac++;
            d = d.sonraki;
        }
        return sayac;
    }
}
