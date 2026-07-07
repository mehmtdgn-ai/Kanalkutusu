# Kanal Kutusu — APK Derleme Rehberi

Bu klasör tam bir Android uygulaması kaynak kodudur. Android Studio kurmanıza
gerek yok — GitHub'ın ücretsiz derleme hizmetini kullanarak birkaç dakika
içinde gerçek bir **.apk** dosyası elde edebilirsiniz.

## 1. Adım — GitHub hesabı açın (yoksa)

https://github.com adresinden ücretsiz bir hesap oluşturun.

## 2. Adım — Yeni bir repo (depo) oluşturun

1. Sağ üstteki **+** işaretine basıp **New repository** seçin.
2. İsim verin (örn. `kanal-kutusu`), **Public** seçili kalsın, **Create repository**'e basın.

## 3. Adım — Bu klasördeki dosyaları yükleyin

1. Oluşturduğunuz reponun sayfasında **"uploading an existing file"** linkine
   tıklayın (veya **Add file → Upload files**).
2. Bu klasörün **içindeki her şeyi** (alt klasörler dahil: `app/`, `.github/`,
   `build.gradle`, `settings.gradle`, `gradle.properties`) sürükleyip bırakın.
   > Not: `.github` klasörü gizli göründüğü için dosya gezgininizde
   > görünmeyebilir — "gizli dosyaları göster" ayarını açın ya da klasörü
   > doğrudan tarayıcıya sürükleyin, tarayıcı içeriğini görür.
3. Alt kısımda **Commit changes**'e basın.

## 4. Adım — Derlemenin bitmesini bekleyin

1. Reponuzda üstteki **Actions** sekmesine gidin.
2. "APK Derle" adında bir çalışma göreceksiniz, üzerine tıklayın.
3. Yeşil tik ✅ görene kadar bekleyin (genelde 3-5 dakika sürer).

## 5. Adım — APK'yı indirin

1. Tamamlanan çalışmanın sayfasında en altta **Artifacts** bölümünde
   `kanal-kutusu-apk` yazan bir zip dosyası göreceksiniz, tıklayıp indirin.
2. İçinden çıkan `.apk` dosyasını Homatics Box'a aktarın (USB bellek, Google
   Drive, veya kutunun tarayıcısından indirme linki ile).

## 6. Adım — Homatics Box'a kurun

1. Kutuda **Ayarlar → Güvenlik** kısmından "Bilinmeyen kaynaklardan yükleme"
   (Install unknown apps) iznini, kullandığınız dosya yöneticisi/tarayıcı
   için açın.
2. İndirdiğiniz `.apk` dosyasına dosya yöneticisinden tıklayıp **Yükle**'ye
   basın.
3. Kurulum bitince "Kanal Kutusu" uygulaması TV ana ekranınızda görünecek.

---

### Bu uygulama neden web sürümünden daha iyi çalışır?

Web tarayıcısı sürümü, Xtream sunucunuz izin vermezse **CORS** kısıtlaması
yüzünden bağlanamayabiliyordu. Bu APK'nın içinde küçük bir yerel sunucu
(Kotlin ile yazılmış) çalışıyor; tüm istekleri o yapıyor ve tarayıcı
kısıtlamalarına tabi değil. Bu yüzden sunucunuzun CORS ayarı ne olursa olsun
çalışması beklenir.
