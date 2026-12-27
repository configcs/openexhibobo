package exhibition;

import client.event.Event;
import client.event.EventBus;
import client.event.EventListener;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.MotionUpdateEvent;
import client.event.MovementInputEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.PlayerTickEvent;
import client.event.RotationEvent;
import client.event.StrafeEvent;
import client.event.TickEvent;
import client.gui.ClientMainMenu;
import client.gui.ImGuiManager;
import client.management.DiscordRpcManager;
import client.management.FriendManager;
import client.management.IrcShoutHandler;
import client.management.MacroManager;
import client.management.SpotifyConfig;
import client.minecraft.MinecraftHolder;
import client.minecraft.ViaMCP;
import client.misc.SilentRotationHandler;
import client.module.Module;
import client.module.player.BedFucker;
import client.network.PacketLag;
import client.util.ColorPalette;
import client.util.CombatUtil;
import client.util.CustomFontRenderer;
import client.util.FileCategory;
import client.util.FontLoader;
import client.util.FontManager;
import client.util.FontRendererWrapper;
import client.util.PacketActionTracker;
import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import exhibition.gui.altmanager.FileManager;
import exhibition.gui.click.ClickGui;
import exhibition.gui.console.SourceConsoleGUI;
import exhibition.gui.generators.handlers.altening.AlteningGenHandler;
import exhibition.gui.generators.handlers.altening.stupidaltserviceshit.AltService;
import exhibition.gui.generators.handlers.altening.stupidaltserviceshit.SSLVerification;
import exhibition.gui.screen.GuiChangelog;
import exhibition.gui.screen.impl.mainmenu.GuiLoginMenu;
import exhibition.management.ChatOutput;
import exhibition.management.ModuleManager;
import exhibition.management.command.CommandManager;
import exhibition.management.config.ConfigManager;
import exhibition.management.font.TTFFontRenderer;
import exhibition.management.notifications.NotificationManager;
import exhibition.management.waypoints.WaypointManager;
import exhibition.util.HypixelUtil;
import exhibition.util.ObfuscationBase;
import exhibition.util.Timer;
import exhibition.util.security.AuthenticatedUser;
import exhibition.util.security.LoginUtil;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Locale;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;
import net.minecraft.block.Block;
import net.minecraft.block.BlockBed;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.server.S00PacketKeepAlive;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S03PacketTimeUpdate;
import net.minecraft.network.play.server.S08PacketPlayerPosLook;
import net.minecraft.network.play.server.S32PacketConfirmTransaction;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import org.apache.commons.io.FileUtils;

public class Client extends ObfuscationBase implements EventListener {
   public static Client INSTANCE;
   public static boolean firstLaunch;
   public static String buildVersion = "070326";
   public static String latestVersion;
   public static String clientFolderName = "ArthimoWare";
   public static ColorPalette colorPalette = new ColorPalette();
   public static MacroManager macroManager;
   public static ConfigManager configManager;
   public static WaypointManager waypointManager;
   public static long lastFrameTimeMs;
   public static AlteningGenHandler alteningGenHandler;
   public static AltService altService = new AltService();
   public static SSLVerification sSLVerification = new SSLVerification();
   public static int frameDeltaMs;
   public ModuleManager moduleManager;
   public static FileManager fileManager;
   public static ClickGui clickGui;
   public static SourceConsoleGUI sourceConsoleGUI;
   public static CommandManager commandManager;
   public static FontRenderer fontRenderer;
   public static FontRenderer fontRenderer_2;
   public static SilentRotationHandler silentRotationHandler;
   public static PacketActionTracker packetActionTracker;
   public static PacketLag packetLag;
   public File file;
   public GuiScreen screen = new ClientMainMenu();
   public boolean vanillaMainMenu;
   public static long sessionTicks = -1L;
   public static long sessionStartTime = -1L;
   public static boolean sessionActive = false;
   public static ResourceLocation resource = new ResourceLocation("textures/skeetchainmail.png");
   public static ResourceLocation resource_2 = new ResourceLocation("textures/cape.png");
   public static ResourceLocation resource_3 = new ResourceLocation("textures/remixCape.png");
   public static ResourceLocation resource_4 = new ResourceLocation("textures/overlay.png");
   public static AuthenticatedUser authenticatedUser;
   public static String accountUsername;
   public static String accountPassword;
   public static int accountUid = -1;
   public static boolean offlineMode = false;
   public static TTFFontRenderer tTFFontRenderer;
   public static TTFFontRenderer tTFFontRenderer_2;
   public static TTFFontRenderer tTFFontRenderer_3;
   public static TTFFontRenderer tTFFontRenderer_4;
   public static TTFFontRenderer tTFFontRenderer_5;
   public static TTFFontRenderer tTFFontRenderer_6;
   public static TTFFontRenderer tTFFontRenderer_7;
   public static TTFFontRenderer tTFFontRenderer_8;
   public static TTFFontRenderer tTFFontRenderer_9;
   public static TTFFontRenderer tTFFontRenderer_10;
   public static TTFFontRenderer tTFFontRenderer_11;
   public static TTFFontRenderer tTFFontRenderer_12;
   public static TTFFontRenderer tTFFontRenderer_13;
   public static CustomFontRenderer customFontRenderer;
   public static CustomFontRenderer customFontRenderer_2;
   public static CustomFontRenderer customFontRenderer_3;
   public static CustomFontRenderer customFontRenderer_4;
   public static CustomFontRenderer customFontRenderer_5;
   public static CustomFontRenderer customFontRenderer_6;
   public static CustomFontRenderer customFontRenderer_7;
   public static CustomFontRenderer customFontRenderer_8;
   public static CustomFontRenderer customFontRenderer_9;
   public static FontManager fontManager;
   public static FontManager fontManager_2;
   public static FontManager fontManager_3;
   public static FontManager fontManager_4;
   public static FontManager fontManager_5;
   public static FontRendererWrapper fontRendererWrapper;
   public static FontRendererWrapper fontRendererWrapper_2;
   public static FontRendererWrapper fontRendererWrapper_3;
   public static TTFFontRenderer[] tTFFontRendererArray;
   public static volatile boolean fontsInitialized = false;
   public boolean flag_6;
   public ProgressScreen progressScreen;
   public String hypixelApiKey = null;
   public static boolean discordRpcEnabled = false;
   public static boolean flag_8 = true;
   public boolean loginConfirm;
   public static boolean isBetaBuild = false;
   public static boolean betaBuildChecked = false;
   public final Timer timer = new Timer();
   public double pitSpawnY = (double)86.0F;
   public final ArrayBlockingQueue arrayBlockingQueue = new ArrayBlockingQueue(5);
   public long lastTimeUpdateMs = -1L;
   public final Timer timer_2 = new Timer();
   public static boolean flag_12 = true;
   public static EntityLivingBase entityLivingBase = null;
   public static int tickCountdown = 0;

   public Client(ProgressScreen var1) {
      this.processProgressScreen(var1);
   }

   public void processProgressScreen(ProgressScreen var1) {
      INSTANCE = this;
      this.progressScreen = var1;
      this.progressScreen.render();
      this.progressScreen.advance();
      latestVersion = buildVersion;
      this.progressScreen.advance();
      this.progressScreen.advance();
      this.progressScreen.advance();
      this.progressScreen.advance();
      if (!isArmLinux()) {
         discordRpcEnabled = DiscordRpcManager.start();
      }

      this.initFonts();
      this.file = new File(clientFolderName);
      this.progressScreen.advance();
      commandManager = new CommandManager();
      this.moduleManager = new ModuleManager(Module.class);
      this.progressScreen.advance();

      try {
         ViaMCP.init();
         ViaMCP.INSTANCE.initDefaultSlider();
         ViaMCP.INSTANCE.getProtocolSlider().setProtocolVersion(ProtocolVersion.v1_8.getVersion());
      } catch (Exception var3) {
         var3.printStackTrace();
      }

      this.progressScreen.advance();
      if (!isArmLinux()) {
         ImGuiManager.init();
      }

      this.loadConsent();
   }

   public boolean checkFlag_2() {
      return false;
   }

   public static boolean isArmLinux() {
      String var0 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      String var1 = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
      return var0.contains("linux") && (var1.contains("aarch64") || var1.equals("arm64"));
   }

   public static boolean checkFlag_5() {
      return false;
   }

   public boolean checkFlag() {
      return false;
   }

   public static AuthenticatedUser getAuthenticatedUser() {
      return authenticatedUser;
   }

   public static void setAuthenticatedUser(Object var0) {
      authenticatedUser = (AuthenticatedUser)((ObfuscationBase)var0).getObfuscationBase();
   }

   public static ClickGui getClickGui() {
      return clickGui;
   }

   public static SourceConsoleGUI getSourceConsoleGUI() {
      return sourceConsoleGUI;
   }

   public static FileManager getFileManager() {
      return fileManager;
   }

   public void processFile() {
      commandManager.registerCommands();
      firstLaunch = !getFile_3().exists();
      this.moduleManager.initialize();
      ModuleManager.loadSettings();
      (fileManager = new FileManager()).loadAltFiles();
      sourceConsoleGUI = new SourceConsoleGUI();
      waypointManager = new WaypointManager();
      configManager = new ConfigManager();
      macroManager = new MacroManager();
      alteningGenHandler = new AlteningGenHandler();
      clickGui = new ClickGui();
      FriendManager.reloadFriends();
      silentRotationHandler = new SilentRotationHandler();
      packetActionTracker = new PacketActionTracker();
      packetLag = new PacketLag();
      EventBus.processEventListener(this);
      EventBus.processEventListener(IrcShoutHandler.getINSTANCE());
   }

   public void initFonts() {
      tTFFontRenderer = new TTFFontRenderer(new Font("Impact", 0, 24), true);
      tTFFontRenderer_2 = new TTFFontRenderer(new Font("Tahoma Bold", 0, 11), true);
      tTFFontRenderer_3 = new TTFFontRenderer(new Font("Tahoma", 0, 9), false);
      tTFFontRenderer_12 = new TTFFontRenderer(new Font("Tahoma Bold", 0, 10), true);
      tTFFontRenderer_4 = new TTFFontRenderer(new Font("Tahoma", 0, 10), false);
      tTFFontRenderer_5 = new TTFFontRenderer(new Font("Arial Bold", 1, 11), false);
      fontManager_5 = new FontManager(new Font("Tahoma", 0, 10), false);
      tTFFontRenderer_13 = new TTFFontRenderer(new Font("Tahoma", 0, 10), true);
      tTFFontRenderer_9 = new TTFFontRenderer(new Font("Tahoma Bold", 0, 10), true);
      fontManager_3 = new FontManager(new Font("Tahoma", 0, 20), true);
      fontManager_4 = new FontManager(new Font("Tahoma", 0, 16), true);
      tTFFontRenderer_7 = new TTFFontRenderer(new Font("Lucida Console", 0, 9), false);
      tTFFontRenderer_8 = new TTFFontRenderer(new Font("Lucida Console", 0, 10), false);
      tTFFontRenderer_11 = new TTFFontRenderer(new Font("Tahoma", 0, 16), true);
      tTFFontRenderer_10 = new TTFFontRenderer(new Font("Tahoma", 0, 18), true);
      fontManager = new FontManager(new Font("Tahoma Bold", 0, 10), true);
      fontManager_2 = new FontManager(new Font("Tahoma", 0, 18), true);
      fontRendererWrapper = new FontRendererWrapper(new FontManager(new Font("Calibri", 0, 20), true));
      fontRendererWrapper_2 = new FontRendererWrapper(new FontManager(new Font("Roboto", 0, 20), true));
      fontRendererWrapper_3 = new FontRendererWrapper(new FontManager(new Font("Roboto", 0, 14), true));
      customFontRenderer = new CustomFontRenderer("arial.ttf", 0, 16, 7, false);
      customFontRenderer_2 = new CustomFontRenderer("ArialBold.ttf", 0, 16, 7, false);
      customFontRenderer_3 = new CustomFontRenderer("ProximaNovaLight.otf", 0, 16, 7, false);
      customFontRenderer_4 = new CustomFontRenderer("roboto.ttf", 0, 12, 7, false);
      customFontRenderer_5 = new CustomFontRenderer("roboto.ttf", 0, 15, 7, false);
      customFontRenderer_6 = new CustomFontRenderer("roboto.ttf", 0, 16, 7, false);
      customFontRenderer_7 = new CustomFontRenderer("Icon.ttf", 0, 10, 7, false);
      customFontRenderer_8 = customFontRenderer_5;
      customFontRenderer_9 = customFontRenderer_5;

      try {
         InputStream var1 = this.getClass().getResourceAsStream("/assets/minecraft/font.ttf");
         Font var2 = Font.createFont(0, var1);
         var2 = var2.deriveFont(0, 36.0F);
         tTFFontRenderer_6 = new TTFFontRenderer(var2, true);
      } catch (Exception var4) {
         System.out.println("Error loading font?");
         tTFFontRenderer_6 = new TTFFontRenderer(new Font("Impact", 0, 36), true);
      }

      tTFFontRendererArray = new TTFFontRenderer[10];
      tTFFontRendererArray[0] = new TTFFontRenderer(new Font("Calibri Bold", 0, 12), true);
      tTFFontRendererArray[1] = new TTFFontRenderer(new Font("Calibri Bold", 0, 18), true);
      tTFFontRendererArray[2] = new TTFFontRenderer((new Font("Calibri Bold", 0, 11)).deriveFont(10.5F), false);
      tTFFontRendererArray[3] = new TTFFontRenderer((new Font("Helvetica", 0, 13)).deriveFont(13.5F), true);
      tTFFontRendererArray[4] = new TTFFontRenderer(new Font("Calibri", 0, 20), true);

      try {
         FontLoader.reloadFonts();
      } catch (Throwable var3) {
         var3.printStackTrace();
      }

      fontsInitialized = true;
   }

   public static void ensureFontsInitialized() {
      if (!fontsInitialized || fontManager_2 == null) {
         synchronized(Client.class) {
            if (!fontsInitialized || fontManager_2 == null) {
               try {
                  if (INSTANCE != null) {
                     INSTANCE.initFonts();
                  }
               } catch (Throwable var4) {
               }

               if (fontManager_2 == null) {
                  try {
                     fontManager_2 = new FontManager(new Font("Tahoma", 0, 18), true);
                  } catch (Throwable var3) {
                  }
               }

            }
         }
      }
   }

   public void loadConsent() {
      String var2 = "";

      try {
         var2 = FileUtils.readFileToString(this.getFile_2());
         SpotifyConfig.load();
      } catch (IOException var8) {
         return;
      }

      for(String var6 : var2.split("\n")) {
         if (var6.contains("loginConfirm")) {
            String[] var7 = var6.split(":");
            if (var7.length > 1) {
               this.loginConfirm = Boolean.parseBoolean(var7[1]);
            }
         }
      }

   }

   public void saveConsent() {
      try {
         FileUtils.write(this.getFile_2(), "loginConfirm:" + this.loginConfirm);
      } catch (IOException var2) {
         var2.printStackTrace();
      }

   }

   public File getFile_2() {
      String var10002 = this.getFile().getAbsolutePath();
      File var1 = new File(var10002 + File.separator + "Consents.txt");
      if (!var1.exists()) {
         try {
            var1.createNewFile();
         } catch (IOException var3) {
            var3.printStackTrace();
         }
      }

      return var1;
   }

   public File getFile() {
      String var10002 = getFile_3().getAbsolutePath();
      File var1 = new File(var10002 + File.separator + FileCategory.Other.getText());
      if (!var1.exists()) {
         var1.mkdirs();
      }

      return var1;
   }

   public static GuiScreen getGuiScreen() {
      try {
         String var10000 = buildVersion.substring(0, 2);
         String var0 = var10000 + "/" + buildVersion.substring(2, 4) + "/20" + buildVersion.substring(4, 6);
         String var1 = LoginUtil.getPassword();
         if (var1.equals("")) {
            return new GuiChangelog();
         }

         var10000 = var1.substring(0, 2);
         String var2 = var10000 + "/" + var1.substring(2, 4) + "/20" + var1.substring(4, 6);
         SimpleDateFormat var3 = new SimpleDateFormat("MM/dd/yyyy");
         if (var3.parse(var0).after(var3.parse(var2)) && buildVersion.equals(latestVersion)) {
            return new GuiChangelog();
         }
      } catch (Exception var4) {
      }

      return new GuiLoginMenu(true);
   }

   public static boolean isBetaBuild() {
      if (!betaBuildChecked) {
         try {
            String var10000 = buildVersion.substring(0, 2);
            String var0 = var10000 + "/" + buildVersion.substring(2, 4) + "/20" + buildVersion.substring(4, 6);
            var10000 = latestVersion.substring(0, 2);
            String var1 = var10000 + "/" + latestVersion.substring(2, 4) + "/20" + latestVersion.substring(4, 6);
            SimpleDateFormat var2 = new SimpleDateFormat("MM/dd/yyyy");
            isBetaBuild = var2.parse(var0).after(var2.parse(var1));
            betaBuildChecked = true;
         } catch (Exception var3) {
         }
      }

      return isBetaBuild;
   }

   public static ModuleManager getModuleManager() {
      return INSTANCE.moduleManager;
   }

   public static File getFile_3() {
      return INSTANCE.file;
   }

   public static boolean isVanillaMainMenu() {
      return INSTANCE.vanillaMainMenu;
   }

   public static void refreshMainMenu(boolean var0) {
      INSTANCE.screen = new ClientMainMenu();
   }

   public static void reloadClickGui() {
      clickGui = new ClickGui();
   }

   public boolean isLagging() {
      return this.timer.matches_2(350L);
   }

   public static String getTps() {
      Client var1 = INSTANCE;
      if (var1.arrayBlockingQueue.size() <= 1) {
         return "N/A";
      } else {
         double var2 = (double)0.0F;

         for(Long var5 : client.util.DecompilerRuntime.<Long>asIterable(var1.arrayBlockingQueue)) {
            double var6 = (double)var5 / (double)1000.0F;
            double var8 = MathHelper.clampDouble((double)20.0F / var6, (double)0.0F, (double)20.0F);
            var2 += var8;
         }

         return String.format("%.1f", var2 / (double)var1.arrayBlockingQueue.size());
      }
   }

   public String getMain() {
      return "main";
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerTickEvent.class, PlayerMotionEvent.class, StrafeEvent.class, MovementInputEvent.class, RotationEvent.class, TickEvent.class, GameTickEvent.class, MotionUpdateEvent.class}
   )
   public void onEvent(Event var1) {
      Minecraft var3 = Minecraft.getMinecraft();
      if (var1 instanceof PacketEvent) {
         PacketEvent var4 = (PacketEvent)var1.getEvent();
         Packet var5 = var4.getPacket();
         if (var4.isInbound() && !(var5 instanceof S00PacketKeepAlive) && !(var5 instanceof S32PacketConfirmTransaction)) {
            this.timer.reset();
         }

         BedFucker var6 = (BedFucker)((BedFucker)getModuleManager().getObjectForClass(BedFucker.class)).getModule();
         if (var5 instanceof S02PacketChat && (Boolean)var6.whitelist.getValue()) {
            String var7 = ((S02PacketChat)var5).getChatComponent().getFormattedText();
            if (var7.contains("§e§lProtect your bed and destroy the enemy bed") || var7.contains("§e§lDestroy the enemy bed and then eliminate them")) {
               var6.whitelistPending = true;
            }
         }

         if (var5 instanceof S08PacketPlayerPosLook && var6.whitelistPending) {
            NotificationManager.getInstance().post("BedFucker", "Whitelist Your Bed!");
            var6.whitelistPending = false;
            var6.arrayList.clear();
            var6.scheduledExecutorService.schedule(() -> Client.lambda$onEvent$0((net.minecraft.client.Minecraft)null, (client.module.player.BedFucker)null), 1L, TimeUnit.SECONDS);
         }

         if (var3.thePlayer != null && var3.theWorld != null && HypixelUtil.isOnHypixel()) {
            if (var5 instanceof C03PacketPlayer && this.hypixelApiKey == null && var3.thePlayer.ticksExisted > 10) {
               this.hypixelApiKey = "";
               return;
            }

            if (var5 instanceof S03PacketTimeUpdate) {
               try {
                  if (this.lastTimeUpdateMs == -1L) {
                     this.lastTimeUpdateMs = System.currentTimeMillis();
                     return;
                  }

                  while(this.arrayBlockingQueue.remainingCapacity() == 0) {
                     this.arrayBlockingQueue.remove();
                  }

                  long var16 = System.currentTimeMillis();
                  this.arrayBlockingQueue.offer(var16 - this.lastTimeUpdateMs);
                  this.lastTimeUpdateMs = var16;
               } catch (Exception var10) {
               }
            }

            if (var5 instanceof S02PacketChat) {
               S02PacketChat var17 = (S02PacketChat)var5;
               String var8 = StringUtils.stripControlCodes(var17.getChatComponent().getUnformattedText());
               if (var8.contains("Your new API key is ")) {
                  this.hypixelApiKey = var8.split("Your new API key is ")[1].trim();
                  ChatOutput.getInstance().print("Key " + this.hypixelApiKey);
               }
            }
         }
      }

      if (var1 instanceof PlayerTickEvent) {
         if (sessionStartTime == -1L) {
            sessionStartTime = System.currentTimeMillis();
            if (var3.getCurrentServerData() != null) {
               if (HypixelUtil.isHypixelScoreboard()) {
                  DiscordRpcManager.updatePresence("In Game", "Playing Hypixel");
               } else {
                  DiscordRpcManager.updatePresence("In Game", "Playing on a server");
               }
            }
         }

         boolean var11 = HypixelUtil.isOnHypixel() && HypixelUtil.isScoreboardTitleContaining("PIT");
         boolean var14 = var3.thePlayer.posY > INSTANCE.pitSpawnY && var3.thePlayer.posX < (double)30.0F && var3.thePlayer.posX > (double)-30.0F && var3.thePlayer.posZ < (double)30.0F && var3.thePlayer.posZ > (double)-30.0F;
         if (CombatUtil.isMoving() && (!var11 || !var14)) {
            this.timer_2.reset();
         }

         if (var3.thePlayer.isAllowEdit() && !HypixelUtil.isGameStarting() && HypixelUtil.isScoreboardLineContaining("www.hypixel.net") && !this.timer_2.matches(15000L)) {
            ++sessionTicks;
            sessionActive = true;
         } else {
            sessionActive = false;
         }

         if (var11) {
            for(Entity var18 : client.util.DecompilerRuntime.<Entity>asIterable(var3.theWorld.getLoadedEntityList())) {
               if (var18 instanceof EntityPlayer && !(var18 instanceof EntityPlayerSP)) {
                  EntityPlayer var19 = (EntityPlayer)var18;
                  if (var19.isRiding() && var19.ridingEntity instanceof EntityArmorStand) {
                     EntityArmorStand var9 = (EntityArmorStand)var19.ridingEntity;
                     if (var19.posX == var19.lastTickPosX && var19.posY == var19.lastTickPosY && var19.posZ == var19.lastTickPosZ || var9.posX == var9.lastTickPosX && var9.posY == var9.lastTickPosY && var9.posZ == var9.lastTickPosZ) {
                        ++var19.suspicionScore;
                        if (var19.suspicionScore > 10) {
                           var19.ridingEntity = null;
                        }
                     } else {
                        --var19.suspicionScore;
                     }
                  }
               }
            }
         }
      }

      if (var1 instanceof MotionUpdateEvent var12) {
         if (var12.isPre() && tickCountdown > 0) {
            --tickCountdown;
         }
      }

      if (var1 instanceof PlayerMotionEvent var13) {
         ;
      }

   }

   public boolean isEntityLivingBase(EntityLivingBase var1) {
      if (!MinecraftHolder.mc.theWorld.loadedEntityList.contains(var1)) {
         return false;
      } else if (var1 != MinecraftHolder.mc.thePlayer && var1 != MinecraftHolder.mc.thePlayer.ridingEntity) {
         if (var1 != MinecraftHolder.mc.getRenderViewEntity() && var1 != MinecraftHolder.mc.getRenderViewEntity().ridingEntity) {
            return var1.deathTime > 0 ? false : false;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void lambda$onEvent$0(Minecraft var0, BedFucker var1) {
      int var3 = MathHelper.floorDouble(var0.thePlayer.posX);
      int var4 = MathHelper.floorDouble(var0.thePlayer.posY + (double)var0.thePlayer.getEyeHeight());
      int var5 = MathHelper.floorDouble(var0.thePlayer.posZ);

      for(int var6 = var3 - 25; var6 <= var3 + 25; ++var6) {
         for(int var7 = var4 - 25; var7 <= var4 + 25; ++var7) {
            for(int var8 = var5 - 25; var8 <= var5 + 25; ++var8) {
               BlockPos var9 = new BlockPos(var6, var7, var8);
               Block var10 = var0.theWorld.getBlockState(var9).getBlock();
               var0.theWorld.getBlockState(var9);
               if (var10 instanceof BlockBed) {
                  var1.arrayList.add(var9);
               }
            }
         }
      }

   }
}
