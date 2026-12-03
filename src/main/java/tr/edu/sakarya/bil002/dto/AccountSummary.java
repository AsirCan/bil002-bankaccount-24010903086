package tr.edu.sakarya.bil002.dto;

/**
 * TDD özelliği (öğrenci ekledi): hesap özeti yanıtı, bkz. docs/tdd/OZELLIK.md.
 * Yalnızca SUCCESS durumundaki DEPOSIT ve WITHDRAWAL kayıtları toplanır; sayı bütün kayıtları içerir.
 */
public record AccountSummary(String accountNumber, double totalDeposited, double totalWithdrawn,
                             int transactionCount) {
}
