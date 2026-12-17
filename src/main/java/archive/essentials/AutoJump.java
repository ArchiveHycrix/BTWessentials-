package archive.essentials;

import net.minecraft.src.AxisAlignedBB;
import net.minecraft.src.EntityPlayerSP;
import net.minecraft.src.Minecraft;

public final class AutoJump {
    private boolean attempted;
    public boolean request(EntityPlayerSP player) {
        var input = player.movementInput;
        if (!Settings.CLIENT.on(Settings.Option.JUMP) || Minecraft.getMinecraft().currentScreen != null ||
            !player.onGround || input.jump || input.sneak || player.isSneaking() || player.isInWater() ||
            player.handleLavaMovement() || player.isOnLadder() || player.isRiding() ||
            player.capabilities.isFlying || !player.canJump()) {
            attempted = false;
            return false;
        }
        double length = Math.hypot(input.moveForward, input.moveStrafe);
        if (length < 0.01) { attempted = false; return false; }
        double yaw = Math.toRadians(player.rotationYaw);
        double dx = (input.moveStrafe * Math.cos(yaw) - input.moveForward * Math.sin(yaw)) / length;
        double dz = (input.moveForward * Math.cos(yaw) + input.moveStrafe * Math.sin(yaw)) / length;
        boolean possible = canLand(player, dx, dz);
        boolean start = possible && !attempted;
        attempted = possible;
        return start;
    }
    private static boolean canLand(EntityPlayerSP p, double dx, double dz) {
        var world = p.worldObj;
        var body = p.boundingBox;
        double feet = body.minY;
        var probe = body.getOffsetBoundingBox(dx * 0.38, 0, dz * 0.38);
        double top = feet;
        for (Object entry : world.getCollidingBlockBounds(probe)) {
            var obstacle = (AxisAlignedBB)entry;
            if (obstacle.maxY > top) top = obstacle.maxY;
        }
        double rise = top - feet;
        if (rise <= Math.max(0.6, p.stepHeight) || rise > 1.001) return false;
        // A full one-block jump peaks a little above 1.2 blocks. Test both lift and travel.
        if (!world.getCollidingBoundingBoxes(p, body.addCoord(0, 1.25, 0)).isEmpty()) return false;
        var raised = body.getOffsetBoundingBox(0, rise + 0.001, 0);
        if (!world.getCollidingBoundingBoxes(p, raised.addCoord(dx * 0.90, 1.25 - rise, dz * 0.90)).isEmpty()) return false;
        // Require ground under the landing center and the likely run-out before a drop.
        for (double distance : p.isSprinting() ? SPRINT_PROBES : WALK_PROBES) {
            double x = p.posX + dx * distance, z = p.posZ + dz * distance;
            var support = AxisAlignedBB.getAABBPool().getAABB(x-0.09, feet-0.08, z-0.09, x+0.09, top+0.002, z+0.09);
            boolean supported = false;
            for (Object entry : world.getCollidingBlockBounds(support)) {
                var box = (AxisAlignedBB)entry;
                if (box.maxY >= (distance == 0.9 ? top - 0.05 : feet - 0.05)) supported = true;
            }
            if (!supported) return false;
        }
        return true;
    }
    private static final double[] WALK_PROBES = {0.9, 1.35};
    private static final double[] SPRINT_PROBES = {0.9, 1.35, 1.85};
}
