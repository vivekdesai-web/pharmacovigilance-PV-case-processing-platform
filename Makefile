.PHONY: help build start stop logs test clean backup restore

help:
	@echo "Available targets:"
	@echo "  build    - Build the Docker image"
	@echo "  start    - Start the service"
	@echo "  stop     - Stop the service"
	@echo "  logs     - Tail the service logs"
	@echo "  test     - Run tests locally"
	@echo "  clean    - Remove Docker containers and local build artifacts"
	@echo "  backup   - Backup cases to the backups/ directory"
	@echo "  restore  - Restore cases from a backup file (requires FILE=...)"

build:
	./ops/run.sh build

start:
	./ops/run.sh start

stop:
	./ops/run.sh stop

logs:
	./ops/run.sh logs

test:
	./ops/run.sh test

clean:
	./ops/run.sh clean

backup:
	./ops/backup.sh

restore:
	@if [ -z "$(FILE)" ]; then echo "Error: FILE argument is required. Usage: make restore FILE=backups/backup-123.json"; exit 1; fi
	./ops/restore.sh $(FILE)
