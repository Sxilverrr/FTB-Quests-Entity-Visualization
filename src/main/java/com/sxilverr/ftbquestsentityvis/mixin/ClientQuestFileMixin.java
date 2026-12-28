package com.sxilverr.ftbquestsentityvis.mixin;

import com.sxilverr.ftbquestsentityvis.EntityVisSync;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.QuestScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AlertScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientQuestFile.class)
public abstract class ClientQuestFileMixin {
    @Inject(method = "openGui()Ldev/ftb/mods/ftbquests/client/gui/quests/QuestScreen;", at = @At("HEAD"), cancellable = true, remap = false)
    private static void ftbquestsentityvis$warnVersionMismatch(CallbackInfoReturnable<QuestScreen> cir) {
        Component warning = EntityVisSync.warning;
        if (warning == null) {
            return;
        }
        EntityVisSync.warning = null;
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new AlertScreen(() -> {
            mc.setScreen(null);
            ClientQuestFile.openGui();
        }, Component.literal("FTB Quests Entity Visualization"), warning, CommonComponents.GUI_OK, true));
        cir.setReturnValue(null);
    }
}
