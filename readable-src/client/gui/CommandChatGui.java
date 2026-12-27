package client.gui;

import client.command.Command;
import client.gui.component.Component;
import client.util.ChatUtil;
import exhibition.Client;
import exhibition.management.command.CommandManager;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import org.lwjgl.input.Keyboard;

public class CommandChatGui extends Component {
   public GuiTextField guiTextField;
   public boolean inputConsumed;

   public CommandChatGui() {
      super((Object)null, (double)0.0F, (double)0.0F, (double)0.0F, (double)0.0F);
      this.guiTextField = new GuiTextField(-69, Client.fontRenderer, 0, 0, 0, 0);
   }

   public void render(int var1, int var2) {
      ScaledResolution var4 = new ScaledResolution(Minecraft.getMinecraft());
      this.guiTextField.xPosition = (int)(var4.getScaledWidth_double() / (double)4.0F);
      this.guiTextField.width = (int)(var4.getScaledWidth_double() / (double)2.0F);
      this.guiTextField.K = 2;
      this.guiTextField.d = 18;
      this.guiTextField.drawTextBox();
   }

   public void mouseClicked(int var1, int var2, int var3) {
      this.guiTextField.mouseClicked(var1, var2, var3);
   }

   public void mouseClickMove(int var1, int var2, int var3) {
   }

   public void mouseReleased(int var1, int var2, int var3) {
   }

   public void keyTyped(int var1, char var2) {
   }

   public boolean matches(int var1, char var2) {
      if (this.guiTextField.isFocused() && 1 == var1) {
         this.guiTextField.setText("");
         this.guiTextField.setFocused(false);
         return true;
      } else {
         if (!Keyboard.isKeyDown(42) && !Keyboard.isKeyDown(54) && 53 == var1) {
            this.guiTextField.setText("");
            this.guiTextField.setFocused(true);
         }

         if (28 == var1) {
            if (this.guiTextField.getText().equals("")) {
               return false;
            }

            String[] var4 = this.guiTextField.getText().split(" ");
            String var5 = var4[0].toLowerCase();
            Command var6 = (Command)CommandManager.hashMap.get(var5);
            if (var6 == null) {
               ChatUtil.sendClientMessage("§4[§cE§4]§7 Command \"" + var5 + "\" does not exist!");
               this.guiTextField.setText("");
               return false;
            }

            if (var4.length > 1) {
               String[] var7 = (String[])Arrays.copyOfRange(var4, 1, var4.length);
               var6.execute(var7);
            }

            var6.execute((String[])null);
            this.guiTextField.setText("");
         }

         if (this.guiTextField.isFocused()) {
            this.inputConsumed = false;
            this.guiTextField.textboxKeyTyped(var2, var1);
         }

         return false;
      }
   }
}
