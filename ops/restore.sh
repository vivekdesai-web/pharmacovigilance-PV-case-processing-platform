#!/usr/bin/env bash
set -euo pipefail

API_URL="http://localhost:8080/cases"
DRY_RUN=0

usage() {
    echo "Usage: $0 [--dry-run] <backup-file.json>"
    echo "Restores cases from a backup file."
    echo "Options:"
    echo "  --dry-run   Show what would be restored without actually making changes"
}

if [ $# -eq 0 ]; then
    usage
    exit 1
fi

if [ "$1" = "--help" ]; then
    usage
    exit 0
fi

if [ "$1" = "--dry-run" ]; then
    DRY_RUN=1
    shift
    if [ $# -eq 0 ]; then
        usage
        exit 1
    fi
fi

BACKUP_FILE="$1"

if [ ! -f "$BACKUP_FILE" ]; then
    echo "Error: File $BACKUP_FILE not found." >&2
    exit 1
fi

# Ensure jq is installed
if ! command -v jq >/dev/null 2>&1; then
    echo "Error: 'jq' is required but not installed." >&2
    exit 1
fi

if ! jq -e . >/dev/null 2>&1 < "$BACKUP_FILE"; then
    echo "Error: $BACKUP_FILE is not valid JSON." >&2
    exit 1
fi

COUNT=$(jq '. | length' "$BACKUP_FILE")
echo "Found $COUNT cases in $BACKUP_FILE."

if [ "$COUNT" -eq 0 ]; then
    echo "Nothing to restore."
    exit 0
fi

for i in $(seq 0 $((COUNT-1))); do
    case_json=$(jq -c ".[$i]" "$BACKUP_FILE")
    case_id=$(echo "$case_json" | jq -r '.case_id')
    
    if [ "$case_id" = "null" ] || [ -z "$case_id" ]; then
        echo "Warning: Skipped case at index $i because it has no case_id." >&2
        continue
    fi
    
    if [ $DRY_RUN -eq 1 ]; then
        echo "[DRY RUN] Would restore case: $case_id"
    else
        echo "Restoring case: $case_id..."
        # Use PUT to overwrite/restore idempotently
        response_code=$(curl -s -w "%{http_code}" -o /dev/null -X PUT "${API_URL}/${case_id}" \
            -H "Content-Type: application/json" \
            -d "$case_json")
        
        if [ "$response_code" != "200" ]; then
            echo "Error: Failed to restore $case_id. HTTP Status: $response_code" >&2
            exit 1
        fi
    fi
done

echo "Restore complete."
