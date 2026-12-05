#!/bin/bash
# Starts the app with Google OAuth credentials read from the client_secret JSON downloaded from Google Cloud.
# Usage: ./run.sh [path-to-client_secret.json]
set -e

JSON="${1:-$(ls ~/Downloads/client_secret_*.apps.googleusercontent.com.json 2>/dev/null | head -1)}"
if [ ! -f "$JSON" ]; then
  echo "Google client_secret JSON not found. Pass its path: ./run.sh /path/to/client_secret.json"
  exit 1
fi

export GOOGLE_CLIENT_ID=$(python3 -c "import json,sys; print(json.load(open(sys.argv[1]))['web']['client_id'])" "$JSON")
export GOOGLE_CLIENT_SECRET=$(python3 -c "import json,sys; print(json.load(open(sys.argv[1]))['web']['client_secret'])" "$JSON")

export DB_USERNAME="${DB_USERNAME:-root}"
if [ -z "${DB_PASSWORD+x}" ]; then
  read -s -p "MySQL password for $DB_USERNAME: " DB_PASSWORD; echo
  export DB_PASSWORD
fi
if [ -z "$ADMIN_EMAILS" ]; then
  read -p "Admin Gmail address(es), comma separated: " ADMIN_EMAILS
  export ADMIN_EMAILS
fi

cd "$(dirname "$0")"
mvn spring-boot:run
