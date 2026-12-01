<p align="center"><img src="docs/masrouf_lockup.png" alt="Masrouf logo" width="460"></p>

# Masrouf (مصروف) – student budget in dinars

Masrouf helps a Tunisian student manage a monthly allowance in dinars:
- Set the month's budget.
- Record expenses (louage, café, phone credit…).
- See where the money goes.
- Find out how much can be spent per day while still saving.

Android Studio project · Java · XML views · Groovy DSL · minSdk 24 · compile/target SDK 36 · **English, French and Arabic** (right-to-left supported).

<p><img src="docs/esprit_logo.png" alt="Esprit School of Business" width="220"></p>

**Academic project – Esprit School of Business · Mobile Development module · 2026–2027**
**Supervised by Mme Sourour Belhadj Rhouma**

📄 **Project report (Word):** [docs/Masrouf_Report.docx](docs/Masrouf_Report.docx)  
🎤 **Presentation (PowerPoint):** [docs/Masrouf_Presentation.pptx](docs/Masrouf_Presentation.pptx)

## Team: one screen per member

| # | Screen | Member | Files | What it does |
|---|---|---|---|---|
| 1 | Setup | **Salsabil Ben Elhadj** | `SetupActivity.java`, `activity_setup.xml` | Masrouf header, name + monthly budget form with validation, Esprit academic reference, opens screen 2 with an `Intent` (`putExtra("name")`) |
| 2 | Add an expense | **Salah Chebbi** | `AddExpenseActivity.java`, `activity_add_expense.xml` | "Ahla, <name>!", amount left this month, amount + category (`RadioGroup`, 6 categories), Toast confirmation, warning when the budget is exceeded |
| 3 | My month | **Raed Meddeb** | `SummaryActivity.java`, `activity_summary.xml` | Budget / spent / left, `ProgressBar`, `TableLayout` by category with % share, biggest category, "Start a new month" with an `AlertDialog` |
| 4 | Goals & tips | **Ines Ayed** | `GoalsActivity.java`, `activity_goals.xml` | Savings goal, days left in the month, daily spending limit (or the missing amount), tips from a translated `string-array` |

**Shared code (written together):**
- `BudgetStore.java`: the data contract between the screens (SharedPreferences, so data survives closing the app).
- `Money.java`: amounts stored in **millimes** (1 DT = 1000 millimes), so there are no rounding errors.
- `UiUtils.java`: edge-to-edge and "12.500 DT" formatting.

**Navigation:** `Setup → Add expense → My month → Goals & tips`. The back button returns to the previous screen, and every screen refreshes in `onResume()`.

## Visual identity

The identity is light blue and white, separate from the school's red, so the app has a brand of its own and the Esprit logo reads as the academic reference.

**Logo:** a blue wallet with a light-blue coin dropping into it.
- Drawn as Android vectors: `ic_masrouf_mark`, `ic_masrouf_badge`, `ic_launcher_foreground`.
- Used as the adaptive launcher icon, with PNG fallbacks for Android 7.

<p><img src="docs/masrouf_icon_512.png" alt="Masrouf app icon" width="96"></p>

| Colour | Hex | Used for |
|---|---|---|
| Masrouf Blue | `#1E6FD9` | Top bar, main buttons |
| Sky | `#5BB8F5` | Coin of the logo, accents |
| Ice | `#EEF6FF` | Screen background |
| White | `#FFFFFF` | Cards and input fields |
| Navy | `#0F2A47` | Titles and text |
| Mist | `#D6E6F7` | Borders |
| Mint | `#1B7F4E` | "On track" messages |
| Coral | `#C8323C` | Errors, budget exceeded |

All text colours pass the WCAG AA contrast ratio (4.5:1) on their background.

## Concepts from the labs
- **LAB 2:** string resources and translations (`values-fr`, `values-ar`), LinearLayout / TableLayout / ConstraintLayout.
- **LAB 3:** colour charter, shape styles for fields and buttons, images as resources.
- **LAB 4:** `findViewById`, `setOnClickListener`, input checks with error messages, `Intent` + `putExtra` / `getStringExtra`.
- **Small additions:** `SharedPreferences`, `RadioGroup`, `ProgressBar`, `AlertDialog`, `string-array`.

## Run it
1. Android Studio → **Open** → the `Masrouf` folder → wait for Gradle sync. Install Android SDK Platform 36 if asked (SDK Manager → Android 16.0 → Android SDK Platform 36).
2. Run ▶ on an emulator.
3. Test scenario:
   - Name `Salah`, budget `300` → Start.
   - Add `2.500` Café, `4.800` Transport and `12` Food.
   - See my month: 19.300 DT spent, 6%.
   - Goals: `50` → daily limit shown.
4. Languages: emulator Settings → System → Languages → Français / العربية.
5. Unit tests: right-click `MoneyTest` → Run.

## What each member should be ready to explain
- **Salsabil (screen 1):**
  - Header and academic card in `activity_setup.xml`.
  - Validation (`err_required` / `err_amount`).
  - `store.saveProfile()`.
  - `Intent` + `putExtra("name", …)`.
- **Salah (screen 2):**
  - `getStringExtra`.
  - `RadioGroup.getCheckedRadioButtonId()` and the mapping to categories.
  - `Money.parse()` (millimes).
  - Toast messages.
  - `onResume()` refresh.
- **Raed (screen 3):**
  - `TableLayout` by category.
  - `Money.percent()`.
  - `ProgressBar`.
  - How the biggest category is found.
  - `AlertDialog` + `store.resetMonth()`.
- **Ines (screen 4):**
  - `Calendar` (days left).
  - `Money.dailyLimit()` / `missingForGoal()`.
  - The three result cases.
  - `getStringArray(R.array.tips)`.
