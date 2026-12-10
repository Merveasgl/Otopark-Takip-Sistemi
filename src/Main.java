import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Main{
    public static void main (String[] args) {
        Properties ayar = new Properties();
        try (FileInputStream dosya = new FileInputStream("config.properties")){
            ayar.load(dosya);
        } catch (Exception e) {
            System.out.println("config.properties okunamadı: " + e.getMessage());
            return;
        }
        Telegram telegram = new Telegram(
                ayar.getProperty("telegram.token"),
                ayar.getProperty("telegram.chatid"));

        telegram.sureDolduBildir("44EK123");
        telegram.yikamaBittiBildir("44BH861");
    }
}
