#!/usr/bin/env bash
set -eo pipefail

check_docker() {
    if ! docker info >/dev/null 2>&1; then
        echo "Error: Docker is not running or not accessible." >&2
        exit 1
    fi
}

usage() {
    echo "Usage: $0 <command>"
    echo "Commands:"
    echo "  build   Build the Docker image"
    echo "  start   Start the service in the background via Docker Compose"
    echo "  stop    Stop the service"
    echo "  logs    Tail the logs of the service"
    echo "  test    Run the local unit tests via Gradle"
    echo "  clean   Remove the service containers, images, and local build directory"
    echo "  --help  Show this help output"
}

COMMAND=${1:-}

if [ -z "$COMMAND" ] || [ "$COMMAND" = "--help" ]; then
    usage
    exit 0
fi

case "$COMMAND" in
    build)
        check_docker
        docker compose build
        ;;
    start)
        check_docker
        docker compose up -d
        ;;
    stop)
        check_docker
        docker compose down
        ;;
    logs)
        check_docker
        docker compose logs -f
        ;;
    test)
        ./gradlew test
        ;;
    clean)
        check_docker
        docker compose down -v --rmi all
        ./gradlew clean
        ;;
    *)
        echo "Unknown command: $COMMAND" >&2
        usage
        exit 1
        ;;
esac
