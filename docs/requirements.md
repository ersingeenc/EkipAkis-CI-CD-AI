# EkipAkış Fonksiyonel Gereksinimleri

## Kimlik Doğrulama
- Kullanıcı kayıt olabilmelidir.
- Aynı e-posta ile birden fazla hesap oluşturulamamalıdır.
- Kullanıcı doğru e-posta ve şifre ile giriş yapabilmelidir.
- Geçersiz giriş bilgileri reddedilmelidir.
- Korunan endpointlere JWT olmadan erişilememelidir.

## Yetkilendirme
- Sistemde YONETICI, TAKIM_LIDERI ve UYE rolleri bulunmalıdır.
- Normal üyeler görev oluşturamamalıdır.
- Normal üyeler sadece kendilerine atanan görevleri güncelleyebilmelidir.
- Kullanıcı üyesi olmadığı çalışma alanına erişememelidir.

## Workspace
- Yetkili kullanıcı workspace oluşturabilmelidir.
- Workspace sahibi otomatik olarak üye yapılmalıdır.
- Aynı kullanıcı workspace'e iki kez eklenememelidir.
- Workspace sahibi üyelikten çıkarılamamalıdır.

## Task
- Yetkili kullanıcı görev oluşturabilmelidir.
- Görev yalnızca workspace üyesine atanabilmelidir.
- Görev durumu güncellenebilmelidir.
- Görev durum değişiklikleri geçmişte saklanmalıdır.
- Kullanıcılar yetkili oldukları görevlere yorum yapabilmelidir.

## Status
- Kullanıcı günlük çalışma durumu paylaşabilmelidir.
- Aynı gün yapılan yeni paylaşım mevcut kaydı güncellemelidir.

## Blocker
- Kullanıcı karşılaştığı sorunları bildirebilmelidir.
- Blocker durumu güncellenebilmelidir.
- Çözülen blocker için çözülme tarihi kaydedilmelidir.

## Dashboard
- Toplam görev sayısı doğru hesaplanmalıdır.
- Görevler durumlarına göre sınıflandırılmalıdır.
- Workspace üye sayısı doğru gösterilmelidir.
- Açık blocker sayısı doğru hesaplanmalıdır.