#!/usr/bin/env python3
"""Serve deterministic synthetic WAV audio on an ephemeral, TLS-only loopback port."""
import argparse
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
import io
import json
import math
from pathlib import Path
import ssl
import struct
from threading import Lock, Thread
from urllib.parse import parse_qs, urlsplit
import wave


def audio_fixture(seconds=4):
    destination = io.BytesIO()
    with wave.open(destination, "wb") as audio:
        audio.setparams((1, 2, 16000, 0, "NONE", "not compressed"))
        audio.writeframes(b"".join(
            struct.pack("<h", round(1500 * math.sin(2 * math.pi * 270 * i / 16000))) for i in range(16000 * seconds)
        ))
    return destination.getvalue()


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--port-file", type=Path, required=True)
    parser.add_argument("--http-port-file", type=Path)
    parser.add_argument("--certificate", type=Path, required=True)
    parser.add_argument("--key", type=Path, required=True)
    args = parser.parse_args()
    wave_data = audio_fixture()
    activity_wave_data = audio_fixture(seconds=20)
    records = []
    records_lock = Lock()
    text = ("Controlled speech fixture sentence one. " * 3 +
            "Controlled speech fixture sentence two. " * 3 +
            "Controlled speech fixture sentence three. " * 3 +
            "Controlled speech fixture sentence four. " * 3)

    class Handler(BaseHTTPRequestHandler):
        protocol_version = "HTTP/1.1"

        def do_GET(self):
            target = urlsplit(self.path)
            values = parse_qs(target.query)
            if target.path == "/ready":
                self.send(200, b"ready", "text/plain")
            elif target.path == "/state":
                with records_lock:
                    body = {"requests": list(records)}
                self.send(200, json.dumps(body).encode(), "application/json")
            elif target.path == "/wave3.wav" and values.get("q") and values.get("q")[0]:
                with records_lock:
                    records.append({key: item[0] for key, item in values.items()})
                self.send(200, wave_data, "audio/wav")
            elif target.path == "/activity.wav" and values.get("q") and values.get("q")[0]:
                with records_lock:
                    records.append({key: item[0] for key, item in values.items()})
                self.send(200, activity_wave_data, "audio/wav")
            elif target.path.startswith("/text/"):
                parts = target.path.split("/")
                if len(parts) >= 4:
                    run = parts[2]
                    route = parts[3]
                    title = f"Speech Activity {run}"
                    base = f"/text/{run}"
                    if route == "search":
                        self.send(200,
                                  f"<ul class='results'><li><span class='name'>{title}</span>"
                                  f"<span class='author'>Fixture Author</span>"
                                  f"<a class='detail' href='{base}/detail'>detail</a></li></ul>".encode(),
                                  "text/html; charset=utf-8")
                    elif route == "detail":
                        self.send(200,
                                  f"<h1>{title}</h1><p class='author'>Fixture Author</p>"
                                  f"<p class='intro'>Controlled speech reading.</p>"
                                  f"<a class='toc' href='{base}/toc'>toc</a>".encode(),
                                  "text/html; charset=utf-8")
                    elif route == "toc":
                        self.send(200,
                                  f"<ol class='toc'><li><a href='{base}/chapter/1'>Chapter one</a></li></ol>".encode(),
                                  "text/html; charset=utf-8")
                    elif route == "chapter":
                        self.send(200, f"<article class='content'>{text}</article>".encode(),
                                  "text/html; charset=utf-8")
                    else:
                        self.send(404, b"unknown text route", "text/plain")
                else:
                    self.send(404, b"unknown text route", "text/plain")
            else:
                self.send(404, b"Unexpected fixture request", "text/plain")

        def send(self, status, body, mime):
            self.send_response(status)
            self.send_header("Content-Type", mime)
            self.send_header("Content-Length", str(len(body)))
            self.send_header("Connection", "close")
            self.end_headers()
            self.wfile.write(body)
            self.close_connection = True

    if args.http_port_file:
        http_server = ThreadingHTTPServer(("127.0.0.1", 0), Handler)
        args.http_port_file.write_text(str(http_server.server_port))
        Thread(target=http_server.serve_forever, daemon=True).start()

    tls = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    tls.load_cert_chain(args.certificate, args.key)
    with ThreadingHTTPServer(("127.0.0.1", 0), Handler) as server:
        server.socket = tls.wrap_socket(server.socket, server_side=True)
        args.port_file.write_text(str(server.server_port))
        print(f"TLS loopback listening: {server.server_port}", flush=True)
        server.serve_forever()


if __name__ == "__main__":
    main()
