package exhibition.module.impl.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.event.PacketEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.module.data.ItemList;
import client.util.BlockList;
import client.util.Setting;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;

public class FastPlace extends Module {
   public static final String TICKDELAY = "TICKDELAY";
   public static final String ACTIVATIONMS = "ACTIVATIONMS";
   public static final String BLOCKSONLY = "BLOCKSONLY";
   public static final String PITCHCHECK = "PITCHCHECK";
   public static final String HELDBLACKLIST = "HELDBLACKLIST";
   public static final String HELDITEMS = "HELDITEMS";
   public static final String BLOCKBLACKLISTTOGGLE = "BLOCKBLACKLISTTOGGLE";
   public static final String BLOCKBLACKLIST = "BLOCKBLACKLIST";
   public long holdStartTime;
   public final ItemList itemList = new ItemList(new ArrayList());
   public final BlockList blockList = new BlockList(new ArrayList());

   public FastPlace(ModuleInfo var1) {
      super(var1);
      this.settingMap.put("TICKDELAY", new Setting("Delay", 1, "Tick delay (0 = instant).", (double)1.0F, (double)0.0F, (double)3.0F));
      this.settingMap.put("ACTIVATIONMS", new Setting("Activation ms", 0, "Min hold time in ms before fast place applies.", (double)5.0F, (double)0.0F, (double)100.0F));
      this.settingMap.put("BLOCKSONLY", new Setting("Blocks", true, "Only while holding placeable blocks."));
      this.settingMap.put("PITCHCHECK", new Setting("Pitch", false, "Require pitch >= 70."));
      this.settingMap.put("HELDBLACKLIST", new Setting("Held Blacklist", false, "Disable when holding listed items."));
      this.settingMap.put("HELDITEMS", new Setting("Held Items", this.itemList, "Items for held blacklist (command: settings FastPlace HELDITEMS add)."));
      this.settingMap.put("BLOCKBLACKLISTTOGGLE", new Setting("Block Blacklists", false, "Disable when aiming at listed blocks."));
      this.settingMap.put("BLOCKBLACKLIST", new Setting("Block_blacklist", this.blockList, "Blocks for aim blacklist."));
   }

   public void onDisable() {
      this.holdStartTime = 0L;
   }

   @EventSubscribe(
      x = {GameTickEvent.class, PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof GameTickEvent) {
            GameTickEvent var7 = (GameTickEvent)var1;
            if (var7.isPreTick()) {
               if (!mc.inGameHasFocus) {
                  this.holdStartTime = 0L;
               } else if (!this.isActivationKeyDown()) {
                  this.holdStartTime = 0L;
               } else {
                  long var8 = System.currentTimeMillis();
                  if (this.holdStartTime == 0L) {
                     this.holdStartTime = var8;
                  }

                  if (this.matches(var8, true)) {
                     int var6 = ((Number)((Setting)this.settingMap.get("TICKDELAY")).getValue()).intValue();
                     if (var6 == 0) {
                        mc.rightClickDelayTimer = 0;
                     } else if (mc.rightClickDelayTimer > var6) {
                        mc.rightClickDelayTimer = var6;
                     }

                  }
               }
            }
         } else {
            if (var1 instanceof PacketEvent) {
               PacketEvent var3 = (PacketEvent)var1;
               if (!var3.isOutbound() || var3.isCancelled()) {
                  return;
               }

               if (!(var3.getPacket() instanceof C08PacketPlayerBlockPlacement)) {
                  return;
               }

               C08PacketPlayerBlockPlacement var4 = (C08PacketPlayerBlockPlacement)var3.getPacket();
               if (var4.getPlacedBlockDirection() != 255) {
                  return;
               }

               ItemStack var5 = var4.getStack();
               if (var5 == null || !(var5.getItem() instanceof ItemBlock)) {
                  return;
               }

               if (!this.matches(System.currentTimeMillis(), true)) {
                  return;
               }

               if (Math.random() < 0.7) {
                  var3.setCancelled(true);
               }
            }

         }
      }
   }

   public boolean isBlockBlacklisted() {
      if (!(Boolean)((Setting)this.settingMap.get("BLOCKBLACKLISTTOGGLE")).getValue()) {
         return false;
      } else if (mc.objectMouseOver != null && mc.objectMouseOver.typeOfHit == MovingObjectPosition$MovingObjectType.BLOCK) {
         BlockPos var1 = mc.objectMouseOver.getBlockPos();
         if (var1 == null) {
            return false;
         } else {
            IBlockState var2 = mc.theWorld.getBlockState(var1);
            Block var3 = var2.getBlock();
            return var3 != null && this.blockList.isBlock(var3);
         }
      } else {
         return false;
      }
   }

   public boolean isActivationKeyDown() {
      return mc.gameSettings.keyBindUseItem.isKeyDown() || mc.thePlayer.isUsingItem();
   }

   public boolean matches(long var1, boolean var3) {
      if ((Boolean)((Setting)this.settingMap.get("BLOCKSONLY")).getValue()) {
         ItemStack var4 = mc.thePlayer.getHeldItem();
         if (var4 == null || !(var4.getItem() instanceof ItemBlock)) {
            return false;
         }
      }

      if ((Boolean)((Setting)this.settingMap.get("PITCHCHECK")).getValue() && mc.thePlayer.rotationPitch < 70.0F) {
         return false;
      } else if ((Boolean)((Setting)this.settingMap.get("HELDBLACKLIST")).getValue() && this.itemList.isItemStack(mc.thePlayer.getHeldItem())) {
         return false;
      } else if (this.isBlockBlacklisted()) {
         return false;
      } else {
         return !var3 || var1 - this.holdStartTime >= ((Number)((Setting)this.settingMap.get("ACTIVATIONMS")).getValue()).longValue();
      }
   }
}
