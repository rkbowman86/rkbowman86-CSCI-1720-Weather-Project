import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Scanner;
import org.json.JSONObject;
import org.json.JSONException;

public class WeatherApp {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);
        String tryAgain = "yes";

        while (tryAgain.equalsIgnoreCase("yes")) {

            // Get the user's city
            System.out.println("Enter your city: ");
            System.out.println();
            String city = scanner.nextLine();
            System.out.println();
            System.out.println("Press Enter to get recommended clothing for today's weather in your city");
            scanner.nextLine();

            // Get latitude and longitude
            double[] coordinates = getCoordinates(city);

            double latitude = coordinates[0];
            double longitude = coordinates[1];

            // Get weather data
            double[] weather = getWeather(latitude, longitude);

            double maxTemp = weather[0];
            double minTemp = weather[1];
            double precipitationChance = weather[2];
            // Creates average temperature variable, which the program uses to determine the recommended clothing for the day.El
            double averageTemp = (maxTemp + minTemp) / 2;

            // Generate recommendations
            String clothing = recommendClothing(averageTemp);
            String rainGear = recommendRainGear(precipitationChance, averageTemp);

            // Display results
            System.out.println("\nToday's weather in " + city);
            System.out.println("High: " + maxTemp + " F");
            System.out.println("Low: " + minTemp + " F");
            System.out.println("Precipitation chance: " 
                    + precipitationChance + "%");

            System.out.println("\nRecommended clothing:");
            System.out.println(clothing);
            System.out.println(rainGear);

            // Give the user the option to check another city
            System.out.println();
            System.out.println("Type \"yes\" to check the weather and get a clothing recommendation for a different city, or press Enter to end the program.");
            System.out.println();

            tryAgain = scanner.nextLine();
            System.out.println();
        }

        scanner.close();
    }


    // Retrieves coordinates using the geocoding API
    public static double[] getCoordinates(String city) throws Exception {

        // Build Geocoding API URL, where coordinates for city will be retrieved.
        String formattedCity = city.replace(" ", "+");
        String coordinateURL = "https://geocoding-api.open-meteo.com/v1/search?name=" + formattedCity + "&count=1";

        HttpClient client = HttpClient.newHttpClient();

        // Build HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(coordinateURL))
                .GET()
                .build();

        double latitude = 0;
        double longitude = 0;

        // Sends HTTP request
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Checks if request was successful
        if (response.statusCode() == 200) {

            // If request is successful, creates a JSON object from the response
            JSONObject json = new JSONObject(response.body());

            // Retrieves data from the first city in the response array
            JSONObject cityData = json.getJSONArray("results").getJSONObject(0);
            latitude = cityData.getDouble("latitude");
            longitude = cityData.getDouble("longitude");

        } else {

            // Prints an error message if data cannot be retrieved
            System.out.println("Error retrieving coordinates.");
        }

        return new double[] {latitude, longitude};
    }


    // Retrieves weather using latitude and longitude
    public static double[] getWeather(double latitude, double longitude) throws Exception {

        // Build weather API URL
        String weatherURL = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude + "&longitude=" + longitude + "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max" + "&temperature_unit=fahrenheit" + "&timezone=auto" + "&forecast_days=1";

        HttpClient client = HttpClient.newHttpClient();

        // Build HTTP request
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(weatherURL))
                .GET()
                .build();

        double maxTemp = 0;
        double minTemp = 0;
        double precipitationChance = 0;

        // Sends HTTP request
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        // Checks if request was successful
        if (response.statusCode() == 200) {

            // Converts response to JSON object
            JSONObject json = new JSONObject(response.body());

            // Retrieves object named daily
            JSONObject dailyData = json.getJSONObject("daily");

            // Retrieves minimum temperature, maximum temperature, and chance of precipitation
            maxTemp = dailyData.getJSONArray("temperature_2m_max").getDouble(0);
            minTemp = dailyData.getJSONArray("temperature_2m_min").getDouble(0);
            precipitationChance = dailyData.getJSONArray("precipitation_probability_max").getDouble(0);

        } else {
            System.out.println("Error retrieving weather data.");
        }

        return new double[] {maxTemp, minTemp, precipitationChance};
    }


    // Determines clothing based on temperature
    public static String recommendClothing(double averageTemp) {

        // The average temperature for the day is used to give the clothing recommendation
        String clothing = "";

        if (averageTemp >= 80) {
            clothing = "T-shirt and shorts.";
        } else if (averageTemp >= 70) {
            clothing = "T-shirt and pants.";
        } else if (averageTemp >= 60) {
            clothing = "Long sleeve shirt and pants.";
        } else if (averageTemp >= 50) {
            clothing = "Sweatshirt and pants.";
        } else if (averageTemp >= 40) {
            clothing = "Jacket and pants.";
        } else if (averageTemp >= 32) {
            clothing = "Heavy jacket and warm pants.";
        } else {
            clothing = "Winter jacket and warm pants.";
        }

        return clothing;
    }


    // Determines rain gear based on precipitation chance
    public static String recommendRainGear(double precipitationChance, double averageTemp) {

        String rainGear = "";

        if (precipitationChance >= 35 && averageTemp >= 33) {
            rainGear = "Rain jacket.";
        } else if (precipitationChance >= 35 && averageTemp < 33) {
            rainGear = "Snow jacket.";
        } else {
            rainGear = "No additional rain gear needed.";
        }

        return rainGear;
    }
}