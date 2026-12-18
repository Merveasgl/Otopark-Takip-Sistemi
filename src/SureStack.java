public class SureStack {
    private class Node{
        ParkArac veri;
        Node alt;

        Node(ParkArac veri, Node alt){
            this.veri = veri;
            this.alt = alt;
        }
    }
    private Node tepe;
    private int boyut;

    public void push(ParkArac arac) {
        tepe = new Node(arac, tepe);
        boyut++;
    }

    public ParkArac bul(String plaka) {
        Node gezici = tepe;
        while (gezici != null) {
            if (gezici.veri.getPlaka().equals(plaka)) {
                return  gezici.veri;
            }
            gezici = gezici.alt;
        }
        return null;
    }
    public void temizle() {
        tepe = null;
        boyut = 0;
    }
    public ParkArac[] tumAraclar() {
        ParkArac[] dizi = new ParkArac[boyut];
        Node gezici = tepe;
        int i = 0;
        while (gezici != null) {
            dizi[i] = gezici.veri;
            i++;
            gezici = gezici.alt;
        }
        return dizi;
    }

}
