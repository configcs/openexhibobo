package net.minecraft.world;

public class WorldType {
   public static final WorldType[] worldTypes = new WorldType[16];
   public static final WorldType DEFAULT = (new WorldType(0, "default", 1)).c();
   public static final WorldType FLAT = new WorldType(1, "flat");
   public static final WorldType LARGE_BIOMES = new WorldType(2, "largeBiomes");
   public static final WorldType E = (new WorldType(3, "amplified")).r();
   public static final WorldType CUSTOMIZED = new WorldType(4, "customized");
   public static final WorldType DEBUG_WORLD = new WorldType(5, "debug_all_block_states");
   public static final WorldType DEFAULT_1_1 = (new WorldType(8, "default_1_1", 0)).setCanBeCreated(false);
   public final int V;
   public final String worldType;
   public final int T;
   public boolean canBeCreated;
   public boolean Z;
   public boolean M;

   public WorldType(int var1, String var2) {
      this(var1, var2, 0);
   }

   public WorldType(int var1, String var2, int var3) {
      this.worldType = var2;
      this.T = var3;
      this.canBeCreated = true;
      this.V = var1;
      worldTypes[var1] = this;
   }

   public String getWorldTypeName() {
      return this.worldType;
   }

   public String getTranslateName() {
      return "generator." + this.worldType;
   }

   public String getTranslatedInfo() {
      String var10000 = this.getTranslateName();
      return var10000 + ".info";
   }

   public int P() {
      return this.T;
   }

   public WorldType getWorldTypeForGeneratorVersion(int var1) {
      return this == DEFAULT && var1 == 0 ? DEFAULT_1_1 : this;
   }

   public WorldType setCanBeCreated(boolean var1) {
      this.canBeCreated = var1;
      return this;
   }

   public boolean getCanBeCreated() {
      return this.canBeCreated;
   }

   public WorldType c() {
      this.Z = true;
      return this;
   }

   public boolean u() {
      return this.Z;
   }

   public static WorldType parseWorldType(String var0) {
      for(int var2 = 0; var2 < worldTypes.length; ++var2) {
         if (worldTypes[var2] != null && worldTypes[var2].worldType.equalsIgnoreCase(var0)) {
            return worldTypes[var2];
         }
      }

      return null;
   }

   public int p() {
      return this.V;
   }

   public boolean q() {
      return this.M;
   }

   public WorldType r() {
      this.M = true;
      return this;
   }
}
