# JMeter sonuç özeti

Test planı: `performans/bankaccount-yuk-testi.jmx` (JMeter 5.6.3, komut satırı, GUI değil).
Senaryolar sırayla koşar: S1 → S2 → S3 → tearDown (tutarlılık kontrolleri, JSR223/Groovy).

| Klasör | Hedef | Tarih |
|---|---|---|
| `canli-25-11/` (**rapordaki ana sonuç**, ödev 5.6: yük testi canlı servise karşı) | Hocanın canlı servisi (`lab.mykucukkara.com`, ağ üzerinden) | 25.11.2026 |
| `yerel/` (karşılaştırma) | Şablon kodu, yerelde `mvn spring-boot:run` → `http://localhost:8080` | 03.12.2026 |

## Yerel koşum (03.12.2026)

| Senaryo | Kullanıcı | İstek | Ort. (ms) | 90p (ms) | Throughput (istek/sn) | Hata % |
|---|---:|---:|---:|---:|---:|---:|
| S1 para yatır (1 TL) | 50 × 60 sn | 6.529 | 3,4 | 5 | 109,2 | 0,00 |
| S1 bakiye sorgula | (aynı kullanıcılar) | 6.503 | 2,8 | 4 | 109,2 | 0,00 |
| S2 transfer A→B (10 TL) | 20 × 30 sn (iki yön) | 2.482 | 3,7 | 6 | 83,0 | 10,31 |
| S2 transfer B→A (10 TL) | | 2.473 | 3,7 | 6 | 83,0 | 9,34 |
| S3 hesap aç | 20 × 10 | 200 | 1,8 | 3 | 103,8 | 0,00 |
| **Toplam** | | **18.194** | **3,2** | | **197,3** | **2,69** |

### Tutarlılık kontrolleri (tearDown)

| Kontrol | Beklenen | Gerçekleşen | Sonuç | Hata |
|---|---|---|---|---|
| S1: son bakiye = başarılı yatırma × 1 TL (R-2.5) | 6.529 TL | **3.280 TL** (3.249 TL kayıp) | ✘ | H-13 |
| S2: A + B toplamı sabit (G-5) | 20.000 TL | **19.870 TL** (A 9.890, B 9.980) | ✘ | H-14 |
| S2: transfer yanıtları 200 olmalı | 0 × 500 | **487 × 500** | ✘ | H-14 |
| S3: 200 hesap numarası benzersiz (R-1.5) | 200 farklı | 200 farklı | ✔ | — |

### Yorum

- **Darboğaz yok:** uygulama ve istemci aynı makinede olduğu için yanıt süreleri çok kısa (ortalama 3 ms, 90p ≤ 6 ms).
  Canlı koşumdaki yüksek süreler (S2 90p 3.263 ms) ağdan ve paylaşılan sunucudan kaynaklanıyordu.
- **Eşzamanlılık hata üretti (performans değil, doğruluk sorunu):**
  - S1: her istek 200 döndü ve SUCCESS kaydı oluştu, ama bakiye yatırılanın yarısı kadar. Bakiye kilitsiz
    "oku → topla → yaz" ile güncelleniyor. Aynı anda gelen iki istek aynı eski bakiyeyi okuyunca birinin
    yazdığı kayboluyor (kayıp güncelleme, *lost update*).
  - S2: A→B ve B→A transferleri iki hesabı ters sırada kilitlediğinde H2 kilitlenme (*deadlock*) bulup işlemi
    geri alıyor. Uygulama bunu 500 olarak döndürüyor (§7'de 500 yalnızca beklenmeyen hata içindir). Başarılı
    transferler arasındaki kayıp güncellemeler yüzünden toplam da korunmuyor (G-5).
- Bu iki hata tek kullanıcılı testlerde görünmez, **yalnızca yük altında** ortaya çıkar (ödev 5.6).
  JUnit karşılıkları: `EszamanlilikTest.ez01` ve `ez02` (`@hata`).

## Canlı koşum (25.11.2026, ana sonuç; tablo ve yorum: RAPOR.md Bölüm 7.1)

S1'de 1.447 başarılı yatırma, son bakiye 1.324 TL (kayıp). S2'de 525 transferden 11'i 500 döndü (%2,1), 90p 3.263 ms.
Aynı iki hata canlı serviste de görüldü. Bu, canlı servisin şablondaki kodu çalıştırdığını gösteriyor.
