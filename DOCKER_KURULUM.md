# EkipAkış – Docker kurulumu

Bu paket, daha önce gönderilen EkipAkış proje ZIP'i ve hazırlanan birim/entegrasyon testleri temel alınarak hazırlanmıştır. ZIP yalnızca eklenecek ve değiştirilecek dosyaları içerir. Önceden eklediğiniz test dosyaları projede bulunmalıdır.

## 1. Dosyaları projeye ekle

1. Projeyi yedekleyin.
2. ZIP'i açın ve içindeki klasörleri proje ana dizinindeki aynı isimli klasörlerle birleştirin.
3. Windows aynı isimli dosyaları sorarsa, dosyaları kontrol ettikten sonra bu pakettekilerle değiştirin. Özellikle beş `*Client.java` dosyası ve beş entegrasyon testi dosyası daha önce paylaşılan proje sürümüne göre düzenlenmiştir; dosyalarda sonradan yaptığınız değişiklikler varsa önce karşılaştırın.
4. Proje ana klasöründe `compose.yaml`, `.env.example` ve `docker/postgres/init.sql` görünmelidir. Gizli dosyalar görüntülenmiyorsa Explorer'da gizli dosyaları gösterin.

## 2. Docker Desktop ve ortam ayarları

Windows'ta Docker Desktop'ı çalıştırın. IntelliJ terminalinde proje ana klasörüne geçin:

    docker --version
    docker compose version
    docker info

`.env.example` dosyasının kopyasını `.env` ismiyle oluşturun:

    Copy-Item .env.example .env

`.env` içindeki değerler yalnızca yerel geliştirme örneğidir. PostgreSQL şifresi ve en az 32 baytlık JWT anahtarını kendi yerel ortamınıza göre belirleyin. Aynı JWT anahtarını Compose hem Auth hem Gateway'e iletir. `.env` GitHub'a yüklenmemelidir; paket içindeki kök `.gitignore` bu dosyayı hariç tutar. Anahtarları kimseyle paylaşmayın.

`.env` dosyasını volume oluşturulduktan sonra değiştirirseniz PostgreSQL'deki mevcut kullanıcı şifresi otomatik değiştirilmez.

## 3. Uygulamayı çalıştır

    docker compose config -q
    docker compose up -d --build
    docker compose ps

İlk açılış Maven ve npm bağımlılıklarını ve Docker imajlarını indirir; uzun sürebilir. `docker compose ps` çıktısı uygulama servislerinin çalıştığını gösterir fakat bütün Spring servislerinin istek almaya hazır olduğunu tek başına garanti etmez. Servis loglarını inceleyin:

    docker compose logs --tail 100 auth-service workspace-service task-service status-service dashboard-service api-gateway frontend

Tarayıcı: http://localhost:5173
API Gateway: http://localhost:8080

Bu PostgreSQL, bilgisayarınızın mevcut PostgreSQL kurulumundan ayrıdır. Bilgisayardan bağlanmak isterseniz adres `localhost:5433`; konteynerler arası adres `postgres:5432`'dir. Yeni, boş veritabanları kullanılır; mevcut yerel kullanıcılar otomatik taşınmaz. Frontend'den yeniden kayıt oluşturun.

Normalde yalnızca frontend, gateway ve PostgreSQL hosta port açar. Servisler Compose ağı içinde adlarıyla haberleşir. Gateway Docker profiliyle açılır; IntelliJ üzerinden normal çalıştırmada eski localhost adresleri varsayılan kalır.

## 4. Docker içinde testleri çalıştır

Daha önce verilen sade birim testleri ve entegrasyon testleri proje klasörlerine eklenmiş olmalıdır. Testleri proje ana dizininden tek tek çalıştırın:

    docker compose --profile test run --rm --build auth-tests
    docker compose --profile test run --rm --build workspace-tests
    docker compose --profile test run --rm --build task-tests
    docker compose --profile test run --rm --build status-tests
    docker compose --profile test run --rm --build dashboard-tests

Her komutun sonunda `BUILD SUCCESS` ve test sayısını kontrol edin. Testler seçili birim testleri ve PostgreSQL/HTTP entegrasyon testlerini çalıştırır. Test raporları her servisin `target/surefire-reports` klasörüne yazılır.

Test servisleri, aynı PostgreSQL konteyneri içinde `ekipakis_auth_test`, `ekipakis_workspace_test`, `ekipakis_task_test`, `ekipakis_status_test` adlı ayrı veritabanlarını kullanır. Mevcut test sınıflarında `TEST_DATABASE_URL` tanımlanmazsa yerel `localhost:5432` varsayılanı korunur.

Bu komutlar gerçek Workspace Service gerektiren `TaskWorkspaceIntegrationTest` sınıfını çalıştırmaz; o testin ayrı hazırlık ve ortam değişkenleri gerekir. Bu nedenle gerçek servisler arası testin de başarıyla çalıştığını varsaymayın. Docker testlerinde Task ve Status'un WorkspaceClient bağımlılığı, Dashboard'un dış istemcileri taklit edilir.

## 5. Durdurma ve veri

    docker compose down

Bu komut konteynerleri kapatır, veritabanı volume'ünü saklar. `docker compose down -v` volume'ü ve içindeki verileri siler; yalnızca verileri silmek istiyorsanız kullanın. PostgreSQL başlangıç SQL'i yalnızca yeni/boş volume ilk oluşturulduğunda çalışır. Önceden var olan bir volume'ü kullanıyorsanız yeni veritabanları otomatik oluşmayabilir.

## 6. Bu paketin sınırları

Docker imajı oluşturulurken testler çalıştırılmaz (`maven.test.skip=true`); testler yukarıdaki ayrı komutlarla çalıştırılır. Bu aşamada Jenkins pipeline veya otomatik deploy eklenmemiştir. Frontend, kolay yerel kurulum için Vite geliştirme sunucusu ile çalışır; bu yapı üretim dağıtımı değildir. Gateway ve servisler arası erişim/güvenlik ayarları da yerel geliştirme amaçlı değerlendirilmelidir.

Docker/Compose bu paketin hazırlandığı ortamda bulunmadığından imajlar oluşturulup çalıştırılarak doğrulanamamıştır. Compose YAML ve değiştirilmiş Java dosyaları söz dizimi açısından kontrol edilmiştir. Hata alırsanız ilgili servisin loglarını paylaşın.
