package com.sxilverr.ftbquestsentityvis.mixin;

import com.sxilverr.ftbquestsentityvis.EntityVisSettings;
import com.sxilverr.ftbquestsentityvis.duck.IEntityVis;
import dev.ftb.mods.ftbquests.quest.ChapterImage;
import de.marhali.json5.Json5Object;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChapterImage.class)
public abstract class ChapterImageMixin implements IEntityVis {
    @Unique private final EntityVisSettings ftbquestsentityvis$vis = new EntityVisSettings();

    @Override
    public EntityVisSettings ftbquestsentityvis$vis() {
        return ftbquestsentityvis$vis;
    }

    @Inject(method = "writeData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$writeData(Json5Object json, net.minecraft.core.HolderLookup.Provider registries, CallbackInfo ci) {
        if (ftbquestsentityvis$vis.enabled) {
            ftbquestsentityvis$vis.write(json, EntityVisSettings.PREFIX);
        }
    }

    @Inject(method = "readData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$readData(Json5Object json, net.minecraft.core.HolderLookup.Provider registries, CallbackInfo ci) {
        ftbquestsentityvis$vis.read(json, EntityVisSettings.PREFIX);
    }

    @Inject(method = "writeNetData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$writeNetData(net.minecraft.network.RegistryFriendlyByteBuf buf, CallbackInfo ci) {
        ftbquestsentityvis$vis.write(buf);
    }

    @Inject(method = "readNetData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$readNetData(net.minecraft.network.RegistryFriendlyByteBuf buf, CallbackInfo ci) {
        ftbquestsentityvis$vis.read(buf);
    }
}
