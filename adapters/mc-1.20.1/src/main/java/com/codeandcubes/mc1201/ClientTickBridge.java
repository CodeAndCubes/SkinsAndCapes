package com.codeandcubes.mc1201;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ClientTickBridge {

    private final Runnable perTick;

    public ClientTickBridge(Runnable perTick) {
        this.perTick = perTick;
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            perTick.run();
        }
    }
}
