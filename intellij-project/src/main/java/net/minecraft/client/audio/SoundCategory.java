package net.minecraft.client.audio;

import com.google.common.collect.Maps;
import java.util.Map;

public enum SoundCategory {
   MASTER("master", 0),
   MUSIC("music", 1),
   RECORDS("record", 2),
   WEATHER("weather", 3),
   BLOCKS("block", 4),
   MOBS("hostile", 5),
   ANIMALS("neutral", 6),
   PLAYERS("player", 7),
   AMBIENT("ambient", 8);

   public static final Map NAME_CATEGORY_MAP = Maps.newHashMap();
   public static final Map ID_CATEGORY_MAP = Maps.newHashMap();
   public final String categoryName;
   public final int categoryId;
   public static final SoundCategory[] $VALUES = u();

   SoundCategory(String arg2, int arg3) {
      this.categoryName = arg2;
      this.categoryId = arg3;
   }

   public String getCategoryName() {
      return this.categoryName;
   }

   public int getCategoryId() {
      return this.categoryId;
   }

   public static SoundCategory getCategory(String var0) {
      return (SoundCategory)NAME_CATEGORY_MAP.get(var0);
   }

   public static SoundCategory[] u() {
      return new SoundCategory[]{MASTER, MUSIC, RECORDS, WEATHER, BLOCKS, MOBS, ANIMALS, PLAYERS, AMBIENT};
   }

   static {
      for (SoundCategory var9 : values()) {
         if (NAME_CATEGORY_MAP.containsKey(var9.getCategoryName()) || ID_CATEGORY_MAP.containsKey(var9.getCategoryId())) {
            throw new Error("Clash in Sound Category ID & Name pools! Cannot insert " + var9);
         }

         NAME_CATEGORY_MAP.put(var9.getCategoryName(), var9);
         ID_CATEGORY_MAP.put(var9.getCategoryId(), var9);
      }
   }
}
