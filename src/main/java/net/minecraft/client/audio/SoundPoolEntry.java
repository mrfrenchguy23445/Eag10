package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

/**
 * 1.8 class: a single resolved sound entry inside a SoundEvent's sound list.
 */
public class SoundPoolEntry
{
    private final ResourceLocation soundPoolEntryLocation;
    private final double pitch;
    private final double volume;
    private boolean streaming = false;

    public SoundPoolEntry(ResourceLocation soundPoolEntryLocationIn, double pitchIn, double volumeIn)
    {
        this.soundPoolEntryLocation = soundPoolEntryLocationIn;
        this.pitch = pitchIn;
        this.volume = volumeIn;
    }

    public SoundPoolEntry(ResourceLocation soundPoolEntryLocationIn, double pitchIn, double volumeIn, boolean streamingSound)
    {
        this(soundPoolEntryLocationIn, pitchIn, volumeIn);
        this.streaming = streamingSound;
    }

    public ResourceLocation getSoundPoolEntryLocation()
    {
        return this.soundPoolEntryLocation;
    }

    public double getPitch()
    {
        return this.pitch;
    }

    public double getVolume()
    {
        return this.volume;
    }

    public boolean isStreamingSound()
    {
        return this.streaming;
    }

    public SoundPoolEntry cloneEntry()
    {
        return new SoundPoolEntry(this.soundPoolEntryLocation, this.pitch, this.volume, this.streaming);
    }
}
