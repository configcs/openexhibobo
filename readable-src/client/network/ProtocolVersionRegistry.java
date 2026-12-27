package client.network;

import com.viaversion.viaversion.api.protocol.version.ProtocolVersion;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

public class ProtocolVersionRegistry {
   public static final ProtocolVersionRegistry INSTANCE;
   public static final ProtocolVersionRegistry INSTANCE_2;
   public static final ProtocolVersionRegistry INSTANCE_3;
   public static final ProtocolVersionRegistry INSTANCE_4;
   public static final ProtocolVersionRegistry INSTANCE_5;
   public static final ProtocolVersionRegistry INSTANCE_6;
   public static final ProtocolVersionRegistry INSTANCE_7;
   public static final ProtocolVersionRegistry INSTANCE_8;
   public static final ProtocolVersionRegistry INSTANCE_9;
   public static final ProtocolVersionRegistry INSTANCE_10;
   public static final ProtocolVersionRegistry INSTANCE_11;
   public static final ProtocolVersionRegistry INSTANCE_12;
   public static final ProtocolVersionRegistry INSTANCE_13;
   public static final ProtocolVersionRegistry INSTANCE_14;
   public static final ProtocolVersionRegistry INSTANCE_15;
   public static final ProtocolVersionRegistry INSTANCE_16;
   public static final ProtocolVersionRegistry INSTANCE_17;
   public static final ProtocolVersionRegistry INSTANCE_18;
   public static final ProtocolVersionRegistry INSTANCE_19;
   public static final ProtocolVersionRegistry INSTANCE_20;
   public static final ProtocolVersionRegistry INSTANCE_21;
   public static final ProtocolVersionRegistry INSTANCE_22;
   public static final ProtocolVersionRegistry INSTANCE_23;
   public static final ProtocolVersionRegistry INSTANCE_24;
   public static final ProtocolVersionRegistry INSTANCE_25;
   public static final ProtocolVersionRegistry INSTANCE_26;
   public static final ProtocolVersionRegistry INSTANCE_27;
   public static final ProtocolVersionRegistry INSTANCE_28;
   public static final ProtocolVersionRegistry INSTANCE_29;
   public static final ProtocolVersionRegistry INSTANCE_30;
   public static final ProtocolVersionRegistry INSTANCE_31;
   public static final ProtocolVersionRegistry INSTANCE_32;
   public static final ProtocolVersionRegistry INSTANCE_33;
   public static final ProtocolVersionRegistry INSTANCE_34;
   public static final ProtocolVersionRegistry INSTANCE_35;
   public static final ProtocolVersionRegistry INSTANCE_36;
   public static final ProtocolVersionRegistry INSTANCE_37;
   public static final ProtocolVersionRegistry INSTANCE_38;
   public static final ProtocolVersionRegistry INSTANCE_39;
   public static final ProtocolVersionRegistry INSTANCE_40;
   public static final ProtocolVersionRegistry INSTANCE_41;
   public static final ProtocolVersionRegistry INSTANCE_42;
   public static final ProtocolVersionRegistry INSTANCE_43;
   public static final ProtocolVersionRegistry INSTANCE_44;
   public static final ProtocolVersionRegistry INSTANCE_45;
   public static final ProtocolVersionRegistry INSTANCE_46;
   public static final ProtocolVersionRegistry INSTANCE_47;
   public static final ProtocolVersionRegistry INSTANCE_48;
   public static final List VERSIONS;
   public final String releaseName;
   public final String releaseDate;
   public final ProtocolVersion protocolVersion;

   public ProtocolVersionRegistry(String var1, String var2, ProtocolVersion var3) {
      this.releaseName = var1;
      this.releaseDate = var2;
      this.protocolVersion = var3;
   }

   public String getText() {
      return this.releaseName;
   }

   public String getText_2() {
      return this.releaseDate;
   }

   public ProtocolVersion getProtocolVersion() {
      return this.protocolVersion;
   }

   public static ProtocolVersionRegistry getProtocolVersionRegistryForProtocolVersion(ProtocolVersion var0) {
      Iterator var2 = VERSIONS.iterator();
      if (var2.hasNext()) {
         ProtocolVersionRegistry var3 = (ProtocolVersionRegistry)var2.next();
         if (var3.getProtocolVersion().getName().equals(var0.getName())) {
            return var3;
         }
      }

      return null;
   }

   static {
      INSTANCE = new ProtocolVersionRegistry("The Copper Age", "September 30, 2025", ProtocolVersion.v1_21_9);
      INSTANCE_2 = new ProtocolVersionRegistry("Chase the Skies", "June 30, 2025", ProtocolVersion.v1_21_7);
      INSTANCE_3 = new ProtocolVersionRegistry("Chase the Skies", "June 17, 2025", ProtocolVersion.v1_21_6);
      INSTANCE_4 = new ProtocolVersionRegistry("Spring to Life", "March 25, 2025", ProtocolVersion.v1_21_5);
      INSTANCE_5 = new ProtocolVersionRegistry("The Garden Awakens", "December 3, 2024", ProtocolVersion.v1_21_4);
      INSTANCE_6 = new ProtocolVersionRegistry("Bundles of Bravery", "October 22, 2024", ProtocolVersion.v1_21_2);
      INSTANCE_7 = new ProtocolVersionRegistry("Tricky Trials", "June 13, 2024", ProtocolVersion.v1_21);
      INSTANCE_8 = new ProtocolVersionRegistry("Trails & Tales", "April 23, 2024", ProtocolVersion.v1_20_5);
      INSTANCE_9 = new ProtocolVersionRegistry("Trails & Tales", "December 5, 2023", ProtocolVersion.v1_20_3);
      INSTANCE_10 = new ProtocolVersionRegistry("Trails & Tales", "September 21, 2023", ProtocolVersion.v1_20_2);
      INSTANCE_11 = new ProtocolVersionRegistry("Trails & Tales", "16 May, 2023", ProtocolVersion.v1_20);
      INSTANCE_12 = new ProtocolVersionRegistry("The Wild Update", "14 March, 2022", ProtocolVersion.v1_19_4);
      INSTANCE_13 = new ProtocolVersionRegistry("The Wild Update", "August 5, 2022 - December 17, 2022", ProtocolVersion.v1_19_3);
      INSTANCE_14 = new ProtocolVersionRegistry("The Wild Update", "July 27, 2022 - August 5, 2022", ProtocolVersion.v1_19_1);
      INSTANCE_15 = new ProtocolVersionRegistry("The Wild Update", "June 7, 2022", ProtocolVersion.v1_19);
      INSTANCE_16 = new ProtocolVersionRegistry("Caves & Cliffs: Part II", "February 28, 2022", ProtocolVersion.v1_18_2);
      INSTANCE_17 = new ProtocolVersionRegistry("Caves & Cliffs: Part II", "November 30, 2021 - December 10, 2021", ProtocolVersion.v1_18);
      INSTANCE_18 = new ProtocolVersionRegistry("Caves & Cliffs: Part I", "July 6, 2021", ProtocolVersion.v1_17_1);
      INSTANCE_19 = new ProtocolVersionRegistry("Caves & Cliffs: Part I", "June 8, 2021", ProtocolVersion.v1_17);
      INSTANCE_20 = new ProtocolVersionRegistry("Nether Update", "November 2, 2020 - January 13, 2021", ProtocolVersion.v1_16_4);
      INSTANCE_21 = new ProtocolVersionRegistry("Nether Update", "September 7, 2020", ProtocolVersion.v1_16_3);
      INSTANCE_22 = new ProtocolVersionRegistry("Nether Update", "August 11, 2020", ProtocolVersion.v1_16_2);
      INSTANCE_23 = new ProtocolVersionRegistry("Nether Update", "June 24, 2020", ProtocolVersion.v1_16_1);
      INSTANCE_24 = new ProtocolVersionRegistry("Nether Update", "June 23, 2020", ProtocolVersion.v1_16);
      INSTANCE_25 = new ProtocolVersionRegistry("Buzzy Bees", "January 21, 2020", ProtocolVersion.v1_15_2);
      INSTANCE_26 = new ProtocolVersionRegistry("Buzzy Bees", "December 17, 2019", ProtocolVersion.v1_15_1);
      INSTANCE_27 = new ProtocolVersionRegistry("Buzzy Bees", "December 10, 2019", ProtocolVersion.v1_15);
      INSTANCE_28 = new ProtocolVersionRegistry("Village & Pillage", "July 19, 2019", ProtocolVersion.v1_14_4);
      INSTANCE_29 = new ProtocolVersionRegistry("Village & Pillage", "June 24, 2019", ProtocolVersion.v1_14_3);
      INSTANCE_30 = new ProtocolVersionRegistry("Village & Pillage", "May 27, 2019", ProtocolVersion.v1_14_2);
      INSTANCE_31 = new ProtocolVersionRegistry("Village & Pillage", "May 13, 2019", ProtocolVersion.v1_14_1);
      INSTANCE_32 = new ProtocolVersionRegistry("Village & Pillage", "April 23, 2019", ProtocolVersion.v1_14);
      INSTANCE_33 = new ProtocolVersionRegistry("Update Aquatic", "October 22, 2018", ProtocolVersion.v1_13_2);
      INSTANCE_34 = new ProtocolVersionRegistry("Update Aquatic", "August 22, 2018", ProtocolVersion.v1_13_1);
      INSTANCE_35 = new ProtocolVersionRegistry("Update Aquatic", "July 18, 2018", ProtocolVersion.v1_13);
      INSTANCE_36 = new ProtocolVersionRegistry("World of Color Update", "September 18, 2017", ProtocolVersion.v1_12_2);
      INSTANCE_37 = new ProtocolVersionRegistry("World of Color Update", "August 3, 2017", ProtocolVersion.v1_12_1);
      INSTANCE_38 = new ProtocolVersionRegistry("World of Color Update", "June 7, 2017", ProtocolVersion.v1_12);
      INSTANCE_39 = new ProtocolVersionRegistry("Exploration Update", "December 20, 2016 - December 21, 2016", ProtocolVersion.v1_11_1);
      INSTANCE_40 = new ProtocolVersionRegistry("Exploration Update", "November 14, 2016", ProtocolVersion.v1_11);
      INSTANCE_41 = new ProtocolVersionRegistry("Frostburn Update", "June 8, 2016 - June 23, 2016", ProtocolVersion.v1_10);
      INSTANCE_42 = new ProtocolVersionRegistry("Combat Update", "May 10, 2016", ProtocolVersion.v1_9_3);
      INSTANCE_43 = new ProtocolVersionRegistry("Combat Update", "March 30, 2016", ProtocolVersion.v1_9_2);
      INSTANCE_44 = new ProtocolVersionRegistry("Combat Update", "March 30, 2016", ProtocolVersion.v1_9_1);
      INSTANCE_45 = new ProtocolVersionRegistry("Combat Update", "February 29, 2016", ProtocolVersion.v1_9);
      INSTANCE_46 = new ProtocolVersionRegistry("Bountiful Update", "September 2, 2014 - December 9, 2015", ProtocolVersion.v1_8);
      INSTANCE_47 = new ProtocolVersionRegistry("The Update that Changed the World", "April 9, 2014 - June 26, 2014", ProtocolVersion.v1_7_6);
      INSTANCE_48 = new ProtocolVersionRegistry("The Update that Changed the World", "October 22, 2013 - February 26, 2014", ProtocolVersion.v1_7_2);
      VERSIONS = Arrays.asList(INSTANCE_48, INSTANCE_47, INSTANCE_46, INSTANCE_45, INSTANCE_44, INSTANCE_43, INSTANCE_42, INSTANCE_41, INSTANCE_40, INSTANCE_39, INSTANCE_38, INSTANCE_37, INSTANCE_36, INSTANCE_35, INSTANCE_34, INSTANCE_33, INSTANCE_32, INSTANCE_31, INSTANCE_30, INSTANCE_29, INSTANCE_28, INSTANCE_27, INSTANCE_26, INSTANCE_25, INSTANCE_24, INSTANCE_23, INSTANCE_22, INSTANCE_21, INSTANCE_20, INSTANCE_19, INSTANCE_18, INSTANCE_17, INSTANCE_16, INSTANCE_15, INSTANCE_14, INSTANCE_13, INSTANCE_12, INSTANCE_11, INSTANCE_10, INSTANCE_9, INSTANCE_8, INSTANCE_7, INSTANCE_6, INSTANCE_5, INSTANCE_4, INSTANCE_3, INSTANCE_2, INSTANCE);
   }
}
