package net.minecraft.item;

import net.minecraft.util.EnumChatFormatting;

public enum EnumRarity {
   COMMON(EnumChatFormatting.WHITE, "Common"),
   UNCOMMON(EnumChatFormatting.YELLOW, "Uncommon"),
   RARE(EnumChatFormatting.AQUA, "Rare"),
   EPIC(EnumChatFormatting.LIGHT_PURPLE, "Epic");

   public final EnumChatFormatting rarityColor;
   public final String rarityName;

   EnumRarity(EnumChatFormatting arg2, String arg3) {
      this.rarityColor = arg2;
      this.rarityName = arg3;
   }
}
