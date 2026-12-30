package pl.zsol.core.api;

/** Parametry systemu (WF-048). Klucz zaczyna się nazwą modułu, np. "checkin.opens-hours-before". */
public interface SettingsApi {

    String get(String key, String defaultValue);

    default int getInt(String key, int defaultValue) {
        return Integer.parseInt(get(key, Integer.toString(defaultValue)));
    }
}
