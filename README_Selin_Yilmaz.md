# Otopark Doluluk ve Araç Takip Sistemi - Bireysel Çalışma Raporu

**Öğrenci:** Selin Yılmaz  
**Görev Alanı:** Araç Çıkış & Süre/Ücret İşlemleri, Oto Yıkama Modülü  
**Sorumlu Olunan Veri Yapısı:** Kuyruk (Queue)

## Üstlendiğim Görevler ve İşlevler
- Otoparktan ayrılan veya yıkamaya giren araçların içeride/sırada kaldığı sürenin hesaplanması ve süreye göre toplam ücretin belirlenmesi.
- Oto yıkama servisine girmek isteyen araçların sıraya alınması ve ilk gelen ilk çıkar (FIFO) mantığıyla sırayla yıkama işlemine gönderilmesi.
- JavaFX tabanlı ana arayüz (`OtoparkArayuz.java`) içerisine **Oto Yıkama Sırası (FIFO)** panelinin tasarlanıp entegre edilmesi.
- Tamamlanan yıkama işlemlerinin kalıcı olarak `.txt` dosyasına kaydedilmesi (`yikama_gecmisi.txt`) ve geçmiş kayıtların arayüzden görüntülenmesi.
- Java ses kütüphanesi (`javax.sound.sampled`) kullanılarak araç sıraya eklendiğinde ve yıkamadan çıkarıldığında işlem onay sesi (`bildirim.wav`) çalınması.

## Kullanılan Veri Yapısı ve Tercih Nedeni
- **Veri Yapısı:** Bağlı Liste Tabanlı Kuyruk (Linked List Queue - FIFO)
- **Tercih Nedeni:**
  - Oto yıkama sırası gerçek hayatta ilk gelenin ilk hizmet aldığı (FIFO - First-In, First-Out) bir akışa sahiptir. Bu mantığı en doğrudan sağlayan yapı kuyruktur.
  - Sabit boyutlu dizi (array) yerine bağlı liste düğümleri kullanarak dinamik bir yapı kurduk. Böylece sırada bekleyen araç sayısı için baştan sabit bir sınır belirlemek zorunda kalmadık, bellek yönetimini ihtiyaca göre dinamik tuttuk ve ekleme/çıkarma işlemlerini $O(1)$ zaman karmaşıklığıyla gerçekleştirdik.

## Temel Sınıf ve Düğüm Taslağı
- **`AracDugum` (Düğüm Sınıfı):**
  - `String plaka`: Aracın plakası
  - `long girisZamani`: Süre hesabı için sisteme giriş milisaniyesi
  - `AracDugum sonraki`: Kuyruktaki bir sonraki aracı gösteren referans
- **`OtoYikamaKuyruk` (Kuyruk Sınıfı):**
  - `AracDugum bas`: Kuyruğun en önündeki araç (front)
  - `AracDugum son`: Kuyruğun en arkasındaki araç (rear)
  - `int elemanSayisi`: Sırada bekleyen toplam araç sayısı
  - `ekle(String plaka)`: Kuyruğun sonuna yeni araç ekleme (enqueue) ve bildirim sesi çalma
  - `cikar()`: Kuyruğun başındaki aracı yıkamaya alma ve sıradan düşme (dequeue)
  - `ilkArac()`: Sıradaki ilk aracı silmeden görme (peek)
  - `bosMu()`: Kuyrukta araç olup olmadığını kontrol etme
  - `gecenSaniye(AracDugum arac)` & `ucretHesapla(...)`: Bekleme süresini saniye cinsinden hesaplayıp yıkama ücretini belirleme
  - `kayitYaz(...)` & `gecmisiOku()`: Yıkanan araç bilgilerini `yikama_gecmisi.txt` dosyasına kalıcı olarak yazma ve okuma
  - `sesCal(String dosyaYolu)`: İşlem anında kısa bildirim sesi çalma