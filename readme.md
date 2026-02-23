# Rain Or Shine 🌦️

A modern, lightweight Java 21 CLI utility to determine if you need an umbrella or sunscreen.

## 1. Problem Statement
A command-line utility designed to provide quick weather insights (Rain probability or UV Index) based on geographic coordinates. The tool helps users decide whether they need an umbrella or sunscreen. 

**Key Features:**
- **Automatic Location Detection**: Uses IP-API to detect coordinates via IP address if none are provided.
- **Robust Error Handling**: Implements exponential backoff retries (using bitwise shifts) for network stability.
- **Dual-Source Secret Management**: Supports mounted property files or environment variables.
- **Modern Java 21**: Utilizes Unnamed Classes and Instance Main Methods for a clean, script-like codebase.

---

## 2. Prerequisites
To run this tool, you need **ONE** of the following:

### A. Local Java Environment
- **Java SDK or JRE 21** or higher.
- *Note:* Since this uses Preview features, the `--enable-preview` flag is required.

### B. Docker Environment
- **Docker Engine** installed and running.

---

## 3. Build Instructions (Docker)
If you are using Docker, you must build the image first. Ensure the `RainOrShine.java` file and `Dockerfile` are in the same directory.

**Run the build script:**
```bash
./build.sh
