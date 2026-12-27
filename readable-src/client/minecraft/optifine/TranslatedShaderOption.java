package client.minecraft.optifine;

import client.minecraft.ShaderOption;
import client.minecraft.Shaders;

public class TranslatedShaderOption extends ShaderOption {
   public TranslatedShaderOption(String var1) {
      super(var1, (String)null, (String)null, new String[0], (String)null, (String)null);
   }

   public String getDisplayName() {
      return Shaders.translate("screen." + this.getText(), this.getText());
   }

   public String getDescriptionText() {
      return Shaders.translate("screen." + this.getText() + ".comment", (String)null);
   }
}
