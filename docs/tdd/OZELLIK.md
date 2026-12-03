# TDD özelliği: Hesap özeti (`GET /api/accounts/{accountNumber}/summary`)

Ödev 5.3'te önerilen ilk özellik. Mevcut gereksinimlerde yok, bu yüzden önce kendi mini gereksinimimizi yazdık
(testler bu belgeden türetildi, kod testlerden sonra yazıldı).

| Kod | Kural |
|---|---|
| S-1 | Hesap mevcutsa 200 OK ve şu alanlar döner: `accountNumber`, `totalDeposited`, `totalWithdrawn`, `transactionCount` |
| S-2 | `totalDeposited` = hesabın **SUCCESS** durumundaki DEPOSIT kayıtlarının tutar toplamı |
| S-3 | `totalWithdrawn` = hesabın **SUCCESS** durumundaki WITHDRAWAL kayıtlarının tutar toplamı |
| S-4 | FAILED kayıtlar toplamlara girmez; TRANSFER ve INTEREST kayıtları da bu iki toplama girmez |
| S-5 | `transactionCount` = hesabın bütün işlem kayıtlarının sayısı (SUCCESS + FAILED, her tip) |
| S-6 | Hiç işlemi olmayan hesapta toplamlar 0, sayı 0 |
| S-7 | Hesap mevcut değilse 404 Not Found (Gereksinimler §7 biçiminde) |
| S-8 | Hesap durumu (ACTIVE / FROZEN / CLOSED) özeti engellemez (R-9.4 ile tutarlı) |

## Döngü (commit geçmişinde)

| Adım | Commit mesajı | Ne yapıldı |
|---|---|---|
| 🔴 Kırmızı · `171fb1e` | `test(red): hesap özeti için başarısız test` | `integration/HesapOzetiTest` yazıldı, kod yok. Testler 404 aldı (adres yok) → kırmızı. Çıktı: `kirmizi-cikti.txt` |
| 🟢 Yeşil · `4deefc3` | `feat(green): hesap özeti endpoint'i` | Testi geçiren **en küçük** kod: hesaplama doğrudan `AccountController.getSummary` içinde bir döngüyle, sonuç `Map` |
| 🔵 Yeniden düzenleme · `e5acacb` | `refactor: özet hesaplamasını TransactionService'e taşı` | Davranış aynı, testler yeşil: hesaplama `TransactionService.summarize`'a, varlık kontrolü `AccountService.getSummary`'ye taşındı, yanıt için `AccountSummary` kaydı (record) eklendi |

## Notlar

- Döngü **hocanın şablon kodu** üzerinde yapıldı. `src/main`'e yalnızca bu özellik eklendi (`AccountSummary`, `AccountController.getSummary`,
  `AccountService.getSummary`, `TransactionService.summarize`); kasıtlı hataların hiçbirine dokunulmadı.
- Testlerde reddedilen deneme kullanılmadı: uygulama FAILED kaydı oluşturmuyor (H-03), yeni özelliğin testi mevcut bir
  kasıtlı hataya takılmamalı. S-4'ün FAILED kısmı beyaz kutuda veriyle doğrulandı (`TransactionServiceWhiteBoxTest`, WB-24).
- Şablon gelmeden önce aynı özellik kendi referans API'mizde de TDD ile yapılmıştı (`5df5a1e`, `0abffa0`, `444d8de`).
