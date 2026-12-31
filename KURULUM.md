# EkipAkış – Entegrasyon testleri

## İçindekiler

- AuthIntegrationTest: kayıt, giriş, tekrarlanan e-posta, yanlış şifre ve doğrulama.
- WorkspaceIntegrationTest: çalışma alanı oluşturma, sahibi ve üye kaydı, üye kontrolü ve hatalı istekler.
- TaskIntegrationTest: görev oluşturma, okuma, durum değiştirme, geçmiş kaydı ve hatalı istekler.
- StatusIntegrationTest: günlük durum oluşturma/güncelleme, engel oluşturma/çözme ve hatalı istekler.
- DashboardIntegrationTest: dashboard HTTP isteği, hesaplama ve erişim kontrolü.
- TaskWorkspaceIntegrationTest: Task Service içindeki WorkspaceClient ile gerçek Workspace Service arasında üyelik isteği.

## 1. Kurulum

1. ZIP dosyasını çıkarın.
2. İçindeki servis klasörlerini (`auth-service`, `workspace-service`, `task-service`, `status-service`, `dashboard-service`) projenizin ana klasöründeki aynı isimli klasörlerle birleştirin.
3. Önceki birim testi dosyalarını silmeyin. Bu pakette yalnızca yeni entegrasyon testleri vardır; pom.xml ve kaynak kodlar değiştirilmemiştir.
4. IntelliJ Maven panelinde projeleri yenileyin.

## 2. PostgreSQL hazırlığı

Projede daha önce oluşturulan `src/test/resources/application.properties` dosyaları kullanılır. Auth, workspace, task ve status servislerinin test dosyalarında test veri tabanı kullanıcı adını ve şifresini yerel kurulumunuza göre doğrulayın. Kullanıcı, ilgili test veritabanının `public` şemasında tablo oluşturma ve veri okuma/yazma yetkisine sahip olmalıdır.

Bu test sınıflarında JDBC adresleri yanlışlıkla normal veritabanına bağlanmamak için açık olarak şu veritabanlarına sabitlenmiştir:

- `localhost:5432/ekipakis_auth_test`
- `localhost:5432/ekipakis_workspace_test`
- `localhost:5432/ekipakis_task_test`
- `localhost:5432/ekipakis_status_test`

Bu veritabanları zaten mevcutsa yeniden oluşturmayın. PostgreSQL çalışır durumda olmalı. Farklı port kullanıyorsanız test sınıflarındaki adresleri de değiştirin. Testler kendi oluşturdukları kayıtları silmeye çalışır; test süreci zorla durdurulursa bunlar kalabilir. Mevcut test yapılandırmasındaki `spring.jpa.hibernate.ddl-auto=update` ayarı test şemasını değiştirebilir. Bu nedenle veritabanlarının yalnızca test amacıyla kullanıldığından emin olun.

## 3. Testleri çalıştırma

IntelliJ'de ilgili `*IntegrationTest` sınıfını açın ve sınıfın yanındaki yeşil Run düğmesine basın. Çalıştırmadan önce PostgreSQL açık olmalı.

Alternatif olarak proje ana klasöründe PowerShell açın ve sırayla çalıştırın:

    cd auth-service
    .\mvnw.cmd "-Dtest=AuthIntegrationTest" test
    cd ..\workspace-service
    .\mvnw.cmd "-Dtest=WorkspaceIntegrationTest" test
    cd ..\task-service
    .\mvnw.cmd "-Dtest=TaskIntegrationTest" test
    cd ..\status-service
    .\mvnw.cmd "-Dtest=StatusIntegrationTest" test
    cd ..\dashboard-service
    .\mvnw.cmd "-Dtest=DashboardIntegrationTest" test
    cd ..

İlk çalıştırmada Maven ve bağımlılıkların indirilmesi gerekebilir. Seçilen bu test sınıfları rastgele portta gerçek HTTP sunucusu açar. Test raporları ilgili servisin `target/surefire-reports` klasörüne yazılır.

## 4. Gerçek Task → Workspace iletişim testi

`TaskIntegrationTest` ve `StatusIntegrationTest` içindeki WorkspaceClient taklit edilir. Gerçek servisler arası bağlantı için aşağıdaki ek testi çalıştırın. Bu test varsayılan olarak atlanır; yalnızca `EKIPAKIS_WORKSPACE_TEST=true` tanımlandığında çalışır. Jenkins aşamasında atlanmış bir testi başarılı doğrulama saymayın.

1. 8082 portunda çalışan normal Workspace Service'i durdurun. Bu portu test için ayırın.
2. PostgreSQL açıkken, bir PowerShell terminalinde `workspace-service` klasörüne geçip Workspace Service'i yalnızca test ayarlarıyla başlatın:

    cd workspace-service
    .\mvnw.cmd spring-boot:run "-Dspring-boot.run.arguments=--spring.config.location=file:./src/test/resources/application.properties --server.port=8082"

Açılış mesajlarını ve kullanılan veritabanı ayarlarını kontrol edin: `ekipakis_workspace_test`. Gerçek/normal veritabanına bağlı bir servisi bu adımda kullanmayın.

3. İkinci bir PowerShell terminalinde aşağıdaki komutla test workspace'i oluşturun:

    $body = '{"name":"Baglanti Testi","description":"Test verisi","ownerId":717171}'
    $workspace = Invoke-RestMethod -Method Post -Uri 'http://localhost:8082/workspaces' -ContentType 'application/json; charset=utf-8' -Body $body
    $workspace.id

4. Aynı ikinci terminalde proje ana klasöründeki `task-service` klasörüne geçin ve değişkenleri ayarlayıp testi çalıştırın:

    $env:EKIPAKIS_WORKSPACE_TEST = 'true'
    $env:EKIPAKIS_WORKSPACE_ID = [string]$workspace.id
    $env:EKIPAKIS_MEMBER_ID = '717171'
    $env:EKIPAKIS_NON_MEMBER_ID = '818181'
    cd task-service
    .\mvnw.cmd "-Dtest=TaskWorkspaceIntegrationTest" test

Bu test Task Service'in gerçek `WorkspaceClient` sınıfını ve Workspace Service'in gerçek HTTP endpoint'ini kullanır. Üye için true, üye olmayan kullanıcı için false bekler. Task Service test veritabanına da erişebilmelidir. Testten sonra ilk terminalde Workspace Service'i Ctrl+C ile durdurun. Oluşturduğunuz bağlantı testi workspace kaydı test veritabanında kalır; ilgili kaydı ve üyeliğini daha sonra test veritabanından silebilirsiniz.

## 5. Kapsam ve sınırlamalar

Bu paket gönderilen proje ZIP'i temel alınarak hazırlandı; arada yapılan yeni değişiklikler yansıtılmamış olabilir. Gateway, bütün servisleri birlikte çalıştıran uçtan uca akış, Selenium ve CI/CD entegrasyonu bu paketin kapsamı dışındadır. Dashboard testinde diğer servisler taklit edilir; gerçek PostgreSQL kullanılmaz.

Testler hazırlanırken ortamdaki Maven ve bağımlılıklar indirilemediği ve PostgreSQL mevcut olmadığı için kodlar çalıştırılarak doğrulanamamıştır. İlk çalıştırmada hata alınırsa tam Maven veya IntelliJ hata çıktısıyla kontrol edilmesi gerekir.
