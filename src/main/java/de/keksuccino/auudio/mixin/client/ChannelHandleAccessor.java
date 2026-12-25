package de.keksuccino.auudio.mixin.client;

import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.sounds.ChannelAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import javax.annotation.Nullable;

@Mixin(ChannelAccess.ChannelHandle.class)
public interface ChannelHandleAccessor {

    @Accessor("channel")
    @Nullable
    Channel getChannel();

}
