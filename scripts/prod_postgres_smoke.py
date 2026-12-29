"""Exercise a disposable prod-profile server using synthetic accounts."""
import datetime
import json
import os
import urllib.error
import urllib.request

base = os.environ.get("QA_BASE_URL", "http://127.0.0.1:18082")
password = "Synthetic-test-2026!"

def request(path, method="GET", payload=None, token=None):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    body = json.dumps(payload).encode() if payload is not None else None
    req = urllib.request.Request(base + path, data=body, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=15) as response:
            return response.status, json.loads(response.read() or b"{}")
    except urllib.error.HTTPError as exc:
        return exc.code, {}

def expect(actual, expected, label):
    if actual != expected:
        raise AssertionError(f"{label}: expected HTTP {expected}, got {actual}")
    print(f"{label}: HTTP {actual}")

signup = {"username": "pg_smoke_user", "password": password,
          "email": "pg-smoke@example.invalid", "phone": "01000000001", "nickname": "QA"}
status, _ = request("/users/signup", "POST", signup)
expect(status, 200, "signup")
status, _ = request("/users/login", "POST", {"username": signup["username"], "password": password})
expect(status, 200, "user login")
status, _ = request("/api/auth/login", "POST", {"username": signup["username"], "password": password})
expect(status, 403, "non-admin denied admin login")
expect(request("/api/admin/stats/summary")[0], 401, "unauthenticated admin request")
expect(request("/v3/api-docs")[0], 404, "Swagger disabled")
status, data = request("/api/auth/login", "POST", {"username": "pg_smoke_admin", "password": password})
expect(status, 200, "admin login")
token = data["data"]["accessToken"]
day = (datetime.datetime.now(datetime.timezone.utc).date() - datetime.timedelta(days=1)).isoformat()
status, data = request(f"/api/admin/stats/operations?from={day}&to={day}", token=token)
expect(status, 200, "admin operations stats")
if not data.get("success"):
    raise AssertionError("admin operations response was unsuccessful")
