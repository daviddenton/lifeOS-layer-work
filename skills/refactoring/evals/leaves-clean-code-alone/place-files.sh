#!/usr/bin/env bash
set -eu
cp -R "$(dirname "$0")/files/." .
git init -q
git config user.name Tester
git config user.email tester@example.invalid
git add src/main
git commit -q -m "Price a basket"
