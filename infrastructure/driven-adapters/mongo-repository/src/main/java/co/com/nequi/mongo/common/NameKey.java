package co.com.nequi.mongo.common;

import java.util.Locale;

public final class NameKey {

    private NameKey() {
    }

    public static String of(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
}
