#!/usr/bin/env sh
cd "$(dirname "$0")"
exec java -jar receiptbook.jar --server.address=127.0.0.1
