package com.sxilverr.ftbquestsentityvis;

import com.sxilverr.ftbquestsentityvis.duck.OverrideMode;
import com.sxilverr.ftbquestsentityvis.duck.SilhouetteMode;
import de.marhali.json5.Json5Object;
import dev.ftb.mods.ftblibrary.json5.Json5Util;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;

import java.util.Objects;

public final class EntityVisSettings {
    public static final Identifier DEFAULT_ENTITY = Identifier.tryParse("minecraft:pig");
    public static final String PREFIX = "entity_vis_";
    public static final String ICON_KEY = "ftbquestsentityvis_icon";

    public boolean enabled;
    public Identifier entityId;
    public float size = 1.0F;
    public float offsetX;
    public float offsetY;
    public float rotation;
    public OverrideMode spinMode = OverrideMode.USE_GLOBAL;
    public OverrideMode idleMode = OverrideMode.USE_GLOBAL;
    public OverrideMode walkMode = OverrideMode.USE_GLOBAL;
    public SilhouetteMode silhouetteMode = SilhouetteMode.NONE;
    public boolean useAsQuestIcon;
    public String nbt = "";
    public OverrideMode tagCycleMode = OverrideMode.USE_GLOBAL;
    public float cycleSeconds;
    public String skin = "";
    public boolean slimArms;
    public String nameTag = "";

    public EntityVisSettings copy() {
        EntityVisSettings c = new EntityVisSettings();
        c.set(this);
        return c;
    }

    public void set(EntityVisSettings o) {
        enabled = o.enabled;
        entityId = o.entityId;
        size = o.size;
        offsetX = o.offsetX;
        offsetY = o.offsetY;
        rotation = o.rotation;
        spinMode = o.spinMode;
        idleMode = o.idleMode;
        walkMode = o.walkMode;
        silhouetteMode = o.silhouetteMode;
        useAsQuestIcon = o.useAsQuestIcon;
        nbt = o.nbt;
        tagCycleMode = o.tagCycleMode;
        cycleSeconds = o.cycleSeconds;
        skin = o.skin;
        slimArms = o.slimArms;
        nameTag = o.nameTag;
    }

    public Json5Object write(Json5Object json, String p) {
        json.addProperty(p + "enabled", enabled);
        if (entityId != null) {
            json.addProperty(p + "entity", entityId.toString());
        }
        json.addProperty(p + "size", size);
        json.addProperty(p + "offset_x", offsetX);
        json.addProperty(p + "offset_y", offsetY);
        json.addProperty(p + "rotation", rotation);
        json.addProperty(p + "spin_mode", spinMode.name());
        json.addProperty(p + "idle_mode", idleMode.name());
        json.addProperty(p + "walk_mode", walkMode.name());
        json.addProperty(p + "silhouette_mode", silhouetteMode.name());
        json.addProperty(p + "use_as_quest_icon", useAsQuestIcon);
        if (!nbt.isEmpty()) {
            json.addProperty(p + "nbt", nbt);
        }
        json.addProperty(p + "tag_cycle_mode", tagCycleMode.name());
        json.addProperty(p + "cycle_seconds", cycleSeconds);
        if (!skin.isEmpty()) {
            json.addProperty(p + "skin", skin);
        }
        json.addProperty(p + "slim_arms", slimArms);
        if (!nameTag.isEmpty()) {
            json.addProperty(p + "name_tag", nameTag);
        }
        return json;
    }

    public void read(Json5Object json, String p) {
        enabled = Json5Util.getBoolean(json, p + "enabled").orElse(false);
        entityId = Json5Util.getString(json, p + "entity").map(Identifier::tryParse).orElse(null);
        size = Json5Util.getFloat(json, p + "size").orElse(1.0F);
        offsetX = Json5Util.getFloat(json, p + "offset_x").orElse(0.0F);
        offsetY = Json5Util.getFloat(json, p + "offset_y").orElse(0.0F);
        rotation = Json5Util.getFloat(json, p + "rotation").orElse(0.0F);
        spinMode = enumOr(OverrideMode.USE_GLOBAL, Json5Util.getString(json, p + "spin_mode").orElse(""));
        idleMode = enumOr(OverrideMode.USE_GLOBAL, Json5Util.getString(json, p + "idle_mode").orElse(""));
        walkMode = enumOr(OverrideMode.USE_GLOBAL, Json5Util.getString(json, p + "walk_mode").orElse(""));
        silhouetteMode = enumOr(SilhouetteMode.NONE, Json5Util.getString(json, p + "silhouette_mode").orElse(""));
        useAsQuestIcon = Json5Util.getBoolean(json, p + "use_as_quest_icon").orElse(false);
        nbt = Json5Util.getString(json, p + "nbt").orElse("");
        tagCycleMode = enumOr(OverrideMode.USE_GLOBAL, Json5Util.getString(json, p + "tag_cycle_mode").orElse(""));
        cycleSeconds = Json5Util.getFloat(json, p + "cycle_seconds").orElse(0.0F);
        skin = Json5Util.getString(json, p + "skin").orElse("");
        slimArms = Json5Util.getBoolean(json, p + "slim_arms").orElse(false);
        nameTag = Json5Util.getString(json, p + "name_tag").orElse("");
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(enabled);
        buf.writeUtf(entityId == null ? "" : entityId.toString());
        buf.writeFloat(size);
        buf.writeFloat(offsetX);
        buf.writeFloat(offsetY);
        buf.writeFloat(rotation);
        buf.writeEnum(spinMode);
        buf.writeEnum(idleMode);
        buf.writeEnum(walkMode);
        buf.writeEnum(silhouetteMode);
        buf.writeBoolean(useAsQuestIcon);
        buf.writeUtf(nbt);
        buf.writeEnum(tagCycleMode);
        buf.writeFloat(cycleSeconds);
        buf.writeUtf(skin);
        buf.writeBoolean(slimArms);
        buf.writeUtf(nameTag);
    }

    public void read(FriendlyByteBuf buf) {
        enabled = buf.readBoolean();
        String id = buf.readUtf();
        entityId = id.isEmpty() ? null : Identifier.tryParse(id);
        size = buf.readFloat();
        offsetX = buf.readFloat();
        offsetY = buf.readFloat();
        rotation = buf.readFloat();
        spinMode = buf.readEnum(OverrideMode.class);
        idleMode = buf.readEnum(OverrideMode.class);
        walkMode = buf.readEnum(OverrideMode.class);
        silhouetteMode = buf.readEnum(SilhouetteMode.class);
        useAsQuestIcon = buf.readBoolean();
        nbt = buf.readUtf();
        tagCycleMode = buf.readEnum(OverrideMode.class);
        cycleSeconds = buf.readFloat();
        skin = buf.readUtf();
        slimArms = buf.readBoolean();
        nameTag = buf.readUtf();
    }

    public static <E extends Enum<E>> E enumOr(E fallback, String name) {
        try {
            return Enum.valueOf(fallback.getDeclaringClass(), name);
        } catch (IllegalArgumentException e) {
            return fallback;
        }
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof EntityVisSettings s
                && enabled == s.enabled && Objects.equals(entityId, s.entityId)
                && size == s.size && offsetX == s.offsetX && offsetY == s.offsetY && rotation == s.rotation
                && spinMode == s.spinMode && idleMode == s.idleMode && walkMode == s.walkMode
                && silhouetteMode == s.silhouetteMode && useAsQuestIcon == s.useAsQuestIcon
                && nbt.equals(s.nbt) && tagCycleMode == s.tagCycleMode && cycleSeconds == s.cycleSeconds
                && skin.equals(s.skin) && slimArms == s.slimArms && nameTag.equals(s.nameTag);
    }

    @Override
    public int hashCode() {
        return Objects.hash(enabled, entityId, size, offsetX, offsetY, rotation, spinMode, idleMode, walkMode,
                silhouetteMode, useAsQuestIcon, nbt, tagCycleMode, cycleSeconds, skin, slimArms, nameTag);
    }
}
