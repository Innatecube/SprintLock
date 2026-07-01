package com.alwayssprint;

import net.fabricmc.api.ClientModInitializer;

/**
 * Client mod initializer for Sprint Lock.
 */
public final class AlwaysSprintClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AlwaysSprint.init();
    }
}
