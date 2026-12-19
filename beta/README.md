# GymTracker beta — tester recruitment kit

Goal: 20–30 invited testers, 2 weeks of real use, feedback on the core loop (onboarding → log a session → see progress). Then grow to 100+ early users.

## 1. Who to ask (in order)
1. People you know who train: gym buddies, friends, colleagues. Ask for 10 min setup + 2 weeks, at least 3 logged sessions.
2. Trainers/physios/small gym owners: they can test as users and may spread it to clients. Ask before posting anywhere.
3. Local fitness communities: gym/training Facebook/WhatsApp groups, running/lifting clubs, Telegram/Discord communities. Read rules; ask an admin; no spam.
4. Earlier users of 3.2.1/3.8.x: they may need to uninstall/back up first (signing change). Tell them why.

## 2. Where to post (pick 2–3, not all)
- Your Discord/Telegram with a #beta channel.
- WhatsApp/Instagram status to your network.
- Local gym/fitness groups (with permission).
- Reddit/fitness communities only where self-promotion is allowed; read the rules first.
- A one-page landing page (see index.html) if you host it (GitHub Pages or a free host).

## 3. Short post (Spanish)
> Estoy probando GymTracker, una app para registrar entrenamientos y ver tu progreso. Busco 20–30 personas para probarla 2 semanas: crear cuenta, responder un plan rápido y registrar al menos 3 sesiones. Es gratuita y la idea es dar feedback directo. Si te interesa, escribe a [canal/formulario] y te paso el enlace. Android 8 o superior.

## 4. Short post (English)
> I'm testing GymTracker, a workout logging and progress app. I'm looking for 20–30 testers to use it for 2 weeks: create an account, answer a short plan, and log at least 3 sessions. Free, and the point is direct feedback. If you're interested, message [channel/form] and I'll send the link. Android 8+.

## 5. Sign-up form (create in Google Forms/Tally; keep it short)
- Name or nickname
- Email or Google account (for the invite)
- Country/city (optional)
- Android version/device (optional; ask after they express interest)
- What they train (gym, calisthenics, running, etc.)
- Are you willing to use it 2 weeks and log ~3 sessions? (yes/no)
- Consent to be contacted about the beta (yes)

Do not collect more personal data than needed; mention how to opt out.

## 6. Tester onboarding (send with the build)
1. Download the APK from the link/landing page.
2. Android: Settings → Apps/Security → allow installing unknown apps for your browser/file manager, then open the APK.
3. Play Protect may warn; only continue if you got the APK from the official link. Check the SHA-256 if provided.
4. Open the app, create an account (email or Google), answer the short plan.
5. Log one real workout (even one exercise/set) to activate it.
6. Use it for 2 weeks; aim for 3 sessions. Back up if you change phones.
7. Feedback: use the form/issue channel with device, Android version, build, what you did, what happened, what you expected, screenshot (no personal data).

## 7. Tracking (simple sheet)
Columns: name/contact, date invited, channel, build sent, installed (yes/no), first workout logged (date), sessions (count), feedback received, issues, status (active/passive/stopped), notes.
Weekly: review activation and retention, fix the top 1–3 issues, send the next build/notes.

## 8. Play in mind
- Use one upload key for beta builds and the future Play AAB; don't use debug builds for broad distribution. A signed build is better before you invite 20+ people.
- Later, Play App Signing means Play installs won't update over sideloaded beta APKs; testers may need uninstall/reinstall with a backup.
- Keep privacy/terms live and disclose any crash/analytics tooling before Play.
- Keep the package ID and versionCode rules; versionCode must increase every build.

## 9. What I need from you to tailor this
- City/area and language(s) for recruitment.
- Which channels you actually have (Discord/Telegram/WhatsApp/Instagram/groups).
- Whether you want a new upload key or will provide the existing one (for a proper signed beta build).