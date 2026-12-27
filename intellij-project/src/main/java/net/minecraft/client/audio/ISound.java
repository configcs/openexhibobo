package net.minecraft.client.audio;

import net.minecraft.util.ResourceLocation;

public interface ISound {
   ResourceLocation getSoundLocation();

   boolean canRepeat();

   int getRepeatDelay();

   float G();

   float y();

   float H();

   float a();

   float m();

   ISound$AttenuationType getAttenuationType();
}
