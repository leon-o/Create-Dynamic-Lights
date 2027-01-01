package top.leonx.dynlight.lamb;

import com.simibubi.create.content.contraptions.AbstractContraptionEntity;
import dev.lambdaurora.lambdynlights.api.DynamicLightsContext;
import dev.lambdaurora.lambdynlights.api.DynamicLightsInitializer;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehavior;
import dev.lambdaurora.lambdynlights.api.behavior.DynamicLightBehaviorManager;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;

/** Invoked by LambDynamicLights via the optional Yumi entrypoint, not by NeoForge class scanning. */
public final class LambDynamicLightsInitializer implements DynamicLightsInitializer {
    @Override
    public void onInitializeDynamicLights(DynamicLightsContext context) {
        LambDynLightsDelegate.registerLambProvider(new Provider(context.dynamicLightBehaviorManager()));
    }

    // Required by the 1.21.1 API's older initializer signature.
    @Override
    @SuppressWarnings("removal")
    public void onInitializeDynamicLights(ItemLightSourceManager manager) {}

    private record Provider(DynamicLightBehaviorManager manager) implements DynamicLightProvider {
        @Override
        public CreateDynLightSource create(int id, AbstractContraptionEntity entity, BlockPos pos, int luminance) {
            return new PointSource(id, entity, pos, luminance);
        }

        @Override
        public void add(CreateDynLightSource source) {
            if (source instanceof PointSource point) manager.add(point);
        }

        @Override
        public void remove(CreateDynLightSource source) {
            if (source instanceof PointSource point) manager.remove(point);
        }

        // LambDynamicLights schedules its own adaptive lighting ticks and section rebuilds.
    }

    private static final class PointSource extends CreateDynLightSource implements DynamicLightBehavior {
        // Light lookups may be performed on render workers. Publish position and light together.
        private volatile Sample sample;

        PointSource(int id, AbstractContraptionEntity entity, BlockPos pos, int luminance) {
            super(id, entity, pos, luminance);
            sample = samplePosition();
        }

        private Sample samplePosition() {
            return new Sample(getDynamicLightX(), getDynamicLightY(), getDynamicLightZ(), Mth.clamp(getLuminance(), 0, 15));
        }

        @Override
        public boolean hasChanged() {
            if (!shouldUpdateDynamicLight() || isRemoved()) return false;
            syncPositionAndLuminance();
            Sample next = samplePosition();
            Sample previous = sample;
            if (Math.abs(next.x - previous.x) <= 0.1 && Math.abs(next.y - previous.y) <= 0.1
                    && Math.abs(next.z - previous.z) <= 0.1 && next.light == previous.light) return false;
            sample = next;
            return true;
        }

        @Override
        public double lightAtPos(BlockPos pos, double falloffRatio) {
            Sample current = sample;
            double dx = pos.getX() + 0.5 - current.x;
            double dy = pos.getY() + 0.5 - current.y;
            double dz = pos.getZ() + 0.5 - current.z;
            return Math.max(0, current.light - Math.sqrt(dx * dx + dy * dy + dz * dz) * falloffRatio);
        }

        @Override
        public BoundingBox getBoundingBox() {
            Sample current = sample;
            int x = Mth.floor(current.x);
            int y = Mth.floor(current.y);
            int z = Mth.floor(current.z);
            return new BoundingBox(x, y, z, x + 1, y + 1, z + 1);
        }

        @Override
        public boolean isRemoved() {
            return !isInCurrentWorld();
        }

        private record Sample(double x, double y, double z, int light) {}
    }
}
