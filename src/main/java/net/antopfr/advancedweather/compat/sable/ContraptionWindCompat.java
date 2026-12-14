package net.antopfr.advancedweather.compat.sable;

import dev.ryanhcode.sable.api.block.BlockEntitySubLevelActor;
import dev.ryanhcode.sable.api.block.propeller.BlockEntitySubLevelPropellerActor;
import dev.ryanhcode.sable.api.physics.force.QueuedForceGroup;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.api.physics.mass.MassData;
import dev.ryanhcode.sable.api.sublevel.ServerSubLevelContainer;
import dev.ryanhcode.sable.api.sublevel.SubLevelContainer;
import dev.ryanhcode.sable.companion.math.BoundingBox3ic;
import dev.ryanhcode.sable.physics.config.dimension_physics.DimensionPhysicsData;
import dev.ryanhcode.sable.platform.SableEventPlatform;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import dev.ryanhcode.sable.sublevel.plot.ServerLevelPlot;
import dev.ryanhcode.sable.sublevel.system.SubLevelPhysicsSystem;
import net.antopfr.advancedweather.config.AWCommonConfig;
import net.antopfr.advancedweather.weather.wind.WindField;
import net.antopfr.advancedweather.weather.wind.WindSample;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3d;
import org.joml.Vector3dc;

import java.util.Map;
import java.util.WeakHashMap;

public final class ContraptionWindCompat {

    private static final double DRAG_COEFF = 0.09;
    private static final double HULL_AREA_FACTOR = 0.15;
    private static final double SMOOTHING_SECONDS = 3.0;
    private static final double MAX_ALTITUDE_FACTOR = 1.3;

    private static final Vector3d VELOCITY = new Vector3d();
    private static final Vector3dc NO_SPIN = new Vector3d();
    private static final Map<ServerSubLevel, Vector3d> FELT_WIND = new WeakHashMap<>();

    public static void register() {
        SableEventPlatform.INSTANCE.onPhysicsTick(ContraptionWindCompat::onPhysicsTick);
    }

    private static void onPhysicsTick(SubLevelPhysicsSystem system, double timeStep) {
        if (!AWCommonConfig.get().windAffectsContraptions) return;
        double strength = AWCommonConfig.get().contraptionWindStrength;
        if (strength <= 0.0) return;

        ServerLevel level = system.getLevel();
        SubLevelContainer c = SubLevelContainer.getContainer(level);
        if (!(c instanceof ServerSubLevelContainer container)) return;

        if (WindField.baseIntensity(level) <= 0.01f) return;
        Vec3 prevailing = WindField.prevailingDirection(level, 0f);

        for (ServerSubLevel sub : container.getAllSubLevels()) {
            if (sub.isRemoved() || !isAerodynamic(sub)) continue;

            RigidBodyHandle handle = RigidBodyHandle.of(sub);
            if (!handle.isValid()) continue;

            MassData mass = sub.getMassTracker();
            if (mass.isInvalid()) continue;

            Vector3dc position = sub.logicalPose().position();
            Vector3d wind = feltWind(level, prevailing, sub, position, timeStep);
            double speed = wind.length();
            if (speed < 0.01) continue;

            handle.getLinearVelocity(VELOCITY);
            push(level, sub, mass, position, wind, speed, timeStep, strength);
        }
    }

    private static Vector3d feltWind(ServerLevel level, Vec3 prevailing, ServerSubLevel sub,
                                     Vector3dc position, double timeStep) {
        WindSample air = WindField.sample(level, prevailing, position.x(), position.y(), position.z(), 0f);
        double altitude = WindField.altitudeFactor(level, position.y());
        double speed = air.speedKmh() / 3.6 * Math.min(altitude, MAX_ALTITUDE_FACTOR) / altitude;

        Vector3d felt = FELT_WIND.computeIfAbsent(sub, s -> new Vector3d());
        double follow = 1.0 - Math.exp(-timeStep / SMOOTHING_SECONDS);
        felt.x += (air.direction().x * speed - felt.x) * follow;
        felt.z += (air.direction().z * speed - felt.z) * follow;
        return felt;
    }

    private static void push(ServerLevel level, ServerSubLevel sub, MassData mass, Vector3dc position,
                             Vector3d wind, double speed, double timeStep, double strength) {
        double towardsX = wind.x / speed;
        double towardsZ = wind.z / speed;
        double slack = 1.0 - (VELOCITY.x * towardsX + VELOCITY.z * towardsZ) / speed;
        if (slack <= 0.0) return;
        slack = Math.min(slack, 1.0);

        Vector3d localWind = sub.logicalPose().orientation()
                .transformInverse(new Vector3d(towardsX, 0.0, towardsZ));
        double pressure = DimensionPhysicsData.getAirPressure(level, position);
        double force = DRAG_COEFF * hullArea(sub, localWind) * speed * speed * slack * slack * pressure * strength;
        Vector3d impulse = localWind.mul(force * timeStep);

        QueuedForceGroup group = sub.getOrCreateQueuedForceGroup(AWForceGroups.WIND.get());
        group.getForceTotal().applyLinearAndAngularImpulse(impulse, NO_SPIN);

        if (sub.isTrackingIndividualQueuedForces()) {
            Vector3dc com = mass.getCenterOfMass();
            if (com != null) group.recordPointForce(new Vector3d(com), new Vector3d(impulse));
        }
    }

    private static boolean isAerodynamic(ServerSubLevel sub) {
        ServerLevelPlot plot = sub.getPlot();

        if (!plot.getLiftProviders().isEmpty()) return true;

        if (sub.getFloatingBlockController().needsTicking()) return true;

        for (BlockEntitySubLevelActor actor : plot.getBlockEntityActors()) {
            if (actor instanceof BlockEntitySubLevelPropellerActor) return true;
        }
        return false;
    }

    private static double hullArea(ServerSubLevel sub, Vector3d localWind) {
        BoundingBox3ic bounds = sub.getPlot().getBoundingBox();
        double sizeX = bounds.maxX() - bounds.minX() + 1;
        double sizeY = bounds.maxY() - bounds.minY() + 1;
        double sizeZ = bounds.maxZ() - bounds.minZ() + 1;
        double silhouette = Math.abs(localWind.x) * sizeY * sizeZ
                + Math.abs(localWind.y) * sizeX * sizeZ
                + Math.abs(localWind.z) * sizeX * sizeY;
        return silhouette * HULL_AREA_FACTOR;
    }
}
