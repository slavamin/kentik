================================================================================
                              RAIN OR SHINE
================================================================================

1. PROBLEM STATEMENT
--------------------
A command-line utility designed to provide quick weather insights (Rain probability
 or UV Index) based on geographic coordinates. The tool helps users decide 
 whether they need an umbrella or sunscreen. It features:
 - Automatic location detection via IP-API if coordinates aren't provided.
 - Robust error handling with exponential backoff retries for network calls.
 - Dual-source secret management (supports mounted property files or env vars).
 - Modern Java 25 implementation using unnamed classes for script-like brevity.


2. PREREQUISITES
----------------
To run this tool, you need ONE of the following:

A. Local Java Environment:
   - Java SDK or JRE 25 or higher.
   - Note: Since this uses Preview features, the --enable-preview flag is required.

B. Docker Environment:
   - Docker Engine installed and running.


3. BUILD INSTRUCTIONS (DOCKER)
------------------------------
If you are using Docker, you must build the image first. Ensure the 
RainOrShine.java file and Dockerfile are in the same directory.

Run the build script:
    ./build-container.sh

Or manually:
    docker build -t rain-shine-app .


4. RUN INSTRUCTIONS
-------------------
The tool requires an OpenWeather API Key. You can provide this by:
- Creating a 'secrets.properties' file: OPENWEATHER_API_KEY=your_key (more secure)
- OR setting an environment variable: export OPENWEATHER_API_KEY=your_key (less secure)

--- OPTION A: Using Docker (Recommended) ---
Use the provided run script which handles secret mounting and env pass-through:
    ./run-container.sh <rain|shine> [lat] [lon]

Examples:
    ./run-container.sh rain               (Uses auto-location)
    ./run-container.sh shine 40.71 -74.00 (New York coordinates)

--- OPTION B: Using Local Java ---
Run the shell script (executes the source file directly):
    ./run.sh <rain|shine> [lat] [lon]

Alternatively, manual execution:
    java --enable-preview --source 25 RainOrShine.java rain


5. ARGUMENTS
------------
- <rain|shine>: Required. 'rain' checks precip. %, 'shine' checks UV Index.
- [lat] [lon]:  Optional. If omitted, the tool attempts to detect your 
                location based on your IP address.
================================================================================
