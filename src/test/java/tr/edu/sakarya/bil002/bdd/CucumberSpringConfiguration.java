package tr.edu.sakarya.bil002.bdd;

import io.cucumber.spring.CucumberContextConfiguration;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Cucumber adımlarının Spring bean'lerine (@Autowired) erişebilmesini sağlar.
 * Bu sınıftan yalnızca bir tane olmalıdır.
 *
 * Değişiklik (öğrenci): RANDOM_PORT. Uygulama gerçek bir HTTP sunucusu olarak rastgele bir portta
 * açılır; böylece kendi adım sınıflarımız (OrtakAdimlar, ParaIslemleriAdimlari ...) API'yi HTTP ile
 * çağırabilir. Şablondaki örnek ParaYatirmaAdimlari servisi doğrudan çağırmaya devam eder.
 */
@CucumberContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class CucumberSpringConfiguration {
}
