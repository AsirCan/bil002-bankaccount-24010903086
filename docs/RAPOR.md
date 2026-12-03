# BIL 002 Dönem Projesi Test Raporu

| | |
|---|---|
| **Öğrenci Adı** | _<Adın Soyadın>_ |
| **Öğrenci No** | 24010903086 |
| **Tarih** | Aralık 2026 |
| **Kısım 1 Repo URL (BankAccount)** | https://github.com/AsirCan/bil002-bankaccount-24010903086 |
| **Kısım 2 Repo URL (Selenium + Cucumber)** | https://github.com/AsirCan/bil002-selenium-24010903086 |

> Bu rapor BYS üzerinden teslim edilir. Son teslim: **18 Aralık 2026 Cuma** (ödev PDF'i; şablon reposundaki
> [ODEV_REHBERI.md](ODEV_REHBERI.md) 20 Aralık diyor, erken olan tarih esas alındı). Repo public, Issues açık.
> Bölüm 1–10 Kısım 1'i, en sondaki Kısım 2 başlığı Selenium/Cucumber çalışmasını kapsar.
> Canlı servis kabul ve keşif testi (ödev 5.9): **Bölüm 6.3**.

## Proje yapısı hakkında not

- Repo, hocanın şablon reposuyla ([mykucukkara/bankaccount-api](https://github.com/mykucukkara/bankaccount-api))
  **birleştirilerek** (git merge) oluşturuldu. `src/main` hocanın (kasıtlı hatalı) kodudur. Kasıtlı hatalar
  **düzeltilmedi**; `src/main`'e yalnızca TDD özelliği eklendi (Bölüm 4). Şablona göre fark: 4 dosyada 42 eklenen satır, 0 silinen satır.
- Doğru davranışın tek referansı: [docs/GEREKSINIMLER.md](GEREKSINIMLER.md) (değiştirilmedi).
- Şablon verilmeden önce testler gereksinimlerden tasarlanmış ve hocanın **canlı servisinde** (`lab.mykucukkara.com`)
  koşulmuştu ([docs/canli/canli-kosum-25-11-2026.md](canli/canli-kosum-25-11-2026.md)). Beklenen sonuçlar koddan değil
  gereksinimden yazıldığı için şablon gelince testler değişmeden hocanın koduna karşı koşuldu: **canlıda kırmızı olan
  testlerin tamamı yerelde de kırmızı**. Bu, canlı servisin şablondaki kodu çalıştırdığını da gösterdi.
- Hatayı yakalayan (kırmızı) her test metot/senaryo düzeyinde `@Tag("hata")` / `@hata` ile etiketli.
- Ödevin istediği gibi **API kabul testleri ve performans/eşzamanlılık testleri canlı servise karşı** yapıldı (25.11.2026,
  Bölüm 6.3 ve 7). Aynı testler şablon gelince yerelde de koşuldu; sonuçlar birebir aynı.

**Genel sayılar:** 226 otomatik test koşumu (JUnit + Cucumber): `@hata` dışı **159/159 yeşil**, `@hata` **67 koşumun 56'sı
kırmızı** (geçen 11'i parametreli tabloların doğru çalışan satırları) · 97 kara kutu senaryosu · 24 beyaz kutu testi ·
6 feature / 25 senaryo · 28 MockMvc + 28 Postman isteği · 3 JMeter senaryosu · **15 bulunan hata (H-01 … H-15)** ·
`service` paketinde dal kapsamı **%100 (52/52)**.

---

# KISIM 1 — BankAccount API Testleri

## 1. Statik Test Sonuçları

### 1.1 Gereksinim belgesinin gözden geçirilmesi (review)

Test tasarımından önce Gereksinimler belgesi, kod çalıştırılmadan **gözden geçirildi**. Bu bir statik testtir: belgedeki
belirsizlikler en ucuz aşamada (gereksinim, ×1) yakalanır. İnceleme türü: kontrol listesi destekli **gayri resmi inceleme**.
Kontrol listesi: *Her kural test edilebilir mi? Sınırlar dahil mi hariç mi açık mı? İki kural aynı anda ihlal edilirse ne
olur? Kayıt (Transaction) oluşur mu? Hangi HTTP kodu döner?*

**Kural:** Belge bir şeyi söylemiyorsa testimiz o konuda varsayım yapmaz. Sadece belgenin açıkça söylediğini
doğrular ("reddedilmeli, bakiye değişmemeli"). Belirsiz bir noktadaki davranış hata olarak raporlanmaz.

| # | Yer | Belirsizlik / gözlem | Önem | Testte nasıl ele alındı |
|---|---|---|---|---|
| 1 | §5, §7 | İki kural aynı anda ihlal edilirse (ör. FROZEN hesaba −5 TL yatırma: 400 mü 409 mu?) hangi kodun öncelikli olduğu belirtilmemiş | Orta | Bu kombinasyonlarda yalnızca "reddedildi (4xx), bakiye ve durum değişmedi" doğrulanır, kod doğrulanmaz (KT-05, ST-18, ST-19) |
| 2 | §6 | Reddedilen **transfer** ve reddedilen **faiz** için işlem kaydı oluşup oluşmayacağı tabloda yok. Tablo sadece yatırma/çekme redlerinde FAILED kayıt istiyor | Orta | Bu durumlarda kayıt sayısı doğrulanmaz, sadece G-4 (bakiye/durum) doğrulanır |
| 3 | G-1, G-2 | 0,01'den küçük kuruş içeren tutarın (ör. 10,005 TL) kabul mü, red mi, yuvarlama mı olacağı belirtilmemiş | Düşük | Test değerleri her zaman 2 ondalıklı seçilir |
| 4 | R-1.1 | Başında/sonunda boşluk olan adın ("  Ayşe ") kırpılıp kırpılmayacağı belirtilmemiş | Düşük | Sadece "kabul edilir" doğrulanır, saklanan ad doğrulanmaz |
| 5 | R-1.4, Bölüm 3 | initialBalance için üst sınır yok: STANDARD hesap 1.000.000 TL ile açılabilir (yatırma limiti açılışa uygulanmaz) | Bilgi | Belgeye uygun davranış: kabul edilmeli (garip görünse de hata değildir) |
| 6 | R-4.8, Bölüm 3 | Transfer için limit yok: STANDARD hesaba tek transferle 10.000 TL'den fazla para gelebilir | Bilgi | Belgeye uygun davranış: kabul edilmeli, testi var (KT-12) |
| 7 | R-8.3, R-8.5 | Bakiye 0 iken faiz 0,00 olur (örnek tabloda var). 0,00 tutarlı INTEREST kaydının oluşması R-8.5'e göre beklenir | Bilgi | R-8.5'e göre kayıt beklenir |
| 8 | R-8.3 | "Yarım yukarı" yuvarlama ondalıklı sayı (Double) ile yapılırsa 0,005 gibi değerler 0,00'a düşebilir | Risk | Yuvarlama sınırı için ayrı BVA testi (BVA-10) → H-04'ü yakaladı |
| 9 | R-9.3 | Aynı zaman damgalı iki işlemin sırası belirtilmemiş | Düşük | Sıralama testinde işlemler farklı zamanlarda oluşturulur (EP-19, WB-21) |
| 10 | G-6 | "Gün" sunucunun yerel saatine göre. Canlı sunucunun saati **UTC** çıktı (gün 03:00 TR'de değişir) | Risk | Kara kutuda gün değişimi beklenemez; beyaz kutuda zaman damgası "dün" olan kayıt hazırlanarak test edildi (WB-08, WB-23) → H-15 |
| 11 | §6 dipnot | FAILED kayıt yalnızca "var olan hesap + sayısal amount + iş kuralı reddi" için. Eksik/bozuk amount (400) için kayıt oluşmaz | Bilgi | EP-20'de kayıt oluşmadığı doğrulanır |

### 1.2 Statik analiz araçları (Checkstyle, PMD)

| Araç | Kapsam | Sonuç |
|---|---|---|
| Checkstyle 10.17 (şablondaki `checkstyle.xml`, Google stili temelli) | `src/main` (şablon ayarı: testler hariç) | **0 ihlal** (CI'da her push'ta zorunlu adım) |
| PMD 3.26 (bestpractices, errorprone, design) | `src/main` | **23 bulgu**, ayrıntı: [docs/statik/pmd-bulgular.md](statik/pmd-bulgular.md) |

| # | Araç | Dosya:Satır | Kural / Bulgu | Önem | Yorum |
|---|---|---|---|---|---|
| 1 | PMD | service/AccountService.java:201 (şablonda 193) | UnusedFormalParameter: `validateTransferParties(source, target)` içinde `target` hiç kullanılmıyor | **Yüksek** | **Geçerli ve en anlamlı bulgu.** Hedef hesabın durumu kontrol edilmiyor demektir → testle kanıtlanan **H-11** (FROZEN/CLOSED hedefe transfer). Statik analiz hatanın yerini gösterdi, test etkisini kanıtladı |
| 2 | PMD | exception/GlobalExceptionHandler.java:65, 70 · service/*.java (2 yer) | GuardLogStatement | Düşük | Geçerli ama küçük: log seviyesi kontrolü olmadan string birleştirme |
| 3 | PMD | exception/*Exception.java (4 dosya) | MissingSerialVersionUID | Düşük | Geçerli ama etkisiz: istisnalar serileştirilmiyor |
| 4 | PMD | service/AccountService.java:24 | TooManyMethods | Düşük | Servis 10 işlemi tek sınıfta topluyor; ayrılabilir |
| 5 | PMD | service/AccountService.java (6 yer) | LawOfDemeter | Bilgi | **Yanlış alarm (false positive):** `account.getStatus()` gibi basit getter çağrıları |
| 6 | PMD | dto/*.java, model/Account.java, Transaction.java | DataClass (6) | Bilgi | Yanlış alarm: DTO ve entity sınıfları bilerek sadece veri taşıyor |
| 7 | PMD | BankAccountApplication.java:7 | UseUtilityClass | Bilgi | Yanlış alarm: Spring Boot giriş sınıfı |

### 1.3 Kod incelemesi (code review)

Beyaz kutu aşamasında `service` ve `controller` kodu kontrol listesiyle okundu (*her kural uygulanmış mı, karşılaştırma
operatörü `<` mi `<=` mü, durum kontrolü var mı, eşzamanlı erişim korunuyor mu?*). Bulunan şüpheler **ayrıca testle
kanıtlandı**; testle kanıtlanmayan gözlem hata olarak sayılmadı.

| # | Dosya:Satır | Gözlem | Kural | Testle kanıt |
|---|---|---|---|---|
| 1 | AccountController.java:51 | Hesap yoksa `ResponseEntity.ok(null)` → 200, boş gövde | R-10.2 | H-01 |
| 2 | AccountService.java:46–59 | `initialBalance < 0` kontrolü yok | R-1.4 | H-02 |
| 3 | TransactionService.java:31 | `record` her zaman `SUCCESS` yazıyor, FAILED kaydı oluşturan bir yol yok | R-2.7, R-3.8 | H-03 |
| 4 | AccountService.java:172 | `getBalance().longValue() * oran / 100 / 12`: kuruşlar atılıyor, tam sayı bölmesi | R-8.3 | H-04 |
| 5 | AccountService.java:80 | `amount < 0` (0 geçiyor) | R-2.2 | H-05 |
| 6 | AccountService.java:208 | `amount >= bakiye` → reddet (tam bakiye reddediliyor) | R-3.4 | H-06 |
| 7 | AccountService.java:224 | PREMIUM için `total >= limit` (STANDARD'da doğru: `>`) | Bölüm 3 | H-07 |
| 8 | AccountService.java:156–165 | Kapatmada bakiye kontrolü yok | R-7.2 | H-08 |
| 9 | AccountService.java:134–143 | Dondurmada yalnızca CLOSED kontrol ediliyor, FROZEN değil | R-5.1 | H-09 |
| 10 | AccountService.java:94–108 | `withdraw` içinde `requireActive` çağrılmıyor (yatırma ve faizde var): FROZEN **ve CLOSED** hesaptan çekim | R-3.3 | H-10 |
| 11 | AccountService.java:201–205 | Hedef hesap durumu ve `from == to` kontrol edilmiyor | R-4.3, R-4.4 | H-11, H-12 |
| 12 | AccountService.java (deposit, withdraw, transfer) | Bakiye kilitsiz "oku → hesapla → yaz"; kilit/sürüm (`@Version`) yok | R-2.5, G-5 | H-13, H-14 |
| 13 | TransactionService.java:43–49 | Günlük çekim toplamı sorgusunda **tarih filtresi yok**, bütün günler toplanıyor | Bölüm 3, G-6 | **H-15** |
| 14 | AccountService.java:234 | Hesap numarası rastgele üretiliyor, benzersizlik kontrol edilmiyor | R-1.5 | **Kanıtlanamadı:** 9 milyar olasılıkta çakışma deterministik üretilemez; EP-22, EZ-03 ve JMeter S3'te (200 hesap) çakışma yok. Risk olarak not edildi, hata sayılmadı |

**Yorum:** Araçlar (Checkstyle, PMD) mantık hatalarının çoğunu bulamaz; yalnızca H-11 bir "kod kokusu" (kullanılmayan
parametre) olarak görünür oldu. İnsan kod incelemesi ise 15 hatanın hepsinin yerini gösterdi. Ama inceleme tek başına
kanıt değildir: her şüphe bir testle doğrulandı.

## 2. Kara Kutu Test Vakaları

Testler yalnızca Gereksinimlerden tasarlandı (kod okunmadan). Konum: `src/test/java/tr/edu/sakarya/bil002/blackbox/`.
**Gerçekleşen** sütunu hocanın kodunun (şablon, yerel) sonucudur. HTTP katmanındaki EP/BVA/KT/ST-01…23/EZ testleri 25.11'de
canlı serviste de koşuldu ve aynı sonucu verdi (Bölüm 6.3); KK testleri ve ST-24 yalnızca yerelde koşuldu. Her reddedilen
işlemde ayrıca bakiye/durumun değişmediği (G-4) doğrulandı. Gereksinim → test eşlemesi: her test metodunun üstünde R-x.y
yorumu ve `@DisplayName`'de Test ID var.

İki katman kullanıldı:
- **Servis katmanı** (`AccountServiceBlackBoxTest`, şablondaki 20 iskelet metot): `AccountService` doğrudan çağrılır,
  hata istisna (exception) olarak beklenir.
- **HTTP katmanı** (`DenklikSinifiTest`, `SinirDegerTest`, `KararTablosuTest`, `DurumGecisTest`, `EszamanlilikTest`):
  uygulama `@SpringBootTest(RANDOM_PORT)` ile gerçek sunucu olarak açılır, testler HTTP isteği atar ve durum kodunu (§7)
  da doğrular. Aynı testler istenirse `-Dhedef=canli` ile canlı servise de koşulabilir.

**Senaryo sayıları:** KK 20 · EP 22 · BVA 10 (30 değer) · Karar tablosu 18 · Durum geçiş 24 · Eşzamanlılık 3 → **97 senaryo**.

### 2.0 Şablon iskeleti (`AccountServiceBlackBoxTest`, servis katmanı)

| Test ID | Metot | Teknik | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|---|
| KK-01 | `deposit_gecerliMiktar_basarili` | EP | 1000 + 500 | 1500, DEPOSIT/SUCCESS (R-2.5, 2.6) | 1500 | ✔ |
| KK-02 | `deposit_sifirMiktar_reddedilmeli` | EP | 0 | IllegalArgumentException (R-2.2) | **kabul edildi** | ✘ H-05 |
| KK-03 | `deposit_negatifMiktar_reddedilmeli` | EP | −100 | IllegalArgumentException | istisna | ✔ |
| KK-04 | `deposit_dondurulmusHesap_reddedilmeli` | EP | FROZEN | InvalidAccountStateException (R-2.3) | istisna | ✔ |
| KK-05 | `deposit_kapaliHesap_reddedilmeli` | EP | CLOSED | InvalidAccountStateException | istisna | ✔ |
| KK-06 | `deposit_sifirTL_sinirDegeri` | BVA | 0,00 | red, bakiye aynı | **kabul edildi** | ✘ H-05 |
| KK-07 | `deposit_birKurus_minimumGecerli` | BVA | 0,01 | kabul | kabul | ✔ |
| KK-08 | `deposit_standartMaksimum_10000TL` | BVA | 10.000,00 | kabul (limit dahil) | kabul | ✔ |
| KK-09 | `deposit_standartMaksimumuAsan_10001TL` | BVA | 10.000,01 | LimitExceededException (R-2.4) | istisna | ✔ |
| KK-10 | `withdraw_tamBakiye_cekilebilmeli` | BVA | bakiye 1000, çek 1000 | kabul, bakiye 0 (R-3.4) | **InsufficientBalanceException** | ✘ H-06 |
| KK-11 | `withdraw_bakiyedenFazla_reddedilmeli` | BVA | 1000,01 | InsufficientBalanceException | istisna | ✔ |
| KK-12 | `hesap_aktiftenDonduruldu` | ST | ACTIVE → freeze | FROZEN, bakiye aynı | FROZEN | ✔ |
| KK-13 | `hesap_donduruldutanAktife` | ST | FROZEN → unfreeze | ACTIVE | ACTIVE | ✔ |
| KK-14 | `hesap_aktiftenKapali` | ST | ACTIVE, 0 TL → close | CLOSED | CLOSED | ✔ |
| KK-15 | `hesap_kapaliHesapYenidenAcilamaz` | ST | CLOSED → unfreeze / freeze / close | üçü de red (R-7.4) | red | ✔ |
| KK-16 | `hesap_dondurulmusHesapKapatma_bakiyeSifirsa` | ST | FROZEN, 0 TL → close | CLOSED | CLOSED | ✔ |
| KK-17 | `transfer_ikisiDeAktif_basarili` | KT | 1000 → 500, 300 TL | 700 / 800, iki TRANSFER kaydı | beklendiği gibi | ✔ |
| KK-18 | `transfer_kaynakDondurulmus_reddedilmeli` | KT | kaynak FROZEN | InvalidAccountStateException | istisna | ✔ |
| KK-19 | `transfer_hedefDondurulmus_reddedilmeli` | KT | hedef FROZEN | InvalidAccountStateException (R-4.3) | **transfer yapıldı** | ✘ H-11 |
| KK-20 | `transfer_ayniHesap_reddedilmeli` | KT | from == to | IllegalArgumentException (R-4.4) | **kabul edildi** | ✘ H-12 |

### 2.1 Denklik Sınıfı Tablosu (`DenklikSinifiTest`)

| Test ID | Giriş | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|
| EP-01 | Geçerli STANDARD hesap, ad dolu, bakiye 500 | 201, ACTIVE, 10 haneli no, kayıt yok (R-1.2, 1.5–1.7) | 201, ACTIVE, kayıt yok | ✔ |
| EP-02 | ownerName: `null` / `""` / `"   "` (3 geçersiz sınıf) | 400 (R-1.1) | 400 | ✔ |
| EP-03 | accountType: `"standard"`, `"GOLD"`, `""`, `null` | 400 (R-1.2) | 400 | ✔ |
| EP-04 | Geçerli PREMIUM | 201, PREMIUM | 201 | ✔ |
| EP-05 | initialBalance gönderilmez | bakiye 0 (R-1.3) | 0 | ✔ |
| EP-06 | initialBalance −100 | 400 (R-1.4) | **201, bakiye −100** | ✘ H-02 |
| EP-07 | Yatırma 500 (geçerli) | 200, bakiye +500, DEPOSIT/SUCCESS (R-2.5, 2.6) | Beklendiği gibi | ✔ |
| EP-08 | Yatırma −100 | 400, bakiye aynı, DEPOSIT/FAILED kaydı (R-2.2, 2.7) | 400, bakiye aynı, **FAILED kayıt yok** | ✘ H-03 |
| EP-09 | Olmayan hesaba yatırma | 404 (R-2.1) | 404 | ✔ |
| EP-10 | Çekme 300 (geçerli) | 200, bakiye −300, WITHDRAWAL/SUCCESS (R-3.6, 3.7) | Beklendiği gibi | ✔ |
| EP-11 | Çekme −100 | 400, bakiye aynı, WITHDRAWAL/FAILED (R-3.2, 3.8) | 400, **FAILED kayıt yok** | ✘ H-03 |
| EP-12 | Olmayan hesaptan çekme | 404 (R-3.1) | 404 | ✔ |
| EP-13 | Var olan hesap sorgusu | 200 (R-10.1) | 200 | ✔ |
| EP-14 | Olmayan hesap sorgusu | 404 (R-10.2) | **200, boş gövde** | ✘ H-01 |
| EP-15 | Faiz: belgedeki 5 örnek (S 1000, P 1000, S 12000, P 2500,50, S 0) | 1002,50 / 1004,17 / 12030 / 2510,92 / 0 (R-8.2–8.4) | **1002 / 1004** / 12030 / **2510,50** / 0 | ✘ H-04 (3 satır) |
| EP-16 | PREMIUM 1000 faiz kaydı | INTEREST/SUCCESS, amount 4,17 (R-8.5) | amount **4,00** | ✘ H-04 |
| EP-17 | Olmayan hesabın geçmişi | 404 (R-9.1) | 404 | ✔ |
| EP-18 | İşlemsiz hesabın geçmişi | 200, boş liste (R-9.4) | 200, [] | ✔ |
| EP-19 | Yatırma sonra çekme | En yeni önce: WITHDRAWAL, DEPOSIT (R-9.3) | Beklendiği gibi | ✔ |
| EP-20 | Yatırma gövdesi `{}` (amount eksik) | 400, kayıt yok (§7, §6 dipnot) | 400, kayıt yok | ✔ |
| EP-21 | Bozuk JSON gövde | 400 (§7) | 400 | ✔ |
| EP-22 | Art arda 20 hesap açma | Numaralar 10 haneli, ilk hane ≠ 0, benzersiz (R-1.5) | Beklendiği gibi | ✔ |

### 2.2 Sınır Değer Analizi Tablosu (`SinirDegerTest`, 3-değerli BVA, adım 0,01)

| Test ID | Değişken | Sınır | Test Değeri | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|---|---|
| BVA-01 | Yatırma tutarı | > 0 | 0,00 / 0,01 / 0,02 | 400 / 200 / 200 (R-2.2) | **200** / 200 / 200 | ✘ H-05 |
| BVA-02 | STANDARD yatırma | ≤ 10.000 | 9.999,99 / 10.000,00 / 10.000,01 | 200 / 200 / 422 (R-2.4) | 200 / 200 / 422 | ✔ |
| BVA-03 | PREMIUM yatırma | ≤ 50.000 | 49.999,99 / 50.000,00 / 50.000,01 | 200 / 200 / 422 | 200 / 200 / 422 | ✔ |
| BVA-04 | Çekim (bakiye 1000) | ≤ bakiye | 999,99 / 1.000,00 / 1.000,01 | 200 / 200 / 422 (R-3.4) | 200 / **422** / 422 | ✘ H-06 |
| BVA-05 | STANDARD günlük toplam (3000 + x) | ≤ 5.000 | x = 1.999,99 / 2.000,00 / 2.000,01 (toplam 4.999,99 / 5.000,00 / 5.000,01) | 200 / 200 / 422 (R-3.5) | 200 / 200 / 422 | ✔ |
| BVA-06 | PREMIUM günlük toplam (15000 + x) | ≤ 20.000 | x = 4.999,99 / 5.000,00 / 5.000,01 (toplam 19.999,99 / 20.000,00 / 20.000,01) | 200 / 200 / 422 | 200 / **422** / 422 | ✘ H-07 |
| BVA-07 | initialBalance | ≥ 0 | −0,01 / 0,00 / 0,01 | 400 / 201 / 201 (R-1.4) | **201** / 201 / 201 | ✘ H-02 |
| BVA-08 | Transfer (kaynak bakiye 500) | ≤ bakiye | 499,99 / 500,00 / 500,01 | 200 / 200 / 422 (R-4.5) | 200 / 200 / 422 | ✔ |
| BVA-09 | Çekim tutarı | > 0 | 0,00 / 0,01 / 0,02 | 400 / 200 / 200 (R-3.2) | 400 / 200 / 200 | ✔ |
| BVA-10 | Faiz yuvarlama (S bakiye) | 0,005 (yarım yukarı) | 1,96 / 2,00 / 2,04 | faiz 0,00 / 0,01 / 0,01 (R-8.3) | 0,00 / **0,00 / 0,00** | ✘ H-04 |

### 2.3 Karar Tablosu (`KararTablosuTest`)

**Tablo 1, Transfer.** 7 koşul → tam tablo 2⁷ = 128 kural. Bir koşul "Hayır" olduğunda sonuç diğer koşullardan bağımsız
olduğu için ("-" = önemsiz) tablo **10 kurala** indirgendi. Gösterim hocanın notundaki gibi: D = Doğru, Y = Yanlış, - = önemsiz.

| Koşul / Eylem | K1 | K2 | K3 | K4 | K5 | K6 | K7 | K8 | K9 | K10 |
|---|---|---|---|---|---|---|---|---|---|---|
| Kaynak hesap var mı? | D | D | D | D | D | D | D | D | **Y** | D |
| Hedef hesap var mı? | D | D | D | D | D | D | D | **Y** | - | D |
| Kaynak ACTIVE mi? | D | **Y** | D | D | **Y (CLOSED)** | D | D | - | - | D |
| Hedef ACTIVE mi? | D | D | **Y (FROZEN)** | **Y (CLOSED)** | D | D | D | - | - | D |
| Farklı hesaplar mı? | D | D | D | D | D | **Y** | D | - | - | D |
| amount > 0 mı? | D | D | D | D | D | D | D | - | - | **Y** |
| Bakiye yeterli mi? | D | - | - | - | **Y (0)** | - | **Y** | - | - | - |
| **Eylem** | 200, iki bakiye değişir, 2 kayıt | 409 | 409 | 409 | red (4xx) | 400 | 422 | 404 | 404 | 400 |
| **Test ID** | KT-01 | KT-02 | KT-03 | KT-04 | KT-05 | KT-06 | KT-07 | KT-08 | KT-09 | KT-10 |
| **Sonuç** | ✔ | ✔ | ✘ H-11 | ✘ H-11 | ✔ | ✘ H-12 | ✔ | ✔ | ✔ | ✔ |

Ek kurallar (R-4.8): **KT-11** 5.000 TL transfer sonrası aynı gün 5.000 TL çekilebilir (transfer günlük limite sayılmaz) ✔ ·
**KT-12** STANDARD hesaba tek seferde 20.000 TL transfer kabul edilir (transfer limiti yok) ✔.
_Not:_ KT-11'in ilk sürümü transferden sonra bakiyenin tamamını çekiyordu ve H-06 yüzünden kırmızıydı (**hata maskeleme**).
Test, H-06'dan bağımsız olacak şekilde yeniden tasarlandı. Aynı durum Postman API-27'de de görüldü ve düzeltildi (Bölüm 6).

**Tablo 2, Limitler** (hesap türü × tutar × işlem). Aynı tutar, hesap türüne göre farklı sonuç vermeli:

| Koşul / Eylem | KT-13 | KT-14 | KT-15 | KT-16 | KT-17 | KT-18 |
|---|---|---|---|---|---|---|
| Hesap türü | STANDARD | STANDARD | PREMIUM | PREMIUM | STANDARD | PREMIUM |
| İşlem | yatırma | yatırma | yatırma | yatırma | çekme (günlük) | çekme (günlük) |
| Tutar | 10.000,00 | 10.000,01 | 10.000,01 | 50.000,01 | 5.000,01 | 5.000,01 |
| **Eylem** | 200 | 422 | 200 | 422 | 422 | 200 |
| **Sonuç** | ✔ | ✔ | ✔ | ✔ | ✔ | ✔ |

### 2.4 Durum Geçiş Tablosu (`DurumGecisTest`)

§4.2'deki tablonun **11 satırının hepsi** (geçerli + geçersiz geçişler) ve §4.3 izin matrisindeki yasak olaylar.
Her geçişte bakiyenin değişmediği de doğrulandı.

| Test ID | Başlangıç Durumu | Olay | Beklenen Durum | Gerçekleşen Durum | Sonuç |
|---|---|---|---|---|---|
| ST-01 | ACTIVE | freeze | FROZEN (200) | FROZEN | ✔ |
| ST-02 | ACTIVE | unfreeze | ACTIVE (409) | ACTIVE, 409 | ✔ |
| ST-03 | ACTIVE, bakiye 0 | close | CLOSED (200) | CLOSED | ✔ |
| ST-04 | ACTIVE, bakiye 0,01 | close | ACTIVE (409) | **CLOSED (200)** | ✘ H-08 |
| ST-05 | FROZEN | freeze | FROZEN (409) | FROZEN, **200** | ✘ H-09 |
| ST-06 | FROZEN | unfreeze | ACTIVE (200) | ACTIVE | ✔ |
| ST-07 | FROZEN, bakiye 0 | close | CLOSED (200) | CLOSED | ✔ |
| ST-08 | FROZEN, bakiye 0,01 | close | FROZEN (409) | **CLOSED (200)** | ✘ H-08 |
| ST-09 | CLOSED | freeze | CLOSED (409) | CLOSED, 409 | ✔ |
| ST-10 | CLOSED | unfreeze | CLOSED (409) | CLOSED, 409 | ✔ |
| ST-11 | CLOSED | close | CLOSED (409) | CLOSED, 409 | ✔ |
| ST-12 | FROZEN | deposit | 409, bakiye aynı | 409 | ✔ |
| ST-13 | FROZEN | withdraw | 409, bakiye aynı | **200, bakiye 90** | ✘ H-10 |
| ST-14 | FROZEN | transfer gönder | 409 | 409 | ✔ |
| ST-15 | FROZEN | transfer al | 409, iki bakiye aynı | **200, para geçti** | ✘ H-11 |
| ST-16 | FROZEN | interest | 409 | 409 | ✔ |
| ST-17 | CLOSED | deposit | 409 | 409 | ✔ |
| ST-18 | CLOSED (bakiye 0) | withdraw | red (4xx) | 4xx | ✔ |
| ST-19 | CLOSED (bakiye 0) | transfer gönder | red (4xx) | 4xx | ✔ |
| ST-20 | CLOSED | transfer al | 409 | **200, kapalı hesaba para girdi** | ✘ H-11 |
| ST-21 | CLOSED | interest | 409 | 409 | ✔ |
| ST-22 | FROZEN / CLOSED | sorgulama + geçmiş | 200 (§4.3, R-9.4) | 200 | ✔ |
| ST-23 | ACTIVE | freeze → unfreeze → freeze → close (bakiye 0) | CLOSED, kayıt yok | Beklendiği gibi | ✔ |
| ST-24 | CLOSED, bakiye 100 (H-08 ile kapatılmış) | withdraw 10 | 409, bakiye 100 (R-3.3) | **200, bakiye 90, CLOSED** | ✘ H-10 |

_ST-18 ile ST-24 farkı:_ ST-18'de kapalı hesabın bakiyesi 0 olduğu için 409 (durum) ile 422 (yetersiz bakiye) aynı anda
geçerli, belge öncelik vermiyor, bu yüzden yalnızca "red (4xx)" doğrulanır. ST-24 bakiyeli bir kapalı hesap kullanır; böyle
bir hesap ancak H-08 ile oluşabildiği için hazırlık başarısız olursa test `assumeTrue` ile **atlanır** (kırmızı sayılmaz):
bir hata diğerinin testini maskelemesin.

**Kapsam:** Bütün durumlar (0-geçiş kapsamı) ve diyagramdaki bütün geçerli geçişler (1-geçiş kapsamı: ACTIVE→FROZEN,
FROZEN→ACTIVE, ACTIVE→CLOSED, FROZEN→CLOSED) kapsandı. Diyagramda görünmeyen **geçersiz geçişler** tablodaki
"Reddedilir" satırlarından (ST-02, 04, 05, 08–11) test edildi.

### 2.5 Eşzamanlılık (`EszamanlilikTest`)

| Test ID | Senaryo | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|---|
| EZ-01 | 20 iş parçacığıyla 100 × 1 TL yatırma | Hepsi 200 ise bakiye 100 (R-2.5) | 100 yanıtın hepsi 200, **bakiye 13** | ✘ H-13 |
| EZ-02 | 60 eşzamanlı karşılıklı 10 TL transfer | Hepsi 200, A + B = 10.000 (G-5) | **24 adet 500**, toplam **10.030** | ✘ H-14 |
| EZ-03 | 50 eşzamanlı hesap açma | Numaralar benzersiz (R-1.5) | 50 benzersiz | ✔ |

Eşzamanlılık sonuçları her koşumda biraz farklı çıkar (iş parçacıklarının sırası değişir), ama kırmızı oldukları her koşumda tekrarlanıyor.

## 3. Beyaz Kutu Test Sonuçları

Hocanın `AccountService` ve `TransactionService` kodu satır satır incelendi (Bölüm 1.3), her `if/else` ve koşul listelendi,
şablondaki iskelet (`AccountServiceWhiteBoxTest`) dolduruldu ve kapsanmayan dallar için test eklendi
(`src/test/java/.../whitebox/`, WB-01 … WB-24). Zamana bağlı kural (G-6) için gün beklenmedi:
`TransactionRepository` ile zaman damgası **dün** olan bir işlem kaydı hazırlandı (başlangıç durumunu veriyle kontrol etmek).

![JaCoCo service paketi](img/jacoco-service.png)

- **Branch Coverage (service paketi):** **%100 (52/52 dal)** · tüm proje: %98 (55/56)
- **Statement Coverage (service paketi):** satır %100 (132/132), komut %100 (671/671) · tüm proje komut %90 (1.231/1.353)
- Ham veri: [docs/kapsama/jacoco.csv](kapsama/jacoco.csv) · genel görünüm: [img/jacoco-genel.png](img/jacoco-genel.png)
- Kapsama `@hata` dahil bütün testlerin birleşimidir (CI'daki gibi: önce `-DexcludedGroups=hata`, sonra `-Dgroups=hata`).

| Metot | Dal (koşul) | Test Metodu | Kapsandı mı? |
|---|---|---|---|
| `createAccount` | `ownerName == null \|\| isBlank()` → MC/DC: null / "   " / "Ali" | `createAccount_adKosulu_mcdc` (WB-11), EP-02 | ✔ |
| `createAccount` | `!STANDARD && !PREMIUM` | `createAccount_turKosulu` (WB-12), EP-03 | ✔ |
| `createAccount` | `initialBalance != null ? … : 0.0` | `createAccount_baslangicBakiyesiNull_sifir` (WB-13), EP-05 | ✔ |
| `getAccount` / `findAccount` | `orElseThrow` (bulunamadı) | `sorgular_bulunanVeBulunamayan` (WB-19), EP-09 | ✔ |
| `deposit` | `amount == null \|\| amount < 0` | `deposit_nullVePremiumLimit` (WB-14), KK-03, KK-02 (0 geçiyor → H-05) | ✔ |
| `requireActive` | `status != ACTIVE` | KK-04, KK-05, `calculateInterest_dondurulmusHesap_reddedilmeli` (WB-04) | ✔ |
| `checkDepositLimit` | `PREMIUM ? 50.000 : 10.000` · `amount > limit` | WB-14, KK-08, KK-09 | ✔ |
| `withdraw` | `amount == null \|\| amount <= 0` | `withdraw_gecersizTutarVeOlmayanHesap` (WB-15) | ✔ |
| `ensureSufficientBalance` | `amount >= bakiye` | KK-10 (tam bakiye → H-06), KK-11 | ✔ |
| `checkDailyWithdrawalLimit` | `PREMIUM` dalı: `total >= 20.000` | `withdraw_gunlukLimitKontrol_premium` (WB-06 → H-07), `withdraw_premiumLimitAsimi_reddedilmeli` (WB-07) | ✔ |
| `checkDailyWithdrawalLimit` | `else if total > 5.000` | `withdraw_gunlukLimitKontrol_standart` (WB-05) | ✔ |
| `getDailyWithdrawalTotal` | tip + durum filtresi (WITHDRAWAL, SUCCESS) | WB-09 (FAILED sayılmaz), WB-10 (transfer sayılmaz), WB-22 | ✔ |
| `getDailyWithdrawalTotal` | **tarih filtresi yok** | `withdraw_dunkuCekim_bugunkuLimiteSayilmamali` (WB-08), `gunlukCekimToplami_dunkuCekimDahilEdilmemeli` (WB-23) → **H-15** | ✔ |
| `transfer` | `amount == null \|\| amount <= 0` · `kaynak bakiye < amount` | `transfer_tutarVeBakiyeDallari` (WB-16) | ✔ |
| `validateTransferParties` | `source != ACTIVE` | KK-18, `transfer_kaynakKapaliVeOlmayanHedef` (WB-17) | ✔ |
| `freezeAccount` | `status == CLOSED` | KK-15, KK-12 | ✔ |
| `unfreezeAccount` | `status != FROZEN` | `unfreeze_aktifHesap_reddedilmeli` (WB-18), KK-13 | ✔ |
| `closeAccount` | `status == CLOSED` | KK-15, KK-14, KK-16 | ✔ |
| `calculateInterest` | `PREMIUM ? 5 : 3` | `calculateInterest_premiumHesap_dogruFaiz` (WB-02), `calculateInterest_standartHesap_dogruFaiz` (WB-01) → H-04, WB-03 | ✔ |
| `TransactionService.record` / `getHistory` | balanceAfter, azalan sıra | WB-20, WB-21 | ✔ |
| `TransactionService.summarize` (TDD) | `tip && SUCCESS` | TDD-01 … TDD-05, `summarize_basarisizKayit_toplamaGirmez` (WB-24) | ✔ |

**Kapsanamayan dal:** `service` paketinde yok. Proje genelinde kalan 1 dal `exception` paketindedir (`GlobalExceptionHandler`,
Spring'in kendi hata türleri için olan kol); hedef `service` paketi olduğu için ayrıca test yazılmadı.
**Kapsama ≠ doğruluk:** `getDailyWithdrawalTotal` %100 kapsanıyordu ama içinde olmayan bir kontrolü (tarih filtresi)
kapsama ölçemez. H-15 ancak kod okunup gereksinimle karşılaştırılınca bulundu.

## 4. TDD Uygulaması

- **Özellik:** Hesap özeti, `GET /api/accounts/{accountNumber}/summary`: toplam yatırılan, toplam çekilen, işlem sayısı
  (ödev rehberinde önerilen ilk özellik). Mini gereksinim (S-1 … S-8): [docs/tdd/OZELLIK.md](tdd/OZELLIK.md).
  Test: `integration/HesapOzetiTest` (TDD-01 … TDD-05).
- **Kırmızı (Red):** Önce 5 test yazıldı, kod yoktu. 5/5 kırmızı: `Status expected:<200> but was:<404>` (adres yok),
  TDD-04'te mesaj `No static resource ...`. Çıktı: [docs/tdd/kirmizi-cikti.txt](tdd/kirmizi-cikti.txt)
- **Yeşil (Green):** Testi geçiren en küçük kod: hesaplama doğrudan `AccountController.getSummary` içinde bir döngüyle,
  sonuç `Map` olarak döndü. 5/5 yeşil.
- **Yeniden düzenleme (Refactor):** Davranış değişmeden hesaplama `TransactionService.summarize`'a taşındı (stream +
  yardımcı metot), varlık kontrolü `AccountService.getSummary`'ye (404), `Map` yerine tip güvenli `AccountSummary`
  kaydı (record) kullanıldı. Controller tek satır. Bütün takım yeşil kaldı.
- **Tasarım kararı:** Testlerde reddedilen deneme kullanılmadı; çünkü uygulama FAILED kaydı oluşturmuyor (H-03) ve yeni
  özelliğin testi mevcut bir kasıtlı hataya takılmamalı. Kasıtlı hata düzeltmek TDD sayılmadığı için yeni bir özellik seçildi.
- **İlgili commit'ler:**

| Adım | Commit | Mesaj |
|---|---|---|
| 🔴 | `171fb1e` | test(red): hesap özeti için başarısız test |
| 🟢 | `4deefc3` | feat(green): hesap özeti endpoint'i |
| 🔵 | `e5acacb` | refactor: özet hesaplamasını TransactionService'e taşı |

_Not:_ Şablon gelmeden önce aynı özellik kendi referans API'mizde de TDD ile yapılmıştı (`5df5a1e`, `0abffa0`, `444d8de`).
Şablon birleştirilince döngü hocanın kodu üzerinde baştan tekrarlandı.

## 5. BDD Senaryoları

Türkçe Gherkin (`# language: tr`), iş dili. Konum: `src/test/resources/features/`, adımlar `tr.edu.sakarya.bil002.bdd`
(`OrtakAdimlar`, `ParaIslemleriAdimlari`, `TransferAdimlari`, `HesapYonetimiAdimlari`, senaryo hafızası `SenaryoBaglami`).
Koşucu şablondaki `CucumberRunnerTest`; `CucumberSpringConfiguration` uygulamayı gerçek sunucu olarak (RANDOM_PORT) açar,
adımlar API'yi HTTP ile çağırır. Hata yakalayan senaryolar `@hata` etiketli (senaryo ya da Examples bloğu düzeyinde).

| Feature Dosyası | Senaryo Sayısı | Açıklama | Sonuç |
|---|---|---|---|
| `hesap_acma.feature` | 3 (1 Senaryo taslağı, 3 örnek) | Geçerli açma, geçersiz tür (taslak), negatif bakiye `@hata` | 1 ✘ (H-02), diğerleri ✔ |
| `para_yatirma.feature` | 5 (Geçmiş + 1 taslak, 3 örnek) | Yatırma, limit sınırları (taslak), 0 TL `@hata`, FAILED kayıt `@hata`, FROZEN hesap | 2 ✘ (H-05, H-03) |
| `para_cekme.feature` | 5 (1 taslak, 3 örnek) | Çekme, tamamını çekme `@hata`, bakiye üstü, günlük limit (taslak), FROZEN `@hata` | 2 ✘ (H-06, H-10) |
| `transfer.feature` | 5 (Geçmiş ile) | Transfer, yetersiz bakiye, olmayan hesap, aynı hesap `@hata`, FROZEN hedef `@hata` | 2 ✘ (H-12, H-11) |
| `hesap_durumu.feature` | 5 | Dondurma, çözme, tekrar dondurma `@hata`, kapatma + tekrar açılamama, bakiyeli kapatma `@hata` | 2 ✘ (H-09, H-08) |
| `faiz.feature` | 2 (1 taslak, 2 Examples bloğu) | Belgedeki faiz tablosu (kuruşlu örnekler `@hata`), FROZEN hesaba faiz | 3 ✘ (H-04) |
| **Toplam (örnek hariç)** | **6 dosya, 25 senaryo, 34 koşum** | | `@hata` dışı 22/22 ✔ · `@hata` 12/12 ✘ |
| `ornek_senaryo.feature` (şablonun örneği) | 2 | Şablondaki örnek, `ParaYatirmaAdimlari` ile | 2/2 ✔ (sayıya katılmadı) |

## 6. Entegrasyon ve API Testleri

### 6.1 MockMvc

**MockMvc** (`AccountControllerIntegrationTest` şablon iskeleti dahil, `TransactionControllerIntegrationTest`): **28 test**
(MVC-xx). 12 endpoint'in hepsi için en az bir başarılı ve bir hatalı istek; durum kodu ve JSON gövdesi (§7 hata biçimi
dahil) doğrulanır (`GET /api/accounts` hariç: gereksinim bu uç nokta için bir hata durumu tanımlamıyor, liste her zaman
200 döner; bu yüzden yalnızca başarılı istek test edildi). Hata yakalayan doğrulamalar ayrı metotlarda: 21 ✔, 7 `@hata` ✘
(`getAccount_bulunamayan_404Donmeli` H-01, MVC-02 H-02, MVC-13 H-04, MVC-23 H-09, MVC-26 H-08, MVC-15c H-11, MVC-16 H-12).

### 6.2 Postman

**Postman** (`docs/postman/bankaccount.postman_collection.json`, 28 istek, her istekte `pm.test`, hesap numarası
`hesapNo`/`hedefNo`/`sifirNo` ortam değişkenleriyle taşınır). Ödevin istediği gibi **canlı servise** (25.11.2026) ve şablon
gelince yerelde de newman ile koşuldu: [canlı özet](postman/sonuclar/canli-ozet.md) · [yerel özet](postman/sonuclar/yerel-ozet.md).
İki ortamda kırmızı istekler birebir aynı (API-04, 07, 13, 16, 23, 26). İki ortam için iki Postman Environment kullanılır
(`baseUrl` = `http://localhost:8080` / `https://lab.mykucukkara.com/s/<token>`); token içerdiği için ortam dosyaları repoya konmadı.

| Test ID | Metot | Endpoint | Beklenen Kod | Gerçekleşen Kod (yerel = canlı) | Sonuç |
|---|---|---|---|---|---|
| API-01 | POST | /api/accounts (geçerli) | 201 | 201 | ✔ |
| API-02 | POST | /api/accounts (bakiye yok) | 201 | 201 | ✔ |
| API-03 | POST | /api/accounts (tür "standard") | 400 | 400 | ✔ |
| API-04 | POST | /api/accounts (negatif bakiye) | 400 | 201 | ✘ H-02 |
| API-05 | GET | /api/accounts | 200 | 200 | ✔ |
| API-06 | GET | /api/accounts/{no} | 200 | 200 | ✔ |
| API-07 | GET | /api/accounts/{olmayan} | 404 | 200 | ✘ H-01 |
| API-08 | POST | /api/accounts/{no}/deposit | 200 | 200 | ✔ |
| API-09 | POST | /api/accounts/{no}/deposit (negatif) | 400 | 400 | ✔ |
| API-10 | POST | /api/accounts/{no}/deposit (bozuk JSON) | 400 | 400 | ✔ |
| API-11 | POST | /api/accounts/{no}/withdraw | 200 | 200 | ✔ |
| API-12 | POST | /api/accounts/{no}/withdraw (yetersiz) | 422 | 422 | ✔ |
| API-13 | POST | /api/accounts/{no}/interest | 200, 1303,25 | 200, 1303,00 | ✘ H-04 |
| API-14 | POST | /api/accounts/{olmayan}/interest | 404 | 404 | ✔ |
| API-15 | POST | /api/transactions/transfer | 200 | 200 | ✔ |
| API-16 | POST | /api/transactions/transfer (aynı hesap) | 400 | 200 | ✘ H-12 |
| API-17 | POST | /api/transactions/transfer (eksik alan) | 400 | 400 | ✔ |
| API-18 | GET | /api/accounts/{no}/transactions | 200 | 200 | ✔ |
| API-19 | GET | /api/accounts/{olmayan}/transactions | 404 | 404 | ✔ |
| API-20 | GET | /api/transactions/{no} | 200 | 200 | ✔ |
| API-21 | GET | /api/transactions/{olmayan} | 404 | 404 | ✔ |
| API-22 | POST | /api/accounts/{no}/freeze | 200 | 200 | ✔ |
| API-23 | POST | /api/accounts/{no}/freeze (zaten FROZEN) | 409 | 200 | ✘ H-09 |
| API-24 | POST | /api/accounts/{no}/unfreeze | 200 | 200 | ✔ |
| API-25 | POST | /api/accounts/{no}/unfreeze (ACTIVE) | 409 | 409 | ✔ |
| API-26 | POST | /api/accounts/{no}/close (bakiyeli) | 409 | 200 | ✘ H-08 |
| API-27 | POST | /api/accounts/{no}/close (bakiye 0, yeni hesap) | 200 | 200 | ✔ |
| API-28 | POST | /api/accounts/{olmayan}/close | 404 | 404 | ✔ |

Sonuç: 22 ✔, 6 ✘ (yerelde ve canlıda aynı). Hepsi kara kutu testlerinin bulduğu hatalarla aynı. **Hata maskeleme düzeltmesi:**
API-27'nin ilk sürümü 100 TL'lik hesaptan önce tam bakiyeyi çekip sonra kapatıyordu. Uygulamada çekim H-06 yüzünden
reddediliyor, bakiyeli kapatma da H-08 yüzünden kabul edildiği için test **yanlış sebeple yeşildi** (25.11 canlı koşumu bu eski
sürümle yapıldı). İstek, bakiyesi gerçekten 0 olan yeni bir hesapla çalışacak şekilde düzeltildi ve yerelde yeniden koşuldu.

### 6.3 Canlı Servis Kabul ve Keşif Testi (ödev 5.9)

Canlı servise (`https://lab.mykucukkara.com`, öğrenciye özel örnek) yalnızca API üzerinden erişilerek gereksinimlere uyup
uymadığı sistematik biçimde denendi. Her senaryoda yeni hesap açıldı. Token hiçbir dosyada yok: JUnit için ortam değişkeni
(`BIL002_TOKEN`), Postman için Environment, JMeter için komut satırı parametresi.

| Ne koşuldu (25.11.2026) | Nasıl | Sonuç |
|---|---|---|
| O günkü HTTP tabanlı JUnit takımı (EP, BVA, KT, ST-01…23, EZ, duman) | `mvnw test -Dhedef=canli` (aynı testler, adres canlı) | 112 test: 86 ✔, **26 `@hata` ✘**. Ayrıntı: [docs/canli/canli-kosum-25-11-2026.md](canli/canli-kosum-25-11-2026.md) |
| Postman koleksiyonu | newman, canlı Environment | 6 ✘ (H-01, H-02, H-04, H-08, H-09, H-12) |
| JMeter yük ve eşzamanlılık | S1, S2, S3 + tutarlılık kontrolleri | H-13, H-14 (Bölüm 7) |

**Canlıda koşulmayanlar (dürüstlük notu):** BDD senaryoları, servis katmanı testleri (KK, beyaz kutu), MockMvc ve TDD testleri
canlı koşumdan sonra yazıldı ya da doğası gereği yereldir (MockMvc ve servis testleri uygulamanın içinden çalışır); bunlar
yalnızca yerelde koşuldu. BDD adımları HTTP ile çalıştığı için canlıya da koşulabilir (`-Dhedef=canli`).

**Bulgular:** Canlıda sapan her davranış Bölüm 9'da kanıtlı bir hata kaydı olarak yer alıyor (H-01 … H-14). Şablon gelince
aynı testler hocanın koduna karşı yerelde koşuldu: canlıda kırmızı olan her test yerelde de kırmızı, yeşil olanlar yeşil.
Canlı Servis Rehberi'nin dediği gibi ("çalıştığınız kod ile sunucudaki kod aynıdır") iki ortamın davranışı aynı çıktı.

**Yalnızca canlı servis / eşzamanlılık altında bulunanlar:** H-13 ve H-14 yalnızca eşzamanlı yük altında görünüyor (tek
istekle üretilemiyor). Canlı servise özgü bir gözlem: sunucu saati **UTC** (G-6'ya göre canlıda "gün" 03:00 TR'de değişir);
bu yüzden günlük limitin sıfırlanması (H-15) canlıda kara kutuyla görülemedi, beyaz kutuda yerelde kanıtlandı.

**Yeniden koşmak için (öğrenci, portalda örneği başlattıktan sonra; token hiçbir dosyaya yazılmaz):**

```powershell
$env:BIL002_TOKEN="<token>"; .\mvnw.cmd test -Dgroups=hata -Dhedef=canli
```

## 7. Performans Testi Sonuçları

JMeter 5.6.3, komut satırından (`performans/bankaccount-yuk-testi.jmx`). Ödevin istediği gibi yük testi **canlı servise karşı**
yapıldı (25.11.2026, token `-J` parametresiyle verildi, dosyaya yazılmadı). Şablon gelince aynı plan hocanın koduna karşı
yerelde de koşuldu. Sonuçlar ve yorum: [performans/sonuclar/OZET.md](../performans/sonuclar/OZET.md) · canlı:
`performans/sonuclar/canli-25-11/` · yerel: `performans/sonuclar/yerel/` (her birinde `sonuc.csv` + `html/index.html` + `dashboard.png`).

![JMeter canlı](../performans/sonuclar/canli-25-11/dashboard.png)

### 7.1 Canlı servis (ana sonuç)

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---|---|---|---|---|---|
| S1 yatırma (1 TL) + bakiye sorgulama, 60 sn | 50 | 779 | 1.308 | 43,1 (21,2 + 21,9) | 0,00 |
| S2 karşılıklı transfer (10 TL), 30 sn | 20 | 989 | 3.263 | 15,7 (8,2 + 7,5) | 2,10 |
| S3 hesap açma (20 × 10) | 20 | 608 | 1.291 | 15,6 | 0,00 |

| Kontrol (tearDown, JSR223 Groovy) | Beklenen | Gerçekleşen | Sonuç |
|---|---|---|---|
| S1: son bakiye = başarılı yatırma × 1 TL | 1.447 TL | **1.324 TL** (123 TL kayıp; 1.447 SUCCESS kayıt var, 112 kayıt grubu aynı `balanceAfter`'ı taşıyor) | ✘ H-13 |
| S2: transferler 200 dönmeli, A + B = 20.000 | 0 × 500, 20.000 | **11 transfer 500** (525'ten). Bu koşumda toplam korundu (KONTROL S2b ✔); toplamın bozulduğu canlıda JUnit EZ-02 ile görüldü (iki doğrulaması da kırmızı, `docs/canli/`) | ✘ H-14 |
| S3: 200 hesabın numarası benzersiz | 200 | 200 benzersiz, biçim hatası yok | ✔ |

_Throughput, iki tabloda da JMeter'ın `html/statistics.json` dosyasındaki etiket throughput'larının senaryo içindeki toplamıdır. Canlı toplam: 3.598 istek, %0,33 hata, 30,3 istek/sn._

### 7.2 Yerel (hocanın kodu, karşılaştırma)

| Senaryo | Kullanıcı Sayısı | Ort. Yanıt Süresi (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---|---|---|---|---|---|
| S1 yatırma (1 TL) + bakiye sorgulama, 60 sn | 50 | 3,1 | 5 | 218 (109 + 109) | 0,00 |
| S2 karşılıklı transfer (10 TL), 30 sn | 20 | 3,7 | 6 | 166 (83 + 83) | 9,83 |
| S3 hesap açma (20 × 10) | 20 | 1,8 | 3 | 103,8 | 0,00 |

Toplam: 18.194 istek, ortalama 3,2 ms, 197,3 istek/sn, %2,69 hata.

Tutarlılık: S1 6.529 başarılı yatırma → bakiye **3.280 TL** (H-13) · S2 4.955 transferden **487'si 500**, toplam 20.000 yerine
**19.870** (H-14) · S3 200 benzersiz ✔. Uygulama logunda 500'lerin sebebi: `CannotAcquireLockException: Deadlock detected`.

### 7.3 Yorum

- **Darboğaz:** Canlıda 50 eşzamanlı kullanıcıda ortalama ~0,8 sn, p90 ~1,3 sn; paylaşılan bir sunucu için kabul edilebilir
  ama "hızlı" değil. En yavaş işlem transfer (p90 3,3 sn): iki hesabın birlikte güncellendiği tek işlem bu, 500 hatalarının
  hepsi de burada. Ortalama tek başına yanıltıcı olurdu, o yüzden p90'a baktık. Yerelde aynı istekler 3 ms sürüyor: canlıdaki
  süre büyük ölçüde ağ ve paylaşılan sunucu kaynaklı, uygulamanın kendisi darboğaz değil.
- **Eşzamanlılık hataya yol açtı mı? Evet, en ciddi iki hata sadece yük altında görüldü (iki ortamda da):**
  - **H-13:** Bakiye kilitsiz "oku → topla → yaz" ile güncelleniyor. Aynı anda gelen iki istek aynı eski bakiyeyi okuyunca
    birinin yazdığı kayboluyor (kayıp güncelleme, *lost update*). Her istek 200 döndüğü için dışarıdan fark edilmiyor.
  - **H-14:** Eşzamanlı transferlerde toplam bakiye korunmuyor (G-5) ve geçerli transferler reddediliyor: A→B ve B→A
    transferleri iki hesabı ters sırada kilitleyince veritabanı kilitlenme (*deadlock*) görüp işlemi geri alıyor, istemci
    500 alıyor.
- Yerelde hata oranı daha yüksek (%9,8'e karşı %2,1), çünkü istekler çok daha hızlı geldiği için çakışma ihtimali artıyor.
- Tek tek isteklerle yapılan hiçbir fonksiyonel test bunları bulamazdı. Aynı iki hata JUnit'te `EszamanlilikTest`
  (EZ-01, EZ-02) ile de tekrarlanabilir biçimde yakalandı.

**Çalıştırma:** canlı `-Jprotocol=https -Jhost=lab.mykucukkara.com -Jport=443 -Jonek=/s/<TOKEN>`; yerel parametresiz
(varsayılan `http://localhost:8080`).

## 8. CI/CD Pipeline

`.github/workflows/ci.yml` (şablondaki **BIL002 CI Pipeline**): main/develop'a her push'ta ve PR'da çalışır. Şablondaki
adımlar aynen korundu, sona iki adım eklendi.

| Adım | Ne yapar? | Kırmızı olursa |
|---|---|---|
| Checkstyle kontrolü | `mvn checkstyle:check` | Pipeline durur |
| Derleme | `mvn compile` | Pipeline durur |
| Testleri çalıştır | `mvn test -DexcludedGroups=hata` (JUnit + Cucumber) | Pipeline durur (**zorunlu yeşil**) |
| Bulunan hata testlerini çalıştır (@hata) | `mvn test -Dgroups=hata` | Pipeline'ı bozmaz (`continue-on-error`), kırmızı beklenir |
| Bulunan hata testlerinin özeti | Summary sayfasına toplam / kırmızı sayısı | — |
| JaCoCo raporu + artifact'lar | JaCoCo, Surefire XML (+ Cucumber HTML), Checkstyle raporu | — |
| **EK:** PMD statik analiz + rapor | `mvn pmd:pmd`, `pmd-report` artifact'ı | Pipeline'ı bozmaz (bilgi amaçlı) |

![CI](img/ci-pipeline.png)

Ekran görüntüsü: commit `6e835db`, çalışma #18, durum **Success**, 4 artifact (checkstyle, jacoco, pmd, surefire). "Annotations:
1 error / Process completed with exit code 1" notu, `continue-on-error` ile çalışan **@hata adımından** gelir: o adımda
testlerin kırmızı olması beklenir ve pipeline'ı bozmaz.

Son commit'te pipeline yeşil. Summary sayfasındaki `@hata` özeti (çalışma #20, commit `c7ba224`; CI'daki "Bulunan hata
testlerinin özeti" adımının `GITHUB_STEP_SUMMARY`'ye yazdığı metin, adımın logundaki `@hata testleri: toplam=67, kirmizi=56`
satırıyla aynı):

> **Bulunan hata testleri (@hata)**
> - Toplam: **67**
> - Hatayı yakalayan (kırmızı): **56**
> - Geçen (hata artık yakalanmıyor olabilir): **11**

_Summary bloğu GitHub'da yalnızca giriş yapmış kullanıcılara görünüyor; ekran görüntüsü giriş yapılarak eklenebilir._
"Geçen 11" bir eksik değil: bunlar parametreli BVA/EP tablolarında `@hata` etiketli metodun doğru çalışan satırlarıdır
(etiket metoda konduğu için tablonun bütün satırlarına geçer).

## 9. Bulunan Hatalar

Bütün hatalar hocanın kodunda (şablon, yerel) testle kanıtlandı. H-01 … H-14 şablon gelmeden önce canlı serviste de aynı
testlerle bulunmuştu; H-15 şablon kodu üzerindeki beyaz kutu çalışmasında bulundu.

| Hata No | Açıklama | Hangi Teknikle Bulundu | Etki Seviyesi |
|---|---|---|---|
| H-01 | Olmayan hesap sorgusu 404 yerine 200 ve boş gövde döndürüyor | API (duman, MockMvc), EP, Postman | Orta |
| H-02 | Negatif başlangıç bakiyesiyle hesap açılabiliyor | EP, BVA, BDD, MockMvc, Postman | Yüksek |
| H-03 | Reddedilen yatırma/çekme denemeleri FAILED olarak kaydedilmiyor | EP, BDD | Düşük |
| H-04 | Aylık faiz tam liraya aşağı kesiliyor (kuruşlar kayboluyor) | EP, BVA, beyaz kutu, BDD, MockMvc, Postman | Kritik |
| H-05 | 0 TL yatırma kabul ediliyor | EP, BVA, BDD | Orta |
| H-06 | Bakiyenin tamamı çekilemiyor | BVA, BDD | Orta |
| H-07 | PREMIUM hesapta günlük toplam tam 20.000 TL çekilemiyor | BVA, beyaz kutu | Orta |
| H-08 | Bakiyesi olan hesap kapatılabiliyor | Durum geçiş, BDD, MockMvc, Postman | Kritik |
| H-09 | Zaten FROZEN olan hesap tekrar dondurulabiliyor | Durum geçiş, BDD, MockMvc, Postman | Orta |
| H-10 | FROZEN / CLOSED hesaptan para çekilebiliyor | Durum geçiş, BDD, kod incelemesi | Yüksek |
| H-11 | FROZEN / CLOSED hedef hesaba transfer yapılabiliyor | Karar tablosu, durum geçiş, BDD, MockMvc, statik analiz (PMD ipucu) | Yüksek |
| H-12 | Aynı hesaba transfer kabul ediliyor | Karar tablosu, BDD, MockMvc, Postman | Yüksek |
| H-13 | Eşzamanlı yatırmalarda kayıp güncelleme (para kayboluyor) | Performans (JMeter), eşzamanlılık | Kritik |
| H-14 | Eşzamanlı transferlerde toplam bakiye korunmuyor, geçerli transferler 500 ile reddediliyor | Performans (JMeter), eşzamanlılık | Kritik |
| H-15 | Günlük çekim limitine önceki günlerin çekimleri de sayılıyor (limit her gün sıfırlanmıyor) | Beyaz kutu (kod incelemesi + veriyle zaman kontrolü) | Yüksek |

> "Sadece canlıda / yük altında mı?" sütunu: H-01 … H-12 ve H-15 **hayır** (yerelde de, canlıda da tek istekle üretiliyor);
> H-13 ve H-14 **evet, yalnızca eşzamanlı yük altında** (canlıda ve yerelde).
>
> **Etki seviyeleri** ödev tanımına göre verildi: Kritik = para kaybı / yanlış bakiye (H-04, H-13, H-14; H-08'de R-7.2'nin kendisi
> "müşterinin parası kaybolmamalıdır" dediği için Kritik), Yüksek = yasaklı işleme izin (H-02, H-10, H-11, H-12, H-15'te "Her gün limit sıfırlanır" kuralı
> atlanıyor ve izinli çekim kalıcı olarak engelleniyor), Orta = sınırda yanlış davranış / yanlış hata kodu, Düşük = kayıt eksiği.

### H-01: Olmayan hesap sorgusu 404 yerine 200 dönüyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-10.2 ("Hesap mevcut değilse 404 Not Found döner"), §7, G-3 |
| Yeniden üretme | `GET /api/accounts/9999999999` (var olmayan numara) |
| Beklenen / Gerçekleşen | 404 + §7 JSON hata gövdesi / 200 OK, boş gövde (0 bayt). Aynı numarayla `deposit` ve `transactions` doğru şekilde 404 veriyor. Kodda: `AccountController.getAccount` → `orElse(ResponseEntity.ok(null))` |
| Yakalayan test | `ApiDumanTest.duman04_olmayanHesap404`, `DenklikSinifiTest.ep14_olmayanHesapSorgu_404`, `AccountControllerIntegrationTest.getAccount_bulunamayan_404Donmeli`, Postman API-07 |
| Teknik / Etki | API duman testi, EP, MockMvc / Orta (yanlış hata kodu) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-02: Negatif başlangıç bakiyesiyle hesap açılabiliyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-1.4 ("initialBalance negatif ise reddedilir") |
| Yeniden üretme | `POST /api/accounts` `{"ownerName":"Ali","accountType":"STANDARD","initialBalance":-100}` |
| Beklenen / Gerçekleşen | 400 / 201, hesap −100 TL bakiyeyle ACTIVE açılıyor. Sınır değer −0,01 de kabul ediliyor |
| Yakalayan test | `DenklikSinifiTest.ep06_negatifBaslangicBakiyesi_reddedilmeli`, `SinirDegerTest.bva07_baslangicBakiyesiSiniri[-0,01]`, `AccountControllerIntegrationTest.api02_hesapAc_negatifBakiye_400`, `hesap_acma.feature` "Negatif başlangıç bakiyesiyle hesap açılamaz", Postman API-04 |
| Teknik / Etki | EP, BVA, BDD / Yüksek (iş kuralı atlanıyor) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-03: Reddedilen yatırma/çekme FAILED olarak kaydedilmiyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-2.7, R-3.8, §6 (reddedilen denemede DEPOSIT/WITHDRAWAL + FAILED kaydı, balanceAfter = değişmemiş bakiye) |
| Yeniden üretme | 1000 TL'lik hesaba `deposit -100` (400) ya da `withdraw -100` (400), sonra `GET .../transactions` |
| Beklenen / Gerçekleşen | 1 adet FAILED kaydı / kayıt yok. Limit aşımı (422) redlerinde de kayıt yok. Kodda `TransactionService.record` her zaman SUCCESS yazıyor |
| Yakalayan test | `DenklikSinifiTest.ep08_negatifYatirma_reddedilmeli`, `ep11_negatifCekme_reddedilmeli`, `para_yatirma.feature` "Reddedilen yatırma denemesi kayıt altına alınır" |
| Teknik / Etki | EP, BDD / Düşük (kayıt eksiği) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-04: Aylık faiz tam liraya aşağı kesiliyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-8.3 (faiz kuruşa, 2 ondalık, yarım yukarı yuvarlanır) ve belgedeki örnek tablo, R-8.5 |
| Yeniden üretme | STANDARD 1.000 TL hesaba `POST .../interest` |
| Beklenen / Gerçekleşen | 1.002,50 / **1.002,00**. PREMIUM 1.000 → 1.004,17 / 1.004,00 · PREMIUM 2.500,50 → 2.510,92 / 2.510,50 · INTEREST kaydı 4,17 / 4,00 · 0,005 sınırı 0,01 / 0,00. Kodda bakiye `longValue()` ile tam sayıya çevrilip tam sayı bölmesi yapılıyor |
| Yakalayan test | `DenklikSinifiTest.ep15_faizOrnekTablosu` (3 satır), `ep16_faizKaydi_olusmali`, `SinirDegerTest.bva10_faizYuvarlamaSiniri`, `AccountServiceWhiteBoxTest.calculateInterest_standartHesap_dogruFaiz` / `_premiumHesap_dogruFaiz`, `AccountControllerIntegrationTest.api13_faiz_kurusluSonuc_200`, `faiz.feature` "Kuruşlu sonuçlar", Postman API-13 |
| Teknik / Etki | EP, BVA, beyaz kutu, BDD / **Kritik** (yanlış bakiye, müşteri faiz kaybediyor) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-05: 0 TL yatırma kabul ediliyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-2.2 ("amount <= 0 (0 dahil) reddedilir") |
| Yeniden üretme | `deposit {"amount":0}` |
| Beklenen / Gerçekleşen | 400 / 200. Negatif tutar doğru reddediliyor; kodda koşul `amount < 0` (olması gereken `<= 0`). Çekimde 0 doğru reddediliyor (BVA-09 ✔) |
| Yakalayan test | `AccountServiceBlackBoxTest.deposit_sifirMiktar_reddedilmeli`, `deposit_sifirTL_sinirDegeri`, `SinirDegerTest.bva01_yatirmaAltSinir[0,00]`, `para_yatirma.feature` "Sıfır TL yatırılamaz" |
| Teknik / Etki | EP, BVA, BDD / Orta (sınırda yanlış davranış) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-06: Bakiyenin tamamı çekilemiyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-3.4 ("amount <= bakiye ... Bakiyenin tamamı çekilebilir") |
| Yeniden üretme | 1.000 TL bakiyeli hesaptan `withdraw 1000` |
| Beklenen / Gerçekleşen | 200, bakiye 0 / 422 "Yetersiz bakiye". 999,99 kabul, 1.000,01 red → sınır kaymış (kodda `amount >= bakiye` → red). Transferde tam bakiye doğru kabul ediliyor (BVA-08 ✔) |
| Yakalayan test | `AccountServiceBlackBoxTest.withdraw_tamBakiye_cekilebilmeli`, `SinirDegerTest.bva04_cekimBakiyeSiniri[1000,00]`, `para_cekme.feature` "Bakiyenin tamamı çekilebilir" |
| Teknik / Etki | BVA, BDD / Orta (sınırda yanlış davranış) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-07: PREMIUM hesapta günlük toplam tam 20.000 TL çekilemiyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-3.5, Bölüm 3 ("PREMIUM hesaptan bir gün içinde toplam tam 20.000,00 TL çekilebilir") |
| Yeniden üretme | 30.000 TL PREMIUM hesaptan aynı gün `withdraw 15000`, sonra `withdraw 5000` |
| Beklenen / Gerçekleşen | 200 / 422 "Günlük çekim limiti aşıldı". STANDARD'da tam 5.000 doğru kabul ediliyor (BVA-05 ✔); kodda yalnızca PREMIUM dalında `>=` kullanılmış |
| Yakalayan test | `SinirDegerTest.bva06_premiumGunlukLimit[20.000,00]`, `AccountServiceWhiteBoxTest.withdraw_gunlukLimitKontrol_premium` |
| Teknik / Etki | BVA, beyaz kutu / Orta |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-08: Bakiyesi olan hesap kapatılabiliyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-7.2 ("Bakiye tam olarak 0 olmalıdır. Bakiyesi olan hesap kapatılamaz") |
| Yeniden üretme | 100 TL bakiyeli hesaba `POST .../close` |
| Beklenen / Gerçekleşen | 409, durum ACTIVE / 200, CLOSED; 100 TL kapalı hesapta kalıyor. 0,01 TL ve FROZEN hesapta da aynı |
| Yakalayan test | `DurumGecisTest.st04_bakiyeliAktifHesapKapatma_reddedilmeli`, `st08_bakiyeliDondurulmusHesapKapatma_reddedilmeli`, `AccountControllerIntegrationTest.api26_kapatma_bakiyeli_409`, `hesap_durumu.feature` "Bakiyesi olan hesap kapatılamaz", Postman API-26 |
| Teknik / Etki | Durum geçiş, BDD / **Kritik** (müşterinin parası kapalı hesapta kalıyor) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-09: Zaten FROZEN olan hesap tekrar dondurulabiliyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-5.1, §4.2 ("FROZEN + freezeAccount → Reddedilir (zaten dondurulmuş)") |
| Yeniden üretme | Hesabı `freeze`, sonra tekrar `freeze` |
| Beklenen / Gerçekleşen | 409 / 200 (durum FROZEN kalıyor) |
| Yakalayan test | `DurumGecisTest.st05_dondurulmusHesabiTekrarDondurma_reddedilmeli`, `AccountControllerIntegrationTest.api23_dondurma_tekrar_409`, `hesap_durumu.feature` "Zaten dondurulmuş hesap tekrar dondurulamaz", Postman API-23 |
| Teknik / Etki | Durum geçiş (geçersiz geçiş) / Orta (yanlış hata kodu) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-10: FROZEN / CLOSED hesaptan para çekilebiliyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-3.3 ("FROZEN veya CLOSED hesaptan çekim reddedilir"), §4.3, §7 (409) |
| Yeniden üretme | (1) 100 TL hesabı `freeze` → `withdraw 10`. (2) 100 TL hesabı `close` (H-08 yüzünden kapanır) → `withdraw 10` |
| Beklenen / Gerçekleşen | 409, bakiye 100 / 200, bakiye 90. Kapalı hesapta da aynı: 200, bakiye 90, durum CLOSED. FROZEN hesaba yatırma, faiz ve transfer gönderme doğru reddediliyor; kodda `withdraw` içinde durum kontrolü (`requireActive`) yok |
| Yakalayan test | `DurumGecisTest.st13_dondurulmusHesaptanCekim_reddedilmeli`, `st24_bakiyeliKapaliHesaptanCekim_reddedilmeli`, `para_cekme.feature` "Dondurulmuş hesaptan para çekilemez" |
| Teknik / Etki | Durum geçiş (izin matrisi), BDD / Yüksek (yasak işleme izin) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-11: FROZEN / CLOSED hedef hesaba transfer yapılabiliyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-4.3 ("Her iki hesap da ACTIVE olmalıdır"), §4.3 (transfer alma ✘), R-7.4 |
| Yeniden üretme | Hedefi `freeze` (ya da bakiye 0 iken `close`) → aktif hesaptan ona `transfer 100` |
| Beklenen / Gerçekleşen | 409, iki bakiye aynı / 200; kaynak −100, hedef +100. Kapalı hesaba para giriyor. Kaynak FROZEN ise doğru reddediliyor → hedefin durumu kontrol edilmiyor (PMD: `validateTransferParties` içinde `target` kullanılmıyor) |
| Yakalayan test | `AccountServiceBlackBoxTest.transfer_hedefDondurulmus_reddedilmeli`, `KararTablosuTest.kt03_hedefDondurulmus_409`, `kt04_hedefKapali_409`, `DurumGecisTest.st15_dondurulmusHesabaTransfer_reddedilmeli`, `st20_kapaliHesabaTransfer_reddedilmeli`, `TransactionControllerIntegrationTest.api15c_transfer_409`, `transfer.feature` "Dondurulmuş hesaba transfer yapılamaz" |
| Teknik / Etki | Karar tablosu, durum geçiş, BDD, statik analiz / Yüksek |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-12: Aynı hesaba transfer kabul ediliyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-4.4 ("Bir hesaptan aynı hesaba transfer reddedilir"), §7 (400) |
| Yeniden üretme | `transfer {"fromAccount":X,"toAccount":X,"amount":100}` |
| Beklenen / Gerçekleşen | 400 / 200; net bakiye değişmiyor ama hesaba 2 TRANSFER/SUCCESS kaydı yazılıyor (giden + gelen) |
| Yakalayan test | `AccountServiceBlackBoxTest.transfer_ayniHesap_reddedilmeli`, `KararTablosuTest.kt06_ayniHesap_400`, `TransactionControllerIntegrationTest.api16_transfer_ayniHesap_400`, `transfer.feature` "Bir hesaptan kendisine transfer yapılamaz", Postman API-16 |
| Teknik / Etki | Karar tablosu, BDD / Yüksek (yasaklı işleme izin; net bakiye değişmese de hesaba 2 sahte TRANSFER kaydı yazılıyor) |
| Sadece canlıda / yük altında mı? | Hayır · yük gerekmiyor |

### H-13: Eşzamanlı yatırmalarda kayıp güncelleme
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | R-2.5 ("yeni bakiye = eski bakiye + amount"), R-2.6 |
| Yeniden üretme | Aynı hesaba aynı anda çok sayıda `deposit 1` (JMeter S1: 50 kullanıcı × 60 sn; JUnit EZ-01: 20 iş parçacığıyla 100 istek) |
| Beklenen / Gerçekleşen | Her 200 yanıtı bakiyeye yansımalı / JMeter: 6.529 başarılı yatırma, bakiye **3.280 TL** (3.249 TL kayıp). JUnit: 100 yanıtın hepsi 200, bakiye **13 TL** (sayılar koşumdan koşuma değişir, kırmızılık her seferinde tekrarlanır). Canlı (25.11): 1.447 yatırma → 1.324 TL. Neden: bakiye kilitsiz oku-değiştir-yaz ile güncelleniyor |
| Yakalayan test | `EszamanlilikTest.ez01_esZamanliYatirma_kayipGuncellemeOlmamali`, JMeter tearDown "KONTROL S1" |
| Teknik / Etki | Performans (JMeter), eşzamanlılık testi / **Kritik** (para kaybı) |
| Sadece canlıda / yük altında mı? | **Evet, yalnızca eşzamanlı yük altında** (yerelde ve canlıda). Tek tek isteklerde görünmüyor |

### H-14: Eşzamanlı transferlerde toplam bakiye korunmuyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | G-5 (atomiklik), R-4.6, §7 (500 yalnızca beklenmeyen durumda) |
| Yeniden üretme | İki hesap arasında aynı anda karşılıklı 10 TL transferler (JMeter S2: 20 kullanıcı × 30 sn; JUnit EZ-02: 60 paralel istek) |
| Beklenen / Gerçekleşen | Toplam sabit kalmalı (G-5), bakiyesi yeten geçerli transferler gerçekleşmeli (R-4.6) / **Asıl ihlal: toplam bozuluyor** (para yoktan var oluyor ya da kayboluyor): JMeter yerel 20.000 yerine **19.870**, JUnit 10.000 yerine **10.030**; canlıda EZ-02'nin toplam doğrulaması da kırmızı (`docs/canli/`). Ayrıca geçerli transferler reddediliyor: JMeter yerel 4.955 transferden **487'si 500**, canlıda 525'ten 11'i, JUnit 60'tan 24'ü. 500'ün sebebi uygulama logunda `CannotAcquireLockException: Deadlock detected` (iki hesap ters sırada kilitleniyor). Sayılar koşumdan koşuma değişir |
| Yakalayan test | `EszamanlilikTest.ez02_esZamanliTransfer_toplamKorunmali`, JMeter S2 + tearDown "KONTROL S2b" |
| Teknik / Etki | Performans (JMeter), eşzamanlılık testi / **Kritik** (yanlış bakiye) |
| Sadece canlıda / yük altında mı? | **Evet, yalnızca eşzamanlı yük altında** |

### H-15: Günlük çekim limitine önceki günlerin çekimleri de sayılıyor
| Alan | İçerik |
|---|---|
| İhlal edilen gereksinim | Bölüm 3 ("yalnızca o gün (G-6) yapılmış başarılı WITHDRAWAL işlemleri toplanır. Önceki günlerin çekimleri ... dahil edilmez. Her gün limit sıfırlanır"), G-6, R-3.5 |
| Yeniden üretme | 10.000 TL STANDARD hesap; dün 5.000 TL çekilmiş olsun (testte `TransactionRepository` ile zaman damgası dün olan WITHDRAWAL/SUCCESS kaydı eklenir); bugün `withdraw 100` |
| Beklenen / Gerçekleşen | 200, bakiye 9.900 / 422 "Günlük çekim limiti aşıldı" (dünkü 5.000 + 100 = 5.100 > 5.000 sayılıyor). `getDailyWithdrawalTotal` dün 4.000 + bugün 100 için 100 yerine 4.100 döndürüyor. Kodda sorgu yalnızca tip ve duruma göre filtreliyor, tarihe göre değil |
| Yakalayan test | `AccountServiceWhiteBoxTest.withdraw_dunkuCekim_bugunkuLimiteSayilmamali` (WB-08), `TransactionServiceWhiteBoxTest.gunlukCekimToplami_dunkuCekimDahilEdilmemeli` (WB-23) |
| Teknik / Etki | Beyaz kutu (kod incelemesi + test verisiyle zamanı kontrol etme) / **Yüksek**: iş kuralı yanlış uygulanıyor; bir STANDARD hesaptan toplam 5.000 TL çekildikten sonra hesap **kalıcı olarak** çekime kapanıyor |
| Sadece canlıda / yük altında mı? | Hayır. Kara kutu ile görmek için gün değişimini beklemek gerekir (canlı sunucu UTC, gün 03:00 TR'de değişir); beyaz kutu bunu beklemeden kanıtladı |

## 10. Sonuç ve Değerlendirme

> ✍️ **TASLAK:** Bu bölüm öğrencinin kendi değerlendirmesidir. Sunumdan önce kendi cümlelerinle gözden geçir.

**Hangi teknik hangi tür hatayı buldu?**
- **Sınır değer analizi** en verimli kara kutu tekniği oldu: H-05, H-06, H-07 ve H-04'ün yuvarlama yüzü. Hepsi `<` / `<=`
  karışıklığı türünden "duvarın dibinde" hatalar: 0 TL yatırma, tam bakiye, tam 20.000.
- **Durum geçiş testi** (özellikle tablodaki "Reddedilir" satırları ve izin matrisi) yasaklı geçişlere izin veren hataları
  buldu (H-08, H-09, H-10, H-11). Diyagramda görünmeyen geçersiz geçişleri test etmenin değerini gösterdi.
- **Karar tablosu** transferdeki koşul kombinasyonlarında hedef durumunun ve aynı-hesap kontrolünün atlandığını gösterdi (H-11, H-12).
- **Denklik sınıfları** geçersiz girdi sınıflarında (negatif bakiye, H-02) ve belgedeki örnek tabloda (faiz, H-04) işe yaradı.
- **Beyaz kutu** zamana bağlı kuralı (H-15) buldu: kara kutuyla bir gün beklemeden test edilemezdi.
- **Performans/eşzamanlılık testi**, fonksiyonel testlerin hiçbirinin bulamayacağı en kritik iki hatayı buldu (H-13, H-14).
- **Statik analiz araçları** mantık hatalarının çoğunu bulamadı; yalnızca PMD'nin "kullanılmayan parametre" uyarısı H-11'i
  işaret etti. **Kod incelemesi** ise hataların yerini gösterdi ama kanıt için yine test gerekti.

**Yalnızca belirli bir teknikle bulunabilen hatalar:** H-13 ve H-14 yalnızca eşzamanlı yük altında ortaya çıkıyor.
H-15 yalnızca beyaz kutu bakışıyla (zamanı test verisiyle kontrol ederek) bulunabildi. H-07 yalnızca PREMIUM'un tam sınır
değerinde görünüyor; sınırı test etmeyen bir test takımı bunu kaçırırdı.

**Projeye yeniden başlasam neyi farklı yapardım?**
- Eşzamanlılık testlerini en başta, ilk fonksiyonel testlerle birlikte planlardım. En kritik hatalar oradaydı.
- Bir testin içinde birden fazla kuralı birleştirmezdim. KT-11'de ve Postman API-27'de bir hatanın diğerini maskelediğini
  gördük (API-27'de iki hata birbirini götürüp testi yanlış sebeple yeşil gösteriyordu). Her test tek bir kurala odaklanmalı.
- Zamana bağlı kuralları (G-6) baştan beyaz kutu gözüyle planlardım; canlı servise karşı kara kutu testleri bunu göremedi.
- Testleri baştan servis katmanı ve HTTP katmanı olarak ayırırdım; şablon gelince geçiş daha kolay olurdu.

---

# KISIM 2 — Selenium + Cucumber (Web Otomasyonu)

Repo: https://github.com/AsirCan/bil002-selenium-24010903086

### K2.1 Seçilen Uygulama

- **Site / uygulama:** [the-internet.herokuapp.com](https://the-internet.herokuapp.com) (Elemental Selenium / Sauce Labs)
- **Neden seçildi:** Otomasyon pratiği için yapılmış, kararlı ve herkese açık bir site. CAPTCHA, 2FA ve gerçek ödeme yok,
  demo hesap sayfada veriliyor. Dinamik yükleme sayfaları explicit wait'i göstermek için ideal. Çok tercih edilen e-ticaret
  demo sitelerinden farklı, senaryolar özgün.
- **Test edilen akışlar (en az 2):** (1) Giriş / çıkış (`/login`, `/secure`), (2) Dinamik yüklenen içerik
  (`/dynamic_loading/1`, `/2`), (3) Form elemanları: açılır liste ve onay kutuları (`/dropdown`, `/checkboxes`).

### K2.2 Senaryo Tablosu

| Feature Dosyası | Senaryo Sayısı | Pozitif/Negatif | Scenario Outline? | Kısa Açıklama |
|---|---|---|---|---|
| `giris.feature` | 3 (6 koşum) | 2 pozitif, 1 negatif (4 örnek) | Evet (hatalı girişler, 4 örnek) | Geçerli giriş + başarı mesajı, hatalı kullanıcı/şifre/büyük harf/boş, çıkış |
| `dinamik_yukleme.feature` | 1 (2 koşum) | Pozitif | Evet (örnek 1 ve 2) | Start → yükleme biter → "Hello World!" (explicit wait) |
| `form_elemanlari.feature` | 3 (4 koşum) | 2 pozitif, 1 negatif | Evet (Option 1 / 2) | Açılır listeden seçim, yer tutucu seçilemez, onay kutusu durumları |
| **Toplam** | **7 senaryo, 12 koşum** | Pozitif + negatif | 3 Senaryo taslağı | Her senaryoda en az 1 doğrulama |

### K2.3 Page Object Model Yapısı

| Page Sınıfı | Sorumluluğu (hangi sayfa/eleman) |
|---|---|
| `TemelSayfa` | Ortak atası: `WebDriverWait` (10 sn) ve `gorunurOlunca`, `tiklanabilirOlunca`, `yaz` yardımcıları |
| `GirisSayfasi` | `/login`: kullanıcı adı, şifre, giriş düğmesi, bildirim kutusu (`#flash`), başlık |
| `GuvenliAlanSayfasi` | `/secure`: başlık, başarı mesajı, çıkış bağlantısı |
| `DinamikYuklemeSayfasi` | `/dynamic_loading/{n}`: Start düğmesi, yükleme göstergesi, sonuç metni |
| `FormElemanlariSayfasi` | `/dropdown` (Select) ve `/checkboxes` (onay kutuları) |

Adım tanımlarında `driver.findElement` yok, sadece page metotları çağrılıyor. Locator değişirse yalnızca ilgili page sınıfı değişir.

### K2.4 Bekleme (Wait) Stratejisi

Bütün beklemeler **explicit**: `TemelSayfa`'daki `WebDriverWait` + `ExpectedConditions` (`visibilityOfElementLocated`,
`elementToBeClickable`, `urlContains`, `invisibilityOfElementLocated`). En fazla 10 sn beklenir, eleman hazır olunca hemen
devam edilir. Dinamik yüklemede sonuç birkaç saniye sonra geldiği için kritik. `Thread.sleep` ve implicit wait kullanılmadı
(implicit ve explicit wait'i karıştırmak beklenmedik toplam bekleme sürelerine ve kararsızlığa yol açar).

### K2.5 Karşılaşılan Sorunlar ve Çözümler

> ✍️ **TASLAK:** Kendi deneyiminle gözden geçir.

| Sorun | Çözüm |
|---|---|
| Türkçe Gherkin'de "Eğer ki" anotasyonunun Java sınıf adı (`Eğerki`) Türkçe karakter içeriyor | Cucumber adımı anahtar kelimeye göre değil cümleye göre eşlediği için `@When` kullanıldı |
| Bildirim kutusunun metninde kapatma işareti (×) da geliyor | Page metodunda metin temizlendi, doğrulama sadece mesaja yapıldı |
| Dinamik yüklemede sonuç gecikmeli geliyor, sabit bekleme ya yetmiyor ya da yavaş | `visibilityOfElementLocated` ile explicit wait; ayrıca yükleme göstergesinin kaybolması doğrulandı |
| Başarısız senaryoda ne olduğu anlaşılmıyordu | `@After` kancasında ekran görüntüsü alınıp rapora ve `target/ekran-goruntuleri/` altına eklendi |
| CI'da ekran yok | `-Dheadless=true` (varsayılan) ile başsız Chrome; GitHub Actions'ta `setup-chrome` |

### K2.6 Çalıştırma Sonucu

`./mvnw test` → **Tests run: 12, Failures: 0** (yerelde ve GitHub Actions'ta headless Chrome ile).

![Cucumber raporu](https://raw.githubusercontent.com/AsirCan/bil002-selenium-24010903086/main/docs/img/cucumber-rapor.png)

Başarısız senaryoda kancanın aldığı ekran görüntüsü örneği (bilerek yanlış beklentiyle koşulan geçici senaryo):
![Hata anında ekran görüntüsü](https://raw.githubusercontent.com/AsirCan/bil002-selenium-24010903086/main/docs/img/hata-aninda-ekran-goruntusu.png)
