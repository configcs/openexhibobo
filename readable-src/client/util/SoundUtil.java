package client.util;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.sound.sampled.FloatControl.Type;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.util.ResourceLocation;

public class SoundUtil {
   public static final Minecraft mc = Minecraft.getMinecraft();
   public static final String PLAYING_PREFIX = "[SoundUtil] Playing: ";

   public static void playSound(String var0) {
      SoundHandler var1 = mc.getSoundHandler();
      if (var1 != null) {
         PositionedSoundRecord var2 = PositionedSoundRecord.create(new ResourceLocation(var0));
         var1.playSound(var2);
      }

   }

   public static void playSound(ResourceLocation var0, float var1) {
      ThreadPool.processRunnable(() -> SoundUtil.lambda$playSound$0((net.minecraft.util.ResourceLocation)null, 0));
   }

   public static void playSound(File var0, float var1) {
      ThreadPool.processRunnable(() -> SoundUtil.lambda$playSound$1((java.io.File)null, 0));
   }

   public static void lambda$playSound$1(File var0, float var1) {
      try {
         BufferedInputStream var2 = new BufferedInputStream(new FileInputStream(var0));
         AudioInputStream var3 = AudioSystem.getAudioInputStream(var2);
         Clip var4 = AudioSystem.getClip();
         var4.open(var3);
         FloatControl var5 = (FloatControl)var4.getControl(Type.MASTER_GAIN);
         float var6 = var5.getMaximum() - var5.getMinimum();
         float var7 = var6 * var1 + var5.getMinimum();
         var5.setValue(var7);
         var4.start();
         System.out.println("[SoundUtil] Playing: " + var0.getName());
      } catch (IOException | LineUnavailableException | UnsupportedAudioFileException var8) {
         ((Exception)var8).printStackTrace();
      }

   }

   public static void lambda$playSound$0(ResourceLocation var0, float var1) {
      try {
         BufferedInputStream var2 = new BufferedInputStream(mc.getResourceManager().getResource(var0).getInputStream());
         AudioInputStream var3 = AudioSystem.getAudioInputStream(var2);
         Clip var4 = AudioSystem.getClip();
         var4.open(var3);
         FloatControl var5 = (FloatControl)var4.getControl(Type.MASTER_GAIN);
         float var6 = var5.getMaximum() - var5.getMinimum();
         float var7 = var6 * var1 + var5.getMinimum();
         var5.setValue(var7);
         var4.start();
      } catch (IOException | LineUnavailableException | UnsupportedAudioFileException var8) {
         ((Exception)var8).printStackTrace();
      }

   }
}
