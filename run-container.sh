#!/bin/bash

# Usage: ./run-container.sh <rain|shine> [lat] [lon]

# Please, specify location of your secretes file conianing openweather.org API key via SECRETS_FILE_PATH 
# environment variable. Alternately, specify API key via  OPENWEATHER_API_KEY environment variable.

HOST_SECRETS_PATH="${SECRETS_FILE_PATH:-$(pwd)/secrets.properties}"

VOLUME_BIND=""

if [ -f "$HOST_SECRETS_PATH" ]; then
    echo "INFO: Mounting secrets from $HOST_SECRETS_PATH"
    VOLUME_BIND="-v $HOST_SECRETS_PATH:/secrets.properties:ro"
else
    echo "INFO: No secret file found at $HOST_SECRETS_PATH. Relying on environment variables."
fi

docker run --rm $VOLUME_BIND -e OPENWEATHER_API_KEY="$OPENWEATHER_API_KEY" rain-shine-app "$@"
