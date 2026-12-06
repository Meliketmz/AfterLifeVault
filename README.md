# AfterLifeVault
Secure Digital Legacy and Emergency Access System

## Android HTTPS bağlantı kontrolü

Doğrulanmış backend adreslerini Gradle kullanıcı ayarlarında (`~/.gradle/gradle.properties`)
veya derleme sırasında `-P` ile yapılandırın. Adresler yalnızca HTTPS şeması,
sunucu adı ve varsa port içerir. Boş bırakıldığında uygulama ağ kontrolünü atlar.

| Derleme | Gradle ayarı |
|---|---|
| Debug | `afterlifeDevApiBaseUrl` |
| Release | `afterlifeReleaseApiBaseUrl` |

Debug APK’yı cihaz veya emülatöre yükledikten sonra isteğe bağlı kontrolü
ADB üzerinden tetikleyin. Olağan uygulama açılışı bir ağ isteği başlatmaz.

```bash
adb shell am start --activity-single-top -n com.afterlifevault.app/.MainActivity -a com.afterlifevault.app.CHECK_BACKEND_HEALTH
adb logcat -d -s AfterLifeHealth:I
```

Kontrol yalnızca `GET /health` çağrısını yapar. `Healthy`, `200` yanıtında
`{"status":"ok"}` görüldüğünü belirtir. Log ayrıca adresin yapılandırılmadığını,
zaman aşımını, bağlantı hatasını, HTTP durumunu veya beklenmeyen yanıtı gösterir.
