package net.minecraft.realms;

import com.google.common.util.concurrent.ListenableFuture;
import com.mojang.authlib.GameProfile;
import com.mojang.util.UUIDTypeAdapter;
import java.net.Proxy;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.settings.GameSettings$Options;
import net.minecraft.util.Session;
import net.minecraft.world.WorldSettings$GameType;

public class Realms {
   public static boolean isTouchScreen() {
      return Minecraft.getMinecraft().gameSettings.touchscreen;
   }

   public static Proxy getProxy() {
      return Minecraft.getMinecraft().getProxy();
   }

   public static String sessionId() {
      Session var0 = Minecraft.getMinecraft().getSession();
      return var0 == null ? null : var0.getSessionID();
   }

   public static String A() {
      Session var0 = Minecraft.getMinecraft().getSession();
      return var0 == null ? null : var0.N();
   }

   public static long currentTimeMillis() {
      return Minecraft.getSystemTime();
   }

   public static String getSessionId() {
      return Minecraft.getMinecraft().getSession().getSessionID();
   }

   public static String getUUID() {
      return Minecraft.getMinecraft().getSession().getPlayerID();
   }

   public static String N() {
      return Minecraft.getMinecraft().getSession().N();
   }

   public static String uuidToName(String var0) {
      return Minecraft.getMinecraft().getSessionService().fillProfileProperties(new GameProfile(UUIDTypeAdapter.fromString(var0), (String)null), false).getName();
   }

   public static void setScreen(RealmsScreen var0) {
      Minecraft.getMinecraft().displayGuiScreen(var0.getProxy());
   }

   public static String getGameDirectoryPath() {
      return Minecraft.getMinecraft().mcDataDir.getAbsolutePath();
   }

   public static int w() {
      return WorldSettings$GameType.SURVIVAL.getID();
   }

   public static int g() {
      return WorldSettings$GameType.CREATIVE.getID();
   }

   public static int f() {
      return WorldSettings$GameType.ADVENTURE.getID();
   }

   public static int R() {
      return WorldSettings$GameType.SPECTATOR.getID();
   }

   public static void setConnectedToRealms(boolean var0) {
      Minecraft.getMinecraft().setConnectedToRealms(var0);
   }

   public static ListenableFuture downloadResourcePack(String var0, String var1) {
      ListenableFuture var2 = Minecraft.getMinecraft().getResourcePackRepository().downloadResourcePack(var0, var1);
      return var2;
   }

   public static void clearResourcePack() {
      Minecraft.getMinecraft().getResourcePackRepository().clearResourcePack();
   }

   public static boolean getRealmsNotificationsEnabled() {
      return Minecraft.getMinecraft().gameSettings.getOptionOrdinalValue(GameSettings$Options.REALMS_NOTIFICATIONS);
   }

   public static boolean inTitleScreen() {
      return Minecraft.getMinecraft().currentScreen != null && Minecraft.getMinecraft().currentScreen instanceof GuiMainMenu;
   }
}
