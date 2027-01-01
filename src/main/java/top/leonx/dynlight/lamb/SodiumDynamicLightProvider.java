package top.leonx.dynlight.lamb;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import toni.sodiumdynamiclights.DynamicLightSource;
import toni.sodiumdynamiclights.DynamicLightsMode;
import toni.sodiumdynamiclights.SodiumDynamicLights;

/** Loaded only if the Sodium Dynamic Lights 2.x mod is present. */
final class SodiumDynamicLightProvider implements DynamicLightProvider {
    @Override
    public CreateDynLightSource create(int id, AbstractContraptionEntity entity, BlockPos pos, int luminance) {
        return new CreateDynLightSourceForge(id, entity, pos, luminance);
    }

    @Override
    public void add(CreateDynLightSource source) {
        if (source instanceof DynamicLightSource light && SodiumDynamicLights.get() != null)
            SodiumDynamicLights.get().addLightSource(light);
    }

    @Override
    public void remove(CreateDynLightSource source) {
        if (source instanceof DynamicLightSource light && SodiumDynamicLights.get() != null)
            SodiumDynamicLights.get().removeLightSource(light);
    }

    private DynamicLightsMode mode() {
        var lights = SodiumDynamicLights.get();
        return lights == null ? DynamicLightsMode.OFF : lights.config.getDynamicLightsMode();
    }

    @Override
    public boolean isEnabled() { return mode().isEnabled(); }

    @Override
    public int updateDelay() {
        return switch (mode()) {
            case SLOW -> 500;
            case FAST -> 200;
            default -> 0;
        };
    }

    @Override
    public void scheduleChunkRebuild(LevelRenderer renderer, long pos) {
        SodiumDynamicLights.scheduleChunkRebuild(renderer, pos);
    }

    @Override
    public void scheduleChunkRebuild(LevelRenderer renderer, BlockPos pos) {
        SodiumDynamicLights.scheduleChunkRebuild(renderer, pos);
    }

    @Override
    public void updateTrackedChunks(BlockPos pos, LongOpenHashSet old, LongOpenHashSet next) {
        SodiumDynamicLights.updateTrackedChunks(pos, old, next);
    }
}
