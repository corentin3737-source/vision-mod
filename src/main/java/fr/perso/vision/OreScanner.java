package fr.perso.vision;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;

/** Cherche les minerais autour du joueur, un chunk par tick pour eviter les lags. */
final class OreScanner {
    private static final int CHUNK_RADIUS = 3;   // 7 x 7 chunks
    private static final int MAX_BOXES = 800;    // les plus proches seulement

    private static final String[] FILTERS = {"tous", "rares (diamant, emeraude, debris)", "sans charbon ni cuivre"};

    private record Ore(BlockPos pos, int color) {
    }

    private int filter = 0;
    private int index = 0;
    private Object world = null;
    private final List<Ore> found = new ArrayList<>();
    private List<Ore> visible = List.of();

    void reset() {
        index = 0;
        found.clear();
        visible = List.of();
    }

    void nextFilter() {
        filter = (filter + 1) % FILTERS.length;
        reset();
    }

    String filterName() {
        return FILTERS[filter];
    }

    void tick(Minecraft client) {
        if (client.level == null || client.player == null) {
            reset();
            return;
        }
        if (world != client.level) {
            world = client.level;
            reset();
        }

        int side = CHUNK_RADIUS * 2 + 1;
        int chunkX = (client.player.getBlockX() >> 4) + (index % side) - CHUNK_RADIUS;
        int chunkZ = (client.player.getBlockZ() >> 4) + (index / side) - CHUNK_RADIUS;
        LevelChunk chunk = client.level.getChunkSource().getChunkNow(chunkX, chunkZ);
        if (chunk != null) {
            scan(chunk);
        }

        if (++index >= side * side) {
            BlockPos origin = client.player.blockPosition();
            found.sort(Comparator.comparingDouble((Ore ore) -> ore.pos().distSqr(origin)));
            visible = List.copyOf(found.subList(0, Math.min(MAX_BOXES, found.size())));
            found.clear();
            index = 0;
        }
    }

    private void scan(LevelChunk chunk) {
        LevelChunkSection[] sections = chunk.getSections();
        for (int i = 0; i < sections.length; i++) {
            LevelChunkSection section = sections[i];
            // Test rapide : on saute les sections sans aucun minerai.
            if (section.hasOnlyAir() || !section.maybeHas(state -> colorOf(state) != 0)) {
                continue;
            }
            int baseY = SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(i));
            for (int x = 0; x < 16; x++) {
                for (int y = 0; y < 16; y++) {
                    for (int z = 0; z < 16; z++) {
                        int color = colorOf(section.getBlockState(x, y, z));
                        if (color != 0) {
                            found.add(new Ore(new BlockPos(
                                    chunk.getPos().getMinBlockX() + x,
                                    baseY + y,
                                    chunk.getPos().getMinBlockZ() + z), color));
                        }
                    }
                }
            }
        }
    }

    /** Couleur ARGB du minerai, ou 0 si le bloc ne doit pas etre affiche. */
    private int colorOf(BlockState state) {
        if (state.is(BlockTags.DIAMOND_ORES)) return 0xFF30F0FF;
        if (state.is(BlockTags.EMERALD_ORES)) return 0xFF20E040;
        if (state.is(Blocks.ANCIENT_DEBRIS)) return 0xFFB060FF;
        if (filter == 1) return 0;

        if (state.is(BlockTags.GOLD_ORES)) return 0xFFFFD700;
        if (state.is(BlockTags.IRON_ORES)) return 0xFFE0A880;
        if (state.is(BlockTags.REDSTONE_ORES)) return 0xFFFF2020;
        if (state.is(BlockTags.LAPIS_ORES)) return 0xFF2050FF;
        if (state.is(Blocks.NETHER_QUARTZ_ORE)) return 0xFFF0F0F0;
        if (filter == 2) return 0;

        if (state.is(BlockTags.COAL_ORES)) return 0xFF606060;
        if (state.is(BlockTags.COPPER_ORES)) return 0xFFFF8040;
        return 0;
    }

    void draw() {
        for (Ore ore : visible) {
            Gizmos.cuboid(new AABB(ore.pos()), GizmoStyle.stroke(ore.color(), 2.0f)).setAlwaysOnTop();
        }
    }
}
