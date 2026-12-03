package tr.edu.sakarya.bil002.integration;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/**
 * Entegrasyon testleri: HTTP katmanından veritabanına kadar tüm akışı test edin.
 * Endpoint ve durum kodları için docs/API.md belgesine bakın.
 *
 * MockMvc isteği Spring MVC katmanına doğrudan verir (controller → servis → repository → H2).
 * Her endpoint için en az bir başarılı ve bir hatalı istek: durum kodu + JSON gövdesi doğrulanır.
 * Hatayı yakalayan doğrulamalar AYRI metotlardadır ki @hata etiketi yalnızca onlara konabilsin.
 * Test ID önekleri MVC-xx; Postman koleksiyonundaki istekler ayrıca API-xx ile numaralıdır.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@DisplayName("Entegrasyon · AccountController (MockMvc)")
class AccountControllerIntegrationTest {

    private static final String OLMAYAN = "9999999999";

    @Autowired
    private MockMvc mockMvc;

    private ResultActions postJson(String yol, String govde) throws Exception {
        return mockMvc.perform(post(yol).contentType(MediaType.APPLICATION_JSON).content(govde));
    }

    private String hesapAc(String tur, String bakiye) throws Exception {
        String yanit = postJson("/api/accounts",
                "{\"ownerName\":\"MockMvc\",\"accountType\":\"" + tur + "\",\"initialBalance\":" + bakiye + "}")
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(yanit, "$.accountNumber");
    }

    // ===================== Şablon iskeleti =====================

    // R-10.2: hesap mevcut değilse 404 Not Found döner. Rapor: H-01
    @Tag("hata")
    @Test
    @DisplayName("MVC-07: GET /api/accounts/{olmayan} → 404 ve §7 hata gövdesi")
    void getAccount_bulunamayan_404Donmeli() throws Exception {
        mockMvc.perform(get("/api/accounts/" + OLMAYAN))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("MVC-01: POST /api/accounts geçerli → 201 ve hesap JSON'u")
    void createAccount_gecerliIstek_201Donmeli() throws Exception {
        postJson("/api/accounts", "{\"ownerName\":\"Ayşe\",\"accountType\":\"PREMIUM\",\"initialBalance\":250.5}")
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)) // G-3
                .andExpect(jsonPath("$.accountNumber").value(matchesPattern("[1-9][0-9]{9}"))) // §2.1
                .andExpect(jsonPath("$.status").value("ACTIVE")) // R-1.6
                .andExpect(jsonPath("$.accountType").value("PREMIUM"))
                .andExpect(jsonPath("$.balance").value(250.5));
    }

    @Test
    @DisplayName("MVC-08: POST deposit aktif hesap → 200 ve güncel bakiye")
    void deposit_aktifHesap_200Donmeli() throws Exception {
        String no = hesapAc("STANDARD", "1000");

        postJson("/api/accounts/" + no + "/deposit", "{\"amount\":500}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(1500)); // R-2.5
    }

    // ===================== Hesap açma =====================

    // R-1.4: negatif başlangıç bakiyesi reddedilir (§7: 400). Rapor: H-02
    @Tag("hata")
    @Test
    @DisplayName("MVC-02: POST /api/accounts negatif başlangıç bakiyesi → 400")
    void api02_hesapAc_negatifBakiye_400() throws Exception {
        postJson("/api/accounts", "{\"ownerName\":\"Ali\",\"accountType\":\"STANDARD\",\"initialBalance\":-0.01}")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("MVC-03: POST /api/accounts geçersiz tür → 400 ve §7 hata gövdesi")
    void api03_hesapAc_gecersizTur_400() throws Exception {
        postJson("/api/accounts", "{\"ownerName\":\"Ali\",\"accountType\":\"GOLD\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400)) // §7 biçimi
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/accounts"))
                .andExpect(jsonPath("$.timestamp").exists());
    }

    @Test
    @DisplayName("MVC-03b: POST /api/accounts bozuk JSON → 400")
    void api03b_hesapAc_bozukJson_400() throws Exception {
        postJson("/api/accounts", "{\"ownerName\": ").andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("MVC-05: GET /api/accounts → 200 ve dizi")
    void api05_tumHesaplar_200() throws Exception {
        hesapAc("STANDARD", "1");

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("MVC-06: GET /api/accounts/{no} var → 200 ve hesap")
    void api06_hesapSorgula_200() throws Exception {
        String no = hesapAc("STANDARD", "10");

        mockMvc.perform(get("/api/accounts/" + no))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value(no)); // R-10.1
    }

    // ===================== Yatırma / çekme =====================

    @Test
    @DisplayName("MVC-09: POST deposit limit üstü → 422")
    void api09_yatirma_limitUstu_422() throws Exception {
        String no = hesapAc("STANDARD", "1000");

        postJson("/api/accounts/" + no + "/deposit", "{\"amount\":10000.01}")
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.status").value(422));
    }

    @Test
    @DisplayName("MVC-09b: POST deposit eksik amount / gövdesiz → 400")
    void api09b_yatirma_eksikAlan_400() throws Exception {
        String no = hesapAc("STANDARD", "1000");

        postJson("/api/accounts/" + no + "/deposit", "{}").andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/accounts/" + no + "/deposit")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("MVC-10: POST deposit FROZEN hesap → 409")
    void api10_yatirma_dondurulmus_409() throws Exception {
        String no = hesapAc("STANDARD", "100");
        mockMvc.perform(post("/api/accounts/" + no + "/freeze"));

        postJson("/api/accounts/" + no + "/deposit", "{\"amount\":10}")
                .andExpect(status().isConflict()); // R-2.3
    }

    @Test
    @DisplayName("MVC-11: POST withdraw geçerli → 200 ve güncel bakiye")
    void api11_cekme_200() throws Exception {
        String no = hesapAc("STANDARD", "1000");

        postJson("/api/accounts/" + no + "/withdraw", "{\"amount\":200}")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(800)); // R-3.6
    }

    @Test
    @DisplayName("MVC-12: POST withdraw olmayan hesap → 404")
    void api12_cekme_olmayanHesap_404() throws Exception {
        postJson("/api/accounts/" + OLMAYAN + "/withdraw", "{\"amount\":200}")
                .andExpect(status().isNotFound()); // R-3.1
    }

    // ===================== Faiz =====================

    // R-8.3: 2500,50 × 0,05 / 12 = 10,42 → yeni bakiye 2510,92 (belgedeki örnek). Rapor: H-04
    @Tag("hata")
    @Test
    @DisplayName("MVC-13: POST interest PREMIUM 2500,50 → 200 ve bakiye 2510,92")
    void api13_faiz_kurusluSonuc_200() throws Exception {
        String no = hesapAc("PREMIUM", "2500.50");

        mockMvc.perform(post("/api/accounts/" + no + "/interest"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(2510.92));
    }

    @Test
    @DisplayName("MVC-14: POST interest FROZEN → 409")
    void api14_faiz_dondurulmus_409() throws Exception {
        String donuk = hesapAc("STANDARD", "100");
        mockMvc.perform(post("/api/accounts/" + donuk + "/freeze"));

        mockMvc.perform(post("/api/accounts/" + donuk + "/interest"))
                .andExpect(status().isConflict()); // R-8.1
    }

    // ===================== İşlem geçmişi =====================

    @Test
    @DisplayName("MVC-18/19: GET transactions → 200 en yeni önce, olmayan → 404")
    void api18_19_islemGecmisi() throws Exception {
        String no = hesapAc("STANDARD", "100");
        postJson("/api/accounts/" + no + "/deposit", "{\"amount\":10}");
        postJson("/api/accounts/" + no + "/withdraw", "{\"amount\":5}");

        mockMvc.perform(get("/api/accounts/" + no + "/transactions"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].type").value("WITHDRAWAL")) // R-9.3
                .andExpect(jsonPath("$[0].balanceAfter").value(105));
        mockMvc.perform(get("/api/accounts/" + OLMAYAN + "/transactions"))
                .andExpect(status().isNotFound()); // R-9.1
    }

    // ===================== Durum geçişleri =====================

    @Test
    @DisplayName("MVC-22: POST freeze ACTIVE → 200 FROZEN")
    void api22_dondurma_200() throws Exception {
        String no = hesapAc("STANDARD", "100");

        mockMvc.perform(post("/api/accounts/" + no + "/freeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"))
                .andExpect(jsonPath("$.balance").value(100)); // R-5.2
    }

    // R-5.1: zaten FROZEN olan hesap için dondurma reddedilir (§7: 409). Rapor: H-09
    @Tag("hata")
    @Test
    @DisplayName("MVC-23: POST freeze zaten FROZEN → 409")
    void api23_dondurma_tekrar_409() throws Exception {
        String no = hesapAc("STANDARD", "100");
        mockMvc.perform(post("/api/accounts/" + no + "/freeze"));

        mockMvc.perform(post("/api/accounts/" + no + "/freeze"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    @DisplayName("MVC-24/25: POST unfreeze FROZEN → 200 ACTIVE, ACTIVE → 409")
    void api24_25_dondurmaKaldirma() throws Exception {
        String no = hesapAc("STANDARD", "100");
        mockMvc.perform(post("/api/accounts/" + no + "/freeze"));

        mockMvc.perform(post("/api/accounts/" + no + "/unfreeze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ACTIVE"));
        mockMvc.perform(post("/api/accounts/" + no + "/unfreeze"))
                .andExpect(status().isConflict()); // R-6.1
    }

    // R-7.2: bakiyesi olan hesap kapatılamaz (§7: 409). Rapor: H-08
    @Tag("hata")
    @Test
    @DisplayName("MVC-26: POST close bakiyesi 0,01 olan hesap → 409")
    void api26_kapatma_bakiyeli_409() throws Exception {
        String bakiyeli = hesapAc("STANDARD", "0.01");

        mockMvc.perform(post("/api/accounts/" + bakiyeli + "/close"))
                .andExpect(status().isConflict());
    }

    @Test
    @DisplayName("MVC-27: POST close bakiye 0 → 200 CLOSED")
    void api27_kapatma_bakiyeSifir_200() throws Exception {
        String sifir = hesapAc("STANDARD", "0");

        mockMvc.perform(post("/api/accounts/" + sifir + "/close"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CLOSED")); // R-7.3
    }
}
