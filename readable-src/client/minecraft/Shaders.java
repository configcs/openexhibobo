package client.minecraft;

import client.minecraft.optifine.ShaderOptionMatcher;
import client.minecraft.optifine.ShaderSetting;
import client.minecraft.optifine.ShaderUniformRegistry;
import client.minecraft.optifine.UniformIntTracker;
import client.misc.FloatTriple;
import client.misc.GlInternalFormat;
import client.misc.GlPixelType;
import client.network.via.InternalResourceProvider;
import client.util.AlphaTestState;
import client.util.BlendState;
import client.util.BooleanExpression;
import client.util.BooleanShaderOption;
import client.util.GlTextureTarget;
import client.util.LanguageFileLoader;
import client.util.RateLimiter;
import client.util.ShaderPackParser;
import client.util.ShaderPackParserHelper;
import client.util.ShaderPackProfile;
import client.util.ShaderPackSource;
import client.util.ShaderPackZip;
import client.util.ShaderPreprocessor;
import client.util.ShaderProgramType;
import client.util.ShaderUniform2i;
import client.util.ShaderUniformMatrix4;
import client.util.ShaderUniformVec3;
import client.util.SmoothedValueCache;
import client.util.StringPathUtils;
import client.util.TextureFormat;
import client.util.TextureUnit;
import com.google.common.base.Charsets;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.client.renderer.EntityRenderer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.resources.data.TextureMetadataSection;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.src.Config;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.apache.commons.io.IOUtils;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ARBGeometryShader4;
import org.lwjgl.opengl.ARBShaderObjects;
import org.lwjgl.opengl.ARBVertexShader;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.util.glu.GLU;
import org.lwjgl.util.vector.Vector4f;

public class Shaders {
   static Minecraft mc = Minecraft.getMinecraft();
   static EntityRenderer entityRenderer;
   public static boolean isInitializedOnce = false;
   public static boolean isShaderPackInitialized = false;
   public static ContextCapabilities contextCapabilities;
   public static String glVersionString;
   public static String glVendorString;
   public static String glRendererString;
   public static boolean hasGlGenMipmap = false;
   public static int countResetDisplayLists = 0;
   public static int renderDisplayWidth = 0;
   public static int renderDisplayHeight = 0;
   public static int renderWidth = 0;
   public static int renderHeight = 0;
   public static boolean isRenderingWorld = false;
   public static boolean isRenderingSky = false;
   public static boolean isCompositeRendered = false;
   public static boolean isRenderingDfb = false;
   public static boolean isShadowPass = false;
   public static boolean isEntitiesGlowing = false;
   public static boolean isSleeping;
   public static boolean isRenderingFirstPersonHand;
   public static boolean isHandRenderedMain;
   public static boolean isHandRenderedOff;
   public static boolean skipRenderHandMain;
   public static boolean skipRenderHandOff;
   public static boolean renderItemKeepDepthMask = false;
   public static boolean itemToRenderMainTranslucent = false;
   public static boolean itemToRenderOffTranslucent = false;
   static float[] amountArray = new float[4];
   static float[] amountArray_2 = new float[4];
   static float[] amountArray_3 = new float[4];
   static float[] amountArray_4 = new float[4];
   static float[] amountArray_5 = new float[4];
   static float[] amountArray_6 = new float[]{0.0F, 100.0F, 0.0F, 0.0F};
   static float[] amountArray_7 = new float[]{0.0F, 100.0F, 0.0F, 0.0F};
   static float[] amountArray_8 = new float[]{0.0F, -100.0F, 0.0F, 0.0F};
   public static float[] amountArray_9 = new float[16];
   static float clearColorR;
   static float clearColorG;
   static float clearColorB;
   static float skyColorR;
   static float skyColorG;
   static float skyColorB;
   static long worldTime = 0L;
   static long lastWorldTime = 0L;
   static long diffWorldTime = 0L;
   static float celestialAngle = 0.0F;
   static float sunAngle = 0.0F;
   static float shadowAngle = 0.0F;
   static int moonPhase = 0;
   static long systemTime = 0L;
   static long lastSystemTime = 0L;
   static long diffSystemTime = 0L;
   static int frameCounter = 0;
   static float frameTime = 0.0F;
   static float frameTimeCounter = 0.0F;
   static int systemTimeInt32 = 0;
   static float rainStrength = 0.0F;
   static float wetness = 0.0F;
   public static float wetnessHalfLife = 600.0F;
   public static float drynessHalfLife = 200.0F;
   public static float eyeBrightnessHalfLife = 10.0F;
   static boolean useWetness = false;
   static int isEyeInWater = 0;
   static int eyeBrightness = 0;
   static float eyeBrightnessFadeX = 0.0F;
   static float eyeBrightnessFadeY = 0.0F;
   static float eyePosY = 0.0F;
   static float centerDepth = 0.0F;
   static float centerDepthSmooth = 0.0F;
   static float centerDepthSmoothHalfLife = 1.0F;
   static boolean centerDepthSmoothEnabled = false;
   static int superSamplingLevel = 1;
   static float nightVision = 0.0F;
   static float blindness = 0.0F;
   static boolean lightmapEnabled = false;
   static boolean fogEnabled = true;
   public static int entityAttrib = 10;
   public static int midTexCoordAttrib = 11;
   public static int tangentAttrib = 12;
   public static boolean useEntityAttrib = false;
   public static boolean useMidTexCoordAttrib = false;
   public static boolean useTangentAttrib = false;
   public static boolean progUseEntityAttrib = false;
   public static boolean progUseMidTexCoordAttrib = false;
   public static boolean progUseTangentAttrib = false;
   public static boolean progArbGeometryShader4 = false;
   public static int progMaxVerticesOut = 3;
   public static boolean hasGeometryShaders = false;
   public static int atlasSizeX = 0;
   public static int atlasSizeY = 0;
   public static ShaderUniformRegistry shaderUniformRegistry = new ShaderUniformRegistry();
   public static ShaderUniform4f shaderUniform4f = shaderUniformRegistry.computeShaderUniform4f("entityColor");
   public static UniformIntTracker uniformIntTracker = shaderUniformRegistry.computeUniformIntTracker("entityId");
   public static UniformIntTracker uniformIntTracker_2 = shaderUniformRegistry.computeUniformIntTracker("blockEntityId");
   public static UniformIntTracker uniformIntTracker_3 = shaderUniformRegistry.computeUniformIntTracker("texture");
   public static UniformIntTracker uniformIntTracker_4 = shaderUniformRegistry.computeUniformIntTracker("lightmap");
   public static UniformIntTracker uniformIntTracker_5 = shaderUniformRegistry.computeUniformIntTracker("normals");
   public static UniformIntTracker uniformIntTracker_6 = shaderUniformRegistry.computeUniformIntTracker("specular");
   public static UniformIntTracker uniformIntTracker_7 = shaderUniformRegistry.computeUniformIntTracker("shadow");
   public static UniformIntTracker uniformIntTracker_8 = shaderUniformRegistry.computeUniformIntTracker("watershadow");
   public static UniformIntTracker uniformIntTracker_9 = shaderUniformRegistry.computeUniformIntTracker("shadowtex0");
   public static UniformIntTracker uniformIntTracker_10 = shaderUniformRegistry.computeUniformIntTracker("shadowtex1");
   public static UniformIntTracker uniformIntTracker_11 = shaderUniformRegistry.computeUniformIntTracker("depthtex0");
   public static UniformIntTracker uniformIntTracker_12 = shaderUniformRegistry.computeUniformIntTracker("depthtex1");
   public static UniformIntTracker uniformIntTracker_13 = shaderUniformRegistry.computeUniformIntTracker("shadowcolor");
   public static UniformIntTracker uniformIntTracker_14 = shaderUniformRegistry.computeUniformIntTracker("shadowcolor0");
   public static UniformIntTracker uniformIntTracker_15 = shaderUniformRegistry.computeUniformIntTracker("shadowcolor1");
   public static UniformIntTracker uniformIntTracker_16 = shaderUniformRegistry.computeUniformIntTracker("noisetex");
   public static UniformIntTracker uniformIntTracker_17 = shaderUniformRegistry.computeUniformIntTracker("gcolor");
   public static UniformIntTracker uniformIntTracker_18 = shaderUniformRegistry.computeUniformIntTracker("gdepth");
   public static UniformIntTracker uniformIntTracker_19 = shaderUniformRegistry.computeUniformIntTracker("gnormal");
   public static UniformIntTracker uniformIntTracker_20 = shaderUniformRegistry.computeUniformIntTracker("composite");
   public static UniformIntTracker uniformIntTracker_21 = shaderUniformRegistry.computeUniformIntTracker("gaux1");
   public static UniformIntTracker uniformIntTracker_22 = shaderUniformRegistry.computeUniformIntTracker("gaux2");
   public static UniformIntTracker uniformIntTracker_23 = shaderUniformRegistry.computeUniformIntTracker("gaux3");
   public static UniformIntTracker uniformIntTracker_24 = shaderUniformRegistry.computeUniformIntTracker("gaux4");
   public static UniformIntTracker uniformIntTracker_25 = shaderUniformRegistry.computeUniformIntTracker("colortex0");
   public static UniformIntTracker uniformIntTracker_26 = shaderUniformRegistry.computeUniformIntTracker("colortex1");
   public static UniformIntTracker uniformIntTracker_27 = shaderUniformRegistry.computeUniformIntTracker("colortex2");
   public static UniformIntTracker uniformIntTracker_28 = shaderUniformRegistry.computeUniformIntTracker("colortex3");
   public static UniformIntTracker uniformIntTracker_29 = shaderUniformRegistry.computeUniformIntTracker("colortex4");
   public static UniformIntTracker uniformIntTracker_30 = shaderUniformRegistry.computeUniformIntTracker("colortex5");
   public static UniformIntTracker uniformIntTracker_31 = shaderUniformRegistry.computeUniformIntTracker("colortex6");
   public static UniformIntTracker uniformIntTracker_32 = shaderUniformRegistry.computeUniformIntTracker("colortex7");
   public static UniformIntTracker uniformIntTracker_33 = shaderUniformRegistry.computeUniformIntTracker("gdepthtex");
   public static UniformIntTracker uniformIntTracker_34 = shaderUniformRegistry.computeUniformIntTracker("depthtex2");
   public static UniformIntTracker uniformIntTracker_35 = shaderUniformRegistry.computeUniformIntTracker("tex");
   public static UniformIntTracker uniformIntTracker_36 = shaderUniformRegistry.computeUniformIntTracker("heldItemId");
   public static UniformIntTracker uniformIntTracker_37 = shaderUniformRegistry.computeUniformIntTracker("heldBlockLightValue");
   public static UniformIntTracker uniformIntTracker_38 = shaderUniformRegistry.computeUniformIntTracker("heldItemId2");
   public static UniformIntTracker uniformIntTracker_39 = shaderUniformRegistry.computeUniformIntTracker("heldBlockLightValue2");
   public static UniformIntTracker uniformIntTracker_40 = shaderUniformRegistry.computeUniformIntTracker("fogMode");
   public static ShaderUniform1f shaderUniform1f = shaderUniformRegistry.computeShaderUniform1f("fogDensity");
   public static ShaderUniformVec3 shaderUniformVec3 = shaderUniformRegistry.computeShaderUniformVec3("fogColor");
   public static ShaderUniformVec3 shaderUniformVec3_2 = shaderUniformRegistry.computeShaderUniformVec3("skyColor");
   public static UniformIntTracker uniformIntTracker_41 = shaderUniformRegistry.computeUniformIntTracker("worldTime");
   public static UniformIntTracker uniformIntTracker_42 = shaderUniformRegistry.computeUniformIntTracker("worldDay");
   public static UniformIntTracker uniformIntTracker_43 = shaderUniformRegistry.computeUniformIntTracker("moonPhase");
   public static UniformIntTracker uniformIntTracker_44 = shaderUniformRegistry.computeUniformIntTracker("frameCounter");
   public static ShaderUniform1f shaderUniform1f_2 = shaderUniformRegistry.computeShaderUniform1f("frameTime");
   public static ShaderUniform1f shaderUniform1f_3 = shaderUniformRegistry.computeShaderUniform1f("frameTimeCounter");
   public static ShaderUniform1f shaderUniform1f_4 = shaderUniformRegistry.computeShaderUniform1f("sunAngle");
   public static ShaderUniform1f shaderUniform1f_5 = shaderUniformRegistry.computeShaderUniform1f("shadowAngle");
   public static ShaderUniform1f shaderUniform1f_6 = shaderUniformRegistry.computeShaderUniform1f("rainStrength");
   public static ShaderUniform1f shaderUniform1f_7 = shaderUniformRegistry.computeShaderUniform1f("aspectRatio");
   public static ShaderUniform1f shaderUniform1f_8 = shaderUniformRegistry.computeShaderUniform1f("viewWidth");
   public static ShaderUniform1f shaderUniform1f_9 = shaderUniformRegistry.computeShaderUniform1f("viewHeight");
   public static ShaderUniform1f shaderUniform1f_10 = shaderUniformRegistry.computeShaderUniform1f("near");
   public static ShaderUniform1f shaderUniform1f_11 = shaderUniformRegistry.computeShaderUniform1f("far");
   public static ShaderUniformVec3 shaderUniformVec3_3 = shaderUniformRegistry.computeShaderUniformVec3("sunPosition");
   public static ShaderUniformVec3 shaderUniformVec3_4 = shaderUniformRegistry.computeShaderUniformVec3("moonPosition");
   public static ShaderUniformVec3 shaderUniformVec3_5 = shaderUniformRegistry.computeShaderUniformVec3("shadowLightPosition");
   public static ShaderUniformVec3 shaderUniformVec3_6 = shaderUniformRegistry.computeShaderUniformVec3("upPosition");
   public static ShaderUniformVec3 shaderUniformVec3_7 = shaderUniformRegistry.computeShaderUniformVec3("previousCameraPosition");
   public static ShaderUniformVec3 shaderUniformVec3_8 = shaderUniformRegistry.computeShaderUniformVec3("cameraPosition");
   public static ShaderUniformMatrix4 shaderUniformMatrix4 = shaderUniformRegistry.computeShaderUniformMatrix4("gbufferModelView");
   public static ShaderUniformMatrix4 shaderUniformMatrix4_2 = shaderUniformRegistry.computeShaderUniformMatrix4("gbufferModelViewInverse");
   public static ShaderUniformMatrix4 shaderUniformMatrix4_3 = shaderUniformRegistry.computeShaderUniformMatrix4("gbufferPreviousProjection");
   public static ShaderUniformMatrix4 shaderUniformMatrix4_4 = shaderUniformRegistry.computeShaderUniformMatrix4("gbufferProjection");
   public static ShaderUniformMatrix4 shaderUniformMatrix4_5 = shaderUniformRegistry.computeShaderUniformMatrix4("gbufferProjectionInverse");
   public static ShaderUniformMatrix4 shaderUniformMatrix4_6 = shaderUniformRegistry.computeShaderUniformMatrix4("gbufferPreviousModelView");
   public static ShaderUniformMatrix4 shaderUniformMatrix4_7 = shaderUniformRegistry.computeShaderUniformMatrix4("shadowProjection");
   public static ShaderUniformMatrix4 shaderUniformMatrix4_8 = shaderUniformRegistry.computeShaderUniformMatrix4("shadowProjectionInverse");
   public static ShaderUniformMatrix4 shaderUniformMatrix4_9 = shaderUniformRegistry.computeShaderUniformMatrix4("shadowModelView");
   public static ShaderUniformMatrix4 shaderUniformMatrix4_10 = shaderUniformRegistry.computeShaderUniformMatrix4("shadowModelViewInverse");
   public static ShaderUniform1f shaderUniform1f_12 = shaderUniformRegistry.computeShaderUniform1f("wetness");
   public static ShaderUniform1f shaderUniform1f_13 = shaderUniformRegistry.computeShaderUniform1f("eyeAltitude");
   public static ShaderUniform2i shaderUniform2i = shaderUniformRegistry.computeShaderUniform2i("eyeBrightness");
   public static ShaderUniform2i shaderUniform2i_2 = shaderUniformRegistry.computeShaderUniform2i("eyeBrightnessSmooth");
   public static ShaderUniform2i shaderUniform2i_3 = shaderUniformRegistry.computeShaderUniform2i("terrainTextureSize");
   public static UniformIntTracker uniformIntTracker_45 = shaderUniformRegistry.computeUniformIntTracker("terrainIconSize");
   public static UniformIntTracker uniformIntTracker_46 = shaderUniformRegistry.computeUniformIntTracker("isEyeInWater");
   public static ShaderUniform1f shaderUniform1f_14 = shaderUniformRegistry.computeShaderUniform1f("nightVision");
   public static ShaderUniform1f shaderUniform1f_15 = shaderUniformRegistry.computeShaderUniform1f("blindness");
   public static ShaderUniform1f shaderUniform1f_16 = shaderUniformRegistry.computeShaderUniform1f("screenBrightness");
   public static UniformIntTracker uniformIntTracker_47 = shaderUniformRegistry.computeUniformIntTracker("hideGUI");
   public static ShaderUniform1f shaderUniform1f_17 = shaderUniformRegistry.computeShaderUniform1f("centerDepthSmooth");
   public static ShaderUniform2i shaderUniform2i_4 = shaderUniformRegistry.computeShaderUniform2i("atlasSize");
   public static ShaderUniform4i shaderUniform4i = shaderUniformRegistry.computeShaderUniform4i("blendFunc");
   public static UniformIntTracker uniformIntTracker_48 = shaderUniformRegistry.computeUniformIntTracker("instanceId");
   static double previousCameraPositionX;
   static double previousCameraPositionY;
   static double previousCameraPositionZ;
   static double cameraPositionX;
   static double cameraPositionY;
   static double cameraPositionZ;
   static int cameraOffsetX;
   static int cameraOffsetZ;
   static int shadowPassInterval = 0;
   public static boolean needResizeShadow = false;
   static int shadowMapWidth = 1024;
   static int shadowMapHeight = 1024;
   static int shadowMapSpecifiedWidth = 1024;
   static int shadowMapSpecifiedHeight = 1024;
   static float shadowMapFOV = 90.0F;
   static float shadowMapHalfPlane = 160.0F;
   static boolean shadowMapIsOrtho = true;
   static float shadowDistanceRenderMul = -1.0F;
   static int shadowPassCounter = 0;
   static int preShadowPassThirdPersonView;
   public static boolean shouldSkipDefaultShadow = false;
   static boolean waterShadowEnabled = false;
   static final int MAX_DRAW_BUFFERS = 8;
   static final int MAX_COLOR_BUFFERS = 8;
   static final int MAX_DEPTH_BUFFERS = 3;
   static final int MAX_SHADOW_COLOR_BUFFERS = 8;
   static final int MAX_SHADOW_DEPTH_BUFFERS = 2;
   static int usedColorBuffers = 0;
   static int usedDepthBuffers = 0;
   static int usedShadowColorBuffers = 0;
   static int usedShadowDepthBuffers = 0;
   static int usedColorAttachs = 0;
   static int usedDrawBuffers = 0;
   static int drawFramebuffer = 0;
   static int shadowFramebuffer = 0;
   public static int[] valueArray = new int[8];
   public static boolean[] flagArray = new boolean[8];
   public static Vector4f[] vector4fArray = new Vector4f[8];
   public static ShaderProgramRegistry shaderProgramRegistry = new ShaderProgramRegistry();
   public static final ShaderProgram shaderProgram = shaderProgramRegistry.getShaderProgram();
   public static final ShaderProgram shaderProgram_2 = shaderProgramRegistry.computeShaderProgram_2("shadow", shaderProgram);
   public static final ShaderProgram shaderProgram_3 = shaderProgramRegistry.computeShaderProgram_2("shadow_solid", shaderProgram_2);
   public static final ShaderProgram shaderProgram_4 = shaderProgramRegistry.computeShaderProgram_2("shadow_cutout", shaderProgram_2);
   public static final ShaderProgram shaderProgram_5 = shaderProgramRegistry.computeShaderProgram("gbuffers_basic", shaderProgram);
   public static final ShaderProgram shaderProgram_6 = shaderProgramRegistry.computeShaderProgram("gbuffers_textured", shaderProgram_5);
   public static final ShaderProgram shaderProgram_7 = shaderProgramRegistry.computeShaderProgram("gbuffers_textured_lit", shaderProgram_6);
   public static final ShaderProgram shaderProgram_8 = shaderProgramRegistry.computeShaderProgram("gbuffers_skybasic", shaderProgram_5);
   public static final ShaderProgram shaderProgram_9 = shaderProgramRegistry.computeShaderProgram("gbuffers_skytextured", shaderProgram_6);
   public static final ShaderProgram shaderProgram_10 = shaderProgramRegistry.computeShaderProgram("gbuffers_clouds", shaderProgram_6);
   public static final ShaderProgram shaderProgram_11 = shaderProgramRegistry.computeShaderProgram("gbuffers_terrain", shaderProgram_7);
   public static final ShaderProgram shaderProgram_12 = shaderProgramRegistry.computeShaderProgram("gbuffers_terrain_solid", shaderProgram_11);
   public static final ShaderProgram shaderProgram_13 = shaderProgramRegistry.computeShaderProgram("gbuffers_terrain_cutout_mip", shaderProgram_11);
   public static final ShaderProgram shaderProgram_14 = shaderProgramRegistry.computeShaderProgram("gbuffers_terrain_cutout", shaderProgram_11);
   public static final ShaderProgram shaderProgram_15 = shaderProgramRegistry.computeShaderProgram("gbuffers_damagedblock", shaderProgram_11);
   public static final ShaderProgram shaderProgram_16 = shaderProgramRegistry.computeShaderProgram("gbuffers_block", shaderProgram_11);
   public static final ShaderProgram shaderProgram_17 = shaderProgramRegistry.computeShaderProgram("gbuffers_beaconbeam", shaderProgram_6);
   public static final ShaderProgram shaderProgram_18 = shaderProgramRegistry.computeShaderProgram("gbuffers_item", shaderProgram_7);
   public static final ShaderProgram shaderProgram_19 = shaderProgramRegistry.computeShaderProgram("gbuffers_entities", shaderProgram_7);
   public static final ShaderProgram shaderProgram_20 = shaderProgramRegistry.computeShaderProgram("gbuffers_entities_glowing", shaderProgram_19);
   public static final ShaderProgram shaderProgram_21 = shaderProgramRegistry.computeShaderProgram("gbuffers_armor_glint", shaderProgram_6);
   public static final ShaderProgram shaderProgram_22 = shaderProgramRegistry.computeShaderProgram("gbuffers_spidereyes", shaderProgram_6);
   public static final ShaderProgram shaderProgram_23 = shaderProgramRegistry.computeShaderProgram("gbuffers_hand", shaderProgram_7);
   public static final ShaderProgram shaderProgram_24 = shaderProgramRegistry.computeShaderProgram("gbuffers_weather", shaderProgram_7);
   public static final ShaderProgram shaderProgram_25 = shaderProgramRegistry.computeShaderProgram_3("deferred_pre");
   public static final ShaderProgram[] shaderProgramArray = shaderProgramRegistry.computeShaderProgramArray("deferred", 16);
   public static final ShaderProgram shaderProgram_26 = shaderProgramArray[0];
   public static final ShaderProgram shaderProgram_27 = shaderProgramRegistry.computeShaderProgram("gbuffers_water", shaderProgram_11);
   public static final ShaderProgram shaderProgram_28 = shaderProgramRegistry.computeShaderProgram("gbuffers_hand_water", shaderProgram_23);
   public static final ShaderProgram shaderProgram_29 = shaderProgramRegistry.computeShaderProgram_3("composite_pre");
   public static final ShaderProgram[] shaderProgramArray_2 = shaderProgramRegistry.computeShaderProgramArray_2("composite", 16);
   public static final ShaderProgram shaderProgram_30 = shaderProgramArray_2[0];
   public static final ShaderProgram shaderProgram_31 = shaderProgramRegistry.computeShaderProgram_4("final");
   public static final int PROGRAM_COUNT = shaderProgramRegistry.getProgramCount();
   public static final ShaderProgram[] shaderProgramArray_3 = shaderProgramRegistry.getShaderProgramArray();
   public static ShaderProgram shaderProgram_32 = shaderProgram;
   public static int activeProgramID = 0;
   public static ShaderProgramStack shaderProgramStack = new ShaderProgramStack();
   public static boolean hasDeferredPrograms = false;
   static IntBuffer intBuffer = null;
   public static int activeCompositeMipmapSetting = 0;
   public static Properties properties = null;
   public static Properties properties_2 = null;
   public static ITextureObject iTextureObject = null;
   public static boolean[] flagArray_2 = new boolean[2];
   public static boolean[] flagArray_3 = new boolean[2];
   public static boolean[] flagArray_4 = new boolean[2];
   public static boolean[] flagArray_5 = new boolean[8];
   public static boolean[] flagArray_6 = new boolean[8];
   public static boolean configTweakBlockDamage = false;
   public static boolean configCloudShadow = false;
   public static float configHandDepthMul = 0.125F;
   public static float configRenderResMul = 1.0F;
   public static float configShadowResMul = 1.0F;
   public static int configTexMinFilB = 0;
   public static int configTexMinFilN = 0;
   public static int configTexMinFilS = 0;
   public static int configTexMagFilB = 0;
   public static int configTexMagFilN = 0;
   public static int configTexMagFilS = 0;
   public static boolean configShadowClipFrustum = true;
   public static boolean configNormalMap = true;
   public static boolean configSpecularMap = true;
   public static BooleanShaderOption booleanShaderOption = new BooleanShaderOption("oldLighting", "Classic Lighting", 0);
   public static BooleanShaderOption booleanShaderOption_2 = new BooleanShaderOption("oldHandLight", "Old Hand Light", 0);
   public static int configAntialiasingLevel = 0;
   public static final int TEX_MIN_FIL_RANGE = 3;
   public static final int TEX_MAG_FIL_RANGE = 2;
   public static final String[] textArray = new String[]{"Nearest", "Nearest-Nearest", "Nearest-Linear"};
   public static final String[] textArray_2 = new String[]{"Nearest", "Linear"};
   public static final int[] valueArray_2 = new int[]{9728, 9984, 9986};
   public static final int[] valueArray_3 = new int[]{9728, 9729};
   public static ShaderPackSource shaderPackSource = null;
   public static boolean shaderPackLoaded = false;
   public static String currentShaderName;
   public static final String OFF = "OFF";
   public static final String SHADER_PACK_NAME_DEFAULT = "(internal)";
   public static final String SHADERPACKS = "shaderpacks";
   public static final String OPTIONS_FILE_NAME = "optionsshaders.txt";
   public static final File file = new File(Minecraft.getMinecraft().mcDataDir, "shaderpacks");
   static File file_2 = new File(Minecraft.getMinecraft().mcDataDir, "optionsshaders.txt");
   public static ShaderOption[] shaderOptionArray = null;
   public static Set shaderPackOptionSliders = null;
   static ShaderProfile[] shaderProfileArray = null;
   static Map shaderPackGuiScreens = null;
   static Map shaderPackProgramConditions = new HashMap();
   public static final String PATH_SHADERS_PROPERTIES = "/shaders/shaders.properties";
   public static RenderQualityOption renderQualityOption = new RenderQualityOption("clouds", "Clouds", 0);
   public static BooleanShaderOption booleanShaderOption_3 = new BooleanShaderOption("oldLighting", "Classic Lighting", 0);
   public static BooleanShaderOption booleanShaderOption_4 = new BooleanShaderOption("oldHandLight", "Old Hand Light", 0);
   public static BooleanShaderOption booleanShaderOption_5 = new BooleanShaderOption("dynamicHandLight", "Dynamic Hand Light", 0);
   public static BooleanShaderOption booleanShaderOption_6 = new BooleanShaderOption("shadowTranslucent", "Shadow Translucent", 0);
   public static BooleanShaderOption booleanShaderOption_7 = new BooleanShaderOption("underwaterOverlay", "Underwater Overlay", 0);
   public static BooleanShaderOption booleanShaderOption_8 = new BooleanShaderOption("sun", "Sun", 0);
   public static BooleanShaderOption booleanShaderOption_9 = new BooleanShaderOption("moon", "Moon", 0);
   public static BooleanShaderOption booleanShaderOption_10 = new BooleanShaderOption("vignette", "Vignette", 0);
   public static BooleanShaderOption booleanShaderOption_11 = new BooleanShaderOption("backFace.solid", "Back-face Solid", 0);
   public static BooleanShaderOption booleanShaderOption_12 = new BooleanShaderOption("backFace.cutout", "Back-face Cutout", 0);
   public static BooleanShaderOption booleanShaderOption_13 = new BooleanShaderOption("backFace.cutoutMipped", "Back-face Cutout Mipped", 0);
   public static BooleanShaderOption booleanShaderOption_14 = new BooleanShaderOption("backFace.translucent", "Back-face Translucent", 0);
   public static BooleanShaderOption booleanShaderOption_15 = new BooleanShaderOption("rain.depth", "Rain Depth", 0);
   public static BooleanShaderOption booleanShaderOption_16 = new BooleanShaderOption("beacon.beam.depth", "Rain Depth", 0);
   public static BooleanShaderOption booleanShaderOption_17 = new BooleanShaderOption("separateAo", "Separate AO", 0);
   public static BooleanShaderOption booleanShaderOption_18 = new BooleanShaderOption("frustum.culling", "Frustum Culling", 0);
   public static Map shaderPackResources = new HashMap();
   public static World world = null;
   public static List shaderPackDimensions = new ArrayList();
   public static TextureUnit[] textureUnitArray = null;
   public static TextureUnit[] textureUnitArray_2 = null;
   public static TextureUnit[] textureUnitArray_3 = null;
   public static String noiseTexturePath = null;
   public static ShaderExpressionSet shaderExpressionSet = null;
   public static final int STAGE_GBUFFERS = 0;
   public static final int STAGE_COMPOSITE = 1;
   public static final int STAGE_DEFERRED = 2;
   public static final String[] textArray_3 = new String[]{"gbuffers", "composite", "deferred"};
   public static final boolean ENABLE_SHADERS_OPTION = true;
   public static final boolean ENABLE_SHADERS_DEBUG = true;
   public static final boolean SAVE_FINAL_SHADERS = System.getProperty("shaders.debug.save", "false").equals("true");
   public static float blockLightLevel05 = 0.5F;
   public static float blockLightLevel06 = 0.6F;
   public static float blockLightLevel08 = 0.8F;
   public static float ambientOcclusionLevel = -1.0F;
   public static float sunPathRotation = 0.0F;
   public static float shadowAngleInterval = 0.0F;
   public static int fogMode = 0;
   public static float fogDensity = 0.0F;
   public static float fogColorR;
   public static float fogColorG;
   public static float fogColorB;
   public static float shadowIntervalSize = 2.0F;
   public static int terrainIconSize = 16;
   public static int[] valueArray_4 = new int[2];
   public static TextureUnit textureUnit;
   public static boolean noiseTextureEnabled = false;
   public static int noiseTextureResolution = 256;
   static final int[] valueArray_5 = new int[]{0, 1, 2, 3, 7, 8, 9, 10};
   public static final int BIG_BUFFER_SIZE = (285 + 8 * PROGRAM_COUNT) * 4;
   public static final ByteBuffer byteBuffer = BufferUtils.createByteBuffer(BIG_BUFFER_SIZE).limit(0);
   static final float[] amountArray_10 = new float[16];
   static final float[] amountArray_11 = new float[16];
   static final float[] amountArray_12 = new float[16];
   static final float[] amountArray_13 = new float[16];
   static final float[] amountArray_14 = new float[16];
   static final float[] amountArray_15 = new float[16];
   static final float[] amountArray_16 = new float[16];
   static final float[] amountArray_17 = new float[16];
   static final FloatBuffer floatBuffer = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_2 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_3 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_4 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_5 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_6 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_7 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_8 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_9 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_10 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_11 = computeFloatBuffer(16);
   static final FloatBuffer floatBuffer_12 = computeFloatBuffer(16);
   static final IntBuffer intBuffer_2 = computeIntBuffer(16);
   static final IntBuffer intBuffer_3 = computeIntBuffer(3);
   static final IntBuffer intBuffer_4 = computeIntBuffer(8);
   static final IntBuffer intBuffer_5 = computeIntBuffer(2);
   static final IntBuffer intBuffer_6 = computeIntBuffer(8);
   static final IntBuffer intBuffer_7 = computeIntBuffer(8);
   static final IntBuffer intBuffer_8 = computeIntBuffer(8).limit(0);
   static final IntBuffer intBuffer_9 = computeIntBuffer(8).put(36064).position(0).limit(1);
   static final ToggleIntBuffer toggleIntBuffer = new ToggleIntBuffer(intBuffer_2, 8);
   static Map mapBlockToEntityData;
   public static final String[] textArray_4 = new String[]{
      "R8",
      "RG8",
      "RGB8",
      "RGBA8",
      "R8_SNORM",
      "RG8_SNORM",
      "RGB8_SNORM",
      "RGBA8_SNORM",
      "R16",
      "RG16",
      "RGB16",
      "RGBA16",
      "R16_SNORM",
      "RG16_SNORM",
      "RGB16_SNORM",
      "RGBA16_SNORM",
      "R16F",
      "RG16F",
      "RGB16F",
      "RGBA16F",
      "R32F",
      "RG32F",
      "RGB32F",
      "RGBA32F",
      "R32I",
      "RG32I",
      "RGB32I",
      "RGBA32I",
      "R32UI",
      "RG32UI",
      "RGB32UI",
      "RGBA32UI",
      "R3_G3_B2",
      "RGB5_A1",
      "RGB10_A2",
      "R11F_G11F_B10F",
      "RGB9_E5"
   };
   public static final int[] valueArray_6 = new int[]{
      33321,
      33323,
      32849,
      32856,
      36756,
      36757,
      36758,
      36759,
      33322,
      33324,
      32852,
      32859,
      36760,
      36761,
      36762,
      36763,
      33325,
      33327,
      34843,
      34842,
      33326,
      33328,
      34837,
      34836,
      33333,
      33339,
      36227,
      36226,
      33334,
      33340,
      36209,
      36208,
      10768,
      32855,
      32857,
      35898,
      35901
   };
   public static final Pattern PATTERN = Pattern.compile("\\s*([\\w:]+)\\s*=\\s*([-]?\\d+)\\s*");
   public static int[] valueArray_7 = new int[32];
   public static int entityDataIndex = 0;

   public static ByteBuffer computeByteBuffer(int var0) {
      ByteBuffer var1 = byteBuffer;
      int var2 = var1.limit();
      var1.position(var2).limit(var2 + var0);
      return var1.slice();
   }

   public static IntBuffer computeIntBuffer(int var0) {
      ByteBuffer var1 = byteBuffer;
      int var2 = var1.limit();
      var1.position(var2).limit(var2 + var0 * 4);
      return var1.asIntBuffer();
   }

   public static FloatBuffer computeFloatBuffer(int var0) {
      ByteBuffer var1 = byteBuffer;
      int var2 = var1.limit();
      var1.position(var2).limit(var2 + var0 * 4);
      return var1.asFloatBuffer();
   }

   public static IntBuffer[] computeIntBufferArray(int var0, int var1) {
      IntBuffer[] var3 = new IntBuffer[var0];

      for (int var4 = 0; var4 < var0; var4++) {
         var3[var4] = computeIntBuffer(var1);
      }

      return var3;
   }

   public static void processFile() {
      ShadersLogger.info("Load shaders configuration.");

      try {
         if (!file.exists()) {
            file.mkdir();
         }
      } catch (Exception var9) {
         ShadersLogger.error("Failed to open the shaderpacks directory: " + file);
      }

      properties_2 = new OrderedProperties();
      properties_2.setProperty(ShaderSetting.SHADER_PACK.getText_2(), "");
      if (file_2.exists()) {
         try {
            FileReader var1 = new FileReader(file_2);
            properties_2.load(var1);
            var1.close();
         } catch (Exception var8) {
         }
      }

      if (!file_2.exists()) {
         try {
            storeConfig();
         } catch (Exception var7) {
         }
      }

      ShaderSetting[] var10 = ShaderSetting.values();

      for (int var2 = 0; var2 < var10.length; var2++) {
         ShaderSetting var3 = var10[var2];
         String var4 = var3.getText_2();
         String var5 = var3.getText_3();
         String var6 = properties_2.getProperty(var4, var5);
         setEnumShaderOption(var3, var6);
      }

      processFile_2();
   }

   public static void setEnumShaderOption(ShaderSetting var0, String var1) {
      if (var1 == null) {
         var1 = var0.getText_3();
      }

      switch (ShaderSwitchMap.valueArray[var0.ordinal()]) {
         case 1:
            configAntialiasingLevel = Config.parseInt(var1, 0);
            break;
         case 2:
            configNormalMap = Config.parseBoolean(var1, true);
            break;
         case 3:
            configSpecularMap = Config.parseBoolean(var1, true);
            break;
         case 4:
            configRenderResMul = Config.parseFloat(var1, 1.0F);
            break;
         case 5:
            configShadowResMul = Config.parseFloat(var1, 1.0F);
            break;
         case 6:
            configHandDepthMul = Config.parseFloat(var1, 0.125F);
            break;
         case 7:
            configCloudShadow = Config.parseBoolean(var1, true);
            break;
         case 8:
            booleanShaderOption_2.setValue(var1);
            break;
         case 9:
            booleanShaderOption.setValue(var1);
            break;
         case 10:
            currentShaderName = var1;
            break;
         case 11:
            configTweakBlockDamage = Config.parseBoolean(var1, true);
            break;
         case 12:
            configShadowClipFrustum = Config.parseBoolean(var1, true);
            break;
         case 13:
            configTexMinFilB = Config.parseInt(var1, 0);
            break;
         case 14:
            configTexMinFilN = Config.parseInt(var1, 0);
            break;
         case 15:
            configTexMinFilS = Config.parseInt(var1, 0);
            break;
         case 16:
            configTexMagFilB = Config.parseInt(var1, 0);
            break;
         case 17:
            configTexMagFilB = Config.parseInt(var1, 0);
            break;
         case 18:
            configTexMagFilB = Config.parseInt(var1, 0);
            break;
         default:
            throw new IllegalArgumentException("Unknown option: " + var0);
      }
   }

   public static void storeConfig() {
      ShadersLogger.info("Save shaders configuration.");
      if (properties_2 == null) {
         properties_2 = new OrderedProperties();
      }

      ShaderSetting[] var1 = ShaderSetting.values();

      for (int var2 = 0; var2 < var1.length; var2++) {
         ShaderSetting var3 = var1[var2];
         String var4 = var3.getText_2();
         String var5 = getStringForShaderSetting(var3);
         properties_2.setProperty(var4, var5);
      }

      try {
         FileWriter var7 = new FileWriter(file_2);
         properties_2.store(var7, (String)null);
         var7.close();
      } catch (Exception var6) {
         ShadersLogger.error("Error saving configuration: " + var6.getClass().getName() + ": " + var6.getMessage());
      }
   }

   public static String getStringForShaderSetting(ShaderSetting var0) {
      switch (ShaderSwitchMap.valueArray[var0.ordinal()]) {
         case 1:
            return Integer.toString(configAntialiasingLevel);
         case 2:
            return Boolean.toString(configNormalMap);
         case 3:
            return Boolean.toString(configSpecularMap);
         case 4:
            return Float.toString(configRenderResMul);
         case 5:
            return Float.toString(configShadowResMul);
         case 6:
            return Float.toString(configHandDepthMul);
         case 7:
            return Boolean.toString(configCloudShadow);
         case 8:
            return booleanShaderOption_2.getConfigValue();
         case 9:
            return booleanShaderOption.getConfigValue();
         case 10:
            return currentShaderName;
         case 11:
            return Boolean.toString(configTweakBlockDamage);
         case 12:
            return Boolean.toString(configShadowClipFrustum);
         case 13:
            return Integer.toString(configTexMinFilB);
         case 14:
            return Integer.toString(configTexMinFilN);
         case 15:
            return Integer.toString(configTexMinFilS);
         case 16:
            return Integer.toString(configTexMagFilB);
         case 17:
            return Integer.toString(configTexMagFilB);
         case 18:
            return Integer.toString(configTexMagFilB);
         default:
            throw new IllegalArgumentException("Unknown option: " + var0);
      }
   }

   public static void setShaderPack(String var0) {
      currentShaderName = var0;
      properties_2.setProperty(ShaderSetting.SHADER_PACK.getText_2(), var0);
      processFile_2();
   }

   public static void processFile_2() {
      boolean var1 = shaderPackLoaded;
      boolean var2 = isOldLighting();
      if (mc.renderGlobal != null) {
         mc.renderGlobal.runChunkUploads();
      }

      shaderPackLoaded = false;
      if (shaderPackSource != null) {
         shaderPackSource.close();
         shaderPackSource = null;
         shaderPackResources.clear();
         shaderPackDimensions.clear();
         shaderOptionArray = null;
         shaderPackOptionSliders = null;
         shaderProfileArray = null;
         shaderPackGuiScreens = null;
         shaderPackProgramConditions.clear();
         renderQualityOption.reset();
         booleanShaderOption_4.reset();
         booleanShaderOption_5.reset();
         booleanShaderOption_3.reset();
         resetCustomTextures();
         noiseTexturePath = null;
      }

      boolean var3 = false;
      if (Config.hasFsaa()) {
         ShadersLogger.info("Shaders can not be loaded, Antialiasing is enabled: " + Config.getFsaaSamples() + "x");
         var3 = true;
      }

      if (Config.isAnisotropicFiltering()) {
         ShadersLogger.info("Shaders can not be loaded, Anisotropic Filtering is enabled: " + Config.getAnisotropicFiltering() + "x");
         var3 = true;
      }

      if (Config.isFastRender()) {
         ShadersLogger.info("Shaders can not be loaded, Fast Render is enabled.");
         var3 = true;
      }

      String var4 = properties_2.getProperty(ShaderSetting.SHADER_PACK.getText_2(), "(internal)");
      if (!var3) {
         shaderPackSource = computeShaderPackSource(var4);
         shaderPackLoaded = shaderPackSource != null;
      }

      if (shaderPackLoaded) {
         ShadersLogger.info("Loaded shaderpack: " + getShaderPackName());
      } else {
         ShadersLogger.info("No shaderpack loaded.");
         shaderPackSource = new ShaderPackNone();
      }

      if (SAVE_FINAL_SHADERS) {
         processFile(new File(file, "debug"));
      }

      loadShaderPackResources();
      loadShaderPackDimensions();
      shaderOptionArray = getShaderOptionArray_2();
      loadShaderPackProperties();
      boolean var5 = shaderPackLoaded != var1;
      boolean var6 = isOldLighting() != var2;
      if (var5 || var6) {
         DefaultVertexFormats.k();
         if (Reflector.reflectorClass_37.exists()) {
            Reflector.reflectorField_15.setStaticValue(null);
            Reflector.reflectorField_16.setStaticValue(null);
         }

         updateBlockLightLevel();
      }

      if (mc.getResourcePackRepository() != null) {
         CustomBlockLayers.reloadBlockLayers();
      }

      if (mc.renderGlobal != null) {
         mc.renderGlobal.freeRenderBuilders();
      }

      if ((var5 || var6) && mc.getResourceManager() != null) {
         mc.scheduleResourcesRefresh();
      }
   }

   public static ShaderPackSource computeShaderPackSource(String var0) {
      if (var0 == null) {
         return null;
      }

      var0 = var0.trim();
      if (var0.isEmpty() || var0.equals("OFF")) {
         return null;
      }

      if (var0.equals("(internal)")) {
         return new InternalResourceProvider();
      }

      try {
         File var1 = new File(file, var0);
         return var1.isDirectory()
            ? new DirectoryResourcePack(var0, var1)
            : (var1.isFile() && var0.toLowerCase().endsWith(".zip") ? new ShaderPackZip(var0, var1) : null);
      } catch (Exception var2) {
         var2.printStackTrace();
         return null;
      }
   }

   public static ShaderPackSource getShaderPackSource() {
      return shaderPackSource;
   }

   public static void loadShaderPackDimensions() {
      shaderPackDimensions.clear();

      for (int var1 = -128; var1 <= 128; var1++) {
         String var2 = "/shaders/world" + var1;
         if (shaderPackSource.hasResource(var2)) {
            shaderPackDimensions.add(var1);
         }
      }

      if (shaderPackDimensions.size() > 0) {
         Integer[] var3 = (Integer[]) shaderPackDimensions.toArray(new Integer[shaderPackDimensions.size()]);
         Config.info("[Shaders] Worlds: " + Config.join(var3));
      }
   }

   public static void loadShaderPackProperties() {
      renderQualityOption.reset();
      booleanShaderOption_4.reset();
      booleanShaderOption_5.reset();
      booleanShaderOption_3.reset();
      booleanShaderOption_6.reset();
      booleanShaderOption_7.reset();
      booleanShaderOption_8.reset();
      booleanShaderOption_9.reset();
      booleanShaderOption_10.reset();
      booleanShaderOption_11.reset();
      booleanShaderOption_12.reset();
      booleanShaderOption_13.reset();
      booleanShaderOption_14.reset();
      booleanShaderOption_15.reset();
      booleanShaderOption_16.reset();
      booleanShaderOption_17.reset();
      booleanShaderOption_18.reset();
      BlockAliases.reset();
      ShadersItemMapping.reset();
      EntityAliases.reset();
      shaderExpressionSet = null;

      for (int var1 = 0; var1 < shaderProgramArray_3.length; var1++) {
         ShaderProgram var2 = shaderProgramArray_3[var1];
         var2.resetStates();
      }

      if (shaderPackSource != null) {
         BlockAliases.processShaderPackSource(shaderPackSource);
         ShadersItemMapping.processShaderPackSource(shaderPackSource);
         EntityAliases.processShaderPackSource(shaderPackSource);
         String var5 = "/shaders/shaders.properties";

         try {
            InputStream var6 = shaderPackSource.computeInputStream(var5);
            if (var6 == null) {
               return;
            }

            var6 = ShaderPreprocessor.computeInputStream(var6, var5);
            OrderedProperties var3 = new OrderedProperties();
            var3.load(var6);
            var6.close();
            renderQualityOption.isProperties(var3);
            booleanShaderOption_4.isProperties(var3);
            booleanShaderOption_5.isProperties(var3);
            booleanShaderOption_3.isProperties(var3);
            booleanShaderOption_6.isProperties(var3);
            booleanShaderOption_7.isProperties(var3);
            booleanShaderOption_8.isProperties(var3);
            booleanShaderOption_10.isProperties(var3);
            booleanShaderOption_9.isProperties(var3);
            booleanShaderOption_11.isProperties(var3);
            booleanShaderOption_12.isProperties(var3);
            booleanShaderOption_13.isProperties(var3);
            booleanShaderOption_14.isProperties(var3);
            booleanShaderOption_15.isProperties(var3);
            booleanShaderOption_16.isProperties(var3);
            booleanShaderOption_17.isProperties(var3);
            booleanShaderOption_18.isProperties(var3);
            shaderPackOptionSliders = ShaderPackParser.parseSliders(var3, shaderOptionArray);
            shaderProfileArray = ShaderPackParser.computeShaderProfileArray(var3, shaderOptionArray);
            shaderPackGuiScreens = ShaderPackParser.parseScreens(var3, shaderProfileArray, shaderOptionArray);
            shaderPackProgramConditions = ShaderPackParser.parseProgramConditions(var3, shaderOptionArray);
            textureUnitArray = computeTextureUnitArray(var3, 0);
            textureUnitArray_2 = computeTextureUnitArray(var3, 1);
            textureUnitArray_3 = computeTextureUnitArray(var3, 2);
            noiseTexturePath = var3.getProperty("texture.noise");
            if (noiseTexturePath != null) {
               noiseTextureEnabled = true;
            }

            shaderExpressionSet = ShaderPackParser.getShaderExpressionSetForProperties(var3);
            ShaderPackParser.processProperties(var3);
            ShaderPackParser.processProperties_2(var3);
            ShaderPackParser.processProperties_3(var3);
            ShaderPackParser.processProperties_4(var3);
         } catch (IOException var4) {
            Config.warn("[Shaders] Error reading: " + var5);
         }
      }
   }

   public static TextureUnit[] computeTextureUnitArray(Properties var0, int var1) {
      String var3 = "texture." + textArray_3[var1] + ".";
      Set var4 = var0.keySet();
      ArrayList var5 = new ArrayList();

      for (Object var7 : var4) {
         String var8 = (String)var7;
         if (var8.startsWith(var3)) {
            String var9 = StringPathUtils.removePrefix(var8, var3);
            var9 = StringPathUtils.removeSuffixes(var9, new String[]{".0", ".1", ".2", ".3", ".4", ".5", ".6", ".7", ".8", ".9"});
            String var10 = var0.getProperty(var8).trim();
            int var11 = getTextureIndex(var1, var9);
            if (var11 < 0) {
               ShadersLogger.warn("Invalid texture name: " + var8);
            } else {
               TextureUnit var12 = computeTextureUnit(var11, var10);
               if (var12 != null) {
                  ShadersLogger.info("Custom texture: " + var8 + " = " + var10);
                  var5.add(var12);
               }
            }
         }
      }

      return var5.size() <= 0 ? null : (TextureUnit[]) var5.toArray(new TextureUnit[var5.size()]);
   }

   public static TextureUnit computeTextureUnit(int var0, String var1) {
      if (var1 == null) {
         return null;
      }

      var1 = var1.trim();
      return var1.indexOf(58) >= 0
         ? computeTextureUnit_2(var0, var1)
         : (var1.indexOf(32) >= 0 ? computeTextureUnit_3(var0, var1) : computeTextureUnit_4(var0, var1));
   }

   public static TextureUnit computeTextureUnit_2(int var0, String var1) {
      String var3 = var1.trim();
      byte var4 = 0;
      if (var3.startsWith("minecraft:textures/")) {
         var3 = StringPathUtils.ensureSuffix(var3, ".png");
         if (var3.endsWith("_n.png")) {
            var3 = StringPathUtils.replaceSuffix(var3, "_n.png", ".png");
            var4 = 1;
         } else if (var3.endsWith("_s.png")) {
            var3 = StringPathUtils.replaceSuffix(var3, "_s.png", ".png");
            var4 = 2;
         }
      }

      ResourceLocation var5 = new ResourceLocation(var3);
      return new CustomTexture(var0, var5, var4);
   }

   public static TextureUnit computeTextureUnit_3(int var0, String var1) {
      ConnectedParser var3 = new ConnectedParser("Shaders");
      String[] var4 = Config.tokenize(var1, " ");
      ArrayDeque var5 = new ArrayDeque<>(Arrays.asList(var4));
      String var6 = (String)var5.poll();
      GlTextureTarget var7 = (GlTextureTarget)var3.computeEnum((String)var5.poll(), GlTextureTarget.values(), "texture type");
      if (var7 == null) {
         ShadersLogger.warn("Invalid raw texture type: " + var1);
         return null;
      }

      GlInternalFormat var8 = (GlInternalFormat)var3.computeEnum((String)var5.poll(), GlInternalFormat.values(), "internal format");
      if (var8 == null) {
         ShadersLogger.warn("Invalid raw texture internal format: " + var1);
         return null;
      }

      int var9 = 0;
      int var10 = 0;
      int var11 = 0;
      switch (ShaderSwitchMap.valueArray_2[var7.ordinal()]) {
         case 1:
            var9 = var3.parseInt((String)var5.poll(), -1);
            break;
         case 2:
            var9 = var3.parseInt((String)var5.poll(), -1);
            var10 = var3.parseInt((String)var5.poll(), -1);
            break;
         case 3:
            var9 = var3.parseInt((String)var5.poll(), -1);
            var10 = var3.parseInt((String)var5.poll(), -1);
            var11 = var3.parseInt((String)var5.poll(), -1);
            break;
         case 4:
            var9 = var3.parseInt((String)var5.poll(), -1);
            var10 = var3.parseInt((String)var5.poll(), -1);
            break;
         default:
            ShadersLogger.warn("Invalid raw texture type: " + var7);
            return null;
      }

      if (var9 >= 0 && var10 >= 0 && var11 >= 0) {
         TextureFormat var12 = (TextureFormat)var3.computeEnum((String)var5.poll(), TextureFormat.values(), "pixel format");
         if (var12 == null) {
            ShadersLogger.warn("Invalid raw texture pixel format: " + var1);
            return null;
         } else {
            GlPixelType var13 = (GlPixelType)var3.computeEnum((String)var5.poll(), GlPixelType.values(), "pixel type");
            if (var13 == null) {
               ShadersLogger.warn("Invalid raw texture pixel type: " + var1);
               return null;
            } else if (!var5.isEmpty()) {
               ShadersLogger.warn("Invalid raw texture, too many parameters: " + var1);
               return null;
            } else {
               return computeTextureUnit(var0, var1, var6, var7, var8, var9, var10, var11, var12, var13);
            }
         }
      } else {
         ShadersLogger.warn("Invalid raw texture size: " + var1);
         return null;
      }
   }

   public static TextureUnit computeTextureUnit(
      int var0, String var1, String var2, GlTextureTarget var3, GlInternalFormat var4, int var5, int var6, int var7, TextureFormat var8, GlPixelType var9
   ) {
      try {
         String var10 = "shaders/" + StringPathUtils.removePrefix(var2, "/");
         InputStream var11 = shaderPackSource.computeInputStream(var10);
         if (var11 == null) {
            ShadersLogger.warn("Raw texture not found: " + var2);
            return null;
         } else {
            byte[] var12 = Config.readAllBytes(var11);
            IOUtils.closeQuietly(var11);
            ByteBuffer var13 = GLAllocation.createDirectByteBuffer(var12.length);
            var13.put(var12);
            var13.flip();
            TextureMetadataSection var14 = ShaderTexture.computeTextureMetadataSection(var10, new TextureMetadataSection(true, true, new ArrayList()));
            return new RawTexture(var3, var4, var5, var6, var7, var8, var9, var13, var0, var14.o(), var14.M());
         }
      } catch (IOException var16) {
         ShadersLogger.warn("Error loading raw texture: " + var2);
         ShadersLogger.warn(var16.getClass().getName() + ": " + var16.getMessage());
         return null;
      }
   }

   public static TextureUnit computeTextureUnit_4(int var0, String var1) {
      var1 = var1.trim();
      if (var1.indexOf(46) < 0) {
         var1 = var1 + ".png";
      }

      try {
         String var2 = "shaders/" + StringPathUtils.removePrefix(var1, "/");
         InputStream var3 = shaderPackSource.computeInputStream(var2);
         if (var3 == null) {
            ShadersLogger.warn("Texture not found: " + var1);
            return null;
         } else {
            IOUtils.closeQuietly(var3);
            ShaderTexture var4 = new ShaderTexture(var2);
            var4.loadTexture(mc.getResourceManager());
            return new TextureBinding(var0, var2, var4);
         }
      } catch (IOException var6) {
         ShadersLogger.warn("Error loading texture: " + var1);
         ShadersLogger.warn(var6.getClass().getName() + ": " + var6.getMessage());
         return null;
      }
   }

   public static int getTextureIndex(int var0, String var1) {
      if (var0 == 0) {
         if (var1.equals("texture")) {
            return 0;
         }

         if (var1.equals("lightmap")) {
            return 1;
         }

         if (var1.equals("normals")) {
            return 2;
         }

         if (var1.equals("specular")) {
            return 3;
         }

         if (var1.equals("shadowtex0") || var1.equals("watershadow")) {
            return 4;
         }

         if (var1.equals("shadow")) {
            return waterShadowEnabled ? 5 : 4;
         }

         if (var1.equals("shadowtex1")) {
            return 5;
         }

         if (var1.equals("depthtex0")) {
            return 6;
         }

         if (var1.equals("gaux1")) {
            return 7;
         }

         if (var1.equals("gaux2")) {
            return 8;
         }

         if (var1.equals("gaux3")) {
            return 9;
         }

         if (var1.equals("gaux4")) {
            return 10;
         }

         if (var1.equals("depthtex1")) {
            return 12;
         }

         if (var1.equals("shadowcolor0") || var1.equals("shadowcolor")) {
            return 13;
         }

         if (var1.equals("shadowcolor1")) {
            return 14;
         }

         if (var1.equals("noisetex")) {
            return 15;
         }
      }

      if (var0 == 1 || var0 == 2) {
         if (var1.equals("colortex0") || var1.equals("colortex0")) {
            return 0;
         }

         if (var1.equals("colortex1") || var1.equals("gdepth")) {
            return 1;
         }

         if (var1.equals("colortex2") || var1.equals("gnormal")) {
            return 2;
         }

         if (var1.equals("colortex3") || var1.equals("composite")) {
            return 3;
         }

         if (var1.equals("shadowtex0") || var1.equals("watershadow")) {
            return 4;
         }

         if (var1.equals("shadow")) {
            return waterShadowEnabled ? 5 : 4;
         }

         if (var1.equals("shadowtex1")) {
            return 5;
         }

         if (var1.equals("depthtex0") || var1.equals("gdepthtex")) {
            return 6;
         }

         if (var1.equals("colortex4") || var1.equals("gaux1")) {
            return 7;
         }

         if (var1.equals("colortex5") || var1.equals("gaux2")) {
            return 8;
         }

         if (var1.equals("colortex6") || var1.equals("gaux3")) {
            return 9;
         }

         if (var1.equals("colortex7") || var1.equals("gaux4")) {
            return 10;
         }

         if (var1.equals("depthtex1")) {
            return 11;
         }

         if (var1.equals("depthtex2")) {
            return 12;
         }

         if (var1.equals("shadowcolor0") || var1.equals("shadowcolor")) {
            return 13;
         }

         if (var1.equals("shadowcolor1")) {
            return 14;
         }

         if (var1.equals("noisetex")) {
            return 15;
         }
      }

      return -1;
   }

   public static void bindCustomTextures(TextureUnit[] var0) {
      if (var0 != null) {
         for (int var2 = 0; var2 < var0.length; var2++) {
            TextureUnit var3 = var0[var2];
            GlStateManager.setActiveTexture(33984 + var3.getTextureUnit());
            int var4 = var3.getTextureId();
            int var5 = var3.getTextureTarget();
            if (var5 == 3553) {
               GlStateManager.bindTexture(var4);
            } else {
               GL11.glBindTexture(var5, var4);
            }
         }
      }
   }

   public static void resetCustomTextures() {
      deleteCustomTextures(textureUnitArray);
      deleteCustomTextures(textureUnitArray_2);
      deleteCustomTextures(textureUnitArray_3);
      textureUnitArray = null;
      textureUnitArray_2 = null;
      textureUnitArray_3 = null;
   }

   public static void deleteCustomTextures(TextureUnit[] var0) {
      if (var0 != null) {
         for (int var2 = 0; var2 < var0.length; var2++) {
            TextureUnit var3 = var0[var2];
            var3.deleteTexture();
         }
      }
   }

   public static ShaderOption[] computeShaderOptionArray(String var0) {
      ShaderOption[] var2 = (ShaderOption[])shaderOptionArray.clone();
      if (shaderPackGuiScreens == null) {
         if (shaderProfileArray != null) {
            ShaderOptionProfile var10 = new ShaderOptionProfile(shaderProfileArray, var2);
            var2 = (ShaderOption[])Config.insert(var2, var10, 0);
         }

         return computeShaderOptionArray(var2);
      } else {
         String var3 = var0 != null ? "screen." + var0 : "screen";
         ShaderPackProfile var4 = (ShaderPackProfile)shaderPackGuiScreens.get(var3);
         if (var4 == null) {
            return new ShaderOption[0];
         }

         ShaderOption[] var5 = var4.getShaderOptionArray();
         ArrayList var6 = new ArrayList();

         for (int var7 = 0; var7 < var5.length; var7++) {
            ShaderOption var8 = var5[var7];
            if (var8 == null) {
               var6.add((ShaderOption)null);
            } else if (var8 instanceof ShaderOptionValue) {
               ShaderOption[] var9 = computeShaderOptionArray(shaderPackGuiScreens, var2);
               var6.addAll(Arrays.asList(var9));
            } else {
               var6.add(var8);
            }
         }

         return (ShaderOption[]) var6.toArray(new ShaderOption[var6.size()]);
      }
   }

   public static int getShaderPackColumns(String var0, int var1) {
      String var2 = var0 != null ? "screen." + var0 : "screen";
      if (shaderPackGuiScreens == null) {
         return var1;
      }

      ShaderPackProfile var3 = (ShaderPackProfile)shaderPackGuiScreens.get(var2);
      return var3 == null ? var1 : var3.getColumns();
   }

   public static ShaderOption[] computeShaderOptionArray(Map var0, ShaderOption[] var1) {
      HashSet var3 = new HashSet();

      for (String var5 : client.util.DecompilerRuntime.<String>asIterable(var0.keySet())) {
         ShaderPackProfile var6 = (ShaderPackProfile)var0.get(var5);
         ShaderOption[] var7 = var6.getShaderOptionArray();

         for (int var8 = 0; var8 < var7.length; var8++) {
            ShaderOption var9 = var7[var8];
            if (var9 != null) {
               var3.add(var9.getText());
            }
         }
      }

      ArrayList var10 = new ArrayList();

      for (int var11 = 0; var11 < var1.length; var11++) {
         ShaderOption var12 = var1[var11];
         if (var12.isVisible()) {
            String var13 = var12.getText();
            if (!var3.contains(var13)) {
               var10.add(var12);
            }
         }
      }

      return (ShaderOption[]) var10.toArray(new ShaderOption[var10.size()]);
   }

   public static ShaderOption computeShaderOption(String var0) {
      return ShaderOptionMatcher.computeShaderOption(var0, shaderOptionArray);
   }

   public static ShaderOption[] getShaderOptionArray() {
      return shaderOptionArray;
   }

   public static boolean isShaderPackOptionSlider(String var0) {
      return shaderPackOptionSliders == null ? false : shaderPackOptionSliders.contains(var0);
   }

   public static ShaderOption[] computeShaderOptionArray(ShaderOption[] var0) {
      ArrayList var2 = new ArrayList();

      for (int var3 = 0; var3 < var0.length; var3++) {
         ShaderOption var4 = var0[var3];
         if (var4.isVisible()) {
            var2.add(var4);
         }
      }

      return (ShaderOption[]) var2.toArray(new ShaderOption[var2.size()]);
   }

   public static void saveShaderPackOptions() {
      saveShaderPackOptions(shaderOptionArray, shaderPackSource);
   }

   public static void saveShaderPackOptions(ShaderOption[] var0, ShaderPackSource var1) {
      OrderedProperties var3 = new OrderedProperties();
      if (shaderOptionArray != null) {
         for (int var4 = 0; var4 < var0.length; var4++) {
            ShaderOption var5 = var0[var4];
            if (var5.isValueChanged() && var5.isEnabled()) {
               var3.setProperty(var5.getText(), var5.getText_3());
            }
         }
      }

      try {
         processFile(var1, var3);
      } catch (IOException var6) {
         Config.warn("[Shaders] Error saving configuration for " + shaderPackSource.getOff());
         var6.printStackTrace();
      }
   }

   public static void processFile(ShaderPackSource var0, Properties var1) throws IOException {
      String var3 = "shaderpacks/" + var0.getOff() + ".txt";
      File var4 = new File(Minecraft.getMinecraft().mcDataDir, var3);
      if (var1.isEmpty()) {
         var4.delete();
      } else {
         FileOutputStream var5 = new FileOutputStream(var4);
         var1.store(var5, (String)null);
         var5.flush();
         var5.close();
      }
   }

   public static ShaderOption[] getShaderOptionArray_2() {
      try {
         String[] var1 = shaderProgramRegistry.getTextArray();
         ShaderOption[] var2 = ShaderPackParser.computeShaderOptionArray(shaderPackSource, var1, shaderPackDimensions);
         Properties var3 = getPropertiesForShaderPackSource(shaderPackSource);

         for (int var4 = 0; var4 < var2.length; var4++) {
            ShaderOption var5 = var2[var4];
            String var6 = var3.getProperty(var5.getText());
            if (var6 != null) {
               var5.resetValue();
               if (!var5.setValue(var6)) {
                  Config.warn("[Shaders] Invalid value, option: " + var5.getText() + ", value: " + var6);
               }
            }
         }

         return var2;
      } catch (IOException var7) {
         Config.warn("[Shaders] Error reading configuration for " + shaderPackSource.getOff());
         var7.printStackTrace();
         return null;
      }
   }

   public static Properties getPropertiesForShaderPackSource(ShaderPackSource var0) throws IOException {
      OrderedProperties var1 = new OrderedProperties();
      String var2 = "shaderpacks/" + var0.getOff() + ".txt";
      File var3 = new File(Minecraft.getMinecraft().mcDataDir, var2);
      if (var3.exists() && var3.isFile() && var3.canRead()) {
         FileInputStream var4 = new FileInputStream(var3);
         var1.load(var4);
         var4.close();
         return var1;
      } else {
         return var1;
      }
   }

   public static ShaderOption[] computeShaderOptionArray_2(ShaderOption[] var0) {
      ArrayList var2 = new ArrayList();

      for (int var3 = 0; var3 < var0.length; var3++) {
         ShaderOption var4 = var0[var3];
         if (var4.isEnabled() && var4.isValueChanged()) {
            var2.add(var4);
         }
      }

      return (ShaderOption[]) var2.toArray(new ShaderOption[var2.size()]);
   }

   public static String applyOptions(String var0, ShaderOption[] var1) {
      if (var1 != null && var1.length > 0) {
         for (int var3 = 0; var3 < var1.length; var3++) {
            ShaderOption var4 = var1[var3];
            if (var4.matchesOptionLine(var0)) {
               var0 = var4.getSourceLine();
               break;
            }
         }

         return var0;
      } else {
         return var0;
      }
   }

   public static ArrayList getArrayList() {
      ArrayList var1 = new ArrayList();
      var1.add("OFF");
      var1.add("(internal)");
      int var2 = var1.size();

      try {
         if (!file.exists()) {
            file.mkdir();
         }

         File[] var3 = file.listFiles();

         for (int var4 = 0; var4 < var3.length; var4++) {
            File var5 = var3[var4];
            String var6 = var5.getName();
            if (var5.isDirectory()) {
               if (!var6.equals("debug")) {
                  File var7 = new File(var5, "shaders");
                  if (var7.exists() && var7.isDirectory()) {
                     var1.add(var6);
                  }
               }
            } else if (var5.isFile() && var6.toLowerCase().endsWith(".zip")) {
               var1.add(var6);
            }
         }
      } catch (Exception var8) {
      }

      List var9 = var1.subList(var2, var1.size());
      Collections.sort(var9, String.CASE_INSENSITIVE_ORDER);
      return var1;
   }

   public static int checkFramebufferStatus(String var0) {
      int var1 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
      if (var1 != 36053) {
         System.err.format("FramebufferStatus 0x%04X at %s\n", var1, var0);
      }

      return var1;
   }

   public static int checkGLError(String var0) {
      int var1 = GlStateManager.getError();
      if (var1 != 0 && OpenGlErrorSuppressor.matches(var1)) {
         String var2 = Config.getGlErrorString(var1);
         String var3 = getErrorInfo(var1, var0);
         String var4 = String.format("OpenGL error: %s (%s)%s, at: %s", var1, var2, var3, var0);
         ShadersLogger.error(var4);
         if (Config.isShowGlErrors() && RateLimiter.tryAcquire("ShowGlErrorShaders", 10000L)) {
            String var5 = I18n.format("of.message.openglError", new Object[]{var1, var2});
            printChat(var5);
         }
      }

      return var1;
   }

   public static String getErrorInfo(int var0, String var1) {
      StringBuilder var2 = new StringBuilder();
      if (var0 == 1286) {
         int var3 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
         String var4 = getFramebufferStatusText(var3);
         String var5 = ", fbStatus: " + var3 + " (" + var4 + ")";
         var2.append(var5);
      }

      String var6 = shaderProgram_32.getText();
      if (var6.isEmpty()) {
         var6 = "none";
      }

      var2.append(", program: " + var6);
      ShaderProgram var7 = computeShaderProgram(activeProgramID);
      if (var7 != shaderProgram_32) {
         String var8 = var7.getText();
         if (var8.isEmpty()) {
            var8 = "none";
         }

         var2.append(" (" + var8 + ")");
      }

      if (var1.equals("setDrawBuffers")) {
         var2.append(", drawBuffers: " + shaderProgram_32.getText_2());
      }

      return var2.toString();
   }

   public static ShaderProgram computeShaderProgram(int var0) {
      for (int var2 = 0; var2 < shaderProgramArray_3.length; var2++) {
         ShaderProgram var3 = shaderProgramArray_3[var2];
         if (var3.getProgramId() == var0) {
            return var3;
         }
      }

      return shaderProgram;
   }

   public static String getFramebufferStatusText(int var0) {
      switch (var0) {
         case 33305:
            return "Undefined";
         case 36053:
            return "Complete";
         case 36054:
            return "Incomplete attachment";
         case 36055:
            return "Incomplete missing attachment";
         case 36059:
            return "Incomplete draw buffer";
         case 36060:
            return "Incomplete read buffer";
         case 36061:
            return "Unsupported";
         case 36182:
            return "Incomplete multisample";
         case 36264:
            return "Incomplete layer targets";
         default:
            return "Unknown";
      }
   }

   public static void printChat(String var0) {
      mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(var0));
   }

   public static void printChatAndLogError(String var0) {
      ShadersLogger.error(var0);
      mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(var0));
   }

   public static void printIntBuffer(String var0, IntBuffer var1) {
      StringBuilder var3 = new StringBuilder(128);
      var3.append(var0).append(" [pos ").append(var1.position()).append(" lim ").append(var1.limit()).append(" cap ").append(var1.capacity()).append(" :");
      int var4 = var1.limit();

      for (int var5 = 0; var5 < var4; var5++) {
         var3.append(" ").append(var1.get(var5));
      }

      var3.append("]");
      ShadersLogger.info(var3.toString());
   }

   public static void startup(Minecraft var0) {
      checkShadersModInstalled();
      var0 = Minecraft.getMinecraft();
      contextCapabilities = GLContext.getCapabilities();
      glVersionString = GL11.glGetString(7938);
      glVendorString = GL11.glGetString(7936);
      glRendererString = GL11.glGetString(7937);
      ShadersLogger.info("OpenGL Version: " + glVersionString);
      ShadersLogger.info("Vendor:  " + glVendorString);
      ShadersLogger.info("Renderer: " + glRendererString);
      String var10000 = contextCapabilities.OpenGL20 ? " 2.0 " : " - ";
      String var10001 = contextCapabilities.OpenGL21 ? " 2.1 " : " - ";
      String var10002 = contextCapabilities.OpenGL30 ? " 3.0 " : " - ";
      String var10003 = contextCapabilities.OpenGL32 ? " 3.2 " : " - ";
      String var1 = contextCapabilities.OpenGL40 ? " 4.0 " : " - ";
      String var2 = var10003;
      String var3 = var10002;
      String var4 = var10001;
      String var5 = var10000;
      ShadersLogger.info("Capabilities: " + var5 + var4 + var3 + var2 + var1);
      ShadersLogger.info("GL_MAX_DRAW_BUFFERS: " + GL11.glGetInteger(34852));
      ShadersLogger.info("GL_MAX_COLOR_ATTACHMENTS_EXT: " + GL11.glGetInteger(36063));
      ShadersLogger.info("GL_MAX_TEXTURE_IMAGE_UNITS: " + GL11.glGetInteger(34930));
      hasGlGenMipmap = contextCapabilities.OpenGL30;
      processFile();
   }

   public static void updateBlockLightLevel() {
      if (isOldLighting()) {
         blockLightLevel05 = 0.5F;
         blockLightLevel06 = 0.6F;
         blockLightLevel08 = 0.8F;
      } else {
         blockLightLevel05 = 1.0F;
         blockLightLevel06 = 1.0F;
         blockLightLevel08 = 1.0F;
      }
   }

   public static boolean isOldHandLight() {
      return !booleanShaderOption_2.isDefault() ? booleanShaderOption_2.isTrue() : (!booleanShaderOption_4.isDefault() ? booleanShaderOption_4.isTrue() : true);
   }

   public static boolean isDynamicHandLight() {
      return !booleanShaderOption_5.isDefault() ? booleanShaderOption_5.isTrue() : true;
   }

   public static boolean isOldLighting() {
      return !booleanShaderOption.isDefault() ? booleanShaderOption.isTrue() : (!booleanShaderOption_3.isDefault() ? booleanShaderOption_3.isTrue() : true);
   }

   public static boolean isRenderShadowTranslucent() {
      return !booleanShaderOption_6.isFalse();
   }

   public static boolean isUnderwaterOverlay() {
      return !booleanShaderOption_7.isFalse();
   }

   public static boolean isSun() {
      return !booleanShaderOption_8.isFalse();
   }

   public static boolean isMoon() {
      return !booleanShaderOption_9.isFalse();
   }

   public static boolean isVignette() {
      return !booleanShaderOption_10.isFalse();
   }

   public static boolean isEnumWorldBlockLayer(EnumWorldBlockLayer var0) {
      switch (ShaderSwitchMap.valueArray_3[var0.ordinal()]) {
         case 1:
            return booleanShaderOption_11.isTrue();
         case 2:
            return booleanShaderOption_12.isTrue();
         case 3:
            return booleanShaderOption_13.isTrue();
         case 4:
            return booleanShaderOption_14.isTrue();
         default:
            return false;
      }
   }

   public static boolean isRainDepth() {
      return booleanShaderOption_15.isTrue();
   }

   public static boolean isBeaconBeamDepth() {
      return booleanShaderOption_16.isTrue();
   }

   public static boolean isSeparateAo() {
      return booleanShaderOption_17.isTrue();
   }

   public static boolean isFrustumCulling() {
      return !booleanShaderOption_18.isFalse();
   }

   public static void init() {
      boolean var1;
      if (!isInitializedOnce) {
         isInitializedOnce = true;
         var1 = true;
      } else {
         var1 = false;
      }

      if (!isShaderPackInitialized) {
         checkGLError("Shaders.init pre");
         if (getShaderPackName() != null) {
         }

         if (!contextCapabilities.OpenGL20) {
            printChatAndLogError("No OpenGL 2.0");
         }

         if (!contextCapabilities.GL_EXT_framebuffer_object) {
            printChatAndLogError("No EXT_framebuffer_object");
         }

         intBuffer_6.position(0).limit(8);
         intBuffer_2.position(0).limit(16);
         intBuffer_3.position(0).limit(3);
         intBuffer_7.position(0).limit(8);
         intBuffer_5.position(0).limit(2);
         intBuffer_4.position(0).limit(8);
         usedColorBuffers = 4;
         usedDepthBuffers = 1;
         usedShadowColorBuffers = 0;
         usedShadowDepthBuffers = 0;
         usedColorAttachs = 1;
         usedDrawBuffers = 1;
         Arrays.fill(valueArray, 6408);
         Arrays.fill(flagArray, true);
         Arrays.fill(vector4fArray, null);
         Arrays.fill(flagArray_2, false);
         Arrays.fill(flagArray_3, false);
         Arrays.fill(flagArray_4, false);
         Arrays.fill(flagArray_5, false);
         Arrays.fill(flagArray_6, false);
         centerDepthSmoothEnabled = false;
         noiseTextureEnabled = false;
         sunPathRotation = 0.0F;
         shadowIntervalSize = 2.0F;
         shadowMapWidth = 1024;
         shadowMapHeight = 1024;
         shadowMapSpecifiedWidth = 1024;
         shadowMapSpecifiedHeight = 1024;
         shadowMapFOV = 90.0F;
         shadowMapHalfPlane = 160.0F;
         shadowMapIsOrtho = true;
         shadowDistanceRenderMul = -1.0F;
         ambientOcclusionLevel = -1.0F;
         useEntityAttrib = false;
         useMidTexCoordAttrib = false;
         useTangentAttrib = false;
         waterShadowEnabled = false;
         hasGeometryShaders = false;
         updateBlockLightLevel();
         SmoothedValueCache.clearCache();
         shaderUniformRegistry.resetUniforms();
         if (shaderExpressionSet != null) {
            shaderExpressionSet.reset();
         }

         ShaderProfile var2 = ShaderOptionMatcher.computeShaderProfile(shaderProfileArray, shaderOptionArray, false);
         String var3 = "";
         if (world != null) {
            int var4 = world.provider.getDimensionId();
            if (shaderPackDimensions.contains(var4)) {
               var3 = "world" + var4 + "/";
            }
         }

         for (int var14 = 0; var14 < shaderProgramArray_3.length; var14++) {
            ShaderProgram var5 = shaderProgramArray_3[var14];
            var5.resetProgramIds();
            var5.resetProperties();
            if (var5.getShaderProgramType() != ShaderProgramType.NONE) {
               String var6 = var5.getText();
               String var7 = var3 + var6;
               boolean var8 = true;
               if (shaderPackProgramConditions.containsKey(var7)) {
                  var8 = var8 && ((BooleanExpression)shaderPackProgramConditions.get(var7)).evaluate();
               }

               if (var2 != null) {
                  var8 = var8 && !var2.isProgramDisabled(var7);
               }

               if (!var8) {
                  ShadersLogger.info("Program disabled: " + var7);
                  var6 = "<disabled>";
                  var7 = var3 + var6;
               }

               String var9 = "/shaders/" + var7;
               String var10 = var9 + ".vsh";
               String var11 = var9 + ".gsh";
               String var12 = var9 + ".fsh";
               setupProgram(var5, var10, var11, var12);
               int var13 = var5.getProgramId();
               if (var13 > 0) {
                  ShadersLogger.info("Program loaded: " + var7);
               }

               initDrawBuffers(var5);
               processShaderProgram(var5);
            }
         }

         hasDeferredPrograms = false;

         for (int var15 = 0; var15 < shaderProgramArray.length; var15++) {
            if (shaderProgramArray[var15].getProgramId() != 0) {
               hasDeferredPrograms = true;
               break;
            }
         }

         usedColorAttachs = usedColorBuffers;
         shadowPassInterval = usedShadowDepthBuffers > 0 ? 1 : 0;
         shouldSkipDefaultShadow = usedShadowDepthBuffers > 0;
         ShadersLogger.info("usedColorBuffers: " + usedColorBuffers);
         ShadersLogger.info("usedDepthBuffers: " + usedDepthBuffers);
         ShadersLogger.info("usedShadowColorBuffers: " + usedShadowColorBuffers);
         ShadersLogger.info("usedShadowDepthBuffers: " + usedShadowDepthBuffers);
         ShadersLogger.info("usedColorAttachs: " + usedColorAttachs);
         ShadersLogger.info("usedDrawBuffers: " + usedDrawBuffers);
         intBuffer_6.position(0).limit(usedDrawBuffers);
         intBuffer_2.position(0).limit(usedColorBuffers * 2);
         toggleIntBuffer.reset();

         for (int var16 = 0; var16 < usedDrawBuffers; var16++) {
            intBuffer_6.put(var16, 36064 + var16);
         }

         int var17 = GL11.glGetInteger(34852);
         if (usedDrawBuffers > var17) {
            printChatAndLogError("[Shaders] Error: Not enough draw buffers, needed: " + usedDrawBuffers + ", available: " + var17);
         }

         intBuffer_7.position(0).limit(usedShadowColorBuffers);

         for (int var18 = 0; var18 < usedShadowColorBuffers; var18++) {
            intBuffer_7.put(var18, 36064 + var18);
         }

         for (int var19 = 0; var19 < shaderProgramArray_3.length; var19++) {
            ShaderProgram var21 = shaderProgramArray_3[var19];
            ShaderProgram var22 = var21;

            while (var22.getProgramId() == 0 && var22.getShaderProgram() != var22) {
               var22 = var22.getShaderProgram();
            }

            if (var22 != var21 && var21 != shaderProgram_2) {
               var21.processShaderProgram(var22);
            }
         }

         resize();
         resizeShadow();
         if (noiseTextureEnabled) {
            setupNoiseTexture();
         }

         if (iTextureObject == null) {
            iTextureObject = TextureUtils.getITextureObject();
         }

         GlStateManager.pushMatrix();
         GlStateManager.rotate(-90.0F, 0.0F, 1.0F, 0.0F);
         preCelestialRotate();
         postCelestialRotate();
         GlStateManager.popMatrix();
         isShaderPackInitialized = true;
         loadEntityDataMap();
         resetDisplayLists();
         if (!var1) {
         }

         checkGLError("Shaders.init");
      }
   }

   public static void initDrawBuffers(ShaderProgram var0) {
      int var2 = GL11.glGetInteger(34852);
      Arrays.fill(var0.getFlagArray(), false);
      if (var0 == shaderProgram_31) {
         var0.setIntBuffer((IntBuffer)null);
      } else if (var0.getProgramId() == 0) {
         if (var0 == shaderProgram_2) {
            var0.setIntBuffer(intBuffer_8);
         } else {
            var0.setIntBuffer(intBuffer_9);
         }
      } else {
         String var3 = var0.getText_2();
         if (var3 == null) {
            if (var0 != shaderProgram_2 && var0 != shaderProgram_3 && var0 != shaderProgram_4) {
               var0.setIntBuffer(intBuffer_6);
               usedDrawBuffers = usedColorBuffers;
               Arrays.fill(var0.getFlagArray(), 0, usedColorBuffers, true);
            } else {
               var0.setIntBuffer(intBuffer_7);
            }
         } else {
            IntBuffer var4 = var0.getIntBuffer_2();
            int var5 = var3.length();
            usedDrawBuffers = Math.max(usedDrawBuffers, var5);
            var5 = Math.min(var5, var2);
            var0.setIntBuffer(var4);
            var4.limit(var5);

            for (int var6 = 0; var6 < var5; var6++) {
               int var7 = getDrawBuffer(var0, var3, var6);
               var4.put(var6, var7);
            }
         }
      }
   }

   public static int getDrawBuffer(ShaderProgram var0, String var1, int var2) {
      int var3 = 0;
      if (var2 >= var1.length()) {
         return var3;
      }

      int var4 = var1.charAt(var2) - '0';
      if (var0 == shaderProgram_2) {
         if (var4 >= 0 && var4 <= 1) {
            var3 = var4 + 36064;
            usedShadowColorBuffers = Math.max(usedShadowColorBuffers, var4);
         }

         return var3;
      } else {
         if (var4 >= 0 && var4 <= 7) {
            var0.getFlagArray()[var4] = true;
            var3 = var4 + 36064;
            usedColorAttachs = Math.max(usedColorAttachs, var4);
            usedColorBuffers = Math.max(usedColorBuffers, var4);
         }

         return var3;
      }
   }

   public static void processShaderProgram(ShaderProgram var0) {
      boolean[] var2 = var0.getFlagArray();
      Boolean[] var3 = var0.getBoolValArray();

      for (int var4 = 0; var4 < var3.length; var4++) {
         Boolean var5 = var3[var4];
         if (var5 != null) {
            var2[var4] = var5;
         }
      }
   }

   public static void resetDisplayLists() {
      ShadersLogger.info("Reset model renderers");
      countResetDisplayLists++;
      ShadersLogger.info("Reset world renderers");
      mc.renderGlobal.loadRenderers();
   }

   public static void setupProgram(ShaderProgram var0, String var1, String var2, String var3) {
      checkGLError("pre setupProgram");
      int var5 = ARBShaderObjects.glCreateProgramObjectARB();
      checkGLError("create");
      if (var5 != 0) {
         progUseEntityAttrib = false;
         progUseMidTexCoordAttrib = false;
         progUseTangentAttrib = false;
         int var6 = createVertShader(var0, var1);
         int var7 = createGeomShader(var0, var2);
         int var8 = createFragShader(var0, var3);
         checkGLError("create");
         if (var6 == 0 && var7 == 0 && var8 == 0) {
            ARBShaderObjects.glDeleteObjectARB(var5);
            boolean var15 = false;
            var0.resetProgramIds();
         } else {
            if (var6 != 0) {
               ARBShaderObjects.glAttachObjectARB(var5, var6);
               checkGLError("attach");
            }

            if (var7 != 0) {
               ARBShaderObjects.glAttachObjectARB(var5, var7);
               checkGLError("attach");
               if (progArbGeometryShader4) {
                  ARBGeometryShader4.glProgramParameteriARB(var5, 36315, 4);
                  ARBGeometryShader4.glProgramParameteriARB(var5, 36316, 5);
                  ARBGeometryShader4.glProgramParameteriARB(var5, 36314, progMaxVerticesOut);
                  checkGLError("arbGeometryShader4");
               }

               hasGeometryShaders = true;
            }

            if (var8 != 0) {
               ARBShaderObjects.glAttachObjectARB(var5, var8);
               checkGLError("attach");
            }

            if (progUseEntityAttrib) {
               ARBVertexShader.glBindAttribLocationARB(var5, entityAttrib, "mc_Entity");
               checkGLError("mc_Entity");
            }

            if (progUseMidTexCoordAttrib) {
               ARBVertexShader.glBindAttribLocationARB(var5, midTexCoordAttrib, "mc_midTexCoord");
               checkGLError("mc_midTexCoord");
            }

            if (progUseTangentAttrib) {
               ARBVertexShader.glBindAttribLocationARB(var5, tangentAttrib, "at_tangent");
               checkGLError("at_tangent");
            }

            ARBShaderObjects.glLinkProgramARB(var5);
            if (GL20.glGetProgrami(var5, 35714) != 1) {
               ShadersLogger.error("Error linking program: " + var5 + " (" + var0.getText() + ")");
            }

            matches(var5, var0.getText());
            if (var6 != 0) {
               ARBShaderObjects.glDetachObjectARB(var5, var6);
               ARBShaderObjects.glDeleteObjectARB(var6);
            }

            if (var7 != 0) {
               ARBShaderObjects.glDetachObjectARB(var5, var7);
               ARBShaderObjects.glDeleteObjectARB(var7);
            }

            if (var8 != 0) {
               ARBShaderObjects.glDetachObjectARB(var5, var8);
               ARBShaderObjects.glDeleteObjectARB(var8);
            }

            var0.setProgramId(var5);
            var0.setObjectId(var5);
            processShaderProgram_2(var0);
            ARBShaderObjects.glValidateProgramARB(var5);
            processShaderProgram_2(shaderProgram);
            matches(var5, var0.getText());
            int var9 = GL20.glGetProgrami(var5, 35715);
            if (var9 != 1) {
               String var10 = "\"";
               String var10001 = var0.getText();
               String var11 = var10;
               String var12 = var10001;
               String var13 = var10;
               printChatAndLogError("[Shaders] Error: Invalid program " + var13 + var12 + var11);
               ARBShaderObjects.glDeleteObjectARB(var5);
               boolean var14 = false;
               var0.resetProgramIds();
            }
         }
      }
   }

   public static int createVertShader(ShaderProgram var0, String var1) {
      int var3 = ARBShaderObjects.glCreateShaderObjectARB(35633);
      if (var3 == 0) {
         return 0;
      }

      StringBuilder var4 = new StringBuilder(131072);
      BufferedReader var5 = null;

      try {
         var5 = new BufferedReader(computeReader(var1));
      } catch (Exception var11) {
         ARBShaderObjects.glDeleteObjectARB(var3);
         return 0;
      }

      ShaderOption[] var6 = computeShaderOptionArray_2(shaderOptionArray);
      ArrayList var7 = new ArrayList();
      if (var5 != null) {
         try {
            var5 = ShaderPackParser.computeBufferedReader(var5, var1, shaderPackSource, 0, var7, 0);
            client.minecraft.optifine.ShaderPreprocessor var8 = new client.minecraft.optifine.ShaderPreprocessor();

            while (true) {
               String var9 = var5.readLine();
               if (var9 == null) {
                  var5.close();
                  break;
               }

               var9 = applyOptions(var9, var6);
               var4.append(var9).append('\n');
               if (var8.processLine(var9)) {
                  ShaderExpression var10 = ShaderPackParserHelper.computeShaderExpression(var9);
                  if (var10 != null) {
                     if (var10.isAttributeNamed("mc_Entity")) {
                        useEntityAttrib = true;
                        progUseEntityAttrib = true;
                     } else if (var10.isAttributeNamed("mc_midTexCoord")) {
                        useMidTexCoordAttrib = true;
                        progUseMidTexCoordAttrib = true;
                     } else if (var10.isAttributeNamed("at_tangent")) {
                        useTangentAttrib = true;
                        progUseTangentAttrib = true;
                     }

                     if (var10.isConstIntNamed("countInstances")) {
                        var0.setCountInstances(var10.parseIntValue());
                        ShadersLogger.info("countInstances: " + var0.getCountInstances());
                     }
                  }
               }
            }
         } catch (Exception var12) {
            ShadersLogger.error("Couldn't read " + var1 + "!");
            var12.printStackTrace();
            ARBShaderObjects.glDeleteObjectARB(var3);
            return 0;
         }
      }

      if (SAVE_FINAL_SHADERS) {
         processFile(var1, var4.toString());
      }

      ARBShaderObjects.glShaderSourceARB(var3, var4);
      ARBShaderObjects.glCompileShaderARB(var3);
      if (GL20.glGetShaderi(var3, 35713) != 1) {
         ShadersLogger.error("Error compiling vertex shader: " + var1);
      }

      matches(var3, var1, var7);
      return var3;
   }

   public static int createGeomShader(ShaderProgram var0, String var1) {
      int var3 = ARBShaderObjects.glCreateShaderObjectARB(36313);
      if (var3 == 0) {
         return 0;
      }

      StringBuilder var4 = new StringBuilder(131072);
      BufferedReader var5 = null;

      try {
         var5 = new BufferedReader(computeReader(var1));
      } catch (Exception var12) {
         ARBShaderObjects.glDeleteObjectARB(var3);
         return 0;
      }

      ShaderOption[] var6 = computeShaderOptionArray_2(shaderOptionArray);
      ArrayList var7 = new ArrayList();
      progArbGeometryShader4 = false;
      progMaxVerticesOut = 3;
      if (var5 != null) {
         try {
            var5 = ShaderPackParser.computeBufferedReader(var5, var1, shaderPackSource, 0, var7, 0);
            client.minecraft.optifine.ShaderPreprocessor var8 = new client.minecraft.optifine.ShaderPreprocessor();

            while (true) {
               String var9 = var5.readLine();
               if (var9 == null) {
                  var5.close();
                  break;
               }

               var9 = applyOptions(var9, var6);
               var4.append(var9).append('\n');
               if (var8.processLine(var9)) {
                  ShaderExpression var10 = ShaderPackParserHelper.computeShaderExpression(var9);
                  if (var10 != null) {
                     if (var10.isExtensionNamed("GL_ARB_geometry_shader4")) {
                        String var11 = Config.nullToEmpty(var10.getText_2());
                        if (var11.equals("enable") || var11.equals("require") || var11.equals("warn")) {
                           progArbGeometryShader4 = true;
                        }
                     }

                     if (var10.isConstIntNamed("maxVerticesOut")) {
                        progMaxVerticesOut = var10.parseIntValue();
                     }
                  }
               }
            }
         } catch (Exception var13) {
            ShadersLogger.error("Couldn't read " + var1 + "!");
            var13.printStackTrace();
            ARBShaderObjects.glDeleteObjectARB(var3);
            return 0;
         }
      }

      if (SAVE_FINAL_SHADERS) {
         processFile(var1, var4.toString());
      }

      ARBShaderObjects.glShaderSourceARB(var3, var4);
      ARBShaderObjects.glCompileShaderARB(var3);
      if (GL20.glGetShaderi(var3, 35713) != 1) {
         ShadersLogger.error("Error compiling geometry shader: " + var1);
      }

      matches(var3, var1, var7);
      return var3;
   }

   public static int createFragShader(ShaderProgram var0, String var1) {
      int var3 = ARBShaderObjects.glCreateShaderObjectARB(35632);
      if (var3 == 0) {
         return 0;
      }

      StringBuilder var4 = new StringBuilder(131072);
      BufferedReader var5 = null;

      try {
         var5 = new BufferedReader(computeReader(var1));
      } catch (Exception var15) {
         ARBShaderObjects.glDeleteObjectARB(var3);
         return 0;
      }

      ShaderOption[] var6 = computeShaderOptionArray_2(shaderOptionArray);
      ArrayList var7 = new ArrayList();
      if (var5 != null) {
         try {
            var5 = ShaderPackParser.computeBufferedReader(var5, var1, shaderPackSource, 0, var7, 0);
            client.minecraft.optifine.ShaderPreprocessor var8 = new client.minecraft.optifine.ShaderPreprocessor();

            while (true) {
               String var9 = var5.readLine();
               if (var9 == null) {
                  var5.close();
                  break;
               }

               var9 = applyOptions(var9, var6);
               var4.append(var9).append('\n');
               if (var8.processLine(var9)) {
                  ShaderExpression var10 = ShaderPackParserHelper.computeShaderExpression(var9);
                  if (var10 != null) {
                     if (var10.isUniform()) {
                        String var11 = var10.getText();
                        int var12;
                        if ((var12 = ShaderPackParserHelper.parseShadowTextureIndex(var11)) >= 0) {
                           usedShadowDepthBuffers = Math.max(usedShadowDepthBuffers, var12 + 1);
                        } else if ((var12 = ShaderPackParserHelper.parseShadowColorIndex(var11)) >= 0) {
                           usedShadowColorBuffers = Math.max(usedShadowColorBuffers, var12 + 1);
                        } else if ((var12 = ShaderPackParserHelper.parseDepthTextureIndex(var11)) >= 0) {
                           usedDepthBuffers = Math.max(usedDepthBuffers, var12 + 1);
                        } else if (var11.equals("gdepth") && valueArray[1] == 6408) {
                           valueArray[1] = 34836;
                        } else if ((var12 = ShaderPackParserHelper.parseGauxOrColortexIndex(var11)) >= 0) {
                           usedColorBuffers = Math.max(usedColorBuffers, var12 + 1);
                        } else if (var11.equals("centerDepthSmooth")) {
                           centerDepthSmoothEnabled = true;
                        }
                     } else if (var10.isConstIntNamed("shadowMapResolution") || var10.isPropertyNamed("SHADOWRES")) {
                        shadowMapSpecifiedWidth = shadowMapSpecifiedHeight = var10.parseIntValue();
                        shadowMapWidth = shadowMapHeight = Math.round(shadowMapSpecifiedWidth * configShadowResMul);
                        ShadersLogger.info("Shadow map resolution: " + shadowMapSpecifiedWidth);
                     } else if (var10.isConstFloatNamed("shadowMapFov") || var10.isPropertyNamed("SHADOWFOV")) {
                        shadowMapFOV = var10.parseFloatValue();
                        shadowMapIsOrtho = false;
                        ShadersLogger.info("Shadow map field of view: " + shadowMapFOV);
                     } else if (var10.isConstFloatNamed("shadowDistance") || var10.isPropertyNamed("SHADOWHPL")) {
                        shadowMapHalfPlane = var10.parseFloatValue();
                        shadowMapIsOrtho = true;
                        ShadersLogger.info("Shadow map distance: " + shadowMapHalfPlane);
                     } else if (var10.isConstFloatNamed("shadowDistanceRenderMul")) {
                        shadowDistanceRenderMul = var10.parseFloatValue();
                        ShadersLogger.info("Shadow distance render mul: " + shadowDistanceRenderMul);
                     } else if (var10.isConstFloatNamed("shadowIntervalSize")) {
                        shadowIntervalSize = var10.parseFloatValue();
                        ShadersLogger.info("Shadow map interval size: " + shadowIntervalSize);
                     } else if (var10.isConstBoolNamedValue("generateShadowMipmap", true)) {
                        Arrays.fill(flagArray_3, true);
                        ShadersLogger.info("Generate shadow mipmap");
                     } else if (var10.isConstBoolNamedValue("generateShadowColorMipmap", true)) {
                        Arrays.fill(flagArray_5, true);
                        ShadersLogger.info("Generate shadow color mipmap");
                     } else if (var10.isConstBoolNamedValue("shadowHardwareFiltering", true)) {
                        Arrays.fill(flagArray_2, true);
                        ShadersLogger.info("Hardware shadow filtering enabled.");
                     } else if (var10.isConstBoolNamedValue("shadowHardwareFiltering0", true)) {
                        flagArray_2[0] = true;
                        ShadersLogger.info("shadowHardwareFiltering0");
                     } else if (var10.isConstBoolNamedValue("shadowHardwareFiltering1", true)) {
                        flagArray_2[1] = true;
                        ShadersLogger.info("shadowHardwareFiltering1");
                     } else if (var10.isConstBoolNamedAnyValue("shadowtex0Mipmap", "shadowtexMipmap", true)) {
                        flagArray_3[0] = true;
                        ShadersLogger.info("shadowtex0Mipmap");
                     } else if (var10.isConstBoolNamedValue("shadowtex1Mipmap", true)) {
                        flagArray_3[1] = true;
                        ShadersLogger.info("shadowtex1Mipmap");
                     } else if (var10.isConstBoolNamedAnyValue("shadowcolor0Mipmap", "shadowColor0Mipmap", true)) {
                        flagArray_5[0] = true;
                        ShadersLogger.info("shadowcolor0Mipmap");
                     } else if (var10.isConstBoolNamedAnyValue("shadowcolor1Mipmap", "shadowColor1Mipmap", true)) {
                        flagArray_5[1] = true;
                        ShadersLogger.info("shadowcolor1Mipmap");
                     } else if (var10.isConstBoolNamedAny3Value("shadowtex0Nearest", "shadowtexNearest", "shadow0MinMagNearest", true)) {
                        flagArray_4[0] = true;
                        ShadersLogger.info("shadowtex0Nearest");
                     } else if (var10.isConstBoolNamedAnyValue("shadowtex1Nearest", "shadow1MinMagNearest", true)) {
                        flagArray_4[1] = true;
                        ShadersLogger.info("shadowtex1Nearest");
                     } else if (var10.isConstBoolNamedAny3Value("shadowcolor0Nearest", "shadowColor0Nearest", "shadowColor0MinMagNearest", true)) {
                        flagArray_6[0] = true;
                        ShadersLogger.info("shadowcolor0Nearest");
                     } else if (var10.isConstBoolNamedAny3Value("shadowcolor1Nearest", "shadowColor1Nearest", "shadowColor1MinMagNearest", true)) {
                        flagArray_6[1] = true;
                        ShadersLogger.info("shadowcolor1Nearest");
                     } else if (var10.isConstFloatNamed("wetnessHalflife") || var10.isPropertyNamed("WETNESSHL")) {
                        wetnessHalfLife = var10.parseFloatValue();
                        ShadersLogger.info("Wetness halflife: " + wetnessHalfLife);
                     } else if (var10.isConstFloatNamed("drynessHalflife") || var10.isPropertyNamed("DRYNESSHL")) {
                        drynessHalfLife = var10.parseFloatValue();
                        ShadersLogger.info("Dryness halflife: " + drynessHalfLife);
                     } else if (var10.isConstFloatNamed("eyeBrightnessHalflife")) {
                        eyeBrightnessHalfLife = var10.parseFloatValue();
                        ShadersLogger.info("Eye brightness halflife: " + eyeBrightnessHalfLife);
                     } else if (var10.isConstFloatNamed("centerDepthHalflife")) {
                        centerDepthSmoothHalfLife = var10.parseFloatValue();
                        ShadersLogger.info("Center depth halflife: " + centerDepthSmoothHalfLife);
                     } else if (var10.isConstFloatNamed("sunPathRotation")) {
                        sunPathRotation = var10.parseFloatValue();
                        ShadersLogger.info("Sun path rotation: " + sunPathRotation);
                     } else if (var10.isConstFloatNamed("ambientOcclusionLevel")) {
                        ambientOcclusionLevel = Config.clamp(var10.parseFloatValue(), 0.0F, 1.0F);
                        ShadersLogger.info("AO Level: " + ambientOcclusionLevel);
                     } else if (var10.isConstIntNamed("superSamplingLevel")) {
                        int var20 = var10.parseIntValue();
                        if (var20 > 1) {
                           ShadersLogger.info("Super sampling level: " + var20 + "x");
                           superSamplingLevel = var20;
                        } else {
                           superSamplingLevel = 1;
                        }
                     } else if (var10.isConstIntNamed("noiseTextureResolution")) {
                        noiseTextureResolution = var10.parseIntValue();
                        noiseTextureEnabled = true;
                        ShadersLogger.info("Noise texture enabled");
                        ShadersLogger.info("Noise texture resolution: " + noiseTextureResolution);
                     } else if (var10.isConstIntSuffix("Format")) {
                        String var21 = StringPathUtils.removeSuffix(var10.getText(), "Format");
                        String var29 = var10.getText_2();
                        int var13 = getBufferIndexFromString(var21);
                        int var14 = getTextureFormatFromString(var29);
                        if (var13 >= 0 && var14 != 0) {
                           valueArray[var13] = var14;
                           ShadersLogger.info("%s format: %s", new Object[]{var21, var29});
                        }
                     } else if (var10.isConstBoolSuffixValue("Clear", false)) {
                        if (ShaderPackParserHelper.isCompositeProgram(var1) || ShaderPackParserHelper.isDeferredProgram(var1)) {
                           String var22 = StringPathUtils.removeSuffix(var10.getText(), "Clear");
                           int var30 = getBufferIndexFromString(var22);
                           if (var30 >= 0) {
                              flagArray[var30] = false;
                              ShadersLogger.info("%s clear disabled", new Object[]{var22});
                           }
                        }
                     } else if (var10.isConstVec4Suffix("ClearColor")) {
                        if (ShaderPackParserHelper.isCompositeProgram(var1) || ShaderPackParserHelper.isDeferredProgram(var1)) {
                           String var23 = StringPathUtils.removeSuffix(var10.getText(), "ClearColor");
                           int var31 = getBufferIndexFromString(var23);
                           if (var31 >= 0) {
                              Vector4f var33 = var10.getVector4f();
                              if (var33 != null) {
                                 vector4fArray[var31] = var33;
                                 ShadersLogger.info("%s clear color: %s %s %s %s", new Object[]{var23, var33.getX(), var33.getY(), var33.getZ(), var33.getW()});
                              } else {
                                 ShadersLogger.warn("Invalid color value: " + var10.getText_2());
                              }
                           }
                        }
                     } else if (var10.isPropertyNamedValue("GAUX4FORMAT", "RGBA32F")) {
                        valueArray[7] = 34836;
                        ShadersLogger.info("gaux4 format : RGB32AF");
                     } else if (var10.isPropertyNamedValue("GAUX4FORMAT", "RGB32F")) {
                        valueArray[7] = 34837;
                        ShadersLogger.info("gaux4 format : RGB32F");
                     } else if (var10.isPropertyNamedValue("GAUX4FORMAT", "RGB16")) {
                        valueArray[7] = 32852;
                        ShadersLogger.info("gaux4 format : RGB16");
                     } else if (var10.isConstBoolSuffixValue("MipmapEnabled", true)) {
                        if (ShaderPackParserHelper.isCompositeProgram(var1)
                           || ShaderPackParserHelper.isDeferredProgram(var1)
                           || ShaderPackParserHelper.isFinalProgram(var1)) {
                           String var24 = StringPathUtils.removeSuffix(var10.getText(), "MipmapEnabled");
                           int var32 = getBufferIndexFromString(var24);
                           if (var32 >= 0) {
                              int var34 = var0.getMipmapEnabled();
                              var34 |= 1 << var32;
                              var0.setMipmapEnabled(var34);
                              ShadersLogger.info("%s mipmap enabled", new Object[]{var24});
                           }
                        }
                     } else if (var10.isPropertyNamed("DRAWBUFFERS")) {
                        String var25 = var10.getText_2();
                        if (ShaderPackParserHelper.isValidDrawBuffers(var25)) {
                           var0.setText_2(var25);
                        } else {
                           ShadersLogger.warn("Invalid draw buffers: " + var25);
                        }
                     }
                  }
               }
            }
         } catch (Exception var16) {
            ShadersLogger.error("Couldn't read " + var1 + "!");
            var16.printStackTrace();
            ARBShaderObjects.glDeleteObjectARB(var3);
            return 0;
         }
      }

      if (SAVE_FINAL_SHADERS) {
         processFile(var1, var4.toString());
      }

      ARBShaderObjects.glShaderSourceARB(var3, var4);
      ARBShaderObjects.glCompileShaderARB(var3);
      if (GL20.glGetShaderi(var3, 35713) != 1) {
         ShadersLogger.error("Error compiling fragment shader: " + var1);
      }

      matches(var3, var1, var7);
      return var3;
   }

   public static Reader computeReader(String var0) {
      return new InputStreamReader(shaderPackSource.computeInputStream(var0));
   }

   public static void processFile(String var0, String var1) {
      try {
         File var2 = new File(file, "debug/" + var0);
         var2.getParentFile().mkdirs();
         Config.writeText(var2, var1);
      } catch (IOException var3) {
         Config.warn("Error saving: " + var0);
         var3.printStackTrace();
      }
   }

   public static void processFile(File var0) {
      if (var0.exists() && var0.isDirectory()) {
         File[] var2 = var0.listFiles();
         if (var2 != null) {
            for (int var3 = 0; var3 < var2.length; var3++) {
               File var4 = var2[var3];
               if (var4.isDirectory()) {
                  processFile(var4);
               }

               var4.delete();
            }
         }
      }
   }

   public static boolean matches(int var0, String var1) {
      IntBuffer var2 = BufferUtils.createIntBuffer(1);
      ARBShaderObjects.glGetObjectParameterARB(var0, 35716, var2);
      int var3 = var2.get();
      if (var3 > 1) {
         ByteBuffer var4 = BufferUtils.createByteBuffer(var3);
         var2.flip();
         ARBShaderObjects.glGetInfoLogARB(var0, var2, var4);
         byte[] var5 = new byte[var3];
         var4.get(var5);
         if (var5[var3 - 1] == 0) {
            var5[var3 - 1] = 10;
         }

         String var6 = new String(var5, Charsets.US_ASCII);
         var6 = StringPathUtils.trimCharacters(var6, " \n\r\t");
         ShadersLogger.info("Info log: " + var1 + "\n" + var6);
         return false;
      } else {
         return true;
      }
   }

   public static boolean matches(int var0, String var1, List var2) {
      IntBuffer var4 = BufferUtils.createIntBuffer(1);
      int var5 = GL20.glGetShaderi(var0, 35716);
      if (var5 <= 1) {
         return true;
      }

      for (int var6 = 0; var6 < var2.size(); var6++) {
         String var7 = (String)var2.get(var6);
         ShadersLogger.info("File: " + (var6 + 1) + " = " + var7);
      }

      String var8 = GL20.glGetShaderInfoLog(var0, var5);
      var8 = StringPathUtils.trimCharacters(var8, " \n\r\t");
      ShadersLogger.info("Shader info log: " + var1 + "\n" + var8);
      return false;
   }

   public static void processIntBuffer(IntBuffer var0) {
      if (var0 == null) {
         var0 = intBuffer_8;
      }

      if (intBuffer != var0) {
         intBuffer = var0;
         GL20.glDrawBuffers(var0);
         checkGLError("setDrawBuffers");
      }
   }

   public static void processShaderProgram_2(ShaderProgram var0) {
      checkGLError("pre-useProgram");
      if (isShadowPass) {
         var0 = shaderProgram_2;
      } else if (isEntitiesGlowing) {
         var0 = shaderProgram_20;
      }

      if (shaderProgram_32 != var0) {
         updateAlphaBlend(shaderProgram_32, var0);
         shaderProgram_32 = var0;
         int var2 = var0.getProgramId();
         activeProgramID = var2;
         ARBShaderObjects.glUseProgramObjectARB(var2);
         if (checkGLError("useProgram") != 0) {
            var0.setProgramId(0);
            var2 = var0.getProgramId();
            activeProgramID = var2;
            ARBShaderObjects.glUseProgramObjectARB(var2);
         }

         shaderUniformRegistry.setShaderProgram(var2);
         if (shaderExpressionSet != null) {
            shaderExpressionSet.bindProgram(var2);
         }

         if (var2 != 0) {
            IntBuffer var3 = var0.getIntBuffer();
            if (isRenderingDfb) {
               processIntBuffer(var3);
            }

            activeCompositeMipmapSetting = var0.getMipmapEnabled();
            switch (ShaderSwitchMap.valueArray_4[var0.getShaderProgramType().ordinal()]) {
               case 1:
                  setProgramUniform1i(uniformIntTracker_3, 0);
                  setProgramUniform1i(uniformIntTracker_4, 1);
                  setProgramUniform1i(uniformIntTracker_5, 2);
                  setProgramUniform1i(uniformIntTracker_6, 3);
                  setProgramUniform1i(uniformIntTracker_7, waterShadowEnabled ? 5 : 4);
                  setProgramUniform1i(uniformIntTracker_8, 4);
                  setProgramUniform1i(uniformIntTracker_9, 4);
                  setProgramUniform1i(uniformIntTracker_10, 5);
                  setProgramUniform1i(uniformIntTracker_11, 6);
                  if (textureUnitArray != null || hasDeferredPrograms) {
                     setProgramUniform1i(uniformIntTracker_21, 7);
                     setProgramUniform1i(uniformIntTracker_22, 8);
                     setProgramUniform1i(uniformIntTracker_23, 9);
                     setProgramUniform1i(uniformIntTracker_24, 10);
                  }

                  setProgramUniform1i(uniformIntTracker_12, 11);
                  setProgramUniform1i(uniformIntTracker_13, 13);
                  setProgramUniform1i(uniformIntTracker_14, 13);
                  setProgramUniform1i(uniformIntTracker_15, 14);
                  setProgramUniform1i(uniformIntTracker_16, 15);
                  break;
               case 2:
               case 3:
                  setProgramUniform1i(uniformIntTracker_17, 0);
                  setProgramUniform1i(uniformIntTracker_18, 1);
                  setProgramUniform1i(uniformIntTracker_19, 2);
                  setProgramUniform1i(uniformIntTracker_20, 3);
                  setProgramUniform1i(uniformIntTracker_21, 7);
                  setProgramUniform1i(uniformIntTracker_22, 8);
                  setProgramUniform1i(uniformIntTracker_23, 9);
                  setProgramUniform1i(uniformIntTracker_24, 10);
                  setProgramUniform1i(uniformIntTracker_25, 0);
                  setProgramUniform1i(uniformIntTracker_26, 1);
                  setProgramUniform1i(uniformIntTracker_27, 2);
                  setProgramUniform1i(uniformIntTracker_28, 3);
                  setProgramUniform1i(uniformIntTracker_29, 7);
                  setProgramUniform1i(uniformIntTracker_30, 8);
                  setProgramUniform1i(uniformIntTracker_31, 9);
                  setProgramUniform1i(uniformIntTracker_32, 10);
                  setProgramUniform1i(uniformIntTracker_7, waterShadowEnabled ? 5 : 4);
                  setProgramUniform1i(uniformIntTracker_8, 4);
                  setProgramUniform1i(uniformIntTracker_9, 4);
                  setProgramUniform1i(uniformIntTracker_10, 5);
                  setProgramUniform1i(uniformIntTracker_33, 6);
                  setProgramUniform1i(uniformIntTracker_11, 6);
                  setProgramUniform1i(uniformIntTracker_12, 11);
                  setProgramUniform1i(uniformIntTracker_34, 12);
                  setProgramUniform1i(uniformIntTracker_13, 13);
                  setProgramUniform1i(uniformIntTracker_14, 13);
                  setProgramUniform1i(uniformIntTracker_15, 14);
                  setProgramUniform1i(uniformIntTracker_16, 15);
                  break;
               case 4:
                  setProgramUniform1i(uniformIntTracker_35, 0);
                  setProgramUniform1i(uniformIntTracker_3, 0);
                  setProgramUniform1i(uniformIntTracker_4, 1);
                  setProgramUniform1i(uniformIntTracker_5, 2);
                  setProgramUniform1i(uniformIntTracker_6, 3);
                  setProgramUniform1i(uniformIntTracker_7, waterShadowEnabled ? 5 : 4);
                  setProgramUniform1i(uniformIntTracker_8, 4);
                  setProgramUniform1i(uniformIntTracker_9, 4);
                  setProgramUniform1i(uniformIntTracker_10, 5);
                  if (textureUnitArray != null) {
                     setProgramUniform1i(uniformIntTracker_21, 7);
                     setProgramUniform1i(uniformIntTracker_22, 8);
                     setProgramUniform1i(uniformIntTracker_23, 9);
                     setProgramUniform1i(uniformIntTracker_24, 10);
                  }

                  setProgramUniform1i(uniformIntTracker_13, 13);
                  setProgramUniform1i(uniformIntTracker_14, 13);
                  setProgramUniform1i(uniformIntTracker_15, 14);
                  setProgramUniform1i(uniformIntTracker_16, 15);
            }

            ItemStack var4 = mc.thePlayer != null ? mc.thePlayer.getHeldItem() : null;
            Item var5 = var4 != null ? var4.getItem() : null;
            int var6 = -1;
            Block var7 = null;
            if (var5 != null) {
               var6 = Item.itemRegistry.getIDForObject(var5);
               var7 = (Block)Block.blockRegistry.getObjectById(var6);
               var6 = ShadersItemMapping.mapItemId(var6);
            }

            int var8 = var7 != null ? var7.getLightValue() : 0;
            setProgramUniform1i(uniformIntTracker_36, var6);
            setProgramUniform1i(uniformIntTracker_37, var8);
            setProgramUniform1i(uniformIntTracker_40, fogEnabled ? fogMode : 0);
            setProgramUniform1f(shaderUniform1f, fogEnabled ? fogDensity : 0.0F);
            setProgramUniform3f(shaderUniformVec3, fogColorR, fogColorG, fogColorB);
            setProgramUniform3f(shaderUniformVec3_2, skyColorR, skyColorG, skyColorB);
            setProgramUniform1i(uniformIntTracker_41, (int)(worldTime % 24000L));
            setProgramUniform1i(uniformIntTracker_42, (int)(worldTime / 24000L));
            setProgramUniform1i(uniformIntTracker_43, moonPhase);
            setProgramUniform1i(uniformIntTracker_44, frameCounter);
            setProgramUniform1f(shaderUniform1f_2, frameTime);
            setProgramUniform1f(shaderUniform1f_3, frameTimeCounter);
            setProgramUniform1f(shaderUniform1f_4, sunAngle);
            setProgramUniform1f(shaderUniform1f_5, shadowAngle);
            setProgramUniform1f(shaderUniform1f_6, rainStrength);
            setProgramUniform1f(shaderUniform1f_7, (float)renderWidth / renderHeight);
            setProgramUniform1f(shaderUniform1f_8, renderWidth);
            setProgramUniform1f(shaderUniform1f_9, renderHeight);
            setProgramUniform1f(shaderUniform1f_10, 0.05F);
            setProgramUniform1f(shaderUniform1f_11, mc.gameSettings.renderDistanceChunks * 16);
            setProgramUniform3f(shaderUniformVec3_3, amountArray[0], amountArray[1], amountArray[2]);
            setProgramUniform3f(shaderUniformVec3_4, amountArray_2[0], amountArray_2[1], amountArray_2[2]);
            setProgramUniform3f(shaderUniformVec3_5, amountArray_3[0], amountArray_3[1], amountArray_3[2]);
            setProgramUniform3f(shaderUniformVec3_6, amountArray_4[0], amountArray_4[1], amountArray_4[2]);
            setProgramUniform3f(shaderUniformVec3_7, (float)previousCameraPositionX, (float)previousCameraPositionY, (float)previousCameraPositionZ);
            setProgramUniform3f(shaderUniformVec3_8, (float)cameraPositionX, (float)cameraPositionY, (float)cameraPositionZ);
            setProgramUniformMatrix4ARB(shaderUniformMatrix4, false, floatBuffer_3);
            setProgramUniformMatrix4ARB(shaderUniformMatrix4_2, false, floatBuffer_4);
            setProgramUniformMatrix4ARB(shaderUniformMatrix4_3, false, floatBuffer_9);
            setProgramUniformMatrix4ARB(shaderUniformMatrix4_4, false, floatBuffer);
            setProgramUniformMatrix4ARB(shaderUniformMatrix4_5, false, floatBuffer_2);
            setProgramUniformMatrix4ARB(shaderUniformMatrix4_6, false, floatBuffer_10);
            if (usedShadowDepthBuffers > 0) {
               setProgramUniformMatrix4ARB(shaderUniformMatrix4_7, false, floatBuffer_5);
               setProgramUniformMatrix4ARB(shaderUniformMatrix4_8, false, floatBuffer_6);
               setProgramUniformMatrix4ARB(shaderUniformMatrix4_9, false, floatBuffer_7);
               setProgramUniformMatrix4ARB(shaderUniformMatrix4_10, false, floatBuffer_8);
            }

            setProgramUniform1f(shaderUniform1f_12, wetness);
            setProgramUniform1f(shaderUniform1f_13, eyePosY);
            setProgramUniform2i(shaderUniform2i, eyeBrightness & 65535, eyeBrightness >> 16);
            setProgramUniform2i(shaderUniform2i_2, Math.round(eyeBrightnessFadeX), Math.round(eyeBrightnessFadeY));
            setProgramUniform2i(shaderUniform2i_3, valueArray_4[0], valueArray_4[1]);
            setProgramUniform1i(uniformIntTracker_45, terrainIconSize);
            setProgramUniform1i(uniformIntTracker_46, isEyeInWater);
            setProgramUniform1f(shaderUniform1f_14, nightVision);
            setProgramUniform1f(shaderUniform1f_15, blindness);
            setProgramUniform1f(shaderUniform1f_16, mc.gameSettings.gammaSetting);
            setProgramUniform1i(uniformIntTracker_47, mc.gameSettings.hideGUI ? 1 : 0);
            setProgramUniform1f(shaderUniform1f_17, centerDepthSmooth);
            setProgramUniform2i(shaderUniform2i_4, atlasSizeX, atlasSizeY);
            if (shaderExpressionSet != null) {
               shaderExpressionSet.updateUniforms();
            }

            checkGLError("end useProgram");
         }
      }
   }

   public static void updateAlphaBlend(ShaderProgram var0, ShaderProgram var1) {
      if (var0.getAlphaTestState() != null) {
         GlStateManager.popAlphaTestState();
      }

      if (var0.getBlendState() != null) {
         GlStateManager.popBlendState();
      }

      AlphaTestState var2 = var1.getAlphaTestState();
      if (var2 != null) {
         GlStateManager.pushAlphaTestState(var2);
      }

      BlendState var3 = var1.getBlendState();
      if (var3 != null) {
         GlStateManager.pushBlendState(var3);
      }
   }

   public static void setProgramUniform1i(UniformIntTracker var0, int var1) {
      var0.setValue(var1);
   }

   public static void setProgramUniform2i(ShaderUniform2i var0, int var1, int var2) {
      var0.setValue(var1, var2);
   }

   public static void setProgramUniform1f(ShaderUniform1f var0, float var1) {
      var0.setAmount(var1);
   }

   public static void setProgramUniform3f(ShaderUniformVec3 var0, float var1, float var2, float var3) {
      var0.setValue(var1, var2, var3);
   }

   public static void setProgramUniformMatrix4ARB(ShaderUniformMatrix4 var0, boolean var1, FloatBuffer var2) {
      var0.setValue(var1, var2);
   }

   public static int getBufferIndexFromString(String var0) {
      return var0.equals("colortex0") || var0.equals("gcolor")
         ? 0
         : (
            var0.equals("colortex1") || var0.equals("gdepth")
               ? 1
               : (
                  var0.equals("colortex2") || var0.equals("gnormal")
                     ? 2
                     : (
                        var0.equals("colortex3") || var0.equals("composite")
                           ? 3
                           : (
                              var0.equals("colortex4") || var0.equals("gaux1")
                                 ? 4
                                 : (
                                    var0.equals("colortex5") || var0.equals("gaux2")
                                       ? 5
                                       : (
                                          !var0.equals("colortex6") && !var0.equals("gaux3")
                                             ? (!var0.equals("colortex7") && !var0.equals("gaux4") ? -1 : 7)
                                             : 6
                                       )
                                 )
                           )
                     )
               )
         );
   }

   public static int getTextureFormatFromString(String var0) {
      var0 = var0.trim();

      for (int var2 = 0; var2 < textArray_4.length; var2++) {
         String var3 = textArray_4[var2];
         if (var0.equals(var3)) {
            return valueArray_6[var2];
         }
      }

      return 0;
   }

   public static void setupNoiseTexture() {
      if (textureUnit == null && noiseTexturePath != null) {
         textureUnit = computeTextureUnit(15, noiseTexturePath);
      }

      if (textureUnit == null) {
         textureUnit = new NoiseTexture(noiseTextureResolution, noiseTextureResolution);
      }
   }

   public static void loadEntityDataMap() {
      mapBlockToEntityData = new IdentityHashMap(300);
      if (mapBlockToEntityData.isEmpty()) {
         for (ResourceLocation var2 : client.util.DecompilerRuntime.<ResourceLocation>asIterable(Block.blockRegistry.getKeys())) {
            Block var3 = (Block)Block.blockRegistry.getObject(var2);
            int var4 = Block.blockRegistry.getIDForObject(var3);
            mapBlockToEntityData.put(var3, var4);
         }
      }

      BufferedReader var11 = null;

      try {
         var11 = new BufferedReader(new InputStreamReader(shaderPackSource.computeInputStream("/mc_Entity_x.txt")));
      } catch (Exception var9) {
      }

      if (var11 != null) {
         String var12;
         try {
            while ((var12 = var11.readLine()) != null) {
               Matcher var13 = PATTERN.matcher(var12);
               if (var13.matches()) {
                  String var14 = var13.group(1);
                  String var5 = var13.group(2);
                  int var6 = Integer.parseInt(var5);
                  Block var7 = Block.getBlockFromName(var14);
                  if (var7 != null) {
                     mapBlockToEntityData.put(var7, var6);
                  } else {
                     ShadersLogger.warn("Unknown block name %s", new Object[]{var14});
                  }
               } else {
                  ShadersLogger.warn("unmatched %s\n", new Object[]{var12});
               }
            }
         } catch (Exception var10) {
            ShadersLogger.warn("Error parsing mc_Entity_x.txt");
         }
      }

      if (var11 != null) {
         try {
            var11.close();
         } catch (Exception var8) {
         }
      }
   }

   public static IntBuffer getIntBufferForIntBuffer(IntBuffer var0) {
      int var2 = var0.limit();

      for (int var3 = var0.position(); var3 < var2; var3++) {
         var0.put(var3, 0);
      }

      return var0;
   }

   public static void uninit() {
      if (isShaderPackInitialized) {
         checkGLError("Shaders.uninit pre");

         for (int var1 = 0; var1 < shaderProgramArray_3.length; var1++) {
            ShaderProgram var2 = shaderProgramArray_3[var1];
            if (var2.getObjectId() != 0) {
               ARBShaderObjects.glDeleteObjectARB(var2.getObjectId());
               checkGLError("del programRef");
            }

            var2.setObjectId(0);
            var2.setProgramId(0);
            var2.setText_2((String)null);
            var2.setIntBuffer((IntBuffer)null);
            var2.setMipmapEnabled(0);
         }

         hasDeferredPrograms = false;
         if (drawFramebuffer != 0) {
            EXTFramebufferObject.glDeleteFramebuffersEXT(drawFramebuffer);
            drawFramebuffer = 0;
            checkGLError("del dfb");
         }

         if (shadowFramebuffer != 0) {
            EXTFramebufferObject.glDeleteFramebuffersEXT(shadowFramebuffer);
            shadowFramebuffer = 0;
            checkGLError("del sfb");
         }

         if (intBuffer_3 != null) {
            GlStateManager.deleteTextures(intBuffer_3);
            getIntBufferForIntBuffer(intBuffer_3);
            checkGLError("del dfbDepthTextures");
         }

         if (intBuffer_2 != null) {
            GlStateManager.deleteTextures(intBuffer_2);
            getIntBufferForIntBuffer(intBuffer_2);
            checkGLError("del dfbTextures");
         }

         if (intBuffer_5 != null) {
            GlStateManager.deleteTextures(intBuffer_5);
            getIntBufferForIntBuffer(intBuffer_5);
            checkGLError("del shadow depth");
         }

         if (intBuffer_4 != null) {
            GlStateManager.deleteTextures(intBuffer_4);
            getIntBufferForIntBuffer(intBuffer_4);
            checkGLError("del shadow color");
         }

         if (intBuffer_6 != null) {
            getIntBufferForIntBuffer(intBuffer_6);
         }

         if (textureUnit != null) {
            textureUnit.deleteTexture();
            textureUnit = null;
         }

         ShadersLogger.info("Uninit");
         shadowPassInterval = 0;
         shouldSkipDefaultShadow = false;
         isShaderPackInitialized = false;
         checkGLError("Shaders.uninit");
      }
   }

   public static void scheduleResize() {
      renderDisplayHeight = 0;
   }

   public static void scheduleResizeShadow() {
      needResizeShadow = true;
   }

   public static void resize() {
      renderDisplayWidth = mc.displayWidth;
      renderDisplayHeight = mc.displayHeight;
      renderWidth = Math.round(renderDisplayWidth * configRenderResMul);
      renderHeight = Math.round(renderDisplayHeight * configRenderResMul);
      setupFrameBuffer();
   }

   public static void resizeShadow() {
      needResizeShadow = false;
      shadowMapWidth = Math.round(shadowMapSpecifiedWidth * configShadowResMul);
      shadowMapHeight = Math.round(shadowMapSpecifiedHeight * configShadowResMul);
      setupShadowFrameBuffer();
   }

   public static void setupFrameBuffer() {
      if (drawFramebuffer != 0) {
         EXTFramebufferObject.glDeleteFramebuffersEXT(drawFramebuffer);
         GlStateManager.deleteTextures(intBuffer_3);
         GlStateManager.deleteTextures(intBuffer_2);
      }

      drawFramebuffer = EXTFramebufferObject.glGenFramebuffersEXT();
      GL11.glGenTextures(intBuffer_3.clear().limit(usedDepthBuffers));
      GL11.glGenTextures(intBuffer_2.clear().limit(16));
      intBuffer_3.position(0);
      intBuffer_2.position(0);
      EXTFramebufferObject.glBindFramebufferEXT(36160, drawFramebuffer);
      GL20.glDrawBuffers(0);
      GL11.glReadBuffer(0);

      for (int var1 = 0; var1 < usedDepthBuffers; var1++) {
         GlStateManager.bindTexture(intBuffer_3.get(var1));
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 10241, 9728);
         GL11.glTexParameteri(3553, 10240, 9728);
         GL11.glTexParameteri(3553, 34891, 6409);
         GL11.glTexImage2D(3553, 0, 6402, renderWidth, renderHeight, 0, 6402, 5126, (FloatBuffer)null);
      }

      EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, intBuffer_3.get(0), 0);
      GL20.glDrawBuffers(intBuffer_6);
      GL11.glReadBuffer(0);
      checkGLError("FT d");

      for (int var3 = 0; var3 < usedColorBuffers; var3++) {
         GlStateManager.bindTexture(toggleIntBuffer.getCurrentValue(var3));
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexImage2D(3553, 0, valueArray[var3], renderWidth, renderHeight, 0, getPixelFormat(valueArray[var3]), 33639, (ByteBuffer)null);
         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var3, 3553, toggleIntBuffer.getCurrentValue(var3), 0);
         checkGLError("FT c");
      }

      for (int var4 = 0; var4 < usedColorBuffers; var4++) {
         GlStateManager.bindTexture(toggleIntBuffer.getAlternateValue(var4));
         GL11.glTexParameteri(3553, 10242, 33071);
         GL11.glTexParameteri(3553, 10243, 33071);
         GL11.glTexParameteri(3553, 10241, 9729);
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexImage2D(3553, 0, valueArray[var4], renderWidth, renderHeight, 0, getPixelFormat(valueArray[var4]), 33639, (ByteBuffer)null);
         checkGLError("FT ca");
      }

      int var5 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
      if (var5 == 36058) {
         printChatAndLogError("[Shaders] Error: Failed framebuffer incomplete formats");

         for (int var2 = 0; var2 < usedColorBuffers; var2++) {
            GlStateManager.bindTexture(toggleIntBuffer.getCurrentValue(var2));
            GL11.glTexImage2D(3553, 0, 6408, renderWidth, renderHeight, 0, 32993, 33639, (ByteBuffer)null);
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var2, 3553, toggleIntBuffer.getCurrentValue(var2), 0);
            checkGLError("FT c");
         }

         var5 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
         if (var5 == 36053) {
            ShadersLogger.info("complete");
         }
      }

      GlStateManager.bindTexture(0);
      if (var5 != 36053) {
         printChatAndLogError("[Shaders] Error: Failed creating framebuffer! (Status " + var5 + ")");
      } else {
         ShadersLogger.info("Framebuffer created.");
      }
   }

   public static int getPixelFormat(int var0) {
      switch (var0) {
         case 33333:
         case 33334:
         case 33339:
         case 33340:
         case 36208:
         case 36209:
         case 36226:
         case 36227:
            return 36251;
         default:
            return 32993;
      }
   }

   public static void setupShadowFrameBuffer() {
      if (usedShadowDepthBuffers != 0) {
         if (shadowFramebuffer != 0) {
            EXTFramebufferObject.glDeleteFramebuffersEXT(shadowFramebuffer);
            GlStateManager.deleteTextures(intBuffer_5);
            GlStateManager.deleteTextures(intBuffer_4);
         }

         shadowFramebuffer = EXTFramebufferObject.glGenFramebuffersEXT();
         EXTFramebufferObject.glBindFramebufferEXT(36160, shadowFramebuffer);
         GL11.glDrawBuffer(0);
         GL11.glReadBuffer(0);
         GL11.glGenTextures(intBuffer_5.clear().limit(usedShadowDepthBuffers));
         GL11.glGenTextures(intBuffer_4.clear().limit(usedShadowColorBuffers));
         intBuffer_5.position(0);
         intBuffer_4.position(0);

         for (int var1 = 0; var1 < usedShadowDepthBuffers; var1++) {
            GlStateManager.bindTexture(intBuffer_5.get(var1));
            GL11.glTexParameterf(3553, 10242, 33071.0F);
            GL11.glTexParameterf(3553, 10243, 33071.0F);
            int var2 = flagArray_4[var1] ? 9728 : 9729;
            GL11.glTexParameteri(3553, 10241, var2);
            GL11.glTexParameteri(3553, 10240, var2);
            if (flagArray_2[var1]) {
               GL11.glTexParameteri(3553, 34892, 34894);
            }

            GL11.glTexImage2D(3553, 0, 6402, shadowMapWidth, shadowMapHeight, 0, 6402, 5126, (FloatBuffer)null);
         }

         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, intBuffer_5.get(0), 0);
         checkGLError("FT sd");

         for (int var3 = 0; var3 < usedShadowColorBuffers; var3++) {
            GlStateManager.bindTexture(intBuffer_4.get(var3));
            GL11.glTexParameterf(3553, 10242, 33071.0F);
            GL11.glTexParameterf(3553, 10243, 33071.0F);
            int var5 = flagArray_6[var3] ? 9728 : 9729;
            GL11.glTexParameteri(3553, 10241, var5);
            GL11.glTexParameteri(3553, 10240, var5);
            GL11.glTexImage2D(3553, 0, 6408, shadowMapWidth, shadowMapHeight, 0, 32993, 33639, (ByteBuffer)null);
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var3, 3553, intBuffer_4.get(var3), 0);
            checkGLError("FT sc");
         }

         GlStateManager.bindTexture(0);
         if (usedShadowColorBuffers > 0) {
            GL20.glDrawBuffers(intBuffer_7);
         }

         int var4 = EXTFramebufferObject.glCheckFramebufferStatusEXT(36160);
         if (var4 != 36053) {
            printChatAndLogError("[Shaders] Error: Failed creating shadow framebuffer! (Status " + var4 + ")");
         } else {
            ShadersLogger.info("Shadow framebuffer created.");
         }
      }
   }

   public static void beginRender(Minecraft var0, float var1, long var2) {
      checkGLError("pre beginRender");
      processWorld(mc.theWorld);
      mc = var0;
      mc.mcProfiler.startSection("init");
      entityRenderer = mc.entityRenderer;
      if (!isShaderPackInitialized) {
         try {
            init();
         } catch (IllegalStateException var12) {
            if (Config.nullToEmpty(var12.getMessage()).equals("Function is not supported")) {
               printChatAndLogError("[Shaders] Error: " + var12.getMessage());
               var12.printStackTrace();
               setShaderPack("OFF");
               return;
            }
         }
      }

      if (mc.displayWidth != renderDisplayWidth || mc.displayHeight != renderDisplayHeight) {
         resize();
      }

      if (needResizeShadow) {
         resizeShadow();
      }

      worldTime = mc.theWorld.z();
      diffWorldTime = (worldTime - lastWorldTime) % 24000L;
      if (diffWorldTime < 0L) {
         diffWorldTime += 24000L;
      }

      lastWorldTime = worldTime;
      moonPhase = mc.theWorld.getMoonPhase();
      frameCounter++;
      if (frameCounter >= 720720) {
         frameCounter = 0;
      }

      systemTime = System.currentTimeMillis();
      if (lastSystemTime == 0L) {
         lastSystemTime = systemTime;
      }

      diffSystemTime = systemTime - lastSystemTime;
      lastSystemTime = systemTime;
      frameTime = (float)diffSystemTime / 1000.0F;
      frameTimeCounter = frameTimeCounter + frameTime;
      frameTimeCounter %= 3600.0F;
      rainStrength = var0.theWorld.getRainStrength(var1);
      float var5 = (float)diffSystemTime * 0.01F;
      float var6 = (float)Math.exp(Math.log(0.5) * var5 / (wetness < rainStrength ? drynessHalfLife : wetnessHalfLife));
      wetness = wetness * var6 + rainStrength * (1.0F - var6);
      Entity var7 = mc.getRenderViewEntity();
      if (var7 != null) {
         isSleeping = var7 instanceof EntityLivingBase && ((EntityLivingBase)var7).isPlayerSleeping();
         eyePosY = (float)var7.posY * var1 + (float)var7.lastTickPosY * (1.0F - var1);
         eyeBrightness = var7.getBrightnessForRender(var1);
         var6 = (float)diffSystemTime * 0.01F;
         float var8 = (float)Math.exp(Math.log(0.5) * var6 / eyeBrightnessHalfLife);
         eyeBrightnessFadeX = eyeBrightnessFadeX * var8 + (eyeBrightness & 65535) * (1.0F - var8);
         eyeBrightnessFadeY = eyeBrightnessFadeY * var8 + (eyeBrightness >> 16) * (1.0F - var8);
         Block var9 = ActiveRenderInfo.getBlockAtEntityViewpoint(mc.theWorld, var7, var1);
         Material var10 = var9.getMaterial();
         if (var10 == Material.water) {
            isEyeInWater = 1;
         } else if (var10 == Material.lava) {
            isEyeInWater = 2;
         } else {
            isEyeInWater = 0;
         }

         if (mc.thePlayer != null) {
            nightVision = 0.0F;
            if (mc.thePlayer.isPotionActive(Potion.nightVision)) {
               nightVision = Config.getMinecraft().entityRenderer.getNightVisionBrightness(mc.thePlayer, var1);
            }

            blindness = 0.0F;
            if (mc.thePlayer.isPotionActive(Potion.blindness)) {
               int var11 = mc.thePlayer.getActivePotionEffect(Potion.blindness).getDuration();
               blindness = Config.clamp(var11 / 20.0F, 0.0F, 1.0F);
            }
         }

         Vec3 var15 = mc.theWorld.getSkyColorBody(var7, var1);
         var15 = CustomColors.computeVec3_2(var15, world, var7, var1);
         skyColorR = (float)var15.xCoord;
         skyColorG = (float)var15.yCoord;
         skyColorB = (float)var15.zCoord;
      }

      isRenderingWorld = true;
      isCompositeRendered = false;
      isShadowPass = false;
      isHandRenderedMain = false;
      isHandRenderedOff = false;
      skipRenderHandMain = false;
      skipRenderHandOff = false;
      bindGbuffersTextures();
      previousCameraPositionX = cameraPositionX;
      previousCameraPositionY = cameraPositionY;
      previousCameraPositionZ = cameraPositionZ;
      floatBuffer_9.position(0);
      floatBuffer.position(0);
      floatBuffer_9.put(floatBuffer);
      floatBuffer_9.position(0);
      floatBuffer.position(0);
      floatBuffer_10.position(0);
      floatBuffer_3.position(0);
      floatBuffer_10.put(floatBuffer_3);
      floatBuffer_10.position(0);
      floatBuffer_3.position(0);
      checkGLError("beginRender");
      ShadersRender.renderShadowPass(entityRenderer, 0, var1, var2);
      mc.mcProfiler.endSection();
      EXTFramebufferObject.glBindFramebufferEXT(36160, drawFramebuffer);

      for (int var14 = 0; var14 < usedColorBuffers; var14++) {
         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var14, 3553, toggleIntBuffer.getCurrentValue(var14), 0);
      }

      checkGLError("end beginRender");
   }

   public static void bindGbuffersTextures() {
      if (usedShadowDepthBuffers >= 1) {
         GlStateManager.setActiveTexture(33988);
         GlStateManager.bindTexture(intBuffer_5.get(0));
         if (usedShadowDepthBuffers >= 2) {
            GlStateManager.setActiveTexture(33989);
            GlStateManager.bindTexture(intBuffer_5.get(1));
         }
      }

      GlStateManager.setActiveTexture(33984);

      for (int var1 = 0; var1 < usedColorBuffers; var1++) {
         GlStateManager.bindTexture(toggleIntBuffer.getCurrentValue(var1));
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10241, 9729);
         GlStateManager.bindTexture(toggleIntBuffer.getAlternateValue(var1));
         GL11.glTexParameteri(3553, 10240, 9729);
         GL11.glTexParameteri(3553, 10241, 9729);
      }

      GlStateManager.bindTexture(0);

      for (int var2 = 0; var2 < 4 && 4 + var2 < usedColorBuffers; var2++) {
         GlStateManager.setActiveTexture(33991 + var2);
         GlStateManager.bindTexture(toggleIntBuffer.getCurrentValue(4 + var2));
      }

      GlStateManager.setActiveTexture(33990);
      GlStateManager.bindTexture(intBuffer_3.get(0));
      if (usedDepthBuffers >= 2) {
         GlStateManager.setActiveTexture(33995);
         GlStateManager.bindTexture(intBuffer_3.get(1));
         if (usedDepthBuffers >= 3) {
            GlStateManager.setActiveTexture(33996);
            GlStateManager.bindTexture(intBuffer_3.get(2));
         }
      }

      for (int var3 = 0; var3 < usedShadowColorBuffers; var3++) {
         GlStateManager.setActiveTexture(33997 + var3);
         GlStateManager.bindTexture(intBuffer_4.get(var3));
      }

      if (noiseTextureEnabled) {
         GlStateManager.setActiveTexture(33984 + textureUnit.getTextureUnit());
         GlStateManager.bindTexture(textureUnit.getTextureId());
      }

      bindCustomTextures(textureUnitArray);
      GlStateManager.setActiveTexture(33984);
   }

   public static void processWorld(World var0) {
      if (world != var0) {
         World var1 = world;
         world = var0;
         processEntity_2(mc.getRenderViewEntity());
         int var2 = getIntForWorld(var1);
         int var3 = getIntForWorld(var0);
         if (var3 != var2) {
            boolean var4 = shaderPackDimensions.contains(var2);
            boolean var5 = shaderPackDimensions.contains(var3);
            if (var4 || var5) {
               uninit();
            }
         }

         SmoothedValueCache.clearCache();
      }
   }

   public static int getIntForWorld(World var0) {
      return var0 == null ? Integer.MIN_VALUE : var0.provider.getDimensionId();
   }

   public static void beginRenderPass(int var0, float var1, long var2) {
      if (!isShadowPass) {
         EXTFramebufferObject.glBindFramebufferEXT(36160, drawFramebuffer);
         GL11.glViewport(0, 0, renderWidth, renderHeight);
         intBuffer = null;
         TextureUtils.processMultiTexID(iTextureObject.getMultiTexID());
         processShaderProgram_2(shaderProgram_6);
         checkGLError("end beginRenderPass");
      }
   }

   public static void setViewport(int var0, int var1, int var2, int var3) {
      GlStateManager.colorMask(true, true, true, true);
      if (isShadowPass) {
         GL11.glViewport(0, 0, shadowMapWidth, shadowMapHeight);
      } else {
         GL11.glViewport(0, 0, renderWidth, renderHeight);
         EXTFramebufferObject.glBindFramebufferEXT(36160, drawFramebuffer);
         isRenderingDfb = true;
         GlStateManager.enableCull();
         GlStateManager.enableDepth();
         processIntBuffer(intBuffer_8);
         processShaderProgram_2(shaderProgram_6);
         checkGLError("beginRenderPass");
      }
   }

   public static void setFogMode(int var0) {
      fogMode = var0;
      if (fogEnabled) {
         setProgramUniform1i(uniformIntTracker_40, var0);
      }
   }

   public static void setFogColor(float var0, float var1, float var2) {
      fogColorR = var0;
      fogColorG = var1;
      fogColorB = var2;
      setProgramUniform3f(shaderUniformVec3, fogColorR, fogColorG, fogColorB);
   }

   public static void setClearColor(float var0, float var1, float var2, float var3) {
      GlStateManager.clearColor(var0, var1, var2, var3);
      clearColorR = var0;
      clearColorG = var1;
      clearColorB = var2;
   }

   public static void clearRenderBuffer() {
      if (isShadowPass) {
         checkGLError("shadow clear pre");
         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, intBuffer_5.get(0), 0);
         GL11.glClearColor(1.0F, 1.0F, 1.0F, 1.0F);
         GL20.glDrawBuffers(shaderProgram_2.getIntBuffer());
         checkFramebufferStatus("shadow clear");
         GL11.glClear(16640);
         checkGLError("shadow clear");
      } else {
         checkGLError("clear pre");
         if (flagArray[0]) {
            Vector4f var1 = vector4fArray[0];
            if (var1 != null) {
               GL11.glClearColor(var1.getX(), var1.getY(), var1.getZ(), var1.getW());
            }

            if (toggleIntBuffer.matches(0)) {
               EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064, 3553, toggleIntBuffer.getAlternateValue(0), 0);
               GL20.glDrawBuffers(36064);
               GL11.glClear(16384);
               EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064, 3553, toggleIntBuffer.getCurrentValue(0), 0);
            }

            GL20.glDrawBuffers(36064);
            GL11.glClear(16384);
         }

         if (flagArray[1]) {
            GL11.glClearColor(1.0F, 1.0F, 1.0F, 1.0F);
            Vector4f var3 = vector4fArray[1];
            if (var3 != null) {
               GL11.glClearColor(var3.getX(), var3.getY(), var3.getZ(), var3.getW());
            }

            if (toggleIntBuffer.matches(1)) {
               EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36065, 3553, toggleIntBuffer.getAlternateValue(1), 0);
               GL20.glDrawBuffers(36065);
               GL11.glClear(16384);
               EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36065, 3553, toggleIntBuffer.getCurrentValue(1), 0);
            }

            GL20.glDrawBuffers(36065);
            GL11.glClear(16384);
         }

         for (int var4 = 2; var4 < usedColorBuffers; var4++) {
            if (flagArray[var4]) {
               GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
               Vector4f var2 = vector4fArray[var4];
               if (var2 != null) {
                  GL11.glClearColor(var2.getX(), var2.getY(), var2.getZ(), var2.getW());
               }

               if (toggleIntBuffer.matches(var4)) {
                  EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var4, 3553, toggleIntBuffer.getAlternateValue(var4), 0);
                  GL20.glDrawBuffers(36064 + var4);
                  GL11.glClear(16384);
                  EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var4, 3553, toggleIntBuffer.getCurrentValue(var4), 0);
               }

               GL20.glDrawBuffers(36064 + var4);
               GL11.glClear(16384);
            }
         }

         processIntBuffer(intBuffer_6);
         checkFramebufferStatus("clear");
         checkGLError("clear");
      }
   }

   public static void setCamera(float var0) {
      Entity var1 = mc.getRenderViewEntity();
      double var2 = var1.lastTickPosX + (var1.posX - var1.lastTickPosX) * var0;
      double var4 = var1.lastTickPosY + (var1.posY - var1.lastTickPosY) * var0;
      double var6 = var1.lastTickPosZ + (var1.posZ - var1.lastTickPosZ) * var0;
      processEntity(var1);
      cameraPositionX = var2 - cameraOffsetX;
      cameraPositionY = var4;
      cameraPositionZ = var6 - cameraOffsetZ;
      GL11.glGetFloat(2983, floatBuffer.position(0));
      MatrixUtils.invertMat4Buffer(floatBuffer_2.position(0), floatBuffer.position(0), amountArray_11, amountArray_10);
      floatBuffer.position(0);
      floatBuffer_2.position(0);
      GL11.glGetFloat(2982, floatBuffer_3.position(0));
      MatrixUtils.invertMat4Buffer(floatBuffer_4.position(0), floatBuffer_3.position(0), amountArray_13, amountArray_12);
      floatBuffer_3.position(0);
      floatBuffer_4.position(0);
      checkGLError("setCamera");
   }

   public static void processEntity(Entity var0) {
      double var1 = Math.abs(cameraPositionX - previousCameraPositionX);
      double var3 = Math.abs(cameraPositionZ - previousCameraPositionZ);
      double var5 = Math.abs(cameraPositionX);
      double var7 = Math.abs(cameraPositionZ);
      if (var1 > 1000.0 || var3 > 1000.0 || var5 > 1000000.0 || var7 > 1000000.0) {
         processEntity_2(var0);
      }
   }

   public static void processEntity_2(Entity var0) {
      if (var0 == null) {
         cameraOffsetX = 0;
         cameraOffsetZ = 0;
      } else {
         cameraOffsetX = (int)var0.posX / 1000 * 1000;
         cameraOffsetZ = (int)var0.posZ / 1000 * 1000;
      }
   }

   public static void setCameraShadow(float var0) {
      Entity var2 = mc.getRenderViewEntity();
      double var3 = var2.lastTickPosX + (var2.posX - var2.lastTickPosX) * var0;
      double var5 = var2.lastTickPosY + (var2.posY - var2.lastTickPosY) * var0;
      double var7 = var2.lastTickPosZ + (var2.posZ - var2.lastTickPosZ) * var0;
      processEntity(var2);
      cameraPositionX = var3 - cameraOffsetX;
      cameraPositionY = var5;
      cameraPositionZ = var7 - cameraOffsetZ;
      GL11.glGetFloat(2983, floatBuffer.position(0));
      MatrixUtils.invertMat4Buffer(floatBuffer_2.position(0), floatBuffer.position(0), amountArray_11, amountArray_10);
      floatBuffer.position(0);
      floatBuffer_2.position(0);
      GL11.glGetFloat(2982, floatBuffer_3.position(0));
      MatrixUtils.invertMat4Buffer(floatBuffer_4.position(0), floatBuffer_3.position(0), amountArray_13, amountArray_12);
      floatBuffer_3.position(0);
      floatBuffer_4.position(0);
      GL11.glViewport(0, 0, shadowMapWidth, shadowMapHeight);
      GL11.glMatrixMode(5889);
      GL11.glLoadIdentity();
      if (shadowMapIsOrtho) {
         GL11.glOrtho(-shadowMapHalfPlane, shadowMapHalfPlane, -shadowMapHalfPlane, shadowMapHalfPlane, 0.05F, 256.0);
      } else {
         GLU.gluPerspective(shadowMapFOV, (float)shadowMapWidth / shadowMapHeight, 0.05F, 256.0F);
      }

      GL11.glMatrixMode(5888);
      GL11.glLoadIdentity();
      GL11.glTranslatef(0.0F, 0.0F, -100.0F);
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      celestialAngle = mc.theWorld.getCelestialAngle(var0);
      sunAngle = celestialAngle < 0.75F ? celestialAngle + 0.25F : celestialAngle - 0.75F;
      float var9 = celestialAngle * -360.0F;
      float var10 = shadowAngleInterval > 0.0F ? var9 % shadowAngleInterval - shadowAngleInterval * 0.5F : 0.0F;
      if (sunAngle <= 0.5) {
         GL11.glRotatef(var9 - var10, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(sunPathRotation, 1.0F, 0.0F, 0.0F);
         shadowAngle = sunAngle;
      } else {
         GL11.glRotatef(var9 + 180.0F - var10, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(sunPathRotation, 1.0F, 0.0F, 0.0F);
         shadowAngle = sunAngle - 0.5F;
      }

      if (shadowMapIsOrtho) {
         float var11 = shadowIntervalSize;
         float var12 = var11 / 2.0F;
         GL11.glTranslatef((float)var3 % var11 - var12, (float)var5 % var11 - var12, (float)var7 % var11 - var12);
      }

      float var18 = sunAngle * (float) (Math.PI * 2);
      float var19 = (float)Math.cos(var18);
      float var13 = (float)Math.sin(var18);
      float var14 = sunPathRotation * (float) (Math.PI * 2);
      float var15 = var19;
      float var16 = var13 * (float)Math.cos(var14);
      float var17 = var13 * (float)Math.sin(var14);
      if (sunAngle > 0.5) {
         var15 = -var19;
         var16 = -var16;
         var17 = -var17;
      }

      amountArray_5[0] = var15;
      amountArray_5[1] = var16;
      amountArray_5[2] = var17;
      amountArray_5[3] = 0.0F;
      GL11.glGetFloat(2983, floatBuffer_5.position(0));
      MatrixUtils.invertMat4Buffer(floatBuffer_6.position(0), floatBuffer_5.position(0), amountArray_15, amountArray_14);
      floatBuffer_5.position(0);
      floatBuffer_6.position(0);
      GL11.glGetFloat(2982, floatBuffer_7.position(0));
      MatrixUtils.invertMat4Buffer(floatBuffer_8.position(0), floatBuffer_7.position(0), amountArray_17, amountArray_16);
      floatBuffer_7.position(0);
      floatBuffer_8.position(0);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4_4, false, floatBuffer);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4_5, false, floatBuffer_2);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4_3, false, floatBuffer_9);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4, false, floatBuffer_3);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4_2, false, floatBuffer_4);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4_6, false, floatBuffer_10);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4_7, false, floatBuffer_5);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4_8, false, floatBuffer_6);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4_9, false, floatBuffer_7);
      setProgramUniformMatrix4ARB(shaderUniformMatrix4_10, false, floatBuffer_8);
      mc.gameSettings.thirdPersonView = 1;
      checkGLError("setCamera");
   }

   public static void preCelestialRotate() {
      GL11.glRotatef(sunPathRotation, 0.0F, 0.0F, 1.0F);
      checkGLError("preCelestialRotate");
   }

   public static void postCelestialRotate() {
      FloatBuffer var0 = floatBuffer_11;
      var0.clear();
      GL11.glGetFloat(2982, var0);
      var0.get(amountArray_9, 0, 16);
      MatrixUtils.transformVec4(amountArray, amountArray_9, amountArray_7);
      MatrixUtils.transformVec4(amountArray_2, amountArray_9, amountArray_8);
      System.arraycopy(shadowAngle == sunAngle ? amountArray : amountArray_2, 0, amountArray_3, 0, 3);
      setProgramUniform3f(shaderUniformVec3_3, amountArray[0], amountArray[1], amountArray[2]);
      setProgramUniform3f(shaderUniformVec3_4, amountArray_2[0], amountArray_2[1], amountArray_2[2]);
      setProgramUniform3f(shaderUniformVec3_5, amountArray_3[0], amountArray_3[1], amountArray_3[2]);
      if (shaderExpressionSet != null) {
         shaderExpressionSet.updateUniforms();
      }

      checkGLError("postCelestialRotate");
   }

   public static void setUpPosition() {
      FloatBuffer var0 = floatBuffer_11;
      var0.clear();
      GL11.glGetFloat(2982, var0);
      var0.get(amountArray_9, 0, 16);
      MatrixUtils.transformVec4(amountArray_4, amountArray_9, amountArray_6);
      setProgramUniform3f(shaderUniformVec3_6, amountArray_4[0], amountArray_4[1], amountArray_4[2]);
      if (shaderExpressionSet != null) {
         shaderExpressionSet.updateUniforms();
      }
   }

   public static void genCompositeMipmap() {
      if (hasGlGenMipmap) {
         for (int var1 = 0; var1 < usedColorBuffers; var1++) {
            if ((activeCompositeMipmapSetting & 1 << var1) != 0) {
               GlStateManager.setActiveTexture(33984 + valueArray_5[var1]);
               GL11.glTexParameteri(3553, 10241, 9987);
               GL30.glGenerateMipmap(3553);
            }
         }

         GlStateManager.setActiveTexture(33984);
      }
   }

   public static void drawComposite() {
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      drawCompositeQuad();
      int var1 = shaderProgram_32.getCountInstances();
      if (var1 > 1) {
         for (int var2 = 1; var2 < var1; var2++) {
            uniformIntTracker_48.setValue(var2);
            drawCompositeQuad();
         }

         uniformIntTracker_48.setValue(0);
      }
   }

   public static void drawCompositeQuad() {
      if (!canRenderQuads()) {
         GL11.glBegin(5);
         GL11.glTexCoord2f(0.0F, 0.0F);
         GL11.glVertex3f(0.0F, 0.0F, 0.0F);
         GL11.glTexCoord2f(1.0F, 0.0F);
         GL11.glVertex3f(1.0F, 0.0F, 0.0F);
         GL11.glTexCoord2f(0.0F, 1.0F);
         GL11.glVertex3f(0.0F, 1.0F, 0.0F);
         GL11.glTexCoord2f(1.0F, 1.0F);
         GL11.glVertex3f(1.0F, 1.0F, 0.0F);
         GL11.glEnd();
      } else {
         GL11.glBegin(7);
         GL11.glTexCoord2f(0.0F, 0.0F);
         GL11.glVertex3f(0.0F, 0.0F, 0.0F);
         GL11.glTexCoord2f(1.0F, 0.0F);
         GL11.glVertex3f(1.0F, 0.0F, 0.0F);
         GL11.glTexCoord2f(1.0F, 1.0F);
         GL11.glVertex3f(1.0F, 1.0F, 0.0F);
         GL11.glTexCoord2f(0.0F, 1.0F);
         GL11.glVertex3f(0.0F, 1.0F, 0.0F);
         GL11.glEnd();
      }
   }

   public static void renderDeferred() {
      if (!isShadowPass) {
         boolean var1 = isShaderProgram(shaderProgram_25);
         if (hasDeferredPrograms) {
            checkGLError("pre-render Deferred");
            renderComposites(shaderProgramArray, false);
            var1 = true;
         }

         if (var1) {
            bindGbuffersTextures();

            for (int var2 = 0; var2 < usedColorBuffers; var2++) {
               EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var2, 3553, toggleIntBuffer.getCurrentValue(var2), 0);
            }

            if (shaderProgram_27.getIntBuffer() != null) {
               processIntBuffer(shaderProgram_27.getIntBuffer());
            } else {
               processIntBuffer(intBuffer_6);
            }

            GlStateManager.setActiveTexture(33984);
            mc.getTextureManager().bindTexture(TextureMap.locationBlocksTexture);
         }
      }
   }

   public static void renderCompositeFinal() {
      if (!isShadowPass) {
         isShaderProgram(shaderProgram_29);
         checkGLError("pre-render CompositeFinal");
         renderComposites(shaderProgramArray_2, true);
      }
   }

   public static boolean isShaderProgram(ShaderProgram var0) {
      boolean var2 = false;
      Boolean[] var3 = var0.getBoolValArray();

      for (int var4 = 0; var4 < usedColorBuffers; var4++) {
         if (Config.isTrue(var3[var4])) {
            toggleIntBuffer.toggle(var4);
            var2 = true;
         }
      }

      return var2;
   }

   public static void renderComposites(ShaderProgram[] var0, boolean var1) {
      if (!isShadowPass) {
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5889);
         GL11.glPushMatrix();
         GL11.glLoadIdentity();
         GL11.glOrtho(0.0, 1.0, 0.0, 1.0, 0.0, 1.0);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.enableTexture2D();
         GlStateManager.disableAlpha();
         GlStateManager.disableBlend();
         GlStateManager.enableDepth();
         GlStateManager.depthFunc(519);
         GlStateManager.depthMask(false);
         GlStateManager.disableLighting();
         if (usedShadowDepthBuffers >= 1) {
            GlStateManager.setActiveTexture(33988);
            GlStateManager.bindTexture(intBuffer_5.get(0));
            if (usedShadowDepthBuffers >= 2) {
               GlStateManager.setActiveTexture(33989);
               GlStateManager.bindTexture(intBuffer_5.get(1));
            }
         }

         for (int var3 = 0; var3 < usedColorBuffers; var3++) {
            GlStateManager.setActiveTexture(33984 + valueArray_5[var3]);
            GlStateManager.bindTexture(toggleIntBuffer.getCurrentValue(var3));
         }

         GlStateManager.setActiveTexture(33990);
         GlStateManager.bindTexture(intBuffer_3.get(0));
         if (usedDepthBuffers >= 2) {
            GlStateManager.setActiveTexture(33995);
            GlStateManager.bindTexture(intBuffer_3.get(1));
            if (usedDepthBuffers >= 3) {
               GlStateManager.setActiveTexture(33996);
               GlStateManager.bindTexture(intBuffer_3.get(2));
            }
         }

         for (int var6 = 0; var6 < usedShadowColorBuffers; var6++) {
            GlStateManager.setActiveTexture(33997 + var6);
            GlStateManager.bindTexture(intBuffer_4.get(var6));
         }

         if (noiseTextureEnabled) {
            GlStateManager.setActiveTexture(33984 + textureUnit.getTextureUnit());
            GlStateManager.bindTexture(textureUnit.getTextureId());
         }

         if (var1) {
            bindCustomTextures(textureUnitArray_2);
         } else {
            bindCustomTextures(textureUnitArray_3);
         }

         GlStateManager.setActiveTexture(33984);

         for (int var7 = 0; var7 < usedColorBuffers; var7++) {
            EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var7, 3553, toggleIntBuffer.getAlternateValue(var7), 0);
         }

         EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36096, 3553, intBuffer_3.get(0), 0);
         GL20.glDrawBuffers(intBuffer_6);
         checkGLError("pre-composite");

         for (int var8 = 0; var8 < var0.length; var8++) {
            ShaderProgram var4 = var0[var8];
            if (var4.getProgramId() != 0) {
               processShaderProgram_2(var4);
               checkGLError(var4.getText());
               if (activeCompositeMipmapSetting != 0) {
                  genCompositeMipmap();
               }

               preDrawComposite();
               drawComposite();
               postDrawComposite();

               for (int var5 = 0; var5 < usedColorBuffers; var5++) {
                  if (var4.getFlagArray()[var5]) {
                     toggleIntBuffer.toggle(var5);
                     GlStateManager.setActiveTexture(33984 + valueArray_5[var5]);
                     GlStateManager.bindTexture(toggleIntBuffer.getCurrentValue(var5));
                     EXTFramebufferObject.glFramebufferTexture2DEXT(36160, 36064 + var5, 3553, toggleIntBuffer.getAlternateValue(var5), 0);
                  }
               }

               GlStateManager.setActiveTexture(33984);
            }
         }

         checkGLError("composite");
         if (var1) {
            renderFinal();
            isCompositeRendered = true;
         }

         GlStateManager.enableLighting();
         GlStateManager.enableTexture2D();
         GlStateManager.enableAlpha();
         GlStateManager.enableBlend();
         GlStateManager.depthFunc(515);
         GlStateManager.depthMask(true);
         GL11.glPopMatrix();
         GL11.glMatrixMode(5888);
         GL11.glPopMatrix();
         processShaderProgram_2(shaderProgram);
      }
   }

   public static void preDrawComposite() {
      FloatTriple var0 = shaderProgram_32.getFloatTriple();
      if (var0 != null) {
         int var1 = (int)(renderWidth * var0.getAmount_2());
         int var2 = (int)(renderHeight * var0.getAmount_3());
         int var3 = (int)(renderWidth * var0.getAmount());
         int var4 = (int)(renderHeight * var0.getAmount());
         GL11.glViewport(var1, var2, var3, var4);
      }
   }

   public static void postDrawComposite() {
      FloatTriple var0 = shaderProgram_32.getFloatTriple();
      if (var0 != null) {
         GL11.glViewport(0, 0, renderWidth, renderHeight);
      }
   }

   public static void renderFinal() {
      isRenderingDfb = false;
      mc.getFramebuffer().bindFramebuffer(true);
      OpenGlHelper.glFramebufferTexture2D(OpenGlHelper.GL_FRAMEBUFFER, OpenGlHelper.GL_COLOR_ATTACHMENT0, 3553, mc.getFramebuffer().framebufferTexture, 0);
      GL11.glViewport(0, 0, mc.displayWidth, mc.displayHeight);
      if (EntityRenderer.anaglyphEnable) {
         boolean var0 = EntityRenderer.anaglyphField != 0;
         GlStateManager.colorMask(var0, !var0, !var0, true);
      }

      GlStateManager.depthMask(true);
      GL11.glClearColor(clearColorR, clearColorG, clearColorB, 1.0F);
      GL11.glClear(16640);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GlStateManager.enableTexture2D();
      GlStateManager.disableAlpha();
      GlStateManager.disableBlend();
      GlStateManager.enableDepth();
      GlStateManager.depthFunc(519);
      GlStateManager.depthMask(false);
      checkGLError("pre-final");
      processShaderProgram_2(shaderProgram_31);
      checkGLError("final");
      if (activeCompositeMipmapSetting != 0) {
         genCompositeMipmap();
      }

      drawComposite();
      checkGLError("renderCompositeFinal");
   }

   public static void endRender() {
      if (isShadowPass) {
         checkGLError("shadow endRender");
      } else {
         if (!isCompositeRendered) {
            renderCompositeFinal();
         }

         isRenderingWorld = false;
         GlStateManager.colorMask(true, true, true, true);
         processShaderProgram_2(shaderProgram);
         RenderHelper.disableStandardItemLighting();
         checkGLError("endRender end");
      }
   }

   public static void beginSky() {
      isRenderingSky = true;
      fogEnabled = true;
      processIntBuffer(intBuffer_6);
      processShaderProgram_2(shaderProgram_9);
      pushEntity(-2, 0);
   }

   public static void processVec3(Vec3 var0) {
      skyColorR = (float)var0.xCoord;
      skyColorG = (float)var0.yCoord;
      skyColorB = (float)var0.zCoord;
      setProgramUniform3f(shaderUniformVec3_2, skyColorR, skyColorG, skyColorB);
   }

   public static void drawHorizon() {
      WorldRenderer var0 = Tessellator.getInstance().getWorldRenderer();
      float var1 = mc.gameSettings.renderDistanceChunks * 16;
      double var2 = var1 * 0.9238;
      double var4 = var1 * 0.3826;
      double var6 = -var4;
      double var8 = -var2;
      double var10 = 16.0;
      double var12 = -cameraPositionY;
      var0.begin(7, DefaultVertexFormats.POSITION);
      var0.pos(var6, var12, var8).w();
      var0.pos(var6, var10, var8).w();
      var0.pos(var8, var10, var6).w();
      var0.pos(var8, var12, var6).w();
      var0.pos(var8, var12, var6).w();
      var0.pos(var8, var10, var6).w();
      var0.pos(var8, var10, var4).w();
      var0.pos(var8, var12, var4).w();
      var0.pos(var8, var12, var4).w();
      var0.pos(var8, var10, var4).w();
      var0.pos(var6, var10, var2).w();
      var0.pos(var6, var12, var2).w();
      var0.pos(var6, var12, var2).w();
      var0.pos(var6, var10, var2).w();
      var0.pos(var4, var10, var2).w();
      var0.pos(var4, var12, var2).w();
      var0.pos(var4, var12, var2).w();
      var0.pos(var4, var10, var2).w();
      var0.pos(var2, var10, var4).w();
      var0.pos(var2, var12, var4).w();
      var0.pos(var2, var12, var4).w();
      var0.pos(var2, var10, var4).w();
      var0.pos(var2, var10, var6).w();
      var0.pos(var2, var12, var6).w();
      var0.pos(var2, var12, var6).w();
      var0.pos(var2, var10, var6).w();
      var0.pos(var4, var10, var8).w();
      var0.pos(var4, var12, var8).w();
      var0.pos(var4, var12, var8).w();
      var0.pos(var4, var10, var8).w();
      var0.pos(var6, var10, var8).w();
      var0.pos(var6, var12, var8).w();
      var0.pos(var8, var12, var8).w();
      var0.pos(var8, var12, var2).w();
      var0.pos(var2, var12, var2).w();
      var0.pos(var2, var12, var8).w();
      Tessellator.getInstance().draw();
   }

   public static void preSkyList() {
      setUpPosition();
      GL11.glColor3f(fogColorR, fogColorG, fogColorB);
      drawHorizon();
      GL11.glColor3f(skyColorR, skyColorG, skyColorB);
   }

   public static void endSky() {
      isRenderingSky = false;
      processIntBuffer(intBuffer_6);
      processShaderProgram_2(lightmapEnabled ? shaderProgram_7 : shaderProgram_6);
      popEntity();
   }

   public static void beginUpdateChunks() {
      checkGLError("beginUpdateChunks1");
      checkFramebufferStatus("beginUpdateChunks1");
      if (!isShadowPass) {
         processShaderProgram_2(shaderProgram_11);
      }

      checkGLError("beginUpdateChunks2");
      checkFramebufferStatus("beginUpdateChunks2");
   }

   public static void endUpdateChunks() {
      checkGLError("endUpdateChunks1");
      checkFramebufferStatus("endUpdateChunks1");
      if (!isShadowPass) {
         processShaderProgram_2(shaderProgram_11);
      }

      checkGLError("endUpdateChunks2");
      checkFramebufferStatus("endUpdateChunks2");
   }

   public static boolean isGameSettings(GameSettings var0) {
      if (!shaderPackLoaded) {
         return true;
      }

      checkGLError("shouldRenderClouds");
      return isShadowPass ? configCloudShadow : var0.clouds > 0;
   }

   public static void beginClouds() {
      fogEnabled = true;
      pushEntity(-3, 0);
      processShaderProgram_2(shaderProgram_10);
   }

   public static void endClouds() {
      disableFog();
      popEntity();
      processShaderProgram_2(lightmapEnabled ? shaderProgram_7 : shaderProgram_6);
   }

   public static void beginEntities() {
      if (isRenderingWorld) {
         processShaderProgram_2(shaderProgram_19);
      }
   }

   public static void processEntity_3(Entity var0) {
      if (isRenderingWorld) {
         processShaderProgram_2(shaderProgram_19);
         processEntity_4(var0);
      }
   }

   public static void processEntity_4(Entity var0) {
      if (uniformIntTracker.isValid()) {
         int var1 = EntityRegistryMap.getIntForEntity(var0);
         int var2 = EntityAliases.getAliasId(var1);
         if (var2 >= 0) {
            var1 = var2;
         }

         uniformIntTracker.setValue(var1);
      }
   }

   public static void beginSpiderEyes() {
      if (isRenderingWorld && shaderProgram_22.getProgramId() != shaderProgram.getProgramId()) {
         processShaderProgram_2(shaderProgram_22);
         GlStateManager.enableAlpha();
         GlStateManager.alphaFunc(516, 0.0F);
         GlStateManager.blendFunc(770, 771);
      }
   }

   public static void endSpiderEyes() {
      if (isRenderingWorld && shaderProgram_22.getProgramId() != shaderProgram.getProgramId()) {
         processShaderProgram_2(shaderProgram_19);
         GlStateManager.disableAlpha();
      }
   }

   public static void endEntities() {
      if (isRenderingWorld) {
         processEntity_4(null);
         processShaderProgram_2(lightmapEnabled ? shaderProgram_7 : shaderProgram_6);
      }
   }

   public static void beginEntitiesGlowing() {
      if (isRenderingWorld) {
         isEntitiesGlowing = true;
      }
   }

   public static void endEntitiesGlowing() {
      if (isRenderingWorld) {
         isEntitiesGlowing = false;
      }
   }

   public static void setEntityColor(float var0, float var1, float var2, float var3) {
      if (isRenderingWorld && !isShadowPass) {
         shaderUniform4f.setAmount(var0, var1, var2, var3);
      }
   }

   public static void beginLivingDamage() {
      if (isRenderingWorld) {
         TextureUtils.processITextureObject(iTextureObject);
         if (!isShadowPass) {
            processIntBuffer(intBuffer_9);
         }
      }
   }

   public static void endLivingDamage() {
      if (isRenderingWorld && !isShadowPass) {
         processIntBuffer(shaderProgram_19.getIntBuffer());
      }
   }

   public static void beginBlockEntities() {
      if (isRenderingWorld) {
         checkGLError("beginBlockEntities");
         processShaderProgram_2(shaderProgram_16);
      }
   }

   public static void processTileEntity(TileEntity var0) {
      if (isRenderingWorld) {
         checkGLError("nextBlockEntity");
         processShaderProgram_2(shaderProgram_16);
         processTileEntity_2(var0);
      }
   }

   public static void processTileEntity_2(TileEntity var0) {
      if (uniformIntTracker_2.isValid()) {
         int var1 = getIntForTileEntity(var0);
         uniformIntTracker_2.setValue(var1);
      }
   }

   public static int getIntForTileEntity(TileEntity var0) {
      if (var0 == null) {
         return -1;
      }

      Block var1 = var0.getBlockType();
      if (var1 == null) {
         return 0;
      }

      int var2 = Block.getIdFromBlock(var1);
      int var3 = var0.getBlockMetadata();
      int var4 = BlockAliases.getAliasedBlockId(var2, var3);
      if (var4 >= 0) {
         var2 = var4;
      }

      return var2;
   }

   public static void endBlockEntities() {
      if (isRenderingWorld) {
         checkGLError("endBlockEntities");
         processTileEntity_2(null);
         processShaderProgram_2(lightmapEnabled ? shaderProgram_7 : shaderProgram_6);
         TextureUtils.processMultiTexID(iTextureObject.getMultiTexID());
      }
   }

   public static void beginLitParticles() {
      processShaderProgram_2(shaderProgram_7);
   }

   public static void beginParticles() {
      processShaderProgram_2(shaderProgram_6);
   }

   public static void endParticles() {
      processShaderProgram_2(shaderProgram_7);
   }

   public static void readCenterDepth() {
      if (!isShadowPass && centerDepthSmoothEnabled) {
         floatBuffer_12.clear();
         GL11.glReadPixels(renderWidth / 2, renderHeight / 2, 1, 1, 6402, 5126, floatBuffer_12);
         centerDepth = floatBuffer_12.get(0);
         float var0 = (float)diffSystemTime * 0.01F;
         float var1 = (float)Math.exp(Math.log(0.5) * var0 / centerDepthSmoothHalfLife);
         centerDepthSmooth = centerDepthSmooth * var1 + centerDepth * (1.0F - var1);
      }
   }

   public static void beginWeather() {
      if (!isShadowPass) {
         if (usedDepthBuffers >= 3) {
            GlStateManager.setActiveTexture(33996);
            GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, renderWidth, renderHeight);
            GlStateManager.setActiveTexture(33984);
         }

         GlStateManager.enableDepth();
         GlStateManager.enableBlend();
         GlStateManager.blendFunc(770, 771);
         GlStateManager.enableAlpha();
         processShaderProgram_2(shaderProgram_24);
      }
   }

   public static void endWeather() {
      GlStateManager.disableBlend();
      processShaderProgram_2(shaderProgram_7);
   }

   public static void preWater() {
      if (usedDepthBuffers >= 2) {
         GlStateManager.setActiveTexture(33995);
         checkGLError("pre copy depth");
         GL11.glCopyTexSubImage2D(3553, 0, 0, 0, 0, 0, renderWidth, renderHeight);
         checkGLError("copy depth");
         GlStateManager.setActiveTexture(33984);
      }

      TextureUtils.processMultiTexID(iTextureObject.getMultiTexID());
   }

   public static void beginWater() {
      if (isRenderingWorld) {
         if (!isShadowPass) {
            renderDeferred();
            processShaderProgram_2(shaderProgram_27);
            GlStateManager.enableBlend();
            GlStateManager.depthMask(true);
         } else {
            GlStateManager.depthMask(true);
         }
      }
   }

   public static void endWater() {
      if (isRenderingWorld) {
         if (isShadowPass) {
         }

         processShaderProgram_2(lightmapEnabled ? shaderProgram_7 : shaderProgram_6);
      }
   }

   public static void applyHandDepth() {
      if (configHandDepthMul != 1.0) {
         GL11.glScaled(1.0, 1.0, configHandDepthMul);
      }
   }

   public static void beginHand(boolean var0) {
      GL11.glMatrixMode(5888);
      GL11.glPushMatrix();
      GL11.glMatrixMode(5889);
      GL11.glPushMatrix();
      GL11.glMatrixMode(5888);
      if (var0) {
         processShaderProgram_2(shaderProgram_28);
      } else {
         processShaderProgram_2(shaderProgram_23);
      }

      checkGLError("beginHand");
      checkFramebufferStatus("beginHand");
   }

   public static void endHand() {
      checkGLError("pre endHand");
      checkFramebufferStatus("pre endHand");
      GL11.glMatrixMode(5889);
      GL11.glPopMatrix();
      GL11.glMatrixMode(5888);
      GL11.glPopMatrix();
      GlStateManager.blendFunc(770, 771);
      checkGLError("endHand");
   }

   public static void beginFPOverlay() {
      GlStateManager.disableLighting();
      GlStateManager.disableBlend();
   }

   public static void endFPOverlay() {
   }

   public static void glEnableWrapper(int var0) {
      GL11.glEnable(var0);
      if (var0 == 3553) {
         enableTexture2D();
      } else if (var0 == 2912) {
         enableFog();
      }
   }

   public static void glDisableWrapper(int var0) {
      GL11.glDisable(var0);
      if (var0 == 3553) {
         disableTexture2D();
      } else if (var0 == 2912) {
         disableFog();
      }
   }

   public static void sglEnableT2D(int var0) {
      GL11.glEnable(var0);
      enableTexture2D();
   }

   public static void sglDisableT2D(int var0) {
      GL11.glDisable(var0);
      disableTexture2D();
   }

   public static void sglEnableFog(int var0) {
      GL11.glEnable(var0);
      enableFog();
   }

   public static void sglDisableFog(int var0) {
      GL11.glDisable(var0);
      disableFog();
   }

   public static void enableTexture2D() {
      if (isRenderingSky) {
         processShaderProgram_2(shaderProgram_9);
      } else if (shaderProgram_32 == shaderProgram_5) {
         processShaderProgram_2(lightmapEnabled ? shaderProgram_7 : shaderProgram_6);
      }
   }

   public static void disableTexture2D() {
      if (isRenderingSky) {
         processShaderProgram_2(shaderProgram_8);
      } else if (shaderProgram_32 == shaderProgram_6 || shaderProgram_32 == shaderProgram_7) {
         processShaderProgram_2(shaderProgram_5);
      }
   }

   public static void pushProgram() {
      shaderProgramStack.processShaderProgram(shaderProgram_32);
   }

   public static void popProgram() {
      ShaderProgram var0 = shaderProgramStack.getShaderProgram();
      processShaderProgram_2(var0);
   }

   public static void beginLeash() {
      pushProgram();
      processShaderProgram_2(shaderProgram_5);
   }

   public static void endLeash() {
      popProgram();
   }

   public static void enableFog() {
      fogEnabled = true;
      setProgramUniform1i(uniformIntTracker_40, fogMode);
      setProgramUniform1f(shaderUniform1f, fogDensity);
   }

   public static void disableFog() {
      fogEnabled = false;
      setProgramUniform1i(uniformIntTracker_40, 0);
   }

   public static void setFogDensity(float var0) {
      fogDensity = var0;
      if (fogEnabled) {
         setProgramUniform1f(shaderUniform1f, var0);
      }
   }

   public static void sglFogi(int var0, int var1) {
      GL11.glFogi(var0, var1);
      if (var0 == 2917) {
         fogMode = var1;
         if (fogEnabled) {
            setProgramUniform1i(uniformIntTracker_40, fogMode);
         }
      }
   }

   public static void enableLightmap() {
      lightmapEnabled = true;
      if (shaderProgram_32 == shaderProgram_6) {
         processShaderProgram_2(shaderProgram_7);
      }
   }

   public static void disableLightmap() {
      lightmapEnabled = false;
      if (shaderProgram_32 == shaderProgram_7) {
         processShaderProgram_2(shaderProgram_6);
      }
   }

   public static int getEntityData() {
      return valueArray_7[entityDataIndex * 2];
   }

   public static int getEntityData2() {
      return valueArray_7[entityDataIndex * 2 + 1];
   }

   public static int setEntityData1(int var0) {
      valueArray_7[entityDataIndex * 2] = valueArray_7[entityDataIndex * 2] & 65535 | var0 << 16;
      return var0;
   }

   public static int setEntityData2(int var0) {
      valueArray_7[entityDataIndex * 2 + 1] = valueArray_7[entityDataIndex * 2 + 1] & -65536 | var0 & 65535;
      return var0;
   }

   public static void pushEntity(int var0, int var1) {
      entityDataIndex++;
      valueArray_7[entityDataIndex * 2] = var0 & 65535 | var1 << 16;
      valueArray_7[entityDataIndex * 2 + 1] = 0;
   }

   public static void pushEntity(int var0) {
      entityDataIndex++;
      valueArray_7[entityDataIndex * 2] = var0 & 65535;
      valueArray_7[entityDataIndex * 2 + 1] = 0;
   }

   public static void processBlock(Block var0) {
      entityDataIndex++;
      int var1 = var0.getRenderType();
      valueArray_7[entityDataIndex * 2] = Block.blockRegistry.getIDForObject(var0) & 65535 | var1 << 16;
      valueArray_7[entityDataIndex * 2 + 1] = 0;
   }

   public static void popEntity() {
      valueArray_7[entityDataIndex * 2] = 0;
      valueArray_7[entityDataIndex * 2 + 1] = 0;
      entityDataIndex--;
   }

   public static void mcProfilerEndSection() {
      mc.mcProfiler.endSection();
   }

   public static String getShaderPackName() {
      return shaderPackSource == null ? null : (shaderPackSource instanceof ShaderPackNone ? null : shaderPackSource.getOff());
   }

   public static InputStream computeInputStream(String var0) {
      return shaderPackSource == null ? null : shaderPackSource.computeInputStream(var0);
   }

   public static void nextAntialiasingLevel(boolean var0) {
      if (var0) {
         configAntialiasingLevel += 2;
         if (configAntialiasingLevel > 4) {
            configAntialiasingLevel = 0;
         }
      } else {
         configAntialiasingLevel -= 2;
         if (configAntialiasingLevel < 0) {
            configAntialiasingLevel = 4;
         }
      }

      configAntialiasingLevel = configAntialiasingLevel / 2 * 2;
      configAntialiasingLevel = Config.clamp(configAntialiasingLevel, 0, 4);
   }

   public static void checkShadersModInstalled() {
      try {
         Class var0 = Class.forName("shadersmod.transform.SMCClassTransformer");
      } catch (Throwable var1) {
         return;
      }

      throw new RuntimeException("Shaders Mod detected. Please remove it, OptiFine has built-in support for shaders.");
   }

   public static void resourcesReloaded() {
      loadShaderPackResources();
      if (shaderPackLoaded) {
         BlockAliases.processDelayedLoad();
         ShadersItemMapping.processPendingReload();
         EntityAliases.reloadIfPending();
      }
   }

   public static void loadShaderPackResources() {
      shaderPackResources = new HashMap();
      if (shaderPackLoaded) {
         ArrayList var1 = new ArrayList();
         String var2 = "/shaders/lang/";
         String var3 = "en_US";
         String var4 = ".lang";
         var1.add(var2 + var3 + var4);
         if (!Config.getGameSettings().language.equals(var3)) {
            var1.add(var2 + Config.getGameSettings().language + var4);
         }

         try {
            for (String var6 : client.util.DecompilerRuntime.<String>asIterable(var1)) {
               InputStream var7 = shaderPackSource.computeInputStream(var6);
               if (var7 != null) {
                  OrderedProperties var8 = new OrderedProperties();
                  LanguageFileLoader.loadFromStream(var7, var8);
                  var7.close();

                  for (Object var10 : var8.keySet()) {
                     String var11 = (String)var10;
                     String var12 = var8.getProperty(var11);
                     shaderPackResources.put(var11, var12);
                  }
               }
            }
         } catch (IOException var13) {
            var13.printStackTrace();
         }
      }
   }

   public static String translate(String var0, String var1) {
      String var2 = (String)shaderPackResources.get(var0);
      return var2 == null ? var1 : var2;
   }

   public static boolean isProgramPath(String var0) {
      if (var0 == null) {
         return false;
      }

      if (var0.length() <= 0) {
         return false;
      }

      int var1 = var0.lastIndexOf("/");
      if (var1 >= 0) {
         var0 = var0.substring(var1 + 1);
      }

      ShaderProgram var2 = computeShaderProgram(var0);
      return var2 != null;
   }

   public static ShaderProgram computeShaderProgram(String var0) {
      return shaderProgramRegistry.computeShaderProgram_2(var0);
   }

   public static void processItemStack(ItemStack var0) {
      itemToRenderMainTranslucent = isItemStack(var0);
   }

   public static void processItemStack_2(ItemStack var0) {
      itemToRenderOffTranslucent = isItemStack(var0);
   }

   public static boolean isItemToRenderMainTranslucent() {
      return itemToRenderMainTranslucent;
   }

   public static boolean isItemToRenderOffTranslucent() {
      return itemToRenderOffTranslucent;
   }

   public static boolean isBothHandsRendered() {
      return isHandRenderedMain && isHandRenderedOff;
   }

   public static boolean isItemStack(ItemStack var0) {
      if (var0 == null) {
         return false;
      } else {
         Item var1 = var0.getItem();
         if (var1 == null) {
            return false;
         } else if (!(var1 instanceof ItemBlock var2)) {
            return false;
         } else {
            Block var3 = var2.getBlock();
            if (var3 == null) {
               return false;
            }

            EnumWorldBlockLayer var4 = var3.getBlockLayer();
            return var4 == EnumWorldBlockLayer.TRANSLUCENT;
         }
      }
   }

   public static boolean isSkipRenderHand() {
      return skipRenderHandMain;
   }

   public static boolean isRenderBothHands() {
      return !skipRenderHandMain && !skipRenderHandOff;
   }

   public static void setSkipRenderHands(boolean var0, boolean var1) {
      skipRenderHandMain = var0;
      skipRenderHandOff = var1;
   }

   public static void setHandsRendered(boolean var0, boolean var1) {
      isHandRenderedMain = var0;
      isHandRenderedOff = var1;
   }

   public static boolean isHandRenderedMain() {
      return isHandRenderedMain;
   }

   public static boolean isHandRenderedOff() {
      return isHandRenderedOff;
   }

   public static float getShadowRenderDistance() {
      return shadowDistanceRenderMul < 0.0F ? -1.0F : shadowMapHalfPlane * shadowDistanceRenderMul;
   }

   public static void setRenderingFirstPersonHand(boolean var0) {
      isRenderingFirstPersonHand = var0;
   }

   public static boolean isRenderingFirstPersonHand() {
      return isRenderingFirstPersonHand;
   }

   public static void beginBeacon() {
      if (isRenderingWorld) {
         processShaderProgram_2(shaderProgram_17);
      }
   }

   public static void endBeacon() {
      if (isRenderingWorld) {
         processShaderProgram_2(shaderProgram_16);
      }
   }

   public static World getWorld() {
      return world;
   }

   public static BlockPos getBlockPos() {
      return new BlockPos(cameraPositionX, cameraPositionY, cameraPositionZ);
   }

   public static boolean isCustomUniforms() {
      return shaderExpressionSet != null;
   }

   public static boolean canRenderQuads() {
      return !hasGeometryShaders || contextCapabilities.GL_NV_geometry_shader4;
   }
}
