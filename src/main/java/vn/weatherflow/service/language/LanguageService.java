package vn.weatherflow.service.language;

public interface LanguageService {
    String getLanguage();
    void setLanguage(String code);
    String tr(String key);
}