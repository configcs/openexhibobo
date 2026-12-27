package exhibition.gui.generators.gui;

import client.gui.altmanager.AltAccount;
import client.gui.altmanager.AltManager;
import client.gui.altmanager.AltStatus;
import client.gui.altmanager.AlteningAlt;
import client.gui.component.PartiallyMaskedTextField;
import client.misc.StringPair;
import exhibition.Client;
import exhibition.gui.altmanager.Alts;
import exhibition.gui.generators.handlers.altening.AlteningGenHandler;
import exhibition.gui.generators.handlers.altening.workers.GenAltsThread;
import exhibition.gui.screen.PanoramaScreen;
import exhibition.management.notifications.NotificationManager;
import java.io.IOException;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import org.lwjgl.input.Keyboard;

public class AlteningGeneratorGUI extends PanoramaScreen {
   public GuiTextField guiTextField;
   public GuiTextField guiTextField_2;
   public GuiScreen screen;
   public AlteningAlt alteningAlt;
   public AlteningGenHandler alteningGenHandler;
   public StringPair stringPair;
   public GenAltsThread genAltsThread;
   public String statusText;
   public static final long ALT_LIFETIME_HOURS = 24L;

   public AlteningGeneratorGUI(GuiScreen var1) {
      this.screen = var1;
      this.alteningGenHandler = Client.alteningGenHandler;
      this.alteningAlt = Client.alteningGenHandler.getAlteningAlt();
      new Thread(this::lambda$new$0);
      this.statusText = "§7Idle...";
   }

   public void setText(String var1) {
      this.statusText = var1;
   }

   public void actionPerformed(GuiButton var1) {
      switch (var1.id) {
         case 0:
            String var3 = this.guiTextField.getText();
            if (var3.equals("") || !var3.startsWith("api-") || var3.length() != 18) {
               this.guiTextField.setText("Invalid Key");
               return;
            }

            if (this.alteningGenHandler.login(var3)) {
               if (this.alteningGenHandler.getAlteningAlt().isLimitReached()) {
                  this.guiTextField_2.setText("You have reached your daily limit!");
                  return;
               }

               if (this.alteningGenHandler.getAlteningAlt().hasValidLicense()) {
                  this.stringPair = this.alteningGenHandler.getStringPair();
                  if (this.stringPair == null) {
                     this.guiTextField_2.setText("Could not generate alt!");
                  }

                  this.guiTextField_2.setText("Username: " + this.stringPair.getText());
                  if (this.stringPair == null) {
                     break;
                  }

                  AltManager.alts.add(new AltAccount(this.stringPair.getText_2(), "password", this.stringPair.getText(), AltStatus.Unchecked, System.currentTimeMillis() + TimeUnit.HOURS.toMillis(ALT_LIFETIME_HOURS)));
                  NotificationManager.getInstance().post("Added Alt", "Added " + this.stringPair.getText() + " to alt manager!");

                  try {
                     Client.getFileManager().getAltFileForClass(Alts.class).save();
                     break;
                  } catch (IOException var5) {
                     var5.printStackTrace();
                  }
               }

               this.guiTextField_2.setText("You do not have a subscription!");
            }

            this.guiTextField_2.setText("Error: Invalid license");
         case 1:
            String var6 = this.guiTextField.getText();
            if (var6.equals("") || !var6.startsWith("api-") || var6.length() != 18) {
               this.guiTextField.setText("Invalid Key");
               return;
            }

            if (this.alteningGenHandler.login(var6)) {
               if (this.alteningGenHandler.getAlteningAlt().isLimitReached()) {
                  this.guiTextField_2.setText("You have reached your daily limit!");
                  return;
               }

               if (this.alteningGenHandler.getAlteningAlt().hasValidLicense()) {
                  if (this.genAltsThread == null) {
                     this.genAltsThread = new GenAltsThread(this.alteningGenHandler, this);
                  }

                  if (this.genAltsThread.isRunning()) {
                     break;
                  }

                  this.genAltsThread.start();
               }

               this.guiTextField_2.setText("You do not have a subscription!");
            }

            this.guiTextField_2.setText("Error: Invalid license");
         case 2:
            if (this.genAltsThread != null && this.genAltsThread.isRunning()) {
               this.genAltsThread.stopGenerating();
            }
      }

   }

   public void drawScreen(int var1, int var2, float var3) {
      super.renderPanorama(var1, var2, var3);
      this.guiTextField.drawTextBox();
      this.guiTextField_2.drawTextBox();
      this.drawCenteredString(this.fontRendererObj, "AlteningGen API", this.width / 2, 20, -1);
      this.drawCenteredString(this.fontRendererObj, this.statusText, this.width / 2, 30, -1);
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
      this.buttonList.add(new GuiButton(1, this.width / 2 - 100, this.height / 4 + 80 + 22, 100, 20, "Generate Max Alts"));
      this.buttonList.add(new GuiButton(2, this.width / 2, this.height / 4 + 80 + 22, 100, 20, "Stop Generating"));
      this.guiTextField_2 = new GuiTextField(this.eventButton, this.mc.fontRendererObj, this.width / 2 - 100, 100, 200, 20);
      this.guiTextField = new PartiallyMaskedTextField(this, this.eventButton, this.mc.fontRendererObj, this.width / 2 - 100, 60, 200, 20);
      this.guiTextField.setMaxStringLength(18);
      this.guiTextField_2.setMaxStringLength(128);
      if (this.alteningGenHandler.getText_3() != null) {
         this.guiTextField.setText(this.alteningGenHandler.getText_3());
      }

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
      if (this.genAltsThread != null && this.genAltsThread.isRunning()) {
         this.genAltsThread.stopGenerating();
      }

   }

   public void lambda$new$0() {
      if (this.alteningAlt == null && this.alteningGenHandler.getText_3() != null) {
         this.alteningAlt = this.alteningGenHandler.getAlteningAlt_2();
      }

   }
}
