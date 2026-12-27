package client.management;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URL;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.sound.sampled.FloatControl.Type;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.util.ChatComponentText;
import org.apache.commons.io.FileUtils;

public class IrcMusicPlayer {
   public static final File file = new File("ArthimoWare/irc_music");
   public static Clip clip = null;
   public static final Object audioLock = new Object();
   public static final long READ_TIMEOUT_MS = -1705372376113288608L;

   public static void playUrl(String var0) {
      try {
         stopMusic();
         String var2 = extractFileName(var0);
         File var7 = new File(file, var2);
         if (!var7.exists()) {
            System.out.println("[IRCMusic] Downloading: " + var0);
            downloadFile(var0, var7);
            System.out.println("[IRCMusic] Downloaded to: " + var7.getAbsolutePath());
         } else {
            System.out.println("[IRCMusic] Using cached file: " + var7.getAbsolutePath());
         }

         Minecraft var4 = Minecraft.getMinecraft();
         float var5 = var4.gameSettings.getSoundLevel(SoundCategory.MASTER);
         playAudioFile(var7, var5);
         if (var4.thePlayer != null) {
            var4.thePlayer.addChatMessage(new ChatComponentText("§a[Music] Now playing: " + var2));
         }

         System.out.println("[IRCMusic] Playback started: " + var2);
      } catch (Exception var6) {
         System.err.println("[IRCMusic] Error: " + var6.getMessage());
         var6.printStackTrace();
         Minecraft var3 = Minecraft.getMinecraft();
         if (var3.thePlayer != null) {
            var3.thePlayer.addChatMessage(new ChatComponentText("§c[Music] Error: " + var6.getMessage()));
         }
      }

   }

   public static String extractFileName(String var0) {
      String var2 = var0.substring(var0.lastIndexOf(47) + 1);
      if (var2.contains("?")) {
         var2 = var2.substring(0, var2.indexOf("?"));
      }

      String var3 = var2.toLowerCase();
      if (!var3.endsWith(".mp3") && !var3.endsWith(".wav")) {
         if (var0.toLowerCase().contains(".wav")) {
            var2 = "irc_music_" + System.currentTimeMillis() + ".wav";
         } else {
            var2 = "irc_music_" + System.currentTimeMillis() + ".mp3";
         }
      }

      return var2;
   }

   public static void downloadFile(String var0, File var1) throws IOException {
      URL var2 = new URL(var0);
      FileUtils.copyURLToFile(var2, var1, 10000, (int)READ_TIMEOUT_MS);
   }

   public static void playAudioFile(File var0, float var1) {
      (new Thread(() -> IrcMusicPlayer.lambda$playAudioFile$1((java.io.File)null, 0))).start();
   }

   public static void stopMusic() {
      synchronized(audioLock) {
         if (clip != null && clip.isRunning()) {
            System.out.println("[IRCMusic] Stopping current music");
            clip.stop();
            clip.close();
            clip = null;
         }

      }
   }

   public static void processFile() {
      try {
         if (file.exists()) {
            FileUtils.cleanDirectory(file);
            System.out.println("[IRCMusic] Cache cleared");
         }
      } catch (IOException var1) {
         System.err.println("[IRCMusic] Failed to clear cache: " + var1.getMessage());
      }

   }

   public static void lambda$playAudioFile$1(File var0, float var1) {
      try {
         synchronized(audioLock) {
            BufferedInputStream var3 = new BufferedInputStream(new FileInputStream(var0));
            AudioInputStream var4 = AudioSystem.getAudioInputStream(var3);
            clip = AudioSystem.getClip();
            clip.open(var4);
            FloatControl var5 = (FloatControl)clip.getControl(Type.MASTER_GAIN);
            float var6 = var5.getMaximum() - var5.getMinimum();
            float var7 = var6 * var1 + var5.getMinimum();
            var5.setValue(var7);
            clip.addLineListener(IrcMusicPlayer::lambda$playAudioFile$0);
            clip.start();
            System.out.println("[IRCMusic] Playing: " + var0.getName());
         }
      } catch (IOException | LineUnavailableException | UnsupportedAudioFileException var10) {
         System.err.println("[IRCMusic] Playback error: " + ((Exception)var10).getMessage());
         ((Exception)var10).printStackTrace();
      }

   }

   public static void lambda$playAudioFile$0(LineEvent var0) {
      if (var0.getType() == javax.sound.sampled.LineEvent.Type.STOP) {
         System.out.println("[IRCMusic] Playback finished");
         synchronized(audioLock) {
            if (clip != null) {
               clip.close();
               clip = null;
            }
         }
      }

   }

   static {
      if (!file.exists()) {
         file.mkdirs();
      }

   }
}
