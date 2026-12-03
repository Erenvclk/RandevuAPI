# Randevu API

Java ve Spring Boot ile geliştirdiğim **randevu yönetimi REST API'si**. Berber, kuaför gibi hizmet işletmelerinin müşterilerini, hizmetlerini ve randevularını yönetir.

JWT ile giriş, rol bazlı yetkilendirme, çakışan randevu kontrolü, birim testleri ve Docker ile tek komutta kurulum içerir.

![Swagger arayüzü](docs/swagger.png)

## Özellikler

- **Kimlik doğrulama:** Kayıt ve giriş, **JWT** ile oturumsuz (stateless) yapı, şifreler **BCrypt** ile saklanır
- **Rol bazlı yetki:** `ADMIN` ve `MUSTERI`. Müşteri yalnızca kendi randevusunu yönetir, admin hepsini
- **Randevu kuralları:** Aynı saatte iki randevu alınamaz (çakışma kontrolü), bitiş zamanı hizmet süresinden otomatik hesaplanır
- **Katmanlı mimari:** Entity'ler dışarı açılmaz, istek ve cevaplar DTO (Java record) ile taşınır, dönüşümü mapper'lar yapar
- **Doğrulama ve hata yönetimi:** Bean Validation, merkezi hata yöneticisi, tutarlı hata yanıtları (400, 401, 403, 404, 409)
- **Swagger arayüzü:** Tüm endpoint'ler tarayıcıdan denenebilir
- **Birim testleri:** JUnit 5 + Mockito
- **Docker:** MySQL ve uygulama `docker compose` ile tek komutta ayağa kalkar

## Hızlı başlangıç (Docker)

Gerekli: [Docker Desktop](https://www.docker.com/products/docker-desktop/)

```bash
git clone https://github.com/Erenvclk/RandevuAPI.git
cd RandevuAPI
```

1. `.env.example` dosyasını **`.env`** adıyla kopyala ve değerleri doldur:

   | Değişken | Anlamı |
   |---|---|
   | `DB_SIFRE` | MySQL root şifresi |
   | `JWT_SECRET` | JWT imza anahtarı (uzun, rastgele bir metin) |
   | `ADMIN_SIFRE` | İlk admin hesabının şifresi |

2. Başlat:

   ```bash
   docker compose up -d --build
   ```

3. Tarayıcıda aç: **http://localhost:8080/swagger-ui/index.html**

Durdurmak için: `docker compose down` (veriyi de silmek için `docker compose down -v`)

İlk açılışta uygulama kendiliğinden bir **admin hesabı** (`admin@randevu.com`) ve 3 örnek hizmet oluşturur.

## Swagger'da giriş yapma

1. `POST /auth/giris` → **Try it out** → admin e-postası ve `ADMIN_SIFRE` ile **Execute**
2. Yanıttaki `token` değerini **tırnaksız** kopyala
3. Sağ üstte **Authorize** → token'ı yapıştır (başına `Bearer` yazma) → **Authorize**
4. Artık korumalı endpoint'leri deneyebilirsin

## Örnek istek (curl)

```bash
# 1) Giriş yap, token al
curl -X POST http://localhost:8080/auth/giris \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@randevu.com","sifre":"<ADMIN_SIFRE>"}'

# 2) Token ile hizmetleri listele
curl http://localhost:8080/hizmetler \
  -H "Authorization: Bearer <TOKEN>"
```

## API uç noktaları

| Metot | Yol | Yetki | Açıklama |
| --- | --- | --- | --- |
| POST | `/auth/kayit` | Herkes | Yeni müşteri kaydı |
| POST | `/auth/giris` | Herkes | Giriş, JWT döner |
| GET | `/profil` | Giriş yapmış | Giriş yapan kullanıcının bilgisi |
| GET | `/hizmetler`, `/hizmetler/{id}` | Giriş yapmış | Hizmetleri listele / getir |
| POST, PUT, DELETE | `/hizmetler`, `/hizmetler/{id}` | `ADMIN` | Hizmet ekle / güncelle / sil |
| GET | `/randevular` | Giriş yapmış | Randevuları listele (sayfalı: `?page=0&size=10`) |
| GET | `/randevular/{id}` | Giriş yapmış | Tek randevu |
| POST | `/randevular` | Giriş yapmış | Randevu oluştur |
| PUT | `/randevular/{id}` | Giriş yapmış | Randevu güncelle (müşteri yalnızca kendisininkini) |
| PATCH | `/randevular/{id}/iptal` | Giriş yapmış | Randevu iptal (müşteri yalnızca kendisininkini) |
| GET, POST, PUT, DELETE | `/musteriler`, `/musteriler/{id}` | `ADMIN` | Müşteri yönetimi |
| PATCH | `/musteriler/{id}/rol` | `ADMIN` | Rol değiştir |

Giriş yapmamış istek → **401**. Giriş yapmış ama yetkisi olmayan istek → **403**.

Tüm istek ve cevap örnekleri Swagger arayüzünde.

## Veri modeli

```mermaid
erDiagram
    MUSTERI ||--o{ RANDEVU : "alir"
    HIZMET  ||--o{ RANDEVU : "icerir"

    MUSTERI {
        Long id PK
        String ad
        String soyad
        String telefon
        String email "benzersiz"
        String sifre "BCrypt hash"
        Rol rol "ADMIN | MUSTERI"
    }
    HIZMET {
        Long id PK
        String ad
        Long sureDk
        BigDecimal fiyat
    }
    RANDEVU {
        Long id PK
        Long musteri_id FK
        Long hizmet_id FK
        LocalDateTime baslangic
        LocalDateTime bitis "baslangic + sureDk"
        RandevuDurumu durum "BEKLEMEDE | ONAYLANDI | IPTAL"
    }
```

Bir müşterinin birden çok randevusu olabilir. Bir hizmet birden çok randevuda yer alabilir. Her randevu tek müşteri ve tek hizmete bağlıdır.

## Mimari

```
HTTP isteği → JwtAuthFilter → controller → service → repository → MySQL
                                  ↑
                             DTO + mapper
```

| Paket | Görevi |
| --- | --- |
| `controller` | HTTP isteklerini karşılar, DTO alır ve döner |
| `service` | İş kuralları: çakışma kontrolü, sahiplik kontrolü, e-posta tekrarı |
| `repository` | Spring Data JPA ile veritabanı erişimi |
| `entity` | JPA entity'leri |
| `dto` | İstek ve cevap modelleri (Java record) |
| `mapper` | Entity ile DTO arasında dönüşüm |
| `enums` | Rol ve randevu durumu |
| `config` | Güvenlik, JWT filtresi, Swagger, başlangıç verisi |
| `exception` | Özel hatalar ve merkezi hata yönetimi |

## Teknolojiler

| Alan | Araç |
| --- | --- |
| Dil / Çatı | Java 25, Spring Boot 4.1.1 |
| Güvenlik | Spring Security, JWT (jjwt), BCrypt |
| Veri | Spring Data JPA, Hibernate, MySQL 8 |
| Doğrulama | Jakarta Bean Validation |
| Test | JUnit 5, Mockito |
| Dokümantasyon | springdoc-openapi (Swagger UI) |
| Paketleme | Maven (`mvnw`), Docker, Docker Compose |
| Diğer | Lombok |

## Testleri çalıştırma

```bash
./mvnw test -Dtest="RandevuServiceTest,RandevuHesapTest"
```

Servis katmanı Mockito ile test edilir: çakışma kuralı, sahiplik kuralı, admin yetkisi, bitiş zamanı hesabı.

Windows'ta `mvnw.cmd` kullan.

## Docker'sız çalıştırma (geliştirme)

Gerekli: JDK 25

1. Sadece MySQL'i aç: `docker compose up -d mysql` (bilgisayardan port **3307**)
2. `.env` içindeki `DB_URL` değerini `jdbc:mysql://localhost:3307/randevu_db?allowPublicKeyRetrieval=true&useSSL=false` yap
3. `.env` değişkenlerini ortama vererek başlat (VS Code'da `.vscode/launch.json` içindeki `envFile` ayarı bunu yapar)

## Güvenlik notları

- Şifre ve anahtarlar koda **yazılmaz**, ortam değişkenlerinden okunur
- `.env` dosyası `.gitignore`'dadır, depoya girmez
- Şifreler BCrypt ile hashlenir, JWT imzası sunucu anahtarıyla doğrulanır
- Yetki kontrolleri serviste yapılır, müşteri kimliği istemciden değil token'dan okunur


