package top.leonx.dynlight.lamb;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.neoforged.fml.ModList;

/** Provider-neutral facade. Lamb takes priority if its API initializer has run. */
public final class LambDynLightsDelegate {
    private static DynamicLightProvider lambProvider;

    private static final DynamicLightProvider NONE = new DynamicLightProvider() {
        @Override public boolean isAvailable() { return false; }
        @Override public boolean isEnabled() { return false; }
        @Override public CreateDynLightSource create(int id, AbstractContraptionEntity entity, BlockPos pos, int luminance) {
            throw new IllegalStateException("No dynamic light provider is installed");
        }
        @Override public void add(CreateDynLightSource source) {}
        @Override public void remove(CreateDynLightSource source) {}
    };

    private LambDynLightsDelegate() {}

    static void registerLambProvider(DynamicLightProvider provider) {
        lambProvider = provider;
    }

    // The nested holder prevents linking Sodium types until the mod is actually present.
    private static final class SodiumHolder {
        private static final DynamicLightProvider INSTANCE = new SodiumDynamicLightProvider();
    }

    private static DynamicLightProvider provider() {
        if (lambProvider != null) return lambProvider;
        if (ModList.get().isLoaded("sodium_dynamic_lights")) return SodiumHolder.INSTANCE;
        return NONE;
    }

    public static boolean isAvailable() { return provider().isAvailable(); }

    static CreateDynLightSource create(int id, AbstractContraptionEntity entity, BlockPos pos, int luminance) {
        return provider().create(id, entity, pos, luminance);
    }

    public static void addLightSource(CreateDynLightSource source) { provider().add(source); }
    public static void removeLightSource(CreateDynLightSource source) { provider().remove(source); }

    public static void scheduleChunkRebuild(LevelRenderer renderer, long pos) {
        provider().scheduleChunkRebuild(renderer, pos);
    }

    public static void scheduleChunkRebuild(LevelRenderer renderer, BlockPos.MutableBlockPos pos) {
        provider().scheduleChunkRebuild(renderer, pos);
    }

    public static void updateTrackedChunks(BlockPos.MutableBlockPos pos, LongOpenHashSet old, LongOpenHashSet next) {
        provider().updateTrackedChunks(pos, old, next);
    }

    public static boolean getDynamicLightsModeEnabled() { return provider().isEnabled(); }
    public static int getDynamicLightsModeDelay() { return provider().updateDelay(); }
}
