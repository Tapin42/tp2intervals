#!/bin/bash
# Diagnostic script to verify TrainingPeaks config and planned-workouts API.
# Usage: ./scripts/check-tp-config.sh [BASE_URL]
# Default BASE_URL: http://localhost:8080

BASE_URL="${1:-http://localhost:8080}"

echo "=== 1. Checking if config was saved (training-peaks.auth-cookie) ==="
CONFIG=$(curl -s "$BASE_URL/api/configuration")
COOKIE=$(echo "$CONFIG" | sed -n 's/.*"training-peaks.auth-cookie":"\([^"]*\)".*/\1/p')
if [ -z "$COOKIE" ]; then
  echo "  No training-peaks.auth-cookie found in config."
  echo "  Full config: $CONFIG"
else
  PREFIX="${COOKIE:0:50}"
  echo "  Cookie found: ${PREFIX}... (length: ${#COOKIE})"
  echo "  Starts with: ${COOKIE:0:20}"
fi

echo ""
echo "=== 2. Checking TrainingPeaks platform status ==="
TP_STATUS=$(curl -s "$BASE_URL/api/configuration/TRAINING_PEAKS")
echo "  $TP_STATUS"

echo ""
echo "=== 3. Testing planned-workouts API ==="
TODAY=$(date +%Y-%m-%d)
END=$(date -v+7d +%Y-%m-%d 2>/dev/null || date -d "+7 days" +%Y-%m-%d 2>/dev/null)
WORKOUTS=$(curl -s -w "\nHTTP_CODE:%{http_code}" "$BASE_URL/api/planned-workouts?startDate=$TODAY&endDate=$END&platform=TRAINING_PEAKS")
HTTP_CODE=$(echo "$WORKOUTS" | grep "HTTP_CODE:" | cut -d: -f2)
BODY=$(echo "$WORKOUTS" | sed '/HTTP_CODE:/d')
echo "  HTTP status: $HTTP_CODE"
if [ "$HTTP_CODE" = "200" ]; then
  COUNT=$(echo "$BODY" | grep -o '"name"' | wc -l | tr -d ' ')
  echo "  Workouts returned: $COUNT"
else
  echo "  Response: $BODY"
fi

echo ""
echo "=== 4. If you get 401/500: Access token cache ==="
echo "  After updating the cookie, the OLD access token may be cached for up to 50 min."
echo "  Fix: Restart tp2intervals (or save config again to clear cache)."
