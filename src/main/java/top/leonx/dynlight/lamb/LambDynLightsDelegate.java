package top.leonx.dynlight.lamb;


import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import toni.sodiumdynamiclights.DynamicLightSource;
import toni.sodiumdynamiclights.DynamicLightsMode;
import toni.sodiumdynamiclights.SodiumDynamicLights;

import java.util.Objects;

public class LambDynLightsDelegate {

    public static void scheduleChunkRebuild(LevelRenderer levelRenderer, long pos){
        SodiumDynamicLights.scheduleChunkRebuild(levelRenderer, pos);
    }


    public static void updateTrackedChunks(BlockPos.MutableBlockPos chunkPos, LongOpenHashSet lambdynlights$trackedLitChunkPos, LongOpenHashSet newPos) {
        SodiumDynamicLights.updateTrackedChunks(chunkPos, lambdynlights$trackedLitChunkPos, newPos);
    }

    public static void scheduleChunkRebuild(LevelRenderer renderer, BlockPos.MutableBlockPos chunkPos) {
        SodiumDynamicLights.scheduleChunkRebuild(renderer, chunkPos);
    }

    public static void addLightSource(CreateDynLightSource lightSource) {
        if (lightSource instanceof DynamicLightSource forgeLightSource && SodiumDynamicLights.get() != null) {
            SodiumDynamicLights.get().addLightSource(forgeLightSource);
        }
    }

    public static void removeLightSource(CreateDynLightSource lightSource) {
        if (lightSource instanceof DynamicLightSource forgeLightSource && SodiumDynamicLights.get() != null) {
            SodiumDynamicLights.get().removeLightSource(forgeLightSource);
        }
    }

    private static DynamicLightsMode getDynamicLightsMode() {
        SodiumDynamicLights lights = SodiumDynamicLights.get();
        return lights == null ? DynamicLightsMode.OFF : lights.config.getDynamicLightsMode();
    }

    public static boolean getDynamicLightsModeEnabled() {
        return getDynamicLightsMode().isEnabled();
    }

    public static int getDynamicLightsModeDelay(){
        DynamicLightsMode mode = getDynamicLightsMode();
        if (Objects.equals(mode, DynamicLightsMode.SLOW)) {
            return 500;
        } else if (Objects.equals(mode, DynamicLightsMode.FAST)) {
            return 200;
        } else {
            return 0;
        }
    }
}
