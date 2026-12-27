package net.minecraft.client.audio;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import io.netty.util.internal.ThreadLocalRandom;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;
import paulscode.sound.SoundSystemConfig;
import paulscode.sound.SoundSystemException;
import paulscode.sound.codecs.CodecJOrbis;
import paulscode.sound.libraries.LibraryLWJGLOpenAL;

public class SoundManager {
   public static final Marker LOG_MARKER = MarkerManager.getMarker("SOUNDS");
   public static final Logger logger = LogManager.getLogger();
   public final SoundHandler sndHandler;
   public final GameSettings options;
   public SoundManager$SoundSystemStarterThread sndSystem;
   public boolean loaded;
   public int playTime = 0;
   public final Map playingSounds = HashBiMap.create();
   public final Map invPlayingSounds;
   public Map playingSoundPoolEntries;
   public final Multimap categorySounds;
   public final List tickableSounds;
   public final Map delayedSounds;
   public final Map playingSoundsStopTime;

   public SoundManager(SoundHandler var1, GameSettings var2) {
      this.invPlayingSounds = ((BiMap)this.playingSounds).inverse();
      this.playingSoundPoolEntries = Maps.newHashMap();
      this.categorySounds = HashMultimap.create();
      this.tickableSounds = Lists.newArrayList();
      this.delayedSounds = Maps.newHashMap();
      this.playingSoundsStopTime = Maps.newHashMap();
      this.sndHandler = var1;
      this.options = var2;

      try {
         SoundSystemConfig.addLibrary(LibraryLWJGLOpenAL.class);
         SoundSystemConfig.setCodec("ogg", CodecJOrbis.class);
      } catch (SoundSystemException var4) {
         logger.error(LOG_MARKER, "Error linking with the LibraryJavaSound plug-in", var4);
      }

   }

   public void reloadSoundSystem() {
      this.unloadSoundSystem();
      this.loadSoundSystem();
   }

   public synchronized void loadSoundSystem() {
      if (!this.loaded) {
         try {
            (new Thread(new SoundManager$1(this), "Sound Library Loader")).start();
         } catch (RuntimeException var2) {
            logger.error(LOG_MARKER, "Error starting SoundSystem. Turning off sounds & music", var2);
            this.options.setSoundLevel(SoundCategory.MASTER, 0.0F);
            this.options.saveOptions();
         }
      }

   }

   public float getSoundCategoryVolume(SoundCategory var1) {
      return var1 != null && var1 != SoundCategory.MASTER ? this.options.getSoundLevel(var1) : 1.0F;
   }

   public void setSoundCategoryVolume(SoundCategory var1, float var2) {
      if (this.loaded) {
         if (var1 == SoundCategory.MASTER) {
            this.sndSystem.setMasterVolume(var2);
         } else {
            for(String var5 : client.util.DecompilerRuntime.<String>asIterable(this.categorySounds.get(var1))) {
               ISound var6 = (ISound)this.playingSounds.get(var5);
               float var7 = this.getNormalizedVolume(var6, (SoundPoolEntry)this.playingSoundPoolEntries.get(var6), var1);
               if (var7 <= 0.0F) {
                  this.stopSound(var6);
               } else {
                  this.sndSystem.setVolume(var5, var7);
               }
            }
         }
      }

   }

   public void unloadSoundSystem() {
      if (this.loaded) {
         this.stopAllSounds();
         this.sndSystem.cleanup();
         this.loaded = false;
      }

   }

   public void stopAllSounds() {
      if (this.loaded) {
         for(String var3 : client.util.DecompilerRuntime.<String>asIterable(this.playingSounds.keySet())) {
            this.sndSystem.stop(var3);
         }

         this.playingSounds.clear();
         this.delayedSounds.clear();
         this.tickableSounds.clear();
         this.categorySounds.clear();
         this.playingSoundPoolEntries.clear();
         this.playingSoundsStopTime.clear();
      }

   }

   public void updateAllSounds() {
      ++this.playTime;

      for(ITickableSound var3 : client.util.DecompilerRuntime.<ITickableSound>asIterable(this.tickableSounds)) {
         var3.update();
         if (var3.isDonePlaying()) {
            this.stopSound(var3);
         } else {
            String var4 = (String)this.invPlayingSounds.get(var3);
            this.sndSystem.setVolume(var4, this.getNormalizedVolume(var3, (SoundPoolEntry)this.playingSoundPoolEntries.get(var3), this.sndHandler.getSound(var3.getSoundLocation()).getSoundCategory()));
            this.sndSystem.setPitch(var4, this.getNormalizedPitch(var3, (SoundPoolEntry)this.playingSoundPoolEntries.get(var3)));
            this.sndSystem.setPosition(var4, var3.H(), var3.a(), var3.m());
         }
      }

      Iterator var10 = this.playingSounds.entrySet().iterator();

      while(var10.hasNext()) {
         Map.Entry var11 = (Map.Entry)var10.next();
         String var13 = (String)var11.getKey();
         ISound var5 = (ISound)var11.getValue();
         if (!this.sndSystem.playing(var13)) {
            int var6 = (Integer)this.playingSoundsStopTime.get(var13);
            if (var6 <= this.playTime) {
               int var7 = var5.getRepeatDelay();
               if (var5.canRepeat() && var7 > 0) {
                  this.delayedSounds.put(var5, this.playTime + var7);
               }

               var10.remove();
               logger.debug(LOG_MARKER, "Removed channel {} because it's not playing anymore", new Object[]{var13});
               this.sndSystem.removeSource(var13);
               this.playingSoundsStopTime.remove(var13);
               this.playingSoundPoolEntries.remove(var5);

               try {
                  this.categorySounds.remove(this.sndHandler.getSound(var5.getSoundLocation()).getSoundCategory(), var13);
               } catch (RuntimeException var9) {
               }

               if (var5 instanceof ITickableSound) {
                  this.tickableSounds.remove(var5);
               }
            }
         }
      }

      Iterator var12 = this.delayedSounds.entrySet().iterator();

      while(var12.hasNext()) {
         Map.Entry var14 = (Map.Entry)var12.next();
         if (this.playTime >= (Integer)var14.getValue()) {
            ISound var15 = (ISound)var14.getKey();
            if (var15 instanceof ITickableSound) {
               ((ITickableSound)var15).update();
            }

            this.playSound(var15);
            var12.remove();
         }
      }

   }

   public boolean isSoundPlaying(ISound var1) {
      if (!this.loaded) {
         return false;
      } else {
         String var2 = (String)this.invPlayingSounds.get(var1);
         return var2 == null ? false : this.sndSystem.playing(var2) || this.playingSoundsStopTime.containsKey(var2) && (Integer)this.playingSoundsStopTime.get(var2) <= this.playTime;
      }
   }

   public void stopSound(ISound var1) {
      if (this.loaded) {
         String var2 = (String)this.invPlayingSounds.get(var1);
         if (var2 != null) {
            this.sndSystem.stop(var2);
         }
      }

   }

   public void playSound(ISound var1) {
      if (this.loaded) {
         if (this.sndSystem.getMasterVolume() <= 0.0F) {
            logger.debug(LOG_MARKER, "Skipped playing soundEvent: {}, master volume was zero", new Object[]{var1.getSoundLocation()});
         } else {
            SoundEventAccessorComposite var3 = this.sndHandler.getSound(var1.getSoundLocation());
            if (var3 == null) {
               logger.warn(LOG_MARKER, "Unable to play unknown soundEvent: {}", new Object[]{var1.getSoundLocation()});
            } else {
               SoundPoolEntry var4 = var3.cloneEntry();
               if (var4 == SoundHandler.missing_sound) {
                  logger.warn(LOG_MARKER, "Unable to play empty soundEvent: {}", new Object[]{var3.getSoundEventLocation()});
               } else {
                  float var5 = var1.G();
                  float var6 = 16.0F;
                  if (var5 > 1.0F) {
                     var6 *= var5;
                  }

                  SoundCategory var7 = var3.getSoundCategory();
                  float var8 = this.getNormalizedVolume(var1, var4, var7);
                  double var9 = (double)this.getNormalizedPitch(var1, var4);
                  ResourceLocation var11 = var4.getSoundPoolEntryLocation();
                  if (var8 == 0.0F) {
                     logger.debug(LOG_MARKER, "Skipped playing sound {}, volume was zero.", new Object[]{var11});
                  } else {
                     boolean var12 = var1.canRepeat() && var1.getRepeatDelay() == 0;
                     String var13 = MathHelper.getRandomUuid(ThreadLocalRandom.current()).toString();
                     if (var4.isStreamingSound()) {
                        this.sndSystem.newStreamingSource(false, var13, getURLForSoundResource(var11), var11.toString(), var12, var1.H(), var1.a(), var1.m(), var1.getAttenuationType().getTypeInt(), var6);
                     } else {
                        this.sndSystem.newSource(false, var13, getURLForSoundResource(var11), var11.toString(), var12, var1.H(), var1.a(), var1.m(), var1.getAttenuationType().getTypeInt(), var6);
                     }

                     logger.debug(LOG_MARKER, "Playing sound {} for event {} as channel {}", new Object[]{var4.getSoundPoolEntryLocation(), var3.getSoundEventLocation(), var13});
                     this.sndSystem.setPitch(var13, (float)var9);
                     this.sndSystem.setVolume(var13, var8);
                     this.sndSystem.play(var13);
                     this.playingSoundsStopTime.put(var13, this.playTime + 20);
                     this.playingSounds.put(var13, var1);
                     this.playingSoundPoolEntries.put(var1, var4);
                     if (var7 != SoundCategory.MASTER) {
                        this.categorySounds.put(var7, var13);
                     }

                     if (var1 instanceof ITickableSound) {
                        this.tickableSounds.add((ITickableSound)var1);
                     }
                  }
               }
            }
         }
      }

   }

   public float getNormalizedPitch(ISound var1, SoundPoolEntry var2) {
      return (float)MathHelper.clampDouble((double)var1.y() * var2.getPitch(), (double)0.5F, (double)2.0F);
   }

   public float getNormalizedVolume(ISound var1, SoundPoolEntry var2, SoundCategory var3) {
      return (float)MathHelper.clampDouble((double)var1.G() * var2.getVolume(), (double)0.0F, (double)1.0F) * this.getSoundCategoryVolume(var3);
   }

   public void pauseAllSounds() {
      for(String var3 : client.util.DecompilerRuntime.<String>asIterable(this.playingSounds.keySet())) {
         logger.debug(LOG_MARKER, "Pausing channel {}", new Object[]{var3});
         this.sndSystem.pause(var3);
      }

   }

   public void resumeAllSounds() {
      for(String var3 : client.util.DecompilerRuntime.<String>asIterable(this.playingSounds.keySet())) {
         logger.debug(LOG_MARKER, "Resuming channel {}", new Object[]{var3});
         this.sndSystem.play(var3);
      }

   }

   public void playDelayedSound(ISound var1, int var2) {
      this.delayedSounds.put(var1, this.playTime + var2);
   }

   public static URL getURLForSoundResource(ResourceLocation var0) {
      String var1 = String.format("%s:%s:%s", "mcsounddomain", var0.C(), var0.getResourcePath());
      SoundManager$2 var2 = new SoundManager$2(var0);

      try {
         return new URL((URL)null, var1, var2);
      } catch (MalformedURLException var4) {
         throw new Error("TODO: Sanely handle url exception! :D");
      }
   }

   public void setListener(EntityPlayer var1, float var2) {
      if (this.loaded && var1 != null) {
         float var3 = var1.prevRotationPitch + (var1.rotationPitch - var1.prevRotationPitch) * var2;
         float var4 = var1.prevRotationYaw + (var1.rotationYaw - var1.prevRotationYaw) * var2;
         double var5 = var1.prevPosX + (var1.posX - var1.prevPosX) * (double)var2;
         double var7 = var1.prevPosY + (var1.posY - var1.prevPosY) * (double)var2 + (double)var1.getEyeHeight();
         double var9 = var1.prevPosZ + (var1.posZ - var1.prevPosZ) * (double)var2;
         float var11 = MathHelper.cos((var4 + 90.0F) * ((float)Math.PI / 180F));
         float var12 = MathHelper.sin((var4 + 90.0F) * ((float)Math.PI / 180F));
         float var13 = MathHelper.cos(-var3 * ((float)Math.PI / 180F));
         float var14 = MathHelper.sin(-var3 * ((float)Math.PI / 180F));
         float var15 = MathHelper.cos((-var3 + 90.0F) * ((float)Math.PI / 180F));
         float var16 = MathHelper.sin((-var3 + 90.0F) * ((float)Math.PI / 180F));
         float var17 = var11 * var13;
         float var18 = var12 * var13;
         float var19 = var11 * var15;
         float var20 = var12 * var15;
         this.sndSystem.setListenerPosition((float)var5, (float)var7, (float)var9);
         this.sndSystem.setListenerOrientation(var17, var14, var18, var19, var16, var20);
      }

   }
}
