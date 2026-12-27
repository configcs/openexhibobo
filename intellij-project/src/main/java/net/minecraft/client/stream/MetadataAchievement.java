package net.minecraft.client.stream;

import net.minecraft.stats.Achievement;

public class MetadataAchievement extends Metadata {
   public MetadataAchievement(Achievement var1) {
      super("achievement");
      this.S("achievement_id", var1.statId);
      this.S("achievement_name", var1.getStatName().getUnformattedText());
      this.S("achievement_description", var1.getDescription());
      this.H("Achievement '" + var1.getStatName().getUnformattedText() + "' obtained!");
   }
}
