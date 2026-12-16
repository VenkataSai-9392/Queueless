"""Lightweight AI Wait-Time Microservice for QueueLess (zero external dependencies)."""

from http.server import BaseHTTPRequestHandler, HTTPServer
import json
import math


def predict_wait_minutes(data: dict) -> dict:
    people_ahead = max(0, int(data.get("peopleAhead", 0)))
    base_service = max(1, int(data.get("avgServiceMinutes", 10)))
    counters = max(1, int(data.get("activeCounters", 2)))
    hour = int(data.get("hourOfDay", 11))
    completed_today = max(0, int(data.get("completedToday", 0)))
    org_type = str(data.get("organizationType", "HOSPITAL")).upper()

    is_govt_or_bank = org_type in ("BANK", "GOVERNMENT")
    if 9 <= hour <= 12:
        time_mult = 1.28 if is_govt_or_bank else 1.20
    elif hour in (13, 14):
        time_mult = 1.22 if is_govt_or_bank else 1.12
    elif 16 <= hour <= 18:
        time_mult = 1.10 if is_govt_or_bank else 1.18
    elif hour < 9 or hour >= 19:
        time_mult = 0.82
    else:
        time_mult = 1.0

    adaptive = 0.90 if completed_today >= 5 else (0.95 if completed_today >= 2 else 1.0)
    congestion = 1.0 + min(0.30, people_ahead * 0.025)
    efficiency = 1.0 if counters == 1 else counters * 0.92
    effective_per_person = (base_service * time_mult * adaptive) / efficiency

    if people_ahead == 0:
        estimated = max(2, round(effective_per_person * 0.45))
    else:
        estimated = max(2, round(people_ahead * effective_per_person * congestion))

    return {
        "estimatedMinutes": int(estimated),
        "effectiveMinutesPerToken": round(effective_per_person, 2),
        "timeMultiplier": time_mult,
    }


class AiHandler(BaseHTTPRequestHandler):
    def do_GET(self):
        if self.path == "/health":
            self._send_json(200, {"status": "UP", "service": "queueless-ai-service"})
        else:
            self._send_json(404, {"message": "Not found"})

    def do_POST(self):
        if self.path != "/predict":
            self._send_json(404, {"message": "Not found"})
            return
        length = int(self.headers.get("Content-Length", 0))
        raw = self.rfile.read(length) if length > 0 else b"{}"
        try:
            payload = json.loads(raw.decode("utf-8"))
        except json.JSONDecodeError:
            self._send_json(400, {"message": "Invalid JSON"})
            return
        self._send_json(200, predict_wait_minutes(payload))

    def _send_json(self, code: int, body: dict):
        data = json.dumps(body).encode("utf-8")
        self.send_response(code)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


if __name__ == "__main__":
    server = HTTPServer(("0.0.0.0", 5001), AiHandler)
    print("QueueLess AI Wait-Time Service listening on http://localhost:5001")
    server.serve_forever()
