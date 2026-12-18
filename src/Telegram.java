import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;



public class Telegram {
    private final String token; //BotFather dan alınan token
    private final String chatId; // getUpdates ten bulunan chat ıd
    private final HttpClient client; // istek atmak için kullanılan nesne

    public Telegram(String token, String chatId){
        this.token = token;
        this.chatId = chatId;
        this.client = HttpClient.newHttpClient();
    }
    //Genel mesaj gönderme metodu
    public boolean mesajGonder(String mesaj) {
        try{
            String kodluMesaj = URLEncoder.encode(mesaj, StandardCharsets.UTF_8); //mesajı kodladık
            String url = "https://api.telegram.org/bot" + token + "/sendMessage"; // telegramın sendmessage adresi
            String govde = "chat_id=" + chatId + "&text=" + kodluMesaj; //gönderdiğimiz veri hangi sohbette hangi mesaj


            HttpRequest istek = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/x-www-form-urlencoded")
                    .POST(HttpRequest.BodyPublishers.ofString(govde))
                    .build();

            HttpResponse<String> cevap =
                    client.send(istek, HttpResponse.BodyHandlers.ofString());

            System.out.println("Durum kodu: " + cevap.statusCode());
            System.out.println("Cevap: " +cevap.body());

            return cevap.statusCode() == 200;

        }
        catch (Exception e){
            System.out.println("Telegram mesajı gönderilemedi:" + e.getMessage());
            return false;
        }
    }
    public boolean sureDolduBildir(String plaka){
        return mesajGonder(plaka + " " + "plakalı aracın park süresi doldu!");
    }
    public boolean yikamaBittiBildir(String plaka){
        return mesajGonder(plaka + " " +"plakalı aracın yıkaması bitti!");
    }
}
