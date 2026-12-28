package com.sxilverr.ftbquestsentityvis;

import com.sxilverr.ftbquestsentityvis.duck.IEntityIcon;
import com.sxilverr.ftbquestsentityvis.duck.IEntityVis;
import com.sxilverr.ftbquestsentityvis.duck.IKillTaskTagOption;
import com.sxilverr.ftbquestsentityvis.duck.IQuestVisOptions;
import dev.architectury.platform.Platform;
import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class EntityVisSync {
    private static final String VERSION = Platform.getMod(FTBQuestsEntityVisualization.MODID).getVersion();
    private static final EntityVisSettings DEFAULT = new EntityVisSettings();
    private static final String QUEST_SIZE_KEY = "quest_size";
    private static final String USE_TAG_KEY = "use_tag";

    public static volatile Component warning;

    private EntityVisSync() {
    }

    public static void write(BaseQuestFile file, FriendlyByteBuf buf) {
        buf.writeUtf(VERSION);
        buf.writeCollection(hosts(file), (b, host) -> b.writeNbt(save(host)));
    }

    public static void beginRead() {
        warning = Component.translatable("ftbquestsentityvis.version_mismatch.unreadable", VERSION);
    }

    public static void read(BaseQuestFile file, FriendlyByteBuf buf) {
        String server = buf.isReadable() ? buf.readUtf() : "";
        if (!server.equals(VERSION)) {
            buf.skipBytes(buf.readableBytes());
            warning = Component.translatable("ftbquestsentityvis.version_mismatch", VERSION,
                    server.isEmpty() ? Component.translatable("ftbquestsentityvis.version_mismatch.none") : server);
            return;
        }
        List<CompoundTag> tags = buf.readList(b -> b.readNbt());
        List<Object> hosts = hosts(file);
        for (int i = 0; i < Math.min(hosts.size(), tags.size()); i++) {
            load(hosts.get(i), tags.get(i));
        }
        warning = null;
    }

    private static List<Object> hosts(BaseQuestFile file) {
        List<Object> hosts = new ArrayList<>();
        file.forAllChapters(chapter -> {
            chapter.getQuests().forEach(quest -> {
                hosts.add(quest);
                hosts.addAll(quest.getTasks());
            });
            hosts.addAll(chapter.getImages());
        });
        return hosts;
    }

    public static CompoundTag save(Object host) {
        CompoundTag tag = new CompoundTag();
        if (host instanceof IEntityIcon icon && !DEFAULT.equals(icon.ftbquestsentityvis$icon())) {
            tag.put(EntityVisSettings.ICON_KEY, icon.ftbquestsentityvis$icon().write(new CompoundTag(), ""));
        }
        if (host instanceof IEntityVis vis && !DEFAULT.equals(vis.ftbquestsentityvis$vis())) {
            vis.ftbquestsentityvis$vis().write(tag, EntityVisSettings.PREFIX);
        }
        if (host instanceof IQuestVisOptions quest && quest.ftbquestsentityvis$getQuestVisSize() != 1.0F) {
            tag.putFloat(QUEST_SIZE_KEY, quest.ftbquestsentityvis$getQuestVisSize());
        }
        if (host instanceof IKillTaskTagOption kill && kill.ftbquestsentityvis$getUseTag()) {
            tag.putBoolean(USE_TAG_KEY, true);
        }
        return tag;
    }

    public static void load(Object host, CompoundTag tag) {
        if (host instanceof IEntityIcon icon) {
            icon.ftbquestsentityvis$icon().read(tag.getCompound(EntityVisSettings.ICON_KEY), "");
        }
        if (host instanceof IEntityVis vis) {
            vis.ftbquestsentityvis$vis().read(tag, EntityVisSettings.PREFIX);
        }
        if (host instanceof IQuestVisOptions quest && tag.contains(QUEST_SIZE_KEY)) {
            quest.ftbquestsentityvis$setQuestVisSize(tag.getFloat(QUEST_SIZE_KEY));
        }
        if (host instanceof IKillTaskTagOption kill) {
            kill.ftbquestsentityvis$setUseTag(tag.getBoolean(USE_TAG_KEY));
        }
    }
}
