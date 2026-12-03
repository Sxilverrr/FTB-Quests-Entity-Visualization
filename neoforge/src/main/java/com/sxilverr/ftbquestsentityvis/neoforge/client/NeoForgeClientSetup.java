package com.sxilverr.ftbquestsentityvis.neoforge.client;

import com.sxilverr.ftbquestsentityvis.FTBQuestsEntityVisualization;
import com.sxilverr.ftbquestsentityvis.client.EntityComponentParser;
import com.sxilverr.ftbquestsentityvis.client.EntityPip;
import dev.ftb.mods.ftblibrary.client.util.ClientTextComponentUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;

@EventBusSubscriber(modid = FTBQuestsEntityVisualization.MODID, value = Dist.CLIENT)
public final class NeoForgeClientSetup {
    private NeoForgeClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ClientTextComponentUtils.addCustomParser(new EntityComponentParser()));
    }

    @SubscribeEvent
    public static void onRegisterPip(RegisterPictureInPictureRenderersEvent event) {
        event.register(EntityPip.State.class, EntityPip::new);
    }
}
