# Canlı servis koşumu · HTTP tabanlı testler + BDD (03.12.2026)

| Sınıf | Test | Sonuç | Kırmızıysa ilk mesaj |
|---|---|---|---|
| CucumberTestEngine | Aylık faiz - Aylık faiz belgedeki örnek tabloya göre hesaplanır - Tam liralık sonuçlar - Example #1.1 | ✔ |  |
| CucumberTestEngine | Aylık faiz - Aylık faiz belgedeki örnek tabloya göre hesaplanır - Kuruşlu sonuçlar - Example #2.1 | ✘ | expected: <1002.5> but was: <1002.0> |
| CucumberTestEngine | Aylık faiz - Aylık faiz belgedeki örnek tabloya göre hesaplanır - Kuruşlu sonuçlar - Example #2.2 | ✘ | expected: <1004.17> but was: <1004.0> |
| CucumberTestEngine | Aylık faiz - Aylık faiz belgedeki örnek tabloya göre hesaplanır - Kuruşlu sonuçlar - Example #2.3 | ✘ | expected: <2510.92> but was: <2510.5> |
| CucumberTestEngine | Aylık faiz - Dondurulmuş hesaba faiz uygulanmaz | ✔ |  |
| CucumberTestEngine | Hesap açma - Geçerli bilgilerle hesap açılır | ✔ |  |
| CucumberTestEngine | Hesap açma - Negatif başlangıç bakiyesiyle hesap açılamaz | ✘ | geçersiz girdi: {"id":199,"accountNumber":"9114458782","ownerName":"Ali","balance":-0.01,"status":"ACTIVE","accountType":"STANDARD","created |
| CucumberTestEngine | Hesap açma - Geçersiz hesap türüyle hesap açılamaz - Örnekler - Example #1.1 | ✔ |  |
| CucumberTestEngine | Hesap açma - Geçersiz hesap türüyle hesap açılamaz - Örnekler - Example #1.2 | ✔ |  |
| CucumberTestEngine | Hesap açma - Geçersiz hesap türüyle hesap açılamaz - Örnekler - Example #1.3 | ✔ |  |
| CucumberTestEngine | Hesap durumu yönetimi - Aktif hesap dondurulur ve bakiye korunur | ✔ |  |
| CucumberTestEngine | Hesap durumu yönetimi - Dondurulmuş hesabın dondurması kaldırılır | ✔ |  |
| CucumberTestEngine | Hesap durumu yönetimi - Zaten dondurulmuş hesap tekrar dondurulamaz | ✘ | hesap durumu uygun değil: {"id":202,"accountNumber":"4934857871","ownerName":"Zeynep","balance":500.0,"status":"FROZEN","accountType":"STAND |
| CucumberTestEngine | Hesap durumu yönetimi - Bakiyesi sıfır olan hesap kapatılır ve bir daha açılamaz | ✔ |  |
| CucumberTestEngine | Hesap durumu yönetimi - Bakiyesi olan hesap kapatılamaz | ✘ | hesap durumu uygun değil: {"id":204,"accountNumber":"2342940447","ownerName":"Zeynep","balance":250.0,"status":"CLOSED","accountType":"STAND |
| CucumberTestEngine | Para Yatırma İşlemi - Geçerli miktarda para yatırma | ✔ |  |
| CucumberTestEngine | Para Yatırma İşlemi - Dondurulmuş hesaba para yatırma girişimi | ✔ |  |
| CucumberTestEngine | Para çekme - Hesaptan para çekilir | ✔ |  |
| CucumberTestEngine | Para çekme - Bakiyenin tamamı çekilebilir | ✘ | işlem kabul edilmeliydi: 422 {hata gövdesi} ==> expected: <true> but was: <false> |
| CucumberTestEngine | Para çekme - Bakiyeden fazla para çekilemez | ✔ |  |
| CucumberTestEngine | Para çekme - Dondurulmuş hesaptan para çekilemez | ✘ | hesap durumu uygun değil: {"id":211,"accountNumber":"1088828224","ownerName":"Mehmet","balance":900.0,"status":"FROZEN","accountType":"STAND |
| CucumberTestEngine | Para çekme - Günlük çekim limiti gün içindeki çekimlerin toplamına uygulanır - Örnekler - Example #1.1 | ✔ |  |
| CucumberTestEngine | Para çekme - Günlük çekim limiti gün içindeki çekimlerin toplamına uygulanır - Örnekler - Example #1.2 | ✔ |  |
| CucumberTestEngine | Para çekme - Günlük çekim limiti gün içindeki çekimlerin toplamına uygulanır - Örnekler - Example #1.3 | ✔ |  |
| CucumberTestEngine | Para yatırma - Hesaba para yatırılır | ✔ |  |
| CucumberTestEngine | Para yatırma - Sıfır TL yatırılamaz | ✘ | geçersiz girdi: {"id":216,"accountNumber":"9164455316","ownerName":"Ayşe","balance":1000.0,"status":"ACTIVE","accountType":"STANDARD","creat |
| CucumberTestEngine | Para yatırma - Reddedilen yatırma denemesi kayıt altına alınır | ✘ | FAILED DEPOSIT kaydı sayısı ==> expected: <1> but was: <0> |
| CucumberTestEngine | Para yatırma - Dondurulmuş hesaba para yatırılamaz | ✔ |  |
| CucumberTestEngine | Para yatırma - STANDARD hesapta tek seferlik yatırma limiti 10.000 TL'dir - Örnekler - Example #1.1 | ✔ |  |
| CucumberTestEngine | Para yatırma - STANDARD hesapta tek seferlik yatırma limiti 10.000 TL'dir - Örnekler - Example #1.2 | ✔ |  |
| CucumberTestEngine | Para yatırma - STANDARD hesapta tek seferlik yatırma limiti 10.000 TL'dir - Örnekler - Example #1.3 | ✔ |  |
| CucumberTestEngine | Hesaplar arası transfer - İki aktif hesap arasında transfer yapılır | ✔ |  |
| CucumberTestEngine | Hesaplar arası transfer - Yetersiz bakiyeyle transfer yapılamaz | ✔ |  |
| CucumberTestEngine | Hesaplar arası transfer - Olmayan bir hesaba transfer yapılamaz | ✔ |  |
| CucumberTestEngine | Hesaplar arası transfer - Bir hesaptan kendisine transfer yapılamaz | ✘ | geçersiz girdi: {"toAccount":"3363758884","fromAccount":"3363758884","message":"Transfer başarılı","amount":100.0} ==> expected: <400> but w |
| CucumberTestEngine | Hesaplar arası transfer - Dondurulmuş hesaba transfer yapılamaz | ✘ | hesap durumu uygun değil: {"toAccount":"3897205044","fromAccount":"3833074747","message":"Transfer başarılı","amount":100.0} ==> expected: < |
| DenklikSinifiTest | ep08_negatifYatirma_reddedilmeli | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTest | ep09_olmayanHesabaYatirma_404 | ✔ |  |
| DenklikSinifiTest | ep16_faizKaydi_olusmali | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTest | ep18_islemsizHesapGecmis_bosListe | ✔ |  |
| DenklikSinifiTest | ep07_gecerliYatirma_kabulEdilmeli | ✔ |  |
| DenklikSinifiTest | ep21_bozukJson_400 | ✔ |  |
| DenklikSinifiTest | ep05_baslangicBakiyesiYok_sifirOlmali | ✔ |  |
| DenklikSinifiTest | ep02_gecersizAd_reddedilmeli(String)[1] | ✔ |  |
| DenklikSinifiTest | ep02_gecersizAd_reddedilmeli(String)[2] | ✔ |  |
| DenklikSinifiTest | ep02_gecersizAd_reddedilmeli(String)[3] | ✔ |  |
| DenklikSinifiTest | ep14_olmayanHesapSorgu_404 | ✘ | expected: <404> but was: <200> |
| DenklikSinifiTest | ep04_gecerliPremiumHesap_acilmali | ✔ |  |
| DenklikSinifiTest | ep06_negatifBaslangicBakiyesi_reddedilmeli | ✘ | {"id":8,"accountNumber":"5592474072","ownerName":"Ali","balance":-100.0,"status":"ACTIVE","accountType":"STANDARD","createdAt":"2026-12-03T1 |
| DenklikSinifiTest | ep01_gecerliStandartHesap_acilmali | ✔ |  |
| DenklikSinifiTest | ep12_olmayanHesaptanCekme_404 | ✔ |  |
| DenklikSinifiTest | ep20_eksikAmount_400 | ✔ |  |
| DenklikSinifiTest | ep11_negatifCekme_reddedilmeli | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTest | ep15_faizOrnekTablosu(String, String, double)[1] | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTest | ep15_faizOrnekTablosu(String, String, double)[2] | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTest | ep15_faizOrnekTablosu(String, String, double)[3] | ✔ |  |
| DenklikSinifiTest | ep15_faizOrnekTablosu(String, String, double)[4] | ✘ | Multiple Failures (1 failure) |
| DenklikSinifiTest | ep15_faizOrnekTablosu(String, String, double)[5] | ✔ |  |
| DenklikSinifiTest | ep03_gecersizTur_reddedilmeli(String)[1] | ✔ |  |
| DenklikSinifiTest | ep03_gecersizTur_reddedilmeli(String)[2] | ✔ |  |
| DenklikSinifiTest | ep03_gecersizTur_reddedilmeli(String)[3] | ✔ |  |
| DenklikSinifiTest | ep03_gecersizTur_reddedilmeli(String)[4] | ✔ |  |
| DenklikSinifiTest | ep13_varOlanHesapSorgu_200 | ✔ |  |
| DenklikSinifiTest | ep17_olmayanHesapGecmis_404 | ✔ |  |
| DenklikSinifiTest | ep10_gecerliCekme_kabulEdilmeli | ✔ |  |
| DenklikSinifiTest | ep22_hesapNumarasi_bicimVeBenzersizlik | ✔ |  |
| DenklikSinifiTest | ep19_gecmisSiralama_azalan | ✔ |  |
| DurumGecisTest | st23_donguluYol | ✔ |  |
| DurumGecisTest | st08_bakiyeliDondurulmusHesapKapatma_reddedilmeli | ✘ | Multiple Failures (2 failures) |
| DurumGecisTest | st01_11_durumGecisTablosu(String, String, String, String, int, String)[1] | ✔ |  |
| DurumGecisTest | st01_11_durumGecisTablosu(String, String, String, String, int, String)[2] | ✔ |  |
| DurumGecisTest | st01_11_durumGecisTablosu(String, String, String, String, int, String)[3] | ✔ |  |
| DurumGecisTest | st01_11_durumGecisTablosu(String, String, String, String, int, String)[4] | ✔ |  |
| DurumGecisTest | st01_11_durumGecisTablosu(String, String, String, String, int, String)[5] | ✔ |  |
| DurumGecisTest | st01_11_durumGecisTablosu(String, String, String, String, int, String)[6] | ✔ |  |
| DurumGecisTest | st01_11_durumGecisTablosu(String, String, String, String, int, String)[7] | ✔ |  |
| DurumGecisTest | st01_11_durumGecisTablosu(String, String, String, String, int, String)[8] | ✔ |  |
| DurumGecisTest | st24_bakiyeliKapaliHesaptanCekim_reddedilmeli | ✘ | Multiple Failures (2 failures) |
| DurumGecisTest | st04_bakiyeliAktifHesapKapatma_reddedilmeli | ✘ | Multiple Failures (2 failures) |
| DurumGecisTest | st13_dondurulmusHesaptanCekim_reddedilmeli | ✘ | Multiple Failures (2 failures) |
| DurumGecisTest | st22_sorgulamaHerDurumdaSerbest(String)[1] | ✔ |  |
| DurumGecisTest | st22_sorgulamaHerDurumdaSerbest(String)[2] | ✔ |  |
| DurumGecisTest | st15_dondurulmusHesabaTransfer_reddedilmeli | ✘ | Multiple Failures (3 failures) |
| DurumGecisTest | st05_dondurulmusHesabiTekrarDondurma_reddedilmeli | ✘ | Multiple Failures (1 failure) |
| DurumGecisTest | st20_kapaliHesabaTransfer_reddedilmeli | ✘ | Multiple Failures (3 failures) |
| DurumGecisTest | st12_21_izinMatrisi(String, String, String, String)[1] | ✔ |  |
| DurumGecisTest | st12_21_izinMatrisi(String, String, String, String)[2] | ✔ |  |
| DurumGecisTest | st12_21_izinMatrisi(String, String, String, String)[3] | ✔ |  |
| DurumGecisTest | st12_21_izinMatrisi(String, String, String, String)[4] | ✔ |  |
| DurumGecisTest | st12_21_izinMatrisi(String, String, String, String)[5] | ✔ |  |
| DurumGecisTest | st12_21_izinMatrisi(String, String, String, String)[6] | ✔ |  |
| DurumGecisTest | st12_21_izinMatrisi(String, String, String, String)[7] | ✔ |  |
| EszamanlilikTest | ez03_esZamanliHesapAcma_numaralarBenzersiz | ✔ |  |
| EszamanlilikTest | ez01_esZamanliYatirma_kayipGuncellemeOlmamali | ✘ | Multiple Failures (1 failure) |
| EszamanlilikTest | ez02_esZamanliTransfer_toplamKorunmali | ✘ | Multiple Failures (2 failures) |
| KararTablosuTest | kt09_kaynakYok_404 | ✔ |  |
| KararTablosuTest | kt07_bakiyeYetersiz_422 | ✔ |  |
| KararTablosuTest | kt03_hedefDondurulmus_409 | ✘ | Multiple Failures (3 failures) |
| KararTablosuTest | kt05_kaynakKapali_reddedilir | ✔ |  |
| KararTablosuTest | kt11_transferGunlukLimiteSayilmaz | ✔ |  |
| KararTablosuTest | kt13_18_limitKararTablosu(String, String, String, String, String, int)[1] | ✔ |  |
| KararTablosuTest | kt13_18_limitKararTablosu(String, String, String, String, String, int)[2] | ✔ |  |
| KararTablosuTest | kt13_18_limitKararTablosu(String, String, String, String, String, int)[3] | ✔ |  |
| KararTablosuTest | kt13_18_limitKararTablosu(String, String, String, String, String, int)[4] | ✔ |  |
| KararTablosuTest | kt13_18_limitKararTablosu(String, String, String, String, String, int)[5] | ✔ |  |
| KararTablosuTest | kt13_18_limitKararTablosu(String, String, String, String, String, int)[6] | ✔ |  |
| KararTablosuTest | kt02_kaynakDondurulmus_409 | ✔ |  |
| KararTablosuTest | kt10_gecersizTutar_400(String)[1] | ✔ |  |
| KararTablosuTest | kt10_gecersizTutar_400(String)[2] | ✔ |  |
| KararTablosuTest | kt08_hedefYok_404 | ✔ |  |
| KararTablosuTest | kt06_ayniHesap_400 | ✘ | Multiple Failures (1 failure) |
| KararTablosuTest | kt04_hedefKapali_409 | ✘ | Multiple Failures (3 failures) |
| KararTablosuTest | kt12_transferLimitiYok | ✔ |  |
| KararTablosuTest | kt01_tumKosullarSaglaniyor_transferYapilir | ✔ |  |
| SinirDegerTest | bva06_premiumGunlukLimit(String, int, double, String)[1] | ✔ |  |
| SinirDegerTest | bva06_premiumGunlukLimit(String, int, double, String)[2] | ✘ | Multiple Failures (2 failures) |
| SinirDegerTest | bva06_premiumGunlukLimit(String, int, double, String)[3] | ✔ |  |
| SinirDegerTest | bva10_faizYuvarlamaSiniri(String, double, String)[1] | ✔ |  |
| SinirDegerTest | bva10_faizYuvarlamaSiniri(String, double, String)[2] | ✘ | Multiple Failures (1 failure) |
| SinirDegerTest | bva10_faizYuvarlamaSiniri(String, double, String)[3] | ✘ | Multiple Failures (1 failure) |
| SinirDegerTest | bva01_yatirmaAltSinir(String, int, double)[1] | ✘ | Multiple Failures (1 failure) |
| SinirDegerTest | bva01_yatirmaAltSinir(String, int, double)[2] | ✔ |  |
| SinirDegerTest | bva01_yatirmaAltSinir(String, int, double)[3] | ✔ |  |
| SinirDegerTest | bva04_cekimBakiyeSiniri(String, int, double)[1] | ✔ |  |
| SinirDegerTest | bva04_cekimBakiyeSiniri(String, int, double)[2] | ✘ | Multiple Failures (2 failures) |
| SinirDegerTest | bva04_cekimBakiyeSiniri(String, int, double)[3] | ✔ |  |
| SinirDegerTest | bva08_transferBakiyeSiniri(String, int, double, double)[1] | ✔ |  |
| SinirDegerTest | bva08_transferBakiyeSiniri(String, int, double, double)[2] | ✔ |  |
| SinirDegerTest | bva08_transferBakiyeSiniri(String, int, double, double)[3] | ✔ |  |
| SinirDegerTest | bva02_standartYatirmaLimiti(String, int, double)[1] | ✔ |  |
| SinirDegerTest | bva02_standartYatirmaLimiti(String, int, double)[2] | ✔ |  |
| SinirDegerTest | bva02_standartYatirmaLimiti(String, int, double)[3] | ✔ |  |
| SinirDegerTest | bva09_cekimAltSinir(String, int, double)[1] | ✔ |  |
| SinirDegerTest | bva09_cekimAltSinir(String, int, double)[2] | ✔ |  |
| SinirDegerTest | bva09_cekimAltSinir(String, int, double)[3] | ✔ |  |
| SinirDegerTest | bva05_standartGunlukLimit(String, int, double, String)[1] | ✔ |  |
| SinirDegerTest | bva05_standartGunlukLimit(String, int, double, String)[2] | ✔ |  |
| SinirDegerTest | bva05_standartGunlukLimit(String, int, double, String)[3] | ✔ |  |
| SinirDegerTest | bva03_premiumYatirmaLimiti(String, int, double)[1] | ✔ |  |
| SinirDegerTest | bva03_premiumYatirmaLimiti(String, int, double)[2] | ✔ |  |
| SinirDegerTest | bva03_premiumYatirmaLimiti(String, int, double)[3] | ✔ |  |
| SinirDegerTest | bva07_baslangicBakiyesiSiniri(String, int)[1] | ✘ | {"id":187,"accountNumber":"3192107323","ownerName":"Sınır","balance":-0.01,"status":"ACTIVE","accountType":"STANDARD","createdAt":"2026-12-0 |
| SinirDegerTest | bva07_baslangicBakiyesiSiniri(String, int)[2] | ✔ |  |
| SinirDegerTest | bva07_baslangicBakiyesiSiniri(String, int)[3] | ✔ |  |
| ApiDumanTest | duman01_hesapAcilir | ✔ |  |
| ApiDumanTest | duman02_hesapSorgulanir | ✔ |  |
| ApiDumanTest | duman04_olmayanHesap404 | ✘ | Multiple Failures (3 failures) |
| ApiDumanTest | duman03_paraYatirilir | ✔ |  |

**Toplam:** 148 test · 109 geçti · 39 kaldı
