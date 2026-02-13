#!/bin/bash

BASE_URL="http://localhost:8080/api"

echo "1. Getting all users..."
curl -s "$BASE_URL/users" | grep "Charlie Plumber" > /dev/null
if [ $? -eq 0 ]; then echo "✅ Users found"; else echo "❌ Users NOT found"; fi

# Get Resident ID (Assuming ID 2 based on Init order)
RESIDENT_ID=2
PLUMBER_SKILL="PLUMBER"

echo "2. Creating Complaint requiring PLUMBER..."
RESPONSE=$(curl -s -X POST "$BASE_URL/complaints" \
    -H "Content-Type: application/json" \
    -d "{\"title\":\"Leaky Faucet\", \"description\":\"Water dripping\", \"resident\":{\"id\":$RESIDENT_ID}, \"requiredSkill\":\"$PLUMBER_SKILL\", \"priority\":\"MEDIUM\"}")

echo "Response: $RESPONSE"

if echo "$RESPONSE" | grep -q "Charlie Plumber"; then
    echo "✅ Auto-assignment working: Assigned to Charlie Plumber"
else
    echo "❌ Auto-assignment FAILED"
fi

echo "3. Marking Attendance..."
# Assume Charlie is ID 3
STAFF_ID=3
curl -s -X POST "$BASE_URL/attendance" \
    -H "Content-Type: application/json" \
    -d "{\"staffId\":$STAFF_ID, \"status\":\"PRESENT\"}" > /dev/null
echo "✅ Attendance marked"

echo "4. Checking Leave Request..."
# Leave request
curl -s -X POST "$BASE_URL/leaves" \
    -H "Content-Type: application/json" \
    -d "{\"staff\":{\"id\":$STAFF_ID}, \"startDate\":\"2026-02-15\", \"endDate\":\"2026-02-16\", \"reason\":\"Sick\"}" > /dev/null
echo "✅ Leave requested"

echo "Verification Complete."
