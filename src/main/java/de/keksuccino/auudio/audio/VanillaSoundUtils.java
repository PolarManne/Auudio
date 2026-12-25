package de.keksuccino.auudio.audio;

import com.mojang.blaze3d.audio.Channel;
import de.keksuccino.auudio.mixin.client.ChannelHandleAccessor;
import de.keksuccino.auudio.mixin.client.SoundEngineAccessor;
import de.keksuccino.auudio.mixin.client.SoundManagerAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Map;

public class VanillaSoundUtils {

    @Nullable
    public static Channel getChannelOfInstance(SoundInstance instance) {
        Map<SoundInstance, ChannelAccess.ChannelHandle> instances = getSoundEngineInstanceChannels();
        if (instances != null) {
            ChannelAccess.ChannelHandle handle = instances.get(instance);
            if (handle != null) {
                return getChannelOfHandle(handle);
            }
        }
        return null;
    }

    @Nullable
    public static SoundInstance getInstanceOfChannel(Channel channel) {
        Map<SoundInstance, ChannelAccess.ChannelHandle> instances = getSoundEngineInstanceChannels();
        if (instances != null) {
            for (Map.Entry<SoundInstance, ChannelAccess.ChannelHandle> m : instances.entrySet()) {
                Channel c = getChannelOfHandle(m.getValue());
                if (c != null && c == channel) {
                    return m.getKey();
                }
            }
        }
        return null;
    }

    @Nullable
    public static Channel getChannelOfHandle(ChannelAccess.ChannelHandle handle) {
        return ((ChannelHandleAccessor) handle).getChannel();
    }

    @Nullable
    public static Map<SoundInstance, ChannelAccess.ChannelHandle> getSoundEngineInstanceChannels() {
        SoundEngine engine = getSoundEngine();
        if (engine != null) {
            return ((SoundEngineAccessor) engine).getInstanceToChannel();
        }
        return null;
    }

    @Nullable
    public static SoundEngine getSoundEngine() {
        return ((SoundManagerAccessor) Minecraft.getInstance().getSoundManager()).getSoundEngine();
    }

    @Nullable
    public static Map<ResourceLocation, WeighedSoundEvents> getSoundManagerRegistry() {
        return ((SoundManagerAccessor) Minecraft.getInstance().getSoundManager()).getRegistry();
    }

}
