public class TestSimulasyon {
    public static void main(String[] args){
        System.out.println("Başlangıç : " + SimulasyonSaat.now());

        SimulasyonSaat.fastForwardOneHour();
        System.out.println("+1 saat  :  " + SimulasyonSaat.now());

        SimulasyonSaat.fastForwardOneHour();
        System.out.println("+2 saat  : " + SimulasyonSaat.now());

        SimulasyonSaat.reset();
        System.out.println("Sıfırlandı:" + SimulasyonSaat.now());

    }
}
