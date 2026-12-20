package com.sxilverr.ftbquestsentityvis.client;

import com.sxilverr.ftbquestsentityvis.Config;
import com.sxilverr.ftbquestsentityvis.EntityVisSettings;
import com.sxilverr.ftbquestsentityvis.duck.IEntityVis;
import com.sxilverr.ftbquestsentityvis.duck.SilhouetteMode;
import dev.ftb.mods.ftblibrary.client.icon.IconHelper;
import dev.ftb.mods.ftblibrary.client.icon.IconRenderer;
import dev.ftb.mods.ftblibrary.client.util.ClientTextComponentUtils;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.ItemIcon;
import dev.ftb.mods.ftblibrary.util.NameMap;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.QuestObject;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.task.Task;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueInput;
import org.joml.Matrix3x2fStack;
import org.joml.Vector2f;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public class EntityIcon extends Icon<EntityIcon> {
    private static final long SPIN_PERIOD_MS = 15000L;
    private static final long ANIM_TICK_INTERVAL_MS = 50L;
    private static final float WALK_ANIM_SPEED = 0.6F;
    private static final float DRAGON_FLAP_SPEED = 0.05F;
    private static final float MIN_CYCLE_SECONDS = 0.1F;
    private static final float REACH_MARGIN = 1.5F;
    private static final int SKY_LIGHT = 15728640;
    private static final Map<String, String> DEFAULT_NBT = Map.of("ydtwo:twisted_warden", "{TwistedWardenIntroCompleted:1b}");

    private final Identifier entityId;
    private final EntityVisSettings settings;
    private final QuestObject owner;
    private final List<String> variants;
    private final Component nameTag;

    private Entity[] cachedEntities;
    private ModelBounds[] cachedBounds;
    private boolean[] creationFailed;
    private Level cachedLevel;
    private long lastAnimTickMs;

    public EntityIcon(Identifier entityId, EntityVisSettings settings, QuestObject owner) {
        this.entityId = entityId;
        this.settings = settings.copy();
        this.owner = owner;
        List<String> split = EntityNbt.split(settings.nbt);
        this.variants = split.isEmpty() ? List.of("") : split;
        this.nameTag = settings.nameTag.isBlank() ? null : ClientTextComponentUtils.parse(settings.nameTag);
    }

    public EntityIcon(Identifier entityId, String nbt) {
        this(entityId, preview(nbt), null);
    }

    private static EntityVisSettings preview(String nbt) {
        EntityVisSettings s = new EntityVisSettings();
        s.nbt = nbt;
        return s;
    }

    public static Icon<?> forTask(Task task, IEntityVis host) {
        EntityVisSettings s = host.ftbquestsentityvis$vis();
        TagKey<EntityType<?>> tag = host.ftbquestsentityvis$visTag();
        List<Identifier> members = CyclingEntityIcon.entitiesIn(tag);
        if (!members.isEmpty() && s.tagCycleMode.resolve(Config.tagCycle)) {
            return new CyclingEntityIcon(tag, s, task);
        }
        Identifier id = tag == null ? host.ftbquestsentityvis$visEntity() : members.isEmpty() ? null : members.get(0);
        return id == null ? null : new EntityIcon(id, s, task);
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static NameMap.Builder withEntityIcons(NameMap.Builder builder, Function original) {
        return builder.icon((Function<Object, Icon<?>>) v -> v instanceof Identifier id ? new EntityIcon(id, "") : (Icon<?>) original.apply(v));
    }

    public static int cycleIndex(float cycleSeconds, int count) {
        if (count <= 1) {
            return 0;
        }
        float seconds = Math.max(cycleSeconds > 0.0F ? cycleSeconds : (float) Config.tagCycleSeconds, MIN_CYCLE_SECONDS);
        return (int) Math.floorMod(System.currentTimeMillis() / (long) (seconds * 1000.0F), (long) count);
    }

    public boolean showing(EntityVisSettings s) {
        return settings.equals(s);
    }

    private boolean silhouette() {
        SilhouetteMode mode = settings.silhouetteMode;
        if (mode == SilhouetteMode.ALWAYS) {
            return true;
        }
        TeamData data = ClientQuestFile.exists() ? ClientQuestFile.getInstance().selfTeamData : null;
        if (mode == SilhouetteMode.NONE || owner == null || data == null) {
            return false;
        }
        try {
            if (mode == SilhouetteMode.UNTIL_COMPLETED) {
                return !data.isCompleted(owner);
            }
            Quest quest = owner instanceof Task task ? task.getQuest() : (Quest) owner;
            return quest != null && !data.areDependenciesComplete(quest);
        } catch (Throwable ignored) {
            return false;
        }
    }

    private Entity getEntity(int index) {
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            return null;
        }
        if (cachedLevel != level || cachedEntities == null) {
            cachedLevel = level;
            cachedEntities = new Entity[variants.size()];
            cachedBounds = new ModelBounds[variants.size()];
            creationFailed = new boolean[variants.size()];
            lastAnimTickMs = 0L;
        }
        if (cachedEntities[index] != null || creationFailed[index]) {
            return cachedEntities[index];
        }
        try {
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getValue(entityId);
            Entity created = type == EntityType.PLAYER ? player(level) : type.create(level, EntitySpawnReason.LOAD);
            if (created != null) {
                String variant = variants.get(index);
                applyNbt(created, variant.isEmpty() ? DEFAULT_NBT.getOrDefault(entityId.toString(), "") : variant);
                if (nameTag != null) {
                    created.setCustomName(nameTag);
                }
                cachedEntities[index] = created;
                cachedBounds[index] = ModelBounds.measure(extract(created, LightCoordsUtil.FULL_BRIGHT));
                return created;
            }
        } catch (Throwable ignored) {
        }
        creationFailed[index] = true;
        return null;
    }

    private Entity player(Level level) {
        Minecraft mc = Minecraft.getInstance();
        if (!(level instanceof ClientLevel clientLevel) || mc.player == null) {
            return null;
        }
        String skin = settings.skin.trim();
        boolean slim = settings.slimArms;
        return new RemotePlayer(clientLevel, mc.player.getGameProfile()) {
            {
                getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7F);
            }

            @Override
            public boolean isInvisibleTo(Player player) {
                return true;
            }

            @Override
            public PlayerSkin getSkin() {
                return skin.isEmpty() ? super.getSkin() : PlayerSkins.skin(skin, slim);
            }
        };
    }

    private static void applyNbt(Entity entity, String variant) {
        if (variant.isEmpty()) {
            return;
        }
        try {
            CompoundTag tag = TagParser.parseCompoundFully(variant);
            if (tag.isEmpty()) {
                return;
            }
            entity.load(TagValueInput.create(ProblemReporter.DISCARDING, entity.registryAccess(), tag));
            entity.setPos(0.0D, 0.0D, 0.0D);
            entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
        } catch (Throwable ignored) {
        }
    }

    private void drawFallback(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
        Item egg = SpawnEggItem.byId(BuiltInRegistries.ENTITY_TYPE.getValue(entityId)).map(holder -> holder.value()).orElse(Items.SPAWNER);
        IconHelper.renderIcon(ItemIcon.ofItem(egg), graphics, x, y, w, h);
    }

    private static EntityRenderState extract(Entity entity, int light) {
        EntityRenderState state = Minecraft.getInstance().getEntityRenderDispatcher().extractEntity(entity, 1.0F);
        state.lightCoords = light;
        state.shadowPieces.clear();
        state.outlineColor = 0;
        state.nameTag = null;
        return state;
    }

    private void advanceAnimations(Entity entity) {
        boolean idle = settings.idleMode.resolve(Config.idleAnimation);
        boolean walk = settings.walkMode.resolve(Config.walkAnimation);
        if (!idle && !walk) {
            return;
        }
        long now = System.currentTimeMillis();
        if (lastAnimTickMs == 0L) {
            lastAnimTickMs = now;
            return;
        }
        long elapsed = now - lastAnimTickMs;
        if (elapsed < ANIM_TICK_INTERVAL_MS) {
            return;
        }
        long ticks;
        if (elapsed > ANIM_TICK_INTERVAL_MS * 4L) {
            ticks = 1L;
            lastAnimTickMs = now;
        } else {
            ticks = elapsed / ANIM_TICK_INTERVAL_MS;
            lastAnimTickMs += ticks * ANIM_TICK_INTERVAL_MS;
        }
        LivingEntity living = entity instanceof LivingEntity le ? le : null;
        EnderDragon dragon = entity instanceof EnderDragon ed ? ed : null;
        for (long i = 0; i < ticks; i++) {
            if (idle) {
                entity.tickCount++;
                if (dragon != null) {
                    dragon.flapTime += DRAGON_FLAP_SPEED;
                }
            }
            if (walk && living != null) {
                living.walkAnimation.update(WALK_ANIM_SPEED, 1.0F, living.isBaby() ? 3.0F : 1.0F);
            }
        }
    }

    @Override
    public IconRenderer<EntityIcon> getRenderer() {
        return EntityIcon::draw;
    }

    public void draw(GuiGraphicsExtractor graphics, int x, int y, int w, int h) {
        int index = cycleIndex(settings.cycleSeconds, variants.size());
        Entity entity = getEntity(index);
        if (entity == null) {
            drawFallback(graphics, x, y, w, h);
            return;
        }

        advanceAnimations(entity);

        float effectiveSize = QuestSizeWrappedIcon.resolveSize(settings.size);
        float bbHeight = Math.max(entity.getBbHeight(), 0.1F);
        float bbWidth = Math.max(entity.getBbWidth(), 0.1F);
        float fit = Math.min(h / bbHeight, w / bbWidth);
        float bottom = 0.0F;
        float top = bbHeight;
        float reachY = bbHeight;
        float reachXZ = bbWidth / 2.0F;
        ModelBounds model = cachedBounds[index];
        if (model != null) {
            reachY = Math.max(reachY, Math.max(Math.abs(model.minY), Math.abs(model.maxY)));
            reachXZ = Math.max(reachXZ, model.halfWidth);
            if (model.fit(w, h) < fit) {
                fit = model.fit(w, h);
                bottom = model.minY;
                top = model.maxY;
            }
        }
        float scale = fit * Math.max(effectiveSize, 0.01F);
        if (scale <= 0.0F) {
            drawFallback(graphics, x, y, w, h);
            return;
        }

        float cx = x + w / 2.0F + settings.offsetX * w;
        float cy = y + h / 2.0F + (bottom + top) * scale / 2.0F - settings.offsetY * h;

        float spin = settings.spinMode.resolve(Config.mobsSpin)
                ? (System.currentTimeMillis() % SPIN_PERIOD_MS) / (float) SPIN_PERIOD_MS * 360.0F * (float) Config.spinSpeed
                : 0.0F;
        float yaw = spin + settings.rotation;
        float tilt = (float) Config.tiltDegrees;
        boolean silhouette = silhouette();

        LivingEntity living = entity instanceof LivingEntity le ? le : null;
        float prevYRot = entity.getYRot();
        float prevXRot = entity.getXRot();
        float prevYBodyRot = 0.0F;
        float prevYHeadRotO = 0.0F;
        float prevYHeadRot = 0.0F;
        if (living != null) {
            prevYBodyRot = living.yBodyRot;
            prevYHeadRotO = living.yHeadRotO;
            prevYHeadRot = living.yHeadRot;
            living.yBodyRot = 0.0F;
            living.yHeadRot = 0.0F;
            living.yHeadRotO = 0.0F;
        }
        entity.setYRot(0.0F);
        entity.setXRot(0.0F);

        try {
            EntityRenderState state = extract(entity, silhouette || Config.fullBright ? LightCoordsUtil.FULL_BRIGHT : SKY_LIGHT);
            Matrix3x2fStack pose = graphics.pose();
            Vector2f center = pose.transformPosition(new Vector2f(cx, cy));
            float reach = REACH_MARGIN * (float) Math.sqrt(reachY * reachY + 2.0F * reachXZ * reachXZ);
            EntityPip.submit(graphics, state, center.x, center.y, scale * (float) Math.hypot(pose.m00(), pose.m01()), reach, tilt, yaw, silhouette);
        } catch (Throwable ignored) {
        } finally {
            entity.setYRot(prevYRot);
            entity.setXRot(prevXRot);
            if (living != null) {
                living.yBodyRot = prevYBodyRot;
                living.yHeadRotO = prevYHeadRotO;
                living.yHeadRot = prevYHeadRot;
            }
        }

        if (nameTag != null && !silhouette) {
            drawNameTag(graphics, cx, cy - (top + 0.5F) * scale * (float) Math.cos(Math.toRadians(tilt)), scale * 0.025F);
        }

        if (entity instanceof Player) {
            String skin = settings.skin.trim();
            PlayerSkins.Status status = PlayerSkins.status(skin);
            if (status != PlayerSkins.Status.READY) {
                Component text = Component.translatable("ftbquestsentityvis.skin." + status.name().toLowerCase(), PlayerSkins.failures(skin));
                boolean waiting = status != PlayerSkins.Status.FAILED;
                drawCaption(graphics, text, waiting ? ".".repeat(1 + (int) (System.currentTimeMillis() / 400L % 3L)) : "",
                        waiting ? 0xFFFFFFFF : 0xFFFF5555, x, y, w, h);
            }
        }
    }

    private void drawNameTag(GuiGraphicsExtractor graphics, float x, float y, float scale) {
        Minecraft mc = Minecraft.getInstance();
        int width = mc.font.width(nameTag);
        int left = -width / 2;
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x, y);
        pose.scale(scale, scale);
        graphics.fill(left - 1, -1, left + width + 1, 9, (int) (mc.options.getBackgroundOpacity(0.25F) * 255.0F) << 24);
        graphics.text(mc.font, nameTag, left, 0, 0xFFFFFFFF, false);
        pose.popMatrix();
    }

    private static void drawCaption(GuiGraphicsExtractor graphics, Component text, String dots, int color, int x, int y, int w, int h) {
        Font font = Minecraft.getInstance().font;
        int dotsWidth = dots.isEmpty() ? 0 : font.width("...");
        float scale = h / (font.lineHeight * 8.0F);
        List<FormattedCharSequence> lines = font.split(text, Math.max(1, (int) (w / scale) - dotsWidth));
        Matrix3x2fStack pose = graphics.pose();
        pose.pushMatrix();
        pose.translate(x + w / 2.0F, y + h - lines.size() * font.lineHeight * scale);
        pose.scale(scale, scale);
        for (int i = 0; i < lines.size(); i++) {
            FormattedCharSequence line = lines.get(i);
            boolean last = i == lines.size() - 1;
            int left = -(font.width(line) + (last ? dotsWidth : 0)) / 2;
            graphics.text(font, line, left, i * font.lineHeight, color, true);
            if (last && !dots.isEmpty()) {
                graphics.text(font, dots, left + font.width(line), i * font.lineHeight, color, true);
            }
        }
        pose.popMatrix();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof EntityIcon other && other.entityId.equals(entityId) && other.settings.equals(settings);
    }

    @Override
    public int hashCode() {
        return entityId.hashCode() * 31 + settings.hashCode();
    }

    @Override
    public String toString() {
        return "entity:" + entityId + settings.nbt.trim();
    }
}
