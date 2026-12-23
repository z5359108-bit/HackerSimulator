#!/usr/bin/env python3
import os, socket, threading, base64, sys, urllib.parse as up

u = os.environ.get('https_proxy') or os.environ.get('HTTPS_PROXY') or ''
p = up.urlparse(u)
PH, PP = p.hostname, p.port or 80
AUTH = base64.b64encode(f"{up.unquote(p.username or '')}:{up.unquote(p.password or '')}".encode()).decode()

def pipe(a, b):
    try:
        while True:
            d = a.recv(65536)
            if not d: break
            b.sendall(d)
    except OSError: pass
    finally:
        try: a.shutdown(socket.SHUT_RDWR)
        except OSError: pass
        try: b.shutdown(socket.SHUT_RDWR)
        except OSError: pass

def handle(client):
    try:
        client.settimeout(60)
        req = b''
        while b'\r\n\r\n' not in req:
            d = client.recv(65536)
            if not d: return
            req += d
            if len(req) > 256*1024: return
        head, _, rest = req.partition(b'\r\n\r\n')
        lines = head.split(b'\r\n')
        method, target, ver = lines[0].split(b' ', 2)
        proxy = socket.create_connection((PH, PP), timeout=30)
        proxy.settimeout(60)
        if method == b'CONNECT':
            newreq = b'CONNECT ' + target + b' HTTP/1.1\r\nHost: ' + target.split(b':')[0] + \
                     b'\r\nProxy-Authorization: Basic ' + AUTH.encode() + b'\r\n\r\n'
            proxy.sendall(newreq)
            resp = b''
            while b'\r\n\r\n' not in resp:
                d = proxy.recv(65536)
                if not d: return
                resp += d
            status = resp.split(b'\r\n', 1)[0]
            client.sendall(status + b'\r\n\r\n')
            if b' 200 ' not in status:
                proxy.close(); client.close(); return
            t1 = threading.Thread(target=pipe, args=(client, proxy), daemon=True)
            t2 = threading.Thread(target=pipe, args=(proxy, client), daemon=True)
            t1.start(); t2.start(); t1.join(); t2.join()
        else:
            # absolute-URI + auth for plain http
            newlines = [method + b' ' + target + b' ' + ver]
            for l in lines[1:]:
                if l.lower().startswith(b'proxy-authorization:'): continue
                newlines.append(l)
            newlines.append(b'Proxy-Authorization: Basic ' + AUTH.encode())
            proxy.sendall(b'\r\n'.join(newlines) + b'\r\n\r\n' + rest)
            t1 = threading.Thread(target=pipe, args=(client, proxy), daemon=True)
            t2 = threading.Thread(target=pipe, args=(proxy, client), daemon=True)
            t1.start(); t2.start(); t1.join(); t2.join()
    except OSError:
        pass
    finally:
        try: client.close()
        except OSError: pass

def main():
    srv = socket.socket(socket.AF_INET, socket.SOCK_STREAM)
    srv.setsockopt(socket.SOL_SOCKET, socket.SO_REUSEADDR, 1)
    srv.bind(('127.0.0.1', 8888))
    srv.listen(64)
    print('auth relay on 127.0.0.1:8888 -> ' + PH + ':' + str(PP), flush=True)
    while True:
        c, _ = srv.accept()
        threading.Thread(target=handle, args=(c,), daemon=True).start()

if __name__ == '__main__':
    main()
