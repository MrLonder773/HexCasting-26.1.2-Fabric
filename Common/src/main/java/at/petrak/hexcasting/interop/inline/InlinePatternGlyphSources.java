package at.petrak.hexcasting.interop.inline;

import at.petrak.hexcasting.api.casting.math.HexPattern;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.resources.Identifier;

import javax.annotation.Nullable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/** Client-only: holds the glyph sources. Must never be loaded on a dedicated server. */
public final class InlinePatternGlyphSources {
    private static final ConcurrentMap<Identifier, GlyphSource> SOURCES = new ConcurrentHashMap<>();

    private InlinePatternGlyphSources() {
    }

    /** Returns the glyph source for one of our font descriptions, or {@code null} for anything else. */
    @Nullable
    public static GlyphSource sourceFor(Identifier id) {
        HexPattern pattern = InlinePatternFont.patternFor(id);
        if (pattern == null) {
            return null;
        }
        return SOURCES.computeIfAbsent(id, key -> new InlinePatternGlyphSource(pattern));
    }
}