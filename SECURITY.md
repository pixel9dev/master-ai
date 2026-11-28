# Security & DPDP Privacy Controls

## Mobile & Network Hardening
- **HTTPS-Only Network Policy**: `android:usesCleartextTraffic="false"` paired with `androidApp/src/main/res/xml/network_security_config.xml` (`cleartextTrafficPermitted="false"`).
- **Backup Hardening**: `android:allowBackup="false"` prevents `adb backup` extraction of local `SharedPreferences`.
- **Strict External URL Sanitization**: `UrlSecurity.isSafeHttpsUrl()` validates every external link ingested from Hugging Face / Hacker News APIs and re-validates prior to opening OS intents (`https://` with valid host, rejecting `http://`, `javascript:`, `file://`, `content://`, `intent://`, and userinfo `@` spoofing).
- **Input Size & ReDoS Protection**: `PiiGuardrailEngine.inspect()` caps untrusted prompt payloads at 8,000 characters and uses bounded linear regex patterns.
- **Persistence Integrity**: `ProgressStore.sanitize()` validates and clamps XP, streak counts, and quiz score bounds when reading local storage.
- **Release R8 / ProGuard Hardening**: Release builds enable `isMinifyEnabled = true`, `isShrinkResources = true`, and strip `Log.v` / `Log.d` calls.
- **Zero Proprietary Secrets**: Public repository contains no ad SDK credentials, service configuration files, or company telemetry identifiers.
