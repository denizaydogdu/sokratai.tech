# ADR-0001: Backend olarak Spring Boot + Spring AI seçimi

## Durum (Status)
Accepted — 2026-07-03

## Bağlam (Context)
Yerel çalışan bir "AI Öğretmen" uygulaması gerekiyor: müfredat sunumu, ilerleme takibi
ve arka planda Claude API ile değerlendirme/sohbet. Kullanıcı Java geliştiricisi ve
12 haftalık programının hedeflerinden biri Spring AI öğrenmek.

## Karar (Decision)
Java 17 + Spring Boot 3.5.x + Spring AI 1.1.x (Anthropic starter:
`spring-ai-starter-model-anthropic`) kullanacağız. Not: brief'te geçen
`spring-ai-anthropic-spring-boot-starter` adı Spring AI 1.0 öncesi eski addır.
Java 21 yerine 17: makinede kurulu olan sürüm; Boot 3.5 + Spring AI ile tam uyumlu,
yükseltme tek satır (`java.version`).

## Değerlendirilen alternatifler
- **Saf Anthropic Java SDK** — daha ince kontrol; ama Spring AI öğrenme hedefini
  karşılamıyor, prompt şablonu/starter kolaylıkları elle yazılırdı. Reddedildi.
- **Python FastAPI** — hızlı prototip; ama kullanıcının ana dili Java ve proje
  ekosistem uyumu hedefliyor. Reddedildi.

## Sonuçlar (Consequences)
- (+) Spring ekosistemi konvansiyonları (starter, ConfigurationProperties, Data JDBC)
  harness'lanabilirliği artırır; ArchUnit ile mimari mekanik zorlanır.
- (+) Spring AI ChatClient soyutlaması ile model kademeleme (ADR-0003) kolay.
- (−) Spring AI hızlı evrilen bir API; sürüm yükseltmelerinde breaking change riski —
  Claude çağrıları tek pakete (ai/) hapsedilerek yüzey daraltıldı.

## Ek (2026-12-21): Java 21'ye yükseltme
Karar `java.version` 21'e çekilerek uygulandı (yukarıdaki "yükseltme tek satır" notu). Gerekçe: geliştirme
makinesinde Amazon Corretto 21 kurulu; Java 21 LTS olduğu için record pattern'ları, virtual threads ve yeni
API'ler kullanılabilir. Spring Boot 3.5 + Spring AI 1.1 uyumlu; `./mvnw verify` Java 21 ile yeşil. Dockerfile
derleme imajı `maven:3.9.16-eclipse-temurin-21`, çalışma imajı `eclipse-temurin@sha256:29a28010cbba870b62ada5c495c258393aef8476c9ba886059de4901024bbd6b` (digest) oldu
(ADR-0018 eki).
