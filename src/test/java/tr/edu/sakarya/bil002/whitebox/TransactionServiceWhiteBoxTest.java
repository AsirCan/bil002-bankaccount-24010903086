package tr.edu.sakarya.bil002.whitebox;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import tr.edu.sakarya.bil002.dto.AccountSummary;
import tr.edu.sakarya.bil002.model.Account;
import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;
import tr.edu.sakarya.bil002.service.TransactionService;

/**
 * Beyaz kutu · TransactionService. Bu sınıfta if/else yok; davranış sorgu metotlarına ve stream
 * filtrelerine gömülü. Bu yüzden her metodun ÇIKTISI, hangi kayıtları seçtiğine göre doğrulanır.
 */
@SpringBootTest
@DisplayName("Beyaz kutu · TransactionService")
class TransactionServiceWhiteBoxTest {

    private static final double TOLERANS = 0.001;

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionRepository transactionRepository;

    private String hesapAc(double bakiye) {
        return accountService.createAccount("Beyaz Kutu", "STANDARD", bakiye).getAccountNumber();
    }

    private void kayitEkle(String no, TransactionType tip, double tutar, TransactionStatus durum,
                           LocalDateTime zaman) {
        Transaction t = new Transaction(no, tip, tutar, 0.0, "beyaz kutu hazırlık", durum);
        t.setTimestamp(zaman);
        transactionRepository.save(t);
    }

    @Test
    @DisplayName("WB-20 record: SUCCESS kaydı, balanceAfter = hesabın o anki bakiyesi (§6)")
    void record_basariliKayit_bakiyeSonrasiDogru() {
        Account hesap = accountService.createAccount("Beyaz Kutu", "STANDARD", 750.0);

        Transaction kayit = transactionService.record(hesap, TransactionType.DEPOSIT, 250.0, "test");

        assertEquals(TransactionStatus.SUCCESS, kayit.getStatus());
        assertEquals(750.0, kayit.getBalanceAfter(), TOLERANS);
        assertEquals(250.0, kayit.getAmount(), TOLERANS);
    }

    @Test
    @DisplayName("WB-21 getHistory: tarihe göre azalan sıra, en yeni işlem ilk sırada (R-9.3)")
    void getHistory_tariheGoreAzalan() {
        String no = hesapAc(0.0);
        LocalDateTime simdi = LocalDateTime.now();
        kayitEkle(no, TransactionType.DEPOSIT, 1.0, TransactionStatus.SUCCESS, simdi.minusDays(2));
        kayitEkle(no, TransactionType.DEPOSIT, 3.0, TransactionStatus.SUCCESS, simdi);
        kayitEkle(no, TransactionType.DEPOSIT, 2.0, TransactionStatus.SUCCESS, simdi.minusDays(1));

        List<Transaction> gecmis = transactionService.getHistory(no);

        assertEquals(List.of(3.0, 2.0, 1.0), gecmis.stream().map(Transaction::getAmount).toList());
    }

    @Test
    @DisplayName("WB-22 getDailyWithdrawalTotal: yalnızca WITHDRAWAL + SUCCESS toplanır")
    void gunlukCekimToplami_tipVeDurumFiltresi() {
        String no = hesapAc(0.0);
        LocalDateTime simdi = LocalDateTime.now();
        kayitEkle(no, TransactionType.WITHDRAWAL, 100.0, TransactionStatus.SUCCESS, simdi);
        kayitEkle(no, TransactionType.WITHDRAWAL, 40.0, TransactionStatus.FAILED, simdi);
        kayitEkle(no, TransactionType.TRANSFER, 500.0, TransactionStatus.SUCCESS, simdi);
        kayitEkle(no, TransactionType.DEPOSIT, 900.0, TransactionStatus.SUCCESS, simdi);

        assertEquals(100.0, transactionService.getDailyWithdrawalTotal(no), TOLERANS); // §3
    }

    @Test
    @DisplayName("WB-24 summarize (TDD özelliği), status filtresi: FAILED DEPOSIT toplama girmez ama sayılır (S-4, S-5)")
    void summarize_basarisizKayit_toplamaGirmez() {
        String no = hesapAc(0.0);
        LocalDateTime simdi = LocalDateTime.now();
        kayitEkle(no, TransactionType.DEPOSIT, 200.0, TransactionStatus.SUCCESS, simdi);
        kayitEkle(no, TransactionType.DEPOSIT, 999.0, TransactionStatus.FAILED, simdi);

        AccountSummary ozet = transactionService.summarize(no);

        assertEquals(200.0, ozet.totalDeposited(), TOLERANS);
        assertEquals(0.0, ozet.totalWithdrawn(), TOLERANS);
        assertEquals(2, ozet.transactionCount());
    }

    // §3 + G-6: günlük toplamda yalnızca bugünün (00:00:00-23:59:59) çekimleri olmalı. Rapor: H-15
    @Tag("hata")
    @Test
    @DisplayName("WB-23 getDailyWithdrawalTotal: dünkü başarılı çekim bugünkü toplama girmemeli")
    void gunlukCekimToplami_dunkuCekimDahilEdilmemeli() {
        String no = hesapAc(0.0);
        kayitEkle(no, TransactionType.WITHDRAWAL, 100.0, TransactionStatus.SUCCESS, LocalDateTime.now());
        kayitEkle(no, TransactionType.WITHDRAWAL, 4_000.0, TransactionStatus.SUCCESS,
                LocalDateTime.now().minusDays(1));

        assertEquals(100.0, transactionService.getDailyWithdrawalTotal(no), TOLERANS);
    }
}
