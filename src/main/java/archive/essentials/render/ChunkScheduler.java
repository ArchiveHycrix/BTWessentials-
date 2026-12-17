package archive.essentials.render;

import java.util.List;
import net.minecraft.src.EntityLivingBase;
import net.minecraft.src.WorldRenderer;

public final class ChunkScheduler {
    private int turns;
    public boolean rebuild(List<WorldRenderer> queue, EntityLivingBase eye, boolean visibleOnly) {
        int selected = -1;
        double best = Double.POSITIVE_INFINITY;
        boolean oldestFirst = (++turns & 7) == 0;
        for (int i = 0; i < queue.size(); i++) {
            WorldRenderer section = queue.get(i);
            if (section == null || !section.needsUpdate) {
                queue.remove(i--);
                continue;
            }
            if (visibleOnly && !section.isInFrustum) continue;
            double score = section.distanceToEntitySquared(eye) + (section.isInFrustum ? 0 : 1e12);
            if (score < best) {
                best = score;
                selected = i;
                if (oldestFirst) break;
            }
        }
        if (selected < 0) return true;
        WorldRenderer next = queue.remove(selected);
        next.updateRenderer();
        // A rebuild can receive another dirty mark. Keep it if it was not already enqueued.
        if (next.needsUpdate && !queue.contains(next)) queue.add(next);
        return queue.isEmpty();
    }
}
