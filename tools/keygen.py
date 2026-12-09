#!/usr/bin/env python3
"""Bikin kode license: python3 tools/keygen.py [jumlah]
SALT harus sama persis dengan Store.LICENSE_SALT di app/src/main/java/id/netleszetsu/app/Store.kt"""
import hashlib, secrets, sys

SALT = "ganti-salt-ini"

for _ in range(int(sys.argv[1]) if len(sys.argv) > 1 else 1):
    r = secrets.token_hex(2).upper()
    print(f"NETL-{r}-" + hashlib.sha256((r + SALT).encode()).hexdigest()[:4].upper())
