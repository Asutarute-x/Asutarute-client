package dev.asutarute.client.render;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import dev.asutarute.client.ClientAccess;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GuiFont {
   private static final Logger LOGGER = LoggerFactory.getLogger("Asutarute");
   private static final Identifier ATLAS_ID = Identifier.fromNamespaceAndPath("asutarute", "dynamic/lexend_deca");
   private static final float FONT_SIZE = 8.0F;
   private static final int RASTER_SIZE = 32;
   private static final float SCALE = RASTER_SIZE / FONT_SIZE;
   private static final int ATLAS_SIZE = 512;
   private static final int PADDING = 1;
   private static final int FIRST_CHAR = 32;
   private static final int LAST_CHAR = 126;
   private static final Glyph[] GLYPHS = new Glyph[LAST_CHAR + 1];
   private static final Map<String, Integer> WIDTH_CACHE = new HashMap<>();
   private static Font cachedFont;
   private static boolean initialized;
   private static boolean failed;

   private GuiFont() {
   }

   private record Glyph(int u, int v, int width, int height, int drawWidth, int drawHeight, float advance) {
   }

   private static Glyph glyphAt(char character) {
      return character < GLYPHS.length ? GLYPHS[character] : null;
   }

   private static void ensureInitialized() {
      if (initialized || failed) {
         return;
      }
      try {
         java.awt.Font awtFont;
         try (InputStream in = GuiFont.class.getResourceAsStream("/assets/asutarute/font/lexend_deca.ttf")) {
            if (in == null) {
               throw new IllegalStateException("Missing Lexend Deca font resource");
            }
            awtFont = java.awt.Font.createFont(java.awt.Font.TRUETYPE_FONT, in).deriveFont(java.awt.Font.PLAIN, (float)RASTER_SIZE);
         }
         BufferedImage atlasImage = new BufferedImage(ATLAS_SIZE, ATLAS_SIZE, BufferedImage.TYPE_INT_ARGB);
         Graphics2D graphics = atlasImage.createGraphics();
         graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
         graphics.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
         graphics.setFont(awtFont);
         graphics.setColor(java.awt.Color.WHITE);
         FontMetrics metrics = graphics.getFontMetrics();
         int ascent = metrics.getAscent();
         int cellHeight = ascent + metrics.getDescent() + PADDING * 2;
         int cursorX = PADDING;
         int cursorY = PADDING;
         int rowHeight = 0;
         for (int code = FIRST_CHAR; code <= LAST_CHAR; code++) {
            char character = (char)code;
            int advance = metrics.charWidth(character);
            int cellWidth = Math.max(1, advance) + PADDING * 2;
            if (cursorX + cellWidth + PADDING > ATLAS_SIZE) {
               cursorX = PADDING;
               cursorY += rowHeight + PADDING;
               rowHeight = 0;
            }
            if (cursorY + cellHeight + PADDING > ATLAS_SIZE) {
               throw new IllegalStateException("Lexend Deca atlas overflow");
            }
            graphics.drawString(String.valueOf(character), cursorX + PADDING, cursorY + PADDING + ascent);
            int drawWidth = Math.max(1, Math.round(cellWidth / SCALE));
            int drawHeight = Math.max(1, Math.round(cellHeight / SCALE));
            GLYPHS[code] = new Glyph(cursorX, cursorY, cellWidth, cellHeight, drawWidth, drawHeight, advance / SCALE);
            cursorX += cellWidth + PADDING;
            rowHeight = Math.max(rowHeight, cellHeight);
         }
         graphics.dispose();
         NativeImage image = new NativeImage(ATLAS_SIZE, ATLAS_SIZE, true);
         for (int y = 0; y < ATLAS_SIZE; y++) {
            for (int x = 0; x < ATLAS_SIZE; x++) {
               int alpha = atlasImage.getRGB(x, y) >>> 24;
               if (alpha != 0) {
                  image.setPixel(x, y, (alpha << 24) | 0xFFFFFF);
               }
            }
         }
         TextureManager textureManager = ClientAccess.minecraft().getTextureManager();
         textureManager.register(ATLAS_ID, new LinearTexture(image));
         initialized = true;
      } catch (Exception exception) {
         failed = true;
         LOGGER.error("Failed to initialize Lexend Deca font atlas", exception);
      }
   }

   public static void draw(GuiGraphicsExtractor graphics, Font fallbackFont, String text, int x, int y, int color) {
      ensureInitialized();
      if (!initialized) {
         graphics.text(fallbackFont, text, x, y, color);
         return;
      }
      drawText(graphics, fallbackFont, text, x, y, color);
   }

   private static void drawText(GuiGraphicsExtractor graphics, Font fallbackFont, String text, int x, int y, int color) {
      float cursor = x;
      for (int i = 0; i < text.length(); i++) {
         char character = text.charAt(i);
         Glyph glyph = glyphAt(character);
         if (glyph != null) {
            graphics.blit(
               RenderPipelines.GUI_TEXTURED,
               ATLAS_ID,
               Math.round(cursor),
               y,
               glyph.u,
               glyph.v,
               glyph.drawWidth,
               glyph.drawHeight,
               glyph.width,
               glyph.height,
               ATLAS_SIZE,
               ATLAS_SIZE,
               color
            );
            cursor += glyph.advance;
         } else {
            String value = String.valueOf(character);
            graphics.text(fallbackFont, value, Math.round(cursor), y, color);
            cursor += fallbackFont.width(value);
         }
      }
   }

   public static int width(Font fallbackFont, String text) {
      ensureInitialized();
      if (!initialized) {
         return fallbackFont.width(text);
      }
      if (fallbackFont != cachedFont) {
         cachedFont = fallbackFont;
         WIDTH_CACHE.clear();
      }
      Integer cached = WIDTH_CACHE.get(text);
      if (cached != null) {
         return cached;
      }
      float total = 0.0F;
      for (int i = 0; i < text.length(); i++) {
         char character = text.charAt(i);
         Glyph glyph = glyphAt(character);
         total += glyph != null ? glyph.advance : fallbackFont.width(String.valueOf(character));
      }
      int result = Math.round(total);
      if (WIDTH_CACHE.size() >= 4096) {
         WIDTH_CACHE.clear();
      }
      WIDTH_CACHE.put(text, result);
      return result;
   }

   public static String fit(Font fallbackFont, String text, int maxWidth) {
      if (maxWidth <= 0 || text.isEmpty()) {
         return "";
      }
      ensureInitialized();
      if (!initialized) {
         return fallbackFont.plainSubstrByWidth(text, maxWidth);
      }
      if (width(fallbackFont, text) <= maxWidth) {
         return text;
      }
      String ellipsis = "...";
      int ellipsisWidth = width(fallbackFont, ellipsis);
      boolean useEllipsis = maxWidth > ellipsisWidth;
      int limit = useEllipsis ? maxWidth - ellipsisWidth : maxWidth;
      float total = 0.0F;
      StringBuilder builder = new StringBuilder();
      for (int i = 0; i < text.length(); i++) {
         char character = text.charAt(i);
         Glyph glyph = glyphAt(character);
         float advance = glyph != null ? glyph.advance : fallbackFont.width(String.valueOf(character));
         if (total + advance > limit) {
            break;
         }
         builder.append(character);
         total += advance;
      }
      if (useEllipsis) {
         builder.append(ellipsis);
      }
      return builder.toString();
   }

   private static final class LinearTexture extends DynamicTexture {
      private LinearTexture(NativeImage image) {
         super(() -> "Asutarute Lexend Deca", image);
         this.sampler = RenderSystem.getSamplerCache().getClampToEdge(FilterMode.LINEAR);
      }
   }
}
