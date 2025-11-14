package vn.weatherflow.service.geolocation;

import vn.weatherflow.data.models.LocationData;

import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

public class CapitalCityResolver {
    private final Map<String, LocationData> capitals = new HashMap<>();

    public CapitalCityResolver() {
        capitals.put("VN", LocationData.builder()
            .cityName("Hanoi").country("Vietnam").countryCode("VN")
            .latitude(21.0285).longitude(105.8542)
            .timezone("Asia/Ho_Chi_Minh")
            .build());
        capitals.put("GB", LocationData.builder()
            .cityName("London").country("United Kingdom").countryCode("GB")
            .latitude(51.5074).longitude(-0.1278)
            .timezone("Europe/London")
            .build());
        capitals.put("JP", LocationData.builder()
            .cityName("Tokyo").country("Japan").countryCode("JP")
            .latitude(35.6762).longitude(139.6503)
            .timezone("Asia/Tokyo")
            .build());
        capitals.put("US", LocationData.builder()
            .cityName("Washington, D.C.").country("United States").countryCode("US")
            .latitude(38.9072).longitude(-77.0369)
            .timezone("America/New_York")
            .build());
        capitals.put("FR", LocationData.builder()
            .cityName("Paris").country("France").countryCode("FR")
            .latitude(48.8566).longitude(2.3522)
            .timezone("Europe/Paris")
            .build());
        capitals.put("DE", LocationData.builder()
            .cityName("Berlin").country("Germany").countryCode("DE")
            .latitude(52.5200).longitude(13.4050)
            .timezone("Europe/Berlin")
            .build());
        capitals.put("CA", LocationData.builder()
            .cityName("Ottawa").country("Canada").countryCode("CA")
            .latitude(45.4215).longitude(-75.6972)
            .timezone("America/Toronto")
            .build());
        capitals.put("AU", LocationData.builder()
            .cityName("Canberra").country("Australia").countryCode("AU")
            .latitude(-35.2809).longitude(149.1300)
            .timezone("Australia/Sydney")
            .build());
        capitals.put("IT", LocationData.builder().cityName("Rome").country("Italy").countryCode("IT").latitude(41.9028).longitude(12.4964).timezone("Europe/Rome").build());
        capitals.put("ES", LocationData.builder().cityName("Madrid").country("Spain").countryCode("ES").latitude(40.4168).longitude(-3.7038).timezone("Europe/Madrid").build());
        capitals.put("NL", LocationData.builder().cityName("Amsterdam").country("Netherlands").countryCode("NL").latitude(52.3676).longitude(4.9041).timezone("Europe/Amsterdam").build());
        capitals.put("SE", LocationData.builder().cityName("Stockholm").country("Sweden").countryCode("SE").latitude(59.3293).longitude(18.0686).timezone("Europe/Stockholm").build());
        capitals.put("NO", LocationData.builder().cityName("Oslo").country("Norway").countryCode("NO").latitude(59.9139).longitude(10.7522).timezone("Europe/Oslo").build());
        capitals.put("FI", LocationData.builder().cityName("Helsinki").country("Finland").countryCode("FI").latitude(60.1699).longitude(24.9384).timezone("Europe/Helsinki").build());
        capitals.put("DK", LocationData.builder().cityName("Copenhagen").country("Denmark").countryCode("DK").latitude(55.6761).longitude(12.5683).timezone("Europe/Copenhagen").build());
        capitals.put("CH", LocationData.builder().cityName("Bern").country("Switzerland").countryCode("CH").latitude(46.9480).longitude(7.4474).timezone("Europe/Zurich").build());
        capitals.put("AT", LocationData.builder().cityName("Vienna").country("Austria").countryCode("AT").latitude(48.2082).longitude(16.3738).timezone("Europe/Vienna").build());
        capitals.put("BE", LocationData.builder().cityName("Brussels").country("Belgium").countryCode("BE").latitude(50.8503).longitude(4.3517).timezone("Europe/Brussels").build());
        capitals.put("PL", LocationData.builder().cityName("Warsaw").country("Poland").countryCode("PL").latitude(52.2297).longitude(21.0122).timezone("Europe/Warsaw").build());
        capitals.put("CZ", LocationData.builder().cityName("Prague").country("Czechia").countryCode("CZ").latitude(50.0755).longitude(14.4378).timezone("Europe/Prague").build());
        capitals.put("PT", LocationData.builder().cityName("Lisbon").country("Portugal").countryCode("PT").latitude(38.7223).longitude(-9.1393).timezone("Europe/Lisbon").build());
        capitals.put("IE", LocationData.builder().cityName("Dublin").country("Ireland").countryCode("IE").latitude(53.3498).longitude(-6.2603).timezone("Europe/Dublin").build());
        capitals.put("RU", LocationData.builder().cityName("Moscow").country("Russia").countryCode("RU").latitude(55.7558).longitude(37.6173).timezone("Europe/Moscow").build());
        capitals.put("CN", LocationData.builder().cityName("Beijing").country("China").countryCode("CN").latitude(39.9042).longitude(116.4074).timezone("Asia/Shanghai").build());
        capitals.put("KR", LocationData.builder().cityName("Seoul").country("South Korea").countryCode("KR").latitude(37.5665).longitude(126.9780).timezone("Asia/Seoul").build());
        capitals.put("IN", LocationData.builder().cityName("New Delhi").country("India").countryCode("IN").latitude(28.6139).longitude(77.2090).timezone("Asia/Kolkata").build());
        capitals.put("ID", LocationData.builder().cityName("Jakarta").country("Indonesia").countryCode("ID").latitude(-6.2088).longitude(106.8456).timezone("Asia/Jakarta").build());
        capitals.put("TH", LocationData.builder().cityName("Bangkok").country("Thailand").countryCode("TH").latitude(13.7563).longitude(100.5018).timezone("Asia/Bangkok").build());
        capitals.put("SG", LocationData.builder().cityName("Singapore").country("Singapore").countryCode("SG").latitude(1.3521).longitude(103.8198).timezone("Asia/Singapore").build());
        capitals.put("MY", LocationData.builder().cityName("Kuala Lumpur").country("Malaysia").countryCode("MY").latitude(3.1390).longitude(101.6869).timezone("Asia/Kuala_Lumpur").build());
        capitals.put("PH", LocationData.builder().cityName("Manila").country("Philippines").countryCode("PH").latitude(14.5995).longitude(120.9842).timezone("Asia/Manila").build());
        capitals.put("SA", LocationData.builder().cityName("Riyadh").country("Saudi Arabia").countryCode("SA").latitude(24.7136).longitude(46.6753).timezone("Asia/Riyadh").build());
        capitals.put("AE", LocationData.builder().cityName("Abu Dhabi").country("United Arab Emirates").countryCode("AE").latitude(24.4539).longitude(54.3773).timezone("Asia/Dubai").build());
        capitals.put("TR", LocationData.builder().cityName("Ankara").country("Türkiye").countryCode("TR").latitude(39.9334).longitude(32.8597).timezone("Europe/Istanbul").build());
        capitals.put("EG", LocationData.builder().cityName("Cairo").country("Egypt").countryCode("EG").latitude(30.0444).longitude(31.2357).timezone("Africa/Cairo").build());
        capitals.put("ZA", LocationData.builder().cityName("Pretoria").country("South Africa").countryCode("ZA").latitude(-25.7479).longitude(28.2293).timezone("Africa/Johannesburg").build());
        capitals.put("NG", LocationData.builder().cityName("Abuja").country("Nigeria").countryCode("NG").latitude(9.0765).longitude(7.3986).timezone("Africa/Lagos").build());
        capitals.put("MX", LocationData.builder().cityName("Mexico City").country("Mexico").countryCode("MX").latitude(19.4326).longitude(-99.1332).timezone("America/Mexico_City").build());
        capitals.put("BR", LocationData.builder().cityName("Brasília").country("Brazil").countryCode("BR").latitude(-15.7939).longitude(-47.8828).timezone("America/Sao_Paulo").build());
        capitals.put("AR", LocationData.builder().cityName("Buenos Aires").country("Argentina").countryCode("AR").latitude(-34.6037).longitude(-58.3816).timezone("America/Argentina/Buenos_Aires").build());
        capitals.put("CL", LocationData.builder().cityName("Santiago").country("Chile").countryCode("CL").latitude(-33.4489).longitude(-70.6693).timezone("America/Santiago").build());
        capitals.put("CO", LocationData.builder().cityName("Bogotá").country("Colombia").countryCode("CO").latitude(4.7110).longitude(-74.0721).timezone("America/Bogota").build());
    }

    public LocationData resolve(String countryCode, String fallbackCountry) {
        LocationData data = capitals.get(countryCode);
        if (data != null) return data;
        return LocationData.builder()
            .cityName("Hanoi")
            .country(fallbackCountry != null ? fallbackCountry : "Vietnam")
            .countryCode("VN")
            .latitude(21.0285).longitude(105.8542)
            .timezone(ZoneId.systemDefault().getId())
            .build();
    }
}
