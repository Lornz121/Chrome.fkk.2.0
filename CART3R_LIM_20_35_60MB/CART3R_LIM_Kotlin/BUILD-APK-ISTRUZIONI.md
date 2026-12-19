# CART3R.LIM — generazione APK installabile

## Generazione automatica con GitHub Actions

1. Crea un repository GitHub e carica il contenuto di questa cartella (inclusa la cartella `.github`).
2. Apri **Actions**.
3. Seleziona **Build CART3R.LIM APKs** e premi **Run workflow**.
4. Attendi il completamento del workflow.
5. Scarica l'artefatto **CART3R-LIM-APKs**.
6. Estrai e installa `CART3R_LIM_INSTALLABILE_DEBUG.apk` sul dispositivo Android.

L'APK Debug è firmato automaticamente con una chiave di test generata dagli strumenti Android, quindi è installabile senza creare una keystore personale. Per aggiornare un'installazione esistente firmata con un'altra chiave potrebbe essere necessario disinstallare prima la versione precedente.

## Build locale con Android Studio

Apri questa cartella in Android Studio, attendi la sincronizzazione Gradle e scegli **Build → Build Bundle(s) / APK(s) → Build APK(s)**. Il file generato si trova in `app/build/outputs/apk/debug/`.

## Compatibilità

- Application ID: `com.cart3r.lim`
- Android minimo: 9 (API 28), quindi compatibile con Android 11
- Compile SDK: 35
- Target SDK: 28
- Gradle: 8.9
- JDK: 17

Il test prestazionale non parte automaticamente: si avvia dall'interfaccia e si arresta con il pulsante dedicato. Non è previsto un timer automatico di 15 secondi. Il carico resta deliberatamente contenuto (un worker, intervalli attivi/riposo e massimo 8 MiB allocati).
