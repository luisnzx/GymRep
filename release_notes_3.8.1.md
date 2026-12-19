# GymTracker 3.8.1 — bugfixes

- Saving the profile no longer keeps the "Saving..." spinner forever: the local save completes first and the Google sync runs in the background with a 15 s timeout.
- Onboarding no longer blocks on the network: it saves the plan and leaves immediately, then syncs in the background.
- `onboardingCompleted` is now stored in the cloud profile and restored on first launch after reinstalling, so the plan questions are not asked again.
- On a fresh install with a Google account, the app pulls the cloud profile once before showing onboarding/home (with a 10 s timeout).
- Licenses are now shown in an in-app dialog (the web link was returning 404).
