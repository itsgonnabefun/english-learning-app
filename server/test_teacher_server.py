"""Tests the server against a stand-in for the Claude API. No credentials, no cost.

    python -m unittest discover server
"""
import json
import threading
import unittest
import urllib.error
import urllib.request
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

import anthropic

import teacher_server

REQUEST = {
    "topic": "My Pets", "words": ["dog", "cat"], "level": 2, "turn": 1, "max_turns": 8,
    "history": [{"who": "teacher", "text": "What pet do you like?"}, {"who": "child", "text": "dog"}],
    "also_heard": ["dock"],
}
REPLY = {"say": "A dog! What color is it?", "zh": "牠是什麼顏色？", "explain": False, "done": False, "tricky_word": ""}


class FakeClaude(BaseHTTPRequestHandler):
    seen = []
    stop_reason = "end_turn"

    def do_POST(self):
        body = json.loads(self.rfile.read(int(self.headers["Content-Length"])))
        FakeClaude.seen.append((self.path, self.headers.get("anthropic-beta"), body))
        data = json.dumps({
            "id": "msg_test", "type": "message", "role": "assistant", "model": body["model"],
            "content": [{"type": "text", "text": json.dumps(REPLY, ensure_ascii=False)}],
            "stop_reason": FakeClaude.stop_reason, "stop_sequence": None,
            "usage": {"input_tokens": 1, "output_tokens": 1},
        }).encode()
        self.send_response(200)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)

    def log_message(self, *args):
        pass


def serve(handler):
    server = ThreadingHTTPServer(("127.0.0.1", 0), handler)
    threading.Thread(target=server.serve_forever, daemon=True).start()
    return server, f"http://127.0.0.1:{server.server_port}"


class ServerTest(unittest.TestCase):
    def setUp(self):
        FakeClaude.seen.clear()
        FakeClaude.stop_reason = "end_turn"
        claude, claude_url = serve(FakeClaude)
        client = anthropic.Anthropic(api_key="test-only", base_url=claude_url, max_retries=0)
        teacher, self.url = serve(teacher_server.make_handler(client, "a-test-access-code", teacher_server.DailyLimit(3)))
        for server in (claude, teacher):
            self.addCleanup(server.server_close)
            self.addCleanup(server.shutdown)

    def post(self, body, code="a-test-access-code"):
        data = body if isinstance(body, bytes) else json.dumps(body).encode()
        request = urllib.request.Request(self.url + "/turn", data, {"Authorization": f"Bearer {code}"})
        try:
            with urllib.request.urlopen(request, timeout=10) as response:
                return response.status, json.load(response)
        except urllib.error.HTTPError as error:
            with error:
                return error.code, json.load(error)

    def test_reply_comes_back_and_the_request_is_as_intended(self):
        self.assertEqual((200, REPLY), self.post(REQUEST))
        path, beta, body = FakeClaude.seen[0]
        self.assertTrue(path.startswith("/v1/messages"))
        self.assertIn("server-side-fallback-2026-07-01", beta)
        self.assertEqual("default", body["fallbacks"])
        self.assertEqual("claude-opus-5-5", body["model"])
        self.assertEqual("low", body["output_config"]["effort"])
        self.assertNotIn("thinking", body)
        self.assertEqual(["user", "assistant", "user", "user"], [m["role"] for m in body["messages"]])
        self.assertIn("dock", body["messages"][-1]["content"])

    def test_wrong_code_and_bad_input_never_reach_claude(self):
        self.assertEqual(401, self.post(REQUEST, code="guess")[0])
        self.assertEqual(400, self.post(b"not json")[0])
        self.assertEqual(400, self.post(dict(REQUEST, level=9))[0])
        self.assertEqual([], FakeClaude.seen)

    def test_a_refusal_is_not_passed_on(self):
        FakeClaude.stop_reason = "refusal"
        self.assertEqual(502, self.post(REQUEST)[0])

    def test_daily_limit(self):
        self.assertEqual([200, 200, 200, 429], [self.post(REQUEST)[0] for _ in range(4)])


if __name__ == "__main__":
    unittest.main()
