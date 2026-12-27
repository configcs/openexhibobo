package exhibition.management;

import client.event.EventBus;
import client.gui.click.ClickGuiSettings;
import client.management.AbstractManager;
import client.management.NotificationType;
import client.management.SettingGroup;
import client.module.LegacyCategory;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.combat.AimAssist;
import client.module.combat.AutoBlockIn;
import client.module.combat.AutoClicker;
import client.module.combat.BackTrack;
import client.module.combat.Bypass;
import client.module.combat.HitSelect;
import client.module.combat.KillAura;
import client.module.combat.LagBlock;
import client.module.combat.LagExploit;
import client.module.combat.LagRange;
import client.module.combat.SimpleKillAura;
import client.module.data.ItemList;
import client.module.hud.NetInfo;
import client.module.hud.NoTitles;
import client.module.hud.TabGUI;
import client.module.misc.AntiDesync;
import client.module.misc.BanStatsAlert;
import client.module.misc.DisabledModule;
import client.module.misc.EmptyModule;
import client.module.misc.MCV;
import client.module.misc.OldAnimations;
import client.module.misc.Performance;
import client.module.misc.PlayPause;
import client.module.misc.ServerPacketFilter;
import client.module.misc.ToggleSounds;
import client.module.movement.Fly;
import client.module.movement.Jesus;
import client.module.movement.NoSlowDown;
import client.module.movement.Scaffold;
import client.module.movement.Sprint;
import client.module.movement.SprintReset;
import client.module.movement.Stasis;
import client.module.movement.Strafe;
import client.module.movement.WaterHop;
import client.module.other.AutoAccept;
import client.module.player.AutoToolModule;
import client.module.player.BedFucker;
import client.module.player.ClickTP;
import client.module.player.Eagle;
import client.module.player.InventoryCleaner;
import client.module.player.MiddleClick;
import client.module.player.NoHitDelay;
import client.module.player.NoJumpDelay;
import client.module.player.Respawn;
import client.module.player.ViaVersionFix;
import client.module.render.ChestESP;
import client.module.render.EnchantEffect;
import client.module.render.HealthDisplay;
import client.module.render.NoItems;
import client.module.render.PlayerModel;
import client.module.render.RenderTest;
import client.module.render.ThirdPerson;
import client.obf.ReflectionNameResolver;
import client.util.BlockList;
import client.util.FileCategory;
import client.util.Keybind;
import client.util.ModeSetting;
import client.util.Setting;
import client.util.ValueParser;
import exhibition.Client;
import exhibition.management.notifications.NotificationManager;
import exhibition.module.impl.combat.AntiBot;
import exhibition.module.impl.combat.AntiVelocity;
import exhibition.module.impl.combat.AutoPot;
import exhibition.module.impl.combat.AutoSoup;
import exhibition.module.impl.combat.Criticals;
import exhibition.module.impl.combat.Killaura;
import exhibition.module.impl.combat.Reach;
import exhibition.module.impl.gta.Aimbot;
import exhibition.module.impl.gta.AntiAim;
import exhibition.module.impl.gta.ZombieAim;
import exhibition.module.impl.hud.ArmorStatus;
import exhibition.module.impl.hud.BetterHotbar;
import exhibition.module.impl.hud.HUD;
import exhibition.module.impl.hud.Indicators;
import exhibition.module.impl.hud.Radar;
import exhibition.module.impl.hud.TargetHUD;
import exhibition.module.impl.movement.AntiFall;
import exhibition.module.impl.movement.Blink;
import exhibition.module.impl.movement.LongJump;
import exhibition.module.impl.movement.Phase;
import exhibition.module.impl.movement.Speed;
import exhibition.module.impl.movement.Step;
import exhibition.module.impl.movement.TargetStrafe;
import exhibition.module.impl.other.Animations;
import exhibition.module.impl.other.AutoGG;
import exhibition.module.impl.other.AutoMath;
import exhibition.module.impl.other.AutoOOF;
import exhibition.module.impl.other.AutoPlay;
import exhibition.module.impl.other.AutoSay;
import exhibition.module.impl.other.ChatCommands;
import exhibition.module.impl.other.ChatFilter;
import exhibition.module.impl.other.ChestStealer;
import exhibition.module.impl.other.HackerDetect;
import exhibition.module.impl.other.KillSults;
import exhibition.module.impl.other.LightningLog;
import exhibition.module.impl.other.MCF;
import exhibition.module.impl.other.NickDetector;
import exhibition.module.impl.other.PingSpoof;
import exhibition.module.impl.other.PitNotifications;
import exhibition.module.impl.other.Spotify;
import exhibition.module.impl.other.StreamerMode;
import exhibition.module.impl.other.SurvivalNuker;
import exhibition.module.impl.other.Timer;
import exhibition.module.impl.player.AntiObby;
import exhibition.module.impl.player.FastPlace;
import exhibition.module.impl.player.FastUse;
import exhibition.module.impl.player.InventoryWalk;
import exhibition.module.impl.player.MysticSwap;
import exhibition.module.impl.player.NoRotate;
import exhibition.module.impl.player.SpeedMine;
import exhibition.module.impl.render.Brightness;
import exhibition.module.impl.render.Chams;
import exhibition.module.impl.render.Crosshair;
import exhibition.module.impl.render.ESP2D;
import exhibition.module.impl.render.Freecam;
import exhibition.module.impl.render.Lines;
import exhibition.module.impl.render.MoreParticles;
import exhibition.module.impl.render.Nametags;
import exhibition.module.impl.render.SilentView;
import exhibition.module.impl.render.SpookySkeltal;
import exhibition.module.impl.render.TargetESP;
import exhibition.module.impl.render.Waypoints;
import exhibition.module.impl.render.Weather;
import exhibition.module.impl.render.Xray;
import exhibition.util.FileUtils;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.jar.JarEntry;
import java.util.jar.JarInputStream;
import java.util.stream.Stream;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ModuleManager extends AbstractManager {
   public static final File file = FileUtils.computeFile("Mods");
   public static final File file_2 = FileUtils.computeFile("Binds");
   public static final File file_3 = FileUtils.computeFile("Sets");
   public boolean initialized;

   public ModuleManager(Class var1) {
      super(var1, 0);
   }

   public void initialize() {
      if (!this.initialized) {
         try {
            this.addObject(new Criticals(new ModuleInfo(LegacyCategory.legacyCategory, "Criticals", "Force critical attack each hit.")));
            this.addObject(new AntiBot(new ModuleInfo(LegacyCategory.legacyCategory, "AntiBot", "Ignores/Removes bots.")));
            this.addObject(new AutoSoup(new ModuleInfo(LegacyCategory.legacyCategory, "AutoSoup", "Consumes soups to heal for you.")));
            this.addObject(new AntiVelocity(new ModuleInfo(LegacyCategory.legacyCategory, "AntiVelocity", "Reduce/Remove velocity.")));
            this.addObject(new KillAura(new ModuleInfo(LegacyCategory.legacyCategory, "KillAura", "Attacks entities for you.")));
            this.addObject(new AutoPot(new ModuleInfo(LegacyCategory.legacyCategory, "AutoPot", "Throws potions to heal for you.")));
            this.addObject(new Killaura(new ModuleInfo(LegacyCategory.legacyCategory, "AutoProjectiles", "Automatically throws snowballs and eggs at targets.")));
            this.addObject(new Bypass(new ModuleInfo(LegacyCategory.legacyCategory, "Bypass", "Old Bypass module.")));
            this.addObject(new AutoClicker(new ModuleInfo(LegacyCategory.legacyCategory, "AutoClicker", "Auto clicks for you.")));
            this.addObject(new LagRange(new ModuleInfo(LegacyCategory.legacyCategory, "LagRange", "Teleport near your target makes you more hard to hit.")));
            this.addObject(new BackTrack(new ModuleInfo(LegacyCategory.legacyCategory, "BackTrack", "Queue entity packets with configurable latency.")));
            this.addObject(new AutoBlockIn(new ModuleInfo(LegacyCategory.legacyCategory, "AutoBlockIn", "Automatically blocks yourself in with nearby blocks.")));
            this.addObject(new AimAssist(new ModuleInfo(LegacyCategory.legacyCategory, "AimAssist", "auto aim at targets.")));
            this.addObject(new Reach(new ModuleInfo(LegacyCategory.legacyCategory, "Reach", "Hit target way longer.")));
            this.addObject(new HitSelect(new ModuleInfo(LegacyCategory.legacyCategory, "HitSelect", "Filters unnecessary clicks during combat.")));
            this.addObject(new SprintReset(new ModuleInfo(LegacyCategory.legacyCategory, "Wtap", "Reset sprint on hit for better knockback/combos.")));
            this.addObject(new LagExploit(new ModuleInfo(LegacyCategory.legacyCategory, "LagExploit", "")));
            this.addObject(new LagBlock(new ModuleInfo(LegacyCategory.legacyCategory, "LagBlock", "A different kind of lag base autoblock, more useful in legit or semi rage gameplay")));
            this.addObject(new SpeedMine(new ModuleInfo(LegacyCategory.legacyCategory_2, "SpeedMine", "Mine blocks faster.")));
            this.addObject(new AutoToolModule(new ModuleInfo(LegacyCategory.legacyCategory_2, "AutoTool", "Switches to best tool.")));
            this.addObject(new Fly(new ModuleInfo(LegacyCategory.legacyCategory_2, "NoFall", "Take no fall damage.")));
            this.addObject(new FastUse(new ModuleInfo(LegacyCategory.legacyCategory_2, "FastUse", "Consume items faster.")));
            this.addObject(new ChestStealer(new ModuleInfo(LegacyCategory.legacyCategory_2, "ChestStealer", "Steal items from chests.")));
            this.addObject(new FastPlace(new ModuleInfo(LegacyCategory.legacyCategory_2, "FastPlace", "Reduces the time between right clicks.")));
            this.addObject(new InventoryWalk(new ModuleInfo(LegacyCategory.legacyCategory_2, "Inventory", "Walk in inventory + carry extra items.")));
            this.addObject(new NoRotate(new ModuleInfo(LegacyCategory.legacyCategory_2, "NoRotate", "Prevents the server from forcing head rotations.")));
            this.addObject(new Respawn(new ModuleInfo(LegacyCategory.legacyCategory_2, "Respawn", "Respawns you after you've died.")));
            this.addObject(new InventoryCleaner(new ModuleInfo(LegacyCategory.legacyCategory_2, "InventoryCleaner", "Cleans your inventory for you.")));
            this.addObject(new SurvivalNuker(new ModuleInfo(LegacyCategory.legacyCategory_2, "SurvivalNuker", "Mines for you automatically in a specified radius.")));
            this.addObject(new ClickTP(new ModuleInfo(LegacyCategory.legacyCategory_2, "ClickTP", "Teleports to your clicked position.")));
            this.addObject(new AntiObby(new ModuleInfo(LegacyCategory.legacyCategory_2, "AntiObby", "Breaks the block under you when your head is in a block.")));
            this.addObject(new StreamerMode(new ModuleInfo(LegacyCategory.legacyCategory_2, "StreamerMode", "Hides certain identifiable information.")));
            this.addObject(new NoHitDelay(new ModuleInfo(LegacyCategory.legacyCategory_2, "NoHitDelay", "Remove 1.8 left click delay.")));
            this.addObject(new NoJumpDelay(new ModuleInfo(LegacyCategory.legacyCategory_2, "NoJumpDelay", "Remove Jump Delay.")));
            this.addObject(new BedFucker(new ModuleInfo(LegacyCategory.legacyCategory_2, "BedFucker", "Breaks beds around you.")));
            this.addObject(new Eagle(new ModuleInfo(LegacyCategory.legacyCategory_2, "Eagle", "Fast Bridge.")));
            this.addObject(new ViaVersionFix(new ModuleInfo(LegacyCategory.legacyCategory_2, "ViaVersionFix", "Fixes for ViaMCP")));
            this.addObject(new SimpleKillAura(new ModuleInfo(LegacyCategory.legacyCategory_2, "AntiFireBall", "Attack nearby fireball.")));
            this.addObject(new TargetStrafe(new ModuleInfo(LegacyCategory.legacyCategory_3, "TargetStrafe", "Strafe around a target, can break enemy killaura.")));
            this.addObject(new Step(new ModuleInfo(LegacyCategory.legacyCategory_3, "Step", "Increases your step height.")));
            this.addObject(new Speed(new ModuleInfo(LegacyCategory.legacyCategory_3, "Speed", "Move faster.")));
            this.addObject(new Scaffold(new ModuleInfo(LegacyCategory.legacyCategory_3, "Scaffold", "Automatically places blocks under for you.")));
            this.addObject(new LongJump(new ModuleInfo(LegacyCategory.legacyCategory_3, "LongJump", "Move around with a long jump. Enable 'Autism' for fast fly.")));
            this.addObject(new Jesus(new ModuleInfo(LegacyCategory.legacyCategory_3, "Jesus", "Walk on water.")));
            this.addObject(new exhibition.module.impl.movement.Fly(new ModuleInfo(LegacyCategory.legacyCategory_3, "Fly", "Allows you to fly.")));
            this.addObject(new Sprint(new ModuleInfo(LegacyCategory.legacyCategory_3, "Sprint", "Automatically sprints for you.")));
            this.addObject(new Stasis(new ModuleInfo(LegacyCategory.legacyCategory_3, "Stasis", "me when in air.")));
            this.addObject(new NoSlowDown(new ModuleInfo(LegacyCategory.legacyCategory_3, "NoSlowDown", "Movement isn't reduced when using an item.")));
            this.addObject(new Phase(new ModuleInfo(LegacyCategory.legacyCategory_3, "Phase", "Clip through blocks.")));
            this.addObject(new AntiFall(new ModuleInfo(LegacyCategory.legacyCategory_3, "AntiFall", "For bots who fall off maps 24/7.")));
            this.addObject(new WaterHop(new ModuleInfo(LegacyCategory.legacyCategory_3, "WaterHop", "Jumps high when in the water.")));
            this.addObject(new Blink(new ModuleInfo(LegacyCategory.legacyCategory_3, "Blink", "Chokes packets while you move.")));
            this.addObject(new Strafe(new ModuleInfo(LegacyCategory.legacyCategory_3, "Strafe", "Fix your movement to bypass some prediction anticheat.")));
            this.addObject(new exhibition.module.impl.other.BedFucker(new ModuleInfo(LegacyCategory.legacyCategory_3, "AutoBack", "Automatically moves you back when at the start of bedwars game.")));
            this.addObject(new NoItems(new ModuleInfo(LegacyCategory.legacyCategory_4, "NoItems", "Removes dropped items from the game, reducing lag and memory usage.")));
            this.addObject(new Waypoints(new ModuleInfo(LegacyCategory.legacyCategory_4, "Waypoints", "Renders waypoints on screen.")));
            this.addObject(new Indicators(new ModuleInfo(LegacyCategory.legacyCategory_4, "Indicators", "Shows players outside of your view.")));
            this.addObject(new Brightness(new ModuleInfo(LegacyCategory.legacyCategory_4, "Brightness", "Applies night vision.")));
            this.addObject(new Lines(new ModuleInfo(LegacyCategory.legacyCategory_4, "Lines", "Draws lines at entities.")));
            this.addObject(new HealthDisplay(new ModuleInfo(LegacyCategory.legacyCategory_4, "Health", "Shows your health in the middle of the screen.")));
            this.addObject(new Freecam(new ModuleInfo(LegacyCategory.legacyCategory_4, "FreeCam", "Allows you to view around in noclip.")));
            this.addObject(new ChestESP(new ModuleInfo(LegacyCategory.legacyCategory_4, "ChestESP", "Draws a box around chests.")));
            this.addObject(new Xray(new ModuleInfo(LegacyCategory.legacyCategory_4, "Xray", "Allows you to see blocks through walls.")));
            this.addObject(new HUD(new ModuleInfo(LegacyCategory.legacyCategory_4, "HUD", "Heads up display.")));
            this.addObject(new Nametags(new ModuleInfo(LegacyCategory.legacyCategory_4, "NameTags", "Nametags that are rendered in the 2D space.")));
            this.addObject(new ArmorStatus(new ModuleInfo(LegacyCategory.legacyCategory_4, "ArmorHUD", "Shows you your armor stats.")));
            this.addObject(new Crosshair(new ModuleInfo(LegacyCategory.legacyCategory_4, "Crosshair", "Draws a custom crosshair.")));
            this.addObject(new ESP2D(new ModuleInfo(LegacyCategory.legacyCategory_4, "ESP", "Outlined box ESP that is rendered in the 2D space.")));
            this.addObject(new Radar(new ModuleInfo(LegacyCategory.legacyCategory_4, "Radar", "Shows you all the players around you.")));
            this.addObject(new Chams(new ModuleInfo(LegacyCategory.legacyCategory_4, "Chams", "Renders player models through walls.")));
            this.addObject(new PlayerModel(new ModuleInfo(LegacyCategory.legacyCategory_4, "PlayerModel", "Custom player model, pose, and scale.")));
            this.addObject(new TabGUI(new ModuleInfo(LegacyCategory.legacyCategory_4, "TabGUI", "TabGUI.")));
            this.addObject(new Weather(new ModuleInfo(LegacyCategory.legacyCategory_4, "Weather", "Set your time to a constant time.")));
            this.addObject(new SpookySkeltal(new ModuleInfo(LegacyCategory.legacyCategory_4, "Skeletal", "Skeleton ESP.")));
            this.addObject(new DisabledModule(new ModuleInfo(LegacyCategory.legacyCategory_4, "ViewClip", "Removes camera view collision.")));
            this.addObject(new TargetESP(new ModuleInfo(LegacyCategory.legacyCategory_4, "TargetESP", "Highlights important/priority targets. Automatically marks PIT bounties.")));
            this.addObject(new EmptyModule(new ModuleInfo(LegacyCategory.legacyCategory_4, "NoHurt", "Removes hurtcam shake effect.")));
            this.addObject(new NoTitles(new ModuleInfo(LegacyCategory.legacyCategory_4, "NoTitles", "Disables titles from showing. (The text on the center of your screen)")));
            this.addObject(new MoreParticles(new ModuleInfo(LegacyCategory.legacyCategory_4, "MoreParticles", "Multiplies the amount of attack particles you see.")));
            this.addObject(new BetterHotbar(new ModuleInfo(LegacyCategory.legacyCategory_4, "BetterHotbar", "Shows your armor/inventory right over your hotbar.")));
            this.addObject(new TargetHUD(new ModuleInfo(LegacyCategory.legacyCategory_4, "TargetHUD", "Shows information about the target on the HUD.")));
            this.addObject(new EnchantEffect(new ModuleInfo(LegacyCategory.legacyCategory_4, "EnchantEffect", "Shows your enchantment effect.")));
            this.addObject(new RenderTest(new ModuleInfo(LegacyCategory.legacyCategory_4, "RenderTest", "Renders test effects.")));
            this.addObject(new AutoPlay(new ModuleInfo(LegacyCategory.legacyCategory_5, "AutoPlay", "Automatically clicks on \"Click Here to play again\" messages for you.")));
            this.addObject(new KillSults(new ModuleInfo(LegacyCategory.legacyCategory_5, "KillSult", "Insult people when you kill them!")));
            this.addObject(new Animations(new ModuleInfo(LegacyCategory.legacyCategory_5, "Animations", "Swank your swong with swing")));
            this.addObject(new AutoGG(new ModuleInfo(LegacyCategory.legacyCategory_5, "AutoGG", "Automatically sends a message when winning a game.")));
            this.addObject(new Timer(new ModuleInfo(LegacyCategory.legacyCategory_5, "GameSpeed", "Modifies game speed. Can be used to 'bow fly'.")));
            this.addObject(new PingSpoof(new ModuleInfo(LegacyCategory.legacyCategory_5, "PingSpoof", "Chokes KeepAlive packets to fake high ping.")));
            this.addObject(new AntiAim(new ModuleInfo(LegacyCategory.legacyCategory_5, "AntiAim", "Derp but with CS:GO influences.")));
            this.addObject(new ChatCommands(new ModuleInfo(LegacyCategory.legacyCategory_5, "Commands", "Commands, but for chat.")));
            this.addObject(new AutoSay(new ModuleInfo(LegacyCategory.legacyCategory_5, "AutoSay", "Automatically sends a custom message.")));
            this.addObject(new MCF(new ModuleInfo(LegacyCategory.legacyCategory_5, "MCF", "Adds/Removes friends when you Middle Click hovering over them.")));
            this.addObject(new AntiDesync(new ModuleInfo(LegacyCategory.legacyCategory_5, "AntiDesync", "Prevents block desynchronization when breaking/placing.")));
            this.addObject(new HackerDetect(new ModuleInfo(LegacyCategory.legacyCategory_5, "HackerDetect", "Automatically notifies you about possible hackers.")));
            this.addObject(new Spotify(new ModuleInfo(LegacyCategory.legacyCategory_5, "MediaPlayer", "Shows currently playing media from Spotify API or Windows SMTC.")));
            this.addObject(new PlayPause(new ModuleInfo(LegacyCategory.legacyCategory_5, "Play/Pause", "Bind this to toggle Spotify playback.")));
            this.addObject(new LightningLog(new ModuleInfo(LegacyCategory.legacyCategory_5, "LightningLog", "Prints out the coordinates of lightning.")));
            this.addObject(new ThirdPerson(new ModuleInfo(LegacyCategory.legacyCategory_5, "FreeLook", "Switches to third person while enabled.")));
            this.addObject(new SilentView(new ModuleInfo(LegacyCategory.legacyCategory_5, "SilentView", "Shows your silent view angles in third person.")));
            this.addObject(new AutoMath(new ModuleInfo(LegacyCategory.legacyCategory_5, "AutoMath", "Automatically solves §d§lQUICK MATHS§f in the pit.")));
            this.addObject(new ChatFilter(new ModuleInfo(LegacyCategory.legacyCategory_5, "ChatFilter", "Filters the chat in The Pit.")));
            this.addObject(new NetInfo(new ModuleInfo(LegacyCategory.legacyCategory_5, "NetInfo", "Shows network information.")));
            this.addObject(new AutoOOF(new ModuleInfo(LegacyCategory.legacyCategory_5, "AutoOOF", "Automatically runs /oof and disables Aura/KB when someone is staff banned.")));
            this.addObject(new NickDetector(new ModuleInfo(LegacyCategory.legacyCategory_5, "NickDetector", "Automatically checks if players are in /nick")));
            this.addObject(new BanStatsAlert(new ModuleInfo(LegacyCategory.legacyCategory_5, "BanStats", "Shows hypixel ban stats for the last few seconds.")));
            this.addObject(new PitNotifications(new ModuleInfo(LegacyCategory.legacyCategory_5, "PitNotifications", "ToggleNotifications for events in the pit.")));
            this.addObject(new MCV(new ModuleInfo(LegacyCategory.legacyCategory_5, "MCV", "View others inventories with a middle click.")));
            this.addObject(new MysticSwap(new ModuleInfo(LegacyCategory.legacyCategory_5, "MysticSwap", "Automatically swaps to certain gear against other players.")));
            this.addObject(new ToggleSounds(new ModuleInfo(LegacyCategory.legacyCategory_5, "ToggleNotifications", "Things when toggle on/off modules.")));
            this.addObject(new ServerPacketFilter(new ModuleInfo(LegacyCategory.legacyCategory_5, "PacketDebugger", "ingore some message when packet debugging.")));
            this.addObject(new MiddleClick(new ModuleInfo(LegacyCategory.legacyCategory_5, "MCEP", "Automatically sends a custom packet.")));
            this.addObject(new AutoAccept(new ModuleInfo(LegacyCategory.legacyCategory_5, "AutoPolicies", "Automatically accpet Hypixel new policies.")));
            this.addObject(new Performance(new ModuleInfo(LegacyCategory.legacyCategory_5, "Performance", "FPS and rendering optimizations (chunk/entity/particle limits, fast load).")));
            this.addObject(new OldAnimations(new ModuleInfo(LegacyCategory.legacyCategory_5, "OldAnimations", "1.7-style animations (smooth sneaking, swing while using).")));
            this.addObject(new Aimbot(new ModuleInfo(LegacyCategory.legacyCategory_6, "Aimbot", "Cops n Crims aimbot.")));
            this.addObject(new ZombieAim(new ModuleInfo(LegacyCategory.legacyCategory_6, "ZombieAim", "Aimbot for Hypixel Zombies.")));
         } catch (Exception var2) {
            var2.printStackTrace();
         }

         this.initialized = true;
         loadModules();
         if (!((ChatCommands)this.getObjectForClass(ChatCommands.class)).isEnabled()) {
            ((ChatCommands)this.getObjectForClass(ChatCommands.class)).toggle();
         }

      }
   }

   public static void saveModules() {
      if (Client.getModuleManager().isInitialized()) {
         ArrayList var1 = new ArrayList();
         ArrayList var2 = new ArrayList();

         for(Module var6 : (Module[])Client.getModuleManager().getObjArray()) {
            String var7 = var6.getMain();
            String var8 = Boolean.toString(var6.isEnabled());
            String var9 = Boolean.toString(var6.isHidden());
            String var10 = Boolean.toString(var6.isHoldMode());
            var1.add(String.format("%s:%s:%s:%s", var7, var8, var9, var10));
            int var11 = var6.moduleInfo.getKeyCode();
            var2.add(String.format("%s:%s", var7, var11));
         }

         FileUtils.processFile(file, var1, true);
         FileUtils.processFile(file_2, var2, true);
      }
   }

   public static void saveSettings() {
      ArrayList var1 = new ArrayList();

      for(Module var5 : (Module[])Client.getModuleManager().getObjArray()) {
         for(Setting var7 : client.util.DecompilerRuntime.<Setting>asIterable(var5.getSettingMap().values())) {
            if (var7.getValue() instanceof ModeSetting) {
               String var8 = var5.getMain();
               String var9 = var7.getText();
               String var10 = ((ModeSetting)var7.getValue()).getText_2();
               var1.add(String.format("%s:%s:%s", var8, var9, var10));
            } else if (var7.getValue() instanceof SettingGroup) {
               String var27 = var5.getMain();
               String var31 = var7.getText();
               ArrayList var35 = new ArrayList();
               ((SettingGroup)var7.getValue()).getSettings().forEach((java.lang.Object p0) -> ModuleManager.lambda$saveSettings$0((java.util.List)null, ((client.util.Setting) p0)));
               String var11 = var35.toString();
               var1.add(String.format("%s:%s:%s", var27, var31, var11));
            } else if (var7.getValue() instanceof BlockList) {
               String var28 = var5.getMain();
               String var32 = var7.getText();
               BlockList var36 = (BlockList)var7.getValue();
               String var39 = var36.toString().replaceAll("\\s+", "");
               var1.add(String.format("%s:%s:%s", var28, var32, var39));
            } else if (var7.getValue() instanceof ItemList) {
               String var29 = var5.getMain();
               String var33 = var7.getText();
               ItemList var37 = (ItemList)var7.getValue();
               String var40 = var37.toString().replaceAll("\\s+", "");
               var1.add(String.format("%s:%s:%s", var29, var33, var40));
            } else {
               String var30 = var5.getMain();
               String var34 = var7.getText();
               String var38 = var7.getValue().toString();
               var1.add(String.format("%s:%s:%s", var30, var34, var38));
            }
         }
      }

      for(Setting var13 : client.util.DecompilerRuntime.<Setting>asIterable(ClickGuiSettings.settings)) {
         if (var13.getValue() instanceof ModeSetting) {
            String var14 = var13.getText();
            String var19 = ((ModeSetting)var13.getValue()).getText_2();
            var1.add(String.format("%s:%s:%s", "GlobalValue", var14, var19));
         } else if (var13.getValue() instanceof SettingGroup) {
            String var15 = var13.getText();
            ArrayList var20 = new ArrayList();
            ((SettingGroup)var13.getValue()).getSettings().forEach((java.lang.Object p0) -> ModuleManager.lambda$saveSettings$1((java.util.List)null, ((client.util.Setting) p0)));
            String var24 = var20.toString();
            var1.add(String.format("%s:%s:%s", "GlobalValue", var15, var24));
         } else if (var13.getValue() instanceof BlockList) {
            String var16 = var13.getText();
            BlockList var21 = (BlockList)var13.getValue();
            String var25 = var21.toString().replaceAll("\\s+", "");
            var1.add(String.format("%s:%s:%s", "GlobalValue", var16, var25));
         } else if (var13.getValue() instanceof ItemList) {
            String var17 = var13.getText();
            ItemList var22 = (ItemList)var13.getValue();
            String var26 = var22.toString().replaceAll("\\s+", "");
            var1.add(String.format("%s:%s:%s", "GlobalValue", var17, var26));
         } else {
            String var18 = var13.getText();
            String var23 = var13.getValue().toString();
            var1.add(String.format("%s:%s:%s", "GlobalValue", var18, var23));
         }
      }

      FileUtils.processFile(file_3, var1, true);
   }

   public static void loadModules() {
      try {
         boolean var1 = false;
         boolean var2 = false;

         for(String var5 : client.util.DecompilerRuntime.<String>asIterable(FileUtils.getListForFile(file))) {
            try {
               String[] var6 = var5.split(":");
               if (var6.length >= 3) {
                  String var22 = var6[0];

                  for(Module var30 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var30.getMain().equalsIgnoreCase(var22)) {
                        String var32 = var6[1];
                        boolean var13 = Boolean.parseBoolean(var32);
                        if (var13 && !var30.isEnabled()) {
                           var30.setEnabled(true);
                           EventBus.processEventListener(var30);

                           try {
                              var30.onEnable();
                           } catch (Exception var16) {
                              PrintStream var35 = System.out;
                              String var36 = var30.getMain();
                              var35.println(var36 + " caused an Exception onEnable.");
                              var16.printStackTrace();
                              var30.setEnabled(false);
                              EventBus.processEventListener_2(var30);
                           }
                        }

                        var30.setHidden(Boolean.parseBoolean(var6[2]));
                        if (var6.length > 3) {
                           var30.setHoldMode(Boolean.parseBoolean(var6[3]));
                        }
                     }

                     var2 = true;
                  }

                  var1 = true;
               } else {
                  String var7 = var6[0];

                  for(Module var11 : (Module[])Client.getModuleManager().getObjArray()) {
                     if (var11.getMain().equalsIgnoreCase(var7)) {
                        boolean var12 = Boolean.parseBoolean(var6[1]);
                        var11.processKeybind(new Keybind(var11, Integer.parseInt(var6[2])));
                        if (var12 && !var11.isEnabled()) {
                           var11.setEnabled(true);
                           EventBus.processEventListener(var11);

                           try {
                              var11.onEnable();
                           } catch (Exception var15) {
                              PrintStream var10000 = System.out;
                              String var10001 = var11.getMain();
                              var10000.println(var10001 + " caused an Exception onEnable.");
                              var15.printStackTrace();
                              var11.setEnabled(false);
                              EventBus.processEventListener_2(var11);
                           }
                        }

                        var11.setHidden(Boolean.parseBoolean(var6[3]));
                        var2 = true;
                     }
                  }
               }
            } catch (Exception var17) {
               System.out.println(var5);
               var17.printStackTrace();
            }
         }

         if (!var1 && var2) {
            NotificationManager.getInstance().postNotification("Updated Mods.txt", "Your Mods.txt has been updated successfully!", 5000L, NotificationType.notificationType_3);
            NotificationManager.getInstance().postNotification("Updated Binds.txt", "Binds.txt has been created successfully!", 5000L, NotificationType.notificationType_3);
            saveModules();
         } else {
            for(String var21 : client.util.DecompilerRuntime.<String>asIterable(FileUtils.getListForFile(file_2))) {
               String[] var23 = var21.split(":");
               String var25 = var23[0];

               for(Module var33 : (Module[])Client.getModuleManager().getObjArray()) {
                  if (var33.getMain().equalsIgnoreCase(var25)) {
                     int var34 = Integer.parseInt(var23[1]);
                     var33.processKeybind(new Keybind(var33, var34));
                  }
               }
            }
         }
      } catch (Exception var18) {
         var18.printStackTrace();
      }

   }

   public static void loadSettings() {
      String var1 = "";

      try {
         for(String var4 : client.util.DecompilerRuntime.<String>asIterable(FileUtils.getListForFile(file_3))) {
            try {
               String[] var5 = var4.split(":");
               if (var5[0].equalsIgnoreCase("GlobalValue")) {
                  for(Setting var7 : client.util.DecompilerRuntime.<Setting>asIterable(ClickGuiSettings.settings)) {
                     if (var5.length >= 3 && var7.getText().equalsIgnoreCase(var5[1])) {
                        String var8 = var5[2];
                        if (var7.getValue() instanceof Number) {
                           if (!var8.equalsIgnoreCase("true") && !var8.equalsIgnoreCase("false")) {
                              Object var23 = ValueParser.parseValue(var8, var7.getValue());
                              if (var23 != null) {
                                 var7.setValue(var23);
                              }
                           }
                        } else if (!var7.getValue().getClass().equals(String.class)) {
                           if (var7.getValue().getClass().equals(Boolean.class)) {
                              var7.setValue(Boolean.parseBoolean(var8));
                           } else if (var7.getValue().getClass().equals(ModeSetting.class)) {
                              ((ModeSetting)var7.getValue()).setValue(var8);
                           } else if (var7.getValue().getClass().equals(SettingGroup.class)) {
                              SettingGroup var20 = (SettingGroup)var7.getValue();
                              List var26 = Arrays.asList(var8.replace("[", "").replace("]", "").split("\\s*,\\s*"));
                              var26.forEach((java.lang.Object p0) -> ModuleManager.lambda$loadSettings$3((client.management.SettingGroup)null, ((java.lang.String) p0)));
                           } else if (var7.getValue().getClass().equals(BlockList.class)) {
                              BlockList var21 = (BlockList)var7.getValue();
                              int[] var27 = Stream.of(var8.replace("[", "").replace("]", "").split("\\s*,\\s*")).mapToInt(Integer::parseInt).toArray();
                              var21.setFromIds(var27);
                           } else if (var7.getValue().getClass().equals(ItemList.class)) {
                              ItemList var22 = (ItemList)var7.getValue();
                              String var28 = var8.replace("[", "").replace("]", "").trim();
                              if (var28.isEmpty()) {
                                 var22.setItemsFromIds(new int[0]);
                              } else {
                                 int[] var11 = Stream.of(var28.split("\\s*,\\s*")).mapToInt(Integer::parseInt).toArray();
                                 var22.setItemsFromIds(var11);
                              }
                           }
                        } else {
                           StringBuilder var9 = new StringBuilder(var8);
                           if (var5.length > 3) {
                              for(int var10 = 3; var10 < var5.length; ++var10) {
                                 var9.append(":");
                                 var9.append(var5[var10]);
                              }
                           }

                           String var25 = var9.toString();
                           if (!var7.getText().equalsIgnoreCase("URL")) {
                              var25 = var25.replaceAll("_", " ");
                           }

                           var7.setValue(var25);
                        }
                     }
                  }
               }

               for(Module var24 : (Module[])Client.getModuleManager().getObjArray()) {
                  if (var24.getMain().equalsIgnoreCase(var5[0]) && var5.length >= 3) {
                     Setting var29 = Module.computeSetting(var24.getSettingMap(), var5[1]);
                     String var30 = var5[2];
                     if (var29 != null) {
                        if (var29.getValue() instanceof Number) {
                           if (!var30.equalsIgnoreCase("true") && !var30.equalsIgnoreCase("false")) {
                              Object var34 = ValueParser.parseValue(var30, var29.getValue());
                              if (var34 != null) {
                                 var29.setValue(var34);
                              }
                           }
                        } else if (!var29.getValue().getClass().equals(String.class)) {
                           if (var29.getValue().getClass().equals(Boolean.class)) {
                              var29.setValue(Boolean.parseBoolean(var30));
                           } else if (var29.getValue().getClass().equals(ModeSetting.class)) {
                              ((ModeSetting)var29.getValue()).setValue(var30);
                           } else if (var29.getValue().getClass().equals(SettingGroup.class)) {
                              SettingGroup var31 = (SettingGroup)var29.getValue();
                              List var36 = Arrays.asList(var30.replace("[", "").replace("]", "").split("\\s*,\\s*"));
                              var36.forEach((java.lang.Object p0) -> ModuleManager.lambda$loadSettings$5((client.management.SettingGroup)null, ((java.lang.String) p0)));
                           } else if (var29.getValue().getClass().equals(BlockList.class)) {
                              BlockList var32 = (BlockList)var29.getValue();
                              int[] var37 = Stream.of(var30.replace("[", "").replace("]", "").split("\\s*,\\s*")).mapToInt(Integer::parseInt).toArray();
                              var32.setFromIds(var37);
                           } else if (var29.getValue().getClass().equals(ItemList.class)) {
                              ItemList var33 = (ItemList)var29.getValue();
                              String var38 = var30.replace("[", "").replace("]", "").trim();
                              if (var38.isEmpty()) {
                                 var33.setItemsFromIds(new int[0]);
                              } else {
                                 int[] var14 = Stream.of(var38.split("\\s*,\\s*")).mapToInt(Integer::parseInt).toArray();
                                 var33.setItemsFromIds(var14);
                              }
                           }
                        } else {
                           StringBuilder var12 = new StringBuilder(var30);
                           if (var5.length > 3) {
                              for(int var13 = 3; var13 < var5.length; ++var13) {
                                 var12.append(":");
                                 var12.append(var5[var13]);
                              }
                           }

                           String var35 = var12.toString();
                           if (!var29.getText().equalsIgnoreCase("URL")) {
                              var35 = var35.replaceAll("_", " ");
                           }

                           var29.setValue(var35);
                        }
                     }
                  }
               }
            } catch (Exception var15) {
               System.out.println(var4);
               var15.printStackTrace();
            }
         }
      } catch (Exception var16) {
         System.out.println(var1);
         var16.printStackTrace();
      }

   }

   public void processFile() {
      String var2 = Client.getFile_3().getAbsolutePath();
      String var3 = var2 + (var2.endsWith(File.separator) ? FileCategory.ModuleJars.getText() : File.separator + FileCategory.ModuleJars.getText());
      File var4 = new File(var3);
      if (!var4.exists()) {
         var4.mkdirs();
      }

      for(File var8 : var4.listFiles()) {
         if (var8.getAbsolutePath().endsWith(".jar")) {
            try {
               this.processFile(var8);
               Logger var10000 = LogManager.getLogger();
               String var10001 = var8.getAbsoluteFile().getName();
               var10000.info(var10001 + " has been successfully loaded!");
            } catch (IOException var10) {
               System.out.println("IOException thrown! -- Error loading Plugin.");
               var10.printStackTrace();
            }
         }
      }

   }

   public void processFile(File var1) throws IOException {
      JarInputStream var3 = new JarInputStream(new FileInputStream(var1));
      URLClassLoader var4 = URLClassLoader.newInstance(new URL[]{var1.toURI().toURL()});

      for(JarEntry var5 = var3.getNextJarEntry(); var5 != null; var5 = var3.getNextJarEntry()) {
         if (!var5.isDirectory() && var5.getName().endsWith(".class")) {
            String var6 = var5.getName().replace('/', '.').substring(0, var5.getName().length() - ".class".length());
            if (!var6.contains("$")) {
               try {
                  Class var7 = var4.loadClass(ReflectionNameResolver.resolveClassName(var6));
                  if (Module.class.isAssignableFrom(var7)) {
                     this.addObject((Module)var7.newInstance());
                  }
               } catch (ReflectiveOperationException var8) {
                  var8.printStackTrace();
               }
            }
         }
      }

      var3.close();
      var4.close();
   }

   public boolean isInitialized() {
      return this.initialized;
   }

   public boolean isClass(Class var1) {
      Module var2 = (Module)this.getObjectForClass(var1);
      return var2 != null && var2.isEnabled();
   }

   public Module computeModule(String var1) {
      for(Module var6 : (Module[])this.getObjArray()) {
         if (var6.getMain().toLowerCase().equals(var1.toLowerCase())) {
            return var6;
         }
      }

      return null;
   }

   public static void lambda$loadSettings$5(SettingGroup var0, String var1) {
      var0.getSettings().forEach((java.lang.Object p0) -> ModuleManager.lambda$loadSettings$4((java.lang.String)null, ((client.util.Setting) p0)));
   }

   public static void lambda$loadSettings$4(String var0, Setting var1) {
      String[] var2 = var0.split("=");
      if (var2[0].equalsIgnoreCase(var1.getText())) {
         String var3 = var2[1];
         var1.setValue(Boolean.valueOf(var3));
      }

   }

   public static void lambda$loadSettings$3(SettingGroup var0, String var1) {
      var0.getSettings().forEach((java.lang.Object p0) -> ModuleManager.lambda$loadSettings$2((java.lang.String)null, ((client.util.Setting) p0)));
   }

   public static void lambda$loadSettings$2(String var0, Setting var1) {
      String[] var2 = var0.split("=");
      if (var2[0].equalsIgnoreCase(var1.getText())) {
         String var3 = var2[1];
         var1.setValue(Boolean.valueOf(var3));
      }

   }

   public static void lambda$saveSettings$1(List var0, Setting var1) {
      String var10001 = var1.getText();
      var0.add(var10001 + "=" + String.valueOf(var1.getValue()));
   }

   public static void lambda$saveSettings$0(List var0, Setting var1) {
      String var10001 = var1.getText();
      var0.add(var10001 + "=" + String.valueOf(var1.getValue()));
   }
}
