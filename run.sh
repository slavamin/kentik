#!/bin/bash

# Usage: ./run.sh <rain|shine> [lat] [lon]

# Please, specify location of your secretes file conianing openweather.org API key via SECRETS_FILE_PATH 
# environment variable. Alternately, specify API key via  OPENWEATHER_API_KEY environment variable.
 
java --enable-preview --source 25 RainOrShine.java "$@"
