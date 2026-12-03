# PMD statik analiz çıktısı (src/main, şablon kodu)

Kural setleri: bestpractices, errorprone, design · Komut: `mvn pmd:pmd` (CI'da bilgi amaçlı adım) · Toplam **23** bulgu

> Satır numaraları bu repodaki dosyaya göredir. `AccountService`'e TDD özelliği eklendiği için şablondaki
> özgün dosyada `getSummary` sonrasındaki satırlar 8 satır yukarıdadır (ör. 201 → 193).

## Kurala göre

| Kural | Kategori | Adet |
|---|---|---|
| DataClass | Design | 6 |
| LawOfDemeter | Design | 6 |
| MissingSerialVersionUID | Error Prone | 4 |
| GuardLogStatement | Best Practices | 4 |
| UseUtilityClass | Design | 1 |
| TooManyMethods | Design | 1 |
| UnusedFormalParameter | Best Practices | 1 |

## Bütün bulgular

| Dosya | Satır | Kural | Öncelik | Mesaj |
|---|---|---|---|---|
| BankAccountApplication.java | 7 | UseUtilityClass | 3 | This utility class has a non-private constructor |
| dto/AccountCreateRequest.java | 3 | DataClass | 3 | The class 'AccountCreateRequest' is suspected to be a Data Class (WOC=0.000%, NOPA=0, NOAM=6, WMC=8) |
| dto/DepositRequest.java | 5 | DataClass | 3 | The class 'DepositRequest' is suspected to be a Data Class (WOC=0.000%, NOPA=0, NOAM=4, WMC=6) |
| dto/TransferRequest.java | 6 | DataClass | 3 | The class 'TransferRequest' is suspected to be a Data Class (WOC=0.000%, NOPA=0, NOAM=6, WMC=8) |
| dto/WithdrawRequest.java | 5 | DataClass | 3 | The class 'WithdrawRequest' is suspected to be a Data Class (WOC=0.000%, NOPA=0, NOAM=4, WMC=6) |
| exception/AccountNotFoundException.java | 3 | MissingSerialVersionUID | 3 | Classes implementing Serializable should set a serialVersionUID |
| exception/GlobalExceptionHandler.java | 65 | GuardLogStatement | 2 | Logger calls should be surrounded by log level guards. |
| exception/GlobalExceptionHandler.java | 70 | GuardLogStatement | 2 | Logger calls should be surrounded by log level guards. |
| exception/InsufficientBalanceException.java | 3 | MissingSerialVersionUID | 3 | Classes implementing Serializable should set a serialVersionUID |
| exception/InvalidAccountStateException.java | 3 | MissingSerialVersionUID | 3 | Classes implementing Serializable should set a serialVersionUID |
| exception/LimitExceededException.java | 3 | MissingSerialVersionUID | 3 | Classes implementing Serializable should set a serialVersionUID |
| model/Account.java | 18 | DataClass | 3 | The class 'Account' is suspected to be a Data Class (WOC=11.111%, NOPA=0, NOAM=16, WMC=20) |
| model/Transaction.java | 17 | DataClass | 3 | The class 'Transaction' is suspected to be a Data Class (WOC=5.882%, NOPA=0, NOAM=16, WMC=20) |
| service/AccountService.java | 24 | TooManyMethods | 3 | This class has too many methods, consider refactoring it. |
| service/AccountService.java | 57 | GuardLogStatement | 2 | Logger calls should be surrounded by log level guards. |
| service/AccountService.java | 136 | LawOfDemeter | 3 | Call to `getStatus` on foreign value `account` (degree 1) |
| service/AccountService.java | 147 | LawOfDemeter | 3 | Call to `getStatus` on foreign value `account` (degree 1) |
| service/AccountService.java | 158 | LawOfDemeter | 3 | Call to `getStatus` on foreign value `account` (degree 1) |
| service/AccountService.java | 195 | LawOfDemeter | 3 | Call to `getStatus` on foreign value `account` (degree 1) |
| service/AccountService.java | 197 | LawOfDemeter | 3 | Call to `getStatus` on foreign value `account` (degree 1) |
| service/AccountService.java | 201 | UnusedFormalParameter | 3 | Avoid unused method parameters such as 'target'. |
| service/AccountService.java | 202 | LawOfDemeter | 3 | Call to `getStatus` on foreign value `source` (degree 1) |
| service/TransactionService.java | 33 | GuardLogStatement | 2 | Logger calls should be surrounded by log level guards. |

## Değerlendirme

- **UnusedFormalParameter, `AccountService.validateTransferParties` (`target`)**: tek **anlamlı** bulgu. Metot hedef hesabı
  parametre olarak alıyor ama hiç kullanmıyor; yani hedef hesabın durumu kontrol edilmiyor. Bu, testle kanıtlanan **H-11**'in
  (FROZEN/CLOSED hedefe transfer) statik analizdeki izidir. Aynı yerde aynı-hesap kontrolü de yok (H-12).
- GuardLogStatement, MissingSerialVersionUID, TooManyMethods: geçerli ama düşük önemli kod kalitesi bulguları.
- DataClass, LawOfDemeter, UseUtilityClass: bu proje için yanlış alarm (false positive): DTO/entity sınıfları bilerek veri
  taşıyor, getter çağrıları basit, `BankAccountApplication` Spring Boot giriş sınıfı.
