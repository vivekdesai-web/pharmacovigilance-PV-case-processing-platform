# PV Case Processor

Spring Boot service for pharmacovigilance (PV) case processing. It handles merging follow-up cases and generating diff annotations.

## Build and Run
```bash
./gradlew bootRun
```
The application will run on port `8080` by default. On startup, it pre-loads `PV-2026-0451` into memory.

## Merge Behavior

When a follow-up is POSTed, each field is processed and assigned a status in the merged result:
- Same value as stored version: `status: "unchanged"`
- Different value: `status: "overridden"`, with `previous_value` populated
- New field: `status: "new"`
- **Missing in follow-up but in stored**: `status: "retained"`. 
  - **Reasoning**: A follow-up payload may just be a partial update or the AI might have failed to extract an existing data point in the latest run. It's safer to retain previously extracted valid information and present it to the human reviewer rather than silently deleting it. The reviewer can always remove it if invalid.

## Examples

### 1. Health Check
```bash
curl -X GET http://localhost:8080/health
```

### 2. Get Case (Initial State)
```bash
curl -X GET http://localhost:8080/cases/PV-2026-0451
```

### 3. Add Follow-Up (Merge)
```bash
curl -X POST http://localhost:8080/cases/PV-2026-0451/follow-ups \
-H "Content-Type: application/json" \
-d '{
  "extracted_at": "2026-04-10T10:00:00Z",
  "missing_fields": ["patient.weight_kg"],
  "sections": {
    "patient": {
      "initials": {
        "value": "M.K.",
        "confidence": 0.98,
        "source": "p.2 §1"
      },
      "age": {
        "value": "63",
        "confidence": 0.95,
        "source": "p.2 §2"
      },
      "height_cm": {
        "value": "180",
        "confidence": 0.92,
        "source": "p.2 §2"
      }
    }
  }
}'
```

### 4. Create a Reviewer Query
```bash
curl -X POST http://localhost:8080/queries \
-H "Content-Type: application/json" \
-d '{
  "caseId": "PV-2026-0451",
  "fieldPath": "patient.age",
  "question": "Is the age 62 or 63?"
}'
```

### 5. List Queries for Case
```bash
curl -X GET "http://localhost:8080/queries?caseId=PV-2026-0451"
```

## Operations

This section is for the on-call engineer at 2am. Here is how you run, monitor, back up, and troubleshoot the service.

### Quick Start
Use the `Makefile` as the entrypoint for common operations:
- **Build Docker image**: `make build`
- **Start service**: `make start`
- **Tail logs**: `make logs`
- **Stop service**: `make stop`

### Build and Deploy
We use a multi-stage Docker build to keep the image small and secure. It runs under a non-root `spring` user on a pinned `eclipse-temurin:21-jre-jammy` base image.
```bash
make build
make start
```
The application runs on port `8080`.

### Health Verification
The Docker container has a built-in healthcheck. You can verify it with:
```bash
docker ps
# Look for "Up X minutes (healthy)"
```
Or query the health endpoint manually:
```bash
curl -f http://localhost:8080/health
```

### Backing Up Data
The service keeps all data in memory. To securely fetch and back up all cases:
```bash
make backup
```
This runs `ops/backup.sh`, which queries the API, formats the JSON using `jq`, and writes it to `backups/cases_backup_YYYYMMDD_HHMMSS.json`. It is safe to schedule as a cron job.

### Restoring Data
To restore a specific backup file idempotently:
```bash
make restore FILE=backups/cases_backup_20260621_120000.json
```
**Dry Run**: To see what would be restored without making changes, use:
```bash
./ops/restore.sh --dry-run backups/cases_backup_20260621_120000.json
```

### Troubleshooting / Runbook
**1. Container fails to start or exits immediately**
- Run `make logs` to see the stack trace.
- Check if port `8080` is already in use on the host system.
- If it's a memory issue, adjust Docker resource limits.

**2. API requests are failing (5xx errors or connection refused)**
- Check container health status: `docker ps`.
- Tail the logs: `make logs` to catch null pointer exceptions or parsing errors.
- Ensure the payload strictly matches the expected JSON structure.

**3. Data appears missing after a restart**
- The service relies on in-memory storage. A restart wipes the state back to the bootstrap data (`PV-2026-0451`).
- Run `make restore FILE=...` with the latest backup file to bring the state back online.
