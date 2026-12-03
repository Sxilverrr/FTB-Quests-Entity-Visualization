package com.sxilverr.ftbquestsentityvis.fabric.client;

import com.sxilverr.ftbquestsentityvis.client.EntityComponentParser;
import com.sxilverr.ftbquestsentityvis.client.EntityPip;
import dev.ftb.mods.ftblibrary.client.util.ClientTextComponentUtils;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.SpecialGuiElementRegistry;

public final class FTBQuestsEntityVisualizationFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        FabricClientConfig.init();
        ClientTextComponentUtils.addCustomParser(new EntityComponentParser());
        SpecialGuiElementRegistry.register(context -> new EntityPip(context.vertexConsumers()));
    }
}
