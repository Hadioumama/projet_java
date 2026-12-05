import services.WeatherService;

public class TestWeather {
    public static void main(String[] args) {
        WeatherService meteo = new WeatherService();
        for (WeatherService.Day j : meteo.load(34.03, -5.00)) {
            System.out.println(j.date() + "  max " + j.tempMax()
                    + "  min " + j.tempMin()
                    + "  " + WeatherService.cleTexte(j.code()));
        }
    }
}