package com.sxilverr.ftbquestsentityvis.mixin;

import com.sxilverr.ftbquestsentityvis.EntityVisSync;
import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BaseQuestFile.class)
public abstract class BaseQuestFileMixin {
    @Inject(method = "writeNetDataFull", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$writeNetDataFull(RegistryFriendlyByteBuf buf, CallbackInfo ci) {
        EntityVisSync.write((BaseQuestFile) (Object) this, buf);
    }

    @Inject(method = "readNetDataFull", at = @At("HEAD"), remap = false)
    private void ftbquestsentityvis$beginRead(RegistryFriendlyByteBuf buf, CallbackInfo ci) {
        EntityVisSync.beginRead();
    }

    @Inject(method = "readNetDataFull", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$readNetDataFull(RegistryFriendlyByteBuf buf, CallbackInfo ci) {
        EntityVisSync.read((BaseQuestFile) (Object) this, buf);
    }
}
