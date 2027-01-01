package top.leonx.dynlight.lamb;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;

/** Client lighting backends. No optional mod types may appear in this interface. */
interface DynamicLightProvider {
    default boolean isAvailable() { return true; }
    default boolean isEnabled() { return true; }
    default int updateDelay() { return 0; }

    CreateDynLightSource create(int id, AbstractContraptionEntity entity, BlockPos pos, int luminance);
    void add(CreateDynLightSource source);
    void remove(CreateDynLightSource source);

    // Providers that implement their own section rebuild scheduling can leave these empty.
    default void scheduleChunkRebuild(LevelRenderer renderer, long pos) {}
    default void scheduleChunkRebuild(LevelRenderer renderer, BlockPos pos) {}
    default void updateTrackedChunks(BlockPos pos, LongOpenHashSet old, LongOpenHashSet next) {}
}
