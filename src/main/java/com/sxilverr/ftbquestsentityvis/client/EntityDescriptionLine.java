//? if >=1.21.1 {
/*package com.sxilverr.ftbquestsentityvis.client;

import dev.ftb.mods.ftblibrary.config.ConfigCallback;
import dev.ftb.mods.ftblibrary.config.ConfigGroup;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftbquests.client.gui.quests.embedded.BaseContentsWidget;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.util.component.Alignment;
import dev.ftb.mods.ftbquests.util.component.BaseResourceContentLine;
import dev.ftb.mods.ftbquests.util.component.ContentType;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.HolderLookup;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class EntityDescriptionLine extends BaseResourceContentLine<EntityComponent> {
    public EntityDescriptionLine(EntityComponent component) {
        super(component, component.getWidth(), component.getHeight(), Alignment.byName(component.getAlign().getName()));
    }

    @Override
    public ContentType<?> contentType() {
        return null;
    }

    @Override
    public String asBlockComponentJson(HolderLookup.Provider provider) {
        return getResource().toString();
    }

    @Override
    public Widget createWidget(Panel parent, Quest quest, EditCallback editCallback, boolean forPreview) {
        return new EntityWidget(parent, this, editCallback);
    }

    @Environment(EnvType.CLIENT)
    private static class EntityWidget extends BaseContentsWidget<EntityDescriptionLine> {
        private EntityWidget(Panel parent, EntityDescriptionLine line, EditCallback editCallback) {
            super(parent, line, editCallback);
            setSize(line.getWidth(), line.getHeight());
        }

        @Override
        public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
            content.getResource().getImage().draw(graphics, x, y, w, h);
        }

        @Override
        public boolean mousePressed(MouseButton button) {
            return isMouseOver() && maybeEditContent(button);
        }

        @Override
        public ConfigGroup makeEditGroup(boolean forInline, ConfigCallback callback) {
            return EntityIconScreen.group(EntityIconScreen.SHOW_TITLE, callback, content.getResource()::fillConfig);
        }
    }
}*/
//?}
