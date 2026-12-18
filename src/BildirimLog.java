public class BildirimLog {
    private class Node {
        BildirimKaydi veri;
        Node alt;

        Node (BildirimKaydi veri, Node alt) {
            this.veri = veri;
            this.alt = alt;
        }
    }

    private Node tepe;
    private int boyut;

    public void push(BildirimKaydi kayit){
        tepe = new Node(kayit, tepe);
        boyut++;
    }

    public BildirimKaydi pop() {
        if (isEmpty()){
            return null;
        }
        BildirimKaydi kayit = tepe.veri;
        tepe = tepe.alt;
        boyut--;
        return kayit;
    }

    public BildirimKaydi peek() {
        if (isEmpty()) {
            return null;
        }
        return tepe.veri;
    }
    public boolean isEmpty() {
        return tepe == null;
    }
    public int size() {
        return boyut;
    }

    public BildirimKaydi[] tumKayitlar() {
        BildirimKaydi[] dizi = new BildirimKaydi[boyut];
        Node gezici = tepe;
        int i = 0;
        while (gezici != null) {
            dizi[i] = gezici.veri;
            i++;
            gezici = gezici.alt;
        }
        return dizi;
    }

    public int plakayaGoreSay(String plaka) {
        int sayac = 0;
        Node gezici = tepe;
        while (gezici != null ) {
            if (gezici.veri.getPlaka().equals(plaka)) {
                sayac++;
            }
            gezici = gezici.alt;
        }
        return sayac;
    }

    public void temizle() {
        tepe = null;
        boyut = 0;
    }

    public void yazdir() {
        if (isEmpty()) {
            System.out.println("Log boş.");
            return;
        }
        Node gezici = tepe;
        while (gezici != null) {
            System.out.println(gezici.veri);
            gezici = gezici.alt;
        }
    }
}
