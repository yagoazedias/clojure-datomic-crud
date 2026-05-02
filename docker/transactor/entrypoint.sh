#!/bin/bash
set -e

sed -i "s|DATOMIC_LICENSE_KEY_PLACEHOLDER|${DATOMIC_LICENSE_KEY}|" transactor.properties

echo "Waiting for PostgreSQL..."
until pg_isready -h postgres -U datomic; do
  sleep 2
done

echo "Initializing SQL schema..."
bin/datomic ensure-transactor-schema transactor.properties

echo "Starting Datomic transactor..."
exec bin/transactor transactor.properties
