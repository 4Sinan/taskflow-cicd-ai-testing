# TaskFlow - Görev ve Süreç Yönetim Sistemi

Java (Spring Boot) ile yazılmış bir görev takip uygulaması ve CI/CD projesi.

## Özellikler
- Görev ekleme, listeleme ve silme
- Durum akışı: YAPILACAK -> DEVAM EDIYOR -> TAMAMLANDI
- H2 veritabanı (bellek içi, uygulama kapanınca veriler silinir)

## Çalıştırma
`./mvnw spring-boot:run` komutundan sonra http://localhost:8080

## Pipeline (GitHub Actions)
Bir aşama başarısız olursa sonraki aşamalar çalışmaz.

| Aşama | Açıklama |
|---|---|
| Build | Maven ile kod derlenir |
| Unit Test | JUnit ile görev kuralları |
| Integration Test | HTTP isteği, uygulama ve veritabanı birlikte |
| E2E Test | Selenium ile ekle, ilerlet, sil |
| AI Agent Test | Gemini senaryo üretir, uygulamada denenir, rapor oluşur |
| Deploy | Paketlenir, geçici test ortamında çalıştırılıp kontrol edilir |