package client.minecraft;

import client.misc.MatrixState;
import client.util.ArrayUtil;
import client.util.OptiFineLogTask;
import client.util.OptiFineLogger;
import client.util.ReflectTypeDescriptor;
import client.util.ReflectionCleanupManager;
import client.util.ReflectionFieldGroup;
import client.util.ReflectorConstructor;
import client.util.ReflectorField;
import client.util.ReflectorMethod;
import com.google.common.base.Optional;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.GuiHopper;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiBeacon;
import net.minecraft.client.gui.inventory.GuiBrewingStand;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.gui.inventory.GuiFurnace;
import net.minecraft.client.model.ModelBanner;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBat;
import net.minecraft.client.model.ModelBlaze;
import net.minecraft.client.model.ModelBook;
import net.minecraft.client.model.ModelChest;
import net.minecraft.client.model.ModelDragon;
import net.minecraft.client.model.ModelEnderCrystal;
import net.minecraft.client.model.ModelEnderMite;
import net.minecraft.client.model.ModelGhast;
import net.minecraft.client.model.ModelGuardian;
import net.minecraft.client.model.ModelLeashKnot;
import net.minecraft.client.model.ModelMagmaCube;
import net.minecraft.client.model.ModelOcelot;
import net.minecraft.client.model.ModelRabbit;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.model.ModelSign;
import net.minecraft.client.model.ModelSlime;
import net.minecraft.client.model.ModelSquid;
import net.minecraft.client.model.ModelWitch;
import net.minecraft.client.model.ModelWither;
import net.minecraft.client.multiplayer.ChunkProviderClient;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.block.model.ModelBlock;
import net.minecraft.client.renderer.entity.RenderBoat;
import net.minecraft.client.renderer.entity.RenderLeashKnot;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderMinecart;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.client.renderer.tileentity.RenderEnderCrystal;
import net.minecraft.client.renderer.tileentity.RenderItemFrame;
import net.minecraft.client.renderer.tileentity.RenderWitherSkull;
import net.minecraft.client.renderer.tileentity.TileEntityBannerRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityChestRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityEnchantmentTableRenderer;
import net.minecraft.client.renderer.tileentity.TileEntityEnderChestRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySignRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.client.renderer.vertex.VertexFormatElement$EnumUsage;
import net.minecraft.client.resources.DefaultResourcePack;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.potion.PotionEffect;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityBeacon;
import net.minecraft.tileentity.TileEntityBrewingStand;
import net.minecraft.tileentity.TileEntityEnchantmentTable;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.LongHashMap;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.IWorldNameable;
import net.minecraft.world.World;
import net.minecraft.world.WorldProvider;
import net.minecraft.world.biome.BiomeGenBase;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Reflector {
   public static final Logger LOGGER = LogManager.getLogger();
   public static boolean FORGE_LOGGED = true;
   public static ReflectorClass reflectorClass;
   public static ReflectorClass reflectorClass_2;
   public static ReflectorMethod reflectorMethod;
   public static ReflectorClass reflectorClass_3;
   public static ReflectorConstructor reflectorConstructor;
   public static ReflectorClass reflectorClass_4;
   public static ReflectorMethod reflectorMethod_2;
   public static ReflectorClass reflectorClass_5;
   public static ReflectorMethod reflectorMethod_3;
   public static ReflectorMethod reflectorMethod_4;
   public static ReflectorClass reflectorClass_6;
   public static ReflectorConstructor reflectorConstructor_2;
   public static ReflectorClass reflectorClass_7;
   public static ReflectorConstructor reflectorConstructor_3;
   public static ReflectorClass reflectorClass_8;
   public static ReflectorConstructor reflectorConstructor_4;
   public static ReflectorField reflectorField;
   public static ReflectorField reflectorField_2;
   public static ReflectorField reflectorField_3;
   public static ReflectorClass reflectorClass_9;
   public static ReflectorConstructor reflectorConstructor_5;
   public static ReflectorField reflectorField_4;
   public static ReflectorField reflectorField_5;
   public static ReflectorField reflectorField_6;
   public static ReflectorClass reflectorClass_10;
   public static ReflectorMethod reflectorMethod_5;
   public static ReflectorClass reflectorClass_11;
   public static ReflectorMethod reflectorMethod_6;
   public static ReflectorClass reflectorClass_12;
   public static ReflectorField reflectorField_7;
   public static ReflectorField reflectorField_8;
   public static ReflectorField reflectorField_9;
   public static ReflectorClass reflectorClass_13;
   public static ReflectorConstructor reflectorConstructor_6;
   public static ReflectorClass reflectorClass_14;
   public static ReflectorMethod reflectorMethod_7;
   public static ReflectorMethod reflectorMethod_8;
   public static ReflectorMethod reflectorMethod_9;
   public static ReflectorMethod reflectorMethod_10;
   public static ReflectorMethod reflectorMethod_11;
   public static ReflectorClass reflectorClass_15;
   public static ReflectorMethod reflectorMethod_12;
   public static ReflectorMethod reflectorMethod_13;
   public static ReflectorMethod reflectorMethod_14;
   public static ReflectorMethod reflectorMethod_15;
   public static ReflectorMethod reflectorMethod_16;
   public static ReflectorMethod reflectorMethod_17;
   public static ReflectorClass reflectorClass_16;
   public static ReflectorMethod reflectorMethod_18;
   public static ReflectorClass reflectorClass_17;
   public static ReflectorMethod reflectorMethod_19;
   public static ReflectorMethod reflectorMethod_20;
   public static ReflectorMethod reflectorMethod_21;
   public static ReflectorMethod reflectorMethod_22;
   public static ReflectorMethod reflectorMethod_23;
   public static ReflectorMethod reflectorMethod_24;
   public static ReflectorMethod reflectorMethod_25;
   public static ReflectorMethod reflectorMethod_26;
   public static ReflectorMethod reflectorMethod_27;
   public static ReflectorMethod reflectorMethod_28;
   public static ReflectorMethod reflectorMethod_29;
   public static ReflectorMethod reflectorMethod_30;
   public static ReflectorMethod reflectorMethod_31;
   public static ReflectorMethod reflectorMethod_32;
   public static ReflectorClass reflectorClass_18;
   public static ReflectorMethod reflectorMethod_33;
   public static ReflectorClass reflectorClass_19;
   public static ReflectorMethod reflectorMethod_34;
   public static ReflectorField reflectorField_10;
   public static ReflectorField reflectorField_11;
   public static ReflectorMethod reflectorMethod_35;
   public static ReflectorMethod reflectorMethod_36;
   public static ReflectorClass reflectorClass_20;
   public static ReflectorMethod reflectorMethod_37;
   public static ReflectorMethod reflectorMethod_38;
   public static ReflectorMethod reflectorMethod_39;
   public static ReflectorMethod reflectorMethod_40;
   public static ReflectorMethod reflectorMethod_41;
   public static ReflectorMethod reflectorMethod_42;
   public static ReflectorMethod reflectorMethod_43;
   public static ReflectorClass reflectorClass_21;
   public static ReflectorMethod reflectorMethod_44;
   public static ReflectorMethod reflectorMethod_45;
   public static ReflectorMethod reflectorMethod_46;
   public static ReflectorMethod reflectorMethod_47;
   public static ReflectorMethod reflectorMethod_48;
   public static ReflectorMethod reflectorMethod_49;
   public static ReflectorMethod reflectorMethod_50;
   public static ReflectorMethod reflectorMethod_51;
   public static ReflectorClass reflectorClass_22;
   public static ReflectorMethod reflectorMethod_52;
   public static ReflectorMethod reflectorMethod_53;
   public static ReflectorMethod reflectorMethod_54;
   public static ReflectorMethod reflectorMethod_55;
   public static ReflectorMethod reflectorMethod_56;
   public static ReflectorMethod reflectorMethod_57;
   public static ReflectorMethod reflectorMethod_58;
   public static ReflectorMethod reflectorMethod_59;
   public static ReflectorMethod reflectorMethod_60;
   public static ReflectorMethod reflectorMethod_61;
   public static ReflectorMethod reflectorMethod_62;
   public static ReflectorMethod reflectorMethod_63;
   public static ReflectorMethod reflectorMethod_64;
   public static ReflectorMethod reflectorMethod_65;
   public static ReflectorMethod reflectorMethod_66;
   public static ReflectorMethod reflectorMethod_67;
   public static ReflectorMethod reflectorMethod_68;
   public static ReflectorMethod reflectorMethod_69;
   public static ReflectorMethod reflectorMethod_70;
   public static ReflectorMethod reflectorMethod_71;
   public static ReflectorMethod reflectorMethod_72;
   public static ReflectorMethod reflectorMethod_73;
   public static ReflectorMethod reflectorMethod_74;
   public static ReflectorClass reflectorClass_23;
   public static ReflectorField reflectorField_12;
   public static ReflectorMethod reflectorMethod_75;
   public static ReflectorMethod reflectorMethod_76;
   public static ReflectorMethod reflectorMethod_77;
   public static ReflectorMethod reflectorMethod_78;
   public static ReflectorMethod reflectorMethod_79;
   public static ReflectorClass reflectorClass_24;
   public static ReflectorField reflectorField_13;
   public static ReflectorClass reflectorClass_25;
   public static ReflectorMethod reflectorMethod_80;
   public static ReflectorClass reflectorClass_26;
   public static ReflectorMethod reflectorMethod_81;
   public static ReflectorMethod reflectorMethod_82;
   public static ReflectorMethod reflectorMethod_83;
   public static ReflectorMethod reflectorMethod_84;
   public static ReflectorClass reflectorClass_27;
   public static ReflectorMethod reflectorMethod_85;
   public static ReflectorMethod reflectorMethod_86;
   public static ReflectorClass reflectorClass_28;
   public static ReflectorMethod reflectorMethod_87;
   public static ReflectorMethod reflectorMethod_88;
   public static ReflectorClass reflectorClass_29;
   public static ReflectorMethod reflectorMethod_89;
   public static ReflectorMethod reflectorMethod_90;
   public static ReflectorMethod reflectorMethod_91;
   public static ReflectorMethod reflectorMethod_92;
   public static ReflectorClass reflectorClass_30;
   public static ReflectorConstructor reflectorConstructor_7;
   public static ReflectorClass reflectorClass_31;
   public static ReflectorClass reflectorClass_32;
   public static ReflectorMethod reflectorMethod_93;
   public static ReflectorClass reflectorClass_33;
   public static ReflectorMethod reflectorMethod_94;
   public static ReflectorClass reflectorClass_34;
   public static ReflectorMethod reflectorMethod_95;
   public static ReflectorClass reflectorClass_35;
   public static ReflectorConstructor reflectorConstructor_8;
   public static ReflectorClass reflectorClass_36;
   public static ReflectorField reflectorField_14;
   public static ReflectorClass reflectorClass_37;
   public static ReflectorField reflectorField_15;
   public static ReflectorMethod reflectorMethod_96;
   public static ReflectorMethod reflectorMethod_97;
   public static ReflectorField reflectorField_16;
   public static ReflectorClass reflectorClass_38;
   public static ReflectorMethod reflectorMethod_98;
   public static ReflectorMethod reflectorMethod_99;
   public static ReflectorClass reflectorClass_39;
   public static ReflectorField reflectorField_17;
   public static ReflectorClass reflectorClass_40;
   public static ReflectorMethod reflectorMethod_100;
   public static ReflectorMethod reflectorMethod_101;
   public static ReflectorClass reflectorClass_41;
   public static ReflectorMethod reflectorMethod_102;
   public static ReflectorClass reflectorClass_42;
   public static ReflectorField reflectorField_18;
   public static ReflectorMethod reflectorMethod_103;
   public static ReflectorMethod reflectorMethod_104;
   public static ReflectorField reflectorField_19;
   public static ReflectorClass reflectorClass_43;
   public static ReflectorField reflectorField_20;
   public static ReflectorMethod reflectorMethod_105;
   public static ReflectorClass reflectorClass_44;
   public static ReflectorField reflectorField_21;
   public static ReflectorClass reflectorClass_45;
   public static ReflectorMethod reflectorMethod_106;
   public static ReflectorClass reflectorClass_46;
   public static ReflectorConstructor reflectorConstructor_9;
   public static ReflectorClass reflectorClass_47;
   public static ReflectorConstructor reflectorConstructor_10;
   public static ReflectorClass reflectorClass_48;
   public static ReflectorConstructor reflectorConstructor_11;
   public static ReflectorClass reflectorClass_49;
   public static ReflectorConstructor reflectorConstructor_12;
   public static ReflectorClass reflectorClass_50;
   public static ReflectorConstructor reflectorConstructor_13;
   public static ReflectorClass reflectorClass_51;
   public static ReflectorClass reflectorClass_52;
   public static ReflectorConstructor reflectorConstructor_14;
   public static boolean VANILLA_LOGGED = true;
   public static ReflectorClass reflectorClass_53;
   public static ReflectorField reflectorField_22;
   public static ReflectorClass reflectorClass_54;
   public static ReflectorField reflectorField_23;
   public static ReflectorField reflectorField_24;
   public static ReflectorClass reflectorClass_55;
   public static ReflectorField reflectorField_25;
   public static ReflectorClass reflectorClass_56;
   public static ReflectorField reflectorField_26;
   public static ReflectorClass reflectorClass_57;
   public static ReflectorField reflectorField_27;
   public static ReflectorClass reflectorClass_58;
   public static ReflectorField reflectorField_28;
   public static ReflectorClass reflectorClass_59;
   public static ReflectorField reflectorField_29;
   public static ReflectorClass reflectorClass_60;
   public static ReflectorField reflectorField_30;
   public static ReflectorClass reflectorClass_61;
   public static ReflectorField reflectorField_31;
   public static ReflectorClass reflectorClass_62;
   public static ReflectorField reflectorField_32;
   public static ReflectorClass reflectorClass_63;
   public static ReflectorField reflectorField_33;
   public static ReflectorClass reflectorClass_64;
   public static ReflectionFieldGroup reflectionFieldGroup;
   public static ReflectorClass reflectorClass_65;
   public static ReflectorField reflectorField_34;
   public static ReflectorField reflectorField_35;
   public static ReflectorClass reflectorClass_66;
   public static ReflectorField reflectorField_36;
   public static ReflectorField reflectorField_37;
   public static ReflectorClass reflectorClass_67;
   public static ReflectionFieldGroup reflectionFieldGroup_2;
   public static ReflectorClass reflectorClass_68;
   public static ReflectionFieldGroup reflectionFieldGroup_3;
   public static ReflectorClass reflectorClass_69;
   public static ReflectorField reflectorField_38;
   public static ReflectorClass reflectorClass_70;
   public static ReflectorField reflectorField_39;
   public static ReflectorClass reflectorClass_71;
   public static ReflectorField reflectorField_40;
   public static ReflectorField reflectorField_41;
   public static ReflectorClass reflectorClass_72;
   public static ReflectorField reflectorField_42;
   public static ReflectorField reflectorField_43;
   public static ReflectorField reflectorField_44;
   public static ReflectorField reflectorField_45;
   public static ReflectorClass reflectorClass_73;
   public static ReflectionFieldGroup reflectionFieldGroup_4;
   public static ReflectorClass reflectorClass_74;
   public static ReflectorField reflectorField_46;
   public static ReflectorClass reflectorClass_75;
   public static ReflectorField reflectorField_47;
   public static ReflectorField reflectorField_48;
   public static ReflectorClass reflectorClass_76;
   public static ReflectionFieldGroup reflectionFieldGroup_5;
   public static ReflectorClass reflectorClass_77;
   public static ReflectionFieldGroup reflectionFieldGroup_6;
   public static ReflectorClass reflectorClass_78;
   public static ReflectorField reflectorField_49;
   public static ReflectorField reflectorField_50;
   public static ReflectorClass reflectorClass_79;
   public static ReflectionFieldGroup reflectionFieldGroup_7;
   public static ReflectorClass reflectorClass_80;
   public static ReflectorField reflectorField_51;
   public static ReflectorField reflectorField_52;
   public static ReflectorClass reflectorClass_81;
   public static ReflectorField reflectorField_53;
   public static ReflectorField reflectorField_54;
   public static ReflectorClass reflectorClass_82;
   public static ReflectorField reflectorField_55;
   public static ReflectorField reflectorField_56;
   public static ReflectorClass reflectorClass_83;
   public static ReflectorField reflectorField_57;
   public static ReflectorField reflectorField_58;
   public static ReflectorClass reflectorClass_84;
   public static ReflectorField reflectorField_59;
   public static ReflectorMethod reflectorMethod_107;
   public static ReflectorClass reflectorClass_85;
   public static ReflectorField reflectorField_60;
   public static ReflectorClass reflectorClass_86;
   public static ReflectorField reflectorField_61;
   public static ReflectorClass reflectorClass_87;
   public static ReflectorField reflectorField_62;
   public static ReflectorClass reflectorClass_88;
   public static ReflectorField reflectorField_63;
   public static ReflectorClass reflectorClass_89;
   public static ReflectorField reflectorField_64;
   public static ReflectorClass reflectorClass_90;
   public static ReflectorField reflectorField_65;
   public static ReflectorClass reflectorClass_91;
   public static ReflectorField reflectorField_66;
   public static ReflectorField reflectorField_67;
   public static ReflectorClass reflectorClass_92;
   public static ReflectorField reflectorField_68;
   public static ReflectorClass reflectorClass_93;
   public static ReflectorField reflectorField_69;
   public static ReflectorClass reflectorClass_94;
   public static ReflectorField reflectorField_70;
   public static ReflectorClass reflectorClass_95;
   public static ReflectorField reflectorField_71;
   public static ReflectorClass reflectorClass_96;
   public static ReflectorField reflectorField_72;
   public static ReflectorClass reflectorClass_97;
   public static ReflectorField reflectorField_73;
   public static ReflectorField reflectorField_74;

   public static void invokeStatic(ReflectorMethod var0, Object[] var1) {
      try {
         Method var2 = var0.getMethod();
         if (var2 == null) {
            return;
         }

         var2.invoke((Object)null, var1);
      } catch (Throwable var3) {
         handleMethodException(var3, (Object)null, var0, var1);
      }

   }

   public static boolean isReflectorMethod(ReflectorMethod var0, Object[] var1) {
      try {
         Method var2 = var0.getMethod();
         if (var2 == null) {
            return false;
         } else {
            Boolean var3 = (Boolean)var2.invoke((Object)null, var1);
            return var3;
         }
      } catch (Throwable var4) {
         handleMethodException(var4, (Object)null, var0, var1);
         return false;
      }
   }

   public static int invokeStaticInt(ReflectorMethod var0, Object[] var1) {
      try {
         Method var2 = var0.getMethod();
         if (var2 == null) {
            return 0;
         } else {
            Integer var3 = (Integer)var2.invoke((Object)null, var1);
            return var3;
         }
      } catch (Throwable var4) {
         handleMethodException(var4, (Object)null, var0, var1);
         return 0;
      }
   }

   public static float invokeStaticFloat(ReflectorMethod var0, Object[] var1) {
      try {
         Method var2 = var0.getMethod();
         if (var2 == null) {
            return 0.0F;
         } else {
            Float var3 = (Float)var2.invoke((Object)null, var1);
            return var3;
         }
      } catch (Throwable var4) {
         handleMethodException(var4, (Object)null, var0, var1);
         return 0.0F;
      }
   }

   public static double invokeStaticDouble(ReflectorMethod var0, Object[] var1) {
      try {
         Method var2 = var0.getMethod();
         if (var2 == null) {
            return (double)0.0F;
         } else {
            Double var3 = (Double)var2.invoke((Object)null, var1);
            return var3;
         }
      } catch (Throwable var4) {
         handleMethodException(var4, (Object)null, var0, var1);
         return (double)0.0F;
      }
   }

   public static String invokeStaticString(ReflectorMethod var0, Object[] var1) {
      try {
         Method var2 = var0.getMethod();
         if (var2 == null) {
            return null;
         } else {
            String var3 = (String)var2.invoke((Object)null, var1);
            return var3;
         }
      } catch (Throwable var4) {
         handleMethodException(var4, (Object)null, var0, var1);
         return null;
      }
   }

   public static Object invokeStaticObject(ReflectorMethod var0, Object[] var1) {
      try {
         Method var2 = var0.getMethod();
         if (var2 == null) {
            return null;
         } else {
            Object var3 = var2.invoke((Object)null, var1);
            return var3;
         }
      } catch (Throwable var4) {
         handleMethodException(var4, (Object)null, var0, var1);
         return null;
      }
   }

   public static void invoke(Object var0, ReflectorMethod var1, Object[] var2) {
      try {
         if (var0 == null) {
            return;
         }

         Method var3 = var1.getMethod();
         if (var3 == null) {
            return;
         }

         var3.invoke(var0, var2);
      } catch (Throwable var4) {
         handleMethodException(var4, var0, var1, var2);
      }

   }

   public static boolean invokeBoolean(Object var0, ReflectorMethod var1, Object[] var2) {
      try {
         Method var3 = var1.getMethod();
         if (var3 == null) {
            return false;
         } else {
            Boolean var4 = (Boolean)var3.invoke(var0, var2);
            return var4;
         }
      } catch (Throwable var5) {
         handleMethodException(var5, var0, var1, var2);
         return false;
      }
   }

   public static int invokeInt(Object var0, ReflectorMethod var1, Object[] var2) {
      try {
         Method var3 = var1.getMethod();
         if (var3 == null) {
            return 0;
         } else {
            Integer var4 = (Integer)var3.invoke(var0, var2);
            return var4;
         }
      } catch (Throwable var5) {
         handleMethodException(var5, var0, var1, var2);
         return 0;
      }
   }

   public static float invokeFloat(Object var0, ReflectorMethod var1, Object[] var2) {
      try {
         Method var3 = var1.getMethod();
         if (var3 == null) {
            return 0.0F;
         } else {
            Float var4 = (Float)var3.invoke(var0, var2);
            return var4;
         }
      } catch (Throwable var5) {
         handleMethodException(var5, var0, var1, var2);
         return 0.0F;
      }
   }

   public static double invokeDouble(Object var0, ReflectorMethod var1, Object[] var2) {
      try {
         Method var3 = var1.getMethod();
         if (var3 == null) {
            return (double)0.0F;
         } else {
            Double var4 = (Double)var3.invoke(var0, var2);
            return var4;
         }
      } catch (Throwable var5) {
         handleMethodException(var5, var0, var1, var2);
         return (double)0.0F;
      }
   }

   public static String invokeString(Object var0, ReflectorMethod var1, Object[] var2) {
      try {
         Method var3 = var1.getMethod();
         if (var3 == null) {
            return null;
         } else {
            String var4 = (String)var3.invoke(var0, var2);
            return var4;
         }
      } catch (Throwable var5) {
         handleMethodException(var5, var0, var1, var2);
         return null;
      }
   }

   public static Object invokeObject(Object var0, ReflectorMethod var1, Object[] var2) {
      try {
         Method var3 = var1.getMethod();
         if (var3 == null) {
            return null;
         } else {
            Object var4 = var3.invoke(var0, var2);
            return var4;
         }
      } catch (Throwable var5) {
         handleMethodException(var5, var0, var1, var2);
         return null;
      }
   }

   public static Object getObjectForReflectorField(ReflectorField var0) {
      return getFieldValue((Object)null, var0);
   }

   public static Object getFieldValue(Object var0, ReflectorField var1) {
      try {
         Field var2 = var1.getField();
         if (var2 == null) {
            return null;
         } else {
            Object var3 = var2.get(var0);
            return var3;
         }
      } catch (Throwable var4) {
         OptiFineLogger.errorWithThrowable("", var4);
         return null;
      }
   }

   public static boolean isReflectorField(ReflectorField var0, boolean var1) {
      try {
         Field var2 = var0.getField();
         if (var2 == null) {
            return var1;
         } else {
            boolean var3 = var2.getBoolean((Object)null);
            return var3;
         }
      } catch (Throwable var4) {
         OptiFineLogger.errorWithThrowable("", var4);
         return var1;
      }
   }

   public static boolean getFieldBoolean(Object var0, ReflectorField var1, boolean var2) {
      try {
         Field var3 = var1.getField();
         if (var3 == null) {
            return var2;
         } else {
            boolean var4 = var3.getBoolean(var0);
            return var4;
         }
      } catch (Throwable var5) {
         OptiFineLogger.errorWithThrowable("", var5);
         return var2;
      }
   }

   public static Object getFieldValue(ReflectionFieldGroup var0, int var1) {
      ReflectorField var2 = var0.computeReflectorField(var1);
      return var2 == null ? null : getObjectForReflectorField(var2);
   }

   public static Object getFieldValue(Object var0, ReflectionFieldGroup var1, int var2) {
      ReflectorField var3 = var1.computeReflectorField(var2);
      return var3 == null ? null : getFieldValue(var0, var3);
   }

   public static float getFieldFloat(Object var0, ReflectorField var1, float var2) {
      try {
         Field var3 = var1.getField();
         if (var3 == null) {
            return var2;
         } else {
            float var4 = var3.getFloat(var0);
            return var4;
         }
      } catch (Throwable var5) {
         OptiFineLogger.errorWithThrowable("", var5);
         return var2;
      }
   }

   public static int getFieldInt(Object var0, ReflectorField var1, int var2) {
      try {
         Field var3 = var1.getField();
         if (var3 == null) {
            return var2;
         } else {
            int var4 = var3.getInt(var0);
            return var4;
         }
      } catch (Throwable var5) {
         OptiFineLogger.errorWithThrowable("", var5);
         return var2;
      }
   }

   public static long getFieldLong(Object var0, ReflectorField var1, long var2) {
      try {
         Field var4 = var1.getField();
         if (var4 == null) {
            return var2;
         } else {
            long var5 = var4.getLong(var0);
            return var5;
         }
      } catch (Throwable var7) {
         OptiFineLogger.errorWithThrowable("", var7);
         return var2;
      }
   }

   public static boolean isReflectorField(ReflectorField var0, Object var1) {
      return setFieldValue((Object)null, var0, var1);
   }

   public static boolean setFieldValue(Object var0, ReflectorField var1, Object var2) {
      try {
         Field var3 = var1.getField();
         if (var3 == null) {
            return false;
         } else {
            var3.set(var0, var2);
            return true;
         }
      } catch (Throwable var4) {
         OptiFineLogger.errorWithThrowable("", var4);
         return false;
      }
   }

   public static boolean isReflectorField(ReflectorField var0, int var1) {
      return setFieldInt((Object)null, var0, var1);
   }

   public static boolean setFieldInt(Object var0, ReflectorField var1, int var2) {
      try {
         Field var3 = var1.getField();
         if (var3 == null) {
            return false;
         } else {
            var3.setInt(var0, var2);
            return true;
         }
      } catch (Throwable var4) {
         OptiFineLogger.errorWithThrowable("", var4);
         return false;
      }
   }

   public static boolean isReflectorConstructor(ReflectorConstructor var0, Object[] var1) {
      Object var2 = newInstance(var0, var1);
      return var2 != null && postForgeEvent(var2);
   }

   public static boolean postForgeEvent(Object var0) {
      if (var0 == null) {
         return false;
      } else {
         Object var1 = getObjectForReflectorField(reflectorField_17);
         if (var1 == null) {
            return false;
         } else {
            Object var2 = invokeObject(var1, reflectorMethod_6, new Object[]{var0});
            if (!(var2 instanceof Boolean)) {
               return false;
            } else {
               Boolean var3 = (Boolean)var2;
               return var3;
            }
         }
      }
   }

   public static Object newInstance(ReflectorConstructor var0, Object[] var1) {
      Constructor var2 = var0.getConstructor();
      if (var2 == null) {
         return null;
      } else {
         try {
            Object var3 = var2.newInstance(var1);
            return var3;
         } catch (Throwable var4) {
            handleConstructorException(var4, var0, var1);
            return null;
         }
      }
   }

   public static boolean matches(Class[] var0, Class[] var1) {
      if (var0.length != var1.length) {
         return false;
      } else {
         for(int var3 = 0; var3 < var1.length; ++var3) {
            Class var4 = var0[var3];
            Class var5 = var1[var3];
            if (var4 != var5) {
               return false;
            }
         }

         return true;
      }
   }

   public static void logMethodResult(boolean var0, String var1, ReflectorMethod var2, Object[] var3, Object var4) {
      String var5 = var2.getMethod().getDeclaringClass().getName();
      String var6 = var2.getMethod().getName();
      String var7 = "";
      if (var0) {
         var7 = " static";
      }

      String var10004 = ArrayUtil.joinObjects(var3);
      String var8 = String.valueOf(var4);
      String var9 = var10004;
      OptiFineLogger.info(var1 + var7 + " " + var5 + "." + var6 + "(" + var9 + ") => " + var8);
   }

   public static void logMethodCall(boolean var0, String var1, ReflectorMethod var2, Object[] var3) {
      String var4 = var2.getMethod().getDeclaringClass().getName();
      String var5 = var2.getMethod().getName();
      String var6 = "";
      if (var0) {
         var6 = " static";
      }

      OptiFineLogger.info(var1 + var6 + " " + var4 + "." + var5 + "(" + ArrayUtil.joinObjects(var3) + ")");
   }

   public static void logFieldValue(boolean var0, String var1, ReflectorField var2, Object var3) {
      String var4 = var2.getField().getDeclaringClass().getName();
      String var5 = var2.getField().getName();
      String var6 = "";
      if (var0) {
         var6 = " static";
      }

      String var7 = String.valueOf(var3);
      OptiFineLogger.info(var1 + var6 + " " + var4 + "." + var5 + " => " + var7);
   }

   public static void handleMethodException(Throwable var0, Object var1, ReflectorMethod var2, Object[] var3) {
      if (var0 instanceof InvocationTargetException) {
         Throwable var5 = var0.getCause();
         if (var5 instanceof RuntimeException) {
            RuntimeException var6 = (RuntimeException)var5;
            throw var6;
         }

         OptiFineLogger.errorWithThrowable("", var0);
      } else {
         OptiFineLogger.warn("*** Exception outside of method ***");
         OptiFineLogger.warn("Method deactivated: " + String.valueOf(var2.getMethod()));
         var2.invalidate();
         if (var0 instanceof IllegalArgumentException) {
            OptiFineLogger.warn("*** IllegalArgumentException ***");
            OptiFineLogger.warn("Method: " + String.valueOf(var2.getMethod()));
            OptiFineLogger.warn("Object: " + String.valueOf(var1));
            OptiFineLogger.warn("Parameter classes: " + ArrayUtil.joinObjects(computeObjArray(var3)));
            OptiFineLogger.warn("Parameters: " + ArrayUtil.joinObjects(var3));
         }

         OptiFineLogger.warnWithThrowable("", var0);
      }

   }

   public static void handleConstructorException(Throwable var0, ReflectorConstructor var1, Object[] var2) {
      if (var0 instanceof InvocationTargetException) {
         OptiFineLogger.errorWithThrowable("", var0);
      } else {
         OptiFineLogger.warn("*** Exception outside of constructor ***");
         OptiFineLogger.warn("Constructor deactivated: " + String.valueOf(var1.getConstructor()));
         var1.invalidate();
         if (var0 instanceof IllegalArgumentException) {
            OptiFineLogger.warn("*** IllegalArgumentException ***");
            OptiFineLogger.warn("Constructor: " + String.valueOf(var1.getConstructor()));
            OptiFineLogger.warn("Parameter classes: " + ArrayUtil.joinObjects(computeObjArray(var2)));
            OptiFineLogger.warn("Parameters: " + ArrayUtil.joinObjects(var2));
         }

         OptiFineLogger.warnWithThrowable("", var0);
      }

   }

   public static Object[] computeObjArray(Object[] var0) {
      if (var0 == null) {
         return new Class[0];
      } else {
         Class[] var2 = new Class[var0.length];

         for(int var3 = 0; var3 < var2.length; ++var3) {
            Object var4 = var0[var3];
            if (var4 != null) {
               var2[var3] = var4.getClass();
            }
         }

         return var2;
      }
   }

   public static ReflectorField[] computeReflectorFieldArray(ReflectorClass var0, Class var1, int var2) {
      ReflectorField[] var4 = new ReflectorField[var2];

      for(int var5 = 0; var5 < var4.length; ++var5) {
         var4[var5] = new ReflectorField(var0, var1, var5);
      }

      return var4;
   }

   public static boolean logInfo(String var0) {
      LOGGER.info("[OptiFine] " + var0);
      return true;
   }

   public static boolean logTask(String var0) {
      OptiFineLogTask var1 = new OptiFineLogTask(var0);
      ReflectionCleanupManager.processIReflector(var1);
      return true;
   }

   static {
      FORGE_LOGGED = logInfo("*** Reflector Forge ***");
      reflectorClass = new ReflectorClass("mods.betterfoliage.client.BetterFoliageClient");
      reflectorClass_2 = new ReflectorClass("net.minecraftforge.fml.common.asm.transformers.BlamingTransformer");
      reflectorMethod = new ReflectorMethod(reflectorClass_2, "onCrash");
      reflectorClass_3 = new ReflectorClass("net.minecraftforge.event.world.ChunkWatchEvent$UnWatch");
      reflectorConstructor = new ReflectorConstructor(reflectorClass_3, new Class[]{ChunkCoordIntPair.class, EntityPlayerMP.class});
      reflectorClass_4 = new ReflectorClass("net.minecraftforge.fml.relauncher.CoreModManager");
      reflectorMethod_2 = new ReflectorMethod(reflectorClass_4, "onCrash");
      reflectorClass_5 = new ReflectorClass("net.minecraftforge.common.DimensionManager");
      reflectorMethod_3 = new ReflectorMethod(reflectorClass_5, "createProviderFor");
      reflectorMethod_4 = new ReflectorMethod(reflectorClass_5, "getStaticDimensionIDs");
      reflectorClass_6 = new ReflectorClass("net.minecraftforge.client.event.GuiScreenEvent$DrawScreenEvent$Pre");
      reflectorConstructor_2 = new ReflectorConstructor(reflectorClass_6, new Class[]{GuiScreen.class, Integer.TYPE, Integer.TYPE, Float.TYPE});
      reflectorClass_7 = new ReflectorClass("net.minecraftforge.client.event.GuiScreenEvent$DrawScreenEvent$Post");
      reflectorConstructor_3 = new ReflectorConstructor(reflectorClass_7, new Class[]{GuiScreen.class, Integer.TYPE, Integer.TYPE, Float.TYPE});
      reflectorClass_8 = new ReflectorClass("net.minecraftforge.client.event.EntityViewRenderEvent$CameraSetup");
      reflectorConstructor_4 = new ReflectorConstructor(reflectorClass_8, new Class[]{EntityRenderer.class, Entity.class, Block.class, Double.TYPE, Float.TYPE, Float.TYPE, Float.TYPE});
      reflectorField = new ReflectorField(reflectorClass_8, "yaw");
      reflectorField_2 = new ReflectorField(reflectorClass_8, "pitch");
      reflectorField_3 = new ReflectorField(reflectorClass_8, "roll");
      reflectorClass_9 = new ReflectorClass("net.minecraftforge.client.event.EntityViewRenderEvent$FogColors");
      reflectorConstructor_5 = new ReflectorConstructor(reflectorClass_9, new Class[]{EntityRenderer.class, Entity.class, Block.class, Double.TYPE, Float.TYPE, Float.TYPE, Float.TYPE});
      reflectorField_4 = new ReflectorField(reflectorClass_9, "red");
      reflectorField_5 = new ReflectorField(reflectorClass_9, "green");
      reflectorField_6 = new ReflectorField(reflectorClass_9, "blue");
      reflectorClass_10 = new ReflectorClass("net.minecraftforge.fml.common.eventhandler.Event");
      reflectorMethod_5 = new ReflectorMethod(reflectorClass_10, "isCanceled");
      reflectorClass_11 = new ReflectorClass("net.minecraftforge.fml.common.eventhandler.EventBus");
      reflectorMethod_6 = new ReflectorMethod(reflectorClass_11, "post");
      reflectorClass_12 = new ReflectorClass("net.minecraftforge.fml.common.eventhandler.Event$Result");
      reflectorField_7 = new ReflectorField(reflectorClass_12, "DENY");
      reflectorField_8 = new ReflectorField(reflectorClass_12, "ALLOW");
      reflectorField_9 = new ReflectorField(reflectorClass_12, "DEFAULT");
      reflectorClass_13 = new ReflectorClass("net.minecraftforge.common.property.ExtendedBlockState");
      reflectorConstructor_6 = new ReflectorConstructor(reflectorClass_13, new Class[]{Block.class, IProperty[].class, ReflectTypeDescriptor[].class});
      reflectorClass_14 = new ReflectorClass("net.minecraftforge.fml.client.FMLClientHandler");
      reflectorMethod_7 = new ReflectorMethod(reflectorClass_14, "instance");
      reflectorMethod_8 = new ReflectorMethod(reflectorClass_14, "handleLoadingScreen");
      reflectorMethod_9 = new ReflectorMethod(reflectorClass_14, "isLoading");
      reflectorMethod_10 = new ReflectorMethod(reflectorClass_14, "trackBrokenTexture");
      reflectorMethod_11 = new ReflectorMethod(reflectorClass_14, "trackMissingTexture");
      reflectorClass_15 = new ReflectorClass("net.minecraftforge.fml.common.FMLCommonHandler");
      reflectorMethod_12 = new ReflectorMethod(reflectorClass_15, "callFuture");
      reflectorMethod_13 = new ReflectorMethod(reflectorClass_15, "enhanceCrashReport");
      reflectorMethod_14 = new ReflectorMethod(reflectorClass_15, "getBrandings");
      reflectorMethod_15 = new ReflectorMethod(reflectorClass_15, "handleServerAboutToStart");
      reflectorMethod_16 = new ReflectorMethod(reflectorClass_15, "handleServerStarting");
      reflectorMethod_17 = new ReflectorMethod(reflectorClass_15, "instance");
      reflectorClass_16 = new ReflectorClass(BiomeGenBase.class);
      reflectorMethod_18 = new ReflectorMethod(reflectorClass_16, "getWaterColorMultiplier");
      reflectorClass_17 = new ReflectorClass(Block.class);
      reflectorMethod_19 = new ReflectorMethod(reflectorClass_17, "addDestroyEffects");
      reflectorMethod_20 = new ReflectorMethod(reflectorClass_17, "addHitEffects");
      reflectorMethod_21 = new ReflectorMethod(reflectorClass_17, "canCreatureSpawn");
      reflectorMethod_22 = new ReflectorMethod(reflectorClass_17, "canRenderInLayer", new Class[]{EnumWorldBlockLayer.class});
      reflectorMethod_23 = new ReflectorMethod(reflectorClass_17, "doesSideBlockRendering");
      reflectorMethod_24 = new ReflectorMethod(reflectorClass_17, "getBedDirection");
      reflectorMethod_25 = new ReflectorMethod(reflectorClass_17, "getExtendedState");
      reflectorMethod_26 = new ReflectorMethod(reflectorClass_17, "getLightOpacity", new Class[]{IBlockAccess.class, BlockPos.class});
      reflectorMethod_27 = new ReflectorMethod(reflectorClass_17, "getLightValue", new Class[]{IBlockAccess.class, BlockPos.class});
      reflectorMethod_28 = new ReflectorMethod(reflectorClass_17, "hasTileEntity", new Class[]{IBlockState.class});
      reflectorMethod_29 = new ReflectorMethod(reflectorClass_17, "isAir");
      reflectorMethod_30 = new ReflectorMethod(reflectorClass_17, "isBed");
      reflectorMethod_31 = new ReflectorMethod(reflectorClass_17, "isBedFoot");
      reflectorMethod_32 = new ReflectorMethod(reflectorClass_17, "isSideSolid");
      reflectorClass_18 = new ReflectorClass(ChunkCache.class);
      reflectorMethod_33 = new ReflectorMethod(reflectorClass_18, "isSideSolid");
      reflectorClass_19 = new ReflectorClass(Entity.class);
      reflectorMethod_34 = new ReflectorMethod(reflectorClass_19, "canRiderInteract");
      reflectorField_10 = new ReflectorField(reflectorClass_19, "captureDrops");
      reflectorField_11 = new ReflectorField(reflectorClass_19, "capturedDrops");
      reflectorMethod_35 = new ReflectorMethod(reflectorClass_19, "shouldRenderInPass");
      reflectorMethod_36 = new ReflectorMethod(reflectorClass_19, "shouldRiderSit");
      reflectorClass_20 = new ReflectorClass("net.minecraftforge.event.ForgeEventFactory");
      reflectorMethod_37 = new ReflectorMethod(reflectorClass_20, "canEntityDespawn");
      reflectorMethod_38 = new ReflectorMethod(reflectorClass_20, "canEntitySpawn");
      reflectorMethod_39 = new ReflectorMethod(reflectorClass_20, "doSpecialSpawn", new Class[]{EntityLiving.class, World.class, Float.TYPE, Float.TYPE, Float.TYPE});
      reflectorMethod_40 = new ReflectorMethod(reflectorClass_20, "getMaxSpawnPackSize");
      reflectorMethod_41 = new ReflectorMethod(reflectorClass_20, "renderBlockOverlay");
      reflectorMethod_42 = new ReflectorMethod(reflectorClass_20, "renderFireOverlay");
      reflectorMethod_43 = new ReflectorMethod(reflectorClass_20, "renderWaterOverlay");
      reflectorClass_21 = new ReflectorClass("net.minecraftforge.common.ForgeHooks");
      reflectorMethod_44 = new ReflectorMethod(reflectorClass_21, "onLivingAttack");
      reflectorMethod_45 = new ReflectorMethod(reflectorClass_21, "onLivingDeath");
      reflectorMethod_46 = new ReflectorMethod(reflectorClass_21, "onLivingDrops");
      reflectorMethod_47 = new ReflectorMethod(reflectorClass_21, "onLivingFall");
      reflectorMethod_48 = new ReflectorMethod(reflectorClass_21, "onLivingHurt");
      reflectorMethod_49 = new ReflectorMethod(reflectorClass_21, "onLivingJump");
      reflectorMethod_50 = new ReflectorMethod(reflectorClass_21, "onLivingSetAttackTarget");
      reflectorMethod_51 = new ReflectorMethod(reflectorClass_21, "onLivingUpdate");
      reflectorClass_22 = new ReflectorClass("net.minecraftforge.client.ForgeHooksClient");
      reflectorMethod_52 = new ReflectorMethod(reflectorClass_22, "applyTransform", new Class[]{MatrixState.class, Optional.class});
      reflectorMethod_53 = new ReflectorMethod(reflectorClass_22, "dispatchRenderLast");
      reflectorMethod_54 = new ReflectorMethod(reflectorClass_22, "drawScreen");
      reflectorMethod_55 = new ReflectorMethod(reflectorClass_22, "fillNormal");
      reflectorMethod_56 = new ReflectorMethod(reflectorClass_22, "handleCameraTransforms");
      reflectorMethod_57 = new ReflectorMethod(reflectorClass_22, "getArmorModel");
      reflectorMethod_58 = new ReflectorMethod(reflectorClass_22, "getArmorTexture");
      reflectorMethod_59 = new ReflectorMethod(reflectorClass_22, "getFogDensity");
      reflectorMethod_60 = new ReflectorMethod(reflectorClass_22, "getFOVModifier");
      reflectorMethod_61 = new ReflectorMethod(reflectorClass_22, "getMatrix", new Class[]{ModelRotation.class});
      reflectorMethod_62 = new ReflectorMethod(reflectorClass_22, "getOffsetFOV");
      reflectorMethod_63 = new ReflectorMethod(reflectorClass_22, "loadEntityShader");
      reflectorMethod_64 = new ReflectorMethod(reflectorClass_22, "onDrawBlockHighlight");
      reflectorMethod_65 = new ReflectorMethod(reflectorClass_22, "onFogRender");
      reflectorMethod_66 = new ReflectorMethod(reflectorClass_22, "onTextureStitchedPre");
      reflectorMethod_67 = new ReflectorMethod(reflectorClass_22, "onTextureStitchedPost");
      reflectorMethod_68 = new ReflectorMethod(reflectorClass_22, "orientBedCamera");
      reflectorMethod_69 = new ReflectorMethod(reflectorClass_22, "putQuadColor");
      reflectorMethod_70 = new ReflectorMethod(reflectorClass_22, "renderFirstPersonHand");
      reflectorMethod_71 = new ReflectorMethod(reflectorClass_22, "renderMainMenu");
      reflectorMethod_72 = new ReflectorMethod(reflectorClass_22, "setRenderLayer");
      reflectorMethod_73 = new ReflectorMethod(reflectorClass_22, "setRenderPass");
      reflectorMethod_74 = new ReflectorMethod(reflectorClass_22, "transform");
      reflectorClass_23 = new ReflectorClass(Item.class);
      reflectorField_12 = new ReflectorField(reflectorClass_23, "delegate");
      reflectorMethod_75 = new ReflectorMethod(reflectorClass_23, "getDurabilityForDisplay");
      reflectorMethod_76 = new ReflectorMethod(reflectorClass_23, "getModel");
      reflectorMethod_77 = new ReflectorMethod(reflectorClass_23, "onEntitySwing");
      reflectorMethod_78 = new ReflectorMethod(reflectorClass_23, "shouldCauseReequipAnimation");
      reflectorMethod_79 = new ReflectorMethod(reflectorClass_23, "showDurabilityBar");
      reflectorClass_24 = new ReflectorClass("net.minecraftforge.common.ForgeModContainer");
      reflectorField_13 = new ReflectorField(reflectorClass_24, "forgeLightPipelineEnabled");
      reflectorClass_25 = new ReflectorClass(PotionEffect.class);
      reflectorMethod_80 = new ReflectorMethod(reflectorClass_25, "isCurativeItem");
      reflectorClass_26 = new ReflectorClass(TileEntity.class);
      reflectorMethod_81 = new ReflectorMethod(reflectorClass_26, "canRenderBreaking");
      reflectorMethod_82 = new ReflectorMethod(reflectorClass_26, "getRenderBoundingBox");
      reflectorMethod_83 = new ReflectorMethod(reflectorClass_26, "hasFastRenderer");
      reflectorMethod_84 = new ReflectorMethod(reflectorClass_26, "shouldRenderInPass");
      reflectorClass_27 = new ReflectorClass(VertexFormatElement$EnumUsage.class);
      reflectorMethod_85 = new ReflectorMethod(reflectorClass_27, "preDraw");
      reflectorMethod_86 = new ReflectorMethod(reflectorClass_27, "postDraw");
      reflectorClass_28 = new ReflectorClass(World.class);
      reflectorMethod_87 = new ReflectorMethod(reflectorClass_28, "countEntities", new Class[]{EnumCreatureType.class, Boolean.TYPE});
      reflectorMethod_88 = new ReflectorMethod(reflectorClass_28, "getPerWorldStorage");
      reflectorClass_29 = new ReflectorClass(WorldProvider.class);
      reflectorMethod_89 = new ReflectorMethod(reflectorClass_29, "getCloudRenderer");
      reflectorMethod_90 = new ReflectorMethod(reflectorClass_29, "getSkyRenderer");
      reflectorMethod_91 = new ReflectorMethod(reflectorClass_29, "getWeatherRenderer");
      reflectorMethod_92 = new ReflectorMethod(reflectorClass_29, "getSaveFolder");
      reflectorClass_30 = new ReflectorClass("net.minecraftforge.fml.client.GuiModList");
      reflectorConstructor_7 = new ReflectorConstructor(reflectorClass_30, new Class[]{GuiScreen.class});
      reflectorClass_31 = new ReflectorClass("net.minecraftforge.client.model.IColoredBakedQuad");
      reflectorClass_32 = new ReflectorClass("net.minecraftforge.common.property.IExtendedBlockState");
      reflectorMethod_93 = new ReflectorMethod(reflectorClass_32, "getClean");
      reflectorClass_33 = new ReflectorClass("net.minecraftforge.client.model.IModel");
      reflectorMethod_94 = new ReflectorMethod(reflectorClass_33, "getTextures");
      reflectorClass_34 = new ReflectorClass("net.minecraftforge.client.IRenderHandler");
      reflectorMethod_95 = new ReflectorMethod(reflectorClass_34, "render");
      reflectorClass_35 = new ReflectorClass("net.minecraftforge.client.ItemModelMesherForge");
      reflectorConstructor_8 = new ReflectorConstructor(reflectorClass_35, new Class[]{ModelManager.class});
      reflectorClass_36 = new ReflectorClass("net.minecraft.launchwrapper.Launch");
      reflectorField_14 = new ReflectorField(reflectorClass_36, "blackboard");
      reflectorClass_37 = new ReflectorClass("net.minecraftforge.client.model.pipeline.LightUtil");
      reflectorField_15 = new ReflectorField(reflectorClass_37, "itemConsumer");
      reflectorMethod_96 = new ReflectorMethod(reflectorClass_37, "putBakedQuad");
      reflectorMethod_97 = new ReflectorMethod(reflectorClass_37, "renderQuadColor");
      reflectorField_16 = new ReflectorField(reflectorClass_37, "tessellator");
      reflectorClass_38 = new ReflectorClass("net.minecraftforge.fml.common.Loader");
      reflectorMethod_98 = new ReflectorMethod(reflectorClass_38, "getActiveModList");
      reflectorMethod_99 = new ReflectorMethod(reflectorClass_38, "instance");
      reflectorClass_39 = new ReflectorClass("net.minecraftforge.common.MinecraftForge");
      reflectorField_17 = new ReflectorField(reflectorClass_39, "EVENT_BUS");
      reflectorClass_40 = new ReflectorClass("net.minecraftforge.client.MinecraftForgeClient");
      reflectorMethod_100 = new ReflectorMethod(reflectorClass_40, "getRenderPass");
      reflectorMethod_101 = new ReflectorMethod(reflectorClass_40, "onRebuildChunk");
      reflectorClass_41 = new ReflectorClass("net.minecraftforge.fml.common.ModContainer");
      reflectorMethod_102 = new ReflectorMethod(reflectorClass_41, "getModId");
      reflectorClass_42 = new ReflectorClass("net.minecraftforge.client.model.ModelLoader");
      reflectorField_18 = new ReflectorField(reflectorClass_42, "stateModels");
      reflectorMethod_103 = new ReflectorMethod(reflectorClass_42, "onRegisterItems");
      reflectorMethod_104 = new ReflectorMethod(reflectorClass_42, "getInventoryVariant");
      reflectorField_19 = new ReflectorField(reflectorClass_42, "textures");
      reflectorClass_43 = new ReflectorClass("net.minecraftforge.client.model.ModelLoader$VanillaLoader");
      reflectorField_20 = new ReflectorField(reflectorClass_43, "instance");
      reflectorMethod_105 = new ReflectorMethod(reflectorClass_43, "loadModel");
      reflectorClass_44 = new ReflectorClass("net.minecraftforge.client.event.RenderBlockOverlayEvent$OverlayType");
      reflectorField_21 = new ReflectorField(reflectorClass_44, "BLOCK");
      reflectorClass_45 = new ReflectorClass("net.minecraftforge.fml.client.registry.RenderingRegistry");
      reflectorMethod_106 = new ReflectorMethod(reflectorClass_45, "loadEntityRenderers", new Class[]{RenderManager.class, Map.class});
      reflectorClass_46 = new ReflectorClass("net.minecraftforge.client.event.RenderItemInFrameEvent");
      reflectorConstructor_9 = new ReflectorConstructor(reflectorClass_46, new Class[]{EntityItemFrame.class, RenderItemFrame.class});
      reflectorClass_47 = new ReflectorClass("net.minecraftforge.client.event.RenderLivingEvent$Pre");
      reflectorConstructor_10 = new ReflectorConstructor(reflectorClass_47, new Class[]{EntityLivingBase.class, RendererLivingEntity.class, Double.TYPE, Double.TYPE, Double.TYPE});
      reflectorClass_48 = new ReflectorClass("net.minecraftforge.client.event.RenderLivingEvent$Post");
      reflectorConstructor_11 = new ReflectorConstructor(reflectorClass_48, new Class[]{EntityLivingBase.class, RendererLivingEntity.class, Double.TYPE, Double.TYPE, Double.TYPE});
      reflectorClass_49 = new ReflectorClass("net.minecraftforge.client.event.RenderLivingEvent$Specials$Pre");
      reflectorConstructor_12 = new ReflectorConstructor(reflectorClass_49, new Class[]{EntityLivingBase.class, RendererLivingEntity.class, Double.TYPE, Double.TYPE, Double.TYPE});
      reflectorClass_50 = new ReflectorClass("net.minecraftforge.client.event.RenderLivingEvent$Specials$Post");
      reflectorConstructor_13 = new ReflectorConstructor(reflectorClass_50, new Class[]{EntityLivingBase.class, RendererLivingEntity.class, Double.TYPE, Double.TYPE, Double.TYPE});
      reflectorClass_51 = new ReflectorClass("net.minecraftforge.fml.client.SplashProgress");
      reflectorClass_52 = new ReflectorClass("net.minecraftforge.event.world.WorldEvent$Load");
      reflectorConstructor_14 = new ReflectorConstructor(reflectorClass_52, new Class[]{World.class});
      VANILLA_LOGGED = logInfo("*** Reflector Vanilla ***");
      reflectorClass_53 = new ReflectorClass(ChunkProviderClient.class);
      reflectorField_22 = new ReflectorField(reflectorClass_53, LongHashMap.class);
      reflectorClass_54 = new ReflectorClass(EntityVillager.class);
      reflectorField_23 = new ReflectorField(new client.util.ReflectorFieldLocator(EntityVillager.class, new Class[0], Integer.TYPE, new Class[]{Integer.TYPE, Boolean.TYPE, Boolean.TYPE, InventoryBasic.class}, "EntityVillager.careerId"));
      reflectorField_24 = new ReflectorField(new client.util.ReflectorFieldLocator(EntityVillager.class, new Class[]{Integer.TYPE}, Integer.TYPE, new Class[]{Boolean.TYPE, Boolean.TYPE, InventoryBasic.class}, "EntityVillager.careerLevel"));
      reflectorClass_55 = new ReflectorClass(GuiBeacon.class);
      reflectorField_25 = new ReflectorField(reflectorClass_55, IInventory.class);
      reflectorClass_56 = new ReflectorClass(GuiBrewingStand.class);
      reflectorField_26 = new ReflectorField(reflectorClass_56, IInventory.class);
      reflectorClass_57 = new ReflectorClass(GuiChest.class);
      reflectorField_27 = new ReflectorField(reflectorClass_57, IInventory.class, 1);
      reflectorClass_58 = new ReflectorClass(GuiEnchantment.class);
      reflectorField_28 = new ReflectorField(reflectorClass_58, IWorldNameable.class);
      reflectorClass_59 = new ReflectorClass(GuiFurnace.class);
      reflectorField_29 = new ReflectorField(reflectorClass_59, IInventory.class);
      reflectorClass_60 = new ReflectorClass(GuiHopper.class);
      reflectorField_30 = new ReflectorField(reflectorClass_60, IInventory.class, 1);
      reflectorClass_61 = new ReflectorClass(GuiMainMenu.class);
      reflectorField_31 = new ReflectorField(reflectorClass_61, String.class);
      reflectorClass_62 = new ReflectorClass(Minecraft.class);
      reflectorField_32 = new ReflectorField(reflectorClass_62, DefaultResourcePack.class);
      reflectorClass_63 = new ReflectorClass(net.minecraft.client.model.ModelHumanoidHead.class);
      reflectorField_33 = new ReflectorField(reflectorClass_63, ModelRenderer.class);
      reflectorClass_64 = new ReflectorClass(ModelBat.class);
      reflectionFieldGroup = new ReflectionFieldGroup(reflectorClass_64, ModelRenderer.class, 6);
      reflectorClass_65 = new ReflectorClass(ModelBlaze.class);
      reflectorField_34 = new ReflectorField(reflectorClass_65, ModelRenderer.class);
      reflectorField_35 = new ReflectorField(reflectorClass_65, ModelRenderer[].class);
      reflectorClass_66 = new ReflectorClass(ModelBlock.class);
      reflectorField_36 = new ReflectorField(reflectorClass_66, ResourceLocation.class);
      reflectorField_37 = new ReflectorField(reflectorClass_66, Map.class);
      reflectorClass_67 = new ReflectorClass(ModelDragon.class);
      reflectionFieldGroup_2 = new ReflectionFieldGroup(reflectorClass_67, ModelRenderer.class, 12);
      reflectorClass_68 = new ReflectorClass(ModelEnderCrystal.class);
      reflectionFieldGroup_3 = new ReflectionFieldGroup(reflectorClass_68, ModelRenderer.class, 3);
      reflectorClass_69 = new ReflectorClass(RenderEnderCrystal.class);
      reflectorField_38 = new ReflectorField(reflectorClass_69, ModelBase.class, 0);
      reflectorClass_70 = new ReflectorClass(ModelEnderMite.class);
      reflectorField_39 = new ReflectorField(reflectorClass_70, ModelRenderer[].class);
      reflectorClass_71 = new ReflectorClass(ModelGhast.class);
      reflectorField_40 = new ReflectorField(reflectorClass_71, ModelRenderer.class);
      reflectorField_41 = new ReflectorField(reflectorClass_71, ModelRenderer[].class);
      reflectorClass_72 = new ReflectorClass(ModelGuardian.class);
      reflectorField_42 = new ReflectorField(reflectorClass_72, ModelRenderer.class, 0);
      reflectorField_43 = new ReflectorField(reflectorClass_72, ModelRenderer.class, 1);
      reflectorField_44 = new ReflectorField(reflectorClass_72, ModelRenderer[].class, 0);
      reflectorField_45 = new ReflectorField(reflectorClass_72, ModelRenderer[].class, 1);
      reflectorClass_73 = new ReflectorClass(net.minecraft.client.model.ModelHorse.class);
      reflectionFieldGroup_4 = new ReflectionFieldGroup(reflectorClass_73, ModelRenderer.class, 39);
      reflectorClass_74 = new ReflectorClass(RenderLeashKnot.class);
      reflectorField_46 = new ReflectorField(reflectorClass_74, ModelLeashKnot.class);
      reflectorClass_75 = new ReflectorClass(ModelMagmaCube.class);
      reflectorField_47 = new ReflectorField(reflectorClass_75, ModelRenderer.class);
      reflectorField_48 = new ReflectorField(reflectorClass_75, ModelRenderer[].class);
      reflectorClass_76 = new ReflectorClass(ModelOcelot.class);
      reflectionFieldGroup_5 = new ReflectionFieldGroup(reflectorClass_76, ModelRenderer.class, 8);
      reflectorClass_77 = new ReflectorClass(ModelRabbit.class);
      reflectionFieldGroup_6 = new ReflectionFieldGroup(reflectorClass_77, ModelRenderer.class, 12);
      reflectorClass_78 = new ReflectorClass(net.minecraft.client.model.ModelSilverfish.class);
      reflectorField_49 = new ReflectorField(reflectorClass_78, ModelRenderer[].class, 0);
      reflectorField_50 = new ReflectorField(reflectorClass_78, ModelRenderer[].class, 1);
      reflectorClass_79 = new ReflectorClass(ModelSlime.class);
      reflectionFieldGroup_7 = new ReflectionFieldGroup(reflectorClass_79, ModelRenderer.class, 4);
      reflectorClass_80 = new ReflectorClass(ModelSquid.class);
      reflectorField_51 = new ReflectorField(reflectorClass_80, ModelRenderer.class);
      reflectorField_52 = new ReflectorField(reflectorClass_80, ModelRenderer[].class);
      reflectorClass_81 = new ReflectorClass(ModelWitch.class);
      reflectorField_53 = new ReflectorField(reflectorClass_81, ModelRenderer.class, 0);
      reflectorField_54 = new ReflectorField(reflectorClass_81, ModelRenderer.class, 1);
      reflectorClass_82 = new ReflectorClass(ModelWither.class);
      reflectorField_55 = new ReflectorField(reflectorClass_82, ModelRenderer[].class, 0);
      reflectorField_56 = new ReflectorField(reflectorClass_82, ModelRenderer[].class, 1);
      reflectorClass_83 = new ReflectorClass(net.minecraft.client.model.ModelWolf.class);
      reflectorField_57 = new ReflectorField(reflectorClass_83, ModelRenderer.class, 6);
      reflectorField_58 = new ReflectorField(reflectorClass_83, ModelRenderer.class, 7);
      reflectorClass_84 = new ReflectorClass("optifine.OptiFineClassTransformer");
      reflectorField_59 = new ReflectorField(reflectorClass_84, "instance");
      reflectorMethod_107 = new ReflectorMethod(reflectorClass_84, "getOptiFineResource");
      reflectorClass_85 = new ReflectorClass(RenderBoat.class);
      reflectorField_60 = new ReflectorField(reflectorClass_85, ModelBase.class);
      reflectorClass_86 = new ReflectorClass(RenderMinecart.class);
      reflectorField_61 = new ReflectorField(reflectorClass_86, ModelBase.class);
      reflectorClass_87 = new ReflectorClass(RenderWitherSkull.class);
      reflectorField_62 = new ReflectorField(reflectorClass_87, net.minecraft.client.model.ModelSkeletonHead.class);
      reflectorClass_88 = new ReflectorClass(TileEntityBannerRenderer.class);
      reflectorField_63 = new ReflectorField(reflectorClass_88, ModelBanner.class);
      reflectorClass_89 = new ReflectorClass(TileEntityBeacon.class);
      reflectorField_64 = new ReflectorField(reflectorClass_89, String.class);
      reflectorClass_90 = new ReflectorClass(TileEntityBrewingStand.class);
      reflectorField_65 = new ReflectorField(reflectorClass_90, String.class);
      reflectorClass_91 = new ReflectorClass(TileEntityChestRenderer.class);
      reflectorField_66 = new ReflectorField(reflectorClass_91, ModelChest.class, 0);
      reflectorField_67 = new ReflectorField(reflectorClass_91, ModelChest.class, 1);
      reflectorClass_92 = new ReflectorClass(TileEntityEnchantmentTable.class);
      reflectorField_68 = new ReflectorField(reflectorClass_92, String.class);
      reflectorClass_93 = new ReflectorClass(TileEntityEnchantmentTableRenderer.class);
      reflectorField_69 = new ReflectorField(reflectorClass_93, ModelBook.class);
      reflectorClass_94 = new ReflectorClass(TileEntityEnderChestRenderer.class);
      reflectorField_70 = new ReflectorField(reflectorClass_94, ModelChest.class);
      reflectorClass_95 = new ReflectorClass(TileEntityFurnace.class);
      reflectorField_71 = new ReflectorField(reflectorClass_95, String.class);
      reflectorClass_96 = new ReflectorClass(TileEntitySignRenderer.class);
      reflectorField_72 = new ReflectorField(reflectorClass_96, ModelSign.class);
      reflectorClass_97 = new ReflectorClass(TileEntitySkullRenderer.class);
      reflectorField_73 = new ReflectorField(reflectorClass_97, net.minecraft.client.model.ModelSkeletonHead.class, 0);
      reflectorField_74 = new ReflectorField(reflectorClass_97, net.minecraft.client.model.ModelSkeletonHead.class, 1);
   }
}
