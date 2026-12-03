package com.sxilverr.ftbquestsentityvis.client;

import com.sxilverr.ftbquestsentityvis.client.EntityVariants.Variant;
import dev.ftb.mods.ftblibrary.client.config.ConfigCallback;
import dev.ftb.mods.ftblibrary.client.config.editable.EditableEnum;
import dev.ftb.mods.ftblibrary.util.NameMap;
import dev.ftb.mods.ftblibrary.client.gui.widget.Panel;
import dev.ftb.mods.ftblibrary.client.gui.widget.SimpleTextButton;
import dev.ftb.mods.ftblibrary.client.gui.widget.Widget;
import dev.ftb.mods.ftblibrary.client.gui.input.MouseButton;
import dev.ftb.mods.ftblibrary.client.gui.screens.AbstractButtonListScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.List;

public class VariantConfig extends EditableEnum<Variant> {
    private final Identifier entityId;
    private final List<Variant> options;

    public VariantConfig(Identifier entityId, List<Variant> options, NameMap<Variant> nameMap) {
        super(nameMap);
        this.entityId = entityId;
        this.options = options;
    }

    @Override
    public void onClicked(Widget widget, MouseButton mouseButton, ConfigCallback callback) {
        if (!getCanEdit()) {
            return;
        }
        new AbstractButtonListScreen() {
            {
                setTitle(Component.translatable("ftbquestsentityvis.config.variant"));
                setHasSearchBox(true);
                showBottomPanel(false);
                showCloseButton(true);
            }

            @Override
            protected void doCancel() {
                widget.getParent().run();
                callback.save(false);
            }

            @Override
            protected void doAccept() {
                widget.getParent().run();
                callback.save(true);
            }

            @Override
            public void addButtons(Panel panel) {
                for (Variant variant : options) {
                    panel.add(new SimpleTextButton(panel, Component.literal(variant.label()), new EntityIcon(entityId, variant.nbt())) {
                        @Override
                        public void onClicked(MouseButton button) {
                            playClickSound();
                            updateValue(variant);
                            doAccept();
                        }
                    });
                }
            }
        }.openGui();
    }
}
