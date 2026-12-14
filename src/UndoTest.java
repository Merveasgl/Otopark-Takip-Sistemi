public class UndoTest {
    public static void main(String[] args){
        UndoStack undo = new UndoStack();

        undo.push(new Islem("GIRIS", "44 ABC 123"));
        undo.push(new Islem("CIKIS", "44 ABC 123"));

        System.out.println("En üstte: " + undo.peek());
        while (!undo.isEmpty()) {
            System.out.println("Geri alındı: " + undo.pop());
        }
    }
}

