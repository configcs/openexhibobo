package net.minecraft.world.biome;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import net.minecraft.block.BlockFlower$EnumFlowerType;
import net.minecraft.block.BlockSand;
import net.minecraft.block.BlockSand$EnumType;
import net.minecraft.block.BlockTallGrass$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ColorizerFoliage;
import net.minecraft.world.ColorizerGrass;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenBigTree;
import net.minecraft.world.gen.feature.WorldGenDoublePlant;
import net.minecraft.world.gen.feature.WorldGenSwamp;
import net.minecraft.world.gen.feature.WorldGenTallGrass;
import net.minecraft.world.gen.feature.WorldGenTrees;
import net.minecraft.world.gen.feature.WorldGenerator;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class BiomeGenBase {
   public static final Logger logger = LogManager.getLogger();
   public static final BiomeGenBase$Height f = new BiomeGenBase$Height(0.1F, 0.2F);
   public static final BiomeGenBase$Height Fm = new BiomeGenBase$Height(-0.5F, 0.0F);
   public static final BiomeGenBase$Height I = new BiomeGenBase$Height(-1.0F, 0.1F);
   public static final BiomeGenBase$Height G = new BiomeGenBase$Height(-1.8F, 0.1F);
   public static final BiomeGenBase$Height J = new BiomeGenBase$Height(0.125F, 0.05F);
   public static final BiomeGenBase$Height P = new BiomeGenBase$Height(0.2F, 0.2F);
   public static final BiomeGenBase$Height h = new BiomeGenBase$Height(0.45F, 0.3F);
   public static final BiomeGenBase$Height Y = new BiomeGenBase$Height(1.5F, 0.025F);
   public static final BiomeGenBase$Height d = new BiomeGenBase$Height(1.0F, 0.5F);
   public static final BiomeGenBase$Height FL = new BiomeGenBase$Height(0.0F, 0.025F);
   public static final BiomeGenBase$Height F5 = new BiomeGenBase$Height(0.1F, 0.8F);
   public static final BiomeGenBase$Height H = new BiomeGenBase$Height(0.2F, 0.3F);
   public static final BiomeGenBase$Height Z = new BiomeGenBase$Height(-0.2F, 0.1F);
   public static final BiomeGenBase[] biomeList = new BiomeGenBase[256];
   public static final Set explorationBiomesList = Sets.newHashSet();
   public static final Map BIOME_ID_MAP = Maps.newHashMap();
   public static final BiomeGenBase ocean = new BiomeGenOcean(0).setColor(112).setBiomeName("Ocean").setHeight(I);
   public static final BiomeGenBase plains = new BiomeGenPlains(1).setColor(9286496).setBiomeName("Plains");
   public static final BiomeGenBase desert = new BiomeGenDesert(2)
      .setColor(16421912)
      .setBiomeName("Desert")
      .setDisableRain()
      .setTemperatureRainfall(2.0F, 0.0F)
      .setHeight(J);
   public static final BiomeGenBase FY = new BiomeGenHills(3, false)
      .setColor(6316128)
      .setBiomeName("Extreme Hills")
      .setHeight(d)
      .setTemperatureRainfall(0.2F, 0.3F);
   public static final BiomeGenBase o = new BiomeGenForest(4, 0).setColor(353825).setBiomeName("Forest");
   public static final BiomeGenBase Ft = new BiomeGenTaiga(5, 0)
      .setColor(747097)
      .setBiomeName("Taiga")
      .t(5159473)
      .setTemperatureRainfall(0.25F, 0.8F)
      .setHeight(P);
   public static final BiomeGenBase swampland = new BiomeGenSwamp(6)
      .setColor(522674)
      .setBiomeName("Swampland")
      .t(9154376)
      .setHeight(Z)
      .setTemperatureRainfall(0.8F, 0.9F);
   public static final BiomeGenBase river = new BiomeGenRiver(7).setColor(255).setBiomeName("River").setHeight(Fm);
   public static final BiomeGenBase hell = new BiomeGenHell(8).setColor(16711680).setBiomeName("Hell").setDisableRain().setTemperatureRainfall(2.0F, 0.0F);
   public static final BiomeGenBase sky = new BiomeGenEnd(9).setColor(8421631).setBiomeName("The End").setDisableRain();
   public static final BiomeGenBase X = new BiomeGenOcean(10)
      .setColor(9474208)
      .setBiomeName("FrozenOcean")
      .setEnableSnow()
      .setHeight(I)
      .setTemperatureRainfall(0.0F, 0.5F);
   public static final BiomeGenBase frozenRiver = new BiomeGenRiver(11)
      .setColor(10526975)
      .setBiomeName("FrozenRiver")
      .setEnableSnow()
      .setHeight(Fm)
      .setTemperatureRainfall(0.0F, 0.5F);
   public static final BiomeGenBase icePlains = new BiomeGenSnow(12, false)
      .setColor(16777215)
      .setBiomeName("Ice Plains")
      .setEnableSnow()
      .setTemperatureRainfall(0.0F, 0.5F)
      .setHeight(J);
   public static final BiomeGenBase l = new BiomeGenSnow(13, false)
      .setColor(10526880)
      .setBiomeName("Ice Mountains")
      .setEnableSnow()
      .setHeight(h)
      .setTemperatureRainfall(0.0F, 0.5F);
   public static final BiomeGenBase mushroomIsland = new BiomeGenMushroomIsland(14)
      .setColor(16711935)
      .setBiomeName("MushroomIsland")
      .setTemperatureRainfall(0.9F, 1.0F)
      .setHeight(H);
   public static final BiomeGenBase mushroomIslandShore = new BiomeGenMushroomIsland(15)
      .setColor(10486015)
      .setBiomeName("MushroomIslandShore")
      .setTemperatureRainfall(0.9F, 1.0F)
      .setHeight(FL);
   public static final BiomeGenBase n = new BiomeGenBeach(16).setColor(16440917).setBiomeName("Beach").setTemperatureRainfall(0.8F, 0.4F).setHeight(FL);
   public static final BiomeGenBase desertHills = new BiomeGenDesert(17)
      .setColor(13786898)
      .setBiomeName("DesertHills")
      .setDisableRain()
      .setTemperatureRainfall(2.0F, 0.0F)
      .setHeight(h);
   public static final BiomeGenBase F7 = new BiomeGenForest(18, 0).setColor(2250012).setBiomeName("ForestHills").setHeight(h);
   public static final BiomeGenBase A = new BiomeGenTaiga(19, 0)
      .setColor(1456435)
      .setBiomeName("TaigaHills")
      .t(5159473)
      .setTemperatureRainfall(0.25F, 0.8F)
      .setHeight(h);
   public static final BiomeGenBase FE = new BiomeGenHills(20, true)
      .setColor(7501978)
      .setBiomeName("Extreme Hills Edge")
      .setHeight(d.attenuate())
      .setTemperatureRainfall(0.2F, 0.3F);
   public static final BiomeGenBase jungle = new BiomeGenJungle(21, false)
      .setColor(5470985)
      .setBiomeName("Jungle")
      .t(5470985)
      .setTemperatureRainfall(0.95F, 0.9F);
   public static final BiomeGenBase jungleHills = new BiomeGenJungle(22, false)
      .setColor(2900485)
      .setBiomeName("JungleHills")
      .t(5470985)
      .setTemperatureRainfall(0.95F, 0.9F)
      .setHeight(h);
   public static final BiomeGenBase m = new BiomeGenJungle(23, true)
      .setColor(6458135)
      .setBiomeName("JungleEdge")
      .t(5470985)
      .setTemperatureRainfall(0.95F, 0.8F);
   public static final BiomeGenBase deepOcean = new BiomeGenOcean(24).setColor(48).setBiomeName("Deep Ocean").setHeight(G);
   public static final BiomeGenBase t = new BiomeGenStoneBeach(25)
      .setColor(10658436)
      .setBiomeName("Stone Beach")
      .setTemperatureRainfall(0.2F, 0.3F)
      .setHeight(F5);
   public static final BiomeGenBase k = new BiomeGenBeach(26)
      .setColor(16445632)
      .setBiomeName("Cold Beach")
      .setTemperatureRainfall(0.05F, 0.3F)
      .setHeight(FL)
      .setEnableSnow();
   public static final BiomeGenBase N = new BiomeGenForest(27, 2).setBiomeName("Birch Forest").setColor(3175492);
   public static final BiomeGenBase F0 = new BiomeGenForest(28, 2).setBiomeName("Birch Forest Hills").setColor(2055986).setHeight(h);
   public static final BiomeGenBase F = new BiomeGenForest(29, 3).setColor(4215066).setBiomeName("Roofed Forest");
   public static final BiomeGenBase R = new BiomeGenTaiga(30, 0)
      .setColor(3233098)
      .setBiomeName("Cold Taiga")
      .t(5159473)
      .setEnableSnow()
      .setTemperatureRainfall(-0.5F, 0.4F)
      .setHeight(P)
      .K(16777215);
   public static final BiomeGenBase L = new BiomeGenTaiga(31, 0)
      .setColor(2375478)
      .setBiomeName("Cold Taiga Hills")
      .t(5159473)
      .setEnableSnow()
      .setTemperatureRainfall(-0.5F, 0.4F)
      .setHeight(h)
      .K(16777215);
   public static final BiomeGenBase megaTaiga = new BiomeGenTaiga(32, 1)
      .setColor(5858897)
      .setBiomeName("Mega Taiga")
      .t(5159473)
      .setTemperatureRainfall(0.3F, 0.8F)
      .setHeight(P);
   public static final BiomeGenBase FZ = new BiomeGenTaiga(33, 1)
      .setColor(4542270)
      .setBiomeName("Mega Taiga Hills")
      .t(5159473)
      .setTemperatureRainfall(0.3F, 0.8F)
      .setHeight(h);
   public static final BiomeGenBase FT = new BiomeGenHills(34, true)
      .setColor(5271632)
      .setBiomeName("Extreme Hills+")
      .setHeight(d)
      .setTemperatureRainfall(0.2F, 0.3F);
   public static final BiomeGenBase F3 = new BiomeGenSavanna(35)
      .setColor(12431967)
      .setBiomeName("Savanna")
      .setTemperatureRainfall(1.2F, 0.0F)
      .setDisableRain()
      .setHeight(J);
   public static final BiomeGenBase O = new BiomeGenSavanna(36)
      .setColor(10984804)
      .setBiomeName("Savanna Plateau")
      .setTemperatureRainfall(1.0F, 0.0F)
      .setDisableRain()
      .setHeight(Y);
   public static final BiomeGenBase mesa = new BiomeGenMesa(37, false, false).setColor(14238997).setBiomeName("Mesa");
   public static final BiomeGenBase mesaPlateau_F = new BiomeGenMesa(38, false, true).setColor(11573093).setBiomeName("Mesa Plateau F").setHeight(Y);
   public static final BiomeGenBase mesaPlateau = new BiomeGenMesa(39, false, false).setColor(13274213).setBiomeName("Mesa Plateau").setHeight(Y);
   public static final BiomeGenBase u = ocean;
   public static final NoiseGeneratorPerlin temperatureNoise;
   public static final NoiseGeneratorPerlin B;
   public static final WorldGenDoublePlant DOUBLE_PLANT_GENERATOR;
   public String biomeName;
   public int color;
   public int c;
   public IBlockState topBlock = Blocks.grass.getDefaultState();
   public IBlockState fillerBlock = Blocks.dirt.getDefaultState();
   public int W = 5169201;
   public float minHeight = f.rootHeight;
   public float maxHeight = f.variation;
   public float temperature = 0.5F;
   public float rainfall = 0.5F;
   public int g = 16777215;
   public BiomeDecorator theBiomeDecorator;
   public List spawnableMonsterList = Lists.newArrayList();
   public List spawnableCreatureList = Lists.newArrayList();
   public List spawnableWaterCreatureList = Lists.newArrayList();
   public List spawnableCaveCreatureList = Lists.newArrayList();
   public boolean enableSnow;
   public boolean enableRain = true;
   public final int biomeID;
   public WorldGenTrees worldGeneratorTrees = new WorldGenTrees(false);
   public WorldGenBigTree worldGeneratorBigTree = new WorldGenBigTree(false);
   public WorldGenSwamp worldGeneratorSwamp = new WorldGenSwamp();

   public BiomeGenBase(int var1) {
      this.biomeID = var1;
      biomeList[var1] = this;
      this.theBiomeDecorator = this.createBiomeDecorator();
      this.spawnableCreatureList.add(new BiomeGenBase$SpawnListEntry(EntitySheep.class, 12, 4, 4));
      this.spawnableCreatureList.add(new BiomeGenBase$SpawnListEntry(EntityRabbit.class, 10, 3, 3));
      this.spawnableCreatureList.add(new BiomeGenBase$SpawnListEntry(EntityPig.class, 10, 4, 4));
      this.spawnableCreatureList.add(new BiomeGenBase$SpawnListEntry(EntityChicken.class, 10, 4, 4));
      this.spawnableCreatureList.add(new BiomeGenBase$SpawnListEntry(EntityCow.class, 8, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase$SpawnListEntry(EntitySpider.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase$SpawnListEntry(EntityZombie.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase$SpawnListEntry(EntitySkeleton.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase$SpawnListEntry(EntityCreeper.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase$SpawnListEntry(EntitySlime.class, 100, 4, 4));
      this.spawnableMonsterList.add(new BiomeGenBase$SpawnListEntry(EntityEnderman.class, 10, 1, 4));
      this.spawnableMonsterList.add(new BiomeGenBase$SpawnListEntry(EntityWitch.class, 5, 1, 1));
      this.spawnableWaterCreatureList.add(new BiomeGenBase$SpawnListEntry(EntitySquid.class, 10, 4, 4));
      this.spawnableCaveCreatureList.add(new BiomeGenBase$SpawnListEntry(EntityBat.class, 10, 8, 8));
   }

   public BiomeDecorator createBiomeDecorator() {
      return new BiomeDecorator();
   }

   public BiomeGenBase setTemperatureRainfall(float var1, float var2) {
      if (var1 > 0.1F && var1 < 0.2F) {
         throw new IllegalArgumentException("Please avoid temperatures in the range 0.1 - 0.2 because of snow");
      }

      this.temperature = var1;
      this.rainfall = var2;
      return this;
   }

   public final BiomeGenBase setHeight(BiomeGenBase$Height var1) {
      this.minHeight = var1.rootHeight;
      this.maxHeight = var1.variation;
      return this;
   }

   public BiomeGenBase setDisableRain() {
      this.enableRain = false;
      return this;
   }

   public WorldGenAbstractTree genBigTreeChance(Random var1) {
      return var1.nextInt(10) == 0 ? this.worldGeneratorBigTree : this.worldGeneratorTrees;
   }

   public WorldGenerator getRandomWorldGenForGrass(Random var1) {
      return new WorldGenTallGrass(BlockTallGrass$EnumType.GRASS);
   }

   public BlockFlower$EnumFlowerType pickRandomFlower(Random var1, BlockPos var2) {
      return var1.nextInt(3) > 0 ? BlockFlower$EnumFlowerType.DANDELION : BlockFlower$EnumFlowerType.POPPY;
   }

   public BiomeGenBase setEnableSnow() {
      this.enableSnow = true;
      return this;
   }

   public BiomeGenBase setBiomeName(String var1) {
      this.biomeName = var1;
      return this;
   }

   public BiomeGenBase t(int var1) {
      this.W = var1;
      return this;
   }

   public BiomeGenBase setColor(int var1) {
      this.E(var1, false);
      return this;
   }

   public BiomeGenBase K(int var1) {
      this.c = var1;
      return this;
   }

   public BiomeGenBase E(int var1, boolean var2) {
      this.color = var1;
      if (var2) {
         this.c = (var1 & 16711422) >> 1;
      } else {
         this.c = var1;
      }

      return this;
   }

   public int getSkyColorByTemp(float var1) {
      var1 /= 3.0F;
      var1 = MathHelper.clamp_float(var1, -1.0F, 1.0F);
      return MathHelper.hsvToRGB(0.62222224F - var1 * 0.05F, 0.5F + var1 * 0.1F, 1.0F);
   }

   public List getSpawnableList(EnumCreatureType var1) {
      switch (BiomeGenBase$1.$SwitchMap$net$minecraft$entity$EnumCreatureType[var1.ordinal()]) {
         case 1:
            return this.spawnableMonsterList;
         case 2:
            return this.spawnableCreatureList;
         case 3:
            return this.spawnableWaterCreatureList;
         case 4:
            return this.spawnableCaveCreatureList;
         default:
            return Collections.emptyList();
      }
   }

   public boolean getEnableSnow() {
      return this.isSnowyBiome();
   }

   public boolean canRain() {
      return this.isSnowyBiome() ? false : this.enableRain;
   }

   public boolean isHighHumidity() {
      return this.rainfall > 0.85F;
   }

   public float getSpawningChance() {
      return 0.1F;
   }

   public final int getIntRainfall() {
      return (int)(this.rainfall * 65536.0F);
   }

   public final float getFloatRainfall() {
      return this.rainfall;
   }

   public final float getFloatTemperature(BlockPos var1) {
      if (var1.getY() > 64) {
         float var2 = (float)(temperatureNoise.W(var1.getX() * 1.0 / 8.0, var1.getZ() * 1.0 / 8.0) * 4.0);
         return this.temperature - (var2 + var1.getY() - 64.0F) * 0.05F / 30.0F;
      } else {
         return this.temperature;
      }
   }

   public void decorate(World var1, Random var2, BlockPos var3) {
      this.theBiomeDecorator.decorate(var1, var2, this, var3);
   }

   public int getGrassColorAtPos(BlockPos var1) {
      double var2 = MathHelper.clamp_float(this.getFloatTemperature(var1), 0.0F, 1.0F);
      double var4 = MathHelper.clamp_float(this.getFloatRainfall(), 0.0F, 1.0F);
      return ColorizerGrass.getGrassColor(var2, var4);
   }

   public int getFoliageColorAtPos(BlockPos var1) {
      double var2 = MathHelper.clamp_float(this.getFloatTemperature(var1), 0.0F, 1.0F);
      double var4 = MathHelper.clamp_float(this.getFloatRainfall(), 0.0F, 1.0F);
      return ColorizerFoliage.getFoliageColor(var2, var4);
   }

   public boolean isSnowyBiome() {
      return this.enableSnow;
   }

   public void genTerrainBlocks(World var1, Random var2, ChunkPrimer var3, int var4, int var5, double var6) {
      this.generateBiomeTerrain(var1, var2, var3, var4, var5, var6);
   }

   public final void generateBiomeTerrain(World var1, Random var2, ChunkPrimer var3, int var4, int var5, double var6) {
      int var9 = var1.a();
      IBlockState var10 = this.topBlock;
      IBlockState var11 = this.fillerBlock;
      int var12 = -1;
      int var13 = (int)(var6 / 3.0 + 3.0 + var2.nextDouble() * 0.25);
      int var14 = var4 & 15;
      int var15 = var5 & 15;
      BlockPos$MutableBlockPos var16 = new BlockPos$MutableBlockPos();

      for (int var17 = 255; var17 >= 0; var17--) {
         if (var17 <= var2.nextInt(5)) {
            var3.setBlockState(var15, var17, var14, Blocks.bedrock.getDefaultState());
         } else {
            IBlockState var18 = var3.getBlockState(var15, var17, var14);
            if (var18.getBlock().getMaterial() == Material.air) {
               var12 = -1;
            } else if (var18.getBlock() == Blocks.stone) {
               if (var12 == -1) {
                  if (var13 <= 0) {
                     var10 = null;
                     var11 = Blocks.stone.getDefaultState();
                  } else if (var17 >= var9 - 4 && var17 <= var9 + 1) {
                     var10 = this.topBlock;
                     var11 = this.fillerBlock;
                  }

                  if (var17 < var9 && (var10 == null || var10.getBlock().getMaterial() == Material.air)) {
                     if (this.getFloatTemperature(var16.set(var4, var17, var5)) < 0.15F) {
                        var10 = Blocks.ice.getDefaultState();
                     } else {
                        var10 = Blocks.water.getDefaultState();
                     }
                  }

                  var12 = var13;
                  if (var17 >= var9 - 1) {
                     var3.setBlockState(var15, var17, var14, var10);
                  } else if (var17 < var9 - 7 - var13) {
                     var10 = null;
                     var11 = Blocks.stone.getDefaultState();
                     var3.setBlockState(var15, var17, var14, Blocks.gravel.getDefaultState());
                  } else {
                     var3.setBlockState(var15, var17, var14, var11);
                  }
               } else if (var12 > 0) {
                  var12--;
                  var3.setBlockState(var15, var17, var14, var11);
                  if (var12 == 0 && var11.getBlock() == Blocks.sand) {
                     var12 = var2.nextInt(4) + Math.max(0, var17 - 63);
                     var11 = var11.getValue(BlockSand.VARIANT) == BlockSand$EnumType.RED_SAND
                        ? Blocks.red_sandstone.getDefaultState()
                        : Blocks.sandstone.getDefaultState();
                  }
               }
            }
         }
      }
   }

   public BiomeGenBase createMutation() {
      return this.createMutatedBiome(this.biomeID + 128);
   }

   public BiomeGenBase createMutatedBiome(int var1) {
      return new BiomeGenMutated(var1, this);
   }

   public Class getBiomeClass() {
      return this.getClass();
   }

   public boolean isEqualTo(BiomeGenBase var1) {
      return var1 == this ? true : (var1 == null ? false : this.getBiomeClass() == var1.getBiomeClass());
   }

   public BiomeGenBase$TempCategory getTempCategory() {
      return this.temperature < 0.2
         ? BiomeGenBase$TempCategory.COLD
         : (this.temperature < 1.0 ? BiomeGenBase$TempCategory.MEDIUM : BiomeGenBase$TempCategory.WARM);
   }

   public static BiomeGenBase[] getBiomeGenArray() {
      return biomeList;
   }

   public static BiomeGenBase getBiome(int var0) {
      return getBiomeFromBiomeList(var0, (BiomeGenBase)null);
   }

   public static BiomeGenBase getBiomeFromBiomeList(int var0, BiomeGenBase var1) {
      if (var0 >= 0 && var0 <= biomeList.length) {
         BiomeGenBase var2 = biomeList[var0];
         return var2 == null ? var1 : var2;
      } else {
         logger.warn("Biome ID is out of bounds: " + var0 + ", defaulting to 0 (Ocean)");
         return ocean;
      }
   }

   static {
      plains.createMutation();
      desert.createMutation();
      o.createMutation();
      Ft.createMutation();
      swampland.createMutation();
      icePlains.createMutation();
      jungle.createMutation();
      m.createMutation();
      R.createMutation();
      F3.createMutation();
      O.createMutation();
      mesa.createMutation();
      mesaPlateau_F.createMutation();
      mesaPlateau.createMutation();
      N.createMutation();
      F0.createMutation();
      F.createMutation();
      megaTaiga.createMutation();
      FY.createMutation();
      FT.createMutation();
      megaTaiga.createMutatedBiome(FZ.biomeID + 128).setBiomeName("Redwood Taiga Hills M");

      for (BiomeGenBase var25 : biomeList) {
         if (var25 != null) {
            if (BIOME_ID_MAP.containsKey(var25.biomeName)) {
               String var10002 = var25.biomeName;
               int var26 = var25.biomeID;
               int var27 = ((BiomeGenBase)BIOME_ID_MAP.get(var25.biomeName)).biomeID;
               String var28 = var10002;
               throw new Error("Biome \"" + var28 + "\" is defined as both ID " + var27 + " and " + var26);
            }

            BIOME_ID_MAP.put(var25.biomeName, var25);
            if (var25.biomeID < 128) {
               explorationBiomesList.add(var25);
            }
         }
      }

      explorationBiomesList.remove(hell);
      explorationBiomesList.remove(sky);
      explorationBiomesList.remove(X);
      explorationBiomesList.remove(FE);
      temperatureNoise = new NoiseGeneratorPerlin(new Random(1234L), 1);
      B = new NoiseGeneratorPerlin(new Random(2345L), 1);
      DOUBLE_PLANT_GENERATOR = new WorldGenDoublePlant();
   }
}
