# On-device language review — reviewer guide

_Companion to `docs/12_LOCALIZATION.md` §3 and `l10n/docs/HANDOFF.md`. This is the guide that ships
with the **Aspen — Language Review** APK, so a native-speaker, ED-informed reviewer can read every
translated surface in the running app instead of reading CSV rows out of context._

---

## What this build is

A **non-production** build of Aspen, signed only so Android will install it. It is:

- **`app.aspen.android.langreview`**, labelled **"Aspen — Language Review"** — a separate app from
  any real Aspen install, so both can sit on one device without touching each other's data.
- **Fully offline.** It carries no server URL at all: no account, no cloud AI, no network calls.
  Everything is local to the device.
- **Compiled with the review tooling included**, so companion lines and notification phrasing —
  copy a normal build only shows on its own schedule — can be read on demand in any language.

## What this build is **not**

It is not a preview of the finished app and must not be used as a real support tool.

- **The crisis contacts are inert placeholders.** Every contact value in the shipped app is the
  literal placeholder `TODO-VERIFY`, and the safety screen deliberately renders such contacts as
  **non-tappable**. You will see organisation names, contact labels and notes — which is what needs
  reviewing — but no phone numbers or links, and nothing will dial. That is by design
  (`CLAUDE.md` #7): unverified crisis details cannot ship, so none are compiled in.
- **The translations are unreviewed drafts.** That is the point of this pass. Sensitive rows are
  currently tagged `reviewer=DEBUG-ONLY-UNREVIEWED` — a synthetic marker, not a real sign-off.
- **The companion lines are `PROVISIONAL`**, pending advisor sign-off.

---

## How to review one language

The app starts in English on a clean install. For each language:

1. **Settings → Language** — pick the language. The whole UI switches immediately, RTL included
   (Urdu and Arabic lay out right-to-left).
2. **Settings → revisit the questions** — walk the onboarding questionnaire again in that language.
3. Walk the surfaces in the table below.
4. When you want a genuinely clean run for the next language, use the reset in step 5 of the table.

You do not need to uninstall between languages.

## Where each translated surface lives

| Surface | How to reach it |
| --- | --- |
| Onboarding questionnaire | Settings → revisit the questions (or a fresh first run) |
| Home / navigation | The bottom bar tabs |
| Hard-moment tools | Calm tab → the five tools (breathe, 5-4-3-2-1, ride the urge, write it down, reach someone) |
| Reflection / private writing | Calm tab → write it down |
| Qualitative logging | The logging tab |
| Safety & crisis copy | Calm tab → reach someone (≤2 taps from anywhere) |
| Companion presence + species | Settings → the companion rows |
| Check-in notification opt-in | Settings → the notifications row |
| AI consent + reflection copy | Settings → the AI rows |
| Delete-everything copy | Settings → delete everything (confirm dialog only — you can cancel) |
| **Companion lines + notification phrasing** | Settings → **Companion preview (debug)** → cycle the *moment* chips. `NOTIFICATION_PHRASING` holds the check-in notification wording. Tap the line card to cycle variants. |
| **Reset to first run** | Settings → Companion preview (debug) → **Start over** |

The **Companion preview (debug)** screen is review tooling, not copy under review — it stays in
English on purpose in every language, so don't report it as untranslated.

---

## Known gaps — please don't file these

These are already tracked; seeing them is expected.

- **`safety_body`** — the body text on the safety/crisis screen — has **no translation in any
  language** and will appear in English everywhere. It is sensitive copy with no draft yet; it needs
  writing from scratch with an advisor, not correcting.
- **The persistent companion notification and the notification-channel names** (the text Android
  shows in the system shade and in system Settings) follow the **device's** language, not the
  in-app language picker. They are Android-system resources living outside the app's own language
  override. Review them by switching the device language if you want to cover them.
- **Crisis contact values** show as inert placeholders — see "What this build is not" above.
- Anything on the **Companion preview (debug)** screen, and the app's own name.

## What we need back

Notes in whatever form is easiest for you — screenshots with comments, a document, or voice notes.
We will transcribe them into the review worksheets (`l10n/worksheets/*.csv`) on our side; you should
not have to touch a CSV file. What matters most, in order:

1. **Anything that could land badly on someone with an eating disorder** — even if the translation
   is literally accurate. Tone outranks accuracy here.
2. **Numbers, measurements, or body/appearance references** that crept into a translation. The app
   is numberless about food and body in every language (`CLAUDE.md` #1/#2); the copy-lint catches
   known tokens, but it cannot catch a phrasing it has never seen.
3. **Shame, failure, or obligation framing** — "you missed", "you didn't", anything that makes an
   empty day feel like a lapse (`CLAUDE.md` #5).
4. Register and formality — is it addressing the person the way a calm, non-clinical friend would?
5. Plain mistranslation, grammar, and truncation or overlap in the layout.
