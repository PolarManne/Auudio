package de.keksuccino.auudio.mixin.client;

import de.keksuccino.auudio.audio.AudioClip;
import de.keksuccino.auudio.audio.AudioClipInputStream;
import de.keksuccino.auudio.audio.exceptions.InvalidAudioException;
import de.keksuccino.auudio.audio.external.ExternalSoundResourceLocation;
import net.minecraft.Util;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.JOrbisAudioStream;
import net.minecraft.client.sounds.LoopingAudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

@Mixin(SoundBufferLibrary.class)
public class MixinSoundBufferLibrary {

    private static final Logger MIXIN_LOGGER = LogManager.getLogger("auudio/mixin/SoundBufferLibrary");

    @Inject(at = @At("HEAD"), method = "getStream", cancellable = true)
    private void onGetStream(ResourceLocation location, boolean loop, CallbackInfoReturnable<CompletableFuture<AudioStream>> info) {
        if (ExternalSoundResourceLocation.isExternal(location)) {

            AudioClip.SoundType locationSoundType = ExternalSoundResourceLocation.getSoundType(location);
            String soundPath = ExternalSoundResourceLocation.getSoundPath(location);

            info.setReturnValue(
                    CompletableFuture.supplyAsync(() -> {
                        try {

                            InputStream inputstream = null;

                            if (locationSoundType == AudioClip.SoundType.EXTERNAL_WEB) {

                                URL u = URI.create(soundPath).toURL();
                                HttpURLConnection http = (HttpURLConnection) u.openConnection();
                                http.addRequestProperty("User-Agent", "Mozilla/4.0");
                                inputstream = new AudioClipInputStream(http.getInputStream(), soundPath, AudioClip.SoundType.EXTERNAL_WEB);

                            } else if (locationSoundType == AudioClip.SoundType.EXTERNAL_LOCAL) {

                                File f = new File(soundPath);
                                if (f.isFile() && f.getPath().toLowerCase().endsWith(".ogg")) {
                                    inputstream = new FileInputStream(f);
                                } else {
                                    throw new InvalidAudioException("File not found or not a valid OGG file!");
                                }

                            }

                            if (inputstream != null) {
                                return (loop ? new LoopingAudioStream(JOrbisAudioStream::new, inputstream) : new JOrbisAudioStream(inputstream));
                            } else {
                                throw new NullPointerException("Unable to get input stream for sound! Input stream is NULL!");
                            }

                        } catch (Exception ex) {
                            MIXIN_LOGGER.error("Error while trying to get input stream for external sound! (" + (locationSoundType != null ? locationSoundType.name() : "UNKNOWN") + ")");
                            throw new CompletionException(ex);
                        }
                    }, Util.backgroundExecutor())
            );

        }
    }

}
