#!/bin/bash
set -e

for service in $(docker compose config --services); do
	echo "=== Building service: $service ==="
	docker compose build "$service"
	sleep 2
done

echo "=== All services have been built successfully ==="

docker compose up

echo "=== All services are running ==="
