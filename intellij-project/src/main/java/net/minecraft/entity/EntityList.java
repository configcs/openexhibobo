package net.minecraft.entity;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.entity.ai.EntityMinecartMobSpawner;
import net.minecraft.entity.boss.EntityDragon;
import net.minecraft.entity.boss.EntityWither;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.item.EntityEnderCrystal;
import net.minecraft.entity.item.EntityEnderEye;
import net.minecraft.entity.item.EntityEnderPearl;
import net.minecraft.entity.item.EntityExpBottle;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.entity.item.EntityFireworkRocket;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityItemFrame;
import net.minecraft.entity.item.EntityMinecart$EnumMinecartType;
import net.minecraft.entity.item.EntityMinecartChest;
import net.minecraft.entity.item.EntityMinecartEmpty;
import net.minecraft.entity.item.EntityMinecartFurnace;
import net.minecraft.entity.item.EntityMinecartHopper;
import net.minecraft.entity.item.EntityMinecartTNT;
import net.minecraft.entity.item.EntityPainting;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityBlaze;
import net.minecraft.entity.monster.EntityCaveSpider;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityEndermite;
import net.minecraft.entity.monster.EntityGhast;
import net.minecraft.entity.monster.EntityGiantZombie;
import net.minecraft.entity.monster.EntityGuardian;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityMagmaCube;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.EntitySilverfish;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.monster.EntitySlime;
import net.minecraft.entity.monster.EntitySnowman;
import net.minecraft.entity.monster.EntitySpider;
import net.minecraft.entity.monster.EntityWitch;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityBat;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityHorse;
import net.minecraft.entity.passive.EntityMooshroom;
import net.minecraft.entity.passive.EntityOcelot;
import net.minecraft.entity.passive.EntityPig;
import net.minecraft.entity.passive.EntityRabbit;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntitySquid;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.entity.projectile.EntityLargeFireball;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.entity.projectile.EntitySnowball;
import net.minecraft.entity.projectile.EntityWitherSkull;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class EntityList {
   public static final Logger logger = LogManager.getLogger();
   public static final Map stringToClassMapping = Maps.newHashMap();
   public static final Map classToStringMapping = Maps.newHashMap();
   public static final Map idToClassMapping = Maps.newHashMap();
   public static final Map classToIDMapping = Maps.newHashMap();
   public static final Map stringToIDMapping = Maps.newHashMap();
   public static final Map entityEggs = Maps.newLinkedHashMap();

   public static void addMapping(Class var0, String var1, int var2) {
      if (stringToClassMapping.containsKey(var1)) {
         throw new IllegalArgumentException("ID is already registered: " + var1);
      } else if (idToClassMapping.containsKey(var2)) {
         throw new IllegalArgumentException("ID is already registered: " + var2);
      } else if (var2 == 0) {
         throw new IllegalArgumentException("Cannot register to reserved id: " + var2);
      } else if (var0 == null) {
         throw new IllegalArgumentException("Cannot register null clazz for id: " + var2);
      } else {
         stringToClassMapping.put(var1, var0);
         classToStringMapping.put(var0, var1);
         idToClassMapping.put(var2, var0);
         classToIDMapping.put(var0, var2);
         stringToIDMapping.put(var1, var2);
      }
   }

   public static void addMapping(Class var0, String var1, int var2, int var3, int var4) {
      addMapping(var0, var1, var2);
      entityEggs.put(var2, new EntityList$EntityEggInfo(var2, var3, var4));
   }

   public static Entity createEntityByName(String var0, World var1) {
      Entity var2 = null;

      try {
         Class var3 = (Class)stringToClassMapping.get(var0);
         if (var3 != null) {
            var2 = (Entity)var3.getConstructor(World.class).newInstance(var1);
         }
      } catch (Exception var4) {
         var4.printStackTrace();
      }

      return var2;
   }

   public static Entity createEntityFromNBT(NBTTagCompound var0, World var1) {
      Entity var3 = null;
      if ("Minecart".equals(var0.getString("id"))) {
         var0.setString("id", EntityMinecart$EnumMinecartType.byNetworkID(var0.getInteger("Type")).getName());
         var0.removeTag("Type");
      }

      try {
         Class var4 = (Class)stringToClassMapping.get(var0.getString("id"));
         if (var4 != null) {
            var3 = (Entity)var4.getConstructor(World.class).newInstance(var1);
         }
      } catch (Exception var5) {
         var5.printStackTrace();
      }

      if (var3 != null) {
         var3.readFromNBT(var0);
      } else {
         logger.warn("Skipping Entity with id " + var0.getString("id"));
      }

      return var3;
   }

   public static Entity createEntityByID(int var0, World var1) {
      Entity var2 = null;

      try {
         Class var3 = getClassFromID(var0);
         if (var3 != null) {
            var2 = (Entity)var3.getConstructor(World.class).newInstance(var1);
         }
      } catch (Exception var4) {
         var4.printStackTrace();
      }

      if (var2 == null) {
         logger.warn("Skipping Entity with id " + var0);
      }

      return var2;
   }

   public static int getEntityID(Entity var0) {
      Integer var1 = (Integer)classToIDMapping.get(var0.getClass());
      return var1 == null ? 0 : var1;
   }

   public static Class getClassFromID(int var0) {
      return (Class)idToClassMapping.get(var0);
   }

   public static String getEntityString(Entity var0) {
      return (String)classToStringMapping.get(var0.getClass());
   }

   public static int getIDFromString(String var0) {
      Integer var1 = (Integer)stringToIDMapping.get(var0);
      return var1 == null ? 90 : var1;
   }

   public static String getStringFromID(int var0) {
      return (String)classToStringMapping.get(getClassFromID(var0));
   }

   public static void d() {
   }

   public static List getEntityNameList() {
      Set var1 = stringToClassMapping.keySet();
      ArrayList var2 = Lists.newArrayList();

      for(String var4 : client.util.DecompilerRuntime.<String>asIterable(var1)) {
         Class var5 = (Class)stringToClassMapping.get(var4);
         if ((var5.getModifiers() & 1024) != 1024) {
            var2.add(var4);
         }
      }

      var2.add("LightningBolt");
      return var2;
   }

   public static boolean isStringEntityName(Entity var0, String var1) {
      String var3 = getEntityString(var0);
      if (var3 == null && var0 instanceof EntityPlayer) {
         var3 = "Player";
      } else if (var3 == null && var0 instanceof EntityLightningBolt) {
         var3 = "LightningBolt";
      }

      return var1.equals(var3);
   }

   public static boolean isStringValidEntityName(String var0) {
      return "Player".equals(var0) || getEntityNameList().contains(var0);
   }

   static {
      addMapping(EntityItem.class, "Item", 1);
      addMapping(EntityXPOrb.class, "XPOrb", 2);
      addMapping(EntityEgg.class, "ThrownEgg", 7);
      addMapping(EntityLeashKnot.class, "LeashKnot", 8);
      addMapping(EntityPainting.class, "Painting", 9);
      addMapping(EntityArrow.class, "Arrow", 10);
      addMapping(EntitySnowball.class, "Snowball", 11);
      addMapping(EntityLargeFireball.class, "Fireball", 12);
      addMapping(EntitySmallFireball.class, "SmallFireball", 13);
      addMapping(EntityEnderPearl.class, "ThrownEnderpearl", 14);
      addMapping(EntityEnderEye.class, "EyeOfEnderSignal", 15);
      addMapping(EntityPotion.class, "ThrownPotion", 16);
      addMapping(EntityExpBottle.class, "ThrownExpBottle", 17);
      addMapping(EntityItemFrame.class, "ItemFrame", 18);
      addMapping(EntityWitherSkull.class, "WitherSkull", 19);
      addMapping(EntityTNTPrimed.class, "PrimedTnt", 20);
      addMapping(EntityFallingBlock.class, "FallingSand", 21);
      addMapping(EntityFireworkRocket.class, "FireworksRocketEntity", 22);
      addMapping(EntityArmorStand.class, "ArmorStand", 30);
      addMapping(EntityBoat.class, "Boat", 41);
      addMapping(EntityMinecartEmpty.class, EntityMinecart$EnumMinecartType.RIDEABLE.getName(), 42);
      addMapping(EntityMinecartChest.class, EntityMinecart$EnumMinecartType.CHEST.getName(), 43);
      addMapping(EntityMinecartFurnace.class, EntityMinecart$EnumMinecartType.FURNACE.getName(), 44);
      addMapping(EntityMinecartTNT.class, EntityMinecart$EnumMinecartType.TNT.getName(), 45);
      addMapping(EntityMinecartHopper.class, EntityMinecart$EnumMinecartType.HOPPER.getName(), 46);
      addMapping(EntityMinecartMobSpawner.class, EntityMinecart$EnumMinecartType.SPAWNER.getName(), 47);
      addMapping(EntityMinecartCommandBlock.class, EntityMinecart$EnumMinecartType.COMMAND_BLOCK.getName(), 40);
      addMapping(EntityLiving.class, "Mob", 48);
      addMapping(EntityMob.class, "Monster", 49);
      addMapping(EntityCreeper.class, "Creeper", 50, (int)-7989173039288965365L, 0);
      addMapping(EntitySkeleton.class, "Skeleton", 51, (int)2788369519641477569L, (int)820022235925924169L);
      addMapping(EntitySpider.class, "Spider", 52, (int)4144627527789587751L, (int)9195156816150400526L);
      addMapping(EntityGiantZombie.class, "Giant", 53);
      addMapping(EntityZombie.class, "Zombie", 54, (int)6287130538436243375L, (int)-6395100157914276763L);
      addMapping(EntitySlime.class, "Slime", 55, (int)-6339221830237052866L, (int)8510067759583772526L);
      addMapping(EntityGhast.class, "Ghast", 56, (int)-1985333922296628743L, (int)128833179052981436L);
      addMapping(EntityPigZombie.class, "PigZombie", 57, (int)-3014860166086880365L, (int)-7483564077540937431L);
      addMapping(EntityEnderman.class, "Enderman", 58, (int)-214523785253612010L, 0);
      addMapping(EntityCaveSpider.class, "CaveSpider", 59, (int)-8141430544760290738L, (int)8442332955642695182L);
      addMapping(EntitySilverfish.class, "Silverfish", 60, (int)-6750756684480745874L, (int)-8118190343575293904L);
      addMapping(EntityBlaze.class, "Blaze", 61, (int)4308046558059213313L, (int)-7198639168338003842L);
      addMapping(EntityMagmaCube.class, "LavaSlime", 62, (int)3156635550487937024L, (int)8926688933152881664L);
      addMapping(EntityDragon.class, "EnderDragon", 63);
      addMapping(EntityWither.class, "WitherBoss", 64);
      addMapping(EntityBat.class, "Bat", 65, (int)8742616534734356016L, (int)6283798515693850383L);
      addMapping(EntityWitch.class, "Witch", 66, (int)-6816989890552266752L, (int)-278676784037126082L);
      addMapping(EntityEndermite.class, "Endermite", 67, (int)7554691016596788758L, (int)225752324422659694L);
      addMapping(EntityGuardian.class, "Guardian", 68, (int)-752089799051279758L, (int)-3947300499510690512L);
      addMapping(EntityPig.class, "Pig", 90, (int)1593934407342794146L, (int)-4865837572827684001L);
      addMapping(EntitySheep.class, "Sheep", 91, (int)-2098921118488860697L, (int)632562134831576501L);
      addMapping(EntityCow.class, "Cow", 92, (int)7246891708590601766L, (int)5955032581809480097L);
      addMapping(EntityChicken.class, "Chicken", 93, (int)7429879314228814241L, (int)4445959864899796992L);
      addMapping(EntitySquid.class, "Squid", 94, (int)4864975066101857101L, (int)1421405669838325913L);
      addMapping(EntityWolf.class, "Wolf", 95, (int)7455473097363674067L, (int)5564203679001522070L);
      addMapping(EntityMooshroom.class, "MushroomCow", 96, (int)2768254813402566416L, (int)6544777216989312951L);
      addMapping(EntitySnowman.class, "SnowMan", 97);
      addMapping(EntityOcelot.class, "Ozelot", 98, (int)-1579420978378711427L, (int)-858470280638086092L);
      addMapping(EntityIronGolem.class, "VillagerGolem", 99);
      addMapping(EntityHorse.class, "EntityHorse", 100, (int)-5438934300588204419L, (int)705236086740149504L);
      addMapping(EntityRabbit.class, "Rabbit", 101, (int)3385191011085541184L, (int)4549808866983102513L);
      addMapping(EntityVillager.class, "Villager", 120, (int)5021205064137980979L, (int)-3988305033325343886L);
      addMapping(EntityEnderCrystal.class, "EnderCrystal", 200);
   }
}
