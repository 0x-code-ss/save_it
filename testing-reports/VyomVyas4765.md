# save_it testing report

- **GitHub username:** VyomVyas4765
- **Device:** Nothing Phone (3a), physical device
- **Android version:** 16
- **Tested on:** 27 Dec 2026, debug build of `main` at `82d1d4b`

## Features explored and results

| Feature | What I did | Result |
|---|---|---|
| Build and install | Built the debug APK and installed it on my phone | Pass |
| Add expense | Added Coffee, ₹120, Food with quick entry | Pass |
| Username transaction | Added `VyomVyas4765`, ₹250 | Pass |
| Record income | Added Salary, ₹5,000 with `#income` | Pass |
| Transaction history | Opened History and saw all three entries | Pass |
| Calendar view | Opened Calendar and tapped 27 December to see that day's entries | Pass, with a bug in Hourly Breakdown (see below) |
| Analytics | Opened Stats and scrolled through the charts | Pass, but chart labels are hard to read in dark mode (see below) |
| Friends | Opened the Friends & IOUs screen | Pass |
| Light and dark mode | Switched to Light, then Dark | Pass |
| Delete dialog: Cancel | Swiped Coffee and tapped Cancel, and it stayed in the list | Pass |
| Delete dialog: Delete | Swiped Coffee and tapped Delete, and it was removed and the totals updated | Pass |

## Bugs encountered

1. **Chart labels in Stats are hard to read in dark mode.** They are dark text on a dark card.
2. **Hourly Breakdown in Calendar adds income and spending together.** With ₹5,000 income and ₹370 spent, it showed `3 tx · 5,370 INR`.

## Questions

**Which feature did you find most useful and why?**

Quick entry. Adding a transaction in one line with a live preview saves clicking through separate fields every time.

**What is one improvement you would suggest?**

Keep filters collapsed by default, so the transaction list is visible right away without having to hide them first.

**Did you encounter any unexpected behaviour while using the application?**

Yes. Stats in dark mode has dark chart labels on a dark card, and Calendar's Hourly Breakdown adds income and spending together.

## Screenshots

| Home | History | Calendar | Stats |
|---|---|---|---|
| ![Home](assets/VyomVyas4765/home.png) | ![History](assets/VyomVyas4765/history.png) | ![Calendar](assets/VyomVyas4765/calendar.png) | ![Stats](assets/VyomVyas4765/stats.png) |

| Settings (light) | Home (light) | Settings (dark) | Delete dialog |
|---|---|---|---|
| ![Settings in light mode](assets/VyomVyas4765/settings-light.png) | ![Home in light mode](assets/VyomVyas4765/home-light.png) | ![Settings in dark mode](assets/VyomVyas4765/settings-dark.png) | ![Delete dialog](assets/VyomVyas4765/delete-dialog.png) |
