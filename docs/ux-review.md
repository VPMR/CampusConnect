# CampusConnect UX review

**Expert review.** These findings come from inspecting the app and its code, not from users. No students were interviewed or observed. To gather real feedback, use [user-test.md](user-test.md).

## How this was checked

- **Date:** 28 December 2026, at commit `613bc4a`.
- **Where:** a local copy built from this repo's `Dockerfile`, once with the demo data and once with MySQL 8.4. All test registrations were made there.
- **Screen:** Chromium at 500 × 800 px. "Below the fold" means below 800 px.
- **Live site:** viewed only, with nothing submitted. Its homepage and admin login page are identical to this repo's files, and its events page shows the same layout and controls. The ticket, waitlist and cancellation steps were tested only on the local copy.
- **Not checked:** a real phone or a screen reader.

**Severity:** 1 = cosmetic, 2 = minor, 3 = major, 4 = blocks a task. Ratings are the reviewer's judgement.
**Heuristics:** Nielsen's 10 usability heuristics, by number and name.

## The six original findings

All six were confirmed. Findings 2 and 6 are slightly narrower than first written.

| # | Problem | File | Heuristic | Severity | Fix |
|---|---|---|---|---|---|
| 1 | "Register for this event" opens a homepage section where a promo card comes before the form. The promo card is 406 px tall, and the first field starts at 912 px, off screen. | `web/index.html` lines 679-695 (promo card), 531-537 (small-screen layout) | 8. Aesthetic and minimalist design | 3 | On small screens, put the form first and hide or move the promo card. Longer term, give registration its own page. |
| 2 | The form does not show the chosen event's date, venue or seats left. It does preselect the event and marks full ones "(full: waitlist)". | `web/index.html` lines 720-725, 776-788; `src/EventOptionsServlet.java` lines 70-94 | 6. Recognition rather than recall | 2 | Show a summary above the form with name, date, venue and seats left. Update it when the event changes. |
| 3 | No start time on event cards. The database has no time field, so it is also missing from the ticket and the admin form. | `src/EventsServlet.java` lines 487-506; `sql/schema.sql` line 5; `web/add-event.html` lines 83-85 | 2. Match between system and the real world | 3 | Store start and end times, let admins enter them, and show them on the card, form and ticket. |
| 4 | No search or category filter. All cards share one layout and colour, and there is no category field. At 500 px, six events make a page about 3,500 px long. | `src/EventsServlet.java` lines 28-33, 474-557; `sql/schema.sql` lines 2-9 | 7. Flexibility and efficiency of use | 2 | Add a category to events, show it as a label on each card, then add category filters and a search box. |
| 5 | Admin Panel is the only filled button in the navigation, so it stands out more than Events or Register. | `web/index.html` lines 94-100, 609; `src/EventsServlet.java` lines 119-124, 453 | 8. Aesthetic and minimalist design | 2 | Move the admin link to the footer. Give the filled style to Events or a new My Events link. |
| 6 | No link to My Events, tickets or cancellation on the homepage or events page. Cancellation exists, but only on the private ticket page. | `web/index.html` lines 604-610; `src/EventsServlet.java` lines 448-454; `src/TicketServlet.java` lines 49-55 | 1. Visibility of system status | 3 | Add a My Events link that helps students get back to their tickets securely, for example by emailing them a link. |

## New findings: confirmation, QR ticket, waitlist and cancellation

| # | Problem | File | Heuristic | Severity | Fix |
|---|---|---|---|---|---|
| 7 | **Admins cannot sign in through the login page.** The form closes before the fields, so the Sign In button does nothing. A script also fails because it runs before the form exists. Staff who are not already signed in cannot check in tickets. | `web/admin-login.html` lines 186-191, 209, 229 | 5. Error prevention | 4 | Remove the early `</form>` on line 209, and run the script after the form or set the form's action directly. |
| 8 | A lost ticket link cannot be recovered. The app asks for an email address but never sends anything to it. Registering again only says the roll number is already registered. | `src/StudentRegistrationServlet.java` lines 36-41; `src/TicketServlet.java` lines 39-41 | 9. Help users recognize, diagnose, and recover from errors | 3 | Email the ticket link, and offer "Email my ticket again" on the duplicate message. Do not show the ticket from a roll number alone. |
| 9 | Students moved up from the waitlist are not told. They must keep reopening a bookmarked page to find out. | `src/TicketServlet.java` lines 42-48; `src/RegistrationService.java` lines 198-229 | 1. Visibility of system status | 3 | Email students when they get a seat, and say on the waitlist page how they will hear. |
| 10 | Past events are still listed, and students can register for them. A test event dated the week before gave a "Seat confirmed" ticket. | `src/EventsServlet.java` lines 28-33; `src/RegistrationService.java` lines 48-104 | 5. Error prevention | 3 | Hide past events from the list and the form, and refuse registrations for them on the server. |
| 11 | If a signed-out staff member scans a QR code, they are sent to the login page and the ticket code is dropped. They would have to scan again. | `src/AdminAuthFilter.java` lines 49-52; `src/AdminLoginServlet.java` lines 53-54 | 7. Flexibility and efficiency of use | 2 | Remember the check-in page and return to it after sign-in. |
| 12 | The ticket page has no navigation or link back to events, so it is a dead end. | `src/TicketServlet.java` lines 28-56; `src/Page.java` | 3. User control and freedom | 2 | Add the site header, or at least a "See events" link. |
| 13 | After a duplicate-registration error, "Go back" opens an empty form. The name, roll number, email and chosen event are lost. | `src/StudentRegistrationServlet.java` lines 52-57 | 9. Help users recognize, diagnose, and recover from errors | 2 | Show the message on the form itself and keep what was typed. |
| 14 | The cancel prompt says only "Give up your place?". Neither it nor the final page names the event, and the prompt does not say that the place may go to someone else. | `src/TicketServlet.java` lines 50-54, 69-71 | 5. Error prevention | 2 | Name the event in both places and state that cancelling cannot be undone. |
| 15 | The ticket shows the date as `2027-01-06`, while the event card shows "6 Jan, Wednesday". | `src/TicketServlet.java` line 29 | 4. Consistency and standards | 1 | Use the same readable date format on both. |

## What works

- Registration leads straight to a page marked "Seat confirmed" with the event, date, venue, name and QR code.
- The QR code decoded to the correct check-in link. Once signed in, staff could check the ticket in, and a second scan showed "Already used".
- Full events are labelled on the card and in the form, and the waitlist page shows the student's position.
- Cancelling asks for confirmation. With one seat, cancelling moved the waiting student to "Seat confirmed" and gave them a QR code.

For the check-in test, the login request was sent directly to the server, because the login page does not work (finding 7).

## Suggested order

1. Fix admin sign-in (7).
2. Stop registrations for past events (10).
3. Put the form first and show the event details (1, 2).
4. Add start times (3).
5. Add ticket emails and a My Events route (6, 8, 9).
6. Do the rest.
