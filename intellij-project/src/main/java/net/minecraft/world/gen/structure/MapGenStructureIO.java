package net.minecraft.world.gen.structure;

import com.google.common.collect.Maps;
import java.util.Map;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MapGenStructureIO {
   public static final Logger logger = LogManager.getLogger();
   public static Map startNameToClassMap = Maps.newHashMap();
   public static Map startClassToNameMap = Maps.newHashMap();
   public static Map componentNameToClassMap = Maps.newHashMap();
   public static Map componentClassToNameMap = Maps.newHashMap();

   public static void registerStructure(Class var0, String var1) {
      startNameToClassMap.put(var1, var0);
      startClassToNameMap.put(var0, var1);
   }

   static void registerStructureComponent(Class var0, String var1) {
      componentNameToClassMap.put(var1, var0);
      componentClassToNameMap.put(var0, var1);
   }

   public static String getStructureStartName(StructureStart var0) {
      return (String)startClassToNameMap.get(var0.getClass());
   }

   public static String getStructureComponentName(StructureComponent var0) {
      return (String)componentClassToNameMap.get(var0.getClass());
   }

   public static StructureStart getStructureStart(NBTTagCompound var0, World var1) {
      StructureStart var3 = null;

      try {
         Class var4 = (Class)startNameToClassMap.get(var0.getString("id"));
         if (var4 != null) {
            var3 = (StructureStart)var4.newInstance();
         }
      } catch (Exception var5) {
         logger.warn("Failed Start with id " + var0.getString("id"));
         var5.printStackTrace();
      }

      if (var3 != null) {
         var3.readStructureComponentsFromNBT(var1, var0);
      } else {
         logger.warn("Skipping Structure with id " + var0.getString("id"));
      }

      return var3;
   }

   public static StructureComponent getStructureComponent(NBTTagCompound var0, World var1) {
      StructureComponent var3 = null;

      try {
         Class var4 = (Class)componentNameToClassMap.get(var0.getString("id"));
         if (var4 != null) {
            var3 = (StructureComponent)var4.newInstance();
         }
      } catch (Exception var5) {
         logger.warn("Failed Piece with id " + var0.getString("id"));
         var5.printStackTrace();
      }

      if (var3 != null) {
         var3.readStructureBaseNBT(var1, var0);
      } else {
         logger.warn("Skipping Piece with id " + var0.getString("id"));
      }

      return var3;
   }

   static {
      registerStructure(StructureMineshaftStart.class, "Mineshaft");
      registerStructure(MapGenVillage$Start.class, "Village");
      registerStructure(MapGenNetherBridge$Start.class, "Fortress");
      registerStructure(MapGenStronghold$Start.class, "Stronghold");
      registerStructure(MapGenScatteredFeature$Start.class, "Temple");
      registerStructure(StructureOceanMonument$StartMonument.class, "Monument");
      StructureMineshaftPieces.registerStructurePieces();
      StructureVillagePieces.registerVillagePieces();
      StructureNetherBridgePieces.registerNetherFortressPieces();
      StructureStrongholdPieces.registerStrongholdPieces();
      ComponentScatteredFeaturePieces.registerScatteredFeaturePieces();
      StructureOceanMonumentPieces.registerOceanMonumentPieces();
   }
}
