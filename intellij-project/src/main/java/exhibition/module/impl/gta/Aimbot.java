package exhibition.module.impl.gta;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.MotionUpdateEvent;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.Render3DEvent;
import client.event.RenderGuiEvent;
import client.management.FriendManager;
import client.management.SettingGroup;
import client.management.TargetManager;
import client.management.notifications.NotificationEntry;
import client.misc.AimDeltaBuffer;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.RenderUtil;
import client.util.RotationUtil;
import client.util.Setting;
import client.util.WeaponProfile;
import exhibition.Client;
import exhibition.management.font.TTFFontRenderer;
import exhibition.module.impl.combat.AntiBot;
import exhibition.util.HypixelUtil;
import exhibition.util.TeamUtils;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class Aimbot extends Module {
   public final List weaponProfiles;
   public final HashMap hashMap = new HashMap();
   public int recoilShots;
   public int ticksSinceShot;
   public float recoilPitch;
   public int scanCounter = 0;
   public Vec3 vec3;
   public static EntityPlayer entityPlayer;
   public Vec3 vec3_2 = null;
   public static final int MIN_FIRE_DELAY_TICKS = 6;
   public final Set hitPlayers = new HashSet();
   public final List hitNotifications = new ArrayList();
   public static final int MIN_RECOIL_RESET_TICKS = 6;
   public float reloadProgress = 0.0F;
   public long lastHudTime = System.currentTimeMillis();
   public final Setting silent = new Setting("SILENT", true, "Aims silently for you.");
   public final Setting antiRecoil = new Setting("ANTI-RECOIL", true, "Reduces weapon recoil.");
   public final Setting autoFire = new Setting("AUTO-FIRE", true, "Automatically fires for you.");
   public final Setting showPrediction = new Setting("SHOW-PREDICTION", true, "Shows you target prediction.");
   public final Setting hud = new Setting("HUD", true, "Shows your health, ammo, and skill cool-down.");
   public final Setting autoReload = new Setting("AUTO-RELOAD", true, "Automatically reloads when magazine is empty.");
   public final Setting noSpread = new Setting("NO-SPREAD", false, "Removes weapon spread.");
   public final Setting autoWall = new Setting("AUTO-WALL", false, "Automatically detects if you can penetrate walls.");
   public final Setting showWalls = new Setting("SHOW-WALLS", false, "Makes penetrable blocks slightly transparent.");
   public final Setting penetrate = new Setting("PENETRATE", 3, "The amount of walls you will penetrate.", 1.0, 1.0, 10.0);
   public final Setting predScale = new Setting("PRED SCALE", 1, "Amount of prediction to be applied", 0.05, 0.0, 2.0);
   public final Setting predTicks = new Setting("PRED TICKS", 2, "Ticks to predict (50 ms latency per tick)", 1.0, 0.0, 10.0);
   public final Setting pitchAdjust = new Setting("PITCH-ADJUST", 0, "Slightly adds/subtracts from aimbot pitch.", 0.01, -1.0, 1.0);
   public final Setting recoilScale = new Setting("RECOIL-SCALE", 1, "Pitch recoil scale.", 0.01, 0.0, 2.0);
   public final Setting delay = new Setting("DELAY", 0, "Tick delay before firing again. 0 = Auto weapon fire rate delay", 1.0, 0.0, 20.0);
   public final Setting buffer = new Setting("BUFFER", 3, "Prediction buffer size.", 1.0, 1.0, 10.0);
   public final Setting fov = new Setting("FOV", 90, "FOV check for the Aimbot.", 5.0, 1.0, 180.0);
   public final Setting pointScale = new Setting("POINT-SCALE", 1.0, "The scale of the multipoint hitbox.", 0.01, 0.0, 1.0);
   public final ModeSetting modeSetting = new ModeSetting("Multipoint", "Low", new String[]{"High", "Medium", "Low", "None"});
   public final ModeSetting modeSetting_2 = new ModeSetting(
      "Hitbox", "Hitscan Head", new String[]{"Hitscan", "Hitscan Head", "Head", "Neck", "Chest", "Pelvis", "Leg", "Feet"}
   );
   public final Setting head = new Setting("HEAD", true);
   public final Setting neck = new Setting("NECK", true);
   public final Setting chest = new Setting("CHEST", true);
   public final Setting pelvis = new Setting("PELVIS", false);
   public final Setting leg = new Setting("LEG", false);
   public final Setting foot = new Setting("FOOT", false);
   public final HashMap hashMap_2 = new HashMap();
   public static final int HUD_TEXT_COLOR = ColorUtil.toArgb(255, 255, 255, 230);
   public static final int HUD_SHADOW_COLOR = ColorUtil.grayscale(0, 200);
   public int notificationTimer = 0;
   public boolean showWallsApplied;
   public final double[] valArray = new double[]{0.0, 0.0, 0.0};

   public int getPlayerColor(EntityPlayer var1, int var2) {
      try {
         ScorePlayerTeam var3 = mc.theWorld.getScoreboard().getPlayersTeam(var1.getName());
         if (var3 != null) {
            String var4 = var3.getColorPrefix();
            int var5 = this.parseColorCode(var4, var2);
            if (var5 != -1) {
               return var5;
            }

            String var6 = var3.getChatFormat().toString();
            var5 = this.parseColorCode(var6, var2);
            if (var5 != -1) {
               return var5;
            }
         }
      } catch (Exception var8) {
      }

      try {
         String var9 = var1.getDisplayName().getFormattedText();
         int var10 = this.parseColorCode(var9, var2);
         if (var10 != -1) {
            return var10;
         }
      } catch (Exception var7) {
      }

      return ColorUtil.toArgb(255, 255, 255, var2);
   }

   public int parseColorCode(String var1, int var2) {
      if (var1 == null) {
         return -1;
      }

      for (int var4 = 0; var4 < var1.length() - 1; var4++) {
         if (var1.charAt(var4) == 167) {
            int var5 = this.getColorForCode(var1.charAt(var4 + 1), var2);
            if (var5 != -1) {
               return var5;
            }
         }
      }

      return -1;
   }

   public int getColorForCode(char var1, int var2) {
      switch (var1) {
         case '2':
            return ColorUtil.toArgb(40, 180, 60, var2);
         case '3':
            return ColorUtil.toArgb(40, 180, 200, var2);
         case '4':
            return ColorUtil.toArgb(200, 40, 40, var2);
         case '5':
            return ColorUtil.toArgb(180, 50, 180, var2);
         case '6':
            return ColorUtil.toArgb(255, 170, 40, var2);
         case '7':
            return ColorUtil.toArgb(170, 170, 170, var2);
         case '8':
         case ':':
         case ';':
         case '<':
         case '=':
         case '>':
         case '?':
         case '@':
         case 'A':
         case 'B':
         case 'C':
         case 'D':
         case 'E':
         case 'F':
         case 'G':
         case 'H':
         case 'I':
         case 'J':
         case 'K':
         case 'L':
         case 'M':
         case 'N':
         case 'O':
         case 'P':
         case 'Q':
         case 'R':
         case 'S':
         case 'T':
         case 'U':
         case 'V':
         case 'W':
         case 'X':
         case 'Y':
         case 'Z':
         case '[':
         case '\\':
         case ']':
         case '^':
         case '_':
         case '`':
         default:
            return -1;
         case '9':
            return ColorUtil.toArgb(80, 160, 255, var2);
         case 'a':
            return ColorUtil.toArgb(80, 255, 120, var2);
         case 'b':
            return ColorUtil.toArgb(80, 220, 255, var2);
         case 'c':
            return ColorUtil.toArgb(255, 70, 70, var2);
         case 'd':
            return ColorUtil.toArgb(255, 100, 255, var2);
         case 'e':
            return ColorUtil.toArgb(255, 230, 60, var2);
         case 'f':
            return ColorUtil.toArgb(255, 255, 255, var2);
      }
   }

   public Aimbot(ModuleInfo var1) {
      super(var1);
      this.isSetting(this.antiRecoil);
      this.isSetting(this.autoFire);
      this.isSetting(this.autoReload);
      this.isSetting(this.silent);
      this.isSetting(this.showPrediction);
      this.isSetting(this.hud);
      this.isSetting(this.noSpread);
      this.isSetting(this.autoWall);
      this.isSetting(this.showWalls);
      this.isSetting(this.penetrate);
      this.isSetting(new Setting("MULTIPOINT", this.modeSetting, "How intense Multipoint should scan the hitbox."));
      this.isSetting(new Setting("HITBOX", this.modeSetting_2, "The hitbox that the aimbot should aim for."));
      this.isSetting(
         new Setting(
            "POINTS",
            new SettingGroup("Scan Points", new Setting[]{this.head, this.neck, this.chest, this.pelvis, this.leg, this.foot}),
            "Which hitboxes multipoint should scan."
         )
      );
      this.isSetting(this.pointScale);
      this.isSetting(this.predTicks);
      this.isSetting(this.predScale);
      this.isSetting(this.pitchAdjust);
      this.isSetting(this.recoilScale);
      this.isSetting(this.buffer);
      this.isSetting(this.delay);
      this.isSetting(this.fov);
      WeaponProfile var3 = new WeaponProfile(6, 4, 40, 0.4F, 4.2F, new Integer[]{256, 273});
      WeaponProfile var4 = new WeaponProfile(6, 6, 35, 0.7F, 4.5F, new Integer[]{292, 284});
      WeaponProfile var5 = new WeaponProfile(6, 9, 30, 1.2F, 6.0F, new Integer[]{291, 293});
      WeaponProfile var6 = new WeaponProfile(6, 7, 30, 1.1F, 5.0F, new Integer[]{286, 294});
      WeaponProfile var7 = new WeaponProfile(6, 7, 30, 1.0F, 4.5F, new Integer[]{258, 279});
      WeaponProfile var8 = new WeaponProfile(19, 19, 10, 0.0F, 0.0F, new Integer[]{261});
      WeaponProfile var9 = new WeaponProfile(12, 21, 10, 0.45F, 2.0F, new Integer[]{271, 275});
      WeaponProfile var10 = new WeaponProfile(25, 28, 8, 0.5F, 2.0F, new Integer[]{277, 290});
      WeaponProfile var11 = new WeaponProfile(6, 7, 13, 0.33F, 3.0F, new Integer[]{270, 257});
      WeaponProfile var12 = new WeaponProfile(6, 7, 10, 0.33F, 2.97F, new Integer[]{274, 269});
      WeaponProfile var13 = new WeaponProfile(8, 13, 7, 0.8F, 4.2F, new Integer[]{285, 278});
      this.weaponProfiles = Arrays.asList(var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13);
   }

   @Override
   public Category getCategory() {
      return Category.category_8;
   }

   public boolean isEntityLivingBase(EntityLivingBase var1) {
      int var2 = ((Number)this.fov.getValue()).intValue();
      return Math.round(Math.abs(RotationUtil.getYawDeltaTo(var1.posX, var1.posZ))) <= var2;
   }

   @Override
   public void onToggle() {
      this.hashMap.clear();
      entityPlayer = null;
      this.vec3_2 = null;
      this.notificationTimer = 0;
      this.hitNotifications.clear();
      this.reloadProgress = 0.0F;
      this.hitPlayers.clear();
      this.hashMap_2.clear();
   }

   public void addHitNotification(String var1, String var2, int var3) {
      while (this.hitNotifications.size() >= 6) {
         this.hitNotifications.remove(0);
      }

      this.hitNotifications.add(new NotificationEntry(var1, var2, var3));
   }

   public String getHitPartName(EntityPlayer var1, Vec3 var2) {
      if (var2 != null && var1 != null) {
         AxisAlignedBB var3 = var1.getEntityBoundingBox();
         double var4 = var3.minY + var1.getEyeHeight();
         double var6 = var4 - var2.u();
         if (var6 < 0.1) {
            return "head";
         } else if (var6 < 0.35) {
            return "neck";
         } else if (var6 < 0.7) {
            return "chest";
         } else if (var6 < 1.05) {
            return "pelvis";
         } else {
            return var6 < 1.4 ? "leg" : "foot";
         }
      } else {
         return "body";
      }
   }

   @EventSubscribe(x = {PlayerMotionEvent.class, PacketEvent.class, Render3DEvent.class, RenderGuiEvent.class, MotionUpdateEvent.class})
   @Override
   public void onEvent(Event var1) {
      if (var1 instanceof PlayerMotionEvent) {
         PlayerMotionEvent var3 = (PlayerMotionEvent)var1.getEvent();
         if ((Boolean)this.autoWall.getValue() && var3.isPre()) {
            if ((Boolean)this.showWalls.getValue() != this.showWallsApplied) {
               mc.renderGlobal.loadRenderers();
            }

            this.showWallsApplied = (Boolean)this.showWalls.getValue();
         }
      }

      if (mc.thePlayer != null && mc.theWorld != null && HypixelUtil.isOnHypixel()) {
         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var63 = (PlayerMotionEvent)var1.getEvent();
            if (var63.isPre() && (Boolean)this.noSpread.getValue() && entityPlayer != null && this.vec3_2 != null && !var63.isOnGround() && this.canFire()) {
               var63.computePlayerMotionEvent_3(true);
            }
         }

         if (var1 instanceof RenderGuiEvent) {
            ScaledResolution var64 = new ScaledResolution(mc);
            TTFFontRenderer var4 = Client.tTFFontRendererArray[0];
            if ((Boolean)this.hud.getValue()) {
               int var5 = Math.max(0, (int)(mc.thePlayer.getHealth() * 5.0F));
               if (this.isHoldingGun()) {
                  int var6 = this.getMagazineSize();
                  int var7 = mc.thePlayer.getCurrentEquippedItem().stackSize;
                  if (this.isReloading()) {
                     var7 = 0;
                  }

                  var4.drawStringWithOutline(
                     var7 + "/" + var6,
                     var64.getScaledWidth() / 2.0 - 15.0 - (int)var4.getStringWidth("30/30"),
                     var64.getScaledHeight_double() / 2.0 - 0.5,
                     HUD_TEXT_COLOR,
                     HUD_SHADOW_COLOR
                  );
               }

               var4.drawStringWithOutline(
                  var5 + "HP", var64.getScaledWidth() / 2.0 + 15.0, var64.getScaledHeight_double() / 2.0 - 0.5, HUD_TEXT_COLOR, HUD_SHADOW_COLOR
               );
            }

            long var72 = System.currentTimeMillis();
            long var87 = var72 - this.lastHudTime;
            this.lastHudTime = var72;
            float var9 = (float)var87 / 150.0F;
            if (this.isReloading()) {
               this.reloadProgress = Math.min(1.0F, this.reloadProgress + var9);
            } else {
               this.reloadProgress = Math.max(0.0F, this.reloadProgress - var9);
            }

            if (this.reloadProgress > 0.0F) {
               int var10 = (int)(this.reloadProgress * 200.0F);
               var4.drawStringWithOutline(
                  "Reloading",
                  var64.getScaledWidth() / 2.0 - (int)var4.getStringWidth("Reloading") / 2,
                  var64.getScaledHeight_double() / 2.0 + 15.0,
                  ColorUtil.toArgb(255, 255, 255, var10),
                  ColorUtil.grayscale(0, var10)
               );
            }

            if ((Boolean)this.hud.getValue()) {
               double var73 = var64.getScaledHeight_double() / 2.0 + 15.0 + var4.getStringHeight("A") + 3.0;
               if (entityPlayer != null) {
                  String var88 = "targeting ";
                  String var8 = entityPlayer.getName();
                  int var102 = this.getPlayerColor(entityPlayer, 180);
                  int var109 = ColorUtil.toArgb(255, 255, 255, 180);
                  int var11 = ColorUtil.grayscale(0, 150);
                  double var12 = var64.getScaledWidth() / 2.0 - (var4.getStringWidth(var88) + var4.getStringWidth(var8)) / 2.0;
                  var4.drawStringWithOutline(var88, var12, var73, var109, var11);
                  var12 += var4.getStringWidth(var88);
                  var4.drawStringWithOutline(var8, var12, var73, var102, var11);
               }
            }

            this.hitNotifications.removeIf((java.lang.Object p0) -> ((client.management.notifications.NotificationEntry) p0).isExpired());
            if (!this.hitNotifications.isEmpty()) {
               float var74 = var4.getStringHeight("A") + 2.0F;
               double var80 = var64.getScaledWidth() / 4.0;
               double var96 = 8.0;
               float var110 = 0.0F;
               NotificationEntry var114 = (NotificationEntry)this.hitNotifications.get(0);
               long var120 = System.currentTimeMillis() - var114.startTime;
               if (var120 >= 5200L) {
                  float var14 = (float)(var120 - 200L - 5000L) / 400.0F;
                  var110 = Math.min(1.0F, var14) * var74;
               }

               for (int var126 = 0; var126 < this.hitNotifications.size(); var126++) {
                  NotificationEntry var15 = (NotificationEntry)this.hitNotifications.get(var126);
                  float var16 = var15.getAlpha();
                  if (!(var16 <= 0.0F)) {
                     int var17 = (int)(var16 * 230.0F);
                     int var18 = ColorUtil.grayscale(0, var17);
                     double var19 = var96 + var126 * var74 - var110;
                     if (!(var19 < var96 - var74)) {
                        String var21 = "hit ";
                        int var22 = var15.color >> 16 & 0xFF;
                        int var23 = var15.color >> 8 & 0xFF;
                        int var24 = var15.color & 0xFF;
                        int var25 = ColorUtil.toArgb(var22, var23, var24, var17);
                        int var26 = ColorUtil.toArgb(255, 255, 255, var17);
                        double var27 = var80;
                        var4.drawStringWithOutline(var21, var27, var19, var26, var18);
                        var27 += var4.getStringWidth(var21);
                        var4.drawStringWithOutline(var15.name, var27, var19, var25, var18);
                        var27 += var4.getStringWidth(var15.name);
                        var4.drawStringWithOutline(var15.description, var27, var19, var26, var18);
                     }
                  }
               }
            }
         }

         if (var1 instanceof Render3DEvent && (Boolean)this.showPrediction.getValue()) {
            Render3DEvent var65 = (Render3DEvent)var1.getEvent();
            boolean var68 = false;
            if (!var68) {
               for (Entity var82 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                  if (var82 instanceof EntityPlayer var90 && this.hashMap.containsKey(var90)) {
                     double[] var98 = this.computeValArray(
                        var90, ((Number)this.predTicks.getValue()).intValue(), ((Number)this.predScale.getValue()).floatValue()
                     );
                     GL11.glPushMatrix();
                     RenderUtil.begin3D();
                     mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
                     double var104 = var90.prevPosX + (var90.posX - var90.prevPosX) * var65.partialTicks - RenderManager.P + var98[0];
                     double var116 = var90.prevPosY + (var90.posY - var90.prevPosY) * var65.partialTicks - RenderManager.g + var98[1];
                     double var123 = var90.prevPosZ + (var90.posZ - var90.prevPosZ) * var65.partialTicks - RenderManager.m + var98[2];
                     GlStateManager.translate(var104, var116, var123);
                     GlStateManager.rotate(
                        -(var90.prevRotationYawHead + (var90.rotationYawHead - var90.prevRotationYawHead) * var65.partialTicks), 0.0F, 1.0F, 0.0F
                     );
                     float var130 = var90.getCollisionBorderSize();
                     AxisAlignedBB var135 = var90.getEntityBoundingBox().p(var130, var130, var130);
                     AxisAlignedBB var137 = new AxisAlignedBB(
                        var135.minX - var90.posX + 0.2,
                        var135.minY + var90.getEyeHeight() - 0.2 - var90.posY,
                        var135.minZ - var90.posZ + 0.2,
                        var135.maxX - var90.posX - 0.2,
                        var135.minY + var90.getEyeHeight() + 0.2 - var90.posY,
                        var135.maxZ - var90.posZ - 0.2
                     );
                     RenderUtil.applyColor(var90 == entityPlayer ? ColorUtil.toArgb(41, 255, 41, 200) : ColorUtil.toArgb(255, 255, 41, 150));
                     RenderUtil.drawFilledBox(var137);
                     RenderUtil.end3D();
                     GL11.glPopMatrix();
                  }
               }
            } else {
               for (Object var81 : mc.theWorld.getLoadedEntityList()) {
                  if (var81 instanceof EntityPlayer var89 && this.hashMap.containsKey(var89)) {
                     double[] var97 = this.computeValArray(
                        var89, ((Number)this.predTicks.getValue()).intValue(), ((Number)this.predScale.getValue()).floatValue()
                     );
                     GL11.glPushMatrix();
                     RenderUtil.begin3D();
                     mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
                     double var103 = var89.prevPosX + (var89.posX - var89.prevPosX) * var65.partialTicks - RenderManager.P + var97[0];
                     double var115 = var89.prevPosY + (var89.posY - var89.prevPosY) * var65.partialTicks - RenderManager.g + var97[1];
                     double var13 = var89.prevPosZ + (var89.posZ - var89.prevPosZ) * var65.partialTicks - RenderManager.m + var97[2];
                     GlStateManager.translate(var103, var115, var13);
                     AxisAlignedBB var129 = var89.getEntityBoundingBox();
                     double var134 = ((Number)this.pointScale.getValue()).doubleValue();
                     double var140 = (var129.maxX - var129.minX) / 2.0;
                     double var20 = var129.minX + var140 - var89.posX;
                     double var143 = var129.minZ + var140 - var89.posZ;
                     double var145 = 0.25;
                     double var146 = 0.55;
                     double var28 = 0.87;
                     double var30 = 1.25;
                     double var32 = var129.minY;
                     double var34 = var32 + var89.getEyeHeight();
                     GL11.glLineWidth(3.5F);
                     double var36 = var34;
                     double var38 = (var129.maxY - var34) * var134;
                     double var40 = var36 - var89.posY + var38;
                     double var42 = var36 - var89.posY - var38;
                     double var44 = var20 - var140 * var134;
                     double var46 = var143 - var140 * var134;
                     double var48 = var20 + var140 * var134;
                     double var50 = var143 + var140 * var134;
                     AxisAlignedBB var52 = new AxisAlignedBB(var44, var42, var46, var48, var40, var50);
                     RenderUtil.applyColor(ColorUtil.toArgb(255, 255, 255, 150));
                     RenderUtil.drawBoundingBoxOutline(var52);
                     ArrayList var53 = new ArrayList();
                     var53.add(new Vec3(var20, var36 - var89.posY, var143));
                     if (!this.modeSetting.getText_2().equals("None") && (Boolean)this.head.getValue()) {
                        double[] var54 = new double[]{var42, var40};
                        var53.add(new Vec3(var44 + (var48 - var44) / 2.0, var36 - var89.posY, var46));
                        var53.add(new Vec3(var44, var36 - var89.posY, var46 + (var50 - var46) / 2.0));
                        var53.add(new Vec3(var48 - (var48 - var44) / 2.0, var36 - var89.posY, var50));
                        var53.add(new Vec3(var48, var36 - var89.posY, var50 - (var50 - var46) / 2.0));

                        for (double var58 : var54) {
                           if (this.modeSetting.getText_2().equals("Medium") || this.modeSetting.getText_2().equals("High")) {
                              var53.add(new Vec3(var44 + (var48 - var44) / 2.0, var58, var46));
                              var53.add(new Vec3(var44, var58, var46 + (var50 - var46) / 2.0));
                              var53.add(new Vec3(var48 - (var48 - var44) / 2.0, var58, var50));
                              var53.add(new Vec3(var48, var58, var50 - (var50 - var46) / 2.0));
                           }

                           if (this.modeSetting.getText_2().equals("High")) {
                              var53.add(new Vec3(var44, var58, var46));
                              var53.add(new Vec3(var44, var58, var50));
                              var53.add(new Vec3(var48, var58, var50));
                              var53.add(new Vec3(var48, var58, var46));
                           }
                        }

                        for (Vec3 var150 : client.util.DecompilerRuntime.<Vec3>asIterable(var53)) {
                           AxisAlignedBB var151 = new AxisAlignedBB(
                              var150.k() - 0.01, var150.u() - 0.01, var150.j() - 0.01, var150.k() + 0.01, var150.u() + 0.01, var150.j() + 0.01
                           );
                           RenderUtil.drawFilledBox(var151);
                        }
                     }

                     this.drawHitboxSlice(
                        var20, var143, var34 - var145, var89.posY, 0.15, var140, var134, ColorUtil.toArgb(41, 255, 41, 150), this.modeSetting, this.neck
                     );
                     this.drawHitboxSlice(
                        var20, var143, var34 - var146, var89.posY, 0.15, var140, var134, ColorUtil.toArgb(41, 41, 255, 150), this.modeSetting, this.chest
                     );
                     this.drawHitboxSlice(
                        var20, var143, var34 - var28, var89.posY, 0.19, var140, var134, ColorUtil.toArgb(255, 255, 41, 150), this.modeSetting, this.pelvis
                     );
                     this.drawHitboxSlice(
                        var20, var143, var34 - var30, var89.posY, 0.15, var140, var134, ColorUtil.toArgb(255, 91, 41, 150), this.modeSetting, this.leg
                     );
                     this.drawHitboxSlice(
                        var20, var143, var32 + 0.15, var89.posY, 0.15, var140, var134, ColorUtil.toArgb(41, 255, 255, 150), this.modeSetting, this.foot
                     );
                     RenderUtil.end3D();
                     GL11.glPopMatrix();
                  }
               }
            }

            if (entityPlayer != null && this.vec3_2 != null) {
               GL11.glPushMatrix();
               RenderUtil.begin3D();
               mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
               double var77 = mc.thePlayer.prevPosX + (mc.thePlayer.posX - mc.thePlayer.prevPosX) * var65.partialTicks - RenderManager.P;
               double var91 = mc.thePlayer.prevPosY
                  + (mc.thePlayer.posY - mc.thePlayer.prevPosY) * var65.partialTicks
                  - RenderManager.g
                  + mc.thePlayer.getEyeHeight();
               double var105 = mc.thePlayer.prevPosZ + (mc.thePlayer.posZ - mc.thePlayer.prevPosZ) * var65.partialTicks - RenderManager.m;
               double var117 = this.vec3_2.k() - RenderManager.P;
               double var124 = this.vec3_2.u() - RenderManager.g;
               double var131 = this.vec3_2.j() - RenderManager.m;
               GL11.glLineWidth(2.5F);
               RenderUtil.applyColor(ColorUtil.toArgb(255, 255, 255, 180));
               GL11.glBegin(1);
               GL11.glVertex3d(var77, var91, var105);
               GL11.glVertex3d(var117, var124, var131);
               GL11.glEnd();
               double var138 = var117 - var77;
               double var141 = var131 - var105;
               double var142 = Math.sqrt(var138 * var138 + var141 * var141);
               double var144 = var124 + var142 * Math.tan(Math.toRadians(this.recoilPitch));
               GL11.glLineWidth(3.5F);
               RenderUtil.applyColor(ColorUtil.toArgb(255, 60, 60, 220));
               GL11.glBegin(1);
               GL11.glVertex3d(var77, var91, var105);
               GL11.glVertex3d(var117, var144, var131);
               GL11.glEnd();
               RenderUtil.end3D();
               GL11.glPopMatrix();
            }
         }

         if (var1 instanceof MotionUpdateEvent var66) {
            if (var66.isPre()) {
               if (mc.thePlayer.inventory.getCurrentItem() != null && this.ticksSinceShot >= this.getRecoilResetTicks()) {
                  this.recoilShots = 0;
               }

               this.vec3 = null;
               this.scanCounter = 0;

               for (Object var78 : mc.theWorld.getLoadedEntityList()) {
                  if (var78 instanceof EntityPlayer var83) {
                     if (var83 != mc.thePlayer
                        && var83.ticksExisted > 5
                        && !FriendManager.isFriend(var83.getName())
                        && !AntiBot.isEntity(var83)
                        && !var83.isInvisible()
                        && !TeamUtils.isEntityLivingBase(mc.thePlayer, var83)) {
                        double var92 = var83.posX - var83.lastTickPosX;
                        double var106 = var83.posZ - var83.lastTickPosZ;
                        if (Math.hypot(var92, var106) < 3.0) {
                           this.hashMap.putIfAbsent(var83, new AimDeltaBuffer(this, var92, var106));
                           if (this.hashMap.containsKey(var83)) {
                              ((AimDeltaBuffer)this.hashMap.get(var83)).addSample(var92, var106, mc.thePlayer.ticksExisted);
                           }
                        }

                        if (this.hitPlayers.contains(var83)) {
                           float var118 = var83.getHealth();
                           if (this.hashMap_2.containsKey(var83)) {
                              float var121 = (Float)this.hashMap_2.get(var83);
                              if (var118 < var121 - 0.01F) {
                                 int var125 = Math.round((var121 - var118) * 5.0F);
                                 int var127 = Math.max(0, Math.round(var118 * 5.0F));
                                 String var132 = this.getHitPartName(var83, this.vec3_2);
                                 int var60 = var127;
                                 int var61 = var125;
                                 String var62 = var132;
                                 String var136 = " in the " + var62 + " for " + var61 + " damage (" + var60 + " health remaining)";
                                 this.addHitNotification(var83.getName(), var136, this.getPlayerColor(var83, 230));
                              }
                           }

                           this.hashMap_2.put(var83, var118);
                        }
                     } else {
                        this.hashMap.remove(var83);
                     }
                  }
               }

               this.ticksSinceShot++;
            }

            if (mc.thePlayer.inventory.getCurrentItem() != null
               && mc.thePlayer.inventory.getCurrentItem().isItemStackDamageable()
               && !mc.thePlayer.inventory.getCurrentItem().isItemDamaged()
               && mc.thePlayer.isAllowEdit()) {
               if (var66.isPre()) {
                  double var70 = Double.NEGATIVE_INFINITY;
                  entityPlayer = null;
                  this.vec3_2 = null;

                  for (Object var93 : mc.theWorld.getLoadedEntityList()) {
                     if (var93 instanceof EntityPlayer var99) {
                        double[] var107 = this.computeValArray(
                           var99, ((Number)this.predTicks.getValue()).intValue(), ((Number)this.predScale.getValue()).floatValue()
                        );
                        Vec3 var111 = this.computeVec3(var99, var107);
                        if (var99 != mc.thePlayer
                           && var99.ticksExisted > 5
                           && !FriendManager.isFriend(var99.getName())
                           && !AntiBot.isEntity(var99)
                           && !var99.isInvisible()
                           && !TeamUtils.isEntityLivingBase(mc.thePlayer, var99)
                           && this.isEntityLivingBase(var99)
                           && var111 != null
                           && (entityPlayer == null || this.getDoubleForEntityPlayer(var99) > var70)) {
                           this.vec3_2 = var111;
                           entityPlayer = var99;
                           var70 = this.getDoubleForEntityPlayer(var99);
                        }
                     }
                  }

                  for (Object var108 : this.hashMap.keySet().toArray()) {
                     EntityPlayer var112 = (EntityPlayer)var108;
                     if (!mc.theWorld.getLoadedEntityList().contains(var112)) {
                        this.hashMap.remove(var112);
                     }
                  }

                  if (entityPlayer != null && this.vec3_2 != null) {
                     boolean var86 = this.canFire();
                     boolean var95 = (Boolean)this.antiRecoil.getValue();
                     if (!Client.getModuleManager().isClass(AntiAim.class) || var86) {
                        double var101 = this.vec3_2.k() - mc.thePlayer.posX;
                        double var113 = this.vec3_2.u() - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
                        double var122 = this.vec3_2.j() - mc.thePlayer.posZ;
                        float var128 = RotationUtil.getYawDeltaTo(this.vec3_2.k(), this.vec3_2.j());
                        double var133 = Math.hypot(var101, var122);
                        float var139 = (float)(-(Math.atan2(var113, var133) * 180.0 / Math.PI));
                        Client.silentRotationHandler
                           .setRotation(
                              new float[]{
                                 mc.thePlayer.rotationYaw + var128,
                                 MathHelper.clamp_float(var139 + ((Number)this.pitchAdjust.getValue()).floatValue(), -90.0F, 90.0F)
                              }
                           );
                        if (!(Boolean)this.silent.getValue()) {
                           mc.thePlayer.rotationYaw = Client.silentRotationHandler.amountArray[0];
                           mc.thePlayer.rotationPitch = Client.silentRotationHandler.amountArray[1];
                        }

                        if (var95) {
                           this.recoilPitch = this.computeRecoil(this.recoilShots) * ((Number)this.recoilScale.getValue()).floatValue();
                           Client.silentRotationHandler
                              .setRotation(
                                 new float[]{
                                    Client.silentRotationHandler.amountArray[0],
                                    MathHelper.clamp_float(Client.silentRotationHandler.amountArray[1] + this.recoilPitch, -90.0F, 90.0F)
                                 }
                              );
                        }
                     }
                  } else {
                     if (this.ticksSinceShot > this.getShotCooldown()) {
                        this.recoilShots--;
                     }

                     if (this.recoilShots <= 0) {
                        this.recoilPitch = 0.0F;
                        this.recoilShots = 0;
                     }
                  }
               } else if (entityPlayer != null
                  && this.vec3_2 != null
                  && (Boolean)this.autoFire.getValue()
                  && this.canFire()
                  && mc.thePlayer.inventory.getCurrentItem() != null) {
                  mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, mc.thePlayer.inventory.getCurrentItem());
               }
            } else {
               if ((Boolean)this.autoReload.getValue()
                  && mc.thePlayer.inventory.getCurrentItem() != null
                  && mc.thePlayer.inventory.getCurrentItem().isItemStackDamageable()
                  && mc.thePlayer.inventory.getCurrentItem().isItemDamaged()
                  && mc.thePlayer.isAllowEdit()
                  && var66.isPost()) {
                  mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, mc.thePlayer.inventory.getCurrentItem());
               }

               entityPlayer = null;
               this.vec3_2 = null;
            }
         }

         if (var1 instanceof PacketEvent && mc.thePlayer.isAllowEdit()) {
            PacketEvent var67 = (PacketEvent)var1;
            Packet var71 = var67.getPacket();
            if (var71 instanceof S02PacketChat var79) {
               if (var79.getChatComponent().getFormattedText().startsWith("§r§6+")) {
                  var1.setCancelled(true);
               }

               if (var79.getChatComponent().getFormattedText().startsWith("§r§b+")) {
                  var1.setCancelled(true);
               }
            }

            if (var71 instanceof C08PacketPlayerBlockPlacement && mc.thePlayer.inventory.getCurrentItem() != null && this.canFire()) {
               this.recoilShots++;
               this.ticksSinceShot = 0;
               if (entityPlayer != null) {
                  this.hitPlayers.add(entityPlayer);
                  if (!this.hashMap_2.containsKey(entityPlayer)) {
                     this.hashMap_2.put(entityPlayer, entityPlayer.getHealth());
                  }
               }
            }

            if (var71 instanceof C09PacketHeldItemChange) {
               this.recoilShots = 0;
               this.ticksSinceShot = -5;
            }
         }
      }
   }

   public void drawHitboxSlice(
      double var1, double var3, double var5, double var7, double var9, double var11, double var13, int var15, ModeSetting var16, Setting var17
   ) {
      double var19 = var5 - var7 + var9 * var13;
      double var21 = var5 - var7 - var9 * var13;
      double var23 = var1 - var11 * var13;
      double var25 = var3 - var11 * var13;
      double var27 = var1 + var11 * var13;
      double var29 = var3 + var11 * var13;
      RenderUtil.applyColor(var15);
      RenderUtil.drawBoundingBoxOutline(new AxisAlignedBB(var23, var21, var25, var27, var19, var29));
      if (!var16.getText_2().equals("None") && (Boolean)var17.getValue()) {
         ArrayList var31 = new ArrayList();
         double var32 = var5 - var7;
         var31.add(new Vec3(var1, var32, var3));
         var31.add(new Vec3(var23 + (var27 - var23) / 2.0, var32, var25));
         var31.add(new Vec3(var23, var32, var25 + (var29 - var25) / 2.0));
         var31.add(new Vec3(var27 - (var27 - var23) / 2.0, var32, var29));
         var31.add(new Vec3(var27, var32, var29 - (var29 - var25) / 2.0));
         double[] var34 = new double[]{var21, var19};

         for (double var38 : var34) {
            if (var16.getText_2().equals("Medium") || var16.getText_2().equals("High")) {
               var31.add(new Vec3(var23 + (var27 - var23) / 2.0, var38, var25));
               var31.add(new Vec3(var23, var38, var25 + (var29 - var25) / 2.0));
               var31.add(new Vec3(var27 - (var27 - var23) / 2.0, var38, var29));
               var31.add(new Vec3(var27, var38, var29 - (var29 - var25) / 2.0));
            }

            if (var16.getText_2().equals("High")) {
               var31.add(new Vec3(var23, var38, var25));
               var31.add(new Vec3(var23, var38, var29));
               var31.add(new Vec3(var27, var38, var29));
               var31.add(new Vec3(var27, var38, var25));
            }
         }

         for (Vec3 var41 : client.util.DecompilerRuntime.<Vec3>asIterable(var31)) {
            RenderUtil.drawFilledBox(
               new AxisAlignedBB(var41.k() - 0.01, var41.u() - 0.01, var41.j() - 0.01, var41.k() + 0.01, var41.u() + 0.01, var41.j() + 0.01)
            );
         }
      }
   }

   public boolean isAutoWallEnabled() {
      return (Boolean)this.autoWall.getValue();
   }

   public boolean isShowWallsEnabled() {
      return (Boolean)this.showWalls.getValue();
   }

   public boolean isHoldingWeapon() {
      if (mc.thePlayer != null && mc.thePlayer.inventory.getCurrentItem() != null) {
         int var2 = Item.getIdFromItem(mc.thePlayer.inventory.getCurrentItem().getItem());

         for (WeaponProfile var4 : client.util.DecompilerRuntime.<WeaponProfile>asIterable(this.weaponProfiles)) {
            if (var4.matches(var2)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public Vec3 computeVec3(EntityPlayer var1, double[] var2) {
      AxisAlignedBB var4 = var1.getEntityBoundingBox();
      double var5 = var4.minY;
      double var7 = ((Number)this.pointScale.getValue()).doubleValue();
      double var9 = (var4.maxX - var4.minX) / 2.0;
      double var11 = var5 + var1.getEyeHeight() + var2[1];
      double var13 = var4.minX + var9 + var2[0];
      double var15 = var4.minZ + var9 + var2[2];
      double var17 = 0.0;
      double var19 = 0.25;
      double var21 = 0.55;
      double var23 = 0.87;
      double var25 = 1.25;
      ArrayList var27 = new ArrayList();
      boolean var28 = this.modeSetting_2.getText_2().contains("Hitscan");
      boolean var29 = this.modeSetting_2.getText_2().contains("Head");
      if (var29) {
         double var30 = var11 - var17;
         double var32 = (var4.maxY - var11) * var7;
         double var34 = var30 + var32;
         double var36 = var30 - var32;
         double var38 = var13 - var9 * var7;
         double var40 = var15 - var9 * var7;
         double var42 = var13 + var9 * var7;
         double var44 = var15 + var9 * var7;
         var27.add(new Vec3(var13, var30, var15));
         if (!this.modeSetting.getText_2().equals("None") && (Boolean)this.head.getValue()) {
            double[] var46 = new double[]{var36, var34};
            var27.add(new Vec3(var38 + (var42 - var38) / 2.0, var30, var40));
            var27.add(new Vec3(var38, var30, var40 + (var44 - var40) / 2.0));
            var27.add(new Vec3(var42 - (var42 - var38) / 2.0, var30, var44));
            var27.add(new Vec3(var42, var30, var44 - (var44 - var40) / 2.0));

            for (double var50 : var46) {
               if (this.modeSetting.getText_2().equals("Medium") || this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var38 + (var42 - var38) / 2.0, var50, var40));
                  var27.add(new Vec3(var38, var50, var40 + (var44 - var40) / 2.0));
                  var27.add(new Vec3(var42 - (var42 - var38) / 2.0, var50, var44));
                  var27.add(new Vec3(var42, var50, var44 - (var44 - var40) / 2.0));
               }

               if (this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var38, var50, var40));
                  var27.add(new Vec3(var38, var50, var44));
                  var27.add(new Vec3(var42, var50, var44));
                  var27.add(new Vec3(var42, var50, var40));
               }
            }
         }

         Vec3 var109 = null;
         double var121 = Double.POSITIVE_INFINITY;

         for (Vec3 var153 : client.util.DecompilerRuntime.<Vec3>asIterable(var27)) {
            double var51 = var153.k() - var13;
            double var53 = var153.u() - var30;
            double var55 = var153.j() - var15;
            double var57 = Math.hypot(mc.thePlayer.posX - var153.k(), mc.thePlayer.posZ - var153.j())
               + Math.sqrt(var51 * var51 + var53 * var53 + var55 * var55);
            if (var57 < var121 && this.isVec3(var153)) {
               var121 = var57;
               var109 = var153;
            }
         }

         if (var109 != null) {
            return var109;
         }

         var27.clear();
      }

      if (this.modeSetting_2.getText_2().equals("Neck") || var28) {
         double var59 = var11 - var19;
         double var65 = 0.15;
         double var71 = var59 + var65 * var7;
         double var77 = var59 - var65 * var7;
         double var83 = var13 - var9 * var7;
         double var89 = var15 - var9 * var7;
         double var95 = var13 + var9 * var7;
         double var101 = var15 + var9 * var7;
         var27.add(new Vec3(var13, var59, var15));
         if (!this.modeSetting.getText_2().equals("None") && (Boolean)this.neck.getValue()) {
            double[] var110 = new double[]{var77, var71};
            var27.add(new Vec3(var83 + (var95 - var83) / 2.0, var59, var89));
            var27.add(new Vec3(var83, var59, var89 + (var101 - var89) / 2.0));
            var27.add(new Vec3(var95 - (var95 - var83) / 2.0, var59, var101));
            var27.add(new Vec3(var95, var59, var101 - (var101 - var89) / 2.0));

            for (double var154 : var110) {
               if (this.modeSetting.getText_2().equals("Medium") || this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var83 + (var95 - var83) / 2.0, var154, var89));
                  var27.add(new Vec3(var83, var154, var89 + (var101 - var89) / 2.0));
                  var27.add(new Vec3(var95 - (var95 - var83) / 2.0, var154, var101));
                  var27.add(new Vec3(var95, var154, var101 - (var101 - var89) / 2.0));
               }

               if (this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var83, var154, var89));
                  var27.add(new Vec3(var83, var154, var101));
                  var27.add(new Vec3(var95, var154, var101));
                  var27.add(new Vec3(var95, var154, var89));
               }
            }
         }

         Vec3 var111 = null;
         double var123 = Double.POSITIVE_INFINITY;

         for (Vec3 var155 : client.util.DecompilerRuntime.<Vec3>asIterable(var27)) {
            double var164 = mc.thePlayer.getDistance(var155.k(), var155.u(), var155.j());
            if (var164 < var123 && this.isVec3(var155)) {
               var123 = var164;
               var111 = var155;
            }
         }

         if (var111 != null) {
            return var111;
         }

         var27.clear();
      }

      if (var28) {
         double var60 = var11 - var17;
         double var66 = (var4.maxY - var11) * var7;
         double var72 = var60 + var66;
         double var78 = var60 - var66;
         double var84 = var13 - var9 * var7;
         double var90 = var15 - var9 * var7;
         double var96 = var13 + var9 * var7;
         double var102 = var15 + var9 * var7;
         var27.add(new Vec3(var13, var60, var15));
         if (!this.modeSetting.getText_2().equals("None") && (Boolean)this.head.getValue()) {
            double[] var112 = new double[]{var78, var72};
            var27.add(new Vec3(var84 + (var96 - var84) / 2.0, var60, var90));
            var27.add(new Vec3(var84, var60, var90 + (var102 - var90) / 2.0));
            var27.add(new Vec3(var96 - (var96 - var84) / 2.0, var60, var102));
            var27.add(new Vec3(var96, var60, var102 - (var102 - var90) / 2.0));

            for (double var156 : var112) {
               if (this.modeSetting.getText_2().equals("Medium") || this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var84 + (var96 - var84) / 2.0, var156, var90));
                  var27.add(new Vec3(var84, var156, var90 + (var102 - var90) / 2.0));
                  var27.add(new Vec3(var96 - (var96 - var84) / 2.0, var156, var102));
                  var27.add(new Vec3(var96, var156, var102 - (var102 - var90) / 2.0));
               }

               if (this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var84, var156, var90));
                  var27.add(new Vec3(var84, var156, var102));
                  var27.add(new Vec3(var96, var156, var102));
                  var27.add(new Vec3(var96, var156, var90));
               }
            }
         }

         Vec3 var113 = null;
         double var125 = Double.POSITIVE_INFINITY;

         for (Vec3 var157 : client.util.DecompilerRuntime.<Vec3>asIterable(var27)) {
            double var165 = mc.thePlayer.getDistance(var157.k(), var157.u(), var157.j());
            if (var165 < var125 && this.isVec3(var157)) {
               var125 = var165;
               var113 = var157;
            }
         }

         if (var113 != null) {
            return var113;
         }

         var27.clear();
      }

      if (this.modeSetting_2.getText_2().equals("Chest") || var28) {
         double var61 = var11 - var21;
         double var67 = 0.15;
         double var73 = var61 + var67 * var7;
         double var79 = var13 - var9 * var7;
         double var85 = var15 - var9 * var7;
         double var91 = var13 + var9 * var7;
         double var97 = var15 + var9 * var7;
         var27.add(new Vec3(var13, var61, var15));
         if (!this.modeSetting.getText_2().equals("None") && (Boolean)this.chest.getValue()) {
            double[] var103 = new double[]{var61 - var67 * var7, var73};
            var27.add(new Vec3(var79 + (var91 - var79) / 2.0, var61, var85));
            var27.add(new Vec3(var79, var61, var85 + (var97 - var85) / 2.0));
            var27.add(new Vec3(var91 - (var91 - var79) / 2.0, var61, var97));
            var27.add(new Vec3(var91, var61, var97 - (var97 - var85) / 2.0));

            for (double var136 : var103) {
               if (this.modeSetting.getText_2().equals("Medium") || this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var79 + (var91 - var79) / 2.0, var136, var85));
                  var27.add(new Vec3(var79, var136, var85 + (var97 - var85) / 2.0));
                  var27.add(new Vec3(var91 - (var91 - var79) / 2.0, var136, var97));
                  var27.add(new Vec3(var91, var136, var97 - (var97 - var85) / 2.0));
               }

               if (this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var79, var136, var85));
                  var27.add(new Vec3(var79, var136, var97));
                  var27.add(new Vec3(var91, var136, var97));
                  var27.add(new Vec3(var91, var136, var85));
               }
            }
         }

         Vec3 var104 = null;
         double var108 = Double.POSITIVE_INFINITY;

         for (Vec3 var137 : client.util.DecompilerRuntime.<Vec3>asIterable(var27)) {
            double var146 = mc.thePlayer.getDistance(var137.k(), var137.u(), var137.j());
            if (var146 < var108 && this.isVec3(var137)) {
               var108 = var146;
               var104 = var137;
            }
         }

         if (var104 != null) {
            return var104;
         }

         var27.clear();
      }

      if (this.modeSetting_2.getText_2().equals("Pelvis") || var28) {
         double var62 = var11 - var23;
         double var68 = 0.19;
         double var74 = var62 + var68 * var7;
         double var80 = var62 - var68 * var7;
         double var86 = var13 - var9 * var7;
         double var92 = var15 - var9 * var7;
         double var98 = var13 + var9 * var7;
         double var105 = var15 + var9 * var7;
         var27.add(new Vec3(var13, var62, var15));
         if (!this.modeSetting.getText_2().equals("None") && (Boolean)this.pelvis.getValue()) {
            double[] var115 = new double[]{var80, var74};
            var27.add(new Vec3(var86 + (var98 - var86) / 2.0, var62, var92));
            var27.add(new Vec3(var86, var62, var92 + (var105 - var92) / 2.0));
            var27.add(new Vec3(var98 - (var98 - var86) / 2.0, var62, var105));
            var27.add(new Vec3(var98, var62, var105 - (var105 - var92) / 2.0));

            for (double var158 : var115) {
               if (this.modeSetting.getText_2().equals("Medium") || this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var86 + (var98 - var86) / 2.0, var158, var92));
                  var27.add(new Vec3(var86, var158, var92 + (var105 - var92) / 2.0));
                  var27.add(new Vec3(var98 - (var98 - var86) / 2.0, var158, var105));
                  var27.add(new Vec3(var98, var158, var105 - (var105 - var92) / 2.0));
               }

               if (this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var86, var158, var92));
                  var27.add(new Vec3(var86, var158, var105));
                  var27.add(new Vec3(var98, var158, var105));
                  var27.add(new Vec3(var98, var158, var92));
               }
            }
         }

         Vec3 var116 = null;
         double var129 = Double.POSITIVE_INFINITY;

         for (Vec3 var159 : client.util.DecompilerRuntime.<Vec3>asIterable(var27)) {
            double var166 = mc.thePlayer.getDistance(var159.k(), var159.u(), var159.j());
            if (var166 < var129 && this.isVec3(var159)) {
               var129 = var166;
               var116 = var159;
            }
         }

         if (var116 != null) {
            return var116;
         }

         var27.clear();
      }

      if (this.modeSetting_2.getText_2().equals("Leg") || var28) {
         double var63 = var11 - var25;
         double var69 = 0.15;
         double var75 = var63 + var69 * var7;
         double var81 = var63 - var69 * var7;
         double var87 = var13 - var9 * var7;
         double var93 = var15 - var9 * var7;
         double var99 = var13 + var9 * var7;
         double var106 = var15 + var9 * var7;
         var27.add(new Vec3(var13, var63, var15));
         if (!this.modeSetting.getText_2().equals("None") && (Boolean)this.leg.getValue()) {
            double[] var117 = new double[]{var81, var75};
            var27.add(new Vec3(var87 + (var99 - var87) / 2.0, var63, var93));
            var27.add(new Vec3(var87, var63, var93 + (var106 - var93) / 2.0));
            var27.add(new Vec3(var99 - (var99 - var87) / 2.0, var63, var106));
            var27.add(new Vec3(var99, var63, var106 - (var106 - var93) / 2.0));

            for (double var160 : var117) {
               if (this.modeSetting.getText_2().equals("Medium") || this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var87 + (var99 - var87) / 2.0, var160, var93));
                  var27.add(new Vec3(var87, var160, var93 + (var106 - var93) / 2.0));
                  var27.add(new Vec3(var99 - (var99 - var87) / 2.0, var160, var106));
                  var27.add(new Vec3(var99, var160, var106 - (var106 - var93) / 2.0));
               }

               if (this.modeSetting.getText_2().equals("High")) {
                  var27.add(new Vec3(var87, var160, var93));
                  var27.add(new Vec3(var87, var160, var106));
                  var27.add(new Vec3(var99, var160, var106));
                  var27.add(new Vec3(var99, var160, var93));
               }
            }
         }

         Vec3 var118 = null;
         double var131 = Double.POSITIVE_INFINITY;

         for (Vec3 var161 : client.util.DecompilerRuntime.<Vec3>asIterable(var27)) {
            double var167 = mc.thePlayer.getDistance(var161.k(), var161.u(), var161.j());
            if (var167 < var131 && this.isVec3(var161)) {
               var131 = var167;
               var118 = var161;
            }
         }

         if (var118 != null) {
            return var118;
         }

         var27.clear();
      }

      if (!this.modeSetting_2.getText_2().equals("Foot") && !var28) {
         return null;
      }

      double var64 = var5 + 0.15;
      double var70 = 0.15;
      double var76 = var64 + var70 * var7;
      double var82 = var64 - var70 * var7;
      double var88 = var13 - var9 * var7;
      double var94 = var15 - var9 * var7;
      double var100 = var13 + var9 * var7;
      double var107 = var15 + var9 * var7;
      var27.add(new Vec3(var13, var64, var15));
      if (!this.modeSetting.getText_2().equals("None") && (Boolean)this.foot.getValue()) {
         double[] var119 = new double[]{var82, var76};
         var27.add(new Vec3(var88 + (var100 - var88) / 2.0, var64, var94));
         var27.add(new Vec3(var88, var64, var94 + (var107 - var94) / 2.0));
         var27.add(new Vec3(var100 - (var100 - var88) / 2.0, var64, var107));
         var27.add(new Vec3(var100, var64, var107 - (var107 - var94) / 2.0));

         for (double var162 : var119) {
            if (this.modeSetting.getText_2().equals("Medium") || this.modeSetting.getText_2().equals("High")) {
               var27.add(new Vec3(var88 + (var100 - var88) / 2.0, var162, var94));
               var27.add(new Vec3(var88, var162, var94 + (var107 - var94) / 2.0));
               var27.add(new Vec3(var100 - (var100 - var88) / 2.0, var162, var107));
               var27.add(new Vec3(var100, var162, var107 - (var107 - var94) / 2.0));
            }

            if (this.modeSetting.getText_2().equals("High")) {
               var27.add(new Vec3(var88, var162, var94));
               var27.add(new Vec3(var88, var162, var107));
               var27.add(new Vec3(var100, var162, var107));
               var27.add(new Vec3(var100, var162, var94));
            }
         }
      }

      Vec3 var120 = null;
      double var133 = Double.POSITIVE_INFINITY;

      for (Vec3 var163 : client.util.DecompilerRuntime.<Vec3>asIterable(var27)) {
         double var168 = mc.thePlayer.getDistance(var163.k(), var163.u(), var163.j());
         if (var168 < var133 && this.isVec3(var163)) {
            var133 = var168;
            var120 = var163;
         }
      }

      return var120;
   }

   public boolean isVec3(Vec3 var1) {
      return ((Boolean)this.autoWall.getValue()).booleanValue()
         ? mc.theWorld
               .t(
                  new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ),
                  var1,
                  ((Number)this.penetrate.getValue()).intValue()
               )
            == null
         : mc.theWorld.rayTraceBlocks(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ), var1) == null;
   }

   public int getMagazineSize() {
      int var2 = Item.getIdFromItem(mc.thePlayer.inventory.getCurrentItem().getItem());

      for (WeaponProfile var4 : client.util.DecompilerRuntime.<WeaponProfile>asIterable(this.weaponProfiles)) {
         if (var4.matches(var2)) {
            return var4.getMagazineSize();
         }
      }

      return 50;
   }

   public float computeRecoil(int var1) {
      int var3 = Item.getIdFromItem(mc.thePlayer.inventory.getCurrentItem().getItem());

      for (WeaponProfile var5 : client.util.DecompilerRuntime.<WeaponProfile>asIterable(this.weaponProfiles)) {
         if (var5.matches(var3)) {
            return Math.min(var1 * var5.getAmount(), var5.getAmount_2());
         }
      }

      return Math.min(var1 * 1.2F, 6.0F);
   }

   public int getRecoilResetTicks() {
      int var2 = Item.getIdFromItem(mc.thePlayer.inventory.getCurrentItem().getItem());

      for (WeaponProfile var4 : client.util.DecompilerRuntime.<WeaponProfile>asIterable(this.weaponProfiles)) {
         if (var4.matches(var2)) {
            return var4.getRecoilResetTicks();
         }
      }

      return 15;
   }

   public int getShotCooldown() {
      int var2 = Item.getIdFromItem(mc.thePlayer.inventory.getCurrentItem().getItem());

      for (WeaponProfile var4 : client.util.DecompilerRuntime.<WeaponProfile>asIterable(this.weaponProfiles)) {
         if (var4.matches(var2)) {
            int var5 = ((Number)this.delay.getValue()).intValue();
            int var6 = var5 > 0 ? Math.max(var5, var4.getFireDelay()) : var4.getFireDelay();
            return Math.max(var6, 6);
         }
      }

      return Math.max(((Number)this.delay.getValue()).intValue(), 6);
   }

   public boolean canFire() {
      return this.recoilShots < this.getMagazineSize()
         && this.ticksSinceShot >= this.getShotCooldown()
         && mc.thePlayer.inventory.getCurrentItem().isItemStackDamageable()
         && !mc.thePlayer.inventory.getCurrentItem().isItemDamaged();
   }

   public boolean isReloading() {
      return mc.thePlayer.inventory.getCurrentItem() != null && mc.thePlayer.inventory.getCurrentItem().isItemDamaged();
   }

   public boolean isHoldingGun() {
      return mc.thePlayer.inventory.getCurrentItem() != null && mc.thePlayer.inventory.getCurrentItem().isItemStackDamageable();
   }

   public double getDoubleForEntityPlayer(EntityPlayer var1) {
      if (TargetManager.isEntityPlayer(var1)) {
         return Double.POSITIVE_INFINITY;
      }

      double var2 = -mc.thePlayer.getDistanceToEntity(var1);
      if (var1.lastTickPosX == var1.posX && var1.lastTickPosY == var1.posY && var1.lastTickPosZ == var1.posZ) {
         var2 += 200.0;
      }

      return var2 - var1.getDistanceToEntity(mc.thePlayer) / 5.0F;
   }

   public double[] computeValArray(EntityPlayer var1, int var2, double var3) {
      if (this.hashMap.containsKey(var1) && (var1.lastTickPosX != var1.posX || var1.lastTickPosZ != var1.posZ)) {
         AimDeltaBuffer var6 = (AimDeltaBuffer)this.hashMap.get(var1);
         double[] var7 = var6.getValArray();
         double var8 = var1.posY - var1.lastTickPosY;
         if (MathUtil.round(var8, 1) != 0.0 || !var1.onGround) {
            var8 -= 0.08;
            var8 *= 0.98F;
         }

         if (var8 >= 0.5) {
            var8 = 0.0;
         }

         double var10 = var8;
         double var12 = 0.0;
         double var14 = 0.0;
         double var16 = 0.0;
         double var18 = 0.0;

         for (int var20 = 0; var20 < var2; var20++) {
            double var21 = var7[0] * var20;
            double var23 = var7[1] * var20;
            double var25 = var10;
            AxisAlignedBB var27 = var1.getEntityBoundingBox();
            AxisAlignedBB var28 = new AxisAlignedBB(var27.minX, var27.minY, var27.minZ, var27.maxX, var27.maxY, var27.maxZ).offset(var21, var12, var23);

            for (AxisAlignedBB var31 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(mc.theWorld.getCollidingBoundingBoxes(var1, var28.addCoord(0.0, var25, 0.0)))) {
               var25 = var31.X(var28, var25);
            }

            var12 += var25;
            var14 = var21;
            var16 = var25;
            var18 = var23;
            if (var1.isOnLadder()) {
               var25 = var8 > 0.0 ? 0.15F : (var8 < 0.0 ? -0.15F : var25);
            } else {
               var25 -= 0.08;
               var25 *= 0.98F;
            }

            var10 = var25;
         }

         return new double[]{var14 * var3, var16, var18 * var3};
      } else {
         return this.valArray;
      }
   }
}
