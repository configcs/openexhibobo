package net.minecraft.block.material;

public class Material {
   public static final Material air;
   public static final Material grass;
   public static final Material ground;
   public static final Material wood;
   public static final Material rock;
   public static final Material iron;
   public static final Material anvil;
   public static final Material water;
   public static final Material lava;
   public static final Material leaves;
   public static final Material plants;
   public static final Material vine;
   public static final Material sponge;
   public static final Material cloth;
   public static final Material fire;
   public static final Material sand;
   public static final Material circuits;
   public static final Material carpet;
   public static final Material glass;
   public static final Material redstoneLight;
   public static final Material tnt;
   public static final Material c;
   public static final Material ice;
   public static final Material packedIce;
   public static final Material snow;
   public static final Material craftedSnow;
   public static final Material cactus;
   public static final Material clay;
   public static final Material gourd;
   public static final Material dragonEgg;
   public static final Material portal;
   public static final Material cake;
   public static final Material web;
   public static final Material piston;
   public static final Material barrier;
   public boolean W;
   public boolean e;
   public boolean isTranslucent;
   public final MapColor materialMapColor;
   public boolean requiresNoTool = true;
   public int mobilityFlag;
   public boolean l;
   public static final long a = -5555646141334290430L;

   public Material(MapColor var1) {
      this.materialMapColor = var1;
   }

   public boolean isLiquid() {
      return false;
   }

   public boolean isSolid() {
      return true;
   }

   public boolean blocksLight() {
      return true;
   }

   public boolean blocksMovement() {
      return true;
   }

   public Material setTranslucent() {
      this.isTranslucent = true;
      return this;
   }

   public Material setRequiresTool() {
      this.requiresNoTool = false;
      return this;
   }

   public Material t() {
      this.W = true;
      return this;
   }

   public boolean B() {
      return this.W;
   }

   public Material Q() {
      this.e = true;
      return this;
   }

   public boolean L() {
      return this.e;
   }

   public boolean isOpaque() {
      return this.isTranslucent ? false : this.blocksMovement();
   }

   public boolean isToolNotRequired() {
      return this.requiresNoTool;
   }

   public int getMaterialMobility() {
      return this.mobilityFlag;
   }

   public Material D() {
      this.mobilityFlag = 1;
      return this;
   }

   public Material U() {
      this.mobilityFlag = (int)a;
      return this;
   }

   public Material x() {
      this.l = true;
      return this;
   }

   public MapColor getMaterialMapColor() {
      return this.materialMapColor;
   }

   static {
      air = new MaterialTransparent(MapColor.airColor);
      grass = new Material(MapColor.grassColor);
      ground = new Material(MapColor.dirtColor);
      wood = (new Material(MapColor.woodColor)).t();
      rock = (new Material(MapColor.stoneColor)).setRequiresTool();
      iron = (new Material(MapColor.G)).setRequiresTool();
      anvil = (new Material(MapColor.G)).setRequiresTool().U();
      water = (new MaterialLiquid(MapColor.d)).D();
      lava = (new MaterialLiquid(MapColor.tntColor)).D();
      leaves = (new Material(MapColor.o)).t().setTranslucent().D();
      plants = (new MaterialLogic(MapColor.o)).D();
      vine = (new MaterialLogic(MapColor.o)).t().D().Q();
      sponge = new Material(MapColor.yellowColor);
      cloth = (new Material(MapColor.v)).t();
      fire = (new MaterialTransparent(MapColor.airColor)).D();
      sand = new Material(MapColor.sandColor);
      circuits = (new MaterialLogic(MapColor.airColor)).D();
      carpet = (new MaterialLogic(MapColor.v)).t();
      glass = (new Material(MapColor.airColor)).setTranslucent().x();
      redstoneLight = (new Material(MapColor.airColor)).x();
      tnt = (new Material(MapColor.tntColor)).t().setTranslucent();
      c = (new Material(MapColor.o)).D();
      ice = (new Material(MapColor.P)).setTranslucent().x();
      packedIce = (new Material(MapColor.P)).x();
      snow = (new MaterialLogic(MapColor.p)).Q().setTranslucent().setRequiresTool().D();
      craftedSnow = (new Material(MapColor.p)).setRequiresTool();
      cactus = (new Material(MapColor.o)).setTranslucent().D();
      clay = new Material(MapColor.l);
      gourd = (new Material(MapColor.o)).D();
      dragonEgg = (new Material(MapColor.o)).D();
      portal = (new MaterialPortal(MapColor.airColor)).U();
      cake = (new Material(MapColor.airColor)).D();
      web = (new Material$1(MapColor.v)).setRequiresTool().D();
      piston = (new Material(MapColor.stoneColor)).U();
      barrier = (new Material(MapColor.airColor)).setRequiresTool().U();
   }
}
