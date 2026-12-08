package com.sxilverr.ftbquestsentityvis.mixin;

import dev.ftb.mods.ftbquests.util.TextUtils;
import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.1 {
/*import com.sxilverr.ftbquestsentityvis.client.EntityComponent;
import com.sxilverr.ftbquestsentityvis.client.EntityDescriptionLine;
import dev.ftb.mods.ftblibrary.util.StringUtils;
import dev.ftb.mods.ftbquests.util.component.QuestDescriptionLine;
import net.minecraft.core.HolderLookup;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;*/
//?}

@Mixin(TextUtils.class)
public abstract class TextUtilsMixin {
    //? if >=1.21.1 {
    /*@Inject(method = "name=/parseRawText$/ desc=/QuestDescriptionLine;$/", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void ftbquestsentityvis$entityLine(String str, HolderLookup.Provider provider, CallbackInfoReturnable<QuestDescriptionLine> cir) {
        String line = str.trim();
        if (line.startsWith("{entity:") && line.endsWith("}")) {
            cir.setReturnValue(new EntityDescriptionLine(EntityComponent.fromProperties(
                    StringUtils.splitProperties(line.substring(1, line.length() - 1)))));
        }
    }*/
    //?}
}
