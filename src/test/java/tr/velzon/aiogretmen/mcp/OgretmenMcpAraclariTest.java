package tr.velzon.aiogretmen.mcp;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.server.McpServerFeatures.SyncToolSpecification;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import io.modelcontextprotocol.spec.McpSchema.TextContent;
import com.fasterxml.jackson.databind.JsonNode;
import org.junit.jupiter.api.Test;
import org.springframework.dao.QueryTimeoutException;
import tr.velzon.aiogretmen.service.AtolyeKatalogService;
import tr.velzon.aiogretmen.service.IlerlemeService;
import tr.velzon.aiogretmen.service.KaynakService;
import tr.velzon.aiogretmen.service.KullanimService;
import tr.velzon.aiogretmen.service.MufredatService;
import tr.velzon.aiogretmen.types.BulunamadiException;
import tr.velzon.aiogretmen.types.HaftaDetay;
import tr.velzon.aiogretmen.types.HaftaOzeti;
import tr.velzon.aiogretmen.types.QuizSonucKaydi;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * MCP araçlarının LLM'siz servislere doğru bağlandığını ve doğru JSON döndürdüğünü doğrular.
 * (LLM-izolasyonunun derleme-zamanı garantisi {@code MimariTestleri.claude_yalniz_ai_paketinden}'dedir;
 * burada davranış + veri doğruluğu test edilir.)
 */
class OgretmenMcpAraclariTest {

    MufredatService mufredat = mock(MufredatService.class);
    KaynakService kaynak = mock(KaynakService.class);
    AtolyeKatalogService atolye = mock(AtolyeKatalogService.class);
    IlerlemeService ilerleme = mock(IlerlemeService.class);
    KullanimService kullanim = mock(KullanimService.class);
    ObjectMapper om = new ObjectMapper();

    OgretmenMcpAraclari config = new OgretmenMcpAraclari(mufredat, kaynak, atolye, ilerleme, kullanim, om);
    List<SyncToolSpecification> araclar = config.mcpAracListesi();

    SyncToolSpecification arac(String ad) {
        return araclar.stream().filter(a -> a.tool().name().equals(ad)).findFirst().orElseThrow();
    }

    CallToolResult cagir(String ad, Map<String, Object> args) {
        return arac(ad).callHandler().apply(null, new CallToolRequest(ad, args));
    }

    static String metin(CallToolResult r) {
        return ((TextContent) r.content().get(0)).text();
    }

    /** Hata sonucunun yapılandırılmış gövdesi (borç: MCP hata sözleşmesi, mcp-adapter.md §7). */
    JsonNode hataGovdesi(CallToolResult r) throws Exception {
        assertThat(r.isError()).isTrue();
        return om.readTree(metin(r));
    }

    @Test
    void araclarAzSayidaVeTanimli() {
        // MCP "context tax": araç sayısı bilinçli olarak az tutulur
        assertThat(araclar).hasSize(8);
        assertThat(araclar).allSatisfy(a -> {
            assertThat(a.tool().name()).isNotBlank();
            assertThat(a.tool().description()).isNotBlank();
            assertThat(a.tool().inputSchema()).isNotNull();
        });
    }

    @Test
    void programOzetiJsonDondurur() {
        // Test'te SecurityContext yok → McpKullaniciKimligi.kullaniciKimligiVeyaYerel() "yerel" döner
        when(mufredat.programOzeti("yerel")).thenReturn(List.of(
                new HaftaOzeti(1, "Mimari Temelleri", "hedef", 3, 1, 33, 80)));

        String json = metin(cagir("program_ozeti", Map.of()));

        assertThat(json).contains("Mimari Temelleri").contains("33");
        verifyNoInteractions(kaynak, atolye, ilerleme, kullanim); // yalnız gereken servis çağrıldı
    }

    @Test
    void haftaDetayNoArgumaniniGecirir() {
        when(mufredat.haftaDetayOrnekCevapsiz("yerel", 2)).thenReturn(
                new HaftaDetay(2, "İkinci Hafta", "hedef", "k", List.of(), List.of(), null));

        assertThat(metin(cagir("hafta_detay", Map.of("no", 2)))).contains("İkinci Hafta");
    }

    @Test
    void haftaDetayBulunamadiZarifHataDoner() {
        when(mufredat.haftaDetayOrnekCevapsiz("yerel", 99)).thenThrow(new BulunamadiException("Hafta bulunamadı: 99"));

        CallToolResult r = cagir("hafta_detay", Map.of("no", 99));

        assertThat(r.isError()).isTrue();
        assertThat(metin(r)).contains("bulunamadı");
    }

    @Test
    void gorevIsaretleHedefDurumVerilmezseTamamlar() {
        when(ilerleme.gorevDurumuAyarla("yerel", 1, 2, 0, true)).thenReturn(true);

        String json = metin(cagir("gorev_isaretle",
                Map.of("hafta", 1, "gun", 2, "gorev_index", 0)));

        assertThat(json).contains("\"tamamlandi\":true");
        verify(ilerleme).gorevDurumuAyarla("yerel", 1, 2, 0, true);
    }

    @Test
    void gorevIsaretleHedefDurumFalseIleGeriAlir() {
        when(ilerleme.gorevDurumuAyarla("yerel", 1, 2, 0, false)).thenReturn(false);

        String json = metin(cagir("gorev_isaretle",
                Map.of("hafta", 1, "gun", 2, "gorev_index", 0, "hedef_durum", false)));

        assertThat(json).contains("\"tamamlandi\":false");
        verify(ilerleme).gorevDurumuAyarla("yerel", 1, 2, 0, false);
    }

    @Test
    void gorevIsaretleGecersizHedefDurumZarifHata() {
        CallToolResult r = cagir("gorev_isaretle",
                Map.of("hafta", 1, "gun", 2, "gorev_index", 0, "hedef_durum", "belki"));

        assertThat(r.isError()).isTrue();
        assertThat(metin(r)).contains("hedef_durum");
        verifyNoInteractions(ilerleme);
    }

    @Test
    void gorevIsaretleSemasiHedefDurumuOpsiyonelBoolSunar() {
        var arac = arac("gorev_isaretle");

        assertThat(arac.tool().inputSchema().properties()).containsKey("hedef_durum");
        assertThat(arac.tool().inputSchema().required()).doesNotContain("hedef_durum");
        assertThat(arac.tool().description()).containsIgnoringCase("idempotent");
    }

    @Test
    void statikQuizKaydetOpsiyonelDetaysizCalisir() {
        when(ilerleme.statikQuizKaydet("yerel", 1, 90, null))
                .thenReturn(new QuizSonucKaydi(7L, "yerel", 1, "STATIK", 90, null, Instant.now()));

        String json = metin(cagir("statik_quiz_kaydet", Map.of("hafta", 1, "puan", 90)));

        assertThat(json).contains("\"puan\":90").contains("STATIK");
    }

    @Test
    void kullanimIstatistikSayaciSunar() {
        // ADR-0008 açık kimlik: MCP aracı kimliği parametre olarak geçirir (stdio → yerel)
        when(kullanim.istatistik("yerel")).thenReturn(Map.of("aiAktif", false, "toplamCagri", 0L));

        assertThat(metin(cagir("kullanim_istatistik", Map.of()))).contains("aiAktif");
    }

    // --- Kategorili hata sözleşmesi (mcp-adapter.md §7 tablosu) ---

    @Test
    void bulunamadiHatasiKategoriVeKurtarmaYoluTasir() throws Exception {
        when(kaynak.hamKaynak("yok")).thenThrow(new BulunamadiException("Kaynak bulunamadı: yok"));

        JsonNode h = hataGovdesi(cagir("kaynak", Map.of("slug", "yok")));

        assertThat(h.path("error_category").asText()).isEqualTo("bulunamadi");
        assertThat(h.path("retryable").asBoolean(true)).isFalse();
        assertThat(h.path("mesaj").asText()).contains("Kaynak bulunamadı: yok");
        assertThat(h.path("sonraki_adim").asText()).contains("kaynaklar");
    }

    @Test
    void gecersizArgumanKaliciDogrulamaHatasidir() throws Exception {
        JsonNode h = hataGovdesi(cagir("gorev_isaretle",
                Map.of("hafta", 1, "gun", 2, "gorev_index", 0, "hedef_durum", "belki")));

        assertThat(h.path("error_category").asText()).isEqualTo("gecersiz_arguman");
        assertThat(h.path("retryable").asBoolean(true)).isFalse();
        assertThat(h.path("mesaj").asText()).contains("hedef_durum");
        assertThat(h.path("sonraki_adim").asText()).contains("hafta_detay");
    }

    @Test
    void eksikSayisalArgumanDaGecersizArgumandir() throws Exception {
        JsonNode h = hataGovdesi(cagir("hafta_detay", Map.of("no", "iki")));

        assertThat(h.path("error_category").asText()).isEqualTo("gecersiz_arguman");
        verifyNoInteractions(mufredat);
    }

    @Test
    void okumaAracindaGeciciHataIcerideBirKezYenidenDenenir() {
        when(mufredat.programOzeti("yerel"))
                .thenThrow(new QueryTimeoutException("zaman aşımı"))
                .thenReturn(List.of(new HaftaOzeti(1, "Mimari Temelleri", "hedef", 3, 1, 33, 80)));

        CallToolResult r = cagir("program_ozeti", Map.of());

        assertThat(r.isError()).isNotEqualTo(Boolean.TRUE); // model ilk başarısız denemeyi görmez
        assertThat(metin(r)).contains("Mimari Temelleri");
        verify(mufredat, times(2)).programOzeti("yerel");
    }

    @Test
    void geciciHataIkinciDenemedeDeSurerseRetryableDoner() throws Exception {
        when(mufredat.programOzeti("yerel")).thenThrow(new QueryTimeoutException("zaman aşımı"));

        JsonNode h = hataGovdesi(cagir("program_ozeti", Map.of()));

        assertThat(h.path("error_category").asText()).isEqualTo("gecici_altyapi");
        assertThat(h.path("retryable").asBoolean(false)).isTrue();
        verify(mufredat, times(2)).programOzeti("yerel");
    }

    @Test
    void idempotentYazmaAraciGeciciHatadaYenidenDenenir() {
        when(ilerleme.gorevDurumuAyarla("yerel", 1, 2, 0, true))
                .thenThrow(new QueryTimeoutException("zaman aşımı"))
                .thenReturn(true);

        String json = metin(cagir("gorev_isaretle", Map.of("hafta", 1, "gun", 2, "gorev_index", 0)));

        assertThat(json).contains("\"tamamlandi\":true");
        verify(ilerleme, times(2)).gorevDurumuAyarla("yerel", 1, 2, 0, true);
    }

    @Test
    void idempotentOlmayanYazmadaHataBelirsizYazmaDurumudurVeYenidenDenenmez() throws Exception {
        when(ilerleme.statikQuizKaydet(anyString(), anyInt(), anyInt(), any()))
                .thenThrow(new QueryTimeoutException("zaman aşımı"));

        JsonNode h = hataGovdesi(cagir("statik_quiz_kaydet", Map.of("hafta", 1, "puan", 80)));

        assertThat(h.path("error_category").asText()).isEqualTo("belirsiz_yazma");
        assertThat(h.path("retryable").asBoolean(true)).isFalse();
        assertThat(h.path("sonraki_adim").asText()).contains("program_ozeti");
        verify(ilerleme, times(1)).statikQuizKaydet(anyString(), anyInt(), anyInt(), any());
    }

    @Test
    void beklenmeyenHataIcAyrintiSizdirmadanSunucuHatasiDoner() throws Exception {
        when(kullanim.istatistik("yerel")).thenThrow(new IllegalStateException("jdbc:postgresql://gizli-host/db"));

        JsonNode h = hataGovdesi(cagir("kullanim_istatistik", Map.of()));

        assertThat(h.path("error_category").asText()).isEqualTo("sunucu_hatasi");
        assertThat(h.path("retryable").asBoolean(true)).isFalse();
        assertThat(h.toString()).doesNotContain("gizli-host");
        verify(kullanim, times(1)).istatistik("yerel");
    }
}
