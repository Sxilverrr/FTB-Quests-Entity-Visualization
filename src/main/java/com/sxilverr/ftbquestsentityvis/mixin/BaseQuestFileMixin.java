package com.sxilverr.ftbquestsentityvis.mixin;

import com.sxilverr.ftbquestsentityvis.EntityVisSync;
import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import net.minecraft.network.FriendlyByteBuf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BaseQuestFile.class)
public abstract class BaseQuestFileMixin {
    @Inject(method = "writeNetDataFull", at = @At("TAIL"), remap = false)
    //? if >=1.21.1 {
    /*private void ftbquestsentityvis$writeNetDataFull(net.minecraft.network.RegistryFriendlyByteBuf buf, CallbackInfo ci) {*/
    //?} else {
    private void ftbquestsentityvis$writeNetDataFull(FriendlyByteBuf buf, CallbackInfo ci) {
    //?}
        EntityVisSync.write((BaseQuestFile) (Object) this, buf);
    }

    @Inject(method = "readNetDataFull", at = @At("HEAD"), remap = false)
    //? if >=1.21.1 {
    /*private void ftbquestsentityvis$beginRead(net.minecraft.network.RegistryFriendlyByteBuf buf, CallbackInfo ci) {*/
    //?} else {
    private void ftbquestsentityvis$beginRead(FriendlyByteBuf buf, CallbackInfo ci) {
    //?}
        EntityVisSync.beginRead();
    }

    @Inject(method = "readNetDataFull", at = @At("TAIL"), remap = false)
    //? if >=1.21.1 {
    /*private void ftbquestsentityvis$readNetDataFull(net.minecraft.network.RegistryFriendlyByteBuf buf, CallbackInfo ci) {*/
    //?} else {
    private void ftbquestsentityvis$readNetDataFull(FriendlyByteBuf buf, CallbackInfo ci) {
    //?}
        EntityVisSync.read((BaseQuestFile) (Object) this, buf);
    }
}
