package dev.anmitali.homeostatic_heating.platform;

import java.util.ServiceLoader;

public final class Services {

    public static final Platform PLATFORM = ServiceLoader.load(Platform.class)
        .findFirst()
        .orElseThrow(() -> new IllegalStateException("No platform implementation found"));

    private Services() {
    }

}
