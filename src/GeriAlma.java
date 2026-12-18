public class GeriAlma {
    private final OtoparkBagliListe liste;
    private final UndoStack yigin;

    public GeriAlma(OtoparkBagliListe liste) {
        this.liste = liste;
        this.yigin = new UndoStack();
    }

    public boolean aracEkle(String plaka, String parYeriNo, String aracSahibi, String girisSaati){
        boolean eklendi = liste.aracEkle(plaka, parYeriNo, aracSahibi, girisSaati);
        if (eklendi) {
            yigin.push(new Islem("GIRIS", plaka, parYeriNo, aracSahibi, girisSaati));
        }
        return eklendi;
    }
    public boolean aracSil(String plaka) {
        ParkDugum arac = aracBul(plaka);
        if (arac == null){
            return false;
        }
        boolean silindi = liste.aracSil(plaka);
        if (silindi) {
            yigin.push(new Islem("CIKIS", arac.plaka, arac.parkYeriNo, arac.aracSahibi, arac.girisSaati));
        }
        return silindi;
    }

    public Islem geriAl() {
        Islem son = yigin.peek();
        if (son == null){
            return null;
        }

        boolean basarili;
        if (son.getTur().equals("GIRIS")) {
            basarili = liste.aracSil(son.getPlaka());
        }
        else {
            basarili = liste.aracEkle(son.getPlaka(), son.getParkYeriNo(), son.getAracSahibi(), son.getGirisSaati());
        }
        if ( !basarili) {
            return null;
        }
        return yigin.pop();
    }
    private ParkDugum aracBul(String plaka) {
        ParkDugum gezici = liste.bas;
        while (gezici != null) {
            if (gezici.plaka.equalsIgnoreCase(plaka)) {
                return gezici;
            }
            gezici = gezici.sonraki;
        }
        return null;
    }
}














