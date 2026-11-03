#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p .build
kotlinc src/org/yuzu/yuzu_emu/x9d/X9dPolicyEngine.kt tests/PolicyTest.kt -include-runtime -d .build/x9d-policy-tests.jar
java -jar .build/x9d-policy-tests.jar
