package exhibition.gui.altmanager;

import client.gui.component.CustomTextField;
import exhibition.gui.screen.PanoramaScreen;
import java.io.IOException;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.EnumChatFormatting;

public class GuiRenameAlt extends PanoramaScreen {
   public final GuiAltManager guiAltManager;
   public GuiTextField guiTextField;
   public CustomTextField customTextField;
   public String statusText;

   public GuiRenameAlt(GuiAltManager var1) {
      String var10001 = String.valueOf(EnumChatFormatting.GRAY);
      this.statusText = var10001 + "Waiting...";
      this.guiAltManager = var1;
   }

   public void actionPerformed(GuiButton var1) {
      switch (var1.id) {
         case 0:
            this.guiAltManager.altAccount.setText(this.guiTextField.getText());
            this.guiAltManager.altAccount.setText_3(this.customTextField.getTextWithoutSpaces());
            this.statusText = "Edited!";
            break;
         case 1:
            this.mc.displayGuiScreen(this.guiAltManager);
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      this.renderPanorama(var1, var2, var3);
      this.drawCenteredString(this.fontRendererObj, "Edit Alt", this.width / 2, 10, -1);
      this.drawCenteredString(this.fontRendererObj, this.statusText, this.width / 2, 20, -1);
      this.guiTextField.drawTextBox();
      this.customTextField.drawTextBox();
      if (this.guiTextField.getText().isEmpty() && !this.guiTextField.isFocused()) {
         this.Q(this.mc.fontRendererObj, "New name", this.width / 2 - 96, 66, -7829368);
      }

      if (this.customTextField.getTextWithoutSpaces().isEmpty() && !this.customTextField.isFocused()) {
         this.Q(this.mc.fontRendererObj, "New password", this.width / 2 - 96, 106, -7829368);
      }

      super.drawScreen(var1, var2, var3);
   }

   public void initGui() {
      this.buttonList.add(new GuiButton(0, this.width / 2 - 100, this.height / 4 + 92 + 12, "Edit"));
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 116 + 12, "Cancel"));
      this.guiTextField = new GuiTextField(this.eventButton, this.mc.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
      this.customTextField = new CustomTextField(this.mc.fontRendererObj, this.width / 2 - 100, 100, 200, 20);
      super.initGui();
   }

   public void keyTyped(char var1, int var2) {
      this.guiTextField.textboxKeyTyped(var1, var2);
      this.customTextField.matches(var1, var2);
      if (var1 == '\t' && (this.guiTextField.isFocused() || this.customTextField.isFocused())) {
         this.guiTextField.setFocused(!this.guiTextField.isFocused());
         this.customTextField.setFocused(!this.customTextField.isFocused());
      }

      if (var1 == '\r') {
         this.actionPerformed((GuiButton)this.buttonList.get(0));
      }

   }

   public void mouseClicked(int var1, int var2, int var3) {
      try {
         super.mouseClicked(var1, var2, var3);
      } catch (IOException var5) {
         var5.printStackTrace();
      }

      this.guiTextField.mouseClicked(var1, var2, var3);
      this.customTextField.mouseClicked(var1, var2, var3);
   }
}
