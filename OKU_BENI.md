# EkipAkış: JUnit ve Mockito birim testleri

Bu ZIP yalnızca yeni test dosyalarını içerir. Mevcut proje dosyaları, yapılandırmalar ve şifreler pakette bulunmaz.

## Önceki paketten farkı
Test senaryoları korunarak kodlar daha okunaklı hale getirildi. Bu paket önceki test dosyalarının yerine kullanılabilir.

## Kurulum
1. Projeni yedekle.
2. ZIP'i geçici bir klasöre çıkart. Buradaki task-service, auth-service, workspace-service, status-service ve dashboard-service klasörlerini EkipAkış ana klasöründeki aynı isimli klasörlerle birleştir. Aynı isimli önceki test dosyaları varsa bu pakettekilerle değiştir; diğer proje dosyalarını silme.
3. IntelliJ'de Maven projelerini yenile.
4. Her test sınıfını IntelliJ'deki yeşil Run simgesiyle çalıştırabilir veya aşağıdaki komutları servislerin kendi klasöründe kullanabilirsin.

## Windows PowerShell komutları
Her bloğu o servisin klasörüne geçtikten sonra çalıştır:

    .\mvnw.cmd "-Dtest=AuthServiceTest" test
    .\mvnw.cmd "-Dtest=WorkspaceServiceTest" test
    .\mvnw.cmd "-Dtest=TaskServiceTest,TaskCommentServiceTest,TaskHistoryServiceTest" test
    .\mvnw.cmd "-Dtest=StatusServiceTest,BlockerServiceTest" test
    .\mvnw.cmd "-Dtest=DashboardServiceTest" test

Her satır sırasıyla auth-service, workspace-service, task-service, status-service, dashboard-service dizininde çalıştırılır. Maven Wrapper'ın ilk çalıştırmada Maven ve bağımlılıkları indirmesi gerekebilir.

## Kapsam ve sınırlar
Kimlik doğrulama, workspace sahiplik/üyelik, görev oluşturma ve durum değişikliği, yorum ve geçmiş, çalışma durumu, engel yönetimi ve dashboard hesaplamalarına yönelik olumlu/olumsuz senaryolar vardır. Bu paket API gateway için özel birim testi içermez; tüm kod satırları veya bütün olası senaryolar kapsanmış değildir. Doğrulama anotasyonları, gerçek HTTP, PostgreSQL, arayüz, CI/CD ve entegrasyon testleri bu paketin kapsamında değildir.

Yalnızca listelenen birim testleri seçildiğinde veri tabanı ve diğer servislerin çalışması gerekmez. Parametresiz `mvn test` mevcut Spring context testlerini de çalıştırır ve bunlar başka ortam ayarları gerektirebilir.

Testler bu paketi hazırlayan ortamda çalıştırılamadı: Maven kurulu değildi ve Maven Wrapper gerekli Maven sürümünü internet kısıtlaması nedeniyle indiremedi. IntelliJ'de çalıştırıp hataları kontrol edin.
