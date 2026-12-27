package net.minecraft.entity.player;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public enum EnumPlayerModelParts {
   CAPE(0, "cape"),
   JACKET(1, "jacket"),
   LEFT_SLEEVE(2, "left_sleeve"),
   RIGHT_SLEEVE(3, "right_sleeve"),
   LEFT_PANTS_LEG(4, "left_pants_leg"),
   RIGHT_PANTS_LEG(5, "right_pants_leg"),
   HAT(6, "hat");

   public final int I;
   public final int a;
   public final String partName;
   public final IChatComponent q;
   public static final EnumPlayerModelParts[] $VALUES = J();

   EnumPlayerModelParts(int arg2, String arg3) {
      this.I = arg2;
      this.a = 1 << arg2;
      this.partName = arg3;
      this.q = new ChatComponentTranslation("options.modelPart." + arg3, new Object[0]);
   }

   public int x() {
      return this.a;
   }

   public int o() {
      return this.I;
   }

   public String getPartName() {
      return this.partName;
   }

   public IChatComponent X() {
      return this.q;
   }

   public static EnumPlayerModelParts[] J() {
      return new EnumPlayerModelParts[]{CAPE, JACKET, LEFT_SLEEVE, RIGHT_SLEEVE, LEFT_PANTS_LEG, RIGHT_PANTS_LEG, HAT};
   }
}
