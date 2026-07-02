package com.codeandcubes.mc1211;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

public final class ClientTickBridge {

    private final Runnable perTick;

    public ClientTickBridge(Runnable perTick) {
        this.perTick = perTick;
    }

    @SubscribeEvent
    public void onClientTick(ClientTickEvent.Post event) {
        perTick.run();
    }
}
