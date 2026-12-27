package net.minecraft.client.audio;

import com.google.common.collect.Lists;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.ParameterizedType;
import java.util.ArrayList;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourceManagerReloadListener;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ITickable;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SoundHandler implements IResourceManagerReloadListener, ITickable {
   public static final Logger logger = LogManager.getLogger();
   public static final Gson GSON = new GsonBuilder().registerTypeAdapter(SoundList.class, new SoundListSerializer()).create();
   public static final ParameterizedType TYPE = new SoundHandler$1();
   public static final SoundPoolEntry missing_sound = new SoundPoolEntry(new ResourceLocation("meta:missing_sound"), 0.0, 0.0, false);
   public final SoundRegistry sndRegistry = new SoundRegistry();
   public final SoundManager sndManager;
   public final IResourceManager mcResourceManager;

   public SoundHandler(IResourceManager var1, GameSettings var2) {
      this.mcResourceManager = var1;
      this.sndManager = new SoundManager(this, var2);
   }

   public void A(ResourceLocation var1) {
      SoundEventAccessorComposite var2 = new SoundEventAccessorComposite(var1, 1.0, 1.0, SoundCategory.MUSIC);
      this.sndRegistry.registerSound(var2);
      ResourceLocation var3 = new ResourceLocation(var1.getResourcePath());
      InputStream var4 = null;

      label38: {
         try {
            var4 = this.mcResourceManager.getResource(var3).getInputStream();
            break label38;
         } catch (FileNotFoundException var10) {
            logger.warn("File {} does not exist, cannot add it to event {}", new Object[]{var3, var1});
            return;
         } catch (IOException var11) {
            logger.warn("Could not load sound file " + var3 + ", cannot add it to event " + var1, var11);
         } finally {
            IOUtils.closeQuietly(var4);
         }

         return;
      }

      SoundEventAccessor var5 = new SoundEventAccessor(new SoundPoolEntry(var3, 1.0, 1.0, false), 1);
      var2.addSoundToEventPool(var5);
   }

   @Override
   public void onResourceManagerReload(IResourceManager var1) {
      this.sndManager.reloadSoundSystem();
      this.sndRegistry.clearMap();

      for (String var4 : client.util.DecompilerRuntime.<String>asIterable(var1.getResourceDomains())) {
         try {
            for (IResource var6 : client.util.DecompilerRuntime.<IResource>asIterable(var1.getAllResources(new ResourceLocation(var4, "sounds.json")))) {
               try {
                  Map var7 = this.getSoundMap(var6.getInputStream());

                  for (Entry var9 : client.util.DecompilerRuntime.<Entry>asIterable(var7.entrySet())) {
                     this.loadSoundResource(new ResourceLocation(var4, (String)var9.getKey()), (SoundList)var9.getValue());
                  }
               } catch (RuntimeException var10) {
                  logger.warn("Invalid sounds.json", var10);
               }
            }
         } catch (IOException var11) {
         }
      }
   }

   public Map getSoundMap(InputStream var1) {
      Map var2;
      try {
         var2 = (Map)GSON.fromJson(new InputStreamReader(var1), TYPE);
      } finally {
         IOUtils.closeQuietly(var1);
      }

      return var2;
   }

   public void loadSoundResource(ResourceLocation var1, SoundList var2) {
      boolean var4 = !this.sndRegistry.containsKey(var1);
      SoundEventAccessorComposite var5;
      if (!var4 && !var2.canReplaceExisting()) {
         var5 = (SoundEventAccessorComposite)this.sndRegistry.getObject(var1);
      } else {
         if (!var4) {
            logger.debug("Replaced sound event location {}", new Object[]{var1});
         }

         var5 = new SoundEventAccessorComposite(var1, 1.0, 1.0, var2.getSoundCategory());
         this.sndRegistry.registerSound(var5);
      }

      for (SoundList$SoundEntry var7 : client.util.DecompilerRuntime.<SoundList$SoundEntry>asIterable(var2.getSoundList())) {
         String var8 = var7.getSoundEntryName();
         ResourceLocation var9 = new ResourceLocation(var8);
         String var10 = var8.contains(":") ? var9.C() : var1.C();
         ISoundEventAccessor var11;
         switch (SoundHandler$3.q[var7.getSoundEntryType().ordinal()]) {
            case 1:
               ResourceLocation var12 = new ResourceLocation(var10, "sounds/" + var9.getResourcePath() + ".ogg");
               InputStream var13 = null;

               try {
                  var13 = this.mcResourceManager.getResource(var12).getInputStream();
               } catch (FileNotFoundException var19) {
                  logger.warn("File {} does not exist, cannot add it to event {}", new Object[]{var12, var1});
                  continue;
               } catch (IOException var20) {
                  logger.warn("Could not load sound file " + var12 + ", cannot add it to event " + var1, var20);
                  continue;
               } finally {
                  IOUtils.closeQuietly(var13);
               }

               var11 = new SoundEventAccessor(new SoundPoolEntry(var12, var7.X(), var7.Q(), var7.isStreaming()), var7.getSoundEntryWeight());
               break;
            case 2:
               var11 = new SoundHandler$2(this, var10, var7);
               break;
            default:
               throw new IllegalStateException("IN YOU FACE");
         }

         var5.addSoundToEventPool(var11);
      }
   }

   public SoundEventAccessorComposite getSound(ResourceLocation var1) {
      return (SoundEventAccessorComposite)this.sndRegistry.getObject(var1);
   }

   public void playSound(ISound var1) {
      this.sndManager.playSound(var1);
   }

   public void playDelayedSound(ISound var1, int var2) {
      this.sndManager.playDelayedSound(var1, var2);
   }

   public void setListener(EntityPlayer var1, float var2) {
      this.sndManager.setListener(var1, var2);
   }

   public void pauseSounds() {
      this.sndManager.pauseAllSounds();
   }

   public void stopSounds() {
      this.sndManager.stopAllSounds();
   }

   public void unloadSounds() {
      this.sndManager.unloadSoundSystem();
   }

   @Override
   public void update() {
      this.sndManager.updateAllSounds();
   }

   public void resumeSounds() {
      this.sndManager.resumeAllSounds();
   }

   public void setSoundLevel(SoundCategory var1, float var2) {
      if (var1 == SoundCategory.MASTER && var2 <= 0.0F) {
         this.stopSounds();
      }

      this.sndManager.setSoundCategoryVolume(var1, var2);
   }

   public void stopSound(ISound var1) {
      this.sndManager.stopSound(var1);
   }

   public SoundEventAccessorComposite getRandomSoundFromCategories(SoundCategory[] var1) {
      ArrayList var3 = Lists.newArrayList();

      for (ResourceLocation var5 : client.util.DecompilerRuntime.<ResourceLocation>asIterable(this.sndRegistry.getKeys())) {
         SoundEventAccessorComposite var6 = (SoundEventAccessorComposite)this.sndRegistry.getObject(var5);
         if (ArrayUtils.contains(var1, var6.getSoundCategory())) {
            var3.add(var6);
         }
      }

      return var3.isEmpty() ? null : (SoundEventAccessorComposite)var3.get(new Random().nextInt(var3.size()));
   }

   public boolean isSoundPlaying(ISound var1) {
      return this.sndManager.isSoundPlaying(var1);
   }
}
