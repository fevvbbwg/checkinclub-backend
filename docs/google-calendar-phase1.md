# Google Calendar phase 1 setup

## Required configuration

Enable the Google Calendar API, add `calendar.events.freebusy` to the OAuth consent screen
(also `calendar.app.created` for automatic registration), register test users, and register this redirect URI:

```text
http://localhost:8082/calendar/oauth/callback
```

Set these environment variables before starting the backend:

```text
GOOGLE_CALENDAR_CLIENT_ID
GOOGLE_CALENDAR_CLIENT_SECRET
GOOGLE_CALENDAR_REDIRECT_URI
GOOGLE_CALENDAR_APP_REDIRECT_URI
GOOGLE_CALENDAR_TOKEN_ENCRYPTION_KEY
```

`GOOGLE_CALENDAR_TOKEN_ENCRYPTION_KEY` must be a Base64-encoded 32-byte key. Generate one in
PowerShell without committing its output:

```powershell
$bytes = New-Object byte[] 32
$rng = [Security.Cryptography.RandomNumberGenerator]::Create()
try { $rng.GetBytes($bytes) } finally { $rng.Dispose() }
[Convert]::ToBase64String($bytes)
```

Rotate the previously exposed OAuth, mail, and AI provider credentials and provide their values
through these environment variables:

```text
GOOGLE_CLIENT_ID
GOOGLE_CLIENT_SECRET
KAKAO_CLIENT_ID
KAKAO_CLIENT_SECRET
MAIL_USERNAME
MAIL_PASSWORD
GROQ_API_KEY
```

The `local` profile also imports the Git-ignored `application-local-secrets.yml` for existing local
database, JWT, MinIO, login-provider, mail, and `local-seed.password` configuration. Keep real
credentials out of tracked files. Calendar credentials fall back to `GOOGLE_CLIENT_ID` and
`GOOGLE_CLIENT_SECRET`, or the legacy `GOOGLE_OAUTH_CLIENT_ID` and `GOOGLE_OAUTH_CLIENT_SECRET` aliases.
Use a dedicated calendar client when the existing login client has different registered callbacks.

## Database

Development and production use schema validation, so execute
`src/main/resources/db/calendar_connection.sql` once before deployment. The refresh token column
contains AES-GCM ciphertext; access tokens and event details are never persisted.

When upgrading an existing database from before the admin integration, also run
`src/main/resources/db/user_status.sql`. This adds the required user status without removing
existing users or changing statuses that are already present. Keep `ddl-auto: validate` enabled.

## API flow

1. Call `GET /calendar/connect-url` with the CheckInClub access token.
2. Open `data.authorizationUrl` with the app's auth-session browser.
3. Google redirects to `GET /calendar/oauth/callback`; the backend validates the signed state,
   stores the encrypted refresh token, runs the first sync, and redirects to the configured app URI.
4. Use `GET /calendar/status`, `POST /calendar/sync`, and `DELETE /calendar` for management.

When reading existing Google events, only busy time ranges from `freeBusy` are processed.
Their titles, descriptions, locations, and attendee information are neither requested nor stored.
Publishing a generated action uses that action's title and confirmed execution times.

## Automatic registration (phase 2)

Use these additional OAuth scopes when connecting with `allowWrites=true`:

```text
https://www.googleapis.com/auth/calendar.events.freebusy
https://www.googleapis.com/auth/calendar.app.created
```

Registration uses a secondary calendar named `CheckInClub`. It does not edit events on the primary
calendar. The read-only connection remains available without registration permission.
See Google's [scope reference](https://developers.google.com/workspace/calendar/api/auth) and
[event creation reference](https://developers.google.com/workspace/calendar/api/v3/reference/events/insert).

Frontend integration sequence:

1. Request `GET /calendar/connect-url?allowWrites=true` and open the URL with an auth session.
2. Set `GOOGLE_CALENDAR_APP_REDIRECT_URI` to the app's actual callback deep link.
3. After OAuth returns, read `GET /calendar/status`. `connected_sync_failed` means connected but
   initial availability retrieval failed; it is not a successful sync.
4. Send `PATCH /calendar/settings` with `{ "autoRegisterEnabled": true }` after the user enables
   automatic registration. This setting is off by default, even after granting write permission.
5. Generate or select the AI course. Candidate generation saves draft schedules; choosing a course
   or starting the goal queues its confirmed schedules. The worker runs every 30 seconds.
6. Read `GET /calendar/goals/{goalId}/schedules` to show the exact times and registration status.
7. Send `POST /calendar/goals/{goalId}/retry` after resolving a failed registration.

AI actions accept an additional field:

```json
{
  "title": "Read 10 pages",
  "calendarSchedule": [
    { "startsAt": "2026-10-14T19:00:00+09:00", "endsAt": "2026-10-14T19:30:00+09:00" }
  ]
}
```

The backend rejects past times, reversed intervals, sleep hours, times outside the goal period,
and overlapping confirmed action schedules. The current planning horizon is 14 days; later dates
require another design request. Calendar availability is also checked immediately before export.
AI failure does not silently produce unscheduled fallback actions when automatic registration is enabled.

Schedule statuses: `DRAFT`, `PENDING`, `PROCESSING`, `SYNCED`, `FAILED`, `CANCELLED`.
Google errors preserve the course and record a retryable failure. Retries use one stable event ID;
they run with increasing delays and stop automatically after 8 attempts. Pausing, completing,
deleting, or replacing a course queues deletion of its generated events. Disabling auto-registration
stops remote processing and leaves already registered events in Google Calendar.

OAuth state is single-use, expires after 10 minutes, and is bound to a stored encrypted PKCE verifier.
Each manual sync attempt consumes the 5-minute limit, including failed attempts. A different Google
account invalidates old export jobs; reconnecting the same account rotates credentials while retaining
the calendar identity. Disconnecting preserves already published Google events; it removes the local
connection and summary. A calendar creation with an uncertain network result is not automatically
repeated; reconnect before retrying to avoid repeated secondary-calendar creation.

The latest summary is stored independently on `calendar_connection.latest_summary`. It is authoritative
for prompts, including when goal creation holds an uncommitted survey row. `UserContext.aiContextData.calendar`
is mirrored during standalone sync when a context already exists. Run the updated SQL script on dev/prod
before starting the updated application.
