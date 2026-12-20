# SECURITY.md

GymTracker is an Android app for workout tracking (package `com.luisnzx.gymtracker`),
currently version **3.10.0** (versionCode **45**) on branch `design/3.10`.

## Supported versions

| Version | Supported |
| --- | --- |
| 3.10.x | Yes |
| < 3.10 | No |

Only the latest release line receives security fixes. Older builds are unsupported.

## Reporting a vulnerability

Please do not open a public issue for security problems.

- Use the private vulnerability reporting option on
  <https://github.com/luisnzx/GymTracker/security/preferences>, or
- Email the maintainer through the GitHub profile
  (<https://github.com/luisnzx>) and state that it is a security report.

Include: what the issue is, the app version and device/OS, reproduction steps,
and the impact you observed. Please give a reasonable time (e.g. 90 days) before
publishing details, and let me know if you need a private channel.

This project has no paid security program or formal SLA; reports are handled
best-effort by the individual maintainer.

## Scope and design notes

- Local data is stored in Room on the device; Android backup is disabled
  (`allowBackup=false`).
- Optional Google/Firebase sync only uses an existing Firebase UID and never
  creates new server-side accounts. Firestore rules restrict reads/writes to the
  owner and gate health fields behind an explicit consent timestamp; see
  `firestore.rules` and `rules-tests/`.
- Voice model archives are extracted with path traversal and size limits
  (`ArchiveExtractor.kt`); the remote download is HTTPS-only, redirect-free and
  requires a pinned SHA-256 before extraction (disabled until a hash is pinned).
- No secrets are stored in the repository. Keystores and signing credentials are
  kept outside git.

## Dependency and build policy

- Dependencies are pinned in `app/build.gradle.kts`; Gradle/Kotlin/Compose/
  Firebase upgrades are deliberate, reviewed changes, not part of security patches.
- Builds are reproducible from source; release artifacts must be signed with the
  upload key (or Play App Signing), never the debug key.

## Contact

Security questions: GitHub issues for non-sensitive topics, private reporting for
vulnerabilities (see above). Privacy/data requests: see `privacy.html` and
`delete-account.html`.
