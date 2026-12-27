package client.minecraft.optifine;

import client.minecraft.BannerModel;
import client.minecraft.ChestModel;
import client.minecraft.CustomBatModel;
import client.minecraft.CustomChestModel;
import client.minecraft.CustomCreeperModel;
import client.minecraft.CustomEndermiteModel;
import client.minecraft.CustomSheepModel;
import client.minecraft.CustomSpiderModel;
import client.minecraft.CustomVillagerModel;
import client.minecraft.EnchantmentTableBookModel;
import client.minecraft.GhastModelEntry;
import client.minecraft.ModelAdapterCaveSpider;
import client.minecraft.ModelAdapterChicken;
import client.minecraft.ModelAdapterCow;
import client.minecraft.ModelAdapterDragon;
import client.minecraft.ModelAdapterEnderman;
import client.minecraft.ModelAdapterIronGolem;
import client.minecraft.ModelAdapterSheep;
import client.minecraft.ModelAdapterSkeleton;
import client.minecraft.ModelAdapterSnowGolem;
import client.minecraft.ModelAdapterSquid;
import client.minecraft.ModelAdapterWitherSkull;
import client.minecraft.ModelHorse;
import client.minecraft.ModelHumanoidHead;
import client.minecraft.ModelMinecart;
import client.minecraft.ModelMooshroom;
import client.minecraft.ModelPig;
import client.minecraft.ModelSilverfish;
import client.minecraft.ModelSkeletonHead;
import client.minecraft.ModelWolf;
import client.minecraft.OcelotModelEntry;
import client.minecraft.RabbitModelEntry;
import client.minecraft.SlimeModelEntry;
import client.minecraft.WitchModelEntry;
import client.minecraft.ZombieModelEntry;
import client.misc.ArmorStandCustomModel;
import client.misc.CustomEntityModel;
import client.misc.EnderCrystalCustomModel;
import client.misc.GuardianCustomModel;
import client.misc.LeashKnotCustomModel;
import client.misc.SignCustomModel;
import client.misc.TntMinecartCustomModel;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.src.Config;

public class ModelRegistry {
   public static Map modelAdapters = createModelMap();

   public static Map createModelMap() {
      LinkedHashMap var0 = new LinkedHashMap();
      registerModel(var0, new ArmorStandCustomModel());
      registerModel(var0, new CustomBatModel());
      registerModel(var0, new BlazeModel());
      registerModel(var0, new BoatModel());
      registerModel(var0, new ModelAdapterCaveSpider());
      registerModel(var0, new ModelAdapterChicken());
      registerModel(var0, new ModelAdapterCow());
      registerModel(var0, new CustomCreeperModel());
      registerModel(var0, new ModelAdapterDragon());
      registerModel(var0, new EnderCrystalCustomModel());
      registerModel(var0, new ModelAdapterEnderman());
      registerModel(var0, new CustomEndermiteModel());
      registerModel(var0, new GhastModelEntry());
      registerModel(var0, new GuardianCustomModel());
      registerModel(var0, new ModelHorse());
      registerModel(var0, new ModelAdapterIronGolem());
      registerModel(var0, new LeashKnotCustomModel());
      registerModel(var0, new MagmaCubeModel());
      registerModel(var0, new ModelMinecart());
      registerModel(var0, new TntMinecartCustomModel());
      registerModel(var0, new SpawnerMinecartModel());
      registerModel(var0, new ModelMooshroom());
      registerModel(var0, new OcelotModelEntry());
      registerModel(var0, new ModelPig());
      registerModel(var0, new ZombiePigmanModel());
      registerModel(var0, new RabbitModelEntry());
      registerModel(var0, new CustomSheepModel());
      registerModel(var0, new ModelSilverfish());
      registerModel(var0, new ModelAdapterSkeleton());
      registerModel(var0, new SlimeModelEntry());
      registerModel(var0, new ModelAdapterSnowGolem());
      registerModel(var0, new CustomSpiderModel());
      registerModel(var0, new ModelAdapterSquid());
      registerModel(var0, new CustomVillagerModel());
      registerModel(var0, new WitchModelEntry());
      registerModel(var0, new WitherModel());
      registerModel(var0, new ModelAdapterWitherSkull());
      registerModel(var0, new ModelWolf());
      registerModel(var0, new ZombieModelEntry());
      registerModel(var0, new ModelAdapterSheep());
      registerModel(var0, new BannerModel());
      registerModel(var0, new EnchantmentTableBookModel());
      registerModel(var0, new CustomChestModel());
      registerModel(var0, new ChestModel());
      registerModel(var0, new EnderChestModel());
      registerModel(var0, new ModelHumanoidHead());
      registerModel(var0, new ModelSkeletonHead());
      registerModel(var0, new SignCustomModel());
      return var0;
   }

   public static void registerModel(Map var0, CustomEntityModel var1) {
      putModel(var0, var1, var1.getText());
      String[] var2 = var1.getTextArray_2();
      if (var2 != null) {
         for(int var3 = 0; var3 < var2.length; ++var3) {
            String var4 = var2[var3];
            putModel(var0, var1, var4);
         }
      }

      ModelBase var8 = var1.getModelBase();
      String[] var9 = var1.getTextArray();

      for(int var5 = 0; var5 < var9.length; ++var5) {
         String var6 = var9[var5];
         ModelRenderer var7 = var1.computeModelRenderer(var8, var6);
         if (var7 == null) {
            Config.warn("Model renderer not found, model: " + var1.getText() + ", name: " + var6);
         }
      }

   }

   public static void putModel(Map var0, CustomEntityModel var1, String var2) {
      if (var0.containsKey(var2)) {
         Config.warn("Model adapter already registered for id: " + var2 + ", class: " + var1.getClazz().getName());
      }

      var0.put(var2, var1);
   }

   public static CustomEntityModel computeCustomEntityModel(String var0) {
      return (CustomEntityModel)modelAdapters.get(var0);
   }

   public static String[] getTextArray() {
      Set var0 = modelAdapters.keySet();
      String[] var1 = (String[])var0.toArray(new String[var0.size()]);
      return var1;
   }
}
