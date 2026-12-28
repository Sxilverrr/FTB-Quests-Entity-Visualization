package com.sxilverr.ftbquestsentityvis;

import com.sxilverr.ftbquestsentityvis.duck.IEntityIcon;
import com.sxilverr.ftbquestsentityvis.duck.IEntityVis;
import com.sxilverr.ftbquestsentityvis.duck.IQuestVisOptions;
import de.marhali.json5.Json5Object;
import dev.ftb.mods.ftblibrary.json5.Json5NetPacker;
import dev.ftb.mods.ftblibrary.json5.Json5Util;
import dev.ftb.mods.ftblibrary.platform.Platform;
import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public final class EntityVisSync {
    private static final EntityVisSettings DEFAULT = new EntityVisSettings();
    private static final String QUEST_SIZE_KEY = "quest_size";

    public static String version = Platform.get().getMod(FTBQuestsEntityVisualization.MODID).orElseThrow().version();
    public static volatile Component warning;

    private EntityVisSync() {
    }

    public static void write(BaseQuestFile file, FriendlyByteBuf buf) {
        buf.writeUtf(version);
        buf.writeCollection(hosts(file), (b, host) -> Json5NetPacker.CODEC.encode(b, save(host)));
    }

    public static void beginRead() {
        warning = Component.translatable("ftbquestsentityvis.version_mismatch.unreadable", version);
    }

    public static void read(BaseQuestFile file, FriendlyByteBuf buf) {
        String server = buf.isReadable() ? buf.readUtf() : "";
        if (!server.equals(version)) {
            buf.skipBytes(buf.readableBytes());
            warning = Component.translatable("ftbquestsentityvis.version_mismatch", version,
                    server.isEmpty() ? Component.translatable("ftbquestsentityvis.version_mismatch.none") : server);
            return;
        }
        List<Json5Object> tags = buf.readList(b -> Json5NetPacker.CODEC.decode(b).getAsJson5Object());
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

    private static Json5Object save(Object host) {
        Json5Object json = new Json5Object();
        if (host instanceof IEntityIcon icon && !DEFAULT.equals(icon.ftbquestsentityvis$icon())) {
            json.add(EntityVisSettings.ICON_KEY, icon.ftbquestsentityvis$icon().write(new Json5Object(), ""));
        }
        if (host instanceof IEntityVis vis && !DEFAULT.equals(vis.ftbquestsentityvis$vis())) {
            vis.ftbquestsentityvis$vis().write(json, EntityVisSettings.PREFIX);
        }
        if (host instanceof IQuestVisOptions quest && quest.ftbquestsentityvis$getQuestVisSize() != 1.0F) {
            json.addProperty(QUEST_SIZE_KEY, quest.ftbquestsentityvis$getQuestVisSize());
        }
        return json;
    }

    private static void load(Object host, Json5Object json) {
        if (host instanceof IEntityIcon icon) {
            icon.ftbquestsentityvis$icon().read(Json5Util.getJson5Object(json, EntityVisSettings.ICON_KEY).orElseGet(Json5Object::new), "");
        }
        if (host instanceof IEntityVis vis) {
            vis.ftbquestsentityvis$vis().read(json, EntityVisSettings.PREFIX);
        }
        if (host instanceof IQuestVisOptions quest) {
            quest.ftbquestsentityvis$setQuestVisSize(Json5Util.getFloat(json, QUEST_SIZE_KEY).orElse(1.0F));
        }
    }
}
