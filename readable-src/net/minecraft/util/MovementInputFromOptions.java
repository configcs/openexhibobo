package net.minecraft.util;

import client.event.EventBus;
import client.event.MovementInputEvent;
import client.gui.click.component.StringSettingField;
import client.gui.component.CategoryButton;
import client.gui.component.ConfigTextBox;
import client.module.movement.Scaffold;
import client.module.player.ViaVersionFix;
import client.util.ProtocolVersionUtil;
import client.util.Vec2f;
import exhibition.Client;
import exhibition.gui.click.ClickGui;
import exhibition.module.impl.player.InventoryWalk;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiChat;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.settings.GameSettings;
import org.lwjgl.input.Keyboard;

public class MovementInputFromOptions extends MovementInput {
   public final GameSettings gameSettings;

   public MovementInputFromOptions(GameSettings var1) {
      this.gameSettings = var1;
   }

   public void updatePlayerMoveState() {
      InventoryWalk var2 = (InventoryWalk)Client.getModuleManager().getObjectForClass(InventoryWalk.class);
      boolean var3 = false;

      for(CategoryButton var5 : client.util.DecompilerRuntime.<CategoryButton>asIterable(Client.getClickGui().panel.arrayList)) {
         for(StringSettingField var7 : client.util.DecompilerRuntime.<StringSettingField>asIterable(var5.categoryPanel.arrayList_8)) {
            if (var7.isTyping || var7.isFocused) {
               var3 = true;
            }
         }

         if (var5.categoryPanel.configTextBox != null) {
            ConfigTextBox var12 = var5.categoryPanel.configTextBox;
            if (var12.isTyping || var12.isFocused) {
               var3 = true;
            }
         }
      }

      if (Minecraft.getMinecraft().currentScreen instanceof GuiChest && !(Boolean)var2.chest.getValue()) {
         var3 = true;
      }

      boolean var9 = var2.isEnabled() || Minecraft.getMinecraft().currentScreen instanceof ClickGui;
      if (var9 && !var3 && !(Minecraft.getMinecraft().currentScreen instanceof GuiChat)) {
         this.moveStrafe = 0.0F;
         this.moveForward = 0.0F;
         if (Keyboard.isKeyDown(this.gameSettings.keyBindForward.getKeyCode())) {
            ++this.moveForward;
         }

         if (Keyboard.isKeyDown(this.gameSettings.keyBindBack.getKeyCode())) {
            --this.moveForward;
         }

         if (Keyboard.isKeyDown(this.gameSettings.keyBindLeft.getKeyCode())) {
            ++this.moveStrafe;
         }

         if (Keyboard.isKeyDown(this.gameSettings.keyBindRight.getKeyCode())) {
            --this.moveStrafe;
         }

         boolean var11 = this.sneak;
         this.jump = Keyboard.isKeyDown(this.gameSettings.keyBindJump.getKeyCode());
         this.sneak = !Client.getModuleManager().isClass(Scaffold.class) && this.gameSettings.keyBindSneak.isKeyDown();
         this.B = 0.3;
         MovementInputEvent var14 = (MovementInputEvent)EventBus.getEventForClass(MovementInputEvent.class);
         var14.fire(this.moveForward, this.moveStrafe, this.jump, this.sneak, 0.3);
         this.B = var14.getVal();
         this.moveForward = var14.getAmount();
         this.moveStrafe = var14.getAmount_2();
         this.jump = var14.isJump();
         this.sneak = var14.isSneak();
         if ((Boolean)ViaVersionFix.INSTANCE.prediction.getValue()) {
            label175: {
               if (ViaVersionFix.isWaterPrediction() && !this.sneak) {
                  this.moveStrafe = (float)((double)this.moveStrafe * this.B);
                  this.moveForward = (float)((double)this.moveForward * this.B);
               }

               if (ProtocolVersionUtil.isAtLeast1_14()) {
                  if (ProtocolVersionUtil.isAtLeast1_15()) {
                     if (!var11) {
                        break label175;
                     }
                  } else if (!this.sneak && !var11) {
                     break label175;
                  }
               } else if (!this.sneak) {
                  break label175;
               }

               this.moveStrafe = (float)((double)this.moveStrafe * this.B);
               this.moveForward = (float)((double)this.moveForward * this.B);
            }
         } else if (this.sneak) {
            this.moveStrafe = (float)((double)this.moveStrafe * 0.3);
            this.moveForward = (float)((double)this.moveForward * 0.3);
         }

         float var16 = q(this.moveForward);
         float var17 = q(this.moveStrafe);
         this.m = (new Vec2f(var17, var16)).getVec2f();
      } else {
         this.moveStrafe = 0.0F;
         this.moveForward = 0.0F;
         if (this.gameSettings.keyBindForward.isKeyDown()) {
            ++this.moveForward;
         }

         if (this.gameSettings.keyBindBack.isKeyDown()) {
            --this.moveForward;
         }

         if (this.gameSettings.keyBindLeft.isKeyDown()) {
            ++this.moveStrafe;
         }

         if (this.gameSettings.keyBindRight.isKeyDown()) {
            --this.moveStrafe;
         }

         boolean var10 = this.sneak;
         this.jump = this.gameSettings.keyBindJump.isKeyDown();
         this.sneak = !Client.getModuleManager().isClass(Scaffold.class) && this.gameSettings.keyBindSneak.isKeyDown();
         this.B = 0.3;
         MovementInputEvent var13 = (MovementInputEvent)EventBus.getEventForClass(MovementInputEvent.class);
         var13.fire(this.moveForward, this.moveStrafe, this.jump, this.sneak, 0.3);
         this.B = var13.getVal();
         this.moveForward = var13.getAmount();
         this.moveStrafe = var13.getAmount_2();
         this.jump = var13.isJump();
         this.sneak = var13.isSneak();
         if ((Boolean)ViaVersionFix.INSTANCE.prediction.getValue()) {
            label176: {
               if (ViaVersionFix.isWaterPrediction() && !this.sneak) {
                  this.moveStrafe = (float)((double)this.moveStrafe * this.B);
                  this.moveForward = (float)((double)this.moveForward * this.B);
               }

               if (ProtocolVersionUtil.isAtLeast1_14()) {
                  if (ProtocolVersionUtil.isAtLeast1_15()) {
                     if (!var10) {
                        break label176;
                     }
                  } else if (!this.sneak && !var10) {
                     break label176;
                  }
               } else if (!this.sneak) {
                  break label176;
               }

               this.moveStrafe = (float)((double)this.moveStrafe * this.B);
               this.moveForward = (float)((double)this.moveForward * this.B);
            }
         } else if (this.sneak) {
            this.moveStrafe = (float)((double)this.moveStrafe * 0.3);
            this.moveForward = (float)((double)this.moveForward * 0.3);
         }

         float var15 = q(this.moveForward);
         float var8 = q(this.moveStrafe);
         this.m = (new Vec2f(var8, var15)).getVec2f();
      }

   }

   public static float q(float var0) {
      if (var0 > 0.0F) {
         return 1.0F;
      } else {
         return var0 < 0.0F ? -1.0F : 0.0F;
      }
   }
}
