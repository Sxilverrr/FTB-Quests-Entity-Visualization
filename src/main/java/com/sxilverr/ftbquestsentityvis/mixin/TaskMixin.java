package com.sxilverr.ftbquestsentityvis.mixin;

import com.sxilverr.ftbquestsentityvis.EntityVisSettings;
import com.sxilverr.ftbquestsentityvis.duck.IEntityIcon;
import dev.ftb.mods.ftbquests.quest.task.Task;
import de.marhali.json5.Json5Object;
import dev.ftb.mods.ftblibrary.json5.Json5Util;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Task.class)
public abstract class TaskMixin implements IEntityIcon {
    @Unique private final EntityVisSettings ftbquestsentityvis$icon = new EntityVisSettings();

    @Override
    public EntityVisSettings ftbquestsentityvis$icon() {
        return ftbquestsentityvis$icon;
    }

    @Inject(method = "writeData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$writeData(Json5Object json, net.minecraft.core.HolderLookup.Provider registries, CallbackInfo ci) {
        if (ftbquestsentityvis$icon.enabled || ftbquestsentityvis$icon.entityId != null) {
            json.add(EntityVisSettings.ICON_KEY, ftbquestsentityvis$icon.write(new Json5Object(), ""));
        }
    }

    @Inject(method = "readData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$readData(Json5Object json, net.minecraft.core.HolderLookup.Provider registries, CallbackInfo ci) {
        ftbquestsentityvis$icon.read(Json5Util.getJson5Object(json, EntityVisSettings.ICON_KEY).orElseGet(Json5Object::new), "");
    }

    @Inject(method = "writeNetData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$writeNetData(net.minecraft.network.RegistryFriendlyByteBuf buf, CallbackInfo ci) {
        ftbquestsentityvis$icon.write(buf);
    }

    @Inject(method = "readNetData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$readNetData(net.minecraft.network.RegistryFriendlyByteBuf buf, CallbackInfo ci) {
        ftbquestsentityvis$icon.read(buf);
    }
}
