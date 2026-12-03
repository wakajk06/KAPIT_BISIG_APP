# KAPITBISIG (Peace and Justice) — OOP Class Responsibilities

This document outlines the Object-Oriented Programming (OOP) classes in `src/`, organized by architectural layer and module, along with each class's primary responsibility and example methods.

---

## 1. Shared UI & Window Utilities

| Class | Responsibility | Example Methods |
|---|---|---|
| `WindowChrome` | Configures borderless `JFrame` windows with rounded corners, drag-to-move, close button, and hidden-bar wheel scrolling | `makeBorderless(JFrame)`, `attachDragAndClose(JFrame, boolean)`, `hideScrollbar(JScrollPane)` |
| `LegalAidChrome` | Provides shared theme colors, headers, rounded buttons, scroll panes, and confirmation dialogs for Legal Aid & Reports | `prepare(JFrame, String)`, `root()`, `header(JFrame, String)`, `button(String)`, `scroll(JPanel, int)`, `confirm(Component, String)` |

---

## 2. Data Models & Persistence (File-Backed Stores)

| Class | Responsibility | Example Methods |
|---|---|---|
| `AccountStore` | Manages user accounts (`Account` model) and authenticates logins using `accounts.txt` | `usernameExists(String)`, `login(String, String)`, `add(Account)`, `load()`, `save()` |
| `LegalAidStore` | Manages `Application`, `Provider`, `Consultation`, and `Notice` records across `.txt` files and validates staff admin login | `isAdmin(String, String)`, `submit(Application)`, `setStatus(...)`, `assignProvider(...)`, `deleteApplication(Application)`, `requestConsult(...)`, `deleteProvider(Provider)` |
| `ReportStore` | Manages community incident `Report` records in `reports.txt`, seeds demo data, and tracks report counts | `submit(Report)`, `updateStatus(Report, String, String)`, `deleteReport(Report)`, `allReports()`, `reportsFor(String)`, `pendingCount()` |

---

## 3. Onboarding, Auth & Core Navigation

| Class | Responsibility | Example Methods |
|---|---|---|
| `WelcomePage` | Application entry splash screen; displays welcome artwork and transitions to `SecondMain` after a timer | `WelcomePage()`, `initComponents()`, `main(String[])` |
| `SecondMain` | Landing screen offering **Login** and **Create Account** navigation | `SecondMain()`, `initComponents()` |
| `LoginPage` | Authenticates existing users via `AccountStore.login` and opens `HomePage` | `LoginPage()` (with inner `RoundButton`, `RoundedBorder`) |
| `CreateAccountPage` | Validates and registers new user accounts into `AccountStore` | `CreateAccountPage()`, `main(String[])` |
| `HomePage` | Main dashboard displaying user profile shortcut and the 5 service modules (Emergency, Healthcare, Legal Aid, Reports, About) | `HomePage(...)`, `initComponents()`, `makeServiceButton(String, String, Runnable)`, `fullAddress()`, `loadIcon(String, int, int)` |
| `ProfilePage` | Displays signed-in user details (name, username, email, mobile, address) and handles log out | `ProfilePage(...)`, `nvl(String)` |
| `AboutPage` | Displays app information and mission details for KAPITBISIG | `AboutPage()`, `initComponents()` |

---

## 4. Emergency & Healthcare Modules

| Class | Responsibility | Example Methods |
|---|---|---|
| `EmergencyPage` | Lists emergency hotline services (e.g., Police, Fire, Ambulance) and launches `HotlineCallPage` | `EmergencyPage()`, `initComponents()` |
| `HotlineCallPage` | Displays the selected emergency service call/dial screen | `HotlineCallPage(String, String)`, `initComponents()` |
| `HealthcarePage` | Shows nearby hospitals filtered by the user's city/barangay | `HealthcarePage(String, String, String)`, `build()`, `text(String, int, int)` |

---

## 5. Legal Aid Module

| Class | Responsibility | Example Methods |
|---|---|---|
| `LegalAidPage` | Legal Aid hub menu linking to application, tracking, consultation, rights info, notices, and staff dashboard | `LegalAidPage(...)`, `build()`, `add(JPanel, String, int, Runnable)` |
| `LegalAidApplyPage` | Collects applicant personal/financial info, legal concern, and document attachment, then submits to `LegalAidStore` | `LegalAidApplyPage(...)`, `submit(...)` |
| `LegalAidTrackPage` | Displays all legal aid applications and their current status/remarks for the logged-in user | `LegalAidTrackPage(String)` |
| `LegalAidConsultPage` | Lets approved applicants request a consultation date/time/mode and view scheduled consultations | `LegalAidConsultPage(String)`, `labeled(JPanel, String, int)` |
| `LegalAidInfoPage` | Displays "Know Your Rights" educational notes and FAQs | `LegalAidInfoPage()` |
| `LegalAidNoticePage` | Displays status-change and consultation notifications for the signed-in user | `LegalAidNoticePage(String)` |
| `LegalAidAdminPage` | Staff dashboard to filter/open/delete applications, confirm/reschedule/cancel consultations, and add/edit/delete providers | `showLogin()`, `showDashboard()`, `showApplications()`, `fillApps(...)`, `showConsultations()`, `showProviders()`, `editProvider(...)` |
| `LegalAidReviewPage` | Staff detail view for one application to approve, decline, request documents, assign a provider, or mark completed | `LegalAidReviewPage(String)`, `build()`, `action(...)`, `details(Application)` |

---

## 6. Incident Reports Module

| Class | Responsibility | Example Methods |
|---|---|---|
| `ReportPage` | Incident Reports hub menu linking to report submission, tracking, and staff dashboard | `ReportPage(String, String, String)`, `add(JPanel, String, int, Runnable)` |
| `ReportSubmitPage` | Collects incident category, location, date/time, description, optional evidence, and anonymous flag, then saves via `ReportStore` | `ReportSubmitPage(...)`, `submit(...)`, `field(...)`, `combo(...)` |
| `ReportTrackPage` | Displays the logged-in user's submitted incident reports with status and staff remarks | `ReportTrackPage(String)` |
| `ReportAdminPage` | Staff dashboard to view summary counts, filter/search reports, update status/remarks, and delete reports | `showLogin()`, `showDashboard()`, `showReports()`, `fillReports(...)`, `reviewReport(...)` |
