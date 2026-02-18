#!/bin/bash

USERS=(
  "Aarav"
  "Vihaan"
  "Ishaan"
  "Reyansh"
  "Arjun"
  "Aditya"
  "Kabir"
  "Vivaan"
  "Krishna"
  "Rohan"
)

while true
do
  USER=${USERS[$RANDOM % ${#USERS[@]}]}
  SCORE=$(( ( RANDOM % 50 ) + 1 ))

  echo "Sending $SCORE points to $USER"

  curl -s -X POST http://localhost:8080/score \
       -H "Content-Type: application/json" \
       -d "{\"userId\":\"$USER\",\"score\":$SCORE}"

  sleep 1
done
