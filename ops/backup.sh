#!/usr/bin/env bash
set -euo pipefail

# Fetches all known cases and writes them to a timestamped JSON file.
# Safe to be scheduled as a cron job.

BACKUP_DIR="backups"
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")
BACKUP_FILE="${BACKUP_DIR}/cases_backup_${TIMESTAMP}.json"
API_URL="http://localhost:8080/cases"

log() {
    echo "[$(date +'%Y-%m-%dT%H:%M:%S%z')] $*" >&2
}

# Ensure jq is installed
if ! command -v jq >/dev/null 2>&1; then
    log "ERROR: 'jq' is required but not installed."
    exit 1
fi

mkdir -p "$BACKUP_DIR"

log "Starting backup from $API_URL..."

# Fetch all cases and format them with jq
if ! curl -s -f "$API_URL" | jq '.' > "$BACKUP_FILE"; then
    log "ERROR: Failed to fetch cases or parse response with jq. Is the service running?"
    exit 1
fi

COUNT=$(jq '. | length' "$BACKUP_FILE")
log "Backup successful: $COUNT cases written to $BACKUP_FILE"
