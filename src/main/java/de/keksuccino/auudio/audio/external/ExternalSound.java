package de.keksuccino.auudio.audio.external;

import de.keksuccino.auudio.audio.AudioClipSound;
import net.minecraft.resources.ResourceLocation;

public class ExternalSound extends AudioClipSound {

    public ExternalSound(ResourceLocation location, float volume, float pitch, int weight, Type type, boolean preload, int attenuationDistance) {
        //It's important to set 'stream' to 'true', otherwise the system can't handle external sounds
        super(location, volume, pitch, weight, type, true, preload, attenuationDistance);
    }

    @Override
    public String toString() {
        String soundPath = ExternalSoundResourceLocation.getSoundPath(this.location);
        return "Sound[" + (soundPath != null ? soundPath : this.location) + "]";
    }

}
