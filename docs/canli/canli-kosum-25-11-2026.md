# Bütün test takımı · canlı servis koşumu (25.11.2026)

> **Tarihsel kayıt.** Bu koşum hocanın şablon reposu verilmeden önce, testler kendi referans API'mize göre yazılmışken
> canlı servise (`-Dhedef=canli`) karşı yapıldı. Sınıf adları o zamanki adlardır (`...Testi`; şimdi `...Test`).
> Şablon birleştirildikten sonra aynı testler hocanın koduna karşı yerelde koşuldu: canlıda kırmızı olanların hepsi
> yerelde de kırmızı (bkz. RAPOR.md, Proje yapısı hakkında not).

| Sınıf | Test | Sonuç | Kırmızıysa ilk mesaj |
|---|---|---|---|
| BankAccountApplicationTests | uygulamaBaglamiBaslamali | ✔ |  |
| DenklikSinifiTesti | ep08_negatifYatirma_reddedilmeli | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTesti | ep09_olmayanHesabaYatirma_404 | ✔ |  |
| DenklikSinifiTesti | ep16_faizKaydi_olusmali | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTesti | ep18_islemsizHesapGecmis_bosListe | ✔ |  |
| DenklikSinifiTesti | ep07_gecerliYatirma_kabulEdilmeli | ✔ |  |
| DenklikSinifiTesti | ep21_bozukJson_400 | ✔ |  |
| DenklikSinifiTesti | ep05_baslangicBakiyesiYok_sifirOlmali | ✔ |  |
| DenklikSinifiTesti | ep02_gecersizAd_reddedilmeli(String)[1] | ✔ |  |
| DenklikSinifiTesti | ep02_gecersizAd_reddedilmeli(String)[2] | ✔ |  |
| DenklikSinifiTesti | ep02_gecersizAd_reddedilmeli(String)[3] | ✔ |  |
| DenklikSinifiTesti | ep14_olmayanHesapSorgu_404 | ✘ | expected: <404> but was: <200> |
| DenklikSinifiTesti | ep04_gecerliPremiumHesap_acilmali | ✔ |  |
| DenklikSinifiTesti | ep06_negatifBaslangicBakiyesi_reddedilmeli | ✘ | {"id":566,"accountNumber":"5697633059","ownerName":"Ali","balance":-100.0,"status":"ACTIVE","accountType":"STANDARD","createdAt":"2026-11-25 |
| DenklikSinifiTesti | ep01_gecerliStandartHesap_acilmali | ✔ |  |
| DenklikSinifiTesti | ep12_olmayanHesaptanCekme_404 | ✔ |  |
| DenklikSinifiTesti | ep20_eksikAmount_400 | ✔ |  |
| DenklikSinifiTesti | ep11_negatifCekme_reddedilmeli | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTesti | ep15_faizOrnekTablosu(String, String, double)[1] | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTesti | ep15_faizOrnekTablosu(String, String, double)[2] | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTesti | ep15_faizOrnekTablosu(String, String, double)[3] | ✔ |  |
| DenklikSinifiTesti | ep15_faizOrnekTablosu(String, String, double)[4] | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTesti | ep15_faizOrnekTablosu(String, String, double)[5] | ✔ |  |
| DenklikSinifiTesti | ep03_gecersizTur_reddedilmeli(String)[1] | ✔ |  |
| DenklikSinifiTesti | ep03_gecersizTur_reddedilmeli(String)[2] | ✔ |  |
| DenklikSinifiTesti | ep03_gecersizTur_reddedilmeli(String)[3] | ✔ |  |
| DenklikSinifiTesti | ep03_gecersizTur_reddedilmeli(String)[4] | ✔ |  |
| DenklikSinifiTesti | ep13_varOlanHesapSorgu_200 | ✔ |  |
| DenklikSinifiTesti | ep17_olmayanHesapGecmis_404 | ✔ |  |
| DenklikSinifiTesti | ep10_gecerliCekme_kabulEdilmeli | ✔ |  |
| DenklikSinifiTesti | ep22_hesapNumarasi_bicimVeBenzersizlik | ✔ |  |
| DenklikSinifiTesti | ep19_gecmisSiralama_azalan | ✔ |  |
| DurumGecisTesti | st23_donguluYol | ✔ |  |
| DurumGecisTesti | st08_bakiyeliDondurulmusHesapKapatma_reddedilmeli | ✘ | Multiple Failures (2 failures) |
| DurumGecisTesti | st01_11_durumGecisTablosu(String, String, String, String, int, String)[1] | ✔ |  |
| DurumGecisTesti | st01_11_durumGecisTablosu(String, String, String, String, int, String)[2] | ✔ |  |
| DurumGecisTesti | st01_11_durumGecisTablosu(String, String, String, String, int, String)[3] | ✔ |  |
| DurumGecisTesti | st01_11_durumGecisTablosu(String, String, String, String, int, String)[4] | ✔ |  |
| DurumGecisTesti | st01_11_durumGecisTablosu(String, String, String, String, int, String)[5] | ✔ |  |
| DurumGecisTesti | st01_11_durumGecisTablosu(String, String, String, String, int, String)[6] | ✔ |  |
| DurumGecisTesti | st01_11_durumGecisTablosu(String, String, String, String, int, String)[7] | ✔ |  |
| DurumGecisTesti | st01_11_durumGecisTablosu(String, String, String, String, int, String)[8] | ✔ |  |
| DurumGecisTesti | st04_bakiyeliAktifHesapKapatma_reddedilmeli | ✘ | Multiple Failures (2 failures) |
| DurumGecisTesti | st13_dondurulmusHesaptanCekim_reddedilmeli | ✘ | Multiple Failures (2 failures) |
| DurumGecisTesti | st22_sorgulamaHerDurumdaSerbest(String)[1] | ✔ |  |
| DurumGecisTesti | st22_sorgulamaHerDurumdaSerbest(String)[2] | ✔ |  |
| DurumGecisTesti | st15_dondurulmusHesabaTransfer_reddedilmeli | ✘ | Multiple Failures (3 failures) |
| DurumGecisTesti | st05_dondurulmusHesabiTekrarDondurma_reddedilmeli | ✘ | Multiple Failures (1 failure) |
| DurumGecisTesti | st20_kapaliHesabaTransfer_reddedilmeli | ✘ | Multiple Failures (3 failures) |
| DurumGecisTesti | st12_21_izinMatrisi(String, String, String, String)[1] | ✔ |  |
| DurumGecisTesti | st12_21_izinMatrisi(String, String, String, String)[2] | ✔ |  |
| DurumGecisTesti | st12_21_izinMatrisi(String, String, String, String)[3] | ✔ |  |
| DurumGecisTesti | st12_21_izinMatrisi(String, String, String, String)[4] | ✔ |  |
| DurumGecisTesti | st12_21_izinMatrisi(String, String, String, String)[5] | ✔ |  |
| DurumGecisTesti | st12_21_izinMatrisi(String, String, String, String)[6] | ✔ |  |
| DurumGecisTesti | st12_21_izinMatrisi(String, String, String, String)[7] | ✔ |  |
| EszamanlilikTesti | ez03_esZamanliHesapAcma_numaralarBenzersiz | ✔ |  |
| EszamanlilikTesti | ez01_esZamanliYatirma_kayipGuncellemeOlmamali | ✘ | Multiple Failures (1 failure) |
| EszamanlilikTesti | ez02_esZamanliTransfer_toplamKorunmali | ✘ | Multiple Failures (2 failures) |
| KararTablosuTesti | kt09_kaynakYok_404 | ✔ |  |
| KararTablosuTesti | kt07_bakiyeYetersiz_422 | ✔ |  |
| KararTablosuTesti | kt03_hedefDondurulmus_409 | ✘ | Multiple Failures (3 failures) |
| KararTablosuTesti | kt05_kaynakKapali_reddedilir | ✔ |  |
| KararTablosuTesti | kt11_transferGunlukLimiteSayilmaz | ✔ |  |
| KararTablosuTesti | kt13_18_limitKararTablosu(String, String, String, String, String, int)[1] | ✔ |  |
| KararTablosuTesti | kt13_18_limitKararTablosu(String, String, String, String, String, int)[2] | ✔ |  |
| KararTablosuTesti | kt13_18_limitKararTablosu(String, String, String, String, String, int)[3] | ✔ |  |
| KararTablosuTesti | kt13_18_limitKararTablosu(String, String, String, String, String, int)[4] | ✔ |  |
| KararTablosuTesti | kt13_18_limitKararTablosu(String, String, String, String, String, int)[5] | ✔ |  |
| KararTablosuTesti | kt13_18_limitKararTablosu(String, String, String, String, String, int)[6] | ✔ |  |
| KararTablosuTesti | kt02_kaynakDondurulmus_409 | ✔ |  |
| KararTablosuTesti | kt10_gecersizTutar_400(String)[1] | ✔ |  |
| KararTablosuTesti | kt10_gecersizTutar_400(String)[2] | ✔ |  |
| KararTablosuTesti | kt08_hedefYok_404 | ✔ |  |
| KararTablosuTesti | kt06_ayniHesap_400 | ✘ | Multiple Failures (1 failure) |
| KararTablosuTesti | kt04_hedefKapali_409 | ✘ | Multiple Failures (3 failures) |
| KararTablosuTesti | kt12_transferLimitiYok | ✔ |  |
| KararTablosuTesti | kt01_tumKosullarSaglaniyor_transferYapilir | ✔ |  |
| SinirDegerTesti | bva06_premiumGunlukLimit(String, int, double, String)[1] | ✔ |  |
| SinirDegerTesti | bva06_premiumGunlukLimit(String, int, double, String)[2] | ✘ | Multiple Failures (2 failures) |
| SinirDegerTesti | bva06_premiumGunlukLimit(String, int, double, String)[3] | ✔ |  |
| SinirDegerTesti | bva10_faizYuvarlamaSiniri(String, double, String)[1] | ✔ |  |
| SinirDegerTesti | bva10_faizYuvarlamaSiniri(String, double, String)[2] | ✘ | Multiple Failures (1 failure) |
| SinirDegerTesti | bva10_faizYuvarlamaSiniri(String, double, String)[3] | ✘ | Multiple Failures (1 failure) |
| SinirDegerTesti | bva01_yatirmaAltSinir(String, int, double)[1] | ✘ | Multiple Failures (1 failure) |
| SinirDegerTesti | bva01_yatirmaAltSinir(String, int, double)[2] | ✔ |  |
| SinirDegerTesti | bva01_yatirmaAltSinir(String, int, double)[3] | ✔ |  |
| SinirDegerTesti | bva04_cekimBakiyeSiniri(String, int, double)[1] | ✔ |  |
| SinirDegerTesti | bva04_cekimBakiyeSiniri(String, int, double)[2] | ✘ | Multiple Failures (2 failures) |
| SinirDegerTesti | bva04_cekimBakiyeSiniri(String, int, double)[3] | ✔ |  |
| SinirDegerTesti | bva08_transferBakiyeSiniri(String, int, double, double)[1] | ✔ |  |
| SinirDegerTesti | bva08_transferBakiyeSiniri(String, int, double, double)[2] | ✔ |  |
| SinirDegerTesti | bva08_transferBakiyeSiniri(String, int, double, double)[3] | ✔ |  |
| SinirDegerTesti | bva02_standartYatirmaLimiti(String, int, double)[1] | ✔ |  |
| SinirDegerTesti | bva02_standartYatirmaLimiti(String, int, double)[2] | ✔ |  |
| SinirDegerTesti | bva02_standartYatirmaLimiti(String, int, double)[3] | ✔ |  |
| SinirDegerTesti | bva09_cekimAltSinir(String, int, double)[1] | ✔ |  |
| SinirDegerTesti | bva09_cekimAltSinir(String, int, double)[2] | ✔ |  |
| SinirDegerTesti | bva09_cekimAltSinir(String, int, double)[3] | ✔ |  |
| SinirDegerTesti | bva05_standartGunlukLimit(String, int, double, String)[1] | ✔ |  |
| SinirDegerTesti | bva05_standartGunlukLimit(String, int, double, String)[2] | ✔ |  |
| SinirDegerTesti | bva05_standartGunlukLimit(String, int, double, String)[3] | ✔ |  |
| SinirDegerTesti | bva03_premiumYatirmaLimiti(String, int, double)[1] | ✔ |  |
| SinirDegerTesti | bva03_premiumYatirmaLimiti(String, int, double)[2] | ✔ |  |
| SinirDegerTesti | bva03_premiumYatirmaLimiti(String, int, double)[3] | ✔ |  |
| SinirDegerTesti | bva07_baslangicBakiyesiSiniri(String, int)[1] | ✘ | {"id":744,"accountNumber":"9132864257","ownerName":"Sınır","balance":-0.01,"status":"ACTIVE","accountType":"STANDARD","createdAt":"2026-11-2 |
| SinirDegerTesti | bva07_baslangicBakiyesiSiniri(String, int)[2] | ✔ |  |
| SinirDegerTesti | bva07_baslangicBakiyesiSiniri(String, int)[3] | ✔ |  |
| ApiDumanTesti | duman01_hesapAcilir | ✔ |  |
| ApiDumanTesti | duman02_hesapSorgulanir | ✔ |  |
| ApiDumanTesti | duman04_olmayanHesap404 | ✘ | Multiple Failures (3 failures) |
| ApiDumanTesti | duman03_paraYatirilir | ✔ |  |

**Toplam:** 112 test · 86 geçti · 26 kaldı
