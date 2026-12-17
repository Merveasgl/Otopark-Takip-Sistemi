public class TestGeriAlma {
    public static void main(String[] args){
        OtoparkBagliListe liste = new OtoparkBagliListe(10);
        GeriAlma geriAlma = new GeriAlma(liste);

        geriAlma.aracEkle("44 ABC 123", "A-01", "Ayse","11.00");
        geriAlma.aracEkle("34 XYZ 789", "A-02", "Ali", "12.00");

        geriAlma.aracSil("44 ABC 123");

        System.out.println("\n1. geri alma: " + geriAlma.geriAl());
        System.out.println("\n2. geri alma: " + geriAlma.geriAl());
        System.out.println("\n3. geri alma: " + geriAlma.geriAl());
        System.out.println("4.geri alma: " + geriAlma.geriAl());
    }
}
