package net.minecraft.client.resources.model;

import client.minecraft.CustomItems;
import client.minecraft.Reflector;
import client.minecraft.VertexBuilderCallback;
import client.minecraft.optifine.CustomTextureManager;
import client.misc.ForgeDummy;
import client.util.ResourceProvider;
import client.util.StringPathUtils;
import com.google.common.base.Charsets;
import com.google.common.base.Joiner;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Queues;
import com.google.common.collect.Sets;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.BlockModelShapes;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockPart;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemModelGenerator;
import net.minecraft.client.renderer.block.model.ModelBlock;
import net.minecraft.client.renderer.block.model.ModelBlockDefinition;
import net.minecraft.client.renderer.block.model.ModelBlockDefinition$Variant;
import net.minecraft.client.renderer.block.model.ModelBlockDefinition$Variants;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IRegistry;
import net.minecraft.util.RegistrySimple;
import net.minecraft.util.ResourceLocation;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ModelBakery {
   public static final Set LOCATIONS_BUILTIN_TEXTURES = Sets.newHashSet(new ResourceLocation[]{new ResourceLocation("blocks/water_flow"), new ResourceLocation("blocks/water_still"), new ResourceLocation("blocks/lava_flow"), new ResourceLocation("blocks/lava_still"), new ResourceLocation("blocks/destroy_stage_0"), new ResourceLocation("blocks/destroy_stage_1"), new ResourceLocation("blocks/destroy_stage_2"), new ResourceLocation("blocks/destroy_stage_3"), new ResourceLocation("blocks/destroy_stage_4"), new ResourceLocation("blocks/destroy_stage_5"), new ResourceLocation("blocks/destroy_stage_6"), new ResourceLocation("blocks/destroy_stage_7"), new ResourceLocation("blocks/destroy_stage_8"), new ResourceLocation("blocks/destroy_stage_9"), new ResourceLocation("items/empty_armor_slot_helmet"), new ResourceLocation("items/empty_armor_slot_chestplate"), new ResourceLocation("items/empty_armor_slot_leggings"), new ResourceLocation("items/empty_armor_slot_boots")});
   public static final Logger LOGGER = LogManager.getLogger();
   public static final ModelResourceLocation MODEL_MISSING = new ModelResourceLocation("builtin/missing", "missing");
   public static final Map BUILT_IN_MODELS = Maps.newHashMap();
   public static final Joiner JOINER = Joiner.on(" -> ");
   public final IResourceManager resourceManager;
   public final Map sprites = Maps.newHashMap();
   public final Map models = Maps.newLinkedHashMap();
   public final Map variants = Maps.newLinkedHashMap();
   public final TextureMap textureMap;
   public final BlockModelShapes blockModelShapes;
   public final FaceBakery faceBakery = new FaceBakery();
   public final ItemModelGenerator itemModelGenerator = new ItemModelGenerator();
   public RegistrySimple bakedRegistry = new RegistrySimple();
   public static final ModelBlock MODEL_GENERATED = ModelBlock.deserialize("{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}");
   public static final ModelBlock MODEL_COMPASS = ModelBlock.deserialize("{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}");
   public static final ModelBlock MODEL_CLOCK = ModelBlock.deserialize("{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}");
   public static final ModelBlock MODEL_ENTITY = ModelBlock.deserialize("{\"elements\":[{  \"from\": [0, 0, 0],   \"to\": [16, 16, 16],   \"faces\": {       \"down\": {\"uv\": [0, 0, 16, 16], \"texture\":\"\"}   }}]}");
   public Map itemLocations = Maps.newLinkedHashMap();
   public final Map blockDefinitions = Maps.newHashMap();
   public Map variantNames = Maps.newIdentityHashMap();
   public static Map customVariantNames = Maps.newHashMap();

   public ModelBakery(IResourceManager var1, TextureMap var2, BlockModelShapes var3) {
      this.resourceManager = var1;
      this.textureMap = var2;
      this.blockModelShapes = var3;
   }

   public IRegistry setupModelRegistry() {
      this.loadVariantItemModels();
      this.loadModelsCheck();
      this.loadSprites();
      this.bakeItemModels();
      this.bakeBlockModels();
      return this.bakedRegistry;
   }

   public void loadVariantItemModels() {
      this.loadVariants(this.blockModelShapes.getBlockStateMapper().putAllStateModelLocations().values());
      this.variants.put(MODEL_MISSING, new ModelBlockDefinition$Variants(MODEL_MISSING.getVariant(), Lists.newArrayList(new ModelBlockDefinition$Variant[]{new ModelBlockDefinition$Variant(new ResourceLocation(MODEL_MISSING.getResourcePath()), ModelRotation.X0_Y0, false, 1)})));
      ResourceLocation var1 = new ResourceLocation("item_frame");
      ModelBlockDefinition var2 = this.getModelBlockDefinition(var1);
      this.registerVariant(var2, new ModelResourceLocation(var1, "normal"));
      this.registerVariant(var2, new ModelResourceLocation(var1, "map"));
      this.loadVariantModels();
      this.loadItemModels();
   }

   public void loadVariants(Collection var1) {
      for(ModelResourceLocation var4 : client.util.DecompilerRuntime.<ModelResourceLocation>asIterable(var1)) {
         try {
            ModelBlockDefinition var5 = this.getModelBlockDefinition(var4);

            try {
               this.registerVariant(var5, var4);
            } catch (Exception var7) {
               LOGGER.warn("Unable to load variant: " + var4.getVariant() + " from " + String.valueOf(var4), var7);
            }
         } catch (Exception var8) {
            LOGGER.warn("Unable to load definition " + String.valueOf(var4), var8);
         }
      }

   }

   public void registerVariant(ModelBlockDefinition var1, ModelResourceLocation var2) {
      this.variants.put(var2, var1.getVariants(var2.getVariant()));
   }

   public ModelBlockDefinition getModelBlockDefinition(ResourceLocation var1) {
      ResourceLocation var3 = this.getBlockStateLocation(var1);
      ModelBlockDefinition var4 = (ModelBlockDefinition)this.blockDefinitions.get(var3);
      if (var4 == null) {
         ArrayList var5 = Lists.newArrayList();

         try {
            for(IResource var7 : client.util.DecompilerRuntime.<IResource>asIterable(this.resourceManager.getAllResources(var3))) {
               InputStream var8 = null;

               try {
                  var8 = var7.getInputStream();
                  ModelBlockDefinition var9 = ModelBlockDefinition.parseFromReader(new InputStreamReader(var8, Charsets.UTF_8));
                  var5.add(var9);
               } catch (Exception var17) {
                  String var10002 = String.valueOf(var1);
                  String var10003 = String.valueOf(var7.getResourceLocation());
                  String var11 = var7.getResourcePackName();
                  String var12 = var10003;
                  String var13 = var10002;
                  throw new RuntimeException("Encountered an exception when loading model definition of '" + var13 + "' from: '" + var12 + "' in resourcepack: '" + var11 + "'", var17);
               } finally {
                  IOUtils.closeQuietly(var8);
               }
            }
         } catch (IOException var19) {
            throw new RuntimeException("Encountered an exception when loading model definition of model " + var3.toString(), var19);
         }

         var4 = new ModelBlockDefinition(var5);
         this.blockDefinitions.put(var3, var4);
      }

      return var4;
   }

   public ResourceLocation getBlockStateLocation(ResourceLocation var1) {
      return new ResourceLocation(var1.C(), "blockstates/" + var1.getResourcePath() + ".json");
   }

   public void loadVariantModels() {
      for(ModelResourceLocation var3 : client.util.DecompilerRuntime.<ModelResourceLocation>asIterable(this.variants.keySet())) {
         for(ModelBlockDefinition$Variant var5 : client.util.DecompilerRuntime.<ModelBlockDefinition$Variant>asIterable(((ModelBlockDefinition$Variants)this.variants.get(var3)).getVariants())) {
            ResourceLocation var6 = var5.getModelLocation();
            if (this.models.get(var6) == null) {
               try {
                  ModelBlock var7 = this.loadModel(var6);
                  this.models.put(var6, var7);
               } catch (Exception var8) {
                  LOGGER.warn("Unable to load block model: '" + String.valueOf(var6) + "' for variant: '" + String.valueOf(var3) + "'", var8);
               }
            }
         }
      }

   }

   public ModelBlock loadModel(ResourceLocation var1) throws IOException {
      String var3 = var1.getResourcePath();
      if ("builtin/generated".equals(var3)) {
         return MODEL_GENERATED;
      } else if ("builtin/compass".equals(var3)) {
         return MODEL_COMPASS;
      } else if ("builtin/clock".equals(var3)) {
         return MODEL_CLOCK;
      } else if ("builtin/entity".equals(var3)) {
         return MODEL_ENTITY;
      } else {
         Object var4;
         if (var3.startsWith("builtin/")) {
            String var5 = var3.substring("builtin/".length());
            String var6 = (String)BUILT_IN_MODELS.get(var5);
            if (var6 == null) {
               throw new FileNotFoundException(var1.toString());
            }

            var4 = new StringReader(var6);
         } else {
            var1 = this.getModelLocation(var1);
            IResource var11 = this.resourceManager.getResource(var1);
            var4 = new InputStreamReader(var11.getInputStream(), Charsets.UTF_8);
         }

         ModelBlock var12;
         try {
            ModelBlock var13 = ModelBlock.deserialize((Reader)var4);
            var13.name = var1.toString();
            var12 = var13;
            String var7 = CustomTextureManager.getDirectory(var1.getResourcePath());
            N(var13, var7);
         } finally {
            ((Reader)var4).close();
         }

         return var12;
      }
   }

   public ResourceLocation getModelLocation(ResourceLocation var1) {
      ResourceLocation var2 = var1;
      String var3 = var1.getResourcePath();
      if (!var3.startsWith("mcpatcher") && !var3.startsWith("optifine")) {
         return new ResourceLocation(var1.C(), "models/" + var1.getResourcePath() + ".json");
      } else {
         if (!var3.endsWith(".json")) {
            var2 = new ResourceLocation(var1.C(), var3 + ".json");
         }

         return var2;
      }
   }

   public void loadItemModels() {
      this.registerVariantNames();

      for(Item var3 : client.util.DecompilerRuntime.<Item>asIterable(Item.itemRegistry)) {
         for(String var5 : client.util.DecompilerRuntime.<String>asIterable(this.getVariantNames(var3))) {
            ResourceLocation var6 = this.getItemLocation(var5);
            this.itemLocations.put(var5, var6);
            if (this.models.get(var6) == null) {
               try {
                  ModelBlock var7 = this.loadModel(var6);
                  this.models.put(var6, var7);
               } catch (Exception var8) {
                  LOGGER.warn("Unable to load item model: '" + String.valueOf(var6) + "' for item: '" + String.valueOf(Item.itemRegistry.getNameForObject(var3)) + "'", var8);
               }
            }
         }
      }

   }

   public void J(String var1, ResourceLocation var2, ResourceLocation var3) {
      this.itemLocations.put(var1, var2);
      if (this.models.get(var2) == null) {
         try {
            ModelBlock var4 = this.loadModel(var2);
            this.models.put(var2, var4);
         } catch (Exception var5) {
            LOGGER.warn("Unable to load item model: '{}' for item: '{}'", new Object[]{var2, var3});
            Logger var10000 = LOGGER;
            String var10001 = var5.getClass().getName();
            var10000.warn(var10001 + ": " + var5.getMessage());
         }
      }

   }

   public void registerVariantNames() {
      this.variantNames.clear();
      this.variantNames.put(Item.getItemFromBlock(Blocks.stone), Lists.newArrayList(new String[]{"stone", "granite", "granite_smooth", "diorite", "diorite_smooth", "andesite", "andesite_smooth"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.dirt), Lists.newArrayList(new String[]{"dirt", "coarse_dirt", "podzol"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.planks), Lists.newArrayList(new String[]{"oak_planks", "spruce_planks", "birch_planks", "jungle_planks", "acacia_planks", "dark_oak_planks"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.sapling), Lists.newArrayList(new String[]{"oak_sapling", "spruce_sapling", "birch_sapling", "jungle_sapling", "acacia_sapling", "dark_oak_sapling"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.sand), Lists.newArrayList(new String[]{"sand", "red_sand"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.log), Lists.newArrayList(new String[]{"oak_log", "spruce_log", "birch_log", "jungle_log"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.leaves), Lists.newArrayList(new String[]{"oak_leaves", "spruce_leaves", "birch_leaves", "jungle_leaves"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.sponge), Lists.newArrayList(new String[]{"sponge", "sponge_wet"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.sandstone), Lists.newArrayList(new String[]{"sandstone", "chiseled_sandstone", "smooth_sandstone"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.red_sandstone), Lists.newArrayList(new String[]{"red_sandstone", "chiseled_red_sandstone", "smooth_red_sandstone"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.tallgrass), Lists.newArrayList(new String[]{"dead_bush", "tall_grass", "fern"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.deadbush), Lists.newArrayList(new String[]{"dead_bush"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.wool), Lists.newArrayList(new String[]{"black_wool", "red_wool", "green_wool", "brown_wool", "blue_wool", "purple_wool", "cyan_wool", "silver_wool", "gray_wool", "pink_wool", "lime_wool", "yellow_wool", "light_blue_wool", "magenta_wool", "orange_wool", "white_wool"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.yellow_flower), Lists.newArrayList(new String[]{"dandelion"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.red_flower), Lists.newArrayList(new String[]{"poppy", "blue_orchid", "allium", "houstonia", "red_tulip", "orange_tulip", "white_tulip", "pink_tulip", "oxeye_daisy"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.stone_slab), Lists.newArrayList(new String[]{"stone_slab", "sandstone_slab", "cobblestone_slab", "brick_slab", "stone_brick_slab", "nether_brick_slab", "quartz_slab"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.stone_slab2), Lists.newArrayList(new String[]{"red_sandstone_slab"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.stained_glass), Lists.newArrayList(new String[]{"black_stained_glass", "red_stained_glass", "green_stained_glass", "brown_stained_glass", "blue_stained_glass", "purple_stained_glass", "cyan_stained_glass", "silver_stained_glass", "gray_stained_glass", "pink_stained_glass", "lime_stained_glass", "yellow_stained_glass", "light_blue_stained_glass", "magenta_stained_glass", "orange_stained_glass", "white_stained_glass"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.monster_egg), Lists.newArrayList(new String[]{"stone_monster_egg", "cobblestone_monster_egg", "stone_brick_monster_egg", "mossy_brick_monster_egg", "cracked_brick_monster_egg", "chiseled_brick_monster_egg"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.stonebrick), Lists.newArrayList(new String[]{"stonebrick", "mossy_stonebrick", "cracked_stonebrick", "chiseled_stonebrick"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.wooden_slab), Lists.newArrayList(new String[]{"oak_slab", "spruce_slab", "birch_slab", "jungle_slab", "acacia_slab", "dark_oak_slab"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.cobblestone_wall), Lists.newArrayList(new String[]{"cobblestone_wall", "mossy_cobblestone_wall"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.anvil), Lists.newArrayList(new String[]{"anvil_intact", "anvil_slightly_damaged", "anvil_very_damaged"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.quartz_block), Lists.newArrayList(new String[]{"quartz_block", "chiseled_quartz_block", "quartz_column"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.stained_hardened_clay), Lists.newArrayList(new String[]{"black_stained_hardened_clay", "red_stained_hardened_clay", "green_stained_hardened_clay", "brown_stained_hardened_clay", "blue_stained_hardened_clay", "purple_stained_hardened_clay", "cyan_stained_hardened_clay", "silver_stained_hardened_clay", "gray_stained_hardened_clay", "pink_stained_hardened_clay", "lime_stained_hardened_clay", "yellow_stained_hardened_clay", "light_blue_stained_hardened_clay", "magenta_stained_hardened_clay", "orange_stained_hardened_clay", "white_stained_hardened_clay"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.stained_glass_pane), Lists.newArrayList(new String[]{"black_stained_glass_pane", "red_stained_glass_pane", "green_stained_glass_pane", "brown_stained_glass_pane", "blue_stained_glass_pane", "purple_stained_glass_pane", "cyan_stained_glass_pane", "silver_stained_glass_pane", "gray_stained_glass_pane", "pink_stained_glass_pane", "lime_stained_glass_pane", "yellow_stained_glass_pane", "light_blue_stained_glass_pane", "magenta_stained_glass_pane", "orange_stained_glass_pane", "white_stained_glass_pane"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.leaves2), Lists.newArrayList(new String[]{"acacia_leaves", "dark_oak_leaves"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.log2), Lists.newArrayList(new String[]{"acacia_log", "dark_oak_log"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.prismarine), Lists.newArrayList(new String[]{"prismarine", "prismarine_bricks", "dark_prismarine"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.carpet), Lists.newArrayList(new String[]{"black_carpet", "red_carpet", "green_carpet", "brown_carpet", "blue_carpet", "purple_carpet", "cyan_carpet", "silver_carpet", "gray_carpet", "pink_carpet", "lime_carpet", "yellow_carpet", "light_blue_carpet", "magenta_carpet", "orange_carpet", "white_carpet"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.double_plant), Lists.newArrayList(new String[]{"sunflower", "syringa", "double_grass", "double_fern", "double_rose", "paeonia"}));
      this.variantNames.put(Items.bow, Lists.newArrayList(new String[]{"bow", "bow_pulling_0", "bow_pulling_1", "bow_pulling_2"}));
      this.variantNames.put(Items.coal, Lists.newArrayList(new String[]{"coal", "charcoal"}));
      this.variantNames.put(Items.fishing_rod, Lists.newArrayList(new String[]{"fishing_rod", "fishing_rod_cast"}));
      this.variantNames.put(Items.fish, Lists.newArrayList(new String[]{"cod", "salmon", "clownfish", "pufferfish"}));
      this.variantNames.put(Items.cooked_fish, Lists.newArrayList(new String[]{"cooked_cod", "cooked_salmon"}));
      this.variantNames.put(Items.dye, Lists.newArrayList(new String[]{"dye_black", "dye_red", "dye_green", "dye_brown", "dye_blue", "dye_purple", "dye_cyan", "dye_silver", "dye_gray", "dye_pink", "dye_lime", "dye_yellow", "dye_light_blue", "dye_magenta", "dye_orange", "dye_white"}));
      this.variantNames.put(Items.potionitem, Lists.newArrayList(new String[]{"bottle_drinkable", "bottle_splash"}));
      this.variantNames.put(Items.skull, Lists.newArrayList(new String[]{"skull_skeleton", "skull_wither", "skull_zombie", "skull_char", "skull_creeper"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.oak_fence_gate), Lists.newArrayList(new String[]{"oak_fence_gate"}));
      this.variantNames.put(Item.getItemFromBlock(Blocks.oak_fence), Lists.newArrayList(new String[]{"oak_fence"}));
      this.variantNames.put(Items.oak_door, Lists.newArrayList(new String[]{"oak_door"}));

      for(Map.Entry var3 : client.util.DecompilerRuntime.<Map.Entry>asIterable(customVariantNames.entrySet())) {
         this.variantNames.put((Item)((ResourceProvider)var3.getKey()).getRegisteredObject(), Lists.newArrayList(((Set)var3.getValue()).iterator()));
      }

      CustomItems.reloadCustomItems();
      CustomItems.processModelBakery(this);
   }

   public List getVariantNames(Item var1) {
      List var2 = (List)this.variantNames.get(var1);
      if (var2 == null) {
         var2 = Collections.singletonList(((ResourceLocation)Item.itemRegistry.getNameForObject(var1)).toString());
      }

      return var2;
   }

   public ResourceLocation getItemLocation(String var1) {
      ResourceLocation var2 = new ResourceLocation(var1);
      if (Reflector.reflectorClass_22.exists()) {
         var2 = new ResourceLocation(var1.replaceAll("#.*", ""));
      }

      return new ResourceLocation(var2.C(), "item/" + var2.getResourcePath());
   }

   public void bakeBlockModels() {
      for(ModelResourceLocation var3 : client.util.DecompilerRuntime.<ModelResourceLocation>asIterable(this.variants.keySet())) {
         WeightedBakedModel$Builder var4 = new WeightedBakedModel$Builder();
         int var5 = 0;

         for(ModelBlockDefinition$Variant var7 : client.util.DecompilerRuntime.<ModelBlockDefinition$Variant>asIterable(((ModelBlockDefinition$Variants)this.variants.get(var3)).getVariants())) {
            ModelBlock var8 = (ModelBlock)this.models.get(var7.getModelLocation());
            if (var8 != null && var8.isResolved()) {
               ++var5;
               var4.add(this.bakeModel(var8, var7.getRotation(), var7.isUvLocked()), var7.getWeight());
            } else {
               LOGGER.warn("Missing model for: " + String.valueOf(var3));
            }
         }

         if (var5 == 0) {
            LOGGER.warn("No weighted models for: " + String.valueOf(var3));
         } else if (var5 == 1) {
            this.bakedRegistry.putObject(var3, var4.first());
         } else {
            this.bakedRegistry.putObject(var3, var4.build());
         }
      }

      for(Map.Entry var10 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.itemLocations.entrySet())) {
         ResourceLocation var11 = (ResourceLocation)var10.getValue();
         ModelResourceLocation var12 = new ModelResourceLocation((String)var10.getKey(), "inventory");
         if (Reflector.reflectorMethod_104.exists()) {
            var12 = (ModelResourceLocation)Reflector.invokeStaticObject(Reflector.reflectorMethod_104, new Object[]{var10.getKey()});
         }

         ModelBlock var13 = (ModelBlock)this.models.get(var11);
         if (var13 != null && var13.isResolved()) {
            if (this.isCustomRenderer(var13)) {
               this.bakedRegistry.putObject(var12, new BuiltInModel(var13.getAllTransforms()));
            } else {
               this.bakedRegistry.putObject(var12, this.bakeModel(var13, ModelRotation.X0_Y0, false));
            }
         } else {
            LOGGER.warn("Missing model for: " + String.valueOf(var11));
         }
      }

   }

   public Set getVariantsTextureLocations() {
      HashSet var2 = Sets.newHashSet();
      ArrayList var3 = Lists.newArrayList(this.variants.keySet());
      Collections.sort(var3, new ModelBakery$1(this));

      for(ModelResourceLocation var5 : client.util.DecompilerRuntime.<ModelResourceLocation>asIterable(var3)) {
         ModelBlockDefinition$Variants var6 = (ModelBlockDefinition$Variants)this.variants.get(var5);

         for(ModelBlockDefinition$Variant var8 : client.util.DecompilerRuntime.<ModelBlockDefinition$Variant>asIterable(var6.getVariants())) {
            ModelBlock var9 = (ModelBlock)this.models.get(var8.getModelLocation());
            if (var9 == null) {
               LOGGER.warn("Missing model for: " + String.valueOf(var5));
            } else {
               var2.addAll(this.getTextureLocations(var9));
            }
         }
      }

      var2.addAll(LOCATIONS_BUILTIN_TEXTURES);
      return var2;
   }

   public IBakedModel bakeModel(ModelBlock var1, ModelRotation var2, boolean var3) {
      return this.c(var1, var2, var3);
   }

   public IBakedModel c(ModelBlock var1, VertexBuilderCallback var2, boolean var3) {
      TextureAtlasSprite var5 = (TextureAtlasSprite)this.sprites.get(new ResourceLocation(var1.resolveTextureName("particle")));
      SimpleBakedModel$Builder var6 = (new SimpleBakedModel$Builder(var1)).setTexture(var5);

      for(BlockPart var8 : client.util.DecompilerRuntime.<BlockPart>asIterable(var1.getElements())) {
         for(EnumFacing var10 : client.util.DecompilerRuntime.<EnumFacing>asIterable(var8.mapFaces.keySet())) {
            BlockPartFace var11 = (BlockPartFace)var8.mapFaces.get(var10);
            TextureAtlasSprite var12 = (TextureAtlasSprite)this.sprites.get(new ResourceLocation(var1.resolveTextureName(var11.texture)));
            boolean var13 = true;
            if (Reflector.reflectorClass_22.exists()) {
               var13 = ForgeDummy.isMatrixState(var2.getMatrixState());
            }

            if (var11.cullFace != null && var13) {
               var6.addFaceQuad(var2.rotate(var11.cullFace), this.t(var8, var11, var12, var10, var2, var3));
            } else {
               var6.addGeneralQuad(this.t(var8, var11, var12, var10, var2, var3));
            }
         }
      }

      return var6.makeBakedModel();
   }

   public BakedQuad w(BlockPart var1, BlockPartFace var2, TextureAtlasSprite var3, EnumFacing var4, ModelRotation var5, boolean var6) {
      return Reflector.reflectorClass_22.exists() ? this.w(var1, var2, var3, var4, var5, var6) : this.faceBakery.makeBakedQuad(var1.H, var1.V, var2, var3, var4, var5, var1.partRotation, var6, var1.shade);
   }

   public BakedQuad t(BlockPart var1, BlockPartFace var2, TextureAtlasSprite var3, EnumFacing var4, VertexBuilderCallback var5, boolean var6) {
      return this.faceBakery.R(var1.H, var1.V, var2, var3, var4, var5, var1.partRotation, var6, var1.shade);
   }

   public void loadModelsCheck() {
      this.loadModels();

      for(ModelBlock var3 : client.util.DecompilerRuntime.<ModelBlock>asIterable(this.models.values())) {
         var3.getParentFromMap(this.models);
      }

      ModelBlock.checkModelHierarchy(this.models);
   }

   public void loadModels() {
      ArrayDeque var2 = Queues.newArrayDeque();
      HashSet var3 = Sets.newHashSet();

      for(ResourceLocation var5 : client.util.DecompilerRuntime.<ResourceLocation>asIterable(this.models.keySet())) {
         var3.add(var5);
         ResourceLocation var6 = ((ModelBlock)this.models.get(var5)).getParentLocation();
         if (var6 != null) {
            var2.add(var6);
         }
      }

      while(!var2.isEmpty()) {
         ResourceLocation var8 = (ResourceLocation)var2.pop();

         try {
            if (this.models.get(var8) != null) {
               continue;
            }

            ModelBlock var9 = this.loadModel(var8);
            this.models.put(var8, var9);
            ResourceLocation var10 = var9.getParentLocation();
            if (var10 != null && !var3.contains(var10)) {
               var2.add(var10);
            }
         } catch (Exception var7) {
            LOGGER.warn("In parent chain: " + JOINER.join(this.getParentPath(var8)) + "; unable to load model: '" + String.valueOf(var8) + "'");
         }

         var3.add(var8);
      }

   }

   public List getParentPath(ResourceLocation var1) {
      ArrayList var3 = Lists.newArrayList(new ResourceLocation[]{var1});
      ResourceLocation var4 = var1;

      while((var4 = this.getParentLocation(var4)) != null) {
         var3.add(0, var4);
      }

      return var3;
   }

   public ResourceLocation getParentLocation(ResourceLocation var1) {
      for(Map.Entry var4 : client.util.DecompilerRuntime.<Map.Entry>asIterable(this.models.entrySet())) {
         ModelBlock var5 = (ModelBlock)var4.getValue();
         if (var5 != null && var1.equals(var5.getParentLocation())) {
            return (ResourceLocation)var4.getKey();
         }
      }

      return null;
   }

   public Set getTextureLocations(ModelBlock var1) {
      HashSet var3 = Sets.newHashSet();

      for(BlockPart var5 : client.util.DecompilerRuntime.<BlockPart>asIterable(var1.getElements())) {
         for(BlockPartFace var7 : client.util.DecompilerRuntime.<BlockPartFace>asIterable(var5.mapFaces.values())) {
            ResourceLocation var8 = new ResourceLocation(var1.resolveTextureName(var7.texture));
            var3.add(var8);
         }
      }

      var3.add(new ResourceLocation(var1.resolveTextureName("particle")));
      return var3;
   }

   public void loadSprites() {
      Set var1 = this.getVariantsTextureLocations();
      var1.addAll(this.getItemsTextureLocations());
      var1.remove(TextureMap.LOCATION_MISSING_TEXTURE);
      ModelBakery$2 var2 = new ModelBakery$2(this, var1);
      this.textureMap.loadSprites(this.resourceManager, var2);
      this.sprites.put(new ResourceLocation("missingno"), this.textureMap.getMissingSprite());
   }

   public Set getItemsTextureLocations() {
      HashSet var2 = Sets.newHashSet();

      for(ResourceLocation var4 : client.util.DecompilerRuntime.<ResourceLocation>asIterable(this.itemLocations.values())) {
         ModelBlock var5 = (ModelBlock)this.models.get(var4);
         if (var5 != null) {
            var2.add(new ResourceLocation(var5.resolveTextureName("particle")));
            if (this.hasItemModel(var5)) {
               for(String var12 : client.util.DecompilerRuntime.<String>asIterable(ItemModelGenerator.LAYERS)) {
                  ResourceLocation var13 = new ResourceLocation(var5.resolveTextureName(var12));
                  if (var5.getRootModel() == MODEL_COMPASS && !TextureMap.LOCATION_MISSING_TEXTURE.equals(var13)) {
                     TextureAtlasSprite.setLocationNameCompass(var13.toString());
                  } else if (var5.getRootModel() == MODEL_CLOCK && !TextureMap.LOCATION_MISSING_TEXTURE.equals(var13)) {
                     TextureAtlasSprite.setLocationNameClock(var13.toString());
                  }

                  var2.add(var13);
               }
            } else if (!this.isCustomRenderer(var5)) {
               for(BlockPart var7 : client.util.DecompilerRuntime.<BlockPart>asIterable(var5.getElements())) {
                  for(BlockPartFace var9 : client.util.DecompilerRuntime.<BlockPartFace>asIterable(var7.mapFaces.values())) {
                     ResourceLocation var10 = new ResourceLocation(var5.resolveTextureName(var9.texture));
                     var2.add(var10);
                  }
               }
            }
         }
      }

      return var2;
   }

   public boolean hasItemModel(ModelBlock var1) {
      if (var1 == null) {
         return false;
      } else {
         ModelBlock var2 = var1.getRootModel();
         return var2 == MODEL_GENERATED || var2 == MODEL_COMPASS || var2 == MODEL_CLOCK;
      }
   }

   public boolean isCustomRenderer(ModelBlock var1) {
      if (var1 == null) {
         return false;
      } else {
         ModelBlock var2 = var1.getRootModel();
         return var2 == MODEL_ENTITY;
      }
   }

   public void bakeItemModels() {
      for(ResourceLocation var3 : client.util.DecompilerRuntime.<ResourceLocation>asIterable(this.itemLocations.values())) {
         ModelBlock var4 = (ModelBlock)this.models.get(var3);
         if (this.hasItemModel(var4)) {
            ModelBlock var5 = this.makeItemModel(var4);
            if (var5 != null) {
               var5.name = var3.toString();
            }

            this.models.put(var3, var5);
         } else if (this.isCustomRenderer(var4)) {
            this.models.put(var3, var4);
         }
      }

      for(TextureAtlasSprite var7 : client.util.DecompilerRuntime.<TextureAtlasSprite>asIterable(this.sprites.values())) {
         if (!var7.hasAnimationMetadata()) {
            var7.clearFramesTextureData();
         }
      }

   }

   public ModelBlock makeItemModel(ModelBlock var1) {
      return this.itemModelGenerator.makeItemModel(this.textureMap, var1);
   }

   public ModelBlock u(ResourceLocation var1) {
      ModelBlock var2 = (ModelBlock)this.models.get(var1);
      return var2;
   }

   public static void N(ModelBlock var0, String var1) {
      ResourceLocation var3 = w(var0.getParentLocation(), var1);
      if (var3 != var0.getParentLocation()) {
         Reflector.setFieldValue(var0, Reflector.reflectorField_36, var3);
      }

      Map var4 = (Map)Reflector.getFieldValue(var0, Reflector.reflectorField_37);
      if (var4 != null) {
         for(Map.Entry var6 : client.util.DecompilerRuntime.<Map.Entry>asIterable(var4.entrySet())) {
            String var7 = (String)var6.getValue();
            String var8 = G(var7, var1);
            if (var8 != var7) {
               var6.setValue(var8);
            }
         }
      }

   }

   public static ResourceLocation w(ResourceLocation var0, String var1) {
      if (var0 != null && var1 != null) {
         if (!var0.C().equals("minecraft")) {
            return var0;
         } else {
            String var2 = var0.getResourcePath();
            String var3 = G(var2, var1);
            if (var3 != var2) {
               var0 = new ResourceLocation(var0.C(), var3);
            }

            return var0;
         }
      } else {
         return var0;
      }
   }

   public static String G(String var0, String var1) {
      var0 = CustomTextureManager.normalizeResourcePath(var0, var1);
      var0 = StringPathUtils.removeSuffix(var0, ".json");
      var0 = StringPathUtils.removeSuffix(var0, ".png");
      return var0;
   }

   /** @deprecated */
   @Deprecated
   public static void addVariantName(Item var0, String[] var1) {
      ResourceProvider var3 = (ResourceProvider)Reflector.getFieldValue(var0, Reflector.reflectorField_12);
      if (customVariantNames.containsKey(var3)) {
         ((Set)customVariantNames.get(var3)).addAll(Lists.newArrayList(var1));
      } else {
         customVariantNames.put(var3, Sets.newHashSet(var1));
      }

   }

   public static void registerItemVariants(Item var0, ResourceLocation[] var1) {
      ResourceProvider var3 = (ResourceProvider)Reflector.getFieldValue(var0, Reflector.reflectorField_12);
      if (!customVariantNames.containsKey(var3)) {
         customVariantNames.put(var3, Sets.newHashSet());
      }

      for(ResourceLocation var7 : var1) {
         ((Set)customVariantNames.get(var3)).add(var7.toString());
      }

   }

   static {
      BUILT_IN_MODELS.put("missing", "{ \"textures\": {   \"particle\": \"missingno\",   \"missingno\": \"missingno\"}, \"elements\": [ {     \"from\": [ 0, 0, 0 ],     \"to\": [ 16, 16, 16 ],     \"faces\": {         \"down\":  { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"down\", \"texture\": \"#missingno\" },         \"up\":    { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"up\", \"texture\": \"#missingno\" },         \"north\": { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"north\", \"texture\": \"#missingno\" },         \"south\": { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"south\", \"texture\": \"#missingno\" },         \"west\":  { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"west\", \"texture\": \"#missingno\" },         \"east\":  { \"uv\": [ 0, 0, 16, 16 ], \"cullface\": \"east\", \"texture\": \"#missingno\" }    }}]}");
      MODEL_GENERATED.name = "generation marker";
      MODEL_COMPASS.name = "compass generation marker";
      MODEL_CLOCK.name = "class generation marker";
      MODEL_ENTITY.name = "block entity marker";
   }
}
