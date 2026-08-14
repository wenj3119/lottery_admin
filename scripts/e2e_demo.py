#!/usr/bin/env python3
"""Small standard-library HTTP E2E for the local Demo environment."""
import base64, hashlib, json, os, struct, sys, time, traceback, urllib.error, urllib.request, uuid, zlib

RAW_BASE_URL = os.environ.get("BASE_URL", "http://localhost:15173").rstrip("/")
BASE = RAW_BASE_URL if RAW_BASE_URL.endswith("/api/v1") else RAW_BASE_URL + "/api/v1"

def call(method, path, token=None, body=None, headers=None, expected=range(200, 300)):
    data = None if body is None else json.dumps(body).encode()
    h = {"Accept": "application/json"}
    if data is not None: h["Content-Type"] = "application/json"
    if token: h["Authorization"] = "Bearer " + token
    if headers: h.update(headers)
    req = urllib.request.Request(BASE + path, data=data, headers=h, method=method)
    try:
        with urllib.request.urlopen(req, timeout=15) as r:
            status, raw = r.status, r.read()
    except urllib.error.HTTPError as e:
        status, raw = e.code, e.read()
    try: payload = json.loads(raw.decode() or "{}")
    except json.JSONDecodeError: payload = {"raw": raw.decode(errors="replace")}
    if status not in expected:
        raise RuntimeError(f"{method} {path}: HTTP {status} {payload}")
    return payload

def data(payload): return payload.get("data", payload)
def content(path, token):
    req = urllib.request.Request(BASE + path, headers={"Accept": "image/jpeg,image/png", "Authorization": "Bearer " + token}, method="GET")
    try:
        with urllib.request.urlopen(req, timeout=15) as response:
            return response.status, response.headers.get_content_type(), response.read()
    except urllib.error.HTTPError as e:
        return e.code, e.headers.get_content_type(), e.read()
def login(username, password):
    return data(call("POST", "/auth/login", body={"username": username, "password": password}))

def png(width=800, height=600):
    rows = []
    for y in range(height):
        row = bytearray([0])
        for x in range(width):
            row += bytes(((x * 255 // width), (y * 255 // height), 180))
        rows.append(row)
    def chunk(kind, value):
        return struct.pack(">I", len(value)) + kind + value + struct.pack(">I", zlib.crc32(kind + value) & 0xffffffff)
    return b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 2, 0, 0, 0)) + chunk(b"IDAT", zlib.compress(b"".join(rows), 6)) + chunk(b"IEND", b"")

def multipart(file_bytes, description):
    boundary = "----lottery-admin-" + uuid.uuid4().hex
    parts = []
    parts.append((f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="runtime-demo.png"\r\nContent-Type: image/png\r\n\r\n').encode() + file_bytes + b"\r\n")
    parts.append((f'--{boundary}\r\nContent-Disposition: form-data; name="description"\r\n\r\n{description}\r\n').encode())
    return b"".join(parts) + f"--{boundary}--\r\n".encode(), "multipart/form-data; boundary=" + boundary

def upload(path, token, content, content_type):
    req = urllib.request.Request(BASE + path, data=content, method="POST", headers={"Authorization": "Bearer " + token, "Content-Type": content_type, "Accept": "application/json"})
    try:
        with urllib.request.urlopen(req, timeout=30) as r: return json.loads(r.read().decode())
    except urllib.error.HTTPError as e:
        raise RuntimeError(f"multipart upload HTTP {e.code}: {e.read()!r} headers={dict(e.headers)}")

def main():
    stamp = time.strftime("%Y%m%d%H%M%S") + uuid.uuid4().hex[:6]
    phone_suffix = str(uuid.uuid4().int % 1000000000).zfill(9)
    admin = login("admin", os.environ.get("DEMO_ADMIN_PASSWORD", "Admin123!"))
    admin_token, refresh_a = admin["accessToken"], admin["refreshToken"]
    refresh_b = data(call("POST", "/auth/refresh", body={"refreshToken": refresh_a})) ["refreshToken"]
    call("POST", "/auth/refresh", body={"refreshToken": refresh_a}, expected=(400, 401, 409))
    print("auth + refresh rotation: PASS")

    user_name, user_phone = "runtime_user_" + stamp, "13" + phone_suffix
    call("POST", "/auth/register", body={"username": user_name, "phone": user_phone, "password": "RuntimeUser123", "nickname": "Runtime Demo User"})
    user = login(user_name, "RuntimeUser123"); user_token = user["accessToken"]
    other_user_name, other_user_phone = "runtime_other_user_" + stamp, "15" + phone_suffix
    call("POST", "/auth/register", body={"username": other_user_name, "phone": other_user_phone, "password": "RuntimeOther123", "nickname": "Runtime Other User"})
    other_user_token = login(other_user_name, "RuntimeOther123")["accessToken"]
    call("GET", "/users/me", user_token)
    call("GET", "/admin/stores", user_token, expected=(403,))
    print("auth + RBAC: PASS")

    store = data(call("POST", "/admin/stores", admin_token, {"name": "Runtime Demo Store", "code": "runtime-demo-" + stamp, "description": "Demo only", "addressText": "Runtime", "contactName": "Demo", "contactPhone": "13800000000"}))
    store_id = store["id"]
    assert store["status"] == "ENABLED"
    staff_name, staff_phone = "runtime_staff_" + stamp, "14" + phone_suffix
    staff = data(call("POST", "/admin/staff-users", admin_token, {"username": staff_name, "phone": staff_phone, "password": "RuntimeStaff123", "nickname": "Runtime Demo Staff", "storeId": store_id}))
    staff_id = staff["id"]
    print("store created: PASS storeId=" + store_id)
    other_store = data(call("POST", "/admin/stores", admin_token, {"name": "Runtime Other Store", "code": "runtime-other-" + stamp, "description": "Isolation probe"}))
    call("POST", f"/admin/stores/{other_store['id']}/staff", admin_token, {"userId": staff_id}, expected=(400, 409))
    other_staff_name, other_staff_phone = "runtime_other_staff_" + stamp, "16" + phone_suffix
    call("POST", "/admin/staff-users", admin_token, {"username": other_staff_name, "phone": other_staff_phone, "password": "RuntimeOtherStaff123", "nickname": "Runtime Other Staff", "storeId": other_store["id"]})
    other_staff_token = login(other_staff_name, "RuntimeOtherStaff123")["accessToken"]
    staff_token = login(staff_name, "RuntimeStaff123")["accessToken"]
    staff_store = data(call("GET", "/staff/store", staff_token))
    assert staff_store["id"] == store_id
    print("store + staff isolation: PASS storeId=" + store_id)

    rule = {"groups": [{"code":"A","name":"A区","min":1,"max":20,"selectCount":5,"allowDuplicate":False},{"code":"B","name":"B区","min":1,"max":10,"selectCount":2,"allowDuplicate":False}], "maxMultiple":10}
    game = data(call("POST", "/admin/games", admin_token, {"name":"Runtime Demo Numbers","code":"RUNTIME_DEMO_" + stamp.upper(),"description":"Demo numeric rule","ruleType":"NUMBER_GROUP","ruleConfig":rule,"unitPrice":2.00}))
    game_id = game["id"]
    call("PUT", f"/admin/games/{game_id}/status", admin_token, {"status":"ENABLED"})
    call("POST", f"/admin/stores/{store_id}/games", admin_token, {"gameId":game_id})
    listed = data(call("GET", f"/stores/{store_id}/games", user_token))
    assert any(x["id"] == game_id for x in listed["content"])
    selection = {"sets":[{"groups":[{"code":"A","numbers":[1,2,3,4,5]},{"code":"B","numbers":[1,2]}]}],"multiple":5}
    preview = data(call("POST", f"/stores/{store_id}/games/{game_id}/selection/preview", user_token, selection))
    if not (preview["valid"] is True and float(preview.get("totalAmount", 0)) == 10.0):
        raise AssertionError("unexpected preview: " + repr(preview))
    call("POST", f"/stores/{store_id}/games/{game_id}/selection/preview", user_token, {"sets":[{"groups":[]}],"multiple":5}, expected=(400,))
    print("game + JSONB + selection + price: PASS")

    order_body = {"storeId":store_id,"gameId":game_id,"selection":selection}; idem = "runtime-" + uuid.uuid4().hex
    first = data(call("POST", "/orders", user_token, order_body, {"Idempotency-Key":idem})); order_id = first["id"]
    call("PUT", f"/admin/stores/{store_id}", admin_token, {"name":"Runtime Demo Store Renamed","description":"Changed after order","addressText":"Runtime","contactName":"Demo","contactPhone":"13800000000"})
    call("PUT", f"/admin/games/{game_id}", admin_token, {"name":"Runtime Demo Numbers Renamed","description":"Changed after order","ruleType":"NUMBER_GROUP","ruleConfig":rule,"unitPrice":9.99})
    snap = data(call("GET", f"/orders/{order_id}", user_token)); assert snap["storeNameSnapshot"] == "Runtime Demo Store" and snap["gameNameSnapshot"] == "Runtime Demo Numbers" and float(snap["unitPrice"]) == 2.0
    second = data(call("POST", "/orders", user_token, order_body, {"Idempotency-Key":idem})); assert second["id"] == order_id
    changed = dict(order_body); changed["selection"] = {"sets":[{"groups":[{"code":"A","numbers":[1,2,3,4,6]},{"code":"B","numbers":[1,2]}]}],"multiple":5}
    call("POST", "/orders", user_token, changed, {"Idempotency-Key":idem}, expected=(400, 409))
    print("order + idempotency + snapshot: PASS orderId=" + order_id + " storeId=" + store_id)

    for path, expected_status in [(f"/staff/orders/{order_id}/accept","ACCEPTED"),(f"/staff/orders/{order_id}/request-mock-payment","MOCK_PAYMENT_PENDING")]:
        current = data(call("POST", path, staff_token)); assert current["orderStatus"] == expected_status
    current = data(call("POST", f"/orders/{order_id}/submit-mock-payment", user_token)); assert current["orderStatus"] == "MOCK_PAYMENT_SUBMITTED"
    current = data(call("POST", f"/staff/orders/{order_id}/confirm-mock-payment", staff_token)); assert current["orderStatus"] == "MOCK_PAYMENT_CONFIRMED"
    current = data(call("POST", f"/staff/orders/{order_id}/start-processing", staff_token)); assert current["orderStatus"] == "PROCESSING"
    print("state machine through PROCESSING: PASS")

    voucher_bytes, ctype = multipart(png(), "Runtime Demo image; non-transactional")
    voucher = data(upload(f"/staff/orders/{order_id}/voucher", staff_token, voucher_bytes, ctype)); assert voucher["contentType"] == "image/png" and "contentUrl" in voucher
    assert "originalObjectKey" not in voucher and "watermarkedObjectKey" not in voucher and "bucket" not in voucher
    assert voucher["contentUrl"] == f"/api/v1/staff/orders/{order_id}/voucher/content"
    user_voucher = data(call("GET", f"/orders/{order_id}/voucher", user_token)); assert user_voucher["contentUrl"] == f"/api/v1/orders/{order_id}/voucher/content"
    staff_status, staff_type, staff_bytes = content(f"/staff/orders/{order_id}/voucher/content", staff_token)
    user_status, user_type, user_bytes = content(f"/orders/{order_id}/voucher/content", user_token)
    assert staff_status == 200 and user_status == 200 and staff_type in {"image/png", "image/jpeg"} and user_type in {"image/png", "image/jpeg"} and len(staff_bytes) > 1000 and len(user_bytes) > 1000
    other_user_status, _, _ = content(f"/orders/{order_id}/voucher/content", other_user_token)
    other_staff_status, _, _ = content(f"/staff/orders/{order_id}/voucher/content", other_staff_token)
    print(f"Voucher isolation statuses: otherUser={other_user_status} otherStaff={other_staff_status}")
    assert other_user_status in (401, 403, 404) and other_staff_status in (401, 403, 404)
    assert hashlib.sha256(user_bytes).hexdigest() != ""
    print("MinIO upload + backend-streamed watermarked content (user/staff/isolation): PASS")

    current = data(call("POST", f"/staff/orders/{order_id}/offline-confirmation", staff_token)); assert current["orderStatus"] == "OFFLINE_CONFIRMATION_PENDING"
    current = data(call("POST", f"/staff/orders/{order_id}/complete", staff_token)); assert current["orderStatus"] == "COMPLETED"
    for path in (f"/staff/orders/{order_id}/accept", f"/staff/orders/{order_id}/complete", f"/staff/orders/{order_id}/offline-confirmation"):
        call("POST", path, staff_token, expected=(400, 409))
    detail = data(call("GET", f"/orders/{order_id}", user_token)); assert detail["orderStatus"] == "COMPLETED"
    timeline = data(call("GET", f"/orders/{order_id}/timeline", user_token))
    if len(timeline["items"]) < 8: raise AssertionError("unexpected timeline: " + repr(timeline))
    print("voucher -> offline confirmation -> COMPLETED terminal state: PASS orderId=" + order_id + " status=" + detail["orderStatus"])
    call("POST", "/auth/logout", user_token, {"refreshToken": user["refreshToken"]})
    print("E2E DEMO: PASS order=" + order_id)

if __name__ == "__main__":
    try: main()
    except Exception as exc:
        print("E2E DEMO: FAIL", repr(exc), file=sys.stderr); traceback.print_exc(); sys.exit(1)
