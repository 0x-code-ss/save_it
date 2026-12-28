# save_it

[![Android CI](https://github.com/opencodeiiita/save_it/actions/workflows/android-ci.yml/badge.svg?branch=main)](https://github.com/opencodeiiita/save_it/actions/workflows/android-ci.yml)

**Track spending, set budgets and save for a goal on Android.** Built with Kotlin and Jetpack Compose for OpenCode’26 at IIIT Allahabad.

[Install the app](#run-save_it) · [Contribute in January](#january-onboarding) · [Browse issues](https://github.com/opencodeiiita/save_it/issues) · [Meet the contributors](#contributors)

## Record an expense in one line

Type `120 pizza #food` into Quick Entry and submit. With INR selected, save_it records a ₹120 expense named **pizza** under **Food**. You can then find it in History or open the day in Calendar.

| Quick Entry | Result |
| --- | --- |
| `250 cab #transport` | ₹250 expense under Transport |
| `500 shopping` | ₹500 expense under Other when no category is supplied |

## Inside the app

| Home | Transaction history | Calendar | Settings |
| :---: | :---: | :---: | :---: |
| <img src="./testing-reports/assets/Aarav471471/home-dark.png" alt="Home dashboard in dark mode" width="185"> | <img src="./testing-reports/assets/Aarav471471/history-list.png" alt="Transaction list with filters" width="185"> | <img src="./testing-reports/assets/Aarav471471/calendar-view.png" alt="Calendar with a selected day" width="185"> | <img src="./testing-reports/assets/Aarav471471/settings-light.png" alt="Currency and theme settings in light mode" width="185"> |

Screenshots from [@Aarav471471’s testing report](./testing-reports/Aarav471471.md).

| What you want to do | Where to go |
| --- | --- |
| See income and spending for the day, month or year | Switch periods on Home and filter by account. |
| Find a payment | Search History, filter transactions or browse Calendar by date. |
| Keep spending within a limit | Set a monthly budget, track individual categories and review spending caps. |
| Compare two periods | Open spending trends to see how your expenses changed. |
| Save for a purchase | Create a savings goal, add contributions and follow progress toward the target. |
| Remember who owes whom | Record IOUs with friends and review outstanding balances. |
| Personalise the app | Choose a currency, theme and accent colour in Settings. |

## Run save_it

### Try a debug APK

1. Sign in to GitHub and open [Android CI runs on main](https://github.com/opencodeiiita/save_it/actions/workflows/android-ci.yml?query=branch%3Amain).
2. Choose a successful run with an available `app-debug-apk` artifact. Check the commit if you need a specific change.
3. Download the artifact and extract the ZIP once. Open `app-debug.apk` on your Android device or drag it onto a running emulator.

These builds are for testing. Use sample data. If the artifact has expired, choose a newer successful run or build locally.

### Build from source

Start with the [installation guide](./Installation.md) for Android Studio, SDK setup and troubleshooting. The project compiles against Android SDK 36. The local guide uses JDK 21 and the [CI workflow](./.github/workflows/android-ci.yml) uses Temurin 17. Use the included Gradle wrapper.

To build the project directly, run the following commands. If you plan to contribute, fork the repository first and clone your fork instead.

```sh
git clone https://github.com/opencodeiiita/save_it.git
cd save_it
```

Open the project root in Android Studio, let Gradle sync, select an emulator or connected device and run the **app** configuration.

| Task | macOS / Linux | Windows PowerShell |
| --- | --- | --- |
| Run unit tests | `./gradlew testDebugUnitTest` | `.\gradlew.bat testDebugUnitTest` |
| Build the debug APK | `./gradlew assembleDebug` | `.\gradlew.bat assembleDebug` |

If the wrapper lacks execute permission on macOS or Linux, run `chmod +x gradlew` once. The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## January onboarding

**OpenCode’26 · Phase 2 · 10 points · Open to all**

New here? Contributed in December? Both groups can earn the January onboarding points once. This task only edits Markdown, so you can complete it without installing Android Studio.

1. Find the January onboarding issue in [Issues](https://github.com/opencodeiiita/save_it/issues). Start after the project’s Discord announcement. No assignment is needed for this task.
2. Fork the repository or sync your existing fork with `main`. Create a branch for your entry.
3. Append one row to [JANUARY_CONTRIBUTORS.md](./JANUARY_CONTRIBUTORS.md). Include your name, linked GitHub username, an existing feature and a specific improvement that would help a user.
4. Write a fresh suggestion in your own words. Leave other entries and the December archive unchanged.
5. Open a pull request against `opencodeiiita/save_it:main`. Follow the official OpenCode template and include `Issue: #<number>` with the actual January issue number. Avoid auto-closing keywords such as `Fixes` or `Closes` so the issue stays open for everyone.

For onboarding, write the suggestion and PR description yourself, without AI drafting or rewriting. English and Hinglish are both welcome.

## Contributing code

Read the issue’s assignment rules before starting. For assigned tasks, wait for confirmation from a maintainer. Keep changes focused and explain what you tested in the PR.

The Android source lives in [`app/src/main/java/com/phi/nance/`](./app/src/main/java/com/phi/nance/).

| Area | Responsibility |
| --- | --- |
| [UI](./app/src/main/java/com/phi/nance/ui/) | Compose screens, navigation, reusable components and ViewModels |
| [Domain](./app/src/main/java/com/phi/nance/domain/) | Models, repository interfaces and use cases for financial calculations |
| [Data](./app/src/main/java/com/phi/nance/data/) | Room persistence, repository implementations and DataStore preferences |

Koin provides dependencies. ViewModels expose state through Kotlin Flow and StateFlow. Compose screens observe that state with lifecycle-aware collection.

- Reuse existing money and date helpers. Keep financial calculations in the domain layer.
- Include a migration that preserves existing records when changing the Room schema.
- Add regression tests for bug fixes. For UI changes, include screenshots or a short recording using sample data.
- Run unit tests and build the debug APK before submitting. Android CI runs both checks on PRs targeting `main` and pushes to `main`.
- Keep credentials, personal financial data and machine-specific settings out of commits.

## Project priorities

The [issue tracker](https://github.com/opencodeiiita/save_it/issues) lists work available to contributors. These are the areas proposed for the next phase.

- **Accurate totals** — Check date boundaries, mixed income and expenses, and decimal spending caps against the [bug reports](./bug-reports/).
- **Data portability** — Export selected transactions and support local backup and restore.
- **Recurring expenses** — Schedule regular payments and prevent duplicate entries.

## Contributors

[January contributors · Phase 2](./JANUARY_CONTRIBUTORS.md) · [December contributors · Phase 1](./DECEMBER_CONTRIBUTORS.md)

Thanks to everyone who tested a build, reported a bug, improved the design or contributed code and documentation during OpenCode’26, organised by GeekHaven, IIIT Allahabad.
