package de.instantcrystal;

import net.minecraft.core.BlockPos;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Warteschlange fuer gesetzte Kristalle.
 *
 * Gegen Lag:
 *  - MIN_INTERVAL_MS: Mindestabstand zwischen zwei Schlaegen (ca. 2 Ticks).
 *    Aendere diesen Wert, wenn es noch laggt (hoeher) oder zu langsam ist (niedriger).
 *  - MAX_QUEUE: hoechstens so viele Kristalle warten gleichzeitig.
 *  - Kristalle, die nicht in TIMEOUT_MS drankamen, werden verworfen.
 */
public final class PlacedCrystal {
    private static final long TIMEOUT_MS = 1500L;
    private static final long MIN_INTERVAL_MS = 90L;
    private static final int MAX_QUEUE = 12;

    // Position -> Zeitpunkt des Setzens (Reihenfolge = Setz-Reihenfolge)
    private static final Map<BlockPos, Long> QUEUE = new LinkedHashMap<>();
    private static long lastAttack = 0L;

    private PlacedCrystal() {
    }

    public static void remember(BlockPos crystalPos) {
        BlockPos pos = crystalPos.immutable();
        QUEUE.remove(pos); // Position neu hinten anstellen
        QUEUE.put(pos, System.currentTimeMillis());
        while (QUEUE.size() > MAX_QUEUE) {
            Iterator<BlockPos> it = QUEUE.keySet().iterator();
            it.next();
            it.remove(); // aeltesten verwerfen
        }
    }

    public static boolean take(BlockPos crystalPos) {
        if (QUEUE.isEmpty()) {
            return false;
        }
        long now = System.currentTimeMillis();

        // Abgelaufene Eintraege entfernen
        QUEUE.values().removeIf(t -> now - t > TIMEOUT_MS);

        Long placedAt = QUEUE.get(crystalPos);
        if (placedAt == null) {
            return false;
        }
        if (now - lastAttack < MIN_INTERVAL_MS) {
            return false; // noch zu frueh, bleibt in der Schlange
        }
        QUEUE.remove(crystalPos);
        lastAttack = now;
        return true;
    }
}
