# Privacy Policy for NomadCompass

**Effective Date:** `[INSERT EFFECTIVE DATE, e.g., December 26, 2026]`  
**Last Updated:** `[INSERT LAST UPDATED DATE]`  
**Developer / Data Controller:** `[YOUR LEGAL NAME OR COMPANY NAME]` (`[INDIVIDUAL / ENTITY TYPE]`)  
**Registered Address:** `[YOUR BUSINESS / MAILING ADDRESS — LAWYER REVIEW]`  
**Privacy & Support Contact:** `[YOUR SUPPORT EMAIL, e.g., privacy@yourdomain.com]`  
**Target Distribution:** `[INSERT TARGET COUNTRIES / WORLDWIDE — LAWYER REVIEW]`

---

> [!IMPORTANT]
> **Notice for Legal Review:** Bracketed items marked `[...]` or `[LAWYER REVIEW]` require completion and review by qualified legal counsel in your target jurisdictions before public release on Google Play.

NomadCompass ("the App", "we", "us") is a privacy-first, offline-first travel companion for Android. We built the App so that your travel records stay on your device by default, with no user accounts, no developer cloud servers, no ads, and no tracking.

This Privacy Policy explains in plain English what information the App processes, why, where it is stored or sent, and what rights you have under global privacy laws.

---

## 1. Summary of Our Data Practices (At a Glance)
- **No Accounts or Developer Servers:** You do not create an account, and we do not operate backend servers that store your trips, expenses, documents, or profile.
- **On-Device Storage:** Your profile, trips, expenses, receipts, notes, itineraries, and packing lists are stored locally on your Android device.
- **No Ads, No Analytics, No Data Selling:** The App contains zero third-party advertising SDKs, zero behavioral analytics trackers, and never sells or shares your personal data with data brokers.
- **Explicit Consent for AI:** Cloud AI itinerary generation (via Google Gemini) is **off by default** and only runs after you give explicit consent. You can withdraw consent at any time in **Settings → Privacy & Data Controls**.

---

## 2. Information We Process (Data Inventory)

| Data Category | What Is Processed | Purpose | Legal Basis (GDPR / UK GDPR / LGPD / DPDP) | Storage & Retention |
|---|---|---|---|---|
| **Profile & Appearance** | Display name, home country, preferred currency, temperature unit, optional avatar photo, custom background wallpaper, blur setting | Personalize currency, units, and app appearance | Performance of requested app functionality / Contract | Stored locally on your device (`Room` SQLite & internal app storage) until you edit, delete, or uninstall |
| **App Lock Credentials** | Optional 4-digit PIN (encrypted with Android Keystore AES-256-GCM) and biometric lock toggle | Protect access to the App on your device | Legitimate interest in device security; OS `BiometricPrompt` | Local device only. Biometric templates remain in Android hardware keystore and are never accessible to the App |
| **Travel Preferences & AI Quota** | Travel Mood, Pace, Budget tier, Dietary preference; daily AI generation counter & date | Tailor AI prompts to your style and enforce the 10/day AI limit | Performance of requested functionality | Local Jetpack `DataStore` until reset or uninstall; daily quota resets automatically each day |
| **Trips, Expenses & Documents** | Trips, budgets, expenses, receipt images, PDFs, notes, itineraries, packing lists | Offline trip planning, budgeting, and checklist management | Performance of requested functionality | Local device only (`Room` & internal `filesDir`) until deleted or uninstalled |
| **AI Prompts (Optional Cloud Feature)** | Destination country, trip dates, places/preferences, Travel Mood/Pace/Budget/Dietary settings, or itinerary text you paste | Generate or parse a structured day-by-day itinerary | **Explicit Consent** (opt-in before first AI call; withdrawable anytime) | Sent via HTTPS to **Google LLC (Gemini API)** (`generativelanguage.googleapis.com`). Generated output is saved locally on your device |
| **Public Reference Data** | Country codes, currency codes, and country capital coordinates (never your device GPS) | Show weather, exchange rates, public holidays, advisories, and destination imagery | Performance of requested functionality / Legitimate interest | Cached locally in `Room` until refreshed or uninstalled |

### On-Device Document Scanning & PDF Parsing
Receipt scanning (Google ML Kit Text Recognition) and PDF itinerary extraction (Apache PDFBox) run **locally on your device**. Your receipt images and PDF files are not uploaded to NomadCompass servers.

### What Is Sent to Public Travel APIs
When displaying destination information, the App makes read-only HTTPS requests to public providers (`restcountries.com`, `api.open-meteo.com`, `open.er-api.com`, `api.frankfurter.dev`, `date.nager.at`, `api.travel-advisory.info`, and `images.unsplash.com`). These requests use only country codes, currency codes, or capital-city coordinates—**never your device GPS location or personal identity**.

---

## 3. Cloud AI Processing & International Data Transfers
If you opt in and tap **Generate Itinerary with Gemini** (or AI itinerary parsing), your prompt text is transmitted over HTTPS to **Google LLC** (`generativelanguage.googleapis.com`), which may process requests on servers in the **United States** or other Google Cloud regions.
- **Do not enter sensitive personal data** (such as passport numbers, government IDs, financial account numbers, or health records) into AI text prompts.
- `[LAWYER REVIEW: Confirm whether your Google Gemini API tier is Paid/Enterprise (zero prompt training, limited abuse-monitoring retention) vs. Free tier, and update the exact Google retention/training disclosure here.]`
- For users in the EEA, UK, and Brazil, this transfer occurs based on your **explicit consent** for the specific AI request and/or Google's applicable transfer safeguards (such as Standard Contractual Clauses / UK IDTA).

---

## 4. Security Measures
We use technical safeguards appropriate for an offline-first mobile app:
- **Encryption at Rest:** Your optional App Lock PIN is encrypted using **Android Keystore AES-256-GCM** (`PinCryptoHelper`). Local app storage is protected by Android's file-based encryption and OS app sandboxing.
- **Encryption in Transit:** Cleartext HTTP traffic is disabled (`android:usesCleartextTraffic="false"`), requiring HTTPS for all network requests.
- **No Cloud Auto-Backup:** Android cloud auto-backup (`android:allowBackup="false"`) is disabled so sensitive local travel records are not automatically copied to external cloud backups.

---

## 5. Your Privacy Controls & In-App Rights
Because your data stays on your device, you can exercise your rights directly inside **Settings → Privacy & Data Controls**:
- **Withdraw AI Consent:** Toggle **AI Cloud Processing Consent** off at any time to stop all cloud AI transmissions.
- **Data Portability (Export):** Tap **Export My Data (JSON)** to export your profile (with PIN redacted), trips, expenses, itineraries, packing lists, attachments metadata, and preferences to a portable JSON file.
- **Full Data Deletion (Erasure):** Tap **Delete All App Data** to permanently erase all local database tables, preferences, and attached files from your device (or uninstall the App).

---

## 6. Region-Specific Privacy Rights

### A. European Economic Area (GDPR) & United Kingdom (UK GDPR)
If you are located in the EEA or the UK, you have the right to:
- **Access** and **receive a portable copy** of your personal data (available via **Export My Data (JSON)**).
- **Rectify** inaccurate data directly inside the App.
- **Erase** your data (**Delete All App Data**).
- **Restrict** or **object** to processing based on legitimate interests.
- **Withdraw consent** for cloud AI processing at any time without affecting the lawfulness of prior processing.
- **Lodge a complaint** with your local EU Data Protection Authority or the UK Information Commissioner's Office (ICO).
- `[LAWYER REVIEW: Confirm whether an EU/UK Representative under Art. 27 GDPR/UK GDPR is required based on scale/targeting.]`

### B. India (Digital Personal Data Protection Act, 2023 — DPDP)
If you are in India, you are a **Data Principal** with the right to:
- Obtain a summary of personal data processed and processing activities.
- Correct, complete, update, and erase your personal data.
- **Withdraw consent** for AI cloud processing at any time as easily as you gave it.
- Seek **grievance redressal** by contacting our Grievance Officer: `[INSERT GRIEVANCE OFFICER NAME & EMAIL — LAWYER REVIEW]`, and escalate unresolved complaints to the Data Protection Board of India.
- `[LAWYER REVIEW: Under DPDP Sec. 9, anyone under 18 is a "child" requiring verifiable parental consent. Confirm age-gating or parental-consent approach for India.]`

### C. United States State Privacy Laws (CA, VA, CO, CT, TX, and similar states)
Depending on your US state of residence (including California under CCPA/CPRA, Virginia VCDPA, Colorado CPA, Connecticut CTDPA, and Texas TDPSA), you may have the right to know/access, correct, and delete personal information, and not be discriminated against for exercising these rights.
- **No Sale or Sharing:** We do **not** "sell" personal information or "share" it for cross-context behavioral advertising.
- **Disclosures:** Only the optional AI prompt text you submit when you opt in to Gemini AI is transmitted to Google LLC solely to fulfill your itinerary request.
- To submit a request or appeal a decision, contact `[YOUR SUPPORT EMAIL]`.

### D. Brazil (LGPD — Lei nº 13.709/2018)
If you are in Brazil, under Article 18 of the LGPD you have the right to:
- Confirm the existence of processing and access your data.
- Correct incomplete, inaccurate, or outdated data.
- Request anonymization, blocking, or deletion of unnecessary/excessive data.
- Request data portability (**Export My Data (JSON)**).
- Revoke consent at any time (**Settings → Privacy & Data Controls**).
- Petition the **ANPD** (Autoridade Nacional de Proteção de Dados).
- **Data Protection Officer (Encarregado):** `[INSERT NAME & EMAIL — LAWYER REVIEW]`.

---

## 7. Children's Privacy
NomadCompass is intended for users aged **`[13 / 16 in EEA-UK / 18 in India — LAWYER REVIEW]`** and older. We do not knowingly collect personal data from children under the applicable minimum age without required verifiable parental consent.

---

## 8. Changes to This Policy
We may update this Privacy Policy from time to time. When we do, we will update the "Last Updated" date above and update the notice inside the App.
