package tr.velzon.aiogretmen.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** "Hata bildir" ayarları (ADR-0023): boş = varsayılan (yml placeholder'ı boş verir), biçim dışı adres açılışı durdurur. */
class HataBildirAyarlariTest {

    @Configuration
    @EnableConfigurationProperties(HataBildirAyarlari.class)
    static class Yapi {
    }

    private final ApplicationContextRunner calistirici = new ApplicationContextRunner().withUserConfiguration(Yapi.class);

    @Test
    void ayarYoksaVeBossaVarsayilanlar() {
        HataBildirAyarlari beklenen = new HataBildirAyarlari("info@velzon.tr", "SokratAI <info@velzon.tr>", 50);
        calistirici.run(b -> assertThat(b.getBean(HataBildirAyarlari.class)).isEqualTo(beklenen));
        calistirici.withPropertyValues("app.hata-bildir.alici=", "app.hata-bildir.gonderen=",
                        "app.hata-bildir.gunluk-ust-sinir=")
                .run(b -> assertThat(b.getBean(HataBildirAyarlari.class)).isEqualTo(beklenen));
    }

    @Test
    void ortamDegerleriGecerli() {
        calistirici.withPropertyValues("app.hata-bildir.alici=destek@ornek.test",
                        "app.hata-bildir.gonderen=Site <bildirim@ornek.test>", "app.hata-bildir.gunluk-ust-sinir=7")
                .run(b -> assertThat(b.getBean(HataBildirAyarlari.class))
                        .isEqualTo(new HataBildirAyarlari("destek@ornek.test", "Site <bildirim@ornek.test>", 7)));
    }

    @Test
    void gecersizAdresVeSinirAcilisiDurdurur() {
        assertThatThrownBy(() -> new HataBildirAyarlari("adres-degil", null, null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("alici");
        assertThatThrownBy(() -> new HataBildirAyarlari("a@ornek.test, b@ornek.test", null, null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("tek bir");
        assertThatThrownBy(() -> new HataBildirAyarlari(null, "Ad <x@ornek.test>\r\nBcc: y@ornek.test", null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("gonderen");
        assertThatThrownBy(() -> new HataBildirAyarlari(null, null, 0))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("en az 1");
        calistirici.withPropertyValues("app.hata-bildir.alici=yanlis").run(b -> assertThat(b).hasFailed());
    }
}
