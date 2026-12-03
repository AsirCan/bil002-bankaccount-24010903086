# JMeter sonuç özeti

Test planı: `performans/bankaccount-yuk-testi.jmx` (JMeter 5.6.3, komut satırı, GUI değil).
Senaryolar sırayla koşar: S1 → S2 → S3 → tearDown (tutarlılık kontrolleri, JSR223/Groovy).
Değerler her klasördeki `html/statistics.json` dosyasından alınmıştır.

| Klasör | Hedef | Tarih |
|---|---|---|
| `canli/` (**rapordaki ana sonuç**, ödev 5.6: yük testi canlı servise karşı) | Hocanın canlı servisi (`lab.mykucukkara.com`, ağ üzerinden) | 03.12.2026 |
| `yerel/` (karşılaştırma) | Şablon kodu, yerelde `mvn spring-boot:run` → `http://localhost:8080` | 03.12.2026 |

## Canlı koşum

| Senaryo / istek | Kullanıcı | İstek | Ort. (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---|---:|---:|---:|---:|---:|---:|
| S1 para yatır (1 TL) | 50 × 60 sn | 1.420 | 779 | 1.363 | 20,9 | 0,00 |
| S1 bakiye sorgula | (aynı kullanıcılar) | 1.398 | 831 | 1.380 | 21,1 | 0,00 |
| S2 transfer A→B (10 TL) | 20 × 30 sn (iki yön) | 265 | 1.009 | 3.272 | 8,0 | 1,13 |
| S2 transfer B→A (10 TL) | | 254 | 991 | 3.300 | 8,2 | 0,39 |
| S3 hesap aç | 20 × 10 | 200 | 930 | 3.096 | 9,6 | 0,00 |
| **Toplam** | | **3.544** | **840** | **1.378** | **28,0** | **0,17** |

| Kontrol | Beklenen | Gerçekleşen | Sonuç | Hata |
|---|---|---|---|---|
| S1: son bakiye = başarılı yatırma × 1 TL (R-2.5) | 1.420 TL | **1.359 TL** (61 TL kayıp) | ✘ | H-13 |
| S2: transfer yanıtları 200 olmalı | 0 × 500 | **4 × 500** | ✘ | H-14 |
| S2: A + B toplamı sabit (G-5) | 20.000 TL | **19.980 TL** (A 9.950, B 10.030) | ✘ | H-14 |
| S3: 200 hesap numarası benzersiz (R-1.5) | 200 farklı | 200 farklı | ✔ | — |

## Yerel koşum

| Senaryo / istek | Kullanıcı | İstek | Ort. (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---|---:|---:|---:|---:|---:|---:|
| S1 para yatır (1 TL) | 50 × 60 sn | 6.529 | 3,4 | 5 | 109,2 | 0,00 |
| S1 bakiye sorgula | (aynı kullanıcılar) | 6.503 | 2,8 | 4 | 109,2 | 0,00 |
| S2 transfer A→B (10 TL) | 20 × 30 sn (iki yön) | 2.482 | 3,7 | 6 | 83,0 | 10,31 |
| S2 transfer B→A (10 TL) | | 2.473 | 3,7 | 6 | 83,0 | 9,34 |
| S3 hesap aç | 20 × 10 | 200 | 1,8 | 3 | 103,8 | 0,00 |
| **Toplam** | | **18.194** | **3,2** | **5** | **197,3** | **2,69** |

Kontroller: S1 6.529 yatırma → bakiye **3.280 TL** (H-13) · S2 **487 × 500**, toplam **19.870** (H-14) · S3 ✔.

## Yorum (ayrıntı: RAPOR.md Bölüm 7.3)

- Canlıda ortalama ~0,8 sn, transferde 90p ~3,3 sn; yerelde ~3 ms. Fark ağ ve paylaşılan sunucudan geliyor, uygulama darboğaz değil.
- Eşzamanlılık iki hataya yol açtı, ikisi de yalnızca yük altında görünüyor:
  - **H-13 kayıp güncelleme (lost update):** bakiye kilitsiz "oku → topla → yaz" ile güncelleniyor.
  - **H-14:** A→B ve B→A transferleri hesapları ters sırada kilitleyince veritabanı kilitlenme (deadlock) görüp işlemi geri
    alıyor, istemci 500 alıyor; toplam bakiye de korunmuyor (G-5).
- JUnit karşılıkları: `EszamanlilikTest.ez01` ve `ez02` (`@hata`), canlıda ve yerelde kırmızı.

## Çalıştırma

```
# yerel (önce: mvn spring-boot:run)
jmeter -n -t performans/bankaccount-yuk-testi.jmx -Jjmeter.save.saveservice.url=false -l performans/sonuclar/yerel/sonuc.csv -e -o performans/sonuclar/yerel/html
# canlı (portalda örnek başlatıldıktan sonra; token yalnızca komut satırında)
jmeter -n -t performans/bankaccount-yuk-testi.jmx -Jprotocol=https -Jhost=lab.mykucukkara.com -Jport=443 -Jonek=/s/<TOKEN> -Jjmeter.save.saveservice.url=false -l performans/sonuclar/canli/sonuc.csv -e -o performans/sonuclar/canli/html
```
