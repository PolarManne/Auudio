package de.keksuccino.auudio.audio.external;

import de.keksuccino.auudio.audio.AudioClip;
import de.keksuccino.auudio.input.CharacterFilter;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public final class ExternalSoundResourceLocation {

    private static final Map<ResourceLocation, Entry> REGISTRY = new ConcurrentHashMap<>();
    private static final AtomicLong ID_COUNTER = new AtomicLong(0);

    private ExternalSoundResourceLocation() {
    }

    public static ResourceLocation create(String soundPath, AudioClip.SoundType soundType) {
        String sanitized = filterName(soundPath);
        if (sanitized.isEmpty()) {
            sanitized = "sound";
        }
        String path = "external/" + ID_COUNTER.incrementAndGet() + "_" + Integer.toHexString(soundPath.hashCode()) + "_" + sanitized;
        ResourceLocation location = ResourceLocation.fromNamespaceAndPath("auudio", path);
        REGISTRY.put(location, new Entry(soundPath, soundType));
        return location;
    }

    public static boolean isExternal(@Nullable ResourceLocation location) {
        return location != null && REGISTRY.containsKey(location);
    }

    @Nullable
    public static String getSoundPath(@Nullable ResourceLocation location) {
        Entry entry = location != null ? REGISTRY.get(location) : null;
        return entry != null ? entry.soundPath() : null;
    }

    @Nullable
    public static AudioClip.SoundType getSoundType(@Nullable ResourceLocation location) {
        Entry entry = location != null ? REGISTRY.get(location) : null;
        return entry != null ? entry.soundType() : null;
    }

    public static void unregister(@Nullable ResourceLocation location) {
        if (location != null) {
            REGISTRY.remove(location);
        }
    }

    public static String filterName(String name) {
        return CharacterFilter.getBasicFilenameCharacterFilter().filterForAllowedChars(name);
    }

    private record Entry(String soundPath, AudioClip.SoundType soundType) {
    }

}
