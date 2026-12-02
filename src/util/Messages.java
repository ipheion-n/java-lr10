package util;

import java.util.Locale;
import java.util.ResourceBundle;

/**
 * Інтернаціоналізація: тексти інтерфейсу беруться з ResourceBundle «location.messages»
 * (файли resources/location/messages_uk|en|de.properties).
 */
public final class Messages {
    private static final String BUNDLE = "location.messages";
    private static final ResourceBundle.Control NO_FALLBACK =
            ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private static Locale locale = Locale.forLanguageTag("uk");
    private static ResourceBundle bundle = load(locale);

    private Messages() { }

    private static ResourceBundle load(Locale l) {
        return ResourceBundle.getBundle(BUNDLE, l, NO_FALLBACK);
    }

    public static synchronized void setLocale(Locale l) {
        locale = l;
        bundle = load(l);
    }

    public static synchronized Locale locale() {
        return locale;
    }


    public static synchronized String get(String key, Object... args) {
        String pattern = bundle.getString(key);
        return args.length == 0 ? pattern : String.format(locale, pattern, args);
    }
}
