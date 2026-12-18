package com.sxilverr.ftbquestsentityvis.mixin;

import com.sxilverr.ftbquestsentityvis.EntityVisSettings;
import com.sxilverr.ftbquestsentityvis.duck.IEntityIcon;
import com.sxilverr.ftbquestsentityvis.duck.IQuestVisOptions;
import dev.ftb.mods.ftbquests.quest.Quest;
import de.marhali.json5.Json5Object;
import dev.ftb.mods.ftblibrary.json5.Json5Util;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Quest.class)
public abstract class QuestMixin implements IEntityIcon, IQuestVisOptions {
    @Unique private static final String ftbquestsentityvis$KEY_QUEST_SIZE = "entity_vis_size";

    @Unique private float ftbquestsentityvis$questVisSize = 1.0F;
    @Unique private final EntityVisSettings ftbquestsentityvis$icon = new EntityVisSettings();

    @Override
    public float ftbquestsentityvis$getQuestVisSize() {
        return ftbquestsentityvis$questVisSize;
    }

    @Override
    public void ftbquestsentityvis$setQuestVisSize(float size) {
        ftbquestsentityvis$questVisSize = size;
    }

    @Override
    public EntityVisSettings ftbquestsentityvis$icon() {
        return ftbquestsentityvis$icon;
    }

    @Inject(method = "writeData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$writeData(Json5Object json, net.minecraft.core.HolderLookup.Provider registries, CallbackInfo ci) {
        json.addProperty(ftbquestsentityvis$KEY_QUEST_SIZE, ftbquestsentityvis$questVisSize);
        if (ftbquestsentityvis$icon.enabled || ftbquestsentityvis$icon.entityId != null) {
            json.add(EntityVisSettings.ICON_KEY, ftbquestsentityvis$icon.write(new Json5Object(), ""));
        }
    }

    @Inject(method = "readData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$readData(Json5Object json, net.minecraft.core.HolderLookup.Provider registries, CallbackInfo ci) {
        ftbquestsentityvis$questVisSize = Json5Util.getFloat(json, ftbquestsentityvis$KEY_QUEST_SIZE).orElse(1.0F);
        ftbquestsentityvis$icon.read(Json5Util.getJson5Object(json, EntityVisSettings.ICON_KEY).orElseGet(Json5Object::new), "");
    }

    @Inject(method = "writeNetData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$writeNetData(net.minecraft.network.RegistryFriendlyByteBuf buf, CallbackInfo ci) {
        buf.writeFloat(ftbquestsentityvis$questVisSize);
        ftbquestsentityvis$icon.write(buf);
    }

    @Inject(method = "readNetData", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$readNetData(net.minecraft.network.RegistryFriendlyByteBuf buf, CallbackInfo ci) {
        ftbquestsentityvis$questVisSize = buf.readFloat();
        ftbquestsentityvis$icon.read(buf);
    }
}
