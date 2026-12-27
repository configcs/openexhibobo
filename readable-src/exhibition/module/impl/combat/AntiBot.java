package exhibition.module.impl.combat;

import client.event.AttackEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerMotionEvent;
import client.event.SpawnPlayerEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.ModeSetting;
import client.util.Setting;
import exhibition.Client;
import exhibition.management.ChatOutput;
import exhibition.util.TeamUtils;
import java.util.Iterator;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S0CPacketSpawnPlayer;
import net.minecraft.util.MathHelper;

public class AntiBot extends Module {
   public String modeSettingKey = "MODE";
   public String deadSettingKey = "DEAD";
   public static final long SENTINEL_ENTITY_ID = 8991611864941137708L;

   public AntiBot(ModuleInfo var1) {
      super(var1);
      this.settingMap.put(this.deadSettingKey, new Setting(this.deadSettingKey, true, "Removes dead bodies from the game."));
      this.settingMap.put(this.modeSettingKey, new Setting(this.modeSettingKey, new ModeSetting("Mode", "Hypixel", new String[]{"Hypixel", "Packet", "Mineplex", "Armor"}), "Check method for bots."));
   }

   public Category getCategory() {
      return Category.category_2;
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerMotionEvent.class, AttackEvent.class, SpawnPlayerEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         String var3 = ((ModeSetting)((Setting)this.settingMap.get(this.modeSettingKey)).getValue()).getText_2();
         this.setText(var3);
         if (var1 instanceof SpawnPlayerEvent) {
            SpawnPlayerEvent var4 = (SpawnPlayerEvent)var1.getEvent();
            if (var4.getEntityPlayer().getEntityId() == (int)SENTINEL_ENTITY_ID) {
               return;
            }
         }

         if (var1 instanceof PacketEvent) {
            PacketEvent var29 = (PacketEvent)var1;
            Packet var5 = var29.getPacket();
            if (var3.equalsIgnoreCase("Packet") && var5 instanceof S0CPacketSpawnPlayer) {
               S0CPacketSpawnPlayer var6 = (S0CPacketSpawnPlayer)var29.getPacket();
               double var7 = (double)var6.getX() / (double)32.0F;
               double var9 = (double)var6.getY() / (double)32.0F;
               double var11 = (double)var6.getZ() / (double)32.0F;
               double var13 = mc.thePlayer.posX;
               double var15 = mc.thePlayer.posY;
               double var17 = mc.thePlayer.posZ;
               double var19 = var13 - var7;
               double var21 = var15 - var9;
               double var23 = var17 - var11;
               float var25 = MathHelper.sqrt_double(var19 * var19 + var21 * var21 + var23 * var23);
               if (mc.thePlayer.ticksExisted > 50 && var25 <= 17.0F && var9 > mc.thePlayer.posY + (double)1.0F && mc.thePlayer.posX != var7 && mc.thePlayer.posY != var9 && mc.thePlayer.posZ != var11) {
                  var29.setCancelled(true);
               }
            }
         }

         if (var1 instanceof PlayerMotionEvent) {
            PlayerMotionEvent var30 = (PlayerMotionEvent)var1;
            if (var30.isPre() && (Boolean)((Setting)this.settingMap.get(this.deadSettingKey)).getValue()) {
               Iterator var31 = mc.theWorld.T().iterator();
               if (var31.hasNext()) {
                  Object var32 = var31.next();
                  if (!(var32 instanceof EntityPlayerSP)) {
                     EntityPlayer var33 = (EntityPlayer)var32;
                     if (var33.isPlayerSleeping() || var33.isDead) {
                        ChatOutput var10000 = ChatOutput.getInstance();
                        String var10001 = var33.getName();
                        String var10002 = String.valueOf(var33.isPlayerSleeping() ? "1" : 0);
                        String var26 = String.valueOf(var33.isDead ? "1" : 0);
                        String var27 = var10002;
                        String var28 = var10001;
                        var10000.print("Dead player cleared: " + var28 + " " + var27 + " " + var26);
                        mc.theWorld.removeEntity(var33);
                     }
                  }
               }
            }
         }

      }
   }

   public static boolean isEntity(Entity var0) {
      if (!Client.getModuleManager().isClass(AntiBot.class)) {
         return false;
      } else {
         AntiBot var1 = (AntiBot)((AntiBot)Client.getModuleManager().getObjectForClass(AntiBot.class)).getModule();
         if (var0 instanceof EntityPlayer) {
            String var2 = ((ModeSetting)((Setting)var1.settingMap.get("MODE")).getValue()).getText_2();
            if (var2.equalsIgnoreCase("Hypixel")) {
               return TeamUtils.isEntityPlayer((EntityPlayer)var0);
            }

            if (var2.equalsIgnoreCase("Mineplex")) {
               return ((EntityPlayer)var0).getHealth() >= 0.0F || ((EntityPlayer)var0).isPlayerSleeping();
            }

            if (var2.equalsIgnoreCase("Armor")) {
               EntityPlayer var3 = (EntityPlayer)var0;
               if (var3.inventory.armorInventory[0] == null && var3.inventory.armorInventory[1] == null && var3.inventory.armorInventory[2] == null && var3.inventory.armorInventory[3] == null) {
                  return true;
               }
            }
         }

         return false;
      }
   }
}
