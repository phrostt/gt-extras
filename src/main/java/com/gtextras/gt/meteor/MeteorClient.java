package com.gtextras.gt.meteor;

import net.minecraftforge.common.MinecraftForge;

public final class MeteorClient {

    private MeteorClient() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(MeteorBeam::onRender);
    }
}
