package com.sxilverr.ftbquestsentityvis.client;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.yggdrasil.ProfileResult;
import com.mojang.blaze3d.platform.NativeImage;
import com.sxilverr.ftbquestsentityvis.FTBQuestsEntityVisualization;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.ClientAsset;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Services;
import net.minecraft.server.players.NameAndId;
import net.minecraft.util.Util;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.entity.player.PlayerSkin;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerSkins {
    private static final long[] RETRY_DELAYS_MS = {2_000L, 2_000L, 10_000L, 10_000L, 30_000L};
    private static final Map<String, Optional<Identifier>> FILES = new HashMap<>();
    private static final Map<String, GameProfile> PROFILES = new ConcurrentHashMap<>();
    private static final Map<String, Long> NEXT_LOOKUP = new ConcurrentHashMap<>();
    private static final Map<String, Integer> FAILURES = new ConcurrentHashMap<>();

    public enum Status {
        READY,
        LOADING,
        RETRYING,
        FAILED
    }

    private PlayerSkins() {
    }

    public static Status status(String skin) {
        if (skin.isEmpty() || isFile(skin) || profile(skin) != null) {
            return Status.READY;
        }
        int failures = failures(skin);
        return failures == 0 ? Status.LOADING : failures > RETRY_DELAYS_MS.length ? Status.FAILED : Status.RETRYING;
    }

    public static int failures(String skin) {
        return FAILURES.getOrDefault(skin.toLowerCase(Locale.ROOT), 0);
    }

    public static PlayerSkin skin(String skin, boolean slim) {
        GameProfile profile = isFile(skin) ? null : profile(skin);
        if (profile != null) {
            return Minecraft.getInstance().getSkinManager().createLookup(profile, false).get();
        }
        Identifier texture = isFile(skin) ? file(skin).orElse(DefaultPlayerSkin.getDefaultTexture()) : DefaultPlayerSkin.getDefaultTexture();
        return PlayerSkin.insecure(new ClientAsset.ResourceTexture(texture, texture), null, null, slim ? PlayerModelType.SLIM : PlayerModelType.WIDE);
    }

    private static void lookup(String key, String name) {
        CompletableFuture.supplyAsync(() -> fetch(name), Util.backgroundExecutor()).whenComplete((profile, error) -> store(key, profile));
    }

    private static GameProfile fetch(String name) {
        Services services = Minecraft.getInstance().services();
        UUID id = uuid(name);
        if (id == null) {
            id = services.nameToIdCache().get(name).map(NameAndId::id).orElse(null);
        }
        ProfileResult result = id == null ? null : services.sessionService().fetchProfile(id, true);
        return result == null ? null : result.profile();
    }

    private static UUID uuid(String value) {
        String hex = value.replace("-", "");
        if (hex.length() != 32 || !hex.chars().allMatch(c -> Character.digit(c, 16) >= 0)) {
            return null;
        }
        return UUID.fromString(hex.replaceFirst("(.{8})(.{4})(.{4})(.{4})(.{12})", "$1-$2-$3-$4-$5"));
    }

    private static GameProfile profile(String name) {
        String key = name.toLowerCase(Locale.ROOT);
        GameProfile profile = PROFILES.get(key);
        if (profile == null && System.currentTimeMillis() >= NEXT_LOOKUP.getOrDefault(key, 0L)) {
            NEXT_LOOKUP.put(key, Long.MAX_VALUE);
            lookup(key, name);
        }
        return profile;
    }

    private static void store(String key, GameProfile profile) {
        if (profile != null && textured(profile)) {
            PROFILES.put(key, profile);
            FAILURES.remove(key);
            return;
        }
        int failures = FAILURES.merge(key, 1, Integer::sum);
        NEXT_LOOKUP.put(key, failures <= RETRY_DELAYS_MS.length ? System.currentTimeMillis() + RETRY_DELAYS_MS[failures - 1] : Long.MAX_VALUE);
    }

    private static boolean textured(GameProfile profile) {
        return profile.properties().containsKey("textures");
    }

    private static boolean isFile(String skin) {
        return skin.toLowerCase(Locale.ROOT).endsWith(".png");
    }

    private static Optional<Identifier> file(String name) {
        return FILES.computeIfAbsent(name, PlayerSkins::load);
    }

    private static Optional<Identifier> load(String name) {
        Path dir = Minecraft.getInstance().gameDirectory.toPath().toAbsolutePath().normalize()
                .resolve("config").resolve(FTBQuestsEntityVisualization.MODID).resolve("skins");
        Path file = dir.resolve(name).normalize();
        if (!file.startsWith(dir)) {
            return Optional.empty();
        }
        try {
            Files.createDirectories(dir);
            try (InputStream in = Files.newInputStream(file)) {
                Identifier id = Identifier.tryParse(FTBQuestsEntityVisualization.MODID + ":skins/"
                        + name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9/._-]", "_"));
                Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, NativeImage.read(in)));
                return Optional.of(id);
            }
        } catch (Exception e) {
            return Optional.empty();
        }
    }
}
