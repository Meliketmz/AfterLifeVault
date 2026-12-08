# AfterLife Vault — Android geliştirme

Depo: https://github.com/Meliketmz/AfterLifeVault

Dal: `feature/shared-app-state`

```powershell
git clone --branch feature/shared-app-state https://github.com/Meliketmz/AfterLifeVault.git
Set-Location AfterLifeVault
git pull --ff-only origin feature/shared-app-state
```

Android Studio'da bu klasörü açın. Gradle JDK olarak Eclipse Adoptium JDK 17, SDK Manager'da Android SDK Platform 35 ve Platform-Tools kullanın. En az API 26 gerekir. Cihaz provası için API 35 emülatör önerilir. Gradle eşitlemesinden sonra **app** yapılandırmasını seçip Run'a basın.

```powershell
.\gradlew.bat assembleDebug testDebugUnitTest
```

Debug API adresini Gradle özelliği `afterlifeDevApiBaseUrl` ile, yayın adresini ayrı olarak `afterlifeReleaseApiBaseUrl` ile seçin. Adres yalnızca HTTPS origin içermelidir. Emülatör için izole yerel HTTPS provası ve sertifika kurulumu backend deposundaki [README_VAULT_TESTS.md](https://github.com/Meliketmz/AfterLifeVault-Backend/blob/feature/auth-jwt/README_VAULT_TESTS.md) dosyasında açıklanır. ADB reverse ile eşlenen test portu için emülatör adresi `https://127.0.0.1:<test-portu>` olur. Sistem veya test uygulaması sertifikaya güvenmelidir.

Yerel demo ve simülasyon e-posta göndermez ve sunucuda yetki oluşturmaz. Cihazdaki şifreli emanet kayıtları ve yerel alıcı taslakları aynı hesap ve origin ile açılır. Medya ve belge ekleri özgün dosyaya bağlıdır. Gerçek hesap, vekil, alıcı ve aktiflik işlemleri backend sürümünün desteklediği API'lere bağlıdır. Gizli üretim bilgisi kullanmadan çalışmak için backend'i izole geliştirme veritabanıyla başlatın.
