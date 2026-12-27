package exhibition.module.impl.gta;

import client.event.EntityRenderEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.PacketEvent;
import client.event.Render3DEvent;
import client.event.RenderGuiEvent;
import client.event.RenderGuiOverlayEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.network.PacketUtil;
import client.util.ColorPalette;
import client.util.ColorUtil;
import client.util.MathUtil;
import client.util.ModeSetting;
import client.util.MouseSmoothing;
import client.util.ProjectedPoint;
import client.util.RenderPoint;
import client.util.RenderUtil;
import client.util.RotationUtil;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.font.TTFFontRenderer;
import exhibition.util.HypixelUtil;
import exhibition.util.Timer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.src.Config;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StringUtils;
import net.minecraft.util.Vec3;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;

public class ZombieAim extends Module {
   public final ResourceLocation resource = new ResourceLocation("textures/revive.png");
   public final HashMap hashMap = new HashMap();
   public final HashMap hashMap_2 = new HashMap();
   public static EntityLivingBase entityLivingBase;
   public Timer timer = new Timer();
   public Timer timer_2 = new Timer();
   public int fireDelayTicks = 0;
   public final Setting silent = new Setting("SILENT", true, "Aims silently for you.");
   public final Setting showPrediction = new Setting("SHOW-PREDICTION", true, "Shows you target prediction.");
   public final Setting showFov = new Setting("SHOW FOV", true, "Renders your FOV on your screen.");
   public final Setting autoHeal = new Setting("AUTO-HEAL", true, "Auto uses Heal ability.");
   public final Setting autoRevive = new Setting("AUTO-REVIVE", true, "Auto sneaks near downed players.");
   public final Setting autoAmmo = new Setting("AUTO-AMMO", false, "Automatically rebuys ammo for you.");
   public final Setting hud = new Setting("HUD", true, "Shows your health, ammo, and skill cool-down.");
   public final Setting predScale = new Setting("PRED SCALE", 1, "Amount of prediction to be applied.", 0.05, 0.0, 2.0);
   public final Setting predTicks = new Setting("PRED TICKS", 2, "Ticks to predict. (50 ms latency per tick)", 1.0, 0.0, 10.0);
   public final Setting delay = new Setting("DELAY", 4, "Tick delay before firing again. 0 = Auto weapon fire rate delay", 1.0, 0.0, 20.0);
   public final Setting buffer = new Setting("BUFFER", 3, "Prediction buffer size. The higher the value the higher the smoothing.", 1.0, 1.0, 10.0);
   public final Setting fov = new Setting("FOV", 90, "FOV check for the Aimbot.", 0.1, 1.0, 180.0);
   public final Setting health = new Setting("HEALTH", 3, "What health to use the heal ability at.", 1.0, 1.0, 20.0);
   public final ModeSetting aimbotMode = new ModeSetting("Aimbot Mode", "Auto Fire", new String[]{"Auto Fire", "On Held"});
   public final ModeSetting modeSetting = new ModeSetting("Hitbox", "Hitscan Head", new String[]{"Hitscan Head", "Head", "Chest", "Leg"});
   public final ModeSetting modeSetting_2 = new ModeSetting("Priority", "Closest", new String[]{"Closest", "Max Health", "Lowest Health", "FOV"});
   public final Block[] blockArray = new Block[]{Blocks.barrier, Blocks.wooden_slab, Blocks.iron_bars, Blocks.glass_pane, Blocks.stained_glass_pane};
   public final double[] valArray = new double[]{0.0, 0.0, 0.0};

   public ZombieAim(ModuleInfo var1) {
      super(var1);
      this.isSetting(new Setting("MODE", this.aimbotMode, "Aimbot behaviour mode."));
      this.isSetting(this.autoHeal);
      this.isSetting(this.autoRevive);
      this.isSetting(this.silent);
      this.isSetting(this.showPrediction);
      this.isSetting(this.showFov);
      this.isSetting(this.hud);
      this.isSetting(this.predTicks);
      this.isSetting(this.predScale);
      this.isSetting(this.buffer);
      this.isSetting(this.delay);
      this.isSetting(this.fov);
      this.isSetting(this.health);
      this.isSetting(new Setting("HITBOX", this.modeSetting, "Where the Aimbot should aim."));
      this.isSetting(new Setting("PRIORITY", this.modeSetting_2, "How the Aimbot should prioritize targets."));
   }

   @Override
   public Category getCategory() {
      return Category.category_8;
   }

   public boolean isEntity(Entity var1) {
      int var2 = ((Number)this.fov.getValue()).intValue();
      return Math.hypot(RotationUtil.getYawDeltaTo(var1.posX, var1.posZ), RotationUtil.getPitchDeltaTo(var1, var1.posY)) <= var2;
   }

   @Override
   public void onToggle() {
      this.fireDelayTicks = 0;
      this.hashMap_2.clear();
      entityLivingBase = null;
   }

   public boolean isEntityLivingBase(EntityLivingBase var1, String var2) {
      List var4 = mc.theWorld.getEntitiesWithinAABBExcludingEntity(var1, var1.getEntityBoundingBox());
      if (!var4.isEmpty()) {
         for (Entity var6 : client.util.DecompilerRuntime.<Entity>asIterable(var4)) {
            if (var6 instanceof EntityArmorStand) {
               String var7 = var6.getDisplayName().getUnformattedText();
               if (var7.contains(var2)) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @EventSubscribe(
      x = {GameTickEvent.class, Render3DEvent.class, RenderGuiEvent.class, EntityRenderEvent.class, PacketEvent.class, RenderGuiOverlayEvent.class}
   )
   @Override
   public void onEvent(Event var1) {
      if (var1 instanceof RenderGuiEvent) {
         RenderGuiEvent var3 = (RenderGuiEvent)var1.getEvent();
         if ((Boolean)this.showFov.getValue()) {
            float var4 = mc.gameSettings.fovSetting;
            if (Config.isDynamicFov()) {
               var4 *= mc.entityRenderer.fovModifierHandPrev
                  + (mc.entityRenderer.fovModifierHand - mc.entityRenderer.fovModifierHandPrev) * mc.timer.renderPartialTicks;
            }

            if (Config.zoomActive) {
               var4 /= 4.0F;
            }

            float var5 = ((Number)this.fov.getValue()).floatValue();
            double var6 = var3.getScaledResolution().getScaledWidth_double();
            double var8 = var3.getScaledResolution().getScaledHeight_double();
            float var10 = (float)(Math.tan(Math.toRadians(var5 / 2.0F)) * 0.05F / (Math.tan(Math.toRadians(var4 / 2.0F)) * 0.05F));
            double var11 = var6 / 2.0 * var10;
            RenderUtil.drawCircleOutline((float)var6 / 2.0F, (float)var8 / 2.0F, (float)var11, 12, ColorPalette.colorRGBA_7.toArgb());
         }

         if ((Boolean)this.hud.getValue()) {
            int var33 = (int)mc.thePlayer.getHealth() * 5;
            int var43 = 0;
            ScaledResolution var53 = new ScaledResolution(mc);
            TTFFontRenderer var7 = Client.tTFFontRendererArray[0];
            if (this.hasWeapon()) {
               var43 = mc.thePlayer.getCurrentEquippedItem().stackSize;
               if (this.isReloading() && mc.thePlayer.getCurrentEquippedItem().stackSize == 1) {
                  var43 = 0;
               }

               var7.drawStringWithOutline(
                  var43 + "/" + (mc.thePlayer.experienceLevel - var43),
                  var53.getScaledWidth() / 2.0 - 15.0 - (int)var7.getStringWidth("30/30"),
                  var53.getScaledHeight_double() / 2.0 - 0.5,
                  -1,
                  ColorUtil.grayscale(0, 200)
               );
            }

            var7.drawStringWithOutline(
               var33 + "HP", var53.getScaledWidth() / 2.0 + 15.0, var53.getScaledHeight_double() / 2.0 - 0.5, -1, ColorUtil.grayscale(0, 200)
            );
            if (this.isReloading() && var43 == 0 && mc.thePlayer.experienceLevel <= 0) {
               var7.drawStringWithOutline(
                  "No Ammo",
                  var53.getScaledWidth() / 2.0 - (int)var7.getStringWidth("No Ammo") / 2,
                  var53.getScaledHeight_double() / 2.0 + 15.0,
                  ColorUtil.toArgb(255, 122, 122),
                  ColorUtil.grayscale(0, 200)
               );
            } else if (this.isReloading()) {
               var7.drawStringWithOutline(
                  "Reloading",
                  var53.getScaledWidth() / 2.0 - (int)var7.getStringWidth("Reloading") / 2,
                  var53.getScaledHeight_double() / 2.0 + 15.0,
                  ColorUtil.toArgb(91, 255, 51),
                  ColorUtil.grayscale(0, 200)
               );
            }
         }
      }

      if (mc.thePlayer != null && mc.theWorld != null && HypixelUtil.isScoreboardTitleContaining("ZOMBIES")) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var27 = (PacketEvent)var1.getEvent();
            if (var27.getPacket() instanceof S02PacketChat var44 && var44.getChatComponent().getFormattedText().startsWith("§r§6+")) {
               var1.setCancelled(true);
            }
         }

         if (var1 instanceof RenderGuiOverlayEvent) {
            RenderGuiOverlayEvent var28 = (RenderGuiOverlayEvent)var1.getEvent();
            byte var35 = 0;
            byte var45 = 0;
            if (!HypixelUtil.isScoreboardLineContaining("Waiting")
               && !HypixelUtil.isGameStarting()
               && (mc.currentScreen instanceof GuiChat || mc.currentScreen instanceof GuiInventory)) {
               ArrayList var54 = new ArrayList();

               for (Entity var70 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                  if (var70 instanceof EntityArmorStand && var70.hasCustomName()) {
                     String var9 = var70.getDisplayName().getFormattedText();
                     if (!var9.equals("Armor Stand")
                        && (!var9.contains("§6Gold") || !var9.contains("§eGold"))
                        && !var9.startsWith("§7§o")
                        && (var9.startsWith("§9") || var9.startsWith("§a") || var9.startsWith("§5") || var9.contains("Switch") || var9.contains("Vending"))) {
                        List var91 = mc.theWorld.getEntitiesWithinAABBExcludingEntity(var70, var70.getEntityBoundingBox());
                        if (!var91.isEmpty()) {
                           EntityArmorStand var98 = null;

                           for (Entity var13 : client.util.DecompilerRuntime.<Entity>asIterable(var91)) {
                              String var14 = var13.getDisplayName().getFormattedText();
                              if (var13 instanceof EntityArmorStand
                                 && !var14.equals("Armor Stand")
                                 && !var14.toLowerCase().contains("max ammo")
                                 && (var14.contains("Gold") && !var14.contains("Digger") || var14.contains("CLICK") || var14.contains("rolling"))) {
                                 var98 = (EntityArmorStand)var13;
                                 break;
                              }
                           }

                           if (var98 != null) {
                              var54.add((EntityArmorStand)var70);
                              var45 += 20;
                           }
                        }
                     }
                  }
               }

               boolean var62 = Mouse.isButtonDown(0);
               int var71 = var28.getScaledResolution().getScaledWidth();
               int var81 = var28.getScaledResolution().getScaledHeight();
               int var92 = Mouse.getX() * var71 / mc.displayWidth;
               int var99 = var81 - Mouse.getY() * var81 / mc.displayHeight - 1;

               for (EntityArmorStand var110 : client.util.DecompilerRuntime.<EntityArmorStand>asIterable(var54)) {
                  if (var110.hasCustomName()) {
                     List var112 = mc.theWorld.getEntitiesWithinAABBExcludingEntity(var110, var110.getEntityBoundingBox());
                     if (!var112.isEmpty()) {
                        EntityArmorStand var15 = null;

                        for (Entity var17 : client.util.DecompilerRuntime.<Entity>asIterable(var112)) {
                           String var18 = var17.getDisplayName().getFormattedText();
                           if (var17 instanceof EntityArmorStand
                              && !var18.equals("Armor Stand")
                              && !var18.toLowerCase().contains("max ammo")
                              && (var18.contains("Gold") && !var18.contains("Digger") || var18.contains("CLICK") || var18.contains("rolling"))) {
                              var15 = (EntityArmorStand)var17;
                              break;
                           }
                        }

                        if (var15 != null) {
                           boolean var117 = var92 >= 2
                              && var92 <= mc.fontRendererObj.getStringWidthCached(var110.getDisplayName().getFormattedText()) + 4
                              && var99 >= var28.getScaledResolution().getScaledHeight() / 2 - var45 / 2 + var35
                              && var99 <= var28.getScaledResolution().getScaledHeight() / 2 - var45 / 2 + var35 + 18;
                           boolean var119 = var117 && var62 && Display.isActive();
                           if (var119) {
                              double var121 = -0.3500000014901161;
                              double var20 = 0.3500000014901161;
                              double var22 = MathHelper.clampDouble(var121 + (var20 - var121) * Math.random(), var121, var20);
                              double var24 = MathHelper.clampDouble(var121 + (var20 - var121) * Math.random(), var121, var20);
                              boolean var26 = Math.random() > 0.5;
                              if (this.timer_2.matches(300L)) {
                                 PacketUtil.processPacket(
                                    new C02PacketUseEntity(var110, new Vec3(var26 ? var20 : var22, 1.2240914184605316, var26 ? var24 : var121))
                                 );
                              }

                              this.timer_2.reset();
                           }

                           GlStateManager.pushMatrix();
                           GlStateManager.translate(2.0F, var28.getScaledResolution().getScaledHeight() / 2 - var45 / 2 + var35, 0.0F);
                           RenderUtil.drawBorderedRect(
                              0.0,
                              0.0,
                              mc.fontRendererObj.getStringWidthCached(var110.getDisplayName().getFormattedText()) + 4,
                              18.0,
                              1.0,
                              ColorUtil.grayscale(0, 150),
                              var119 ? ColorUtil.grayscale(130, 150) : (var117 ? ColorUtil.grayscale(190, 150) : ColorUtil.grayscale(0, 150))
                           );
                           mc.fontRendererObj.drawStringWithShadow(var110.getDisplayName().getFormattedText(), 2.0, 2.0, -1);
                           GlStateManager.scale(0.5, 0.5, 0.5);
                           mc.fontRendererObj.drawStringWithShadow(var15.getDisplayName().getFormattedText(), 4.0, 24.0, -1);
                           GlStateManager.popMatrix();
                           var35 += 20;
                        }
                     }
                  }
               }
            }
         }

         if (var1 instanceof RenderGuiEvent) {
            RenderGuiEvent var29 = (RenderGuiEvent)var1.getEvent();
            if ((Boolean)this.autoRevive.getValue()) {
               for (Entry var46 : client.util.DecompilerRuntime.<Entry>asIterable(this.hashMap.entrySet())) {
                  if (mc.theWorld.getLoadedEntityList().contains(var46.getKey())) {
                     boolean var55 = false;

                     for (Entity var72 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                        if (var72 instanceof EntityPlayer
                           && var72.isSneaking()
                           && !var72.isInvisible()
                           && var72.getDistanceToEntity((Entity)var46.getKey()) < 2.5) {
                           var55 = true;
                        }
                     }

                     ScaledResolution var64 = var29.getScaledResolution();
                     ProjectedPoint var73 = (ProjectedPoint)var46.getValue();
                     GlStateManager.pushMatrix();
                     GlStateManager.enableAlpha();
                     GlStateManager.enableBlend();
                     mc.getTextureManager().bindTexture(this.resource);
                     GL11.glTexParameteri(3553, 10241, 9729);
                     GL11.glTexParameteri(3553, 10240, 9729);
                     GlStateManager.translate(
                        var73.getRenderPoint().valArray[0] / var64.getScaleFactor(), var73.getRenderPoint().valArray[1] / var64.getScaleFactor(), 0.0
                     );
                     double var82 = var73.getVal() / 25.0;
                     RenderUtil.applyColor(var55 ? ColorUtil.grayscale(255) : ColorUtil.toArgb(255, (int)(200.0 * var82), 0));
                     GlStateManager.scale(0.4, 0.4, 0.4);
                     RenderUtil.drawTextureRect(-32.0, -64.0, 0.0F, 0.0F, 64.0, 64.0, 64.0F, 64.0F);
                     GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
                     GlStateManager.disableBlend();
                     GlStateManager.disableAlpha();
                     GlStateManager.popMatrix();
                  }
               }
            }
         }

         if (var1 instanceof EntityRenderEvent) {
            EntityRenderEvent var30 = (EntityRenderEvent)var1.getEvent();
            if (var30.getEntity() instanceof EntityArmorStand) {
               String var37 = var30.getEntity().getDisplayName().getFormattedText();
               if (var37.contains("§c") && var37.contains(".") && var37.endsWith("s§r")) {
                  EntityArmorStand var47 = (EntityArmorStand)var30.getEntity();
                  double var56 = Double.parseDouble(StringUtils.stripControlCodes(var37).replace("s", ""));
                  RenderPoint var74 = null;
                  if (this.hashMap.containsKey(var47)) {
                     ProjectedPoint var83 = (ProjectedPoint)this.hashMap.get(var47);
                     var74 = var83.getRenderPoint();
                     var83.setVal(var56);
                  } else if (var56 > 15.0) {
                     var74 = new RenderPoint(new double[3]);
                     this.hashMap.put(var47, new ProjectedPoint(this, var56, var74));
                  }

                  if (var74 == null) {
                     return;
                  }

                  float var84 = mc.timer.renderPartialTicks;
                  double var93 = var47.lastTickPosX + (var47.posX - var47.lastTickPosX) * var84 - mc.getRenderManager().viewerPosX;
                  double var106 = var47.lastTickPosY + (var47.posY - var47.lastTickPosY) * var84 - mc.getRenderManager().viewerPosY;
                  double var113 = var47.lastTickPosZ + (var47.posZ - var47.lastTickPosZ) * var84 - mc.getRenderManager().viewerPosZ;
                  RenderUtil.projectToRenderPoint(var93, var106 + 1.5, var113, var74);
                  if (var74.valArray[0] == -1337.0 || var74.valArray[2] < 0.0 || var74.valArray[2] > 1.0) {
                     this.hashMap.remove(var47);
                  }
               }
            }
         }

         if (var1 instanceof Render3DEvent && (Boolean)this.showPrediction.getValue()) {
            Render3DEvent var31 = (Render3DEvent)var1.getEvent();

            for (Entity var48 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
               if (var48 instanceof EntityLivingBase var57 && this.isEntityLivingBase(var57) && this.hashMap_2.containsKey(var57)) {
                  double[] var65 = this.computeValArray(var57, ((Number)this.predTicks.getValue()).intValue(), ((Number)this.predScale.getValue()).floatValue());
                  GL11.glPushMatrix();
                  RenderUtil.begin3D();
                  mc.entityRenderer.setupCameraTransform(mc.timer.renderPartialTicks, 2);
                  double var75 = var57.prevPosX + (var57.posX - var57.prevPosX) * var31.partialTicks - RenderManager.P + var65[0];
                  double var94 = var57.prevPosY + (var57.posY - var57.prevPosY) * var31.partialTicks - RenderManager.g + var65[1];
                  double var107 = var57.prevPosZ + (var57.posZ - var57.prevPosZ) * var31.partialTicks - RenderManager.m + var65[2];
                  GlStateManager.translate(var75, var94, var107);
                  float var114 = var57.getCollisionBorderSize();
                  AxisAlignedBB var115 = var57.getEntityBoundingBox().p(var114, var114, var114);
                  AxisAlignedBB var118 = new AxisAlignedBB(
                     var115.minX - var57.posX + 0.2,
                     var115.minY + var57.getEyeHeight() - 0.2 - var57.posY,
                     var115.minZ - var57.posZ + 0.2,
                     var115.maxX - var57.posX - 0.2,
                     var115.minY + var57.getEyeHeight() + 0.2 - var57.posY,
                     var115.maxZ - var57.posZ - 0.2
                  );
                  RenderUtil.applyColor(
                     var57 == entityLivingBase
                        ? ColorUtil.toArgb(41, 255, 41, 200)
                        : (this.isEntity(var57) ? ColorUtil.toArgb(255, 255, 255, 150) : ColorUtil.toArgb(255, 255, 41, 150))
                  );
                  RenderUtil.drawFilledBox(var118);
                  RenderUtil.end3D();
                  GL11.glPopMatrix();
               }
            }
         }

         if (var1 instanceof GameTickEvent var32) {
            if (var32.isPreTick()) {
               this.fireDelayTicks++;

               for (Entity var49 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                  if (var49 instanceof EntityLivingBase var58) {
                     if (this.isEntityLivingBase(var58) && var58.ticksExisted > 5) {
                        double var66 = var58.posX - var58.lastTickPosX;
                        double var85 = var58.posZ - var58.lastTickPosZ;
                        if (Math.hypot(var66, var85) < 3.0) {
                           this.hashMap_2.putIfAbsent(var58, new MouseSmoothing(this, var66, var85));
                           if (this.hashMap_2.containsKey(var58)) {
                              ((MouseSmoothing)this.hashMap_2.get(var58)).addMovement(var66, var85, mc.thePlayer.ticksExisted);
                           }
                        }
                     } else {
                        this.hashMap_2.remove(var58);
                     }
                  }
               }

               if ((Boolean)this.autoRevive.getValue() && !mc.thePlayer.isInvisible()) {
                  boolean var40 = false;

                  for (Entry var59 : client.util.DecompilerRuntime.<Entry>asIterable(this.hashMap.entrySet())) {
                     if (mc.theWorld.getLoadedEntityList().contains(var59.getKey())) {
                        EntityArmorStand var67 = (EntityArmorStand)var59.getKey();
                        if (mc.thePlayer.getDistanceToEntity(var67) < 2.5) {
                           KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), true);
                           KeyBinding.onTick(mc.gameSettings.keyBindSneak.getKeyCode());
                           var40 = true;
                        }
                     }
                  }

                  if (!var40 && mc.thePlayer.isSneaking() && !Keyboard.isKeyDown(mc.gameSettings.keyBindSneak.getKeyCode())) {
                     KeyBinding.setKeyBindState(mc.gameSettings.keyBindSneak.getKeyCode(), false);
                     KeyBinding.onTick(mc.gameSettings.keyBindSneak.getKeyCode());
                  }
               }

               if ((Boolean)this.autoHeal.getValue()) {
                  float var41 = ((Number)this.health.getValue()).floatValue();
                  float var51 = var41 / 20.0F;
                  boolean var60 = mc.thePlayer.getMaxHealth() == 20.0F
                     ? mc.thePlayer.getHealth() <= var41
                     : mc.thePlayer.getHealth() / mc.thePlayer.getMaxHealth() <= var51;
                  if (var60 && this.timer.matches(350L)) {
                     byte var68 = 4;
                     ItemStack var76 = mc.thePlayer.inventoryContainer.getSlot(36 + var68).getStack();
                     if (var76 != null && Item.getIdFromItem(var76.getItem()) == Item.getIdFromItem(Items.golden_apple)) {
                        int var86 = mc.thePlayer.inventory.currentItem;
                        mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var68));
                        mc.getNetHandler().addToSendQueue(new C08PacketPlayerBlockPlacement(mc.thePlayer.inventory.getCurrentItem()));
                        mc.getNetHandler().addToSendQueue(new C09PacketHeldItemChange(mc.thePlayer.inventory.currentItem = var86));
                        this.timer.reset();
                     }
                  }
               }
            }

            boolean var42 = this.aimbotMode.getText_2().equals("Auto Fire")
               || this.aimbotMode.getText_2().equals("On Held") && mc.gameSettings.keyBindUseItem.L();
            if (!this.hasWeapon() || !var42) {
               entityLivingBase = null;
            } else if (var32.isPreTick()) {
               entityLivingBase = null;
               double var52 = Double.NEGATIVE_INFINITY;
               Vec3 var69 = null;

               for (Entity var87 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.getLoadedEntityList())) {
                  Vec3 var100;
                  if (var87 instanceof EntityLivingBase var95
                     && this.isEntityLivingBase(var95)
                     && var95.ticksExisted > 5
                     && this.isEntity(var95)
                     && (var100 = this.getVec3ForEntityLivingBase(var95)) != null) {
                     if (entityLivingBase == null) {
                        entityLivingBase = var95;
                        var69 = var100;
                        var52 = this.getDoubleForEntityLivingBase(var95);
                     } else if (this.getDoubleForEntityLivingBase(var95) > var52) {
                        entityLivingBase = var95;
                        var69 = var100;
                        var52 = this.getDoubleForEntityLivingBase(var95);
                     }
                  }
               }

               for (Object var101 : this.hashMap_2.keySet().toArray()) {
                  EntityLivingBase var108 = (EntityLivingBase)var101;
                  if (!mc.theWorld.getLoadedEntityList().contains(var108)) {
                     this.hashMap_2.remove(var108);
                  }
               }

               for (Object var102 : this.hashMap.keySet().toArray()) {
                  EntityArmorStand var109 = (EntityArmorStand)var102;
                  if (!mc.theWorld.getLoadedEntityList().contains(var109)) {
                     this.hashMap.remove(var109);
                  }
               }

               if (entityLivingBase != null && var69 != null) {
                  double[] var80 = this.computeValArray(
                     entityLivingBase, ((Number)this.predTicks.getValue()).intValue(), ((Number)this.predScale.getValue()).floatValue()
                  );
                  double var90 = 0.0;
                  if (entityLivingBase instanceof EntityZombie var103 && var103.isChild()) {
                     var90 = entityLivingBase.getEyeHeight() / 2.0F;
                  }

                  double var104 = var69.xCoord - mc.thePlayer.posX;
                  double var111 = var69.yCoord - var90 - (mc.thePlayer.posY + mc.thePlayer.getEyeHeight());
                  double var116 = var69.zCoord - mc.thePlayer.posZ;
                  float var120 = RotationUtil.getYawDeltaTo(entityLivingBase.posX + var80[0], entityLivingBase.posZ + var80[2]);
                  double var122 = Math.hypot(var104, var116);
                  float var123 = (float)(-(Math.atan2(var111, var122) * 180.0 / Math.PI));
                  Client.silentRotationHandler.setRotation(new float[]{mc.thePlayer.rotationYaw + var120, MathHelper.clamp_float(var123, -90.0F, 90.0F)});
                  if (!(Boolean)this.silent.getValue()) {
                     mc.thePlayer.rotationYaw = Client.silentRotationHandler.amountArray[0];
                     mc.thePlayer.rotationPitch = Client.silentRotationHandler.amountArray[1];
                  }
               }
            } else if (entityLivingBase != null
               && this.aimbotMode.getText_2().equals("Auto Fire")
               && this.fireDelayTicks >= ((Number)this.delay.getValue()).intValue()
               && this.hasWeapon()
               && !this.isReloading()) {
               mc.playerController.sendUseItemWithEvent(mc.thePlayer, mc.theWorld, mc.thePlayer.inventory.getCurrentItem());
               this.fireDelayTicks = 0;
            }
         }
      } else {
         if (!this.hashMap_2.isEmpty()) {
            this.hashMap_2.clear();
         }

         if (!this.hashMap.isEmpty()) {
            this.hashMap.clear();
         }
      }
   }

   public boolean isEntityLivingBase(EntityLivingBase var1) {
      return var1 instanceof IAnimals
         && !(var1 instanceof EntityVillager)
         && (!(var1 instanceof EntityWither) || !var1.isInvisible())
         && var1.getHealth() > 0.0F;
   }

   public boolean hasWeapon() {
      return mc.thePlayer.inventory.getCurrentItem() != null && mc.thePlayer.inventory.getCurrentItem().isItemStackDamageable();
   }

   public boolean isReloading() {
      return mc.thePlayer.inventory.getCurrentItem() != null && mc.thePlayer.inventory.getCurrentItem().isItemDamaged();
   }

   public int getHeldItemId() {
      return mc.thePlayer.inventory.getCurrentItem() == null ? -1 : Item.getIdFromItem(mc.thePlayer.inventory.getCurrentItem().getItem());
   }

   public Vec3 getVec3ForEntityLivingBase(EntityLivingBase var1) {
      double[] var3 = this.computeValArray(var1, ((Number)this.predTicks.getValue()).intValue(), ((Number)this.predScale.getValue()).floatValue());
      double var4 = var1.posX + var3[0];
      double var6 = var1.posY + var3[1];
      double var8 = var1.posZ + var3[2];
      ArrayList var10 = new ArrayList();
      boolean var11 = this.modeSetting.getText_2().contains("Hitscan");
      if (var11 || this.modeSetting.getText_2().equals("Head")) {
         AxisAlignedBB var12 = var1.getEntityBoundingBox();
         var10.add(new Vec3(var4, var6 + var1.getEyeHeight(), var8));
      }

      if (var11 || this.modeSetting.getText_2().equals("Chest")) {
         var10.add(new Vec3(var4, var6 + var1.getEyeHeight() / 2.0F, var8));
      }

      if (var11 || this.modeSetting.getText_2().equals("Leg")) {
         var10.add(new Vec3(var4, var6 + var1.getEyeHeight() / 3.0F, var8));
      }

      for (Vec3 var13 : client.util.DecompilerRuntime.<Vec3>asIterable(var10)) {
         if (this.isVec3(var13)) {
            return var13;
         }
      }

      return null;
   }

   public boolean isVec3(Vec3 var1) {
      return mc.theWorld.r(new Vec3(mc.thePlayer.posX, mc.thePlayer.posY + mc.thePlayer.getEyeHeight(), mc.thePlayer.posZ), var1, this.blockArray) == null;
   }

   public double getDoubleForEntityLivingBase(EntityLivingBase var1) {
      double var3 = -mc.thePlayer.getDistanceToEntity(var1);
      var3 -= var1.getDistanceToEntity(mc.thePlayer) / 5.0F;
      switch (this.modeSetting_2.getText_2()) {
         case "Max Health":
            if (var1 instanceof EntityGiantZombie) {
               var3 += 200.0;
            }

            var3 += var1.getMaxHealth() / 5.0F;
            break;
         case "Lowest Health":
            var3 -= var1.getHealth() / 5.0F;
            break;
         case "FOV":
            var3 -= Math.hypot(RotationUtil.getYawDeltaTo(var1.posX, var1.posZ), RotationUtil.getPitchDeltaTo(var1, var1.posY));
      }

      return var3;
   }

   public double[] computeValArray(EntityLivingBase var1, int var2, double var3) {
      if (this.hashMap_2.containsKey(var1) && (var1.lastTickPosX != var1.posX || var1.lastTickPosZ != var1.posZ || var1.lastTickPosY != var1.posY)) {
         MouseSmoothing var6 = (MouseSmoothing)this.hashMap_2.get(var1);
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
            var25 -= 0.08;
            var25 *= 0.98F;
            var10 = var25;
         }

         return new double[]{var14 * var3, var16, var18 * var3};
      } else {
         return this.valArray;
      }
   }
}
