import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpClient;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;

final String SECRETS_FILE_PATH = "/secrets.properties";
final String OPENWATHER_API_KEY_NAME = "OPENWEATHER_API_KEY";
final String LOCATION_SERVICE_URL = "http://ip-api.com/json";
// final String WHEATHER_SERVICE_URL = "https://api.openweathermap.org/data/2.5/weather?lat=%f&lon=%f&appid=%s";
final String WHEATHER_SERVICE_URL = "https://api.openweathermap.org/data/3.0/onecall?lat=%f&lon=%f&appid=%s";
final int MAX_RETRIES = 3;

void main(String[] args) {
    if (args.length < 1) {
        System.err.println("Usage: java RainOrShine <rain|shine> [lat] [lon]");
        System.exit(1);
    }

    if (args.length == 2) {
        System.err.println("lat and lon pair must be provided.");
        System.exit(1);
    }

    String rainShineSwitch = args[0].toLowerCase();
    HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    try {
        String apiKey = null;

        String secretsFilePath = System.getenv(SECRETS_FILE_PATH) != null ?
                System.getenv(SECRETS_FILE_PATH) : SECRETS_FILE_PATH;

        // Try reading api key from the mounted secrets file
        if (Files.exists(Paths.get(secretsFilePath))) {
            List<String> lines = Files.readAllLines(Paths.get(secretsFilePath));
            for (String line : lines) {
                if (line.trim().startsWith(OPENWATHER_API_KEY_NAME + "=")) {
                    apiKey = line.split("=", 2)[1].trim();
                    break;
                }
            }
        }

        if(apiKey == null) {
            // Fall back to env var
            String envKey = System.getenv(OPENWATHER_API_KEY_NAME);

            if (envKey != null && !envKey.isBlank()) {
                apiKey = envKey;
            }
            else {
                throw new RuntimeException("API Key '" + OPENWATHER_API_KEY_NAME + "' not found in " + SECRETS_FILE_PATH + " or environment.");
            }
        }

        double lat, lon;

        if (args.length >= 3) {
            lat = Double.parseDouble(args[1]);
            lon = Double.parseDouble(args[2]);
        } else {
            // ip-api is good enough for this
            double[] coords = getLocationCoordnates(client,LOCATION_SERVICE_URL);
            lat = coords[0];
            lon = coords[1];
            System.err.println("INFO: Detected Location: " + lat + ", " + lon);
        }

        String weatherUrl = String.format(WHEATHER_SERVICE_URL, lat, lon, apiKey);
        String weatherData = getWheatherData(client, weatherUrl);

        if ("rain".equals(rainShineSwitch)) {
            double percent = parseJson(weatherData, "pop") * 100;
            System.out.println("Chance of rain: " + (int) percent + "%");
            boolean willRain = percent > 5.0;
            System.out.println(willRain);
        } else if ("shine".equals(rainShineSwitch)) {
            double uvi = parseJson(weatherData, "uvi");
            System.out.println("Predicted UV index: " + uvi);
            boolean willUvi = uvi > 3.0;
            System.out.println(willUvi);
        }
        else {
            throw new RuntimeException("Invalid argument: " + rainShineSwitch);
        }
    } catch (Exception e) {
        System.err.println("ERROR: " + e.getMessage());
        System.exit(1);
    }
}

double[] getLocationCoordnates(HttpClient client, String url) throws Exception {
    String json = getDataFromExternalService(client, url);
    return new double[] { parseJson(json, "lat"), parseJson(json, "lon") };
}

String getWheatherData(HttpClient client, String url) throws Exception {
    return getDataFromExternalService(client, url);
}

String getDataFromExternalService(HttpClient client, String url) throws Exception {
    int retries = 0;

    while (true) {
        try {
            HttpRequest req = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();
            HttpResponse<String> resp = client.send(req, HttpResponse.BodyHandlers.ofString());

            if (resp.statusCode() == 200) {
                return resp.body();
            }
            else {
                throw new RuntimeException("Failed to get data from " + url + " (status " + resp.statusCode() + ")");
            }
        } catch (Exception e) {
            if (++retries > MAX_RETRIES) {
                throw e;
            }

            long waitTime = (1L << retries) * 1000;

            System.err.println("ERROR: Request failed. Retrying in " + (waitTime / 1000) + " seconds ... (" + retries + ")");
            Thread.sleep(waitTime);
        }
    }
}

// Quick and dirty JSON parsing
double parseJson(String json, String key) {
    String skey = "\"" + key + "\":";
    int ind = json.indexOf(skey);

    if (ind == -1) {
        return 0.0;
    }

    int begin = ind + skey.length();

    while (begin < json.length() && !Character.isDigit(json.charAt(begin)) &&
            json.charAt(begin) != '-' && json.charAt(begin) != '.') {
        ++begin;
    }

    int end = begin;

    while (end < json.length() && (Character.isDigit(json.charAt(end)) ||
            json.charAt(end) == '.' || json.charAt(end) == '-')) {
        ++end;
    }

    return Double.parseDouble(json.substring(begin, end));
}
