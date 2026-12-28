package com.sxilverr.ftbquestsentityvis.mixin;

import com.sxilverr.ftbquestsentityvis.EntityVisSync;
import dev.ftb.mods.ftbquests.net.CopyChapterImageMessage;
import dev.ftb.mods.ftbquests.quest.ChapterImage;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CopyChapterImageMessage.class)
public abstract class CopyChapterImageMessageMixin {
    //? if <1.21.1 {
    @Shadow(remap = false) @Final private ChapterImage img;

    @Inject(method = "write", at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$write(FriendlyByteBuf buf, CallbackInfo ci) {
        buf.writeNbt(EntityVisSync.save(img));
    }

    @Inject(target = @Desc(value = "<init>", args = FriendlyByteBuf.class), at = @At("TAIL"), remap = false)
    private void ftbquestsentityvis$read(FriendlyByteBuf buf, CallbackInfo ci) {
        if (buf.isReadable()) {
            EntityVisSync.load(img, buf.readNbt());
        }
    }
    //?}
}
