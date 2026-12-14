public class UndoStack {

    private class Node{
        Islem veri;
        Node alt;

        Node(Islem veri, Node alt){
            this.veri = veri;
            this.alt = alt;
        }
    }
    private Node tepe;
    private int boyut;

    public void push(Islem islem){
        tepe = new Node(islem, tepe);
        boyut++;
    }

    public Islem pop() {
        if (isEmpty()){
            return null;
    }
        Islem islem = tepe.veri;
        tepe = tepe.alt;
        boyut--;
        return islem;
    }

    public Islem peek(){
        if (isEmpty()) {
            return null;
        }
        return tepe.veri;
    }

    public boolean isEmpty() {
        return tepe== null;
    }
    public int size() {
        return boyut;
    }
}