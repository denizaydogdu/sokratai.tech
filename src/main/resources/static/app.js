/* AI Öğretmen — Program sekmesi. Framework yok; veri kaynağı REST API. */
"use strict";

const durum = {
  ozetler: [],      // GET /api/program
  aktifHafta: 1,    // GÖRÜNTÜLENEN hafta (içerik paneli) — kilitli önizleme burada değişir
  aktifGun: null,   // AI/görev-barı bağlamı: son etkileşilen gün
  acikGun: null,    // accordion GÖRSEL: o an açık gün (yeni haftada null → tüm günler kapalı)
  detay: null,      // GET /api/hafta/{n} — görüntülenen hafta
  // AI ÇALIŞMA bağlamı: yalnız AÇIK haftaya geçince güncellenir; kilitli önizleme DEĞİŞTİRMEZ.
  sohbetHafta: null,
  sohbetGun: null,
  sohbetDetay: null,
  quizSecimleri: {},
  quizBitti: false,
  sunucuAi: false,  // GET /api/ozellikler → sunucuAi: sunucu anahtarlı AI (rapor, AI quiz, değerlendirme, örnek/açıklama)
  sohbetAcik: false, // sohbet + öğretmen kapısı: yerelde = sunucuAi; sitede = tarayıcıda ziyaretçi anahtarı var mı
  kaynaklar: [],    // GET /api/kaynaklar (bir kez yüklenir)
  aktifGorev: null, // {gun, index, metin, tip, kutu, satir, stat, g} — panelde işlenen görev
  okunanGorev: null,// okuma yan-sayfası açık görev bağlamı
  gorevBekleyen: null, // {hafta, gun, index, tip} — bir oku/tartış görevi öğretmen kapısında cevap bekliyorken dolu
  gorunum: "program", // "program" | "atolye" | "kutuphane" | "temeller" | "mulakat" | "mulakat-tekrar" — orta panelin modu
                      // (atölye + mülakat ayrı görünümler; hafta/kilit mantığı bozulmaz. mülakat: mulakat.js)
  atolye: null,     // GET /api/atolye (bir kez yüklenir, cache)
  atolyeKat: 0,     // seçili atölye kategorisi (sekme) indeksi
  kutuphane: null,  // GET /api/kutuphane (Faz 16; bir kez yüklenir, cache)
  temelAlanlar: [], // GET /api/temeller (Faz 25.6; açılışta bir kez): Yazılım Temelleri bölümleri (gövdesiz)
  temelAktifAlan: null, // seçili Yazılım Temelleri bölümü (sol menüde active)
  temelSonuclar: {},    // soru kimliği → seçilen şık indeksi (Faz 25.7: açılışta GET /api/temeller/cevaplar; seçim sunucuya da yazılır)
  mulakatEtkin: false, // GET /api/ozellikler → mulakat (ADR-0011; varsayılan KAPALI — bölüm/kart gizli)
  site: false,      // GET /api/ozellikler → site (ADR-0017): girişsiz site — anahtar kartı, ilerleme kodu, site metinleri
  hataBildir: false, // GET /api/ozellikler → hataBildir (ADR-0023): yalnız sitede ve SMTP ayarlıyken "Hata bildir" görünür
};

// ---------- analitik (ADR-0019) ----------
// Google Analytics 4 — YALNIZ sunucu geçerli bir ölçüm kimliği verirse (site profili + APP_SITE_GA_OLCUM_KIMLIGI);
// yoksa gtag.js yüklenmez, Google'a hiçbir istek gitmez. Ayrı dosya DEĞİL (inceleme I1): takip engelleyiciler
// dosya adına göre betiği engellerse çağrılar ReferenceError atıp siteyi düşürürdü. Yalnız Google'ın gtag.js'i
// engellenebilir; o zaman veri kuyrukta kalır, işlevler hata yutar — gezinti ve görev kaydı etkilenmez.
// Gizlilik sınırı: yalnız sanal sayfa yolu/başlığı ve adı sabit olaylar (parametre yalnız tam sayı). Ziyaretçi
// kimliği, kullanıcı kimliği, sohbet metni, OpenRouter bilgisi, çerez değeri GÖNDERİLMEZ; bu bölüm onlara erişmez.
// Google sinyalleri ve reklam kişiselleştirmesi kapalı; page_location kökten kurulur (sorgu dizesi taşınmaz).
const GA_KIMLIK_BICIMI = /^G-[A-Z0-9]{4,20}$/; // sunucudaki doğrulamanın aynısı (ikinci kilit)
let analitikEtkin = false;

/** Ölçüm kimliği geçerliyse gtag.js'i yükler ve yapılandırır; sayfa ömründe en çok bir kez. */
function analitikBaslat(kimlik) {
  try {
    if (analitikEtkin || typeof kimlik !== "string" || !GA_KIMLIK_BICIMI.test(kimlik)) return;
    window.dataLayer = window.dataLayer || [];
    // gtag.js arguments nesnesi bekler (dizi değil)
    window.gtag = function gtag() { window.dataLayer.push(arguments); };
    window.gtag("js", new Date());
    window.gtag("config", kimlik, {
      send_page_view: false,
      page_location: window.location.origin + "/",
      allow_google_signals: false,
      allow_ad_personalization_signals: false,
    });
    const betik = document.createElement("script");
    betik.async = true;
    betik.src = "https://www.googletagmanager.com/gtag/js?id=" + encodeURIComponent(kimlik);
    document.head.appendChild(betik);
    analitikEtkin = true;
  } catch (e) { /* analitik hiçbir zaman uygulamayı düşürmez */ }
}

/** Sanal sayfa görüntülemesi (tek sayfalık uygulama: hafta/gün/kaynak görünümleri). yol örn. "/hafta/3/gun/2". */
function analitikSayfa(baslik, yol) {
  try {
    if (!analitikEtkin || typeof window.gtag !== "function") return;
    window.gtag("event", "page_view", {
      page_title: String(baslik).slice(0, 100),
      page_location: window.location.origin + yol,
    });
  } catch (e) { /* sessiz */ }
}

/** Adı sabit olay; parametreler yalnız tam sayı (hafta/gün numarası gibi) — metin taşımaz. */
function analitikOlay(ad, sayilar) {
  try {
    if (!analitikEtkin || typeof window.gtag !== "function") return;
    const temiz = {};
    for (const [k, v] of Object.entries(sayilar || {})) {
      if (Number.isInteger(v)) temiz[k] = v;
    }
    window.gtag("event", ad, temiz);
  } catch (e) { /* sessiz */ }
}
// ---------- analitik sonu ----------

// ---------- sol menü (Faz 13) ----------
// "Eğitim: Program Haritası" bölümü geniş ekranda (> 860 px) varsayılan AÇIK, dar ekranda kapalı. Kullanıcı
// başlığa tıklayarak açıp kapatırsa seçimi hatırlanır (localStorage; erişilemezse yalnız varsayılan).
const MENU_YERI = "aio.menuAcik";
// Eşik style.css'teki tek sütun kırılımıyla (max-width: 860px) AYNI olmalı (Faz 17.2): arada menü yanda durur.
// "not all and (max-width)" = CSS kuralının tam tümleyeni: kesirli genişlikte (860.5 px) boşluk kalmaz.
const MENU_GENIS_EKRAN = "not all and (max-width: 860px)";
function menuKur(kimlik, yer, varsayilanAcik) {
  const menu = document.getElementById(kimlik);
  if (!menu) return;
  let tercih = null;
  try { tercih = localStorage.getItem(yer); } catch (e) { /* erişilemez */ }
  let genis = false;
  try { genis = window.matchMedia(MENU_GENIS_EKRAN).matches; } catch (e) { /* eski tarayıcı */ }
  menu.open = tercih === "1" ? true : tercih === "0" ? false : (varsayilanAcik === undefined ? genis : varsayilanAcik);
  const baslik = menu.querySelector("summary");
  if (!baslik) return;
  // click, <details> açılıp kapanmadan ÖNCE gelir (klavye Enter/Boşluk da click üretir): yeni durum = !menu.open.
  // Yalnız kullanıcı tıklaması kaydedilir — yukarıdaki varsayılan atama tercih sayılmaz.
  baslik.addEventListener("click", () => {
    try { localStorage.setItem(yer, menu.open ? "0" : "1"); } catch (e) { /* erişilemez */ }
  });
}
menuKur("egitim-menu", MENU_YERI);
/** Menünün yanda durduğu geniş ekran mı (MENU_GENIS_EKRAN); bilinemezse geniş sayılır. */
function genisEkranMi() {
  try { return window.matchMedia(MENU_GENIS_EKRAN).matches; } catch (e) { return true; }
}
// Yazılım Temelleri (Faz 25.6): program haritasının üstünde, varsayılan KAPALI (programı aşağı itmez); ayrı tercih
menuKur("temeller-menu", "aio.temellerMenuAcik", false);

// ---------- ziyaretçinin OpenRouter anahtarı (yalnız site; ADR-0017) ----------
// Anahtar YALNIZ bu tarayıcıda durur ("Bu cihazda hatırla" → localStorage, değilse sekme ömürlü sessionStorage)
// ve YALNIZ sohbet isteğine başlıkla eklenir (gonder). Hiçbir yere loglanmaz.
const ANAHTAR_YERI = "aio.openrouter";
const ANAHTAR_BICIMI = /^sk-or-[A-Za-z0-9_-]{10,200}$/; // sunucudaki biçim kontrolünün aynısı (erken geri bildirim)

function depo(ad) { // depo erişimi gizli pencerede/engelli site verisinde hata fırlatabilir
  try { return window[ad]; } catch (e) { return null; }
}
function anahtarOku() {
  for (const ad of ["sessionStorage", "localStorage"]) {
    try { const d = depo(ad); const a = d && d.getItem(ANAHTAR_YERI); if (a) return a; } catch (e) { /* erişilemez */ }
  }
  return null;
}
function anahtarSil() {
  for (const ad of ["sessionStorage", "localStorage"]) {
    try { const d = depo(ad); if (d) d.removeItem(ANAHTAR_YERI); } catch (e) { /* erişilemez */ }
  }
}
/** Kaydedebildiyse true. Önce iki depodan da silinir — eski kopya diğer depoda kalmasın. */
function anahtarKaydet(anahtar, hatirla) {
  anahtarSil();
  try {
    const d = depo(hatirla ? "localStorage" : "sessionStorage");
    if (!d) return false;
    d.setItem(ANAHTAR_YERI, anahtar);
    return true;
  } catch (e) { return false; }
}
// ---------- "OpenRouter ile bağlan" (OAuth PKCE; yalnız site, Faz 13) ----------
// Akış tamamen tarayıcıda: doğrulayıcı (code_verifier) + state sessionStorage'da, yönlendirme openrouter.ai/auth'a,
// dönüşte ?code= ile anahtar ucuna (openrouter.ai/api/v1/auth/keys) TARAYICIDAN POST — anahtar sunucumuza hiç
// uğramaz, yalnız sohbet isteğinin anahtar başlığında gider (gonder; tek çağrı noktası). Belge:
// https://openrouter.ai/docs/guides/overview/auth/oauth (2026-11-27'de doğrulandı).
const OPENROUTER_YETKI = "https://openrouter.ai/auth";
const OPENROUTER_ANAHTAR_UCU = "https://openrouter.ai/api/v1/auth/keys";
const OAUTH_DOGRULAYICI = "aio.oauth.dogrulayici";
const OAUTH_DURUM = "aio.oauth.durum";
const OAUTH_HATIRLA = "aio.oauth.hatirla";
const OAUTH_YARIM = "OpenRouter bağlantısı tamamlanamadı. Bağlantı başka sekmede başlatılmış olabilir. "
    + "“OpenRouter ile bağlan”a yeniden bas.";

function base64url(baytlar) {
  let s = "";
  baytlar.forEach((b) => { s += String.fromCharCode(b); });
  return btoa(s).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/, "");
}
function rastgeleDize(baytSayisi) {
  const a = new Uint8Array(baytSayisi);
  crypto.getRandomValues(a);
  return base64url(a);
}
function oauthDurumuTemizle() {
  try {
    const d = depo("sessionStorage");
    if (d) [OAUTH_DOGRULAYICI, OAUTH_DURUM, OAUTH_HATIRLA].forEach((k) => d.removeItem(k));
  } catch (e) { /* erişilemez */ }
}

/** Doğrulayıcı + meydan okuma (S256) üretir, state ile birlikte saklar ve OpenRouter'a yönlendirir. */
async function openRouterIleBaglan(hatirla) {
  if (!window.crypto || !crypto.subtle || !crypto.getRandomValues) {
    throw new Error("Tarayıcın bu bağlantı yöntemini desteklemiyor (güvenli bağlantı gerekir). Anahtarını aşağıya elle yapıştırabilirsin.");
  }
  const dogrulayici = rastgeleDize(48); // 64 karakter base64url (PKCE: 43–128)
  const ozet = await crypto.subtle.digest("SHA-256", new TextEncoder().encode(dogrulayici));
  const meydan = base64url(new Uint8Array(ozet));
  const durumDegeri = rastgeleDize(24);
  try {
    const d = depo("sessionStorage");
    d.setItem(OAUTH_DOGRULAYICI, dogrulayici);
    d.setItem(OAUTH_DURUM, durumDegeri);
    d.setItem(OAUTH_HATIRLA, hatirla ? "1" : "0");
  } catch (e) {
    throw new Error("Tarayıcın bağlantı bilgisini saklamaya izin vermedi (gizli pencere ya da site verisi engelli olabilir).");
  }
  const geriDonus = window.location.origin + "/";
  window.location.assign(OPENROUTER_YETKI + "?callback_url=" + encodeURIComponent(geriDonus)
      + "&code_challenge=" + meydan + "&code_challenge_method=S256&state=" + encodeURIComponent(durumDegeri));
}

/** Açılış adresi derin bağ mı (Faz 17.2): ?hafta/?gun (herkese açık ders sayfasından), ?alan (Faz 17.4,
 *  /dersler'den Prompt Atölyesi) ya da OpenRouter dönüşü (?code/?state). Bu durumda karşılama görünümü
 *  (Faz 24) gösterilmez. code/state aşağıda URL'den silindiği için adres betik yüklenirken, silinmeden ÖNCE okunur. */
const DERIN_BAGLA_ACILDI = (() => {
  try {
    const p = new URLSearchParams(window.location.search);
    return ["hafta", "gun", "alan", "code", "state"].some((k) => p.has(k));
  } catch (e) {
    return false;
  }
})();

/**
 * Sayfa açılışında (zaman uyumlu, analitik ve diğer isteklerden ÖNCE): URL'de ?code varsa code/state'i URL'den
 * siler (doğrulayıcı olsun olmasın — kod adres çubuğunda/geçmişte kalmasın); saklanan doğrulayıcı/state'i okuyup
 * temizler. Kod yoksa URL'ye dokunmaz.
 * @return null (dönüş yok) | {yarim: true} (kod var ama bu sekmede bekleyen bağlanma yok) |
 *         {kod, durum, beklenenDurum, dogrulayici, hatirla}
 */
function oauthDonusunuYakala() {
  try {
    const d = depo("sessionStorage");
    const dogrulayici = d && d.getItem(OAUTH_DOGRULAYICI);
    const beklenenDurum = dogrulayici ? d.getItem(OAUTH_DURUM) : null;
    const hatirla = dogrulayici ? d.getItem(OAUTH_HATIRLA) === "1" : false;
    if (dogrulayici) oauthDurumuTemizle(); // tek kullanımlık — dönüş başarısız/iptal olsa da kalmasın
    const url = new URL(window.location.href);
    const kod = url.searchParams.get("code");
    const durumDegeri = url.searchParams.get("state");
    if (!kod) return null; // kullanıcı vazgeçti (OpenRouter kodsuz döndü) ya da sıradan açılış
    url.searchParams.delete("code");
    url.searchParams.delete("state");
    history.replaceState(history.state, "", url.pathname + url.search + url.hash);
    if (!dogrulayici) return { yarim: true }; // başka sekmede/oturumda başlatılmış ya da depo silinmiş
    return { kod, durum: durumDegeri, beklenenDurum, dogrulayici, hatirla };
  } catch (e) {
    return null;
  }
}
const oauthDonusu = oauthDonusunuYakala();

/** Kodu anahtarla değiştirir ve kaydeder. @return kartta gösterilecek Türkçe hata metni ya da null (başarılı). */
async function oauthAnahtarAl(donus) {
  if (!donus.beklenenDurum || donus.durum !== donus.beklenenDurum) {
    return "OpenRouter bağlantısı doğrulanamadı (güvenlik denetimi tutmadı). “OpenRouter ile bağlan”a yeniden bas.";
  }
  let yanit;
  try {
    yanit = await fetch(OPENROUTER_ANAHTAR_UCU, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      credentials: "omit",
      body: JSON.stringify({ code: donus.kod, code_verifier: donus.dogrulayici, code_challenge_method: "S256" }),
    });
  } catch (e) {
    return "OpenRouter'a ulaşılamadı. İnternet bağlantını kontrol edip yeniden dene ya da anahtarını elle yapıştır.";
  }
  if (!yanit.ok) {
    return "OpenRouter bağlantıyı onaylamadı (HTTP " + yanit.status + "). Yeniden dene ya da anahtarını elle yapıştır.";
  }
  const veri = await yanit.json().catch(() => null);
  const anahtar = veri && typeof veri.key === "string" ? veri.key.trim() : "";
  if (!ANAHTAR_BICIMI.test(anahtar)) {
    return "OpenRouter'dan beklenmeyen bir cevap geldi. Yeniden dene ya da anahtarını elle yapıştır.";
  }
  if (!anahtarKaydet(anahtar, donus.hatirla)) {
    return "Tarayıcın anahtarı saklamaya izin vermedi (gizli pencere ya da site verisi engelli olabilir).";
  }
  analitikOlay("anahtar_eklendi"); // yalnız olay adı — anahtar GİTMEZ (ADR-0019)
  return null;
}
// ---------- OpenRouter ile bağlan sonu ----------

function sohbetAcikHesapla() {
  return durum.site ? !!anahtarOku() : durum.sunucuAi;
}
/** Yaz görevi çalışma alanını açar mı? Yerelde sunucu AI'ı varsa; sitede herkes için (Faz 19: kaydet, anahtarla değerlendir). */
function yazCalismaAlani() {
  return durum.sunucuAi || durum.site;
}
/** Görev doğrudan "kendin işaretle" düğmesiyle mi biter? Yaz: çalışma alanı yoksa; oku/tartış: sohbet kapalıysa. */
function kendinIsaretler(tip) {
  return tip === "yaz" ? !yazCalismaAlani() : !durum.sohbetAcik;
}
/** Kutucuk salt-durum mu (yalnız AI kapısı işaretler)? Yaz yalnız yerel sunucu AI'ında; sitede yaz geri alınabilir. */
function kutuSaltDurum(tip) {
  return tip === "yaz" ? durum.sunucuAi : durum.sohbetAcik;
}
/** Ziyaretçi anahtarını isteğe ekleyen TEK yer (ADR-0017, ADR-0022, ADR-0026 eki): yalnız sohbet, yaz görevi
 *  değerlendirmesi ve Yazılım Temelleri AI açıklaması. */
function anahtarliBasliklar(basliklar, anahtar) {
  return anahtar ? { ...basliklar, "X-OpenRouter-Anahtar": anahtar } : basliklar;
}
/** Sunucunun anahtar yok/biçimsiz 400'lerinde döndürdüğü kararlı kodlar (HataYonetimi). */
const ANAHTAR_400_NEDENLERI = ["ANAHTAR_GEREKLI", "ANAHTAR_BICIMI"];
const ISARETLE_METNI = { oku: "Okudum ✓", yaz: "Yaptım ✓", tartis: "Tartıştım ✓" };

// ---------- görev tipi türetici (saf frontend; veriyi değiştirmez) ----------
const GOREV_TIPLERI = {
  oku:    { ikon: "📖", btn: "📖 Oku",     sinif: "tip-oku",    etiket: "Oku" },
  yaz:    { ikon: "✍️", btn: "✍️ Yaz",     sinif: "tip-yaz",    etiket: "Yaz" },
  tartis: { ikon: "💬", btn: "💬 Tartış",  sinif: "tip-tartis", etiket: "Tartış" },
};

/** Görev metninden aksiyon tipini çıkarır. TR küçük harf; eşleşme yoksa 'yaz'. */
function gorevTipiCikar(metin) {
  const m = (metin || "").toLocaleLowerCase("tr");
  const gecer = (arr) => arr.some((k) => m.includes(k));
  if (m.includes("oku")) return "oku";
  if (gecer(["yaz", "listele", "liste", "çıkar", "oluştur", "hazırla", "taslak", "madde", "tablo", "not al"])) return "yaz";
  if (gecer(["tartış", "düşün", "karşılaştır", "analiz", "değerlendir"])) return "tartis";
  return "yaz";
}

// ---------- yardımcılar ----------
/** timeoutMs: AI uçları için uzun (varsayılan 180sn) — asılı kalan istek UI'ı kilitlemesin. */
/**
 * site profili (ADR-0012): Spring Security'nin CSRF çerezi. Canlıda __Host-XSRF-TOKEN (ADR-0018 eki 2026-12-03),
 * yerel http denemesinde XSRF-TOKEN; önce önekli ad okunur. Yerel modda çerez yoktur → "".
 */
function csrfToken() {
  const m = document.cookie.match(/(?:^|;\s*)__Host-XSRF-TOKEN=([^;]+)/)
    || document.cookie.match(/(?:^|;\s*)XSRF-TOKEN=([^;]+)/);
  if (!m) return "";
  try { return decodeURIComponent(m[1]); } catch (h) { return m[1]; } // bozuk %-kodlu çerez api()'yi kilitlemesin
}

async function api(yol, secenekler = {}, timeoutMs = 180000) {
  const iptal = new AbortController();
  const zamanlayici = setTimeout(() => iptal.abort(), timeoutMs);
  // Durum değiştiren istekler CSRF token'ını başlıkta taşır (site profili; yerelde çerez yok → eklenmez)
  const basliklar = new Headers(secenekler.headers || {});
  const metod = (secenekler.method || "GET").toUpperCase();
  const token = csrfToken();
  if (token && metod !== "GET" && metod !== "HEAD") basliklar.set("X-XSRF-TOKEN", token);
  let yanit;
  try {
    yanit = await fetch(yol, { ...secenekler, headers: basliklar, signal: iptal.signal });
  } catch (h) {
    throw h.name === "AbortError" ? new Error("İstek zaman aşımına uğradı. Tekrar dene.") : h;
  } finally {
    clearTimeout(zamanlayici);
  }
  if (!yanit.ok) {
    const govde = await yanit.json().catch(() => ({}));
    const hata = new Error(govde.detay || govde.hata || `HTTP ${yanit.status}`);
    hata.status = yanit.status; // çağıran HTTP durumuna göre dallanabilsin (ör. 401 = ziyaretçi anahtarı geçersiz)
    hata.neden = govde.neden;   // kararlı hata kodu (ör. ANAHTAR_GECERSIZ, ANAHTAR_GEREKLI), varsa
    throw hata;
  }
  return yanit.json();
}

function el(etiket, sinif, icerik) {
  const e = document.createElement(etiket);
  if (sinif) e.className = sinif;
  if (icerik !== undefined) e.textContent = icerik;
  return e;
}
/** Tıklanan satır/başlık/şık = gerçek düğme (Faz 17.2): klavyeyle odaklanır, Enter/Boşluk tıklama üretir. */
function dugme(sinif, icerik) {
  const b = el("button", sinif, icerik);
  b.type = "button";
  return b;
}
/** Ekranda görünmeyen, ekran okuyucunun okuduğu ek metin (ör. kilit simgesinin anlamı). */
function gizliMetin(metin) {
  return el("span", "gizli-metin", metin);
}
/** Gün akordeonu: açık/kapalı sınıfı ve başlığın aria-expanded değeri birlikte. */
function gunAcikYaz(gun, acik) {
  gun.classList.toggle("open", acik);
  const bas = gun.querySelector(":scope > .day-head");
  if (bas) bas.setAttribute("aria-expanded", acik ? "true" : "false");
}

// ---------- lineer ilerleme kilidi (kullanıcı: adım adım) ----------
/** Hafta "tamam" = tüm görevler bitti VE quiz ≥%60 geçildi. */
function haftaTamamMi(h) {
  return h.ilerlemeYuzde >= 100 && h.sonQuizPuan != null && h.sonQuizPuan >= 60;
}
/** Hafta açık = 1. hafta ya da önceki TÜM haftalar tamam. */
function haftaAcikMi(no) {
  if (no === 1) return true;
  return durum.ozetler.filter((h) => h.no < no).every(haftaTamamMi);
}

// ---------- sol: katman haritası ----------
function haritaCiz() {
  const kok = document.getElementById("katman-haritasi");
  // Menü baştan çizilir: odak bir satırdaysa (klavyeyle Enter, tıklama) yeni çizimde AYNI satıra geri konur,
  // yoksa silinen düğmeyle birlikte body'ye düşer ve klavye kullanıcısı yerini kaybeder.
  const odak = document.activeElement;
  const odakAnahtari = odak && odak !== kok && kok.contains(odak) && odak.dataset ? odak.dataset.anahtar : null;
  kok.innerHTML = "";
  // En üstte "Ana sayfa" (Faz 24): orta paneli karşılama görünümüne çevirir
  const anaRow = dugme("layer anasayfa" + (durum.gorunum === "karsilama" ? " active" : ""));
  anaRow.dataset.anahtar = "anasayfa";
  if (durum.gorunum === "karsilama") anaRow.setAttribute("aria-current", "true");
  anaRow.append(el("span", "no mono", "⌂"), el("span", "nm", "Ana sayfa"));
  anaRow.title = "Karşılama ekranı: nereden başlayacağın ve sırasız açılan bölümler";
  anaRow.addEventListener("click", karsilamaCiz);
  kok.appendChild(anaRow);
  // Hafta 1'den ÖNCE: kilitsiz "Başlangıç Kılavuzu" — diyagramlı program haritası (kaynak drawer'ında açılır)
  const bas0 = dugme("layer baslangic");
  bas0.dataset.anahtar = "baslangic";
  bas0.append(el("span", "no mono", "📘"), el("span", "nm", "Başlangıç Kılavuzu"),
      el("span", "pct mono", "oku →"));
  bas0.title = "Önce bunu oku: bu eğitim neden var, 12 haftada ne öğreneceksin?";
  bas0.addEventListener("click", baslangicKilavuzunuAc);
  kok.appendChild(bas0);
  // Prompt Atölyesi — kilitsiz ayrı görünüm (Başlangıç Kılavuzu'nun altında; hafta/kilit mantığına dokunmaz)
  const atolyeRow = dugme("layer atolye" + (durum.gorunum === "atolye" ? " active" : ""));
  atolyeRow.dataset.anahtar = "atolye";
  if (durum.gorunum === "atolye") atolyeRow.setAttribute("aria-current", "true");
  atolyeRow.append(el("span", "no mono", "🧪"), el("span", "nm", "Prompt Atölyesi"),
      el("span", "pct mono", "aç →"));
  atolyeRow.title = "Prompt (istem) yazma tekniklerini deneyerek öğren (kilitsiz alıştırmalar)";
  atolyeRow.addEventListener("click", atolyeAc);
  kok.appendChild(atolyeRow);
  // Mimarın Kütüphanesi (Faz 16): yalnız sunucunun kurduğu kütüphanede en az bir bölüm varsa (GET /api/kutuphane)
  if (kutuphaneVar()) {
    const kutRow = dugme("layer kutuphane" + (durum.gorunum === "kutuphane" ? " active" : ""));
    kutRow.dataset.anahtar = "kutuphane";
    if (durum.gorunum === "kutuphane") kutRow.setAttribute("aria-current", "true");
    kutRow.append(el("span", "no mono", "🏛"), el("span", "nm", kutuphaneBasligi()),
        el("span", "pct mono", "aç →"));
    kutRow.title = "Mimarın bilmesi gereken ana konuların metinleri, konu gruplarına ayrılmış";
    kutRow.addEventListener("click", kutuphaneAc);
    kok.appendChild(kutRow);
  }
  // kullanıcı tercihi: hafta 1 en üstte, hafta 12 en altta (okuma sırası)
  [...durum.ozetler].sort((a, b) => a.no - b.no).forEach((h) => {
    const acik = haftaAcikMi(h.no);
    const aktif = durum.gorunum === "program" && h.no === durum.aktifHafta;
    const kat = dugme("layer" + (aktif ? " active" : "")
        + (h.ilerlemeYuzde >= 100 ? " done" : "") + (acik ? "" : " kilitli"));
    kat.dataset.anahtar = "h" + h.no;
    if (aktif) kat.setAttribute("aria-current", "true");
    const dolgu = el("span", "fillbar");
    dolgu.setAttribute("aria-hidden", "true");
    dolgu.style.width = h.ilerlemeYuzde + "%";
    kat.append(dolgu, el("span", "no mono", "H" + String(h.no).padStart(2, "0")),
        el("span", "nm", h.baslik),
        el("span", "pct mono", acik ? (h.ilerlemeYuzde + "%") : "🔒"));
    if (!acik) kat.append(gizliMetin(" (kilitli)"));
    kat.addEventListener("click", () => haftaSec(h.no)); // TÜM haftalar görüntülenebilir (içerik açık)
    if (!acik) kat.title = "İçeriği görebilirsin; görevler, değerlendirme ve quiz önceki haftayı bitirince açılır";
    kok.appendChild(kat);
  });

  if (odakAnahtari) {
    const yeni = [...kok.querySelectorAll("[data-anahtar]")].find((e) => e.dataset.anahtar === odakAnahtari);
    if (yeni) yeni.focus();
  }

  const toplam = durum.ozetler.reduce((t, h) => t + h.toplamGorev, 0);
  const biten = durum.ozetler.reduce((t, h) => t + h.tamamlananGorev, 0);
  document.getElementById("toplam-ilerleme").textContent =
      toplam ? Math.round((100 * biten) / toplam) + "%" : "-";

  temellerHaritaCiz(); // Yazılım Temelleri sol menüsü (ayrı bölüm) senkron kalsın
  if (durum.mulakatEtkin && window.mulakatHaritaCiz) mulakatHaritaCiz(); // mülakat sol-menüsü (mulakat.js) senkron kalsın
}

// ---------- orta: hafta detayı ----------
function haftaCiz() {
  const panel = document.getElementById("hafta-paneli");
  const d = durum.detay;
  const haftaKilitli = !haftaAcikMi(d.no); // açık değilse: içerik GÖRÜNÜR ama görev/quiz/değerlendirme YAPILAMAZ
  panel.innerHTML = "";

  const bas = el("div", "week-head");
  bas.append(el("span", "tag", "Hafta " + d.no), el("h2", null, d.baslik));
  if (durum.sunucuAi && !haftaKilitli) { // rapor yalnız açık haftada anlamlı (sitede yok)
    const raporBtn = el("button", "btn btn-ikincil", "Haftalık Rapor");
    raporBtn.addEventListener("click", () => raporGoster(d.no, raporBtn));
    bas.appendChild(raporBtn);
  }
  panel.append(bas, el("p", "week-goal", d.hedef), el("p", "week-src mono", d.kaynak));

  if (haftaKilitli) {
    panel.appendChild(el("div", "hafta-kilit-banner",
        "🔒 Bu hafta henüz açık değil. İçeriği ve kaynakları inceleyebilirsin; görevleri, "
        + "değerlendirmeyi ve quiz'i önceki haftayı (%100 görev + quiz ≥%60) bitirince yapabilirsin."));
  }

  const raporAlani = el("div");
  raporAlani.id = "rapor-alani";
  panel.appendChild(raporAlani);

  const aktifGunIdx = d.gunler.findIndex((g) => g.gorevler.some((t) => !t.tamamlandi));
  const gunlerBitti = aktifGunIdx === -1;
  if (haftaKilitli) {
    durum.aktifGun = d.gunler[0] ? d.gunler[0].gun : null; // kilitli önizleme: ilk günü göster (görüntü)
  } else {
    if (aktifGunIdx !== -1) durum.aktifGun = d.gunler[aktifGunIdx].gun; // aktif günü otomatik aç
    durum.sohbetHafta = d.no;          // AI ÇALIŞMA bağlamı = görüntülenen açık hafta
    durum.sohbetGun = durum.aktifGun;
    durum.sohbetDetay = d;
  }
  // Kilitli haftada TÜM günler okunabilir (gün-sırası kilidi uygulanmaz); ama görevler yapılamaz.
  d.gunler.forEach((g, i) => panel.appendChild(
      gunCiz(g, haftaKilitli ? false : (aktifGunIdx !== -1 && i > aktifGunIdx), haftaKilitli)));
  if (durum.acikGun) { // accordion: yalnız kullanıcının açtığı gün açık kalır (ilk açılışta hepsi kapalı)
    const acik = panel.querySelector(`.day[data-gun="${durum.acikGun}"]`);
    if (acik) gunAcikYaz(acik, true);
  }
  panel.appendChild(kaynakBolumu(d.no)); // kaynaklar görevlerin ALTINDA + katlı — okuma HER zaman açık
  panel.appendChild(quizCiz(d, "STATIK", haftaKilitli || !gunlerBitti, haftaKilitli)); // hafta kilitli VEYA günler bitmedi → quiz kilitli

  if (durum.sunucuAi && gunlerBitti) panel.appendChild(aiQuizBolumu(d.no)); // AI quiz de günler bitince

  gorevBariGuncelle(); // sohbet panelindeki dinamik "görevi bitir" barını her çizimde tazele (tek güvenli nokta)
}

// ---------- eğitim kaynakları (Türkçe çalışma metinleri; varsayılan katlı) ----------
function kaynakBolumu(hafta) {
  const kutu = el("div", "kaynak-blok");
  const eslesen = durum.kaynaklar.filter((k) => k.etiketler.includes(hafta));
  if (eslesen.length === 0) return kutu;

  const baslik = el("button", "kaynak-katli-baslik");
  baslik.type = "button";
  baslik.append(
      el("span", "kaynak-katli-ad", `📚 Bu haftanın kaynakları (${eslesen.length})`),
      el("span", "kaynak-katli-chev", "▸"));

  const liste = el("div", "kaynak-liste");
  liste.hidden = true;
  baslik.addEventListener("click", () => {
    const ac = liste.hidden;
    liste.hidden = !ac;
    baslik.classList.toggle("acik", ac);
  });

  eslesen.forEach((k) => {
    const satir = dugme("kaynak-satir");
    satir.append(el("span", "kaynak-ad", k.baslik),
        el("span", "kaynak-meta mono", `${k.yazar} · ${k.tarih}`));
    satir.addEventListener("click", () => { durum.okunanGorev = null; kaynakDrawerYukle(k); }); // browse (göreve bağlı değil)
    liste.appendChild(satir);
  });

  kutu.append(baslik, liste);
  return kutu;
}

// ---------- okuma yan-sayfası (side-sheet drawer) ----------
function okumaDraweriAl() {
  let d = document.getElementById("oku-drawer");
  if (d) return d;

  const backdrop = el("div", "oku-backdrop");
  backdrop.id = "oku-backdrop";
  backdrop.hidden = true;
  backdrop.addEventListener("click", okumaDraweriKapat);

  d = el("div", "oku-drawer");
  d.id = "oku-drawer";
  d.hidden = true;
  d.setAttribute("role", "dialog");
  d.setAttribute("aria-modal", "true");

  const head = el("div", "oku-drawer-head");
  head.append(el("span", "oku-drawer-ikon", "📖"), el("span", "oku-drawer-baslik"));
  const kapat = el("button", "oku-drawer-kapat", "✕");
  kapat.type = "button";
  kapat.title = "Kapat";
  kapat.addEventListener("click", okumaDraweriKapat);
  if (durum.hataBildir) { // okunan metinde hata: üst bar panelin arkasında kalır, bildirim buradan da açılır
    const hata = el("button", "oku-drawer-hata", "🐞 Hata bildir");
    hata.type = "button";
    hata.title = "Bu metinde bir hata mı gördün? Bize bildir";
    hata.addEventListener("click", hataBildirAc);
    head.appendChild(hata);
  }
  head.appendChild(kapat);

  // "← önceki başlık": metindeki bağlantıyla başka kaynağa geçildiyse önceki okumaya döner (görev bağlamıyla).
  const geriBar = el("div", "oku-drawer-geri-bar");
  geriBar.hidden = true;
  const geri = el("button", "oku-drawer-geri");
  geri.type = "button";
  geri.addEventListener("click", okumaGeriDon);
  geriBar.appendChild(geri);

  const govde = el("div", "oku-drawer-govde");
  // Metindeki başka bir kaynağa bağlantı (/kaynak/x) sayfadan çıkmadan AYNI panelde açılır (Faz 17.1).
  // Tek delege dinleyici: gövde her kaynakta yeniden doldurulur, dinleyici kalır. Satır içi işleyici YOK (CSP).
  govde.addEventListener("click", kaynakBaglantisiTikla);
  const alt = el("div", "oku-drawer-alt mono");
  d.append(head, geriBar, govde, alt);
  document.body.append(backdrop, d);

  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape" && !d.hidden) okumaDraweriKapat();
  });
  return d;
}

/** Okunan metindeki /kaynak/<slug> bağlantısını okuma panelinde açar (sol tık; Ctrl/⌘ ile yeni sekme serbest).
 *  Panelde #parça bağlantısı (içindekiler ya da metnin kendi iç bağlantısı, Faz 17.4) panel İÇİNDE kaydırır:
 *  adres çubuğu (hash) değişmez, arkadaki sayfa kaymaz. */
function kaynakBaglantisiTikla(e) {
  if (e.defaultPrevented || e.button !== 0 || e.metaKey || e.ctrlKey || e.shiftKey || e.altKey) return;
  const panelden = !!(e.currentTarget && e.currentTarget.classList && e.currentTarget.classList.contains("oku-drawer-govde"));
  const parcaBag = panelden && e.target.closest ? e.target.closest('a[href^="#"]') : null;
  if (parcaBag) {
    e.preventDefault();
    paneldeParcayaGit(e.currentTarget, parcaKimligi(parcaBag.getAttribute("href").slice(1)));
    return;
  }
  const a = e.target.closest ? e.target.closest('a[href^="/kaynak/"]') : null;
  if (!a) return;
  const m = /^\/kaynak\/([a-z0-9][a-z0-9-]{0,99})(?:#(.*))?$/.exec(a.getAttribute("href"));
  if (!m) return;
  e.preventDefault();
  const parca = m[2] ? parcaKimligi(m[2]) : null;
  if (panelden && okumaSimdiki && okumaSimdiki.slug === m[1]) { // aynı metin: yeniden yükleme, yerinde kaydır
    if (parca) paneldeParcayaGit(e.currentTarget, parca);
    return;
  }
  const kaynak = durum.kaynaklar.find((k) => k.slug === m[1]) || { slug: m[1], baslik: a.textContent.trim() };
  // Panel içinden izlenen bağlantı: şimdiki okuma (görev bağlamıyla) geçmişe girer, "←" ile dönülür.
  // Ders/çalışma kartındaki bağlantı paneli YENİ açar (panel kapalıyken geçmiş zaten boş).
  if (panelden && okumaSimdiki) {
    okumaGecmisi.push({ kaynak: okumaSimdiki, okunanGorev: durum.okunanGorev });
    if (okumaGecmisi.length > OKUMA_GECMISI_EN_COK) okumaGecmisi.shift();
  }
  durum.okunanGorev = null; // bağlantıyla açılan metin göreve bağlı okuma değil ("Okudum" çıkmaz)
  kaynakDrawerYukle(kaynak, { icGezinme: panelden, parca });
}

/** URL parçası → başlık kimliği (yüzde kodlaması çözülür; bozuksa olduğu gibi). Yalnız kimlik araması için. */
function parcaKimligi(parca) {
  try { return decodeURIComponent(parca); } catch (e) { return parca; }
}

/** Okuma panelinde verilen kimlikli öğeye kaydırır (yalnız panel kayar) ve odağı oraya taşır. Bulamazsa false. */
function paneldeParcayaGit(govde, kimlik) {
  if (!govde || !kimlik) return false;
  let hedef = null;
  try { hedef = govde.querySelector("#" + CSS.escape(kimlik)); } catch (e) { hedef = null; }
  if (!hedef) return false;
  const y = hedef.getBoundingClientRect().top - govde.getBoundingClientRect().top + govde.scrollTop - 8;
  let azHareket = false;
  try { azHareket = window.matchMedia("(prefers-reduced-motion: reduce)").matches; } catch (e) { /* eski tarayıcı */ }
  govde.scrollTo({ top: Math.max(0, y), behavior: azHareket ? "auto" : "smooth" });
  if (!hedef.hasAttribute("tabindex")) hedef.setAttribute("tabindex", "-1"); // ekran okuyucu oradan devam etsin
  hedef.focus({ preventScroll: true });
  return true;
}

/** Okuma yardımı (Faz 17.4): tahmini süre + katlı içindekiler; herkese açık /kaynak sayfasıyla aynı yapı.
 *  Metinler textContent ile yazılır (HTML olarak yorumlanmaz). */
function okumaYardimiCiz(k) {
  const kutu = el("div", "okuma-yardim");
  if (Number.isInteger(k.okumaDk)) kutu.appendChild(el("p", "okuma-sure", "Tahmini okuma: " + k.okumaDk + " dk"));
  const liste = Array.isArray(k.icindekiler) ? k.icindekiler : [];
  if (liste.length) {
    const det = el("details", "icindekiler");
    det.appendChild(el("summary", null, "İçindekiler"));
    const nav = el("nav");
    nav.setAttribute("aria-label", "İçindekiler");
    const ol = el("ol");
    let sonUst = null;
    let alt = null;
    liste.forEach((b) => {
      const li = el("li");
      const a = el("a", null, b.metin);
      a.setAttribute("href", "#" + b.kimlik);
      li.appendChild(a);
      if (b.duzey === 3 && sonUst) {
        if (!alt) { alt = el("ol"); sonUst.appendChild(alt); }
        alt.appendChild(li);
      } else {
        ol.appendChild(li);
        sonUst = li;
        alt = null;
      }
    });
    nav.appendChild(ol);
    det.appendChild(nav);
    kutu.appendChild(det);
  }
  return kutu;
}

/** "← önceki": geçmişteki son okumayı VE onun görev bağlamını geri yükler ("✓ Okudum" geri gelir). */
function okumaGeriDon() {
  const onceki = okumaGecmisi.pop();
  if (!onceki) return;
  durum.okunanGorev = onceki.okunanGorev;
  kaynakDrawerYukle(onceki.kaynak, { icGezinme: true });
}

/** Geri düğmesi: geçmiş boşsa gizli, değilse "← <önceki başlık>" (textContent: başlık HTML olarak yorumlanmaz). */
function okumaGeriCiz() {
  const d = document.getElementById("oku-drawer");
  if (!d) return;
  const bar = d.querySelector(".oku-drawer-geri-bar");
  const onceki = okumaGecmisi[okumaGecmisi.length - 1];
  bar.hidden = !onceki;
  d.querySelector(".oku-drawer-geri").textContent = onceki ? "← " + (onceki.kaynak.baslik || "Kaynak") : "";
}

/** Panel kapanınca ya da görev/liste üzerinden yeniden açılınca geçmiş silinir. */
function okumaGecmisiniSil() {
  okumaGecmisi = [];
  okumaGeriCiz();
}

/** Dış (http/https) bağlantılar yeni sekmede ve opener'sız açılır: okuma yeri ve uygulama kaybolmaz. */
function disBaglantilariAyarla(kok) {
  kok.querySelectorAll('a[href^="http://"], a[href^="https://"]').forEach((a) => {
    a.target = "_blank";
    a.rel = "noopener noreferrer";
  });
}

// ---------- etkileşimli ders sahneleri ve sıcaklık oyun alanı (ADR-0024) ----------
// Sunucu (SahneCizici) JS'siz de eksiksiz HTML üretir: bütün diyagram + numaralı adımlar, olasılık tablosu. Burada
// yalnız ZENGİNLEŞTİRİLİR. CSP: satır içi stil/betik yok; adım durumu data-durum özniteliğiyle (CSS seçer), çubuk
// genişliği CSSOM ile (element.style.width) verilir. İçerik SVG'sine class/data-* YAZILMAZ (SvgSuzgeci izin vermez);
// data-durum yalnız çalışma anında eklenir. Bir hata sayfayı düşürmez: o sahne JS'siz hâliyle kalır.
const SAHNE_ONEKI = /^[a-z][a-z0-9]{1,19}$/; // SahneBicimi.ONEK ile aynı
let sicaklikSayaci = 0;

/** {@code kok} içindeki sahne ve oyun alanlarını kurar. baglam: analitik için yalnız tam sayılar ({hafta, gun}). */
function etkilesimliIcerikKur(kok, baglam) {
  if (!kok || !kok.querySelectorAll) return;
  kok.querySelectorAll("figure.sahne").forEach((f) => {
    try { sahneKur(f, baglam); } catch (e) { /* JS'siz hâl kalır */ }
  });
  kok.querySelectorAll("figure.sicaklik").forEach((f) => {
    try { sicaklikKur(f); } catch (e) { /* JS'siz hâl kalır */ }
  });
}

function sahneKur(f, baglam) {
  if (f.dataset.hazir === "1") return;
  const onek = f.dataset.sahne || "";
  const tuval = f.querySelector(".sahne-tuval");
  const svg = tuval ? tuval.querySelector("svg") : null;
  const liste = f.querySelector("ol.sahne-adimlar");
  if (!SAHNE_ONEKI.test(onek) || !svg || !liste) return;
  const maddeler = Array.from(liste.children).filter((c) => c.tagName === "LI");
  const n = maddeler.length;
  // Kimlik deseni sahnenin KENDİ SVG'sinde aranır: aynı sayfadaki başka sahneler etkilenmez.
  const desen = new RegExp("^" + onek + "-adim-([1-9][0-9]?)(?:-[a-z0-9]+)*$");
  const ogeler = [];
  svg.querySelectorAll("[id]").forEach((o) => {
    const m = desen.exec(o.id);
    if (m) ogeler.push({ o, adim: Number(m[1]) });
  });
  if (n < 2 || !ogeler.length) return;
  f.dataset.hazir = "1";
  f.classList.add("sahne-etkin");

  const baslik = f.querySelector(".sahne-baslik");
  const ad = baslik ? baslik.textContent.replace(/\s*\(\d+ adım\)\s*$/, "") : "Sahne";
  f.tabIndex = 0;
  f.setAttribute("role", "group");
  f.setAttribute("aria-roledescription", "adım adım diyagram");
  f.setAttribute("aria-label", ad + ". Adımlar arasında sol ve sağ ok tuşlarıyla gezebilirsin.");

  const govde = el("div", "sahne-govde");
  const yan = el("div", "sahne-yan");
  const anlatim = el("div", "sahne-anlatim");
  anlatim.setAttribute("aria-live", "polite");
  const sayac = el("p", "sahne-sayac mono");
  const metin = el("div", "sahne-metin");
  anlatim.append(sayac, metin);
  const kontrol = el("div", "sahne-kontrol");
  const geri = dugme("btn sahne-geri", "← Geri");
  const ileri = dugme("btn sahne-ileri", "İleri →");
  kontrol.append(geri, ileri);
  yan.append(anlatim, kontrol);
  tuval.replaceWith(govde);
  govde.append(tuval, yan);
  const tum = el("details", "sahne-tum");
  tum.appendChild(el("summary", null, "Bütün adımları birlikte gör"));
  liste.replaceWith(tum);
  tum.appendChild(liste);

  let simdi = 1;
  let tamamlandi = false;
  function goster(k) {
    simdi = Math.max(1, Math.min(n, k));
    ogeler.forEach(({ o, adim }) => {
      o.setAttribute("data-durum", adim < simdi ? "gecmis" : (adim === simdi ? "simdi" : "gelecek"));
    });
    sayac.textContent = "Adım " + simdi + " / " + n;
    metin.replaceChildren(...Array.from(maddeler[simdi - 1].childNodes, (c) => c.cloneNode(true)));
    maddeler.forEach((li, i) => {
      if (i === simdi - 1) li.setAttribute("aria-current", "step");
      else li.removeAttribute("aria-current");
    });
    // Odaktaki düğme devre dışı kalırsa odak kaybolmasın (klavyeyle gezinme sürsün): diğer düğmeye geçer.
    const odak = document.activeElement;
    geri.disabled = simdi === 1;
    ileri.disabled = simdi === n;
    if (odak === geri && geri.disabled) ileri.focus();
    if (odak === ileri && ileri.disabled) geri.focus();
    if (simdi === n && !tamamlandi) {
      tamamlandi = true;
      analitikOlay("sahne_tamamlandi", Object.assign({}, baglam || {}, { adim_sayisi: n }));
    }
  }
  geri.addEventListener("click", () => goster(simdi - 1));
  ileri.addEventListener("click", () => goster(simdi + 1));
  if (onek === "mimarisiparis") {
    f.classList.add("sahne-deney");
    tuval.tabIndex = 0;
    tuval.setAttribute("role", "region");
    tuval.setAttribute("aria-label", "Mimari diyagramı. Dar ekranda sağa ve sola kaydır.");
    const secimler = el("div", "sahne-secimler");
    const siparis = dugme("btn sahne-siparis", "Sipariş ver");
    const ariza = dugme("btn sahne-ariza", "Ödeme yanıt vermiyor");
    const yuk = dugme("btn sahne-yuk", "Yük arttı");
    siparis.addEventListener("click", () => goster(3));
    ariza.addEventListener("click", () => goster(4));
    yuk.addEventListener("click", () => goster(5));
    secimler.append(siparis, ariza, yuk);
    yan.insertBefore(secimler, kontrol);
  }
  f.addEventListener("keydown", (e) => {
    if (e.altKey || e.ctrlKey || e.metaKey || e.shiftKey) return;
    const kaydirmaAlani = e.target.closest && e.target.closest(".sahne-tuval");
    if (kaydirmaAlani && kaydirmaAlani.scrollWidth > kaydirmaAlani.clientWidth) return;
    if (e.target.closest && e.target.closest("input, textarea, select")) return;
    if (e.key === "ArrowRight") { e.preventDefault(); goster(simdi + 1); }
    else if (e.key === "ArrowLeft") { e.preventDefault(); goster(simdi - 1); }
  });
  goster(1);
}

/** Ondalık sayıyı Türkçe yazar: 0.7 → "0,7". */
function turkceOndalik(x, basamak) {
  return Number(x).toFixed(basamak).replace(".", ",");
}

/** Sayısal olarak kararlı softmax(logit / T) (SahneBicimi.softmax ile aynı). */
function softmaxT(logitler, t) {
  const enBuyuk = Math.max(...logitler);
  const us = logitler.map((l) => Math.exp((l - enBuyuk) / t)); // önce çıkar, sonra böl: küçük t'de taşma yok
  const toplam = us.reduce((a, b) => a + b, 0);
  return us.map((v) => v / toplam);
}

function sicaklikKur(f) {
  if (f.dataset.hazir === "1") return;
  const tablo = f.querySelector("table.sicaklik-tablo");
  if (!tablo) return;
  const adaylar = [];
  tablo.querySelectorAll("tbody tr").forEach((tr) => {
    const logit = Number(tr.dataset.logit);
    const hucre = tr.querySelector("td");
    if (hucre && tr.dataset.logit !== undefined && Number.isFinite(logit)) {
      adaylar.push({ metin: hucre.textContent, logit });
    }
  });
  if (adaylar.length < 2) return;
  f.dataset.hazir = "1";
  f.classList.add("sicaklik-etkin");
  const kimlik = "sicaklik-t-" + (++sicaklikSayaci);

  const ayar = el("div", "sicaklik-ayar");
  const etiket = el("label", null, "Sıcaklık (temperature)");
  etiket.htmlFor = kimlik;
  const kaydirici = document.createElement("input");
  kaydirici.type = "range";
  kaydirici.id = kimlik;
  kaydirici.min = "0.1";
  kaydirici.max = "2";
  kaydirici.step = "0.1";
  kaydirici.value = "1";
  kaydirici.className = "sicaklik-kaydirici";
  const deger = el("output", "sicaklik-deger mono");
  deger.setAttribute("for", kimlik);
  ayar.append(etiket, kaydirici, deger);

  const cubuklar = el("ul", "sicaklik-cubuklar");
  const satirlar = adaylar.map((a) => {
    const li = el("li", "sicaklik-satir");
    const iz = el("span", "sicaklik-iz");
    iz.setAttribute("aria-hidden", "true");
    const dolgu = el("span", "sicaklik-dolgu");
    iz.appendChild(dolgu);
    const yuzde = el("span", "sicaklik-yuzde mono");
    li.append(el("span", "sicaklik-ad", a.metin), iz, yuzde);
    cubuklar.appendChild(li);
    return { li, dolgu, yuzde };
  });
  const ornekle = dugme("btn sicaklik-ornekle", "Örnekle");
  const sonuc = el("p", "sicaklik-sonuc");
  sonuc.setAttribute("aria-live", "polite");
  const gecmis = el("p", "sicaklik-gecmis mono");

  let olasiliklar = [];
  let ornekler = [];
  function guncelle() {
    const t = Math.min(2, Math.max(0.1, Number(kaydirici.value) || 1));
    olasiliklar = softmaxT(adaylar.map((a) => a.logit), t);
    deger.textContent = turkceOndalik(t, 1);
    kaydirici.setAttribute("aria-valuetext", "Sıcaklık " + turkceOndalik(t, 1));
    satirlar.forEach((s, i) => {
      const y = olasiliklar[i] * 100;
      s.dolgu.style.width = y.toFixed(1) + "%"; // CSSOM: CSP style-src'ye takılmaz
      s.yuzde.textContent = "%" + turkceOndalik(y, 1);
      s.li.classList.remove("secildi");
    });
    ornekler = []; // geçmiş tek bir sıcaklığa ait kalsın
    sonuc.textContent = "";
    gecmis.textContent = "";
  }
  ornekle.addEventListener("click", () => {
    const r = Math.random();
    let birikim = 0;
    let secilen = olasiliklar.length - 1;
    for (let i = 0; i < olasiliklar.length; i++) {
      birikim += olasiliklar[i];
      if (r < birikim) { secilen = i; break; }
    }
    satirlar.forEach((s, i) => s.li.classList.toggle("secildi", i === secilen));
    const a = adaylar[secilen];
    sonuc.textContent = "Model bu kez “" + a.metin + "” seçti (olasılığı %"
        + turkceOndalik(olasiliklar[secilen] * 100, 1) + ").";
    ornekler.push(a.metin);
    if (ornekler.length > 12) ornekler.shift();
    gecmis.textContent = "Son örnekler (sıcaklık " + turkceOndalik(Number(kaydirici.value), 1) + "): "
        + ornekler.join(", ");
  });
  kaydirici.addEventListener("input", guncelle);

  tablo.hidden = true; // aynı bilgi çubuklarda; JS'siz sayfada tablo görünür kalır
  const istem = f.querySelector(".sicaklik-istem");
  const yer = istem || f.querySelector(".sicaklik-baslik");
  const parcalar = [ayar, cubuklar, ornekle, sonuc, gecmis];
  if (yer) yer.after(...parcalar);
  else f.append(...parcalar);
  guncelle();
}
// ---------- etkileşimli ders sahneleri sonu ----------

// Okuma paneli geçmişi (yalnız metin içi bağlantı gezinmesi): { kaynak, okunanGorev } yığını.
const OKUMA_GECMISI_EN_COK = 20;
let okumaGecmisi = [];
let okumaSimdiki = null; // panelde şu an açık kaynak (seçim listesindeyken null)

let drawerKapatTimer = null; // kapanış timeout'u — 240ms içinde yeni açılış olursa iptal (#r5)
function okumaDraweriGoster() {
  if (drawerKapatTimer) { clearTimeout(drawerKapatTimer); drawerKapatTimer = null; }
  const d = okumaDraweriAl();
  const b = document.getElementById("oku-backdrop");
  b.hidden = false;
  d.hidden = false;
  document.body.classList.add("oku-acik");
  requestAnimationFrame(() => { b.classList.add("acik"); d.classList.add("acik"); });
}

function okumaDraweriKapat() {
  const d = document.getElementById("oku-drawer");
  const b = document.getElementById("oku-backdrop");
  if (!d || d.hidden) return;
  okumaSimdiki = null;
  okumaGecmisiniSil();
  d.classList.remove("acik");
  b.classList.remove("acik");
  document.body.classList.remove("oku-acik");
  drawerKapatTimer = setTimeout(() => { d.hidden = true; b.hidden = true; drawerKapatTimer = null; }, 240);
}

let drawerNesli = 0; // son açılan kaynak kazansın — bayat /api/kaynak yanıtı ekranı ezmesin (#7)
/**
 * Bir kaynağı (liste nesnesi) yan-sayfada açar; başlık listeden, gövde /api/kaynak'tan.
 * {@code icGezinme}: metin içi bağlantı ya da "←" ile gelindi, geçmiş korunur; aksi hâlde (görev, liste) silinir.
 * {@code parca}: açılınca kaydırılacak başlık kimliği ({@code /kaynak/x#b-…} bağlantısı).
 */
async function kaynakDrawerYukle(kaynak, { icGezinme = false, parca = null } = {}) {
  const nesil = ++drawerNesli;
  const d = okumaDraweriAl();
  if (!icGezinme) okumaGecmisi = [];
  okumaSimdiki = kaynak;
  okumaGeriCiz();
  const baslikEl = d.querySelector(".oku-drawer-baslik");
  const govde = d.querySelector(".oku-drawer-govde");
  const alt = d.querySelector(".oku-drawer-alt");
  baslikEl.textContent = kaynak.baslik || "Kaynak";
  govde.innerHTML = "";
  alt.innerHTML = "";
  govde.appendChild(el("p", "qmeta mono", "yükleniyor…"));
  okumaDraweriGoster();
  analitikSayfa(kaynak.baslik || "Kaynak", "/kaynak/" + encodeURIComponent(kaynak.slug));
  try {
    const k = await api("/api/kaynak/" + kaynak.slug);
    if (nesil !== drawerNesli) return; // daha yeni bir kaynak açıldı — bayat cevabı basma (#7)
    govde.innerHTML = "";
    const icerik = el("div", "oku-metin");
    icerik.innerHTML = k.html; // güvenilir backend HTML'i
    disBaglantilariAyarla(icerik);
    etkilesimliIcerikKur(icerik); // ADR-0024
    govde.append(okumaYardimiCiz(k), icerik);
    govde.scrollTop = 0;
    if (parca) paneldeParcayaGit(govde, parca);
    // "✓ Okudum" butonu: göreve bağlı okuma VE görev henüz bitmemişse (DOM checkbox'a bağlı DEĞİL —
    // görev barından da çağrılabilir; kutu null olabilir). Tamamlama artık öğretmen kapısından geçer.
    if (durum.okunanGorev && durum.okunanGorev.t && !durum.okunanGorev.t.tamamlandi) {
      const okudum = el("button", "btn oku-okudum-btn", "✓ Okudum");
      okudum.type = "button";
      okudum.addEventListener("click", okudumTamamla);
      alt.appendChild(okudum);
    }
    // Not: İngilizce orijinale yönlendirme linki KALDIRILDI — öğrenci İngilizce bilmiyor,
    // Türkçe çalışma metni zaten tam içerik (kullanıcı isteği).
  } catch (h) {
    if (nesil !== drawerNesli) return; // bayat hata yeni drawer'ı ezmesin (#7)
    govde.innerHTML = "";
    govde.appendChild(el("p", "quiz-sonuc kaldi", "Kaynak açılamadı: " + h.message));
  }
}

/** Eşleşme bulunamayınca: yan-sayfada haftanın kaynaklarını tıklanabilir liste olarak sun. */
function kaynakSecimDraweri() {
  ++drawerNesli; // uçuşan eski kaynak yüklemesi seçim listesini ezmesin (#7)
  const adaylar = durum.kaynaklar.filter((k) => k.etiketler.includes(durum.aktifHafta));
  if (adaylar.length === 0) {
    alert("Bu hafta için çalışma metni yok.");
    return;
  }
  const d = okumaDraweriAl();
  okumaSimdiki = null;
  okumaGecmisiniSil(); // görevden yeni açılış
  d.querySelector(".oku-drawer-baslik").textContent = "Hangi kaynağı okumak istersin?";
  const govde = d.querySelector(".oku-drawer-govde");
  govde.innerHTML = "";
  d.querySelector(".oku-drawer-alt").innerHTML = "";
  const liste = el("div", "oku-secim-liste");
  adaylar.forEach((k) => {
    const satir = dugme("kaynak-satir");
    satir.append(el("span", "kaynak-ad", k.baslik),
        el("span", "kaynak-meta mono", `${k.yazar} · ${k.tarih}`));
    satir.addEventListener("click", () => kaynakDrawerYukle(k)); // aynı drawer o kaynağı yükler
    liste.appendChild(satir);
  });
  govde.appendChild(liste);
  okumaDraweriGoster();
}

/** "✓ Okudum": okuma görevini öğretmen-kapısına BAĞLAR (doğrudan bitirmez). Sohbet kapalıysa doğrudan tamamlar. */
async function okudumTamamla() {
  const gv = durum.okunanGorev;
  const baslikEl = document.querySelector("#oku-drawer .oku-drawer-baslik");
  const baslik = (baslikEl && baslikEl.textContent) || "Yazı";
  okumaDraweriKapat();
  durum.okunanGorev = null;
  if (!gv) return; // göreve bağlı olmayan okuma (browse) — tamamlanacak görev yok
  const gun = gv.g.gun;
  if (!durum.sohbetAcik) { // yumuşak kapı için sohbet şart — kapalıysa (anahtarsız) doğrudan tamamla
    if (await gorevTamamla(gv.g.gun, gv.t.index)) haftaCiz();
    return;
  }
  // AI açık: görevi HENÜZ tamamlama — öğretmen bir yansıtma sorusu sorup samimi cevapla geçirecek.
  // hafta = AI çalışma haftası (kilitli önizleme aktifHafta'yı kaydırsa bile yanlış haftaya görev isteği GİTMESİN).
  durum.gorevBekleyen = { hafta: sohbetHaftasi(), gun, index: gv.t.index, tip: "oku" };
  gorevBariGuncelle(); // bar artık "okudun, öğretmenin sorusunu cevapla" durumunu bilsin
  await okuSonrasiSohbet(baslik, gun);
}

/** Okuma sonrası: sohbete geç, geçmişi yükle, 'okudun ✓' + öğretmenin yansıtma sorusu (görev HENÜZ geçmedi). */
async function okuSonrasiSohbet(baslik, gun) {
  const nesil = haftaSecNesli;
  chatGirdi().placeholder = "Soru sor ya da 'ben şunu yaptım' de… (Enter = gönder)";
  await sohbetGecmisiYukle();
  if (nesil !== haftaSecNesli) return; // bu sırada hafta değişti — bayat okuma sorusunu basma (#4)
  // Görev HENÜZ tamamlanmadı — öğretmen samimi bir cevapla geçirecek (yumuşak kapı):
  mesajEkle("sistem", `📖 "${baslik}" yazısını okudun ✓`);
  mesajEkle("asistan", "Şimdi kısaca üstünden geçelim: yazıdaki en önemli 1-2 nokta neydi? Kendi cümlelerinle yaz; yazınca bu görev tamamlanır.");
  panelFokusla();
}

// ---------- haftalık rapor ----------
async function raporGoster(hafta, btn, yenile = false) {
  const alan = document.getElementById("rapor-alani");
  alan.innerHTML = "";
  alan.appendChild(el("p", "qmeta mono", yenile ? "rapor yeniden üretiliyor… (~30 sn)" : "rapor hazırlanıyor…"));
  btn.disabled = true;
  try {
    const r = yenile
        ? await api(`/api/rapor/${hafta}/yenile`, { method: "POST" })
        : await api(`/api/rapor/${hafta}`);
    alan.innerHTML = "";
    const kutu = el("div", "rapor-kutu");
    kutu.innerHTML = r.html; // backend commonmark escapeHtml ile üretir
    const altBar = el("div", "rapor-alt mono");
    altBar.append(el("span", null, r.cacheden ? "daha önce hazırlanmıştı" : "yeni hazırlandı"));
    const yenileBtn = el("button", "btn btn-ikincil", "Yenile");
    yenileBtn.addEventListener("click", () => raporGoster(hafta, btn, true));
    const kapatBtn = el("button", "btn btn-ikincil", "Kapat");
    kapatBtn.addEventListener("click", () => (alan.innerHTML = ""));
    altBar.append(yenileBtn, kapatBtn);
    alan.append(kutu, altBar);
  } catch (h) {
    alan.innerHTML = "";
    alan.appendChild(el("p", "quiz-sonuc kaldi", "Rapor alınamadı: " + h.message));
  } finally {
    btn.disabled = false;
  }
}

// ---------- AI quiz üretimi ----------
function aiQuizBolumu(hafta) {
  const kutu = el("div", "quiz ai-quiz");
  kutu.append(el("h3", null, "AI'dan yeni sorular"),
      el("p", "qmeta mono", "Bu haftanın sabit sorularından farklı, yeni sorular üretilir"));
  const btn = el("button", "btn", "5 Yeni Soru Üret");
  btn.addEventListener("click", async () => {
    btn.disabled = true;
    btn.textContent = "üretiliyor… (~20sn)";
    try {
      const q = await api("/api/quiz/uret", {
        method: "POST", headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ hafta, adet: 5 }),
      });
      const sorular = q.sorular.map((s) => ({
        soru: s.soru, secenekler: s.secenekler,
        dogruIndex: s.dogru_index, aciklama: s.aciklama,
      }));
      kutu.replaceWith(quizCiz({ no: hafta, quiz: sorular, sonQuizPuan: null }, "AI_URETIM"));
    } catch (h) {
      btn.textContent = "5 Yeni Soru Üret";
      btn.disabled = false;
      alert("Quiz üretilemedi: " + h.message);
    }
  });
  kutu.appendChild(btn);
  return kutu;
}

function gunCiz(g, kilitli = false, haftaKilitli = false) {
  const gun = el("div", "day" + (kilitli ? " gun-kilitli" : ""));
  gun.dataset.gun = g.gun; // görev barının "sonraki güne geç" butonu bu günü bulabilsin
  gun.dataset.gun = g.gun;
  const bas = dugme("day-head");
  bas.setAttribute("aria-expanded", "false");
  if (kilitli) bas.setAttribute("aria-disabled", "true"); // odaklanır, title okunur; tıklama bir şey yapmaz
  const biten = g.gorevler.filter((t) => t.tamamlandi).length;
  const tumBitti = biten === g.gorevler.length && g.gorevler.length > 0;
  const stat = el("span", "dstat mono" + (tumBitti ? " done" : ""), `${biten}/${g.gorevler.length}`);
  bas.append(el("span", "dno mono", "GÜN " + g.gun), el("span", "dtitle", g.baslik), stat,
      el("span", "chev", kilitli ? "🔒" : "▶"));
  bas.lastChild.setAttribute("aria-hidden", "true");
  if (kilitli) bas.append(gizliMetin(" (kilitli)"));
  if (kilitli) bas.title = "Önce önceki günleri bitir";
  bas.addEventListener("click", () => {
    if (kilitli) return; // kilitli gün açılmaz
    const aciliyor = !gun.classList.contains("open");
    if (aciliyor && gun.parentElement) { // accordion: aynı anda tek gün açık — diğerlerini kapat
      gun.parentElement.querySelectorAll(".day.open").forEach((d) => gunAcikYaz(d, false));
    }
    gunAcikYaz(gun, aciliyor);
    durum.acikGun = aciliyor ? g.gun : null;
    if (aciliyor) {
      const hNo = durum.detay ? durum.detay.no : durum.aktifHafta;
      analitikSayfa("Hafta " + hNo + " · Gün " + g.gun + " — " + g.baslik, "/hafta/" + hNo + "/gun/" + g.gun);
      durum.aktifGun = g.gun; // görüntü günü
      if (!haftaKilitli) {    // AI günü/bağlamı yalnız AÇIK (çalışma) haftada değişir
        if (durum.aktifGorev && durum.aktifGorev.gun !== g.gun) aktifGorevTemizle();
        durum.sohbetGun = g.gun;
        chatDurumYaz();
        gorevBariGuncelle(); // gün değişti — bar yeni günün aktif görevine güncellensin
      }
    }
  });

  const govde = el("div", "day-body");
  const ders = el("div", "ders");
  ders.innerHTML = g.dersHtml; // backend commonmark ile üretir (escapeHtml açık)
  disBaglantilariAyarla(ders);
  etkilesimliIcerikKur(ders, { hafta: durum.detay ? durum.detay.no : durum.aktifHafta, gun: g.gun }); // ADR-0024
  ders.addEventListener("click", kaynakBaglantisiTikla); // dersteki kaynak bağlantısı okuma panelinde açılır
  govde.appendChild(ders);

  const liste = el("div", "tasklist");
  govde.appendChild(liste);

  // Görevler SIRAYLA açılır: ilk bitmemiş = aktif, sonrakiler kilitli. Tamamlanınca yeniden çizilir.
  function tasklistCiz() {
    liste.innerHTML = "";
    liste.appendChild(el("div", "ipucu", haftaKilitli
        ? "👁 Bu hafta henüz açık değil. Görevleri okuyup inceleyebilirsin ama henüz YAPAMAZSIN. Kaynakları aşağıdan okuyabilirsin."
        : durum.sunucuAi
          ? "💡 Görevleri SIRAYLA yap: birini bitirince sıradaki açılır. Sağdaki düğmeye bas; kutucuğu sistem işaretler."
          : "💡 Görevleri SIRAYLA yap: birini bitirince sıradaki açılır. Bitirdiğin görevi ✓ düğmesiyle kendin işaretle."
            + (durum.site ? " Yaz görevlerinde cevabını yazıp kaydedersin." : "")
            + (durum.sohbetAcik ? " Oku ve tartış görevlerini istersen AI öğretmenle de tamamlayabilirsin." : "")));
    const aktifIdx = g.gorevler.findIndex((t) => !t.tamamlandi);
    g.gorevler.forEach((t, i) => {
      const tip = gorevTipiCikar(t.metin);
      const meta = GOREV_TIPLERI[tip];
      // Kilitli haftada görev-sırası kilidi UYGULANMAZ (hepsi salt-görüntü); zaten hepsi devre dışı.
      const kilitli = !haftaKilitli && !t.tamamlandi && aktifIdx !== -1 && i > aktifIdx;
      const aktif = !haftaKilitli && !t.tamamlandi && i === aktifIdx;
      const satir = el("div", "task" + (t.tamamlandi ? " checked" : "") + (kilitli ? " task-kilitli" : "") + (aktif ? " task-aktif" : ""));
      const kutu = document.createElement("input");
      kutu.type = "checkbox";
      kutu.checked = t.tamamlandi;
      // kilitli hafta → tamamlanamaz; AI kapısının işaretlediği görevde (sohbet açıkken oku/tartış, sunucu AI'da yaz)
      // kutu salt-durum. Kendin işaretlenen görev (ör. sitede anahtarla "yaz") geri alınabilsin.
      kutu.disabled = haftaKilitli || kilitli || kutuSaltDurum(tip);
      kutu.addEventListener("change", async () => {
        // haftaCiz: yalnız tasklistCiz değil — günün son görevi bitince SONRAKİ GÜN kilidi de kalksın (#r5)
        // kutu.checked = tıklamadan SONRAKİ (istenen) durum — sunucuya hedef olarak gider (idempotent)
        if (await gorevDurumuGonder(g.gun, t.index, kutu.checked, satir, kutu, stat, g)) haftaCiz();
      });
      const rozet = el("span", "tip-rozet " + meta.sinif, kilitli ? "🔒" : meta.ikon);
      rozet.title = kilitli ? "Önce önceki görevleri bitir" : meta.etiket;
      const metinEl = el("span", "task-metin", t.metin); // el() → textContent (XSS-güvenli)
      // Kendin işaretlenen yaz/tartış görevinde ana düğme doğrudan "Yaptım ✓"/"Tartıştım ✓" olur (bitince gizli);
      // oku görevinde ana düğme yazıyı açar, aktif satıra ayrıca "Okudum ✓" eklenir.
      const kendin = kendinIsaretler(tip);
      const isaretDugmesi = kendin && tip !== "oku";
      const aksiyon = el("button", "task-aksiyon " + meta.sinif + (isaretDugmesi ? " task-isaretle" : ""),
          isaretDugmesi ? ISARETLE_METNI[tip] : meta.btn);
      aksiyon.type = "button";
      aksiyon.disabled = haftaKilitli || kilitli; // kilitli hafta → görev eylemi yok
      aksiyon.addEventListener("click", () => gorevAksiyon(tip, g, t, kutu, satir, stat));
      satir.append(kutu, rozet, metinEl);
      if (aktif) satir.appendChild(el("span", "simdi-rozet", "sıra sende"));
      if (!(isaretDugmesi && t.tamamlandi)) satir.appendChild(aksiyon);
      if (kendin && tip === "oku" && aktif) {
        const okudum = el("button", "task-aksiyon task-isaretle", ISARETLE_METNI.oku);
        okudum.type = "button";
        okudum.title = "Yazıyı okuduysan kendin işaretle";
        okudum.addEventListener("click", () => kendinIsaretle(g, t, kutu, satir, stat, okudum));
        satir.appendChild(okudum);
      }
      liste.appendChild(satir);
    });
  }
  tasklistCiz();
  gun.append(bas, govde);
  return gun;
}

/** "Okudum ✓ / Yaptım ✓ / Tartıştım ✓": görevi doğrudan tamamlar (AI kapısı yok) ve paneli yeniden çizer. */
async function kendinIsaretle(g, t, kutu, satir, stat, btn) {
  if (btn) btn.disabled = true; // çift tık: gereksiz ikinci POST atılmasın (uç zaten idempotent)
  if (await gorevDurumuGonder(g.gun, t.index, true, satir, kutu, stat, g)) haftaCiz();
  else if (btn) btn.disabled = false;
}

/** Görevi istenen duruma (hedef) ayarlar — idempotent uç. Başarılıysa true, hata olursa false döner
 *  (çağıran akış buna göre karar verir). */
async function gorevDurumuGonder(gun, gorevIndex, hedef, satir, kutu, stat, g) {
  const oncekiDisabled = kutu.disabled; // AI açıkken salt-durum checkbox'ı yeniden açılmasın (#3)
  kutu.disabled = true;
  try {
    const yanit = await api("/api/gorev/durum", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      // Görev tamamlama AI ÇALIŞMA haftasına ait (okuma-kapısı/görev barı) — kilitli önizleme
      // durum.aktifHafta'yı kaydırsa bile YANLIŞ haftaya istek GİTMESİN (inceleme KRİTİK bulgusu).
      body: JSON.stringify({ hafta: sohbetHaftasi(), gun, gorevIndex, tamamlandi: hedef }),
    });
    kutu.checked = yanit.tamamlandi;
    satir.classList.toggle("checked", yanit.tamamlandi);
    const oncedenBitmis = g.gorevler.find((t) => t.index === gorevIndex).tamamlandi;
    g.gorevler.find((t) => t.index === gorevIndex).tamamlandi = yanit.tamamlandi;
    if (yanit.tamamlandi === true && !oncedenBitmis) analitikOlay("gorev_tamamlandi", { hafta: sohbetHaftasi(), gun });
    const biten = g.gorevler.filter((t) => t.tamamlandi).length;
    stat.textContent = `${biten}/${g.gorevler.length}`;
    stat.classList.toggle("done", biten === g.gorevler.length);
    await ozetYenile();
    return true;
  } catch (h) {
    const kayit = g.gorevler.find((t) => t.index === gorevIndex);
    kutu.checked = kayit ? kayit.tamamlandi : kutu.checked; // gerçek persisted duruma sabitle — flip DEĞİL (aksiyon çağrılarında yanlış işaret bırakmasın)
    alert("Kaydedilemedi: " + h.message);
    return false;
  } finally {
    kutu.disabled = oncekiDisabled;
  }
}

/** DOM-BAĞIMSIZ görev tamamlama (bar + okuma kartı kullanır; satir/kutu/stat gerektirmez).
 *  - Doğru haftaya gider: durum.sohbetHafta ?? durum.aktifHafta (kilitli önizleme kaydırsa bile).
 *  - İDEMPOTENT: sunucuya hedef (tamamlandi: true) gider; ayrıca zaten bitmişse hiç POST atmaz.
 *  Görev bittiyse true, hata olursa false döner. */
const gorevIslemde = new Set(); // uçuşan istek anahtarları — sunucu artık idempotent; bu yalnız gereksiz çift POST'u keser
async function gorevTamamla(gun, gorevIndex) {
  const hafta = sohbetHaftasi();
  const anahtar = `${hafta}:${gun}:${gorevIndex}`;
  // Çalışma haftasının in-memory modelini seç (kilitli önizleme durum.detay'ı kaydırsa bile sohbetDetay doğru).
  const d = (durum.sohbetDetay && durum.sohbetDetay.no === hafta) ? durum.sohbetDetay
          : (durum.detay && durum.detay.no === hafta) ? durum.detay : null;
  const g = d ? d.gunler.find((x) => x.gun === gun) : null;
  const kayit = g ? g.gorevler.find((t) => t.index === gorevIndex) : null;
  if (kayit && kayit.tamamlandi) return true; // zaten bitmiş — gereksiz POST atma
  if (gorevIslemde.has(anahtar)) return true; // aynı görev HÂLÂ işleniyor — ikinci POST gereksiz
  gorevIslemde.add(anahtar);
  try {
    const yanit = await api("/api/gorev/durum", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ hafta, gun, gorevIndex, tamamlandi: true }),
    });
    if (kayit) kayit.tamamlandi = yanit.tamamlandi;
    if (yanit.tamamlandi === true) analitikOlay("gorev_tamamlandi", { hafta, gun });
    await ozetYenile();
    return yanit.tamamlandi === true;
  } catch (h) {
    alert("Kaydedilemedi: " + h.message);
    return false;
  } finally {
    gorevIslemde.delete(anahtar);
  }
}

/** gorevBekleyen için görev kaydını doğru haftanın in-memory modelinden bulur (yumuşak kapı bayat-kontrolü). */
function gorevKaydiBul(hafta, gun, index) {
  const d = (durum.sohbetDetay && durum.sohbetDetay.no === hafta) ? durum.sohbetDetay
          : (durum.detay && durum.detay.no === hafta) ? durum.detay : null;
  const g = d ? d.gunler.find((x) => x.gun === gun) : null;
  return g ? g.gorevler.find((t) => t.index === index) : null;
}

/** Sohbet panelindeki dinamik "görevi bitir" barı: çalışma haftası/gününün ilk BİTMEMİŞ görevini gösterir.
 *  haftaCiz sonunda + gün değişiminde çağrılır (tek güvenli nokta). */
function gorevBariGuncelle() {
  const bar = document.getElementById("gorev-bar");
  if (!bar) return;
  bar.innerHTML = "";
  bar.hidden = true;
  bar.classList.remove("onizleme", "suruyor", "bitti"); // her çizimde modifikatörleri sıfırla

  const hafta = sohbetHaftasi();
  if (hafta == null || !haftaAcikMi(hafta)) return; // kilitli/önizleme hafta → bar GÖRÜNMEZ
  // Başka bir haftayı ÖNİZLİYORSAN (görüntülenen hafta çalışma haftandan farklı): görev butonu
  // yerine AÇIKLAYICI NOT göster — kullanıcı "AI neden Hafta X'te takıldı?" diye şaşırmasın.
  // Böylece yanlış-hafta bağlamında görev de açılmaz.
  if (durum.aktifHafta != null && durum.aktifHafta !== hafta) {
    bar.hidden = false;
    bar.classList.add("onizleme");
    bar.appendChild(el("span", "gorev-bar-onizleme",
      `📎 Hafta ${durum.aktifHafta} kilitli; şu an yalnız önizliyorsun. AI Öğretmen çalıştığın haftada kalır: Hafta ${hafta}. Devam etmek için sol menüden o haftayı seç.`));
    return;
  }

  const gun = durum.sohbetGun ?? durum.aktifGun;
  const d = (durum.sohbetDetay && durum.sohbetDetay.no === hafta) ? durum.sohbetDetay
          : (durum.detay && durum.detay.no === hafta) ? durum.detay : null;
  const g = d && gun != null ? d.gunler.find((x) => x.gun === gun) : null;
  if (!g) return;

  const aktifIdx = g.gorevler.findIndex((t) => !t.tamamlandi);

  // GÜNÜN TÜM GÖREVLERİ BİTTİ → kullanıcıyı ortada bırakma, SIRADAKİ ADIMI söyle.
  // ("Sonrakini söyle" ancak burada anlamlı: görev üstündeyken sıradaki KİLİTLİ, kullanılamaz.)
  if (aktifIdx === -1) {
    bar.hidden = false;
    bar.classList.add("bitti");
    const sonrakiGun = d.gunler.find((x) => x.gun > g.gun && x.gorevler.some((t) => !t.tamamlandi));
    if (sonrakiGun) {
      bar.appendChild(el("span", "gorev-bar-metin", `🎯 Gün ${g.gun} tamam. Sıradaki: Gün ${sonrakiGun.gun}`));
      const b = el("button", "gorev-bar-btn", "→ Sıradaki güne geç");
      b.type = "button";
      b.addEventListener("click", () => gunKartinaGit(sonrakiGun.gun));
      bar.appendChild(b);
    } else {
      bar.appendChild(el("span", "gorev-bar-metin", "🎯 Tüm günler tamam. Sıradaki: haftalık quiz"));
      const b = el("button", "gorev-bar-btn", "→ Haftalık quiz'e geç");
      b.type = "button";
      b.addEventListener("click", () => quizeGit());
      bar.appendChild(b);
    }
    return;
  }

  const t = g.gorevler[aktifIdx];
  const tip = gorevTipiCikar(t.metin);
  const N = aktifIdx + 1;

  bar.hidden = false;
  bar.appendChild(el("span", "gorev-bar-metin", `${N}. görev: ${t.metin}`)); // el() → textContent (XSS-güvenli)

  // ZATEN GÖREVİN YÜZEYİNDE / SÜRECİNDE MİSİN? Öyleyse "göreve geç" demek yanlış
  // (durum körlüğü) — ne yapman gerektiğini SÖYLE, butonu "geri dön/odaklan"a çevir.
  const yazAlaniAcik = tip === "yaz" && document.getElementById("calisma-girdi")
      && durum.aktifGorev && durum.aktifGorev.gun === g.gun && durum.aktifGorev.index === t.index;
  // Öğretmen kapısı kurulu mu? (oku: "✓ Okudum"a bastın, öğretmen yansıtma bekliyor;
  //  tartis: tartışma başladı.) gorevBekleyen TİPTEN BAĞIMSIZ kontrol edilir — oku'yu
  //  atlamak, "okudum ama bar hâlâ 'göreve geç' diyor" hatasına yol açıyordu.
  const kapidaBekliyor = durum.gorevBekleyen
      && durum.gorevBekleyen.gun === g.gun && durum.gorevBekleyen.index === t.index;

  if (yazAlaniAcik || kapidaBekliyor) {
    bar.classList.add("suruyor");
    const metin = bar.querySelector(".gorev-bar-metin");
    if (yazAlaniAcik) {
      // sitede anahtarsız ziyaretçide değerlendirme düğmesi yok: yalnız "Kaydet ve işaretle" var
      const sonAdim = durum.site && !anahtarOku() ? '"Kaydet ve işaretle"ye' : '"değerlendirt"e';
      metin.textContent = `✍️ ${N}. görevin cevabını yazıyorsun: ortadaki alana yaz, sonra ${sonAdim} bas.`;
      const b = el("button", "gorev-bar-btn", "↓ Yazma alanına dön");
      b.type = "button";
      b.addEventListener("click", () => {
        const ta = document.getElementById("calisma-girdi");
        if (ta) { ta.scrollIntoView({ behavior: "smooth", block: "center" }); ta.focus(); }
      });
      bar.appendChild(b);
    } else if (durum.gorevBekleyen.tip === "oku") {
      metin.textContent = `📖 ${N}. görevdeki yazıyı okudun ✓. Şimdi öğretmenin sorusuna aşağıdaki kutuda kendi cümlelerinle cevap ver. Cevabını yazınca görev tamamlanır.`;
      const b = el("button", "gorev-bar-btn", "↓ Yazı kutusuna odaklan");
      b.type = "button";
      b.addEventListener("click", () => panelFokusla());
      bar.appendChild(b);
    } else {
      metin.textContent = `💬 ${N}. görevi tartışıyorsun. Görüşünü aşağıdaki kutuya yaz.`;
      const b = el("button", "gorev-bar-btn", "↓ Yazı kutusuna odaklan");
      b.type = "button";
      b.addEventListener("click", () => panelFokusla());
      bar.appendChild(b);
    }
    return;
  }

  // Kendin işaretlenen yaz/tartış görevi: bar doğrudan "Yaptım ✓"/"Tartıştım ✓" (oku: yazıyı açar, orada "✓ Okudum").
  if (tip !== "oku" && kendinIsaretler(tip)) {
    const isaret = el("button", "gorev-bar-btn", ISARETLE_METNI[tip]);
    isaret.type = "button";
    isaret.addEventListener("click", async () => {
      isaret.disabled = true;
      if (await gorevTamamla(g.gun, t.index)) haftaCiz(); else isaret.disabled = false;
    });
    bar.appendChild(isaret);
    return;
  }

  // Yüzeyinde DEĞİLSİN → fırlatıcı (launcher). Tamamlama öğretmen kapısında (oku/tartış)
  // ya da değerlendirmede (yaz) olur; bar düz "bitir" YAPMAZ.
  const btn = el("button", "gorev-bar-btn", `→ ${g.gun}. gün ${N}. göreve geç`);
  btn.type = "button";
  btn.addEventListener("click", () => {
    if (tip === "yaz") {
      // DOM-bağımsız aktif görev bağlamı kur; orta kolonda çalışma kartını aç. Görev, yazılıp
      // /api/degerlendir başarıyla dönünce tamamlanır (calismaDegerlendir).
      durum.aktifGorev = { gun: g.gun, index: t.index, metin: t.metin, tip: "yaz", g, kutu: null, satir: null, stat: null };
      calismaGorunumuAc();
      return;
    }
    if (tip === "oku") {
      okuAksiyonu(g, t, null, null, null); // okuma drawer'ı; "✓ Okudum" → öğretmen kapısı
      return;
    }
    // tartis: sohbete odaklan + tartış görevini öğretmen kapısına bağla (açılış sorusu + gorevBekleyen)
    durum.aktifGorev = { gun: g.gun, index: t.index, metin: t.metin, tip: "tartis", g, kutu: null, satir: null, stat: null };
    aktifGorevKartiCiz();
    tartisBaslat(g, t);
    panelFokusla();
  });
  bar.appendChild(btn);
}

/** Görev barındaki "→ Gün N'e geç": o günün kartına kaydırır ve kapalıysa açar.
 *  Çalışma kartı açıkken orta panel değişmiş olabilir → gün listesi DOM'da yoksa önce geri çiz. */
function gunKartinaGit(gunNo) {
  let kart = document.querySelector(`.day[data-gun="${gunNo}"]`);
  if (!kart) { haftaCiz(); kart = document.querySelector(`.day[data-gun="${gunNo}"]`); }
  if (!kart) return;
  if (!kart.classList.contains("open")) {
    const bas = kart.querySelector(".day-head");
    if (bas) bas.click(); // mevcut gün-açma akışını kullan (aktifGun + bar tazelenir)
  }
  kart.scrollIntoView({ behavior: "smooth", block: "start" });
}

/** Görev barındaki "→ Haftalık quiz'e geç": quiz bloğuna kaydırır (yoksa önce hafta panelini geri çiz). */
function quizeGit() {
  let q = document.querySelector(".quiz") || document.querySelector(".quiz-kilit");
  if (!q) { haftaCiz(); q = document.querySelector(".quiz") || document.querySelector(".quiz-kilit"); }
  if (q) q.scrollIntoView({ behavior: "smooth", block: "center" });
}

/** Tartış görevini öğretmen-kapısına bağlar: açılış sorusu bas + gorevBekleyen kur.
 *  Yumuşak kapı: kullanıcı samimi bir görüş yazınca gonder() görevi geçirir. */
function tartisBaslat(g, t) {
  durum.gorevBekleyen = { hafta: sohbetHaftasi(), gun: g.gun, index: t.index, tip: "tartis" };
  // t.metin kullanıcı/görev metni → mesajEkle el()/textContent ile basar (XSS-güvenli).
  mesajEkle("asistan", `💬 Tartışma görevi: "${t.metin}" Bu konuda ne düşünüyorsun? Kendi görüşünü birkaç cümleyle yaz; birlikte üstünden geçip görevi tamamlayalım.`);
  gorevBariGuncelle(); // bar artık "tartışma SÜRÜYOR" durumunu bilsin (→ "tartışıyorsun")
}

// ---------- görev aksiyonları (tipe göre iş başlatır) ----------
function gorevAksiyon(tip, g, t, kutu, satir, stat) {
  if (tip === "oku") { okuAksiyonu(g, t, kutu, satir, stat); return; }

  // AI yolu kapalı (anahtarsız sohbet; yerelde sunucu AI'sı yoksa yaz) → "Yaptım ✓"/"Tartıştım ✓": doğrudan tamamla
  if (kendinIsaretler(tip)) { kendinIsaretle(g, t, kutu, satir, stat); return; }

  // yaz / tartis: AI paneliyle entegre
  durum.aktifGorev = { gun: g.gun, index: t.index, metin: t.metin, tip, kutu, satir, stat, g };

  if (tip === "yaz") {
    calismaGorunumuAc();          // orta kolonda geniş çalışma kartı (ferah yazma alanı)
  } else { // tartis
    aktifGorevKartiCiz();
    tartisBaslat(g, t);           // öğretmen kapısı: açılış sorusu + gorevBekleyen
    panelFokusla();
  }
}

/** OKU: görev bağlamını saklar, haftanın kaynak adaylarını skorlar, en iyisini yan-sayfada açar. */
function okuAksiyonu(g, t, kutu, satir, stat) {
  durum.okunanGorev = { g, t, kutu, satir, stat };
  const m = (t.metin || "").toLocaleLowerCase("tr");
  const adaylar = durum.kaynaklar.filter((k) => k.etiketler.includes(durum.aktifHafta));
  if (adaylar.length === 0) { alert("Bu hafta için çalışma metni yok."); return; }

  let enIyi = null, enSkor = 0;
  adaylar.forEach((k) => {
    let skor = 0;
    // slug-token esas sinyal (Türkçe başlık çeviri farkından ötürü güvenilmez)
    k.slug.split("-").forEach((tok) => { if (tok.length >= 3 && m.includes(tok)) skor++; });
    // yazar kelimeleri ek sinyal (özel isimler metinde geçebilir)
    (k.yazar || "").toLocaleLowerCase("tr").split(/\s+/).forEach((w) => { if (w.length >= 3 && m.includes(w)) skor++; });
    if (skor > enSkor) { enSkor = skor; enIyi = k; }
  });

  if (enIyi && enSkor > 0) kaynakDrawerYukle(enIyi);   // doğrudan doğru makaleyi yan-sayfada aç
  else kaynakSecimDraweri();                            // eşleşme yok → yan-sayfada listeden seçtir
}

// ---------- orta kolon: geniş çalışma görünümü (yazma görevleri) ----------
/** Aktif yaz görevi için #hafta-paneli'ni odaklı, ferah bir çalışma kartıyla değiştirir.
 *  taslak: yeniden çizimde (ör. anahtar değişti) yazılmış metin korunsun. Sitede (Faz 19, ADR-0022) "Kaydet ve
 *  işaretle" herkese, "değerlendirt" yalnız tarayıcıda anahtar varsa; kayıtlı cevap sunucudan yüklenir. */
function calismaGorunumuAc(taslak) {
  const gv = durum.aktifGorev;
  if (!gv) return;
  const panel = document.getElementById("hafta-paneli");
  panel.innerHTML = "";

  const geri = el("button", "btn-ikincil calisma-geri", "← Görevlere dön");
  geri.type = "button";
  geri.addEventListener("click", () => haftaCiz());
  panel.appendChild(geri);

  const kart = el("div", "calisma-kart");
  kart.appendChild(el("div", "calisma-ust mono", `HAFTA ${sohbetHaftasi()} · GÜN ${gv.gun}`));

  const bas = el("div", "calisma-baslik");
  bas.append(el("span", "tip-rozet tip-yaz", "✍️"), el("span", "calisma-etiket", "Görev"));
  const cip = madeCipUret(gv.metin);
  if (cip) bas.appendChild(cip);
  kart.appendChild(bas);
  kart.appendChild(el("h3", "calisma-gorev", gv.metin)); // el() → textContent (XSS-güvenli)

  // NE YAZACAĞINI SÖYLE: ziyaretçi dersi zaten okuyup geldi; burada dersi yeniden basmak yerine yazmaya yönlendir.
  kart.appendChild(el("p", "calisma-yonerge", "Ne yazacaksın? Yukarıdaki görevin cevabını aşağıdaki kutuya kendi "
      + "cümlelerinle yaz. Görev bir liste istiyorsa her maddeyi ayrı satıra yaz. Kısa ve somut olması yeterli; "
      + "emin olamazsan dersi en alttan açıp yeniden bakabilirsin."));

  // ÖRNEK CEVAP (içerikte görevin altındaki "  > ..." satırları): kapalı gelir, istenirse açılır. Düz metin:
  // her satır ayrı öğe, textContent ile (asla innerHTML değil).
  const ornek = gorevOrnegi(gv);
  if (ornek) {
    const ornekKutu = el("details", "calisma-ornek");
    ornekKutu.appendChild(el("summary", null, "💡 Örnek bir cevap görmek istersen aç"));
    ornekKutu.appendChild(el("p", "calisma-ornek-not", "Örnek, hayali bir sipariş servisi üzerinden yazıldı. "
        + "Sen kendi projeni ya da bildiğin bir projeyi yaz; birebir kopyalama."));
    const satirlar = el("div", "calisma-ornek-satirlar");
    ornek.split("\n").forEach((satir) => satirlar.appendChild(el("div", "calisma-ornek-satir", satir)));
    ornekKutu.appendChild(satirlar);
    kart.appendChild(ornekKutu);
  }

  // Kullanıcıyı butonlara YÖNLENDİR: terim/görev anlaşılmadıysa ne yapacağını söyle.
  // Soruyu aç / örnek cevap sunucu AI'ı ister (/api/aciklama, /api/ornek): sitede kapalı, düğmeler de yok.
  if (durum.sunucuAi) calismaAraclariEkle(kart);

  const ta = el("textarea", "calisma-girdi");
  ta.id = "calisma-girdi";
  ta.placeholder = "Cevabını buraya yaz…";
  ta.rows = 9;
  ta.maxLength = 20000; // sunucudaki üst sınır (GirdiSiniri) ile aynı
  if (taslak) ta.value = taslak;
  ta.addEventListener("input", () => {
    ta.style.height = "auto";
    ta.style.height = Math.max(220, ta.scrollHeight) + "px";
  });
  kart.appendChild(ta);

  const sonuc = el("div", "calisma-sonuc");
  if (durum.site) {
    const dugmeler = el("div", "calisma-dugmeler");
    const kaydetBtn = el("button", "btn calisma-kaydet", "Kaydet ve işaretle");
    kaydetBtn.type = "button";
    kaydetBtn.addEventListener("click", () => calismaKaydet(ta, kaydetBtn, sonuc));
    dugmeler.appendChild(kaydetBtn);
    if (anahtarOku()) {
      const degBtn = el("button", "btn-ikincil calisma-degerlendir", "Cevabımı AI öğretmene değerlendirt");
      degBtn.type = "button";
      degBtn.addEventListener("click", () => calismaDegerlendir(ta, degBtn, sonuc));
      dugmeler.appendChild(degBtn);
    }
    kart.appendChild(dugmeler);
    if (!anahtarOku()) {
      kart.appendChild(el("p", "ipucu calisma-anahtar-ipucu", "Cevabın sunucuda, bu tarayıcının ilerleme koduna bağlı olarak saklanır. "
          + "AI öğretmenin değerlendirmesini istersen sohbet panelinden kendi OpenRouter anahtarını ekle."));
    }
    kart.appendChild(sonuc);
  } else {
    const gonderBtn = el("button", "btn calisma-gonder", "Cevabımı AI öğretmene değerlendirt");
    gonderBtn.type = "button";
    gonderBtn.addEventListener("click", () => calismaDegerlendir(ta, gonderBtn, sonuc));
    kart.append(gonderBtn, sonuc);
  }

  // DERS: yalnız hatırlatma için, kapalı ve en altta (yazma alanını aşağı itmesin); istenirse açılır.
  if (gv.g && gv.g.dersHtml) {
    const bag = el("details", "calisma-baglam");
    bag.appendChild(el("summary", null, "📖 Bu günün dersini yeniden görmek istersen aç"));
    const ic = el("div", "calisma-baglam-ic");
    ic.innerHTML = gv.g.dersHtml; // güvenilir backend HTML'i
    disBaglantilariAyarla(ic);
    etkilesimliIcerikKur(ic); // ADR-0024
    ic.addEventListener("click", kaynakBaglantisiTikla);
    bag.appendChild(ic);
    kart.appendChild(bag);
  }

  panel.appendChild(kart);
  window.scrollTo({ top: 0, behavior: "smooth" });
  ta.focus();
  gorevBariGuncelle(); // bar artık "yazma alanı AÇIK" durumunu bilsin (→ "yazıyorsun")
  if (durum.site) kayitliCevapYukle(gv, ta, sonuc);
}

/** Aktif görevin içerikte yazılmış örnek cevabı (yoksa ""). Gün nesnesinden okunur; görev indeksi değişmez. */
function gorevOrnegi(gv) {
  const kayit = gv && gv.g && gv.g.gorevler ? gv.g.gorevler.find((t) => t.index === gv.index) : null;
  return kayit && typeof kayit.ornek === "string" ? kayit.ornek : "";
}

/** Yerel mod (sunucu AI'ı): "Soruyu aç" ve "Örnek cevap göster" araçları. */
function calismaAraclariEkle(kart) {
  const ipucu = el("p", "calisma-arac-ipucu");
  ipucu.append(
    el("span", null, "Görevi ya da bir terimi (ör. spec, harness, doğrulama) anlamadın mı? "),
    el("strong", null, "🔍 Soruyu aç"),
    el("span", null, "'a bas: AI görevi sade Türkçeyle açıklar. Bu göreve nasıl bir cevap yazılacağını görmek istersen "),
    el("strong", null, "💡 Örnek cevap göster"),
    el("span", null, "'e bas (AI hazır bir taslak yazar; sen kendi cümlelerinle yeniden yaz)."),
  );

  const arac = el("div", "calisma-arac");
  const acBtn = el("button", "btn-ikincil", "🔍 Soruyu aç");
  acBtn.type = "button";
  const acKutu = el("div", "calisma-ornek");
  acKutu.hidden = true;
  acBtn.addEventListener("click", () => soruyuAc(acKutu, acBtn));
  const ornekBtn = el("button", "btn-ikincil", "💡 Örnek cevap göster");
  ornekBtn.type = "button";
  const ornekKutu = el("div", "calisma-ornek");
  ornekKutu.hidden = true;
  ornekBtn.addEventListener("click", () => calismaOrnek(ornekKutu, ornekBtn));
  arac.append(acBtn, ornekBtn);
  kart.append(ipucu, arac, acKutu, ornekKutu);
}

/** Görevin sunucu yolu (hafta/gün/görev). */
function gorevCevapYolu(gv) {
  return `/api/gorev/cevap/${sohbetHaftasi()}/${gv.gun}/${gv.index}`;
}

/** Sitede kayıtlı cevabı (ve varsa değerlendirmesini) yükler. Bu arada başka göreve geçildiyse ya da kullanıcı
 *  yazmaya başladıysa yazılanı ezmez. */
async function kayitliCevapYukle(gv, ta, sonuc) {
  try {
    const c = await api(gorevCevapYolu(gv));
    if (durum.aktifGorev !== gv || !ta.isConnected || !c.kayitli) return;
    if (!ta.value) {
      ta.value = c.icerik; // textarea değeri: metin, HTML değil
      ta.dispatchEvent(new Event("input"));
    }
    sonuc.innerHTML = "";
    sonuc.appendChild(el("p", "qmeta mono", "Kayıtlı cevabın yüklendi."));
    if (c.degerlendirme) sonuc.appendChild(aiDegerlendirmeKarti(c.degerlendirme));
  } catch (h) {
    if (ta.isConnected) sonuc.appendChild(el("p", "ipucu", "Kayıtlı cevap yüklenemedi: " + h.message));
  }
}

/** Değerlendirme kartı + AI notu (sitede; Faz 19). */
function aiDegerlendirmeKarti(d) {
  const kart = degerlendirmeKart(d);
  kart.appendChild(el("p", "ai-degerlendirme-notu", "Bu bir AI değerlendirmesidir, yanılabilir."));
  return kart;
}

/** Sunucu görevi tamamladıysa bellekteki modeli de günceller (gorevTamamla'nın POST'suz eşi). */
async function gorevYereldeTamamlandi(hafta, gun, gorevIndex) {
  // hafta İSTEK anındaki haftadır: yanıt gelene dek başka haftaya geçildiyse yanlış haftanın görevi işaretlenmesin
  const kayit = gorevKaydiBul(hafta, gun, gorevIndex);
  if (kayit && !kayit.tamamlandi) {
    kayit.tamamlandi = true;
    analitikOlay("gorev_tamamlandi", { hafta, gun });
  }
  await ozetYenile();
}

/** Sitede "Kaydet ve işaretle": cevap sunucuda saklanır, görev tamamlanır (AI yok, anahtar gitmez). */
async function calismaKaydet(ta, btn, sonuc) {
  const metin = ta.value.trim();
  if (!metin) { alert("Önce cevabını yaz."); return; }
  const gv = durum.aktifGorev;
  if (!gv) return;
  const hafta = sohbetHaftasi();
  btn.disabled = true;
  try {
    const yanit = await api("/api/gorev/cevap", {
      method: "POST", headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ hafta, gun: gv.gun, gorevIndex: gv.index, icerik: metin }),
    });
    if (yanit.tamamlandi) await gorevYereldeTamamlandi(hafta, gv.gun, gv.index);
    if (!sonuc.isConnected) return;
    sonuc.innerHTML = "";
    sonuc.appendChild(el("div", "calisma-tamam-not", "✓ Cevabın kaydedildi, görev tamamlandı olarak işaretlendi."));
    gorevBariGuncelle();
  } catch (h) {
    if (sonuc.isConnected) {
      sonuc.innerHTML = "";
      sonuc.appendChild(el("p", "quiz-sonuc kaldi", "Kaydedilemedi: " + h.message));
    }
  } finally {
    btn.disabled = false;
  }
}

/** "N madde"/"N iş" ipucu çipi (textarea'yı DOLDURMAZ — yalnız bilgi amaçlı). */
function madeCipUret(metin) {
  const m = (metin || "").toLocaleLowerCase("tr");
  let e = m.match(/(\d+)\s*madde/);
  if (e) return el("span", "calisma-cip", `${e[1]} madde bekleniyor`);
  e = m.match(/(\d+)\s*(iş|şey)/);
  if (e) return el("span", "calisma-cip", `${e[1]} ${e[2]} bekleniyor`);
  return null;
}

/** Örneği çalışma kartının içinde gösterir (mevcut /api/sohbet; yeni endpoint yok). */
/** "Soruyu aç": AYRI uç (/api/aciklama) — görevi sade Türkçeyle açar, terim tanımlar; cevap/örnek vermez. */
async function soruyuAc(kutu, btn) {
  const gv = durum.aktifGorev;
  if (!gv) return;
  btn.disabled = true;
  kutu.hidden = false;
  kutu.innerHTML = "";
  kutu.appendChild(el("p", "qmeta mono", "soru açılıyor…"));
  try {
    const yanit = await api("/api/aciklama", {
      method: "POST", headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ hafta: sohbetHaftasi(), gun: gv.gun, gorevMetni: gv.metin }),
    });
    kutu.innerHTML = "";
    kutu.appendChild(el("div", "calisma-ornek-baslik mono", "🔍 Soru açıklaması"));
    kutu.appendChild(el("p", "calisma-ornek-metin", yanit.aciklama)); // textContent
  } catch (h) {
    kutu.innerHTML = "";
    kutu.appendChild(el("p", "ipucu", "Açıklama alınamadı: " + h.message));
  } finally {
    btn.disabled = false;
  }
}

async function calismaOrnek(kutu, btn) {
  const gv = durum.aktifGorev;
  if (!gv) return;
  btn.disabled = true;
  kutu.hidden = false;
  kutu.innerHTML = "";
  kutu.appendChild(el("p", "qmeta mono", "örnek taslak hazırlanıyor…"));
  try {
    // AYRI uç: Sokratik sohbet değil — reddetmez, doğrudan örnek verir (prompts/ornek.st).
    const yanit = await api("/api/ornek", {
      method: "POST", headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ hafta: sohbetHaftasi(), gun: gv.gun, gorevMetni: gv.metin }),
    });
    kutu.innerHTML = "";
    kutu.appendChild(el("div", "calisma-ornek-baslik mono", "💡 Bu göreve örnek cevap (kendi cümlelerinle yeniden yaz)"));
    kutu.appendChild(el("p", "calisma-ornek-metin", yanit.ornek)); // textContent; prompt "💡 Örnek" çerçevesi koyar
  } catch (h) {
    kutu.innerHTML = "";
    kutu.appendChild(el("p", "ipucu", "Örnek alınamadı: " + h.message));
  } finally {
    btn.disabled = false;
  }
}

/** Çalışma kartındaki cevabı GÖREV bağlamıyla değerlendirir; sonucu kartın içinde gösterir. */
async function calismaDegerlendir(ta, btn, sonuc) {
  const metin = ta.value.trim();
  if (!metin) { alert("Önce cevabını yaz."); return; }
  const gv = durum.aktifGorev;
  btn.disabled = true;
  sonuc.innerHTML = "";
  sonuc.appendChild(el("p", "qmeta mono", "değerlendiriliyor…"));
  if (durum.site) { await siteCalismaDegerlendir(metin, gv, btn, sonuc); return; }
  try {
    const yanit = await api("/api/degerlendir", {
      method: "POST", headers: { "Content-Type": "application/json" },
      // YANLIŞ haftaya gitmesin: çalışma bağlamı sohbetHafta'ya ait (kilitli önizleme aktifHafta'yı kaydırsa bile).
      body: JSON.stringify({ hafta: sohbetHaftasi(), gun: gv.gun, tur: "OZET", icerik: metin, gorevMetni: gv.metin }),
    });
    sonuc.innerHTML = "";
    const kart = degerlendirmeKart(yanit.degerlendirme);
    sonuc.appendChild(kart);
    // görevi OTOMATİK tamamla (kullanıcı elle işaretlemesin; DOM-bağımsız — bar/görev-satırı fark etmez).
    const kayit = gv && gv.g ? gv.g.gorevler.find((t) => t.index === gv.index) : null;
    const oncedenBitti = kayit ? kayit.tamamlandi : false;
    if (gv && !oncedenBitti && await gorevTamamla(gv.gun, gv.index)) {
      sonuc.appendChild(el("div", "calisma-tamam-not", "✓ Görev tamamlandı olarak işaretlendi."));
      gorevBariGuncelle(); // değerlendirme sonrası bar sıradaki göreve ilerlesin
    }
    const sor = el("button", "btn-ikincil calisma-sohbet-link", "Bu konuyu sohbette sor");
    sor.type = "button";
    sor.addEventListener("click", () => { haftaCiz(); aktifGorevKartiCiz(); panelFokusla(); });
    kart.appendChild(sor);
  } catch (h) {
    sonuc.innerHTML = "";
    sonuc.appendChild(el("p", "quiz-sonuc kaldi", "Değerlendirilemedi: " + h.message));
  } finally {
    btn.disabled = false;
  }
}

/**
 * Sitede değerlendirme (Faz 19, ADR-0022): ziyaretçinin kendi anahtarıyla; görev metnini sunucu müfredattan alır.
 * Anahtar hatası sohbetteki gibi: 401 ya da ANAHTAR_GEREKLI/BICIMI → anahtar (hâlâ aynıysa) silinir, kart açılır.
 */
async function siteCalismaDegerlendir(metin, gv, btn, sonuc) {
  const anahtar = anahtarOku();
  if (!anahtar || !gv) {
    btn.disabled = false;
    sonuc.innerHTML = "";
    if (!anahtar) sonuc.appendChild(el("p", "ipucu", "AI değerlendirmesi için önce sohbet panelinden kendi OpenRouter anahtarını ekle."));
    return;
  }
  const hafta = sohbetHaftasi();
  // Değerlendirme sürerken "Kaydet ve işaretle" de kilitli: yarışan kayıt sunucuda zaten ezilmez (koşullu yazım),
  // ama kullanıcı iki işlemi birden başlatıp hangisinin kaldığını şaşırmasın.
  const kaydetBtn = btn.parentElement ? btn.parentElement.querySelector(".calisma-kaydet") : null;
  if (kaydetBtn) kaydetBtn.disabled = true;
  try {
    const yanit = await api("/api/gorev/cevap/degerlendir", {
      method: "POST", headers: anahtarliBasliklar({ "Content-Type": "application/json" }, anahtar),
      body: JSON.stringify({ hafta, gun: gv.gun, gorevIndex: gv.index, icerik: metin }),
    });
    if (yanit.tamamlandi) await gorevYereldeTamamlandi(hafta, gv.gun, gv.index);
    if (!sonuc.isConnected) return;
    sonuc.innerHTML = "";
    sonuc.appendChild(aiDegerlendirmeKarti(yanit.degerlendirme));
    if (yanit.tamamlandi) sonuc.appendChild(el("div", "calisma-tamam-not", "✓ Cevabın kaydedildi, görev tamamlandı olarak işaretlendi."));
    gorevBariGuncelle();
  } catch (h) {
    const anahtarHatasi = h.status === 401 || (h.status === 400 && ANAHTAR_400_NEDENLERI.includes(h.neden));
    if (sonuc.isConnected) {
      sonuc.innerHTML = "";
      sonuc.appendChild(el("p", "quiz-sonuc kaldi", "Değerlendirilemedi: " + h.message
          // yalnız 401'de cevap önceden kaydedilmiştir; ANAHTAR_GEREKLI/BICIMI'de sunucu hiçbir şey yazmaz
          + (h.status === 401 ? " Cevabın kaydedildi; yeni bir anahtar ekleyip yeniden deneyebilirsin." : "")));
    }
    if (anahtarHatasi) {
      if (anahtarOku() === anahtar) { // compare-and-clear: bu arada yeni anahtar eklendiyse onu silme
        anahtarSil();
        anahtarDegisti(h.status === 401 ? h.message + " Yeni bir anahtar oluşturup buraya ekle." : h.message);
      }
    }
  } finally {
    btn.disabled = false;
    if (kaydetBtn) kaydetBtn.disabled = false;
  }
}

// ---------- aktif görev bağlam kartı (mesaj listesi dışında; mod değişiminde kaybolmaz) ----------
function aktifGorevBariAl() {
  let bar = document.getElementById("aktif-gorev");
  if (!bar) {
    bar = el("div", "aktif-gorev");
    bar.id = "aktif-gorev";
    bar.hidden = true;
    const mesajlar = chatMesajlar();
    mesajlar.parentNode.insertBefore(bar, mesajlar);
  }
  return bar;
}

function aktifGorevKartiCiz() {
  const gv = durum.aktifGorev;
  if (!gv) return;
  const bar = aktifGorevBariAl();
  bar.innerHTML = "";
  bar.hidden = false;
  const meta = GOREV_TIPLERI[gv.tip];

  bar.append(el("span", "tip-rozet " + meta.sinif, meta.ikon),
      el("span", "aktif-gorev-etiket", "Görev"),
      el("span", "aktif-gorev-metin", gv.metin)); // el() → textContent

  const arac = el("div", "aktif-gorev-arac");
  if (gv.tip === "yaz" && durum.sunucuAi) { // /api/ornek sunucu AI'ı ister (sitede kapalı)
    const ornek = el("button", "aktif-gorev-ornek", "💡 Örnek iste");
    ornek.type = "button";
    ornek.addEventListener("click", ornekIste);
    arac.appendChild(ornek);
  }
  if (gv.kutu && !gv.kutu.checked) {
    const tamam = el("button", "aktif-gorev-tamam", "✓ Tamamladım");
    tamam.type = "button";
    tamam.addEventListener("click", async () => {
      tamam.disabled = true; // çift-tık koruması: gereksiz ikinci POST atılmasın (#r6; uç artık idempotent)
      if (!(await gorevDurumuGonder(gv.gun, gv.index, true, gv.satir, gv.kutu, gv.stat, gv.g))) { tamam.disabled = false; return; }
      tamam.textContent = "✓ Tamamlandı";
      haftaCiz(); // görev listesini tazele — sıradaki açılsın
    });
    arac.appendChild(tamam);
  }
  const kapat = el("button", "aktif-gorev-kapat", "✕");
  kapat.type = "button";
  kapat.title = "Görev bağlamını kapat";
  kapat.addEventListener("click", aktifGorevTemizle);
  arac.appendChild(kapat);
  bar.appendChild(arac);
}

function aktifGorevTemizle() {
  durum.aktifGorev = null;
  const bar = document.getElementById("aktif-gorev");
  if (bar) { bar.hidden = true; bar.innerHTML = ""; }
}

function panelFokusla() {
  chatGirdi().focus();
  const aside = document.querySelector(".chat-aside");
  if (aside) aside.scrollIntoView({ behavior: "smooth", block: "start" });
}

/** Görev için örnek taslak — AYRI uç (/api/ornek); Sokratik sohbet reddetmesin. */
async function ornekIste() {
  const gv = durum.aktifGorev;
  if (!gv) return;
  const bekleyen = mesajEkle("asistan bekliyor", "örnek taslak hazırlanıyor…");
  try {
    const yanit = await api("/api/ornek", {
      method: "POST", headers: { "Content-Type": "application/json" },
      // görev barı AI çalışma haftasına ait → sohbetHafta (kilitli önizlemede aktifHafta kayar)
      body: JSON.stringify({ hafta: sohbetHaftasi(), gun: gv.gun, gorevMetni: gv.metin }),
    });
    bekleyen.remove();
    mesajEkle("asistan", yanit.ornek);
  } catch (h) {
    bekleyen.textContent = "Örnek alınamadı: " + h.message;
  }
}

// ---------- quiz (statik + AI üretimi aynı arayüz; her kutu kendi durumunu taşır) ----------
function quizCiz(d, tur = "STATIK", kilitli = false, haftaKilitli = false) {
  const quiz = el("div", "quiz");
  quiz.append(el("h3", null, tur === "STATIK" ? "Haftalık Quiz" : "AI'ın Ürettiği Quiz"));
  if (kilitli) {
    quiz.appendChild(el("p", "quiz-kilit", haftaKilitli
        ? "🔒 Bu hafta henüz açık değil. Quiz'i önceki haftayı bitirince çözebilirsin; içeriği şimdiden inceleyebilirsin."
        : "🔒 Önce bu haftanın TÜM günlerini bitir; quiz ondan sonra açılır."));
    return quiz;
  }
  const meta = el("p", "qmeta mono",
      d.quiz.length + " soru · geçme eşiği %60" + (d.sonQuizPuan != null ? ` · son puan: %${d.sonQuizPuan}` : ""));
  quiz.appendChild(meta);

  const yerel = { secimler: {}, bitti: false };

  d.quiz.forEach((soru, si) => {
    const q = el("div", "q");
    q.appendChild(el("div", "qt", `S${si + 1}. ${soru.soru}`));
    soru.secenekler.forEach((secenek, oi) => {
      const opt = dugme("opt", secenek);
      opt.setAttribute("aria-pressed", "false");
      opt.addEventListener("click", () => {
        if (yerel.bitti) return;
        yerel.secimler[si] = oi;
        q.querySelectorAll(".opt").forEach((o, i) => {
          o.classList.toggle("secili", i === oi);
          o.setAttribute("aria-pressed", i === oi ? "true" : "false");
        });
      });
      q.appendChild(opt);
    });
    q.appendChild(el("div", "aciklama", "Açıklama: " + soru.aciklama));
    quiz.appendChild(q);
  });

  const btn = el("button", "btn", "Quiz'i Bitir");
  btn.addEventListener("click", () => quizBitir(d, quiz, btn, yerel, tur));
  quiz.appendChild(btn);
  return quiz;
}

async function quizBitir(d, quizEl, btn, yerel, tur) {
  if (yerel.bitti) return;
  const cevaplanan = Object.keys(yerel.secimler).length;
  if (cevaplanan < d.quiz.length) {
    alert(`${d.quiz.length - cevaplanan} soru cevapsız.`);
    return;
  }
  yerel.bitti = true;
  quizEl.classList.add("bitti");
  btn.disabled = true;

  let dogru = 0;
  quizEl.querySelectorAll(".q").forEach((q, si) => {
    const secim = yerel.secimler[si];
    const hedef = d.quiz[si].dogruIndex;
    if (secim === hedef) dogru++;
    q.querySelectorAll(".opt").forEach((o, oi) => {
      // renk tek başına yetmez (Faz 17.2): sonuç ekran okuyucuya metinle de söylenir
      if (oi === hedef) { o.classList.add("dogru"); o.append(gizliMetin(" (doğru cevap)")); }
      else if (oi === secim) { o.classList.add("yanlis"); o.append(gizliMetin(" (senin cevabın, yanlış)")); }
    });
  });

  const puan = Math.round((100 * dogru) / d.quiz.length);
  const sonuc = el("div", "quiz-sonuc " + (puan >= 60 ? "gecti" : "kaldi"),
      `Puan: %${puan}. ${puan >= 60 ? "Geçtin! Bu hafta tamamlandı, sonraki hafta açıldı." : "Geçme eşiği %60. Dersleri tekrar edip yeniden dene."}`);
  quizEl.appendChild(sonuc);

  try {
    await api("/api/quiz/statik-sonuc", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ hafta: d.no, puan, tur,
        detay: JSON.stringify({ dogru, toplam: d.quiz.length, secimler: yerel.secimler }) }),
    });
    await ozetYenile();
  } catch (h) {
    sonuc.textContent += " (kayıt hatası: " + h.message + ")";
  }
}

// ---------- akış ----------
async function ozetYenile() {
  durum.ozetler = await api("/api/program");
  haritaCiz();
}

let haftaSecNesli = 0; // inceleme bulgusu: hızlı hafta değiştirmede geç dönen yanıt eskiyi basmasın

async function haftaSec(no) {
  const nesil = ++haftaSecNesli;
  durum.gorunum = "program";    // bir haftaya tıklamak atölye görünümünden program görünümüne döner
  const acik = haftaAcikMi(no); // kilitli hafta = yalnız GÖRÜNTÜLEME; AI çalışma bağlamı DEĞİŞMEZ
  durum.aktifHafta = no;        // görüntülenen hafta (içerik)
  durum.aktifGun = null;
  durum.acikGun = null;         // yeni hafta: tüm günler kapalı başlar (accordion)
  if (acik) { // yalnız gerçek çalışma haftası değişiminde working-state temizle
    aktifGorevTemizle();
    durum.okunanGorev = null;
    durum.gorevBekleyen = null; // bekleyen öğretmen-kapısı önceki haftaya aitti — taşıma
  }
  const detay = await api("/api/hafta/" + no);
  if (nesil !== haftaSecNesli) return; // bu arada başka haftaya geçildi — bayat yanıtı at
  // Faz 24 inceleme bulgusu: yanıt beklenirken Ana sayfa/Atölye/Kütüphane açıldıysa hafta o görünümün üstüne basılmaz
  if (durum.gorunum !== "program") return;
  durum.detay = detay;
  haritaCiz();
  haftaCiz(); // haftaCiz açık haftada sohbet* bağlamını senkronlar
  analitikSayfa("Hafta " + no + " — " + detay.baslik, "/hafta/" + no); // sanal sayfa (ADR-0019)
  chatDurumYaz();
  if (acik && durum.sohbetAcik) await sohbetGecmisiYukle(nesil); // kilitli önizlemede sohbet YENİDEN yüklenmez
}

// ---------- orta panel: Mimarın Kütüphanesi görünümü (Faz 16) ----------
/** Sunucunun kurduğu kütüphanede bölüm var mı (açılışta GET /api/kutuphane; menü satırı ve arama türü buna bakar). */
function kutuphaneVar() {
  return !!(durum.kutuphane && Array.isArray(durum.kutuphane.bolumler) && durum.kutuphane.bolumler.length > 0);
}

/** Katalog başlığı (content/kutuphane.md frontmatter'ı); kütüphane yüklenmediyse varsayılan ad. */
function kutuphaneBasligi() {
  return (durum.kutuphane && durum.kutuphane.baslik) || "Mimarın Kütüphanesi";
}

/** Metin sunucunun kütüphanesinde mi (bölüm üyesi slug'ları; kaynak listesindeki alana değil sunucuya güvenilir). */
function kutuphaneUyesi(slug) {
  return kutuphaneVar() && durum.kutuphane.bolumler.some((b) => (b.kaynaklar || []).some((k) => k.slug === slug));
}

/** Sol menü "🏛 Mimarın Kütüphanesi" satırı → orta paneli kütüphane görünümüne çevirir (GET /api/kutuphane, cache). */
async function kutuphaneAc() {
  durum.gorunum = "kutuphane";
  analitikSayfa(kutuphaneBasligi(), "/kutuphane");
  haritaCiz(); // sol menü aktif durumu: kütüphane satırı active, hafta active kalkar
  const panel = document.getElementById("hafta-paneli");
  panel.innerHTML = "";
  panel.appendChild(el("p", "qmeta mono", "kütüphane yükleniyor…"));
  try {
    if (!durum.kutuphane) durum.kutuphane = await api("/api/kutuphane");
    if (durum.gorunum !== "kutuphane") return; // bu arada başka görünüme geçilmiş: bayat çizim yapma
    kutuphaneCiz(durum.kutuphane);
  } catch (h) {
    if (durum.gorunum !== "kutuphane") return; // başka görünüme geçilmiş: onun panelini silme
    panel.innerHTML = "";
    panel.appendChild(el("p", "quiz-sonuc kaldi", "Kütüphane yüklenemedi: " + h.message));
  }
}

/** Kütüphane görünümü: katalog sırasıyla gruplar, her grupta üye metinler (düğme → okuma paneli). Yalnız el()/textContent. */
function kutuphaneCiz(kut) {
  const panel = document.getElementById("hafta-paneli");
  panel.innerHTML = "";
  const bas = el("div", "week-head");
  bas.append(el("span", "tag", "🏛 Kütüphane"), el("h2", null, kut.baslik || kutuphaneBasligi()));
  panel.appendChild(bas);
  if (kut.aciklama) panel.appendChild(el("p", "week-goal", kut.aciklama));
  const bolumler = Array.isArray(kut.bolumler) ? kut.bolumler : [];
  if (bolumler.length === 0) {
    panel.appendChild(el("p", "ipucu", "Kütüphanede henüz metin yok."));
    return;
  }
  bolumler.forEach((b) => {
    const bolum = el("section", "kutuphane-bolum");
    bolum.dataset.kod = b.kod;
    bolum.appendChild(el("h3", "kutuphane-grup-ad", b.ad));
    if (b.aciklama) bolum.appendChild(el("p", "kutuphane-grup-aciklama", b.aciklama));
    const liste = el("div", "kutuphane-liste");
    (b.kaynaklar || []).forEach((k) => {
      const satir = dugme("kaynak-satir kutuphane-uye");
      const haftalar = (k.etiketler || []).map((n) => "H" + n).join(", ");
      satir.append(el("span", "kaynak-ad", k.baslik), el("span", "kaynak-meta mono", haftalar));
      satir.addEventListener("click", () => { durum.okunanGorev = null; kaynakDrawerYukle(k); }); // göreve bağlı değil
      liste.appendChild(satir);
    });
    bolum.appendChild(liste);
    panel.appendChild(bolum);
  });
}

// ---------- orta panel: Yazılım Temelleri (Faz 25.6, ADR-0026 eki) ----------
// Mülakat görünümünün deseni: sol menüde bölümler (program menüsünden ayrı #temeller-menu), orta panelde konu akordeonu.
// Veri: açılışta durum.temelAlanlar = GET /api/temeller; konu, kartı açılınca GET /api/temeller/<alan>/<konu>.
// Şıkka tıklayınca doğru şık, açıklama ve şık notları açılır. Seçim durum.temelSonuclar'da (soru → seçilen şık) tutulur
// ve bölüm yeniden açılınca sorular aynı durumla çizilir (sayaç ile soru durumu hep aynı kaynaktan). Faz 25.7: seçim
// sunucuya da yazılır (POST /api/temeller/cevap, "yeniden çöz" DELETE; kimlik sunucuda çerezden), açılışta
// GET /api/temeller/cevaplar ile geri gelir. Ekran önce yerelde güncellenir; yazma düşerse ekran bozulmaz.
// "AI ile açıkla" POST /api/temeller/acikla (sitede yalnız ziyaretçi anahtarıyla); AI metni YALNIZ textContent ile basılır.
// innerHTML'e YALNIZ sunucunun çizdiği güvenli HTML (dersHtml, soruHtml, siklarHtml, aciklamaHtml, notlarHtml: ham HTML
// kaçışlı, ```svg süzülü) girer; başlık, açıklama, slug hep textContent (el()).
let temelNesli = 0; // yarış koruması: hızlı bölüm değişiminde bayat yanıt ekranı ezmesin
const TEMEL_HARFLER = "ABCD";

function temellerVar() {
  return Array.isArray(durum.temelAlanlar) && durum.temelAlanlar.length > 0;
}

/** Kayıtlı cevaplar (Faz 25.7): yalnız tam sayı ve geçerli aralıktaki değerler alınır; hata olursa boş başlanır. */
async function temelCevaplariYukle() {
  const ham = await api("/api/temeller/cevaplar").catch(() => null);
  const sonuc = {};
  if (ham && typeof ham === "object" && !Array.isArray(ham)) {
    Object.keys(ham).forEach((id) => {
      const i = ham[id];
      if (Number.isInteger(i) && i >= 0 && i < TEMEL_HARFLER.length) sonuc[id] = i;
    });
  }
  return sonuc;
}

// Aynı sorunun yazmaları sırayla gider: "cevapla → yeniden çöz → yeniden cevapla" hızlı yapılsa da sunucuya aynı
// sırayla ulaşır (son durum ekranla aynı kalır). Bu yüzden istemci zaman aşımıyla İPTAL ETMEZ: iptal edilen bir yazma
// sunucuda sürerken sıradaki gönderilirse sıra bozulurdu (yanıt gelene ya da tarayıcı bağlantıyı düşürene kadar
// beklenir). Yazma düşerse (ağ, 429) kartta kısa bir not görünür (konsola yazım yok: SiteOnYuzIcerikTest).
const TEMEL_YAZMA_BEKLEME = 2147483647; // setTimeout üst sınırı (~24 gün): pratikte iptal yok
const temelYazmaZinciri = new Map();
let temelYazmaKapali = false; // Sıfırla başladı: yeni yazma başlamaz (silinen satırı geri yaratmasın)
function temelYaz(soruId, istek, hatada) {
  if (temelYazmaKapali) return;
  const onceki = temelYazmaZinciri.get(soruId) || Promise.resolve();
  const sonraki = onceki.then(istek).catch(() => { if (hatada) hatada(); });
  temelYazmaZinciri.set(soruId, sonraki);
  sonraki.then(() => { if (temelYazmaZinciri.get(soruId) === sonraki) temelYazmaZinciri.delete(soruId); });
}
function temelCevapKaydet(soruId, secilenIndex, hatada) {
  temelYaz(soruId, () => api("/api/temeller/cevap", {
    method: "POST", headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ soruId, secilenIndex }),
  }, TEMEL_YAZMA_BEKLEME), hatada);
}
function temelCevapSil(soruId) {
  temelYaz(soruId, () => api("/api/temeller/cevap/" + encodeURIComponent(soruId), { method: "DELETE" },
    TEMEL_YAZMA_BEKLEME));
}

// ---------- sol: Yazılım Temelleri bölümleri ----------
function temellerHaritaCiz() {
  const menu = document.getElementById("temeller-menu");
  const kok = document.getElementById("temeller-haritasi");
  if (!menu || !kok) return;
  menu.hidden = !temellerVar();
  if (!temellerVar()) return;
  const baslik = menu.querySelector(":scope > summary");
  if (baslik) baslik.textContent = `Yazılım Temelleri (${durum.temelAlanlar.length} bölüm)`;
  // Geniş ekranda bir temeller bölümü açıkken menü de açık: etkin satır görünsün (tercih olarak kaydedilmez). Dar
  // ekranda menü içeriğin ÜSTÜNDE durur; kendiliğinden açılırsa içeriği aşağı iterdi
  if (durum.gorunum === "temeller" && genisEkranMi()) menu.open = true;
  // Menü baştan çizilir: odak bir satırdaysa yeni çizimde AYNI satıra geri konur (app.js haritaCiz ile aynı kural)
  const odak = document.activeElement;
  const odakAnahtari = odak && kok.contains(odak) && odak.dataset ? odak.dataset.anahtar : null;
  kok.innerHTML = "";
  durum.temelAlanlar.forEach((alan, i) => {
    const aktif = durum.gorunum === "temeller" && durum.temelAktifAlan === alan.slug;
    const satir = dugme("layer temel-alan" + (aktif ? " active" : ""));
    satir.dataset.anahtar = "temel-" + alan.slug;
    if (aktif) satir.setAttribute("aria-current", "true");
    satir.append(el("span", "no mono", String(i + 1).padStart(2, "0")), el("span", "nm", alan.baslik),
        el("span", "pct mono", alan.konular.length + " konu"));
    satir.title = alan.aciklama || alan.baslik;
    satir.addEventListener("click", () => temelAlanSec(alan.slug));
    kok.appendChild(satir);
  });
  if (odakAnahtari) {
    const yeni = [...kok.querySelectorAll("[data-anahtar]")].find((e) => e.dataset.anahtar === odakAnahtari);
    if (yeni) yeni.focus();
  }
}

// ---------- orta: bölüm görünümü (konu akordeonu) ----------
/** Bölümü orta panelde açar; konuSlug verilirse o konunun kartı da açılır (arama ve derin bağ). */
async function temelAlanSec(alanSlug, konuSlug) {
  const nesil = ++temelNesli;
  const alan = (durum.temelAlanlar || []).find((a) => a.slug === alanSlug);
  durum.gorunum = "temeller";
  durum.temelAktifAlan = alan ? alan.slug : null;
  analitikSayfa(alan ? alan.baslik + " · Yazılım Temelleri" : "Yazılım Temelleri",
      alan ? "/temeller/" + alan.slug : "/temeller");
  haritaCiz(); // sol menü: bu bölüm active, hafta/kütüphane active kalkar (temellerHaritaCiz de çağrılır)
  const gb = document.getElementById("gorev-bar");
  if (gb) gb.hidden = true; // program görev barı bu görünümde bayat kalmasın

  const panel = document.getElementById("hafta-paneli");
  panel.innerHTML = "";
  if (!alan) {
    panel.appendChild(el("p", "ipucu", "Bölüm bulunamadı."));
    return;
  }
  const bas = el("div", "week-head");
  bas.append(el("span", "tag", "🧱 Yazılım Temelleri"), el("h2", null, alan.baslik));
  panel.appendChild(bas);
  if (alan.aciklama) panel.appendChild(el("p", "week-goal", alan.aciklama));
  const soruSayisi = alan.konular.reduce((t, k) => t + k.soruSayisi, 0);
  panel.appendChild(el("p", "ipucu", `${alan.konular.length} konu, ${soruSayisi} soru. Bir konuya tıkla: önce `
      + "anlatımı oku, sonra soruları çöz. Şıkka tıklayınca doğru cevap ve açıklaması açılır."));

  const liste = el("div", "temel-konular");
  const kartlar = alan.konular.map((k, i) => temelKonuCiz(alan, k, i, nesil));
  kartlar.forEach((k) => liste.appendChild(k));
  panel.appendChild(liste);
  panel.appendChild(temelGezinme(alan));

  const hedef = konuSlug ? kartlar.find((k) => k.dataset.konu === konuSlug) : null;
  if (hedef) {
    hedef.querySelector(":scope > .day-head").click();
  } else if (genisEkranMi()) {
    window.scrollTo({ top: 0, behavior: "smooth" });
  } else {
    // dar ekranda menü üstte: içeriğe in (yapışkan üst başlığın altında kalmasın)
    const ust = document.querySelector("header");
    const pay = (ust ? ust.getBoundingClientRect().height : 0) + 8;
    window.scrollTo({ top: Math.max(0, panel.getBoundingClientRect().top + window.scrollY - pay), behavior: "smooth" });
  }
}

/** Bölümler arası gezinme (önceki / sonraki bölüm); gerçek düğmeler. */
function temelGezinme(alan) {
  const nav = el("nav", "temel-gezinme");
  nav.setAttribute("aria-label", "Bölümler arası");
  const i = durum.temelAlanlar.indexOf(alan);
  const onceki = i > 0 ? durum.temelAlanlar[i - 1] : null;
  const sonraki = i >= 0 && i < durum.temelAlanlar.length - 1 ? durum.temelAlanlar[i + 1] : null;
  nav.appendChild(onceki ? temelGecisDugmesi("← " + onceki.baslik, onceki.slug) : el("span"));
  if (sonraki) nav.appendChild(temelGecisDugmesi(sonraki.baslik + " →", sonraki.slug));
  return nav;
}

function temelGecisDugmesi(metin, slug) {
  const b = dugme("karsilama-bag temel-gecis", metin);
  b.addEventListener("click", gecisteOdakKoru(() => temelAlanSec(slug)));
  return b;
}

/** Konu akordeon kartı (app.js gunCiz .day/.day-head/.day-body deseni). İçerik kart ilk açılınca yüklenir. */
function temelKonuCiz(alan, k, sira, nesil) {
  const kart = el("div", "day temel-konu");
  kart.dataset.konu = k.slug;
  const bas = dugme("day-head"); // klavyeyle açılır (Faz 17.2)
  bas.setAttribute("aria-expanded", "false");
  const stat = el("span", "dstat mono", k.soruSayisi + " soru");
  bas.append(el("span", "dno mono", k.kademe), el("span", "dtitle", `${sira + 1}. ${k.baslik}`), stat,
      el("span", "chev", "▶"));
  const govde = el("div", "day-body");
  let yuklendi = false;

  bas.addEventListener("click", async () => {
    const aciliyor = !kart.classList.contains("open");
    if (aciliyor && kart.parentElement) { // akordeon: aynı anda tek konu açık
      kart.parentElement.querySelectorAll(".day.open").forEach((d) => gunAcikYaz(d, false));
    }
    gunAcikYaz(kart, aciliyor);
    if (!aciliyor) return;
    // Üstteki uzun kart kapanınca bu kart yukarı kayar: başlığı ekrana getir
    bas.scrollIntoView({ block: "start", behavior: "smooth" });
    if (yuklendi) return;
    yuklendi = true;
    govde.innerHTML = "";
    govde.appendChild(el("p", "qmeta mono", "yükleniyor…"));
    try {
      const konu = await api(`/api/temeller/${encodeURIComponent(alan.slug)}/${encodeURIComponent(k.slug)}`);
      if (nesil !== temelNesli) return; // başka bölüme geçildi: bayat çizme
      govde.innerHTML = "";
      const ders = el("div", "ders");
      ders.innerHTML = konu.dersHtml; // sunucunun güvenli HTML'i (ham HTML kaçışlı, svg süzülü)
      govde.appendChild(ders);
      govde.appendChild(el("h3", "temel-sorular-baslik", "Sorular"));
      govde.appendChild(el("p", "qmeta mono", "Önce kendin düşün, sonra şıkkı seç. " + (durum.site
          ? "Cevapların bu tarayıcıya bağlı saklanır; Sıfırla ile silinir."
          : "Cevapların kaydedilir; Sıfırla ile silinir.")));
      const sorular = konu.sorular || [];
      const sayacYaz = () => temelSayacYaz(stat, sorular);
      sorular.forEach((s, i) => govde.appendChild(temelSoruCiz(s, i + 1, sayacYaz)));
      sayacYaz();
      const sonraki = kart.nextElementSibling;
      if (sonraki && sonraki.classList.contains("temel-konu")) {
        const ad = alan.konular[sira + 1] ? alan.konular[sira + 1].baslik : "";
        const b = dugme("karsilama-bag temel-sonraki", "Sonraki konu: " + ad + " →");
        b.addEventListener("click", () => { // açılan kartın başlığına odak: bu düğme kapanan kartta kalır
          const h = sonraki.querySelector(":scope > .day-head");
          h.click();
          h.focus();
        });
        govde.appendChild(b);
      }
    } catch (h) {
      if (nesil !== temelNesli) return;
      govde.innerHTML = "";
      govde.appendChild(el("p", "quiz-sonuc kaldi", "Konu açılamadı: " + h.message));
      yuklendi = false; // yeniden denenebilsin
    }
  });

  kart.append(bas, govde);
  return kart;
}

/** Kart başlığındaki sayaç: cevaplanan varsa "doğru/toplam doğru", hepsi doğruysa yeşil. */
function temelSayacYaz(stat, sorular) {
  const cevaplanan = sorular.filter((s) => s.id in durum.temelSonuclar);
  const dogru = cevaplanan.filter((s) => durum.temelSonuclar[s.id] === s.dogruIndex).length;
  if (cevaplanan.length === 0) {
    stat.textContent = sorular.length + " soru";
    stat.classList.remove("done");
    return;
  }
  stat.textContent = `${dogru}/${sorular.length} doğru`;
  stat.classList.toggle("done", dogru === sorular.length);
}

// ---------- soru kartı (haftalık quiz görünümü: .quiz/.opt/.aciklama) ----------
function temelSoruCiz(s, sira, sayacYaz) {
  const kutu = el("div", "quiz tsoru");
  kutu.dataset.soru = s.id;
  kutu.appendChild(el("p", "qmeta", `Soru ${sira} · ${s.zorluk}`));
  const kok = el("div", "tsoru-metni");
  kok.innerHTML = s.soruHtml; // sunucunun güvenli HTML'i
  kutu.appendChild(kok);

  const q = el("div", "q");
  const siklar = (s.siklarHtml || []).map((html, i) => {
    // <button> DEĞİL (mulakat.js ile aynı gerekçe): şık metni sürükleyerek seçilebilsin; role/tabindex + Enter/Boşluk
    const opt = el("div", "opt");
    opt.setAttribute("role", "button");
    opt.tabIndex = 0;
    opt.setAttribute("aria-pressed", "false");
    const metin = el("div", "opt-metin");
    metin.innerHTML = html; // sunucunun güvenli HTML'i
    opt.append(el("span", "opt-harf", TEMEL_HARFLER[i]), metin);
    opt.addEventListener("click", () => sec(i, true));
    opt.addEventListener("keydown", (ev) => {
      if (ev.key !== "Enter" && ev.key !== " ") return;
      ev.preventDefault(); // Boşluk sayfayı kaydırmasın
      if (!ev.repeat) opt.click();
    });
    q.appendChild(opt);
    return opt;
  });
  const aciklama = el("div", "aciklama tsoru-cevap"); // .quiz.bitti olunca görünür
  aciklama.setAttribute("aria-live", "polite");
  q.appendChild(aciklama);
  kutu.appendChild(q);

  /** kaydet: kullanıcı seçtiyse true (sunucuya yazılır); kayıtlı cevapla yeniden çizimde false. */
  function sec(i, kaydet) {
    if (kutu.classList.contains("bitti")) return; // tek cevap; yeniden çözmek için "yeniden çöz"
    const dogru = i === s.dogruIndex;
    kutu.classList.add("bitti");
    siklar.forEach((o, j) => {
      if (j === s.dogruIndex) o.classList.add("dogru");
      else if (j === i) o.classList.add("yanlis");
      o.setAttribute("aria-pressed", j === i ? "true" : "false");
      const notHtml = (s.notlarHtml || [])[j];
      if (notHtml) {
        const n = el("div", "aciklama tsoru-not");
        n.innerHTML = notHtml; // sunucunun güvenli HTML'i
        n.prepend(document.createTextNode("🤖 "));
        o.querySelector(".opt-metin").appendChild(n);
      }
    });
    aciklama.innerHTML = "";
    aciklama.appendChild(el("p", "tsoru-sonuc " + (dogru ? "dogru" : "yanlis"),
        dogru ? "✓ Doğru." : `✗ Yanlış. Doğru cevap: ${TEMEL_HARFLER[s.dogruIndex]}`));
    const metin = el("div", "tsoru-aciklama");
    metin.innerHTML = s.aciklamaHtml; // sunucunun güvenli HTML'i
    aciklama.appendChild(metin);
    if (durum.site || durum.sunucuAi) aciklama.appendChild(temelAiBolumu(s, i));
    const tekrar = dugme("karsilama-bag tsoru-tekrar", "Bu soruyu yeniden çöz");
    tekrar.addEventListener("click", () => {
      kutu.classList.remove("bitti");
      siklar.forEach((o) => {
        o.classList.remove("dogru", "yanlis");
        o.setAttribute("aria-pressed", "false");
        o.querySelectorAll(".tsoru-not").forEach((n) => n.remove());
      });
      aciklama.innerHTML = "";
      delete durum.temelSonuclar[s.id];
      temelCevapSil(s.id);
      sayacYaz();
      if (siklar[0]) siklar[0].focus();
    });
    aciklama.appendChild(tekrar);
    durum.temelSonuclar[s.id] = i;
    sayacYaz();
    if (kaydet) {
      temelCevapKaydet(s.id, i, () => {
        // yalnız bu cevap hâlâ ekrandaysa (bu arada yeniden çözülmediyse) not düşülür
        if (durum.temelSonuclar[s.id] !== i || !aciklama.isConnected || aciklama.querySelector(".tsoru-kayit-hata")) return;
        aciklama.insertBefore(el("p", "tsoru-kayit-hata",
          "Bu cevap kaydedilemedi (bağlantı ya da hız sınırı). Sayfa yenilenince soru boş gelebilir."), aciklama.firstChild);
      });
    }
  }
  // Daha önce cevaplandıysa (kayıtlı cevap ya da bölümden çıkıp dönüldü) aynı durumla çiz: sayaç ile kart uyuşsun
  const onceki = durum.temelSonuclar[s.id];
  if (Number.isInteger(onceki) && onceki >= 0 && onceki < siklar.length) sec(onceki, false);
  return kutu;
}

// ---------- soru için AI açıklaması (Faz 25.7) ----------
/** "AI ile açıkla" düğmesi ve sonuç alanı. Yerelde sunucu AI'ı varsa, sitede herkese görünür (anahtar yoksa ipucu). */
function temelAiBolumu(s, secilen) {
  const kutu = el("div", "tsoru-ai-alan");
  const btn = dugme("btn-ikincil tsoru-ai-dugme", "🤖 AI ile açıkla");
  const sonuc = el("div", "tsoru-ai-sonuc");
  sonuc.setAttribute("aria-live", "polite");
  btn.addEventListener("click", () => temelAiAcikla(s, secilen, btn, sonuc));
  kutu.append(btn, sonuc);
  return kutu;
}

/**
 * Sunucu kanonik soruyu kendisi bulur; istemci yalnız soru kimliği ve seçilen şıkkı gönderir. Sitede anahtar yalnız
 * anahtarliBasliklar ile eklenir; anahtar hatası (401, ANAHTAR_GEREKLI/BICIMI) yaz görevi değerlendirmesindeki gibi
 * ele alınır. AI metni textContent ile basılır (HTML olarak yorumlanmaz).
 */
async function temelAiAcikla(s, secilen, btn, sonuc) {
  const anahtar = durum.site ? anahtarOku() : null;
  sonuc.replaceChildren();
  if (durum.site && !anahtar) {
    sonuc.appendChild(el("p", "ipucu tsoru-ai-ipucu", "AI açıklaması için önce sohbet panelinden kendi OpenRouter "
        + "anahtarını ekle. Yazılı açıklama yukarıda, anahtarsız da açık."));
    return;
  }
  btn.disabled = true;
  sonuc.appendChild(el("p", "qmeta mono", "AI açıklıyor…"));
  try {
    const yanit = await api("/api/temeller/acikla", {
      method: "POST", headers: anahtarliBasliklar({ "Content-Type": "application/json" }, anahtar),
      body: JSON.stringify({ soruId: s.id, secilenIndex: secilen }),
    }, 90000);
    if (!sonuc.isConnected) return;
    const kart = el("div", "tsoru-ai");
    kart.append(el("p", "tsoru-ai-etiket", "🤖 AI açıklaması (yanılabilir)"),
        el("div", "tsoru-ai-metin", String(yanit.aciklama || "")));
    sonuc.replaceChildren(kart);
  } catch (h) {
    const anahtarHatasi = h.status === 401 || (h.status === 400 && ANAHTAR_400_NEDENLERI.includes(h.neden));
    if (sonuc.isConnected) sonuc.replaceChildren(el("p", "quiz-sonuc kaldi", "AI açıklaması alınamadı: " + h.message));
    if (durum.site && anahtarHatasi) {
      if (anahtarOku() === anahtar) { // compare-and-clear: bu arada yeni anahtar eklendiyse onu silme
        anahtarSil();
        anahtarDegisti(h.status === 401 ? h.message + " Yeni bir anahtar oluşturup buraya ekle." : h.message);
      }
    }
  } finally {
    btn.disabled = false;
  }
}

// ---------- derin bağ (?alan=temeller[&bolum=<alan>[&konu=<konu>]]) ----------
/** JS'siz /temeller sayfalarından gelen bağlantı. Değerler DOM'a/metne yazılmaz; yalnız sunucudan gelen bölüm ve konu
 *  slug'larıyla birebir eşleşirse kullanılır. Bölüm yoksa ya da bilinmiyorsa ilk bölüm, konu bilinmiyorsa yok sayılır.
 *  @return {alan, konu|null} ya da temeller yoksa null */
function temelDerinBag() {
  if (!temellerVar()) return null;
  try {
    const p = new URLSearchParams(window.location.search);
    const alan = durum.temelAlanlar.find((a) => a.slug === p.get("bolum")) || durum.temelAlanlar[0];
    const konu = alan.konular.find((k) => k.slug === p.get("konu"));
    return { alan: alan.slug, konu: konu ? konu.slug : null };
  } catch (e) {
    return null;
  }
}

// ---------- orta panel: Prompt Atölyesi görünümü ----------
/** Atölye kategorilerini bir kez yükler (cache). GET /api/atolye anahtarsız da çalışır. */
async function atolyeYukle() {
  if (!durum.atolye) durum.atolye = await api("/api/atolye");
  return durum.atolye;
}

/** Sol menü "🧪 Prompt Atölyesi" satırı → orta paneli atölye görünümüne çevirir. */
async function atolyeAc() {
  durum.gorunum = "atolye";
  analitikSayfa("Prompt Atölyesi", "/atolye");
  haritaCiz(); // sol menü aktif durumunu tazele (atölye satırı active, hafta active kalkar)
  const panel = document.getElementById("hafta-paneli");
  panel.innerHTML = "";
  panel.appendChild(el("p", "qmeta mono", "atölye yükleniyor…"));
  try {
    const kategoriler = await atolyeYukle();
    if (durum.gorunum !== "atolye") return; // bu arada haftaya dönülmüş — bayat çizim yapma
    atolyeCiz(kategoriler);
  } catch (h) {
    if (durum.gorunum !== "atolye") return; // başka görünüme geçilmiş: onun panelini silme
    panel.innerHTML = "";
    panel.appendChild(el("p", "quiz-sonuc kaldi", "Atölye yüklenemedi: " + h.message));
  }
}

/** Atölye görünümünü çizer (sekmeler + seçili kategorinin kartları). Sekme tıklaması bunu sync çağırır. */
function atolyeCiz(kategoriler) {
  const panel = document.getElementById("hafta-paneli");
  panel.innerHTML = "";

  const bas = el("div", "week-head");
  bas.append(el("span", "tag", "🧪 Atölye"), el("h2", null, "Prompt Atölyesi"));
  panel.appendChild(bas);
  panel.appendChild(el("p", "week-goal",
      "Prompt (istem) yazma tekniklerini tek tek deneyerek öğren. Kilit yok, sıra yok: bir kartı seç, "
      + "kendi prompt'unu yaz, ideal çözümle karşılaştır. Her bölümün son \"birleştir\" alıştırmasını AI Öğretmen "
      + "değerlendirir. Bu değerlendirme yalnız kendi bilgisayarında, sunucu anahtarıyla çalışırken açıktır; sitede kapalı."));

  if (!kategoriler || kategoriler.length === 0) {
    panel.appendChild(el("p", "ipucu", "Henüz alıştırma yok."));
    return;
  }
  if (durum.atolyeKat == null || durum.atolyeKat >= kategoriler.length) durum.atolyeKat = 0;

  const sekmeler = el("div", "atolye-sekmeler");
  kategoriler.forEach((k, i) => {
    const t = el("button", "atolye-sekme" + (i === durum.atolyeKat ? " aktif" : ""), k.baslik);
    t.type = "button";
    t.addEventListener("click", () => { durum.atolyeKat = i; atolyeCiz(kategoriler); window.scrollTo({ top: 0, behavior: "smooth" }); });
    sekmeler.appendChild(t);
  });
  panel.appendChild(sekmeler);

  const kat = kategoriler[durum.atolyeKat];
  if (kat.aciklama) panel.appendChild(el("p", "atolye-kat-aciklama", kat.aciklama));
  if (kat.girisHtml) { // bölümün girişi: "Bu bölümde ne öğreneceksin?" + sözlük (Faz 19)
    // kapalı gelir: alıştırma kartlarını aşağı itmesin; her kartın "Görev" bölümü ne yazılacağını zaten söyler
    const giris = el("details", "atolye-giris");
    giris.appendChild(el("summary", null, "📖 Bu bölüme giriş ve sözlük (okumak istersen aç)"));
    giris.appendChild(atolyeHtml(kat.girisHtml, "atolye-giris-ic atolye-md"));
    panel.appendChild(giris);
  }

  const kartlar = el("div", "atolye-kartlar");
  kat.alistirmalar.forEach((a) => kartlar.appendChild(atolyeKartCiz(a)));
  panel.appendChild(kartlar);
}

/** Sunucunun çizdiği güvenli atölye HTML'i (Faz 19): MarkdownCizici ham HTML'i kaçışlı metne çevirir, tehlikeli
 *  bağlantı şemalarını atar (ders kartı ve okuma paneliyle aynı kural). İstemci metin birleştirip HTML ÜRETMEZ. */
function atolyeHtml(html, sinif) {
  const kutu = el("div", sinif || "atolye-md");
  kutu.innerHTML = html || ""; // güvenilir backend HTML'i (escapeHtml + sanitizeUrls)
  disBaglantilariAyarla(kutu);
  etkilesimliIcerikKur(kutu); // ADR-0024
  return kutu;
}

function atolyeBolum(etiket, html, etiketSinif) {
  const b = el("div", "atolye-bolum");
  b.appendChild(el("div", "atolye-etiket" + (etiketSinif ? " " + etiketSinif : ""), etiket));
  b.appendChild(atolyeHtml(html, "atolye-bolum-ic atolye-md"));
  return b;
}

/** Tek bir alıştırma kartı: teknik + görev + (kötü örnek) + textarea + ipucu + ideal çözüm toggle + AI değerlendir. */
function atolyeKartCiz(a) {
  const kart = el("div", "atolye-kart");

  const kbas = el("div", "atolye-kart-bas");
  kbas.append(el("h3", "atolye-teknik", a.teknik), el("span", "atolye-id mono", a.id));
  kart.appendChild(kbas);

  kart.appendChild(atolyeBolum("Görev", a.gorevHtml));

  if (a.kotuOrnek) { // opsiyonel — bazı alıştırmalarda yok
    const kb = el("div", "atolye-bolum");
    kb.appendChild(el("div", "atolye-etiket kotu", "✕ Kötü örnek"));
    const kutu = el("div", "atolye-kotu");
    kutu.textContent = a.kotuOrnek.replace(/`/g, ""); // satır-içi backtick'leri temizle (düz göster)
    kb.appendChild(kutu);
    kart.appendChild(kb);
  }

  const ta = el("textarea", "atolye-girdi");
  ta.placeholder = "Kendi prompt'unu buraya yaz…";
  ta.rows = 5;
  kart.appendChild(ta);

  const ipucu = el("details", "atolye-ipucu");
  ipucu.appendChild(el("summary", null, "💡 İpucu"));
  ipucu.appendChild(atolyeHtml(a.ipucuHtml, "atolye-ipucu-ic atolye-md"));
  kart.appendChild(ipucu);

  // "İdeal çözümü göster": JS toggle — backend çağrısı YOK, sınırsız pratik
  const cozumBtn = el("button", "btn-ikincil atolye-cozum-btn", "✓ İdeal çözümü göster");
  cozumBtn.type = "button";
  const cozum = el("div", "atolye-cozum");
  cozum.hidden = true;
  cozum.appendChild(atolyeBolum("İdeal çözüm", a.idealCozumHtml));
  cozum.appendChild(atolyeBolum("Neden", a.nedenHtml));
  cozumBtn.addEventListener("click", () => {
    cozum.hidden = !cozum.hidden;
    cozumBtn.textContent = cozum.hidden ? "✓ İdeal çözümü göster" : "İdeal çözümü gizle";
  });
  kart.append(cozumBtn, cozum);

  // AI değerlendir: yalnız ai:true alıştırmada (her bölümün son "birleştir"i) ve sunucu AI aktifken; sitede yok.
  // ai:false alıştırmada sunucu da reddeder (AI çağrısı yapılmaz); yerelde nerede olduğunu söyleyen kısa not.
  if (durum.sunucuAi && !a.aiDegerlendir) {
    kart.appendChild(el("p", "ipucu atolye-ai-not",
        "Bu alıştırmada AI değerlendirmesi yok. AI Öğretmen bölümün son alıştırmasını değerlendirir."));
  }
  if (durum.sunucuAi && a.aiDegerlendir) {
    const aiBtn = el("button", "btn atolye-ai-btn", "🤖 AI Öğretmen değerlendirsin");
    aiBtn.type = "button";
    const aiSonuc = el("div", "atolye-ai-sonuc");
    aiBtn.addEventListener("click", () => atolyeDegerlendirt(a, ta, aiBtn, aiSonuc));
    kart.append(aiBtn, aiSonuc);
  }
  return kart;
}

/** Öğrencinin yazdığı prompt'u POST /api/atolye/degerlendir ile değerlendirtir; puan+geriBildirim+iyilestirme basar. */
async function atolyeDegerlendirt(a, ta, btn, sonuc) {
  const prompt = ta.value.trim();
  if (!prompt) { alert("Önce kendi prompt'unu yaz."); return; }
  btn.disabled = true;
  sonuc.innerHTML = "";
  sonuc.appendChild(el("p", "qmeta mono", "AI öğretmen değerlendiriyor…"));
  try {
    const d = await api("/api/atolye/degerlendir", {
      method: "POST", headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ alistirmaId: a.id, ogrenciPrompt: prompt }),
    });
    sonuc.innerHTML = "";
    sonuc.appendChild(atolyeSonucKart(d));
  } catch (h) {
    sonuc.innerHTML = "";
    sonuc.appendChild(el("p", "quiz-sonuc kaldi", "Değerlendirilemedi: " + h.message));
  } finally {
    btn.disabled = false;
  }
}

/** Atölye değerlendirme kartı — mevcut .dk/.dk-puan/.dk-adim stillerini yeniden kullanır. */
function atolyeSonucKart(d) {
  const kart = el("div", "dk atolye-dk");
  if (d.puan != null) {
    const seviye = d.puan >= 70 ? "iyi" : d.puan >= 50 ? "orta" : "dusuk";
    kart.appendChild(el("div", "dk-puan " + seviye, "%" + d.puan));
  }
  if (d.geriBildirim) kart.appendChild(el("p", null, d.geriBildirim));
  if (d.iyilestirme) kart.appendChild(el("div", "dk-adim", "Şunu dene: " + d.iyilestirme));
  return kart;
}

// ---------- AI ÖĞRETMEN PANELİ ----------
const chatMesajlar = () => document.getElementById("chat-mesajlar");
const chatGirdi = () => document.getElementById("chat-girdi");
const chatGonderBtn = () => document.getElementById("chat-gonder");

/** AI çalışma haftası — panel başlığı, sohbet geçmişi, gönderim ve görev istekleri HEP bunu kullanır
 *  (eskiden ana sayfada gönderim hafta=null → 500). Açık bir hafta seçildiyse sohbetHafta; henüz
 *  seçilmediyse (ana sayfa) görüntülenen hafta açıksa o, kilitli önizlemeyse Hafta 1 (her zaman açık). */
function sohbetHaftasi() {
  if (durum.sohbetHafta != null) return durum.sohbetHafta;
  return haftaAcikMi(durum.aktifHafta) ? durum.aktifHafta : 1;
}

function chatDurumYaz() {
  const gunEki = durum.sohbetGun ? ` · GÜN ${durum.sohbetGun}` : "";
  document.getElementById("chat-durum").textContent =
      `HAFTA ${sohbetHaftasi()}${gunEki}` + (durum.sohbetAcik ? "" : durum.site ? " · ANAHTARSIZ" : " · AI KAPALI");
  if (durum.sohbetAcik) panelOdakGuncelle();
  else { const odak = document.getElementById("panel-odak"); if (odak) odak.hidden = true; }
}

function mesajEkle(sinif, metin) {
  const m = el("div", "msg " + sinif, metin);
  chatMesajlar().appendChild(m);
  chatMesajlar().scrollTop = chatMesajlar().scrollHeight;
  return m;
}

// ---------- panel: görev odak bandı ----------
/** 'Şu an: Gün N — başlık' odak bandı — hangi görev bağlamında olduğunu gösterir. */
function panelOdakGuncelle() {
  let e = document.getElementById("panel-odak");
  if (!e) {
    e = el("div", "panel-odak");
    e.id = "panel-odak";
    const mesajlar = chatMesajlar();
    mesajlar.parentNode.insertBefore(e, mesajlar);
  }
  const gd = (durum.sohbetGun && durum.sohbetDetay) // AI çalışma bağlamı (görüntülenen kilitli hafta DEĞİL)
      ? durum.sohbetDetay.gunler.find((g) => g.gun === durum.sohbetGun) : null;
  if (gd) { e.hidden = false; e.textContent = `📍 Şu an Gün ${gd.gun}: ${gd.baslik}`; }
  else { e.hidden = true; }
}

/** Paneli bir kez kurar (dinleyiciler) ve ilk durumu çizer. */
function aiPaneliKur(hataMetni) {
  if (durum.site) anahtarKaldirDugmesiEkle();
  chatGonderBtn().addEventListener("click", gonder);
  chatGirdi().addEventListener("keydown", (e) => {
    if (e.key === "Enter" && !e.shiftKey) { e.preventDefault(); gonder(); }
  });
  sohbetPaneliCiz(hataMetni);
}

/** Panelin sohbet durumunu (açık/kapalı/anahtar kartı) çizer. hataMetni: anahtar kartında gösterilecek uyarı. */
function sohbetPaneliCiz(hataMetni) {
  const acik = durum.sohbetAcik;
  document.getElementById("chat-dot").classList.toggle("aktif", acik);
  chatDurumYaz();
  const kaldir = document.getElementById("anahtar-kaldir");
  if (kaldir) kaldir.hidden = !(durum.site && acik);
  chatGirdi().disabled = !acik;
  chatGonderBtn().disabled = !acik;
  // Sitede anahtarsız: mesaj kutusu yerine kart (giriş alanı gizli; görev barı görünür kalır)
  chatGirdi().hidden = durum.site && !acik;
  chatGonderBtn().hidden = durum.site && !acik;
  chatMesajlar().innerHTML = "";

  if (acik) {
    chatGirdi().placeholder = "Soru sor ya da 'ben şunu yaptım' de… (Enter = gönder)";
    sohbetGecmisiYukle();
    return;
  }
  if (durum.site) {
    chatMesajlar().appendChild(anahtarKartiCiz(hataMetni));
    return;
  }
  // yerel mod: geliştirici yönergesi
  const bilgi = el("div", "chat-bilgi");
  bilgi.innerHTML = "<b>AI öğretmen şu an kapalı.</b><br>Uygulamayı <span class='mono'>OPENROUTER_API_KEY</span> ortam değişkeniyle başlatınca sohbet burada aktifleşir.";
  chatGirdi().placeholder = "AI şu an kapalı";
  chatMesajlar().appendChild(bilgi);
}

/** Sitede anahtarsız sohbet paneli: isteğe bağlı OpenRouter anahtarı kartı (CSP-temiz; tüm metin textContent). */
function anahtarKartiCiz(hataMetni) {
  const kart = el("div", "anahtar-kart");
  kart.appendChild(el("h3", "anahtar-baslik", "AI öğretmenle sohbet (isteğe bağlı)"));
  kart.appendChild(el("p", "anahtar-ozet", "Dersleri okuyup görevlerini kendin işaretleyebilirsin; sohbet şart değil. "
      + "AI öğretmenle konuşmak istersen kendi OpenRouter anahtarını ekle."));
  if (hataMetni) {
    const hata = el("p", "anahtar-hata", hataMetni);
    hata.setAttribute("role", "alert");
    kart.appendChild(hata);
  }

  // "Bu cihazda hatırla" iki yol için ortak: bağlan düğmesinde seçim yönlendirmeden önce saklanır
  const hatirlaEtiket = el("label", "anahtar-hatirla");
  const hatirla = el("input");
  hatirla.type = "checkbox";
  hatirla.id = "anahtar-hatirla-kutu";
  hatirlaEtiket.append(hatirla, el("span", null, "Bu cihazda hatırla"));
  hatirlaEtiket.title = "İşaretlemezsen anahtar bu sekme kapanınca silinir";

  const baglan = el("button", "btn anahtar-baglan", "OpenRouter ile bağlan");
  baglan.id = "openrouter-baglan";
  baglan.type = "button";
  baglan.title = "OpenRouter'da giriş yapıp onayla; anahtar oluşturulur ve yalnız bu tarayıcıya kaydedilir";
  baglan.addEventListener("click", async () => {
    baglan.disabled = true;
    try {
      await openRouterIleBaglan(hatirla.checked);
    } catch (h) {
      sohbetPaneliCiz(h.message);
    }
  });
  const form = el("form", "anahtar-form");
  form.noValidate = true;
  const etiket = el("label", "anahtar-etiket", "OpenRouter anahtarın");
  const girdi = el("input", "anahtar-girdi");
  girdi.type = "password";
  girdi.id = "anahtar-girdi";
  girdi.autocomplete = "off";
  girdi.setAttribute("autocomplete", "off");
  girdi.spellcheck = false;
  girdi.placeholder = "sk-or-…";
  etiket.htmlFor = "anahtar-girdi";
  const kaydet = el("button", "btn btn-ikincil anahtar-kaydet", "Kaydet");
  kaydet.type = "submit";
  form.append(etiket, girdi, kaydet);
  form.addEventListener("submit", (e) => {
    e.preventDefault();
    const anahtar = girdi.value.trim();
    girdi.value = ""; // anahtar DOM'da beklemesin
    if (!ANAHTAR_BICIMI.test(anahtar)) {
      sohbetPaneliCiz("Bu bir OpenRouter anahtarına benzemiyor: anahtar 'sk-or-' ile başlamalı. Anahtarını OpenRouter'daki Keys sayfasından kopyala.");
      return;
    }
    if (!anahtarKaydet(anahtar, hatirla.checked)) {
      sohbetPaneliCiz("Tarayıcın anahtarı saklamaya izin vermedi (gizli pencere ya da site verisi engelli olabilir).");
      return;
    }
    analitikOlay("anahtar_eklendi"); // yalnız olay adı — anahtar GİTMEZ (ADR-0019)
    anahtarDegisti();
  });
  // Sıra (kullanıcı isteği): önce elle yapıştırma kutusu, sonra "hatırla", ayıraç, en altta tek tıkla bağlan
  kart.append(form, hatirlaEtiket);
  kart.appendChild(el("p", "anahtar-ya-da", "ya da OpenRouter hesabınla tek tıkla bağlan:"));
  kart.appendChild(baglan);

  const yardim = el("details", "anahtar-yardim");
  yardim.appendChild(el("summary", null, "Nasıl çalışır?"));
  const kolay = el("p");
  kolay.append(el("strong", null, "En kolayı: “OpenRouter ile bağlan”."), el("span", null,
      " OpenRouter'da giriş yap (hesabın yoksa aç) ve onayla; sayfaya dönünce anahtarın kendiliğinden oluşturulur "
      + "ve yalnız bu tarayıcıya kaydedilir. Harcama limitini OpenRouter'daki Keys sayfasından koyabilirsin."));
  yardim.appendChild(kolay);
  yardim.appendChild(el("p", null, "Elle eklemek istersen:"));
  const adimlar = el("ol");
  const adim1 = el("li");
  adim1.append(el("strong", null, "openrouter.ai"), el("span", null, "'de hesap aç."));
  const adim2 = el("li");
  adim2.append(el("strong", null, "Keys → Create Key"), el("span", null, " ile yeni bir anahtar oluştur."));
  const adim3 = el("li");
  adim3.append(el("strong", null, "Credit limit koy"), el("span", null, " (harcama limiti, ör. 5 $). Anahtar bu tutarı aşamaz."));
  const adim4 = el("li");
  adim4.append(el("span", null, "“sk-or-…” ile başlayan anahtarı yukarıdaki alana yapıştır ve "),
      el("strong", null, "Kaydet"), el("span", null, "'e bas."));
  adimlar.append(adim1, adim2, adim3, adim4);
  yardim.appendChild(adimlar);
  kart.appendChild(yardim);

  const guven = el("div", "anahtar-not");
  guven.appendChild(el("strong", null, "🔒 Anahtarın güvende"));
  const guvenListe = el("ul");
  guvenListe.append(
      el("li", null, "Anahtarın yalnız senin tarayıcında saklanır; sistemimiz onu hiçbir yere kaydetmez "
          + "(veritabanına, dosyaya ya da kayıtlara yazılmaz)."),
      el("li", null, "Yalnız AI öğretmene mesaj gönderdiğinde, o mesajı OpenRouter'a iletmek için bir kez kullanılır "
          + "ve hemen unutulur."),
      el("li", null, "“Bu cihazda hatırla” işaretli değilse sekmeyi kapatınca silinir; istediğin an "
          + "“Anahtarı kaldır” ile silebilirsin."),
      el("li", null, "Ücret senin OpenRouter hesabına yazılır; harcama limitini OpenRouter'daki Keys sayfasından koyabilirsin."));
  guven.appendChild(guvenListe);
  kart.appendChild(guven);
  return kart;
}

/** Sohbet başlığına "Anahtarı kaldır" (yalnız site; anahtar varken görünür). */
function anahtarKaldirDugmesiEkle() {
  if (document.getElementById("anahtar-kaldir")) return;
  const btn = el("button", "anahtar-kaldir", "Anahtarı kaldır");
  btn.id = "anahtar-kaldir";
  btn.type = "button";
  btn.hidden = true;
  btn.title = "OpenRouter anahtarını bu tarayıcıdan sil";
  btn.addEventListener("click", () => { anahtarSil(); anahtarDegisti(); });
  document.querySelector(".chat-head").appendChild(btn);
}

/** bfcache: OpenRouter'dan "Geri" ile dönülünce sayfa donmuş hâliyle gelir — tıklanmış "bağlan" düğmesi pasif
 *  kalmasın; anahtar başka sekmede değiştiyse de panel güncellensin. */
window.addEventListener("pageshow", (e) => {
  if (!e.persisted || !durum.site) return;
  if (sohbetAcikHesapla() !== durum.sohbetAcik) anahtarDegisti();
  else if (!durum.sohbetAcik) sohbetPaneliCiz();
});

/** Anahtar nesli: her anahtar değişiminde artar; istek sürerken değiştiyse geç gelen cevap/hata panele basılmaz
 *  (panel yeniden çizildi, "düşünüyor…" düğümü ayrıldı — tech-debt #10). */
let anahtarNesli = 0;

/** Anahtar eklendi/silindi/geçersiz çıktı: bayrağı yeniden hesapla, paneli ve görev düğmelerini yeniden çiz. */
function anahtarDegisti(hataMetni) {
  anahtarNesli++;
  // Açık yaz çalışma alanı (sitede, Faz 19) kapanmasın: yazılan metinle yeniden çizilir (değerlendir düğmesi güncel)
  const calismaGirdi = document.getElementById("calisma-girdi");
  const calisma = calismaGirdi && durum.aktifGorev && durum.aktifGorev.tip === "yaz"
      ? { gv: durum.aktifGorev, taslak: calismaGirdi.value } : null;
  durum.sohbetAcik = sohbetAcikHesapla();
  if (!durum.sohbetAcik) { // öğretmen kapısı artık kapanamaz — bekleyen kapıyı bırak; görev kendin işaretlenir
    durum.gorevBekleyen = null;
    aktifGorevTemizle();
  }
  sohbetPaneliCiz(hataMetni);
  if (calisma) { durum.aktifGorev = calisma.gv; calismaGorunumuAc(calisma.taslak); }
  else if (durum.gorunum === "program" && durum.detay) haftaCiz(); // görev düğmeleri (Okudum ✓ …) yeni duruma göre
  else gorevBariGuncelle();
}

async function sohbetGecmisiYukle(nesil = haftaSecNesli) {
  const hafta = sohbetHaftasi(); // ana sayfada da başlıktaki hafta (sohbetHafta henüz null olabilir)
  if (!hafta) return;
  chatMesajlar().innerHTML = "";
  try {
    const gecmis = await api("/api/sohbet/" + hafta);
    if (nesil !== haftaSecNesli) return; // hafta değişti — bayat geçmişi basma
    if (gecmis.length === 0) {
      mesajEkle("asistan", `Hafta ${hafta} üzerinde çalışıyorsun. Takıldığın yerde sor; bir görevi bitirince "şunu yaptım" diye anlat. İlerlemeni takip ediyorum.`);
    } else {
      chatMesajlar().appendChild(el("div", "chat-ayrac", "· bu haftanın önceki konuşmaları ·"));
      gecmis.forEach((m) => mesajEkle(m.rol === "USER" ? "user" : "asistan", m.icerik));
    }
  } catch (h) {
    mesajEkle("asistan bekliyor", "Geçmiş yüklenemedi: " + h.message);
  }
}

/** Yumuşak kapı heuristiği: samimi bir cümle geçer; boş/önemsiz cevap geçmez.
 *  Hepsi doğruysa true: uzunluk ≥20, kelime ≥4, salt önemsiz kalıba TAM eşleşmiyor. */
function mesajSubstantiveMi(s) {
  const t = (s || "").trim();
  if (t.length < 20) return false;
  if (t.split(/\s+/).filter(Boolean).length < 4) return false;
  const onemsiz = ["evet", "hayır", "hayir", "ok", "tamam", "bilmiyorum", "bilmem", "yok", "?", "??", "..."];
  if (onemsiz.includes(t.toLocaleLowerCase("tr"))) return false;
  return true;
}

async function gonder() {
  const metin = chatGirdi().value.trim();
  if (!metin || chatGonderBtn().disabled) return;
  chatGirdi().value = "";
  chatGonderBtn().disabled = true;
  const nesil = haftaSecNesli;          // (#race) gönderim anındaki hafta bağlamı
  const anahtarNesil = anahtarNesli;    // gönderim anındaki anahtar nesli (tech-debt #10)
  mesajEkle("user", metin);
  const bekleyen = mesajEkle("asistan bekliyor", "düşünüyor…");

  // Gönderim anındaki anahtar — geç dönen 401 yalnız BU anahtarı silebilir (compare-and-clear; aşağıda)
  const anahtar = durum.site ? anahtarOku() : null; // ziyaretçi anahtarı YALNIZ bu istekte gider
  try {
    const basliklar = { "Content-Type": "application/json" };
    const yanit = await api("/api/sohbet", {
      method: "POST", headers: anahtarliBasliklar(basliklar, anahtar),
      body: JSON.stringify({ hafta: sohbetHaftasi(), gun: durum.sohbetGun, mesaj: metin }),
    });
    if (nesil !== haftaSecNesli) { bekleyen.remove(); return; } // hafta değişti — bayat yanıtı basma (#race)
    if (anahtarNesil !== anahtarNesli) { eskiAnahtarBilgisi(true); return; } // anahtar değişti — cevabı yeni panele ekleme
    bekleyen.remove();
    mesajEkle("asistan", yanit.icerik);
    analitikOlay("sohbet_mesaji"); // yalnız olay adı — mesaj/cevap metni GİTMEZ (ADR-0019)
    // YUMUŞAK KAPI: bir oku/tartış görevi öğretmen cevabı bekliyorsa, kullanıcının samimi bir
    // cevabı görevi geçirir. Yetersizse gorevBekleyen dolu kalır; öğretmenin normal yanıtı zaten
    // "biraz daha aç" diye yönlendirir (ekstra sabit nudge basma — çift olmasın).
    if (durum.gorevBekleyen && nesil === haftaSecNesli) { // hafta değiştiyse tamamlama YAPMA (#race)
      const bek = durum.gorevBekleyen;
      const suanHafta = sohbetHaftasi();
      if (bek.hafta !== suanHafta) {
        durum.gorevBekleyen = null; // başka haftaya geçilmiş — bayat kapıyı temizle (yanlış-hafta görev isteği YOK)
      } else {
        const kayit = gorevKaydiBul(bek.hafta, bek.gun, bek.index);
        if (kayit && kayit.tamamlandi) {
          durum.gorevBekleyen = null; // görev başka yoldan zaten bitmiş — sessizce temizle (çift duyuru yok)
        } else if (mesajSubstantiveMi(metin)) {
          durum.gorevBekleyen = null;
          const N = bek.index + 1;
          if (await gorevTamamla(bek.gun, bek.index)) {
            mesajEkle("sistem", `✓ ${N}. görev tamamlandı. Sıradaki görev açıldı.`);
            haftaCiz();
          }
        }
      }
    }
  } catch (h) {
    // Sitede 401 = OpenRouter anahtarı reddetti; 400 + neden ANAHTAR_GEREKLI/ANAHTAR_BICIMI = anahtar yok/biçimsiz
    // (metne değil sunucunun kararlı koduna bakılır). Giriş YOK —
    // anahtar silinir, kart hata metniyle yeniden açılır. (429/402 yalnız mesaj: anahtar geçerli.)
    // Compare-and-clear: istek beklerken anahtar değiştirildiyse (yeni anahtar kaydedildi/kaldırıldı) eski
    // isteğin 401'i YENİ anahtarı silmez — yalnız hata gösterilir.
    if (durum.site && (h.status === 401 || (h.status === 400 && ANAHTAR_400_NEDENLERI.includes(h.neden)))) {
      if (anahtarOku() === anahtar) {
        anahtarSil();
        anahtarDegisti(h.status === 401 ? h.message + " Yeni bir anahtar oluşturup buraya ekle." : h.message);
        return;
      }
    }
    // anahtar bu arada değişti: panel yeniden çizildi, bekleyen düğüm ayrık — hatayı oraya yazma, tek satır bilgi ver
    if (anahtarNesil !== anahtarNesli) { eskiAnahtarBilgisi(false); return; }
    bekleyen.textContent = "Hata: " + h.message;
  } finally {
    chatGonderBtn().disabled = !durum.sohbetAcik;
    if (durum.sohbetAcik) chatGirdi().focus();
  }
}

/**
 * İstek sürerken anahtar değişti: eski anahtarın cevabı/hatası yerine yeni panele tek satırlık görünür bilgi.
 * cevapGeldi: başarılı cevap sunucuda sohbet geçmişine kaydedildi → orada görüneceği söylenir.
 */
function eskiAnahtarBilgisi(cevapGeldi) {
  mesajEkle("sistem", cevapGeldi
    ? "Önceki anahtarla gönderilen mesajın cevabı burada gösterilmedi; sohbet geçmişinde görünecek."
    : "Önceki anahtarla gönderilen mesajın cevabı gösterilmedi.");
}

/** Değerlendirme kartını KURAR ve döndürür (bir yere eklemez — çağıran yerleştirir). */
function degerlendirmeKart(d) {
  const kart = el("div", "dk");
  if (d.puan != null) {
    const seviye = d.puan >= 70 ? "iyi" : d.puan >= 50 ? "orta" : "dusuk";
    kart.appendChild(el("div", "dk-puan " + seviye, "%" + d.puan));
  }
  kart.appendChild(el("p", null, d.ozet));

  const bolum = (baslik, sinif, maddeler) => {
    if (!maddeler || maddeler.length === 0) return;
    kart.appendChild(el("h4", sinif, baslik));
    const ul = el("ul");
    maddeler.forEach((m) => ul.appendChild(el("li", null, m)));
    kart.appendChild(ul);
  };
  bolum("Doğru noktalar", "g", d.dogru_noktalar);
  bolum("Eksikler", "e", d.eksikler);
  bolum("Yanlış anlamalar", "y",
      (d.yanlis_anlamalar || []).map((y) => `${y.ne} → doğrusu: ${y.dogrusu} (${y.neden_onemli})`));

  if (d.sonraki_adim) kart.appendChild(el("div", "dk-adim", "Yarınki adımın: " + d.sonraki_adim));
  if (d.tekrar_onerisi) kart.appendChild(el("div", "dk-adim", "Tekrar et: " + d.tekrar_onerisi));
  return kart;
}

/** Temiz başlangıç: ilerleme + sohbet + gönderim + quiz siler (kitaplar/vektör/içerik korunur). */
async function sifirla() {
  // Sitede (Faz 17.3, Gizlilik §6) Sıfırla bu tarayıcıya bağlı her şeyi siler: AI kullanım ve ziyaretçi kaydı dahil.
  const soru = durum.site
    ? "Bu tarayıcıya bağlı tüm verin sunucudan SİLİNECEK: ilerlemen, quiz sonuçların, Yazılım Temelleri cevapların, sohbetlerin, AI'ın seninle ilgili notları, AI kullanım kaydın ve ziyaretçi kaydın.\nSilinen veri geri getirilemez. (Dersler korunur.)\nEmin misin?"
    : "Tüm ilerlemen, sohbet geçmişin ve AI'ın seninle ilgili notları SİLİNECEK.\n(Kitaplığın, dersler ve müfredat korunur.)\nEmin misin?";
  if (!confirm(soru)) return;
  // Bekleyen temeller cevap yazmaları ÖNCE bitsin, yenisi başlamasın: sıfırlamadan sonra varıp satırı geri yaratmasın
  temelYazmaKapali = true;
  await Promise.all([...temelYazmaZinciri.values()]);
  try {
    await api("/api/sifirla", { method: "POST" });
    location.reload();
  } catch (h) {
    temelYazmaKapali = false;
    alert("Sıfırlanamadı: " + h.message);
  }
}

/** Header'a "🔄 Sıfırla" butonu ekler (kılavuz butonunun yanına). */
function sifirlaButonuEkle() {
  const kilavuz = document.getElementById("kilavuz-ac");
  if (!kilavuz || !kilavuz.parentNode || document.getElementById("sifirla-ac")) return;
  const btn = el("button", "sifirla-btn", "🔄 Sıfırla");
  btn.id = "sifirla-ac";
  btn.type = "button";
  btn.title = durum.site
    ? "Temiz başlangıç: bu tarayıcıya bağlı tüm verini sunucudan siler (dersler korunur)"
    : "Temiz başlangıç: ilerleme ve sohbet verini siler (kitaplığın ve dersler korunur)";
  btn.addEventListener("click", sifirla);
  kilavuz.parentNode.insertBefore(btn, kilavuz);
}

// ---------- ilerleme kodu (yalnız site; ADR-0017) ----------
/** Üst bara "İlerleme kodum" + "Geri yükle" düğmelerini ekler; ikisi de #kod-dialog'un ilgili bölümünü açar. */
function ilerlemeKoduKur() {
  const dlg = document.getElementById("kod-dialog");
  const kilavuz = document.getElementById("kilavuz-ac");
  if (!dlg || !kilavuz || document.getElementById("kod-ac")) return;
  const kodBolum = document.getElementById("kod-bolum");
  const geriBolum = document.getElementById("geri-bolum");
  const kodDeger = document.getElementById("kod-deger");
  const kodMesaj = document.getElementById("kod-mesaj");
  const geriGirdi = document.getElementById("geri-kod");
  const geriMesaj = document.getElementById("geri-mesaj");
  const geriBtn = document.getElementById("geri-yukle-btn");

  const mesaj = (e, metin, tur) => {
    e.textContent = metin || "";
    e.hidden = !metin;
    e.classList.toggle("hata", tur === "hata");
  };
  const ac = (bolum) => {
    kodBolum.hidden = bolum !== "kod";
    geriBolum.hidden = bolum !== "geri";
    mesaj(kodMesaj, "");
    mesaj(geriMesaj, "");
    dlg.showModal();
  };

  const kodBtn = el("button", "sifirla-btn kod-btn", "🔑 İlerleme kodum");
  kodBtn.id = "kod-ac";
  kodBtn.type = "button";
  kodBtn.title = "Başka tarayıcıda devam etmek için ilerleme kodunu gör";
  kodBtn.addEventListener("click", async () => {
    kodDeger.value = "yükleniyor…";
    ac("kod");
    try {
      const y = await api("/api/ziyaretci/kod");
      kodDeger.value = y.kod;
    } catch (h) {
      kodDeger.value = "";
      mesaj(kodMesaj, "Kod alınamadı: " + h.message, "hata");
    }
  });

  const geriAcBtn = el("button", "sifirla-btn kod-btn", "↩ Geri yükle");
  geriAcBtn.id = "geri-ac";
  geriAcBtn.type = "button";
  geriAcBtn.title = "Başka tarayıcıdaki ilerlemeni koduyla buraya getir";
  geriAcBtn.addEventListener("click", () => { geriGirdi.value = ""; ac("geri"); geriGirdi.focus(); });

  document.getElementById("kod-kopyala").addEventListener("click", async () => {
    if (!kodDeger.value || kodDeger.value === "yükleniyor…") return;
    try {
      await navigator.clipboard.writeText(kodDeger.value);
      mesaj(kodMesaj, "Kopyalandı ✓");
    } catch (e) { // pano izni yoksa: metni seçili bırak, kullanıcı kendisi kopyalasın
      kodDeger.select();
      mesaj(kodMesaj, "Otomatik kopyalanamadı. Kod seçili; Ctrl+C (Mac'te ⌘+C) ile kopyala.", "hata");
    }
  });

  document.getElementById("geri-form").addEventListener("submit", async (e) => {
    e.preventDefault();
    const kod = geriGirdi.value.trim();
    if (!kod) { mesaj(geriMesaj, "Önce ilerleme kodunu yapıştır.", "hata"); return; }
    if (!confirm("Bu tarayıcıdaki ilerlemenin yerine bu kodun ilerlemesi gelecek. Buradaki mevcut ilerleme artık bu tarayıcıda görünmez.\nDevam edilsin mi?")) return;
    geriBtn.disabled = true;
    try {
      await api("/api/ziyaretci/geri-yukle", {
        method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify({ kod }),
      });
      location.reload(); // yeni çerezle her şey baştan yüklenir
    } catch (h) {
      mesaj(geriMesaj, h.status === 400 ? "Bu bir ilerleme kodu değil. Kodu eksiksiz yapıştırdığından emin ol." : h.message, "hata");
      geriBtn.disabled = false;
    }
  });

  document.querySelectorAll("[data-kod-kapat]").forEach((b) => b.addEventListener("click", () => dlg.close()));
  kilavuz.parentNode.insertBefore(kodBtn, kilavuz);
  kilavuz.parentNode.insertBefore(geriAcBtn, kilavuz);
}

// ---------- hata bildir (yalnız site + SMTP ayarlı; ADR-0023) ----------
// Bildirim yalnız seçilen bölümü, yazılan metni ve uygulamadaki konumu taşır. Ziyaretçi kimliği, anahtar, sohbet
// gönderilmez (bu bölüm onlara erişmez). Metin DOM'a yalnız textContent/value ile girer.
const HATA_METIN_EN_AZ = 10;
const HATA_KISA_MESAJ = "Biraz daha ayrıntı yazar mısın? (en az 10 karakter)";

/** "Nerede?" ön seçimi: açık okuma paneli → kaynak; atölye/kütüphane görünümü; hafta görünümünde yazma ekranı → görev,
 *  ekranda quiz → quiz, yoksa ders; başka her yerde diğer. */
function hataBolumuTahmin() {
  const drawer = document.getElementById("oku-drawer");
  if (drawer && !drawer.hidden) return "kaynak";
  if (durum.gorunum === "atolye") return "atolye";
  if (durum.gorunum === "kutuphane") return "kutuphane";
  if (durum.gorunum === "temeller") return "temeller";
  if (durum.gorunum === "program" && durum.detay) {
    if (document.querySelector("#hafta-paneli .calisma-kart")) return "gorev";
    const quiz = document.querySelector("#hafta-paneli .quiz");
    if (quiz) {
      const r = quiz.getBoundingClientRect();
      if (r.top < window.innerHeight * 0.6 && r.bottom > 0) return "quiz";
    }
    return "ders";
  }
  return "diger";
}

/** Uygulamadaki konum: adres yolu + uygulamanın o anki görünümü (?hafta=N&gun=G, ?alan=…, ?kaynak=slug).
 *  Adres çubuğundaki eski hafta/gün/alan değerleri atılır (gezinme adresi değiştirmez); oauth parametreleri asla gitmez. */
function hataSayfasi() {
  // Yalnız uygulamanın kendi konum alanları gönderilir: adres çubuğundaki başka sorgu parametreleri (ör. paylaşılan
  // bağlantıdaki e-posta/token) e-postaya sızmasın diye adresten HİÇBİR şey kopyalanmaz.
  const p = new URLSearchParams();
  if (durum.gorunum === "program" && durum.detay) {
    p.set("hafta", String(Number(durum.detay.no)));
    if (durum.acikGun != null) p.set("gun", String(Number(durum.acikGun)));
  } else if (durum.gorunum === "atolye" || durum.gorunum === "kutuphane") {
    p.set("alan", durum.gorunum);
  } else if (durum.gorunum === "temeller") { // Faz 25.6: hangi bölüm ve hangi konu (derin bağ biçimi)
    p.set("alan", "temeller");
    const slugMu = (v) => /^[a-z0-9-]{1,100}$/.test(v || "");
    if (slugMu(durum.temelAktifAlan)) p.set("bolum", durum.temelAktifAlan);
    const acik = document.querySelector("#hafta-paneli .temel-konu.open");
    if (acik && slugMu(acik.dataset.konu)) p.set("konu", acik.dataset.konu);
  }
  const drawer = document.getElementById("oku-drawer");
  if (drawer && !drawer.hidden && okumaSimdiki && /^[a-z0-9-]{1,100}$/.test(okumaSimdiki.slug || "")) {
    p.set("kaynak", okumaSimdiki.slug);
  }
  const sorgu = p.toString();
  return (location.pathname + (sorgu ? "?" + sorgu : "")).slice(0, 300);
}

function hataMesaj(metin) {
  const m = document.getElementById("hata-mesaj");
  m.textContent = metin || "";
  m.hidden = !metin;
}

/** Pencereyi açar; önceki bildirim gönderildiyse form temizlenir, yarım taslak (Vazgeç) korunur. */
function hataBildirAc() {
  const dlg = document.getElementById("hata-dialog");
  if (!dlg || dlg.open) return;
  const form = document.getElementById("hata-form");
  const tesekkur = document.getElementById("hata-tesekkur");
  if (!tesekkur.hidden) {
    form.reset();
    tesekkur.hidden = true;
  }
  form.hidden = false;
  hataMesaj("");
  document.getElementById("hata-gonder").disabled = false;
  document.getElementById("hata-bolum").value = hataBolumuTahmin();
  dlg.showModal();
  document.getElementById("hata-metin").focus();
}

/** Üst bara "🐞 Hata bildir" düğmesini ekler ve pencerenin olaylarını bağlar (yalnız bayrak açıkken çağrılır). */
function hataBildirKur() {
  const dlg = document.getElementById("hata-dialog");
  const kilavuz = document.getElementById("kilavuz-ac");
  if (!dlg || !kilavuz || document.getElementById("hata-ac")) return;
  const form = document.getElementById("hata-form");
  const tesekkur = document.getElementById("hata-tesekkur");
  const bolum = document.getElementById("hata-bolum");
  const metin = document.getElementById("hata-metin");
  const web = document.getElementById("hata-web");
  const gonderBtn = document.getElementById("hata-gonder");

  const btn = el("button", "sifirla-btn hata-btn", "🐞 Hata bildir");
  btn.id = "hata-ac";
  btn.type = "button";
  btn.title = "Yanlış bir bilgi ya da çalışmayan bir şey mi gördün? Bize bildir";
  btn.addEventListener("click", hataBildirAc);
  kilavuz.parentNode.insertBefore(btn, kilavuz);

  // Escape yalnız bu pencereyi kapatsın (doğal davranış); arkadaki okuma paneli de kapanmasın
  dlg.addEventListener("keydown", (e) => { if (e.key === "Escape") e.stopPropagation(); });
  dlg.querySelectorAll("[data-hata-kapat]").forEach((b) => b.addEventListener("click", () => dlg.close()));
  metin.addEventListener("input", () => {
    if (metin.value.trim().length >= HATA_METIN_EN_AZ) hataMesaj("");
  });
  form.addEventListener("submit", async (e) => {
    e.preventDefault();
    if (gonderBtn.disabled) return;
    const yazi = metin.value.trim();
    if (yazi.length < HATA_METIN_EN_AZ) {
      hataMesaj(HATA_KISA_MESAJ);
      metin.focus();
      return;
    }
    gonderBtn.disabled = true;
    hataMesaj("");
    try {
      await api("/api/hata-bildir", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ bolum: bolum.value, sayfa: hataSayfasi(), metin: yazi, web: web.value }),
      }, 60000); // sunucudaki en kötü SMTP süresinden (5 sn bağlantı + ~8 komut × 5 sn) uzun: yinelenen bildirim olmasın
      form.hidden = true;
      tesekkur.hidden = false;
      tesekkur.querySelector("button").focus();
    } catch (h) {
      hataMesaj(h.message);
      gonderBtn.disabled = false;
    }
  });
}

/** Kılavuzdaki moda özgü paragraflar: sitede yerel-mod metni (rapor, AI değerlendirme) gizlenir, site metni açılır. */
function moduMetinleriUygula(site) {
  document.querySelectorAll("[data-yalniz-yerel]").forEach((e) => { e.hidden = site; });
  document.querySelectorAll("[data-yalniz-site]").forEach((e) => { e.hidden = !site; });
}

// ---------- karşılama görünümü (Faz 24) ----------
/** Başlangıç Kılavuzu'nu okuma panelinde açar (sol menü satırı ve karşılama kartı aynı yoldan). */
function baslangicKilavuzunuAc() {
  durum.okunanGorev = null; // göreve bağlı okuma değil ("Okudum" çıkmaz)
  kaynakDrawerYukle({ slug: "00-baslangic-kilavuzu", baslik: "Başlangıç Kılavuzu: 12 Haftada AI Çağı Yazılım Mimarı" });
}

/** "Bu sayfa nasıl kullanılır?" penceresini açar (üst bardaki düğme ve karşılamadaki bağlantı). */
function kilavuzPenceresiniAc() {
  const dlg = document.getElementById("kilavuz");
  if (dlg && !dlg.open) dlg.showModal();
}

/** Ziyaretçinin hiç ilerlemesi var mı: en az bir bitmiş görev ya da çözülmüş (geçilmemiş olsa da) bir quiz. */
function ilerlemeVar() {
  return (durum.ozetler || []).some((h) => h.tamamlananGorev > 0 || h.sonQuizPuan != null);
}

/** Kaldığın yer: bitmemiş ilk hafta ("bitti" kilidin kuralıyla aynı: haftaTamamMi). Hepsi bittiyse son hafta. */
function devamHaftasi() {
  const sirali = [...(durum.ozetler || [])].sort((a, b) => a.no - b.no);
  const ilk = sirali.find((h) => !haftaTamamMi(h));
  return ilk ? ilk.no : (sirali.length ? sirali[sirali.length - 1].no : 1);
}

/** Karşılama düğmesi başka görünüm çizince düğme silinir ve odak body'ye düşer (klavye kullanıcısı yerini kaybeder):
 *  odak kaybolduysa yeni görünümün başlığına taşınır. Odak bir yerdeyse (ör. açılan çekmece) dokunulmaz. */
function gecisteOdakKoru(fn) {
  return async () => {
    await fn();
    const aktif = document.activeElement;
    if (aktif && aktif !== document.body) return;
    const h = document.querySelector("#hafta-paneli h2");
    if (h) { h.tabIndex = -1; h.focus(); }
  };
}

/** Karşılama kartı: başlık + metin + tek düğme. Kartın tamamı değil yalnız düğme tıklanır (gerçek düğme). */
function karsilamaKarti(baslik, metin, dugmeMetni, tikla) {
  const kart = el("article", "karsilama-kart");
  kart.append(el("h4", "karsilama-kart-baslik", baslik), el("p", "karsilama-kart-metin", metin));
  const b = dugme("karsilama-kart-btn", dugmeMetni);
  b.addEventListener("click", gecisteOdakKoru(tikla));
  kart.appendChild(b);
  return kart;
}

/** Karşılama görünümü (orta panel): ilerlemesi olmayan ziyaretçinin açılışı ve sol menüdeki "Ana sayfa".
 *  Moda özgü satırlar durum.site'a göre hiç çizilmez (moduMetinleriUygula açılışta bir kez koşar, bu görünüm sonra
 *  çizilir). Yalnız el()/textContent; satır içi stil yok (CSP). */
function karsilamaCiz() {
  durum.gorunum = "karsilama";     // hiçbir hafta aktif değil; sol menüde "Ana sayfa" aktif
  analitikSayfa("Ana sayfa", "/");
  haritaCiz();
  const gb = document.getElementById("gorev-bar");
  if (gb) gb.hidden = true;

  const panel = document.getElementById("hafta-paneli");
  panel.innerHTML = "";
  const wrap = el("section", "karsilama");
  wrap.setAttribute("aria-labelledby", "karsilama-baslik");
  const baslik = el("h2", "karsilama-baslik", "SokratAI'ye hoş geldin");
  baslik.id = "karsilama-baslik";
  wrap.append(baslik,
      el("p", "karsilama-giris", "Yapay zekâ kod yazmayı ucuzlattı. Değerli olan artık neyin, neden ve hangi bedelle "
          + "yazılacağına karar vermek, sonra da doğru yazıldığından emin olmak. Bu site o tarafı Türkçe ve adım adım "
          + "öğrenmen için var: 12 haftalık bir program, günde yirmi dakika kadar."),
      el("p", "karsilama-giris", durum.site
          ? "Hesap açman gerekmez. İlerlemen bu tarayıcıya bağlı olarak saklanır; istediğin zaman bırakır, kaldığın "
            + "yerden devam edersin."
          : "İlerlemen kaydedilir; istediğin zaman bırakır, kaldığın yerden devam edersin."));

  // Ana kart: Başlangıç Kılavuzu (görsel olarak baskın)
  const ana = el("div", "karsilama-ana");
  ana.append(el("p", "karsilama-etiket", "Önce bunu oku"), el("h3", "karsilama-ana-baslik", "Başlangıç Kılavuzu"),
      el("p", "karsilama-ana-metin", "Bu 12 haftada nereye gideceğini, neden tam bu sırayla gittiğini ve bir günün "
          + "nasıl geçtiğini anlatır. Yaklaşık 15 dakika."));
  const eylem = el("div", "karsilama-eylem");
  const kilavuzBtn = dugme("btn karsilama-kilavuz-btn", "Kılavuzu aç");
  kilavuzBtn.addEventListener("click", baslangicKilavuzunuAc);
  // İlerleme varsa (sol menüdeki "Ana sayfa"dan dönen ziyaretçi) ikincil bağlantı kaldığı haftaya götürür
  const hafta = ilerlemeVar() ? devamHaftasi() : 1;
  const haftaBtn = dugme("karsilama-bag karsilama-hafta-btn",
      ilerlemeVar() ? `Hafta ${hafta} ile devam et` : "Hafta 1'e geç");
  haftaBtn.addEventListener("click", gecisteOdakKoru(() => haftaSec(hafta)));
  eylem.append(kilavuzBtn, haftaBtn);
  ana.appendChild(eylem);
  wrap.appendChild(ana);

  // Sırasız bölümler: kilitsiz, istendiği an açılır
  const bolumBaslik = el("h3", "karsilama-bolum-baslik", "İstediğin zaman, sırasız");
  bolumBaslik.id = "karsilama-sirasiz";
  const kartlar = el("div", "karsilama-kartlar");
  kartlar.setAttribute("role", "group");
  kartlar.setAttribute("aria-labelledby", "karsilama-sirasiz");
  kartlar.appendChild(karsilamaKarti("Prompt Atölyesi", "Yapay zekâya iş yaptırma tekniklerini deneyerek öğren. "
      + "Kilit yok, istediğin alıştırmadan başla.", "Atölyeyi aç", atolyeAc));
  if (kutuphaneVar()) {
    kartlar.appendChild(karsilamaKarti(kutuphaneBasligi(), "Mimari, veri, teslimat ve güvenlik üzerine Türkçe "
        + "metinler, konu konu ayrılmış. Merak ettiğin konuyu aç, oku.", "Kütüphaneyi aç", kutuphaneAc));
  }
  if (Array.isArray(durum.temelAlanlar) && durum.temelAlanlar.length > 0) { // Faz 25.6: sunucuda bölüm varsa
    kartlar.appendChild(karsilamaKarti("Yazılım Temelleri", "Java, Spring, mikroservis, sistem tasarımı ve test "
        + "temelleri. Her konu bir anlatımla başlar, çözümlü sorularla biter.", "Temellere git", () => {
      return temelAlanSec(durum.temelAlanlar[0].slug);
    }));
  }
  if (durum.mulakatEtkin) { // modül kapalıysa kart hiç çizilmez (ADR-0011)
    kartlar.appendChild(karsilamaKarti("Mülakat Hazırlığı", "Kademe kademe çoktan seçmeli sorular. Konu anlatımını "
        + "oku, soruları çöz; doğru cevapların birikir ve takip edilir.", "Mülakata git", () => {
      const ilk = Array.isArray(durum.mulakatAlanlar) ? durum.mulakatAlanlar[0] : null;
      if (ilk && window.mulakatAlanSec) mulakatAlanSec(ilk.slug); // mulakat.js yüklendiyse (tık anında hazır)
    }));
  }
  wrap.append(bolumBaslik, kartlar);

  // Alt satır: AI öğretmen notu + kullanım penceresi (+ sitede Hakkında)
  const alt = el("div", "karsilama-alt");
  alt.appendChild(el("p", "karsilama-alt-metin", durum.site
      ? "Sağdaki AI öğretmen isteğe bağlı. Cevabı hemen vermez, soru sorarak düşündürür. Kendi OpenRouter "
        + "anahtarınla bağlanırsın; anahtar eklemesen de program eksiksiz çalışır."
      : "Sağdaki AI öğretmen cevabı hemen vermez, soru sorarak düşündürür."));
  const baglar = el("p", "karsilama-alt-baglar");
  const nasil = dugme("karsilama-bag karsilama-nasil-btn", "Ekran nasıl kullanılır?");
  nasil.addEventListener("click", kilavuzPenceresiniAc);
  baglar.appendChild(nasil);
  if (durum.site) { // /hakkinda yalnız site profilinde var
    const ayrac = el("span", "karsilama-ayrac", "·");
    ayrac.setAttribute("aria-hidden", "true");
    const hakkinda = el("a", "karsilama-bag", "Hakkında");
    hakkinda.href = "/hakkinda";
    baglar.append(ayrac, hakkinda);
  }
  alt.appendChild(baglar);
  wrap.appendChild(alt);
  panel.appendChild(wrap);
  window.scrollTo({ top: 0, behavior: "auto" });
}

/** Herkese açık JS'siz ders sayfalarından derin bağlantı (ADR-0020): {@code ?hafta=N[&gun=G]}. Yalnız 1-2 haneli
 *  tam sayı ve programda VAR olan hafta kabul edilir; değer DOM'a/metne yazılmaz, yalnız sayı olarak kullanılır.
 *  Geçersiz/eksik → null (kaldığın hafta açılır; derin bağla gelene karşılama gösterilmez). */
function derinBag() {
  try {
    const p = new URLSearchParams(window.location.search);
    const h = p.get("hafta");
    const g = p.get("gun");
    if (!h || !/^[0-9]{1,2}$/.test(h)) return null;
    const hafta = Number(h);
    if (!Array.isArray(durum.ozetler) || !durum.ozetler.some((o) => o.no === hafta)) return null;
    const gun = g && /^[0-9]{1,2}$/.test(g) ? Number(g) : null;
    return { hafta, gun };
  } catch (e) {
    return null;
  }
}

/** Derin bağla açılabilen görünümler (izin listesi): Prompt Atölyesi (Faz 17.4), Mimarın Kütüphanesi (Faz 16), Yazılım
 *  Temelleri (Faz 25.6; bölüm ve konu temelDerinBag'de, sunucudan gelen slug'larla doğrulanır). */
const DERIN_ALANLAR = ["atolye", "kutuphane", "temeller"];

/** Derin bağla açılacak görünüm: {@code ?alan=atolye|kutuphane|temeller} (/dersler, /kutuphane, /temeller). Yalnız
 *  izin listesindeki değer kabul edilir; değer DOM'a/metne yazılmaz. Bilinmeyen/eksik → null. */
function derinAlan() {
  try {
    const alan = new URLSearchParams(window.location.search).get("alan");
    return DERIN_ALANLAR.includes(alan) ? alan : null;
  } catch (e) {
    return null;
  }
}

/** Görüntülenen haftanın günü açık değilse açar (gün başlığı tıklaması: kilitli gün açılmaz) ve ekrana getirir. */
function gunuAc(gunNo) {
  const gunEl = document.querySelector(`.day[data-gun="${Number(gunNo)}"]`);
  const bas = gunEl ? gunEl.querySelector(".day-head") : null;
  if (!bas) return;
  if (!gunEl.classList.contains("open")) bas.click();
  bas.scrollIntoView({ block: "nearest" });
}

/** Özellik bayrakları (ADR-0011) — tek istek, app.js ve mulakat.js aynı Promise'i bekler.
 *  Hata durumunda güvenli varsayılan: mülakat KAPALI. */
const ozellikler = api("/api/ozellikler").catch(() => ({ mulakat: false }));

(async function basla() {
  try {
    const oz = await ozellikler;
    analitikBaslat(oz.gaOlcumKimligi); // analitik bölümü (ADR-0019): kimlik yoksa hiçbir şey yüklenmez/gönderilmez
    durum.mulakatEtkin = !!oz.mulakat;
    durum.site = !!oz.site;
    durum.sunucuAi = !!oz.sunucuAi; // sitede hep false
    // "OpenRouter ile bağlan" dönüşü: anahtar kaydedilir (sohbet açılır) ya da hata gösterilir. Yarım dönüş ya da
    // özellikler alınamadığı için site bilinmiyorsa anahtar istenmez, kullanıcı yeniden denemeye çağrılır (sessiz değil).
    let oauthHata = null;
    if (oauthDonusu) {
      oauthHata = oauthDonusu.yarim || !durum.site ? OAUTH_YARIM : await oauthAnahtarAl(oauthDonusu);
    }
    durum.sohbetAcik = sohbetAcikHesapla();
    durum.kaynaklar = await api("/api/kaynaklar").catch(() => []);
    durum.kutuphane = await api("/api/kutuphane").catch(() => null); // Faz 16: menü satırı + arama türü
    durum.temelAlanlar = await api("/api/temeller").catch(() => []); // Faz 25.6: sol menü bölümü + arama + karşılama
    durum.temelSonuclar = temellerVar() ? await temelCevaplariYukle() : {}; // Faz 25.7: kayıtlı cevaplar
    await ozetYenile();
    aiPaneliKur(durum.site ? oauthHata : null);
    sifirlaButonuEkle();
    if (durum.site) ilerlemeKoduKur();
    durum.hataBildir = durum.site && oz.hataBildir === true;
    if (durum.hataBildir) hataBildirKur();
    const bag = derinBag(); // herkese açık ders sayfasından gelindiyse (?hafta=N&gun=G) o hafta/gün açılır
    if (bag) {
      await haftaSec(bag.hafta); // kilit mantığı aynen: kilitli hafta = yalnız önizleme
      if (bag.gun != null) {
        const gunEl = document.querySelector(`.day[data-gun="${bag.gun}"]`);
        const bas = gunEl ? gunEl.querySelector(".day-head") : null;
        if (bas && !gunEl.classList.contains("open")) bas.click(); // tıklama: kilitli gün açılmaz
      }
    } else if (derinAlan() === "atolye") {
      await atolyeAc(); // /dersler'deki "Prompt Atölyesi'ni aç" bağlantısı
    } else if (derinAlan() === "kutuphane") {
      await kutuphaneAc(); // /kutuphane'deki "Kütüphaneyi etkileşimli aç" bağlantısı
    } else if (derinAlan() === "temeller" && temelDerinBag()) {
      // /temeller sayfalarındaki "Uygulamada çalış" bağlantısı (?alan=temeller[&bolum=<alan>[&konu=<konu>]])
      const tb = temelDerinBag();
      await temelAlanSec(tb.alan, tb.konu);
    } else if (!DERIN_BAGLA_ACILDI && !ilerlemeVar()) {
      karsilamaCiz(); // Faz 24: hiç ilerlemesi olmayan, derin bağsız ziyaretçi karşılama görünümüyle açılır
    } else {
      // İlerlemesi olan ziyaretçi (ya da çözülemeyen derin bağ, OpenRouter dönüşü) kaldığı haftada açılır:
      // bitmemiş ilk hafta (devamHaftasi, haftaTamamMi kuralıyla; kilitli haftaya götürmez)
      await haftaSec(devamHaftasi());
    }
    // Açılış görünümü çizildikten SONRA: haftaSec sohbet geçmişini yüklerken paneli boşaltır, mesaj silinmesin
    if (oauthHata && !durum.site) mesajEkle("sistem", oauthHata); // anahtar kartı yok → panelde tek satır
  } catch (h) {
    document.getElementById("hafta-paneli").textContent = "Yüklenemedi: " + h.message;
  }
})();

// ---------- uygulama içi arama (Faz 17.4) ----------
// Sunucuya istek YOK: elde olan veride süzer. Kaynak metinleri (başlık + yazar), hafta başlıkları ve o an yüklü
// haftanın gün başlıkları. Harf katlaması aramaNormal'da (İ/I/ı/i ve işaretler eşlenir). Sonuç sayısı aria-live
// ile duyurulur; sonuçlar gerçek düğmedir (Tab/Enter), ok tuşları girdiyle sonuçlar arasında gezdirir.
const ARAMA_EN_COK = 12;

/** Arama katlaması (sorgu ve adaylar AYNI kuralla; OkumaYardimi.kimlik ile tutarlı): Türkçe küçük harf (İ → i),
 *  ı → i (yalnız tr küçük harf "AI"yı "aı" yapar, "ai" sorgusu kaçardı), işaretler atılır (ç → c, ğ → g, ö → o…). */
function aramaNormal(s) {
  return String(s == null ? "" : s).toLocaleLowerCase("tr").replace(/ı/g, "i").normalize("NFD").replace(/\p{M}+/gu, "");
}

function aramaAdaylari() {
  const l = [];
  // Mimarın Kütüphanesi üyesi (Faz 16) "kütüphane" türüyle listelenir
  (durum.kaynaklar || []).forEach((k) => l.push({ tur: kutuphaneUyesi(k.slug) ? "kütüphane" : "kaynak", ad: k.baslik,
    ek: k.yazar || "", ac: () => {
    durum.okunanGorev = null; // aramadan açılan okuma göreve bağlı değil ("Okudum" çıkmaz)
    kaynakDrawerYukle(k);
  } }));
  [...(durum.ozetler || [])].sort((a, b) => a.no - b.no).forEach((h) => l.push(
      { tur: "hafta", ad: "Hafta " + h.no + ": " + h.baslik, ek: "", ac: () => haftaSec(h.no) }));
  const d = durum.detay;
  if (d && Array.isArray(d.gunler)) {
    d.gunler.forEach((g) => l.push({ tur: "gün", ad: "Hafta " + d.no + " · Gün " + g.gun + ": " + g.baslik, ek: "",
      ac: async () => {
        if (durum.gorunum !== "program" || !durum.detay || durum.detay.no !== d.no) await haftaSec(d.no);
        gunuAc(g.gun);
      } }));
  }
  // Yazılım Temelleri konuları (Faz 25.6) EN SONDA: 240 konu bölüm adıyla da eşleşir, öne konsa sınırlı listede hafta
  // ve gün sonuçlarını dışarı iterdi. ek = bölüm adı; açınca o bölüm ve konu kartı açılır
  (durum.temelAlanlar || []).forEach((a) => (a.konular || []).forEach((k) => l.push({ tur: "temel", ad: k.baslik,
    ek: a.baslik, ac: () => temelAlanSec(a.slug, k.slug) })));
  return l;
}

function aramaCiz() {
  const girdi = document.getElementById("arama-girdi");
  const liste = document.getElementById("arama-sonuc");
  const bilgi = document.getElementById("arama-durum");
  const q = aramaNormal(girdi.value).trim();
  liste.innerHTML = "";
  if (q.length < 2) {
    liste.hidden = true;
    bilgi.textContent = "";
    return;
  }
  const bulunan = aramaAdaylari().filter((a) => aramaNormal(a.ad + " " + a.ek).includes(q));
  bulunan.slice(0, ARAMA_EN_COK).forEach((a) => {
    const b = dugme("arama-satir");
    b.append(el("span", "arama-tur mono", a.tur), el("span", "arama-ad", a.ad));
    if (a.ek) b.append(el("span", "arama-ek", a.ek));
    b.addEventListener("click", () => { a.ac(); });
    const li = el("li");
    li.appendChild(b);
    liste.appendChild(li);
  });
  liste.hidden = bulunan.length === 0;
  bilgi.textContent = bulunan.length === 0 ? "Sonuç yok."
      : bulunan.length > ARAMA_EN_COK ? `${bulunan.length} sonuç; ilk ${ARAMA_EN_COK} gösteriliyor.`
      : `${bulunan.length} sonuç.`;
}

(() => {
  const girdi = document.getElementById("arama-girdi");
  const liste = document.getElementById("arama-sonuc");
  if (!girdi || !liste) return;
  const dugmeler = () => [...liste.querySelectorAll("button.arama-satir")];
  girdi.addEventListener("input", aramaCiz);
  girdi.addEventListener("keydown", (e) => {
    if (e.key === "ArrowDown" && dugmeler().length) {
      e.preventDefault();
      dugmeler()[0].focus();
    } else if (e.key === "Enter" && dugmeler().length) {
      e.preventDefault();
      dugmeler()[0].click();
    } else if (e.key === "Escape" && girdi.value) {
      girdi.value = "";
      aramaCiz();
    }
  });
  liste.addEventListener("keydown", (e) => {
    const hepsi = dugmeler();
    const i = hepsi.indexOf(document.activeElement);
    if (i < 0) return;
    if (e.key === "ArrowDown" && i < hepsi.length - 1) { e.preventDefault(); hepsi[i + 1].focus(); }
    else if (e.key === "ArrowUp") { e.preventDefault(); (i > 0 ? hepsi[i - 1] : girdi).focus(); }
    else if (e.key === "Escape") { e.preventDefault(); girdi.focus(); }
  });
})();

// Kullanım kılavuzu penceresi: yalnız istenince açılır (üst bardaki düğme, karşılamadaki "Ekran nasıl kullanılır?").
// Faz 24'ten beri ilk ziyarette kendiliğinden AÇILMAZ; ilk ziyaretçiyi karşılama görünümü karşılar.
(() => {
  const dlg = document.getElementById('kilavuz');
  const ac = document.getElementById('kilavuz-ac');
  if (!dlg || !ac) return;
  ac.addEventListener('click', kilavuzPenceresiniAc);
  dlg.querySelectorAll('[data-kilavuz-kapat]').forEach((b) => b.addEventListener('click', () => dlg.close()));
  // Moda özgü paragraflar özellik bayrakları gelince seçilir (sitede rapor paragrafı görünmesin)
  ozellikler.then((oz) => moduMetinleriUygula(!!oz.site));
})();

// ≤ 1200 px'te sohbet paneli dersin altına düşer (Faz 17.2): sabit "AI Öğretmen" düğmesi panele götürür, paneldeki
// "Derse dön" geri getirir. Görünürlük yalnız CSS'te (≤ 1200 px); panel ekrandayken düğme gizlenir (girdiyi örtmesin).
(() => {
  const git = document.getElementById('ai-git');
  const don = document.getElementById('derse-don');
  const panel = document.querySelector('.chat-panel');
  const icerik = document.getElementById('icerik');
  if (!git || !don || !panel || !icerik) return;
  const azHareket = () => { try { return window.matchMedia('(prefers-reduced-motion: reduce)').matches; } catch (e) { return false; } };
  const kaydirVeOdakla = (hedef, odak) => {
    // yapışkan üst bar hedefin başını örtmesin: onun yüksekliği kadar yukarıda dur
    const ust = document.querySelector('header');
    const pay = (ust ? ust.getBoundingClientRect().height : 0) + 8;
    const y = Math.max(0, hedef.getBoundingClientRect().top + window.scrollY - pay);
    window.scrollTo({ top: y, behavior: azHareket() ? 'auto' : 'smooth' });
    odak.focus({ preventScroll: true });
  };
  git.addEventListener('click', () => {
    const girdi = document.getElementById('chat-girdi');
    const anahtar = document.getElementById('anahtar-girdi');
    const odak = girdi && !girdi.hidden && !girdi.disabled ? girdi : anahtar && anahtar.offsetParent ? anahtar : panel;
    kaydirVeOdakla(panel, odak);
  });
  don.addEventListener('click', () => kaydirVeOdakla(icerik, icerik));
  if ('IntersectionObserver' in window) {
    new IntersectionObserver((kayitlar) => {
      kayitlar.forEach((k) => git.classList.toggle('panel-gorunur', k.isIntersecting));
    }, { threshold: 0.25 }).observe(panel);
  }
})();
