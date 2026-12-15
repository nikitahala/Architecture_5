#!/bin/sh
set -eu
image=tracker:local
docker build --target build -t tracker:tests .
docker run --rm tracker:tests
docker build -t "$image" .
docker run --rm --entrypoint sh "$image" -c 'test "$(id -u)" != 0 && test ! -e /workspace && ! command -v mvn && ls -l /app'
result=$({ printf 'start Review\n'; sleep 4; printf 'stop\nreport\ncsv\nexit\n'; } | docker run --rm -i "$image")
printf '%s\n' "$result"
printf '%s\n' "$result" | grep -Eq '^Review — [1-9][0-9]* с'
printf '%s\n' "$result" | grep -Eq '^Review,.*,[1-9][0-9]*'
