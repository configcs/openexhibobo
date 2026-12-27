package net.minecraft.client.resources;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import net.minecraft.client.resources.data.IMetadataSerializer;
import net.minecraft.client.resources.data.LanguageMetadataSection;
import net.minecraft.util.StringTranslate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class LanguageManager implements IResourceManagerReloadListener {
   public static final Logger logger = LogManager.getLogger();
   public final IMetadataSerializer theMetadataSerializer;
   public String currentLanguage;
   public static final Locale currentLocale = new Locale();
   public Map languageMap = Maps.newHashMap();

   public LanguageManager(IMetadataSerializer var1, String var2) {
      this.theMetadataSerializer = var1;
      this.currentLanguage = var2;
      I18n.setLocale(currentLocale);
   }

   public void parseLanguageMetadata(List var1) {
      this.languageMap.clear();
      Iterator var3 = var1.iterator();
      if (var3.hasNext()) {
         IResourcePack var4 = (IResourcePack)var3.next();

         try {
            LanguageMetadataSection var5 = (LanguageMetadataSection)var4.getPackMetadata(this.theMetadataSerializer, "language");
            if (var5 != null) {
               Iterator var6 = var5.getLanguages().iterator();
               if (var6.hasNext()) {
                  Language var7 = (Language)var6.next();
                  if (!this.languageMap.containsKey(var7.getLanguageCode())) {
                     this.languageMap.put(var7.getLanguageCode(), var7);
                  }
               }
            }
         } catch (RuntimeException var8) {
            logger.warn("Unable to parse metadata section of resourcepack: " + var4.getPackName(), var8);
         } catch (IOException var9) {
            logger.warn("Unable to parse metadata section of resourcepack: " + var4.getPackName(), var9);
         }
      }

   }

   public void onResourceManagerReload(IResourceManager var1) {
      ArrayList var2 = Lists.newArrayList(new String[]{"en_US"});
      if (!"en_US".equals(this.currentLanguage)) {
         var2.add(this.currentLanguage);
      }

      currentLocale.loadLocaleDataFiles(var1, var2);
      StringTranslate.replaceWith(currentLocale.properties);
   }

   public boolean isCurrentLocaleUnicode() {
      return currentLocale.isUnicode();
   }

   public boolean isCurrentLanguageBidirectional() {
      return this.getCurrentLanguage() != null && this.getCurrentLanguage().isBidirectional();
   }

   public void setCurrentLanguage(Language var1) {
      this.currentLanguage = var1.getLanguageCode();
   }

   public Language getCurrentLanguage() {
      return this.languageMap.containsKey(this.currentLanguage) ? (Language)this.languageMap.get(this.currentLanguage) : (Language)this.languageMap.get("en_US");
   }

   public SortedSet getLanguages() {
      return Sets.newTreeSet(this.languageMap.values());
   }
}
