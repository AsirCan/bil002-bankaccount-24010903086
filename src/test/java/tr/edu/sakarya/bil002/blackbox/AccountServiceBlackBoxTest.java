package tr.edu.sakarya.bil002.blackbox;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit.jupiter.SpringExtension;

import tr.edu.sakarya.bil002.exception.InsufficientBalanceException;
import tr.edu.sakarya.bil002.exception.InvalidAccountStateException;
import tr.edu.sakarya.bil002.exception.LimitExceededException;
import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Kara kutu testleri: yalnızca docs/GEREKSINIMLER.md belgesine bakarak yazılmalıdır.
 * Kaynak kodu okumadan, girdi/çıktı davranışını test edin.
 *
 * Şablondaki 20 iskelet metot (KK-01..KK-20) SERVİS katmanında dolduruldu: AccountService doğrudan
 * çağrılır, hata bir istisna (exception) olarak beklenir (GEREKSINIMLER §7: 400 geçersiz girdi →
 * IllegalArgumentException, 409 durum → InvalidAccountStateException, 422 → bakiye/limit istisnası).
 * Aynı teknikler HTTP katmanında daha geniş tablolarla ayrı sınıflardadır: DenklikSinifiTest (EP),
 * SinirDegerTest (BVA), KararTablosuTest, DurumGecisTest.
 * Kural: her test kendi YENİ hesabını açar (testler aynı bellek içi veritabanını paylaşır).
 */
@ExtendWith(SpringExtension.class)
@SpringBootTest
@DisplayName("Kara kutu · AccountService (şablon iskeleti, KK-01..KK-20)")
class AccountServiceBlackBoxTest {

    private static final double TOLERANS = 0.001; // G-2

    @Autowired
    private AccountService accountService;

    private String hesapAc(String tur, double bakiye) {
        return accountService.createAccount("Kara Kutu", tur, bakiye).getAccountNumber();
    }

    private double bakiye(String no) {
        return accountService.getAccount(no).getBalance();
    }

    private AccountStatus durum(String no) {
        return accountService.getAccount(no).getStatus();
    }

    // ===================== EP TESTLERİ — Denklik Sınıfı Bölümleme =====================

    @Test
    @DisplayName("KK-01 (EP, geçerli sınıf): aktif hesaba 500 TL yatırılır, bakiye 1500 ve DEPOSIT/SUCCESS kaydı")
    void deposit_gecerliMiktar_basarili() {
        String no = hesapAc("STANDARD", 1000.0);

        accountService.deposit(no, 500.0);

        assertEquals(1500.0, bakiye(no), TOLERANS); // R-2.5
        assertTrue(accountService.getTransactionHistory(no).stream()
                .anyMatch(t -> t.getType() == TransactionType.DEPOSIT
                        && t.getStatus() == TransactionStatus.SUCCESS), "R-2.6: DEPOSIT/SUCCESS kaydı yok");
    }

    // R-2.2: amount <= 0 (0 dahil) reddedilir. Rapor: H-05
    @Tag("hata")
    @Test
    @DisplayName("KK-02 (EP, geçersiz sınıf amount = 0): 0 TL yatırma reddedilmeli")
    void deposit_sifirMiktar_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, 0.0));

        assertEquals(1000.0, bakiye(no), TOLERANS); // G-4
    }

    @Test
    @DisplayName("KK-03 (EP, geçersiz sınıf amount < 0): -100 TL yatırma reddedilmeli")
    void deposit_negatifMiktar_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, -100.0)); // R-2.2

        assertEquals(1000.0, bakiye(no), TOLERANS); // G-4
    }

    @Test
    @DisplayName("KK-04 (EP, geçersiz durum FROZEN): dondurulmuş hesaba yatırma reddedilmeli")
    void deposit_dondurulmusHesap_reddedilmeli() {
        String no = hesapAc("STANDARD", 250.0);
        accountService.freezeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.deposit(no, 100.0)); // R-2.3

        assertEquals(250.0, bakiye(no), TOLERANS);
        assertEquals(AccountStatus.FROZEN, durum(no)); // G-4
    }

    @Test
    @DisplayName("KK-05 (EP, geçersiz durum CLOSED): kapalı hesaba yatırma reddedilmeli")
    void deposit_kapaliHesap_reddedilmeli() {
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.deposit(no, 100.0)); // R-2.3

        assertEquals(0.0, bakiye(no), TOLERANS);
        assertEquals(AccountStatus.CLOSED, durum(no)); // G-4
    }

    // ===================== BVA TESTLERİ — Sınır Değer Analizi =====================

    // R-2.2: alt sınır 0 geçersiz tarafta kalır (0 dahil reddedilir). Rapor: H-05
    @Tag("hata")
    @Test
    @DisplayName("KK-06 (BVA, alt sınır): tam 0 TL yatırma reddedilmeli, bakiye değişmemeli")
    void deposit_sifirTL_sinirDegeri() {
        String no = hesapAc("PREMIUM", 50.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.deposit(no, 0.0));

        assertEquals(50.0, bakiye(no), TOLERANS); // G-4
    }

    @Test
    @DisplayName("KK-07 (BVA, alt sınır + 1 kuruş): 0,01 TL en küçük geçerli tutar, kabul edilmeli")
    void deposit_birKurus_minimumGecerli() {
        String no = hesapAc("STANDARD", 0.0);

        accountService.deposit(no, 0.01); // G-1: en küçük birim 1 kuruş

        assertEquals(0.01, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("KK-08 (BVA, üst sınır): STANDARD hesaba tam 10.000 TL yatırılabilmeli (limit dahil)")
    void deposit_standartMaksimum_10000TL() {
        String no = hesapAc("STANDARD", 0.0);

        accountService.deposit(no, 10_000.0); // Bölüm 3: limitler kapsayıcıdır

        assertEquals(10_000.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("KK-09 (BVA, üst sınır + 1 kuruş): STANDARD hesaba 10.000,01 TL reddedilmeli")
    void deposit_standartMaksimumuAsan_10001TL() {
        // İskelet adı "10001TL" diyor; sınırın hemen üstü 1 kuruş fazlasıdır (G-1), o yüzden 10.000,01.
        String no = hesapAc("STANDARD", 0.0);

        assertThrows(LimitExceededException.class, () -> accountService.deposit(no, 10_000.01)); // R-2.4

        assertEquals(0.0, bakiye(no), TOLERANS);
    }

    // R-3.4: bakiyenin tamamı çekilebilir (amount <= bakiye). Rapor: H-06
    @Tag("hata")
    @Test
    @DisplayName("KK-10 (BVA, sınır amount = bakiye): bakiyenin tamamı çekilebilmeli, bakiye 0 olmalı")
    void withdraw_tamBakiye_cekilebilmeli() {
        String no = hesapAc("STANDARD", 1000.0);

        assertDoesNotThrow(() -> accountService.withdraw(no, 1000.0), "R-3.4: tam bakiye çekilebilmeliydi");

        assertEquals(0.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("KK-11 (BVA, sınır + 1 kuruş): bakiyeden 0,01 fazla çekim reddedilmeli")
    void withdraw_bakiyedenFazla_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);

        assertThrows(InsufficientBalanceException.class, () -> accountService.withdraw(no, 1000.01)); // R-3.4

        assertEquals(1000.0, bakiye(no), TOLERANS);
    }

    // ===================== DURUM GEÇİŞ TESTLERİ =====================

    @Test
    @DisplayName("KK-12 (ST): ACTIVE → freeze → FROZEN, bakiye korunur")
    void hesap_aktiftenDonduruldu() {
        String no = hesapAc("STANDARD", 300.0);

        accountService.freezeAccount(no);

        assertEquals(AccountStatus.FROZEN, durum(no)); // R-5.2
        assertEquals(300.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("KK-13 (ST): FROZEN → unfreeze → ACTIVE, bakiye korunur")
    void hesap_donduruldutanAktife() {
        String no = hesapAc("STANDARD", 300.0);
        accountService.freezeAccount(no);

        accountService.unfreezeAccount(no);

        assertEquals(AccountStatus.ACTIVE, durum(no)); // R-6.2
        assertEquals(300.0, bakiye(no), TOLERANS);
    }

    @Test
    @DisplayName("KK-14 (ST): ACTIVE, bakiye 0 → close → CLOSED")
    void hesap_aktiftenKapali() {
        String no = hesapAc("STANDARD", 0.0);

        accountService.closeAccount(no);

        assertEquals(AccountStatus.CLOSED, durum(no)); // R-7.3
    }

    @Test
    @DisplayName("KK-15 (ST): CLOSED son durumdur; unfreeze, freeze ve close reddedilir")
    void hesap_kapaliHesapYenidenAcilamaz() {
        String no = hesapAc("STANDARD", 0.0);
        accountService.closeAccount(no);

        assertThrows(InvalidAccountStateException.class, () -> accountService.unfreezeAccount(no)); // R-6.1, R-7.4
        assertThrows(InvalidAccountStateException.class, () -> accountService.freezeAccount(no)); // R-5.1
        assertThrows(InvalidAccountStateException.class, () -> accountService.closeAccount(no)); // R-7.1

        assertEquals(AccountStatus.CLOSED, durum(no));
    }

    @Test
    @DisplayName("KK-16 (ST): FROZEN, bakiye 0 → close → CLOSED")
    void hesap_dondurulmusHesapKapatma_bakiyeSifirsa() {
        String no = hesapAc("PREMIUM", 0.0);
        accountService.freezeAccount(no);

        accountService.closeAccount(no);

        assertEquals(AccountStatus.CLOSED, durum(no)); // §4.2 FROZEN + bakiye = 0
    }

    // ===================== KARAR TABLOSU — Transfer kuralları =====================

    @Test
    @DisplayName("KK-17 (KT, K1): ikisi de ACTIVE, bakiye yeterli → transfer başarılı, iki TRANSFER kaydı")
    void transfer_ikisiDeAktif_basarili() {
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 500.0);

        accountService.transfer(kaynak, hedef, 300.0);

        assertEquals(700.0, bakiye(kaynak), TOLERANS); // R-4.6
        assertEquals(800.0, bakiye(hedef), TOLERANS);
        assertTrue(accountService.getTransactionHistory(kaynak).stream()
                .anyMatch(t -> t.getType() == TransactionType.TRANSFER)); // R-4.7
        assertTrue(accountService.getTransactionHistory(hedef).stream()
                .anyMatch(t -> t.getType() == TransactionType.TRANSFER));
    }

    @Test
    @DisplayName("KK-18 (KT): kaynak FROZEN → transfer reddedilmeli, bakiyeler değişmemeli")
    void transfer_kaynakDondurulmus_reddedilmeli() {
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 500.0);
        accountService.freezeAccount(kaynak);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(kaynak, hedef, 300.0)); // R-4.3

        assertEquals(1000.0, bakiye(kaynak), TOLERANS);
        assertEquals(500.0, bakiye(hedef), TOLERANS);
    }

    // R-4.3: her iki hesap da ACTIVE olmalı, hedef FROZEN ise reddedilir. Rapor: H-11
    @Tag("hata")
    @Test
    @DisplayName("KK-19 (KT): hedef FROZEN → transfer reddedilmeli, bakiyeler değişmemeli")
    void transfer_hedefDondurulmus_reddedilmeli() {
        String kaynak = hesapAc("STANDARD", 1000.0);
        String hedef = hesapAc("STANDARD", 500.0);
        accountService.freezeAccount(hedef);

        assertThrows(InvalidAccountStateException.class,
                () -> accountService.transfer(kaynak, hedef, 300.0));

        assertEquals(1000.0, bakiye(kaynak), TOLERANS);
        assertEquals(500.0, bakiye(hedef), TOLERANS);
    }

    // R-4.4: aynı hesaba transfer reddedilir (§7: 400). Rapor: H-12
    @Tag("hata")
    @Test
    @DisplayName("KK-20 (KT): fromAccount == toAccount → transfer reddedilmeli")
    void transfer_ayniHesap_reddedilmeli() {
        String no = hesapAc("STANDARD", 1000.0);

        assertThrows(IllegalArgumentException.class, () -> accountService.transfer(no, no, 100.0));

        assertEquals(1000.0, bakiye(no), TOLERANS);
    }
}
