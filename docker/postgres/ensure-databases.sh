#!/bin/sh
set -eu

for database in event_db order_db notification_db file_db; do
    exists=$(psql \
        --host postgres \
        --username "$POSTGRES_USER" \
        --dbname user_db \
        --tuples-only \
        --no-align \
        --command "SELECT 1 FROM pg_database WHERE datname = '$database'")

    if [ "$exists" != "1" ]; then
        psql \
            --host postgres \
            --username "$POSTGRES_USER" \
            --dbname user_db \
            --set ON_ERROR_STOP=1 \
            --command "CREATE DATABASE \"$database\""
    fi
done
