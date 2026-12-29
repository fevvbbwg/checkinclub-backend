"""Exercise a disposable prod-profile server using synthetic accounts."""
import datetime
import base64
import json
import os
import urllib.error
import urllib.request
import uuid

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

identifier = uuid.uuid4().hex[:12]
signup = {"username": "pg_" + identifier, "password": password,
          "email": "pg-" + identifier + "@example.invalid", "phone": "01000000001", "nickname": "QA"}
status, _ = request("/users/signup", "POST", signup)
expect(status, 200, "signup")
status, login = request("/users/login", "POST", {"username": signup["username"], "password": password})
expect(status, 200, "user login")
user_token = login["accessToken"]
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

if os.environ.get("QA_TEST_MINIO") == "1":
    image = base64.b64decode("iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+l1sAAAAAASUVORK5CYII=")
    boundary = "qa-boundary-" + identifier
    payload = (f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="qa.png"\r\n'
               'Content-Type: image/png\r\n\r\n').encode() + image + f'\r\n--{boundary}--\r\n'.encode()
    req = urllib.request.Request(base + "/files/checkin-image", data=payload, method="POST", headers={
        "Content-Type": "multipart/form-data; boundary=" + boundary,
        "Authorization": "Bearer " + user_token,
    })
    with urllib.request.urlopen(req, timeout=15) as response:
        expect(response.status, 200, "MinIO image upload")
        image_url = json.load(response)["data"]["imageUrl"]
    if not image_url.startswith(base + "/images/checkin-club/"):
        raise AssertionError("unexpected image URL")
    with urllib.request.urlopen(image_url, timeout=15) as response:
        expect(response.status, 200, "image proxy download")
        if response.read() != image or response.headers.get_content_type() != "image/png":
            raise AssertionError("image proxy returned different bytes or content type")
    expect(request("/images/wrong-bucket/00000000-0000-0000-0000-000000000000.png")[0], 404, "incorrect bucket denied")
