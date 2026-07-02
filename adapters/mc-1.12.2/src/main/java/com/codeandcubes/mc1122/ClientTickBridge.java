package com.codeandcubes.mc1122;

import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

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
