package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.AccountNotFoundException;
import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Beyaz kutu testleri: kaynak kodu inceleyerek dal kapsama (branch coverage) hedefleyin.
 * Her if-else dalı için en az bir test olmalı. Kapsama raporu: mvn test → target/site/jacoco/index.html
 *
 * Her testin DisplayName'inde hangi metodun hangi dalını kapsadığı yazar (WB-xx).
 * Dal listesi: docs/RAPOR.md Bölüm 3. Zamana bağlı kural (G-6, "dünkü çekim") için gün beklenmez:
 * TransactionRepository ile zaman damgası DÜN olan bir işlem kaydı hazırlanır (beyaz kutu: başlangıç
 * durumunu veriyle kontrol etmek, ODEV_REHBERI SSS).
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
@DisplayName("Beyaz kutu · AccountService dalları")
class AccountServiceWhiteBoxTest {

    private static final double TOLERANS = 0.001;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionRepository transactionRepository;

    private String hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Beyaz Kutu", tur, bakiye).getAccountNumber();
    }

    private double bakiye(String no) {
        return accountService.getAccount(no).getBalance();
    }

    /** Geçmiş tarihli (ya da bugünkü) bir işlem kaydını doğrudan veritabanına yazar. */
    private void kayitEkle(String no, TransactionType tip, double tutar, TransactionStatus durum,
                           LocalDateTime zaman) {
        Transaction t = new Transaction(no, tip, tutar, 0.0, "beyaz kutu hazırlık", durum);
        t.setTimestamp(zaman); // @PrePersist zaman damgası boşsa doldurur, doluysa dokunmaz
        transactionRepository.save(t);
    }

    // ===================== Şablon iskeleti: calculateInterest =====================

    // R-8.3: aylık faiz = bakiye × oran / 12, kuruşa yuvarlanır. 1000 × 0,03 / 12 = 2,50. Rapor: H-04
    @Tag("hata")
    @Test
    @DisplayName("WB-01 calculateInterest, PREMIUM değil dalı (oran 3): 1000 TL → faiz 2,50, bakiye 1002,50")
    void calculateInterest_standartHesap_dogruFaiz() {
        String no = hesapAc("STANDARD", 1000.0);

        accountService.calculateInterest(no);

        assertEquals(1002.50, bakiye(no), TOLERANS);
    }

    // R-8.3: 1000 × 0,05 / 12 = 4,1666 → 4,17. Rapor: H-04
    @Tag("hata")
    @Test
    @DisplayName("WB-02 calculateInterest, PREMIUM dalı (oran 5): 1000 TL → faiz 4,17, bakiye 1004,17")
    void calculateInterest_premiumHesap_dogruFaiz() {
        String no = hesapAc("PREMIUM", 1000.0);

        accountService.calculateInterest(no);

        assertEquals(1004.17, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-03 calculateInterest, tam bölünen tutar: 12.000 TL STANDARD → 12.030 ve INTEREST kaydı")
    void calculateInterest_tamBolunenTutar_dogruFaiz() {
        String no = hesapAc("STANDARD", 12_000.0);

        accountService.calculateInterest(no);

        assertEquals(12_030.0, bakiye(no), TOLERANS); // R-8.4
        Transaction son = accountService.getTransactionHistory(no).get(0);
        assertEquals(TransactionType.INTEREST, son.getType()); // R-8.5
        assertEquals(30.0, son.getAmount(), TOLERANS);
    }

    @Test
    @DisplayName("WB-04 calculateInterest → requireActive, aktif değil dalı: FROZEN hesaba faiz reddedilir")
    void calculateInterest_dondurulmusHesap_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.calculateInterest(no)); // R-8.1
        assertEquals(1000.0, bakiye(no), TOLERANS);
    }

    // ===================== Şablon iskeleti: checkDailyWithdrawalLimit =====================

    @Test
    @DisplayName("WB-05 checkDailyWithdrawalLimit, STANDARD dalı: bugün toplam tam 5.000 kabul, +0,01 red")
    void withdraw_gunlukLimitKontrol_standart() {
        String no = hesapAc("STANDARD", 10_000.0);
        accountService.withdraw(no, 3_000.0);
        accountService.withdraw(no, 2_000.0); // toplam tam 5.000 (limit dahil)

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 0.01)); // R-3.5

        assertEquals(5_000.0, bakiye(no), TOLERANS);
    }

    // §3: PREMIUM günlük toplam tam 20.000 çekilebilir (limit dahil, "<="). Rapor: H-07
    @Tag("hata")
    @Test
    @DisplayName("WB-06 checkDailyWithdrawalLimit, PREMIUM dalı: bugün toplam tam 20.000 kabul edilmeli")
    void withdraw_gunlukLimitKontrol_premium() {
        String no = hesapAc("PREMIUM", 30_000.0);
        accountService.withdraw(no, 15_000.0);

        assertDoesNotThrow(() -> accountService.withdraw(no, 5_000.0), "toplam 20.000 limit dahilinde");

        assertEquals(10_000.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-07 checkDailyWithdrawalLimit, PREMIUM limit aşımı dalı: 20.000,01 reddedilir")
    void withdraw_premiumLimitAsimi_reddedilmeli() {
        String no = hesapAc("PREMIUM", 30_000.0);

        assertThrows(LimitExceededException.class, () -> accountService.withdraw(no, 20_000.01));
        assertEquals(30_000.0, bakiye(no), TOLERANS);
    }

    // §3 + G-6: yalnızca O GÜN yapılan başarılı çekimler toplanır, önceki günlerinki sayılmaz. Rapor: H-15
    @Tag("hata")
    @Test
    @DisplayName("WB-08 getDailyWithdrawalTotal: DÜN çekilen 5.000 TL bugünkü limite sayılmamalı")
    void withdraw_dunkuCekim_bugunkuLimiteSayilmamali() {
        String no = hesapAc("STANDARD", 10_000.0);
        kayitEkle(no, TransactionType.WITHDRAWAL, 5_000.0, TransactionStatus.SUCCESS,
                LocalDateTime.now().minusDays(1));

        assertDoesNotThrow(() -> accountService.withdraw(no, 100.0), "dünkü çekim bugünün limitini doldurmamalı");

        assertEquals(9_900.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-09 getDailyWithdrawalTotal, status filtresi: bugünkü FAILED çekim limite sayılmaz")
    void withdraw_basarisizCekim_limiteSayilmamali() {
        String no = hesapAc("STANDARD", 10_000.0);
        kayitEkle(no, TransactionType.WITHDRAWAL, 5_000.0, TransactionStatus.FAILED, LocalDateTime.now());

        accountService.withdraw(no, 100.0); // §6 dipnot: FAILED kayıtlar günlük limite dahil edilmez

        assertEquals(9_900.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-10 getDailyWithdrawalTotal, type filtresi: bugünkü transfer çekim limitine sayılmaz")
    void withdraw_transferSonrasi_limiteSayilmamali() {
        String kaynak = hesapAc("STANDARD", 10_000.0);
        String hedef = hesapAc("STANDARD", 0.0);
        accountService.transfer(kaynak, hedef, 5_000.0);

        accountService.withdraw(kaynak, 5_000.0 - 0.01); // R-4.8: transfer limite dahil değil

        assertEquals(0.01, bakiye(kaynak), TOLERANS);
    }

    // ===================== createAccount =====================

    @Test
    @DisplayName("WB-11 createAccount, ad koşulu (MC/DC): null → red, yalnız boşluk → red, geçerli → kabul")
    void createAccount_adKosulu_mcdc() {
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount(null, "STANDARD", 0.0));
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount("   ", "STANDARD", 0.0));
        assertEquals("Ali", accountService.createAccount("Ali", "STANDARD", 0.0).getOwnerName()); // R-1.1
    }

    @Test
    @DisplayName("WB-12 createAccount, tür koşulu: küçük harf 'standard' ve null reddedilir, PREMIUM kabul")
    void createAccount_turKosulu() {
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount("Ali", "standard", 0.0));
        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount("Ali", null, 0.0));
        assertEquals("PREMIUM", accountService.createAccount("Ali", "PREMIUM", 0.0).getAccountType()); // R-1.2
    }

    @Test
    @DisplayName("WB-13 createAccount, initialBalance null dalı: bakiye 0,0 ve 10 haneli numara")
    void createAccount_baslangicBakiyesiNull_sifir() {
        String no = accountService.createAccount("Ali", "STANDARD", null).getAccountNumber();

        assertEquals(0.0, bakiye(no), TOLERANS); // R-1.3
        assertTrue(no.matches("[1-9][0-9]{9}"), "R-1.5 / §2.1: 10 hane, ilk hane 0 değil"); // R-1.5
        assertTrue(accountService.getTransactionHistory(no).isEmpty(), "R-1.7: açılışta işlem kaydı olmaz");
    }

    // ===================== deposit / withdraw / transfer giriş kontrolleri =====================

    @Test
    @DisplayName("WB-14 deposit, amount == null dalı ve PREMIUM limit dalı (50.000 kabul, 50.000,01 red)")
    void deposit_nullVePremiumLimit() {
        String no = hesapAc("PREMIUM", 0.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, null));
        accountService.deposit(no, 50_000.0);
        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 50_000.01)); // R-2.4

        assertEquals(50_000.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-15 withdraw, amount null ve 0 dalları reddedilir; olmayan hesap → AccountNotFoundException")
    void withdraw_gecersizTutarVeOlmayanHesap() {
        String no = hesapAc("STANDARD", 100.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, null));
        assertThrows(IllegalArgumentException.class, () -> accountService.withdraw(no, 0.0)); // R-3.2
        assertThrows(AccountNotFoundException.class, () -> accountService.withdraw("1000000009", 10.0)); // R-3.1

        assertEquals(100.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("WB-16 transfer dalları: amount null/0 red, bakiye yetersiz red, tam bakiye kabul")
    void transfer_tutarVeBakiyeDallari() {
        String kaynak = hesapAc("STANDARD", 500.0);
        String hedef = hesapAc("STANDARD", 0.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(kaynak, hedef, null));
        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(kaynak, hedef, 0.0)); // R-4.1
        assertThrows(InsufficientBalanceException.class,
                () -> accountService.transfer(kaynak, hedef, 500.01)); // R-4.5
        accountService.transfer(kaynak, hedef, 500.0); // R-4.5: bakiyenin tamamı transfer edilebilir

        assertEquals(0.0, bakiye(kaynak), TOLERANS);
        assertEquals(500.0, bakiye(hedef), TOLERANS);
    }

    @Test
    @DisplayName("WB-17 transfer, kaynak CLOSED dalı ve olmayan hedef → reddedilir, bakiye değişmez")
    void transfer_kaynakKapaliVeOlmayanHedef() {
        String kapali = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(kapali);
        String aktif = hesapAc("STANDARD", 100.0);

        assertThrows(InvalidAccountStateException.class, () -> accountService.transfer(kapali, aktif, 10.0));
        assertThrows(AccountNotFoundException.class, () -> accountService.transfer(aktif, "1000000009", 10.0));

        assertEquals(100.0, bakiye(aktif), TOLERANS); // R-4.2, G-4
    }

    // ===================== Durum metotları ve sorgular =====================

    @Test
    @DisplayName("WB-18 unfreeze, FROZEN değil dalı: ACTIVE hesapta reddedilir")
    void unfreeze_aktifHesap_reddedilmeli() {
        String no = hesapAc("STANDARD", 0.0);

        assertThrows(InvalidAccountStateException.class, () -> accountService.unfreezeAccount(no)); // R-6.1
    }

    @Test
    @DisplayName("WB-19 sorgular: findAccount boş Optional, getAccount 404 istisnası, getAllAccounts listeler")
    void sorgular_bulunanVeBulunamayan() {
        String no = hesapAc("STANDARD", 0.0);

        assertTrue(accountService.findAccount("1000000009").isEmpty());
        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount("1000000009")); // R-10.2
        assertThrows(AccountNotFoundException.class,
                () -> accountService.getTransactionHistory("1000000009")); // R-9.1
        assertTrue(accountService.getAllAccounts().stream().anyMatch(a -> a.getAccountNumber().equals(no)));
    }
}
