#!/usr/bin/env python3
"""Đăng nhập bằng Authorization Code + PKCE (client dev-cli) và in các claim trong token.
Chỉ dùng thư viện chuẩn của Python. CHỈ DÙNG CHO DEV."""
import base64, hashlib, json, secrets, urllib.parse, urllib.request, webbrowser
from http.server import BaseHTTPRequestHandler, HTTPServer

ISSUER = "http://localhost:8180/realms/netflux"
CLIENT_ID = "dev-cli"
REDIRECT_URI = "http://localhost:8765/callback"

def b64url(raw):
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()

def decode(jwt):
    part = jwt.split(".")[1]
    return json.loads(base64.urlsafe_b64decode(part + "=" * (-len(part) % 4)))

verifier, state = b64url(secrets.token_bytes(48)), b64url(secrets.token_bytes(16))
auth_url = ISSUER + "/protocol/openid-connect/auth?" + urllib.parse.urlencode({
    "client_id": CLIENT_ID, "response_type": "code", "scope": "openid",
    "redirect_uri": REDIRECT_URI, "state": state,
    "code_challenge": b64url(hashlib.sha256(verifier.encode()).digest()),
    "code_challenge_method": "S256"})
result = {}

class Callback(BaseHTTPRequestHandler):
    def do_GET(self):
        url = urllib.parse.urlparse(self.path)
        query = dict(urllib.parse.parse_qsl(url.query))
        ok = url.path == "/callback" and query.get("state") == state
        if ok:
            result.update(query)
        self.send_response(200 if ok else 400)
        self.end_headers()
        self.wfile.write(b"OK, quay lai terminal." if ok else b"Bad request")
    def log_message(self, *args):
        pass

server = HTTPServer(("localhost", 8765), Callback)
print("Mở link này nếu trình duyệt không tự mở:\n" + auth_url, flush=True)
webbrowser.open(auth_url)
while not result:
    server.handle_request()
if "code" not in result:
    raise SystemExit("Đăng nhập lỗi: " + result.get("error", "?"))

body = urllib.parse.urlencode({
    "grant_type": "authorization_code", "client_id": CLIENT_ID, "code": result["code"],
    "redirect_uri": REDIRECT_URI, "code_verifier": verifier}).encode()
with urllib.request.urlopen(ISSUER + "/protocol/openid-connect/token", body) as resp:
    tokens = json.load(resp)

claims = decode(tokens["access_token"])
for key in ("iss", "aud", "sub", "sid", "email", "email_verified", "exp"):
    print(f"{key:15} {claims.get(key)}")
print("\naccess_token:\n" + tokens["access_token"])
