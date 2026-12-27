package exhibition.gui.generators.gui;

import client.gui.altmanager.AltAccount;
import client.gui.altmanager.AltManager;
import exhibition.Client;
import exhibition.gui.altmanager.Alts;
import exhibition.gui.screen.PanoramaScreen;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public class AltGeneratorGUI extends PanoramaScreen {
   public GuiTextField guiTextField;
   public GuiTextField guiTextField_2;
   public GuiScreen screen;

   public AltGeneratorGUI(GuiScreen var1) {
      this.screen = var1;
   }

   public void actionPerformed(GuiButton var1) {
      switch (var1.id) {
         case 0:
            if (this.guiTextField.getText().equals("") || !this.guiTextField.getText().contains("-")) {
               this.guiTextField.setText("Invalid key!");
               return;
            }
            break;
         case 1:
            if (!this.guiTextField_2.getText().equals("") && this.guiTextField_2.getText().contains(":")) {
               String[] var2 = this.guiTextField_2.getText().split(":");
               AltManager.alts.add(new AltAccount(var2[0], var2[1]));
               this.guiTextField_2.setText("Added to alt manager!");

               try {
                  Client.getFileManager().getAltFileForClass(Alts.class).save();
               } catch (IOException var4) {
                  var4.printStackTrace();
               }
            }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      super.renderPanorama(var1, var2, var3);
      this.guiTextField.drawTextBox();
      this.guiTextField_2.drawTextBox();
      this.drawCenteredString(this.fontRendererObj, "Alt-Gen API Manager", this.width / 2, 20, -1);
      if (this.guiTextField.getText().isEmpty() && !this.guiTextField.isFocused()) {
         this.Q(this.mc.fontRendererObj, "API Key", this.width / 2 - 96, 66, -7829368);
      }

      if (this.guiTextField_2.getText().isEmpty() && !this.guiTextField_2.isFocused()) {
         this.Q(this.mc.fontRendererObj, "Alt Information", this.width / 2 - 96, 106, -7829368);
      }

      super.drawScreen(var1, var2, var3);
   }

   public void initGui() {
      super.initGui();
      Keyboard.enableRepeatEvents(true);
      this.buttonList.clear();
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 80, "Generate Alt"));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 80 + 22, "Add alt to manager"));
      this.guiTextField_2 = new GuiTextField(this.eventButton, this.mc.fontRendererObj, this.width / 2 - 100, 100, 200, 20);
      this.guiTextField = new GuiTextField(this.eventButton, this.mc.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
      this.guiTextField.setMaxStringLength(128);
      this.guiTextField_2.setMaxStringLength(128);
   }

   public void keyTyped(char var1, int var2) {
      if (var2 == 1) {
         this.mc.displayGuiScreen(this.screen);
      }

      this.guiTextField.textboxKeyTyped(var1, var2);
      this.guiTextField_2.textboxKeyTyped(var1, var2);
      if (var1 == '\t' && (this.guiTextField.isFocused() || this.guiTextField_2.isFocused())) {
         this.guiTextField.setFocused(!this.guiTextField.isFocused());
         this.guiTextField_2.setFocused(!this.guiTextField_2.isFocused());
      }

      if (var1 == '\r') {
         this.actionPerformed((GuiButton)this.buttonList.get(1));
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      try {
         super.mouseClicked(var1, var2, var3);
      } catch (IOException var5) {
         var5.printStackTrace();
      }

      this.guiTextField.mouseClicked(var1, var2, var3);
      this.guiTextField_2.mouseClicked(var1, var2, var3);
   }

   public void onGuiClosed() {
   }
}
