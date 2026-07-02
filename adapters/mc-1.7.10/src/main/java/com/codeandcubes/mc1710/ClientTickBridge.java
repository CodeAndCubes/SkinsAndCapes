package com.codeandcubes.mc1710;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;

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
