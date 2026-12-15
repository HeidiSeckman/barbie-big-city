package io.github.heidi.barbiebigcity.worldgen;

import io.github.heidi.barbiebigcity.block.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.Chunk;

import java.util.Random;

public class BarbieCityStructures {
    public static final int Y = 64;

    public static void set(Chunk c, int wx, int wy, int wz, BlockState s) {
        if ((wx >> 4) == c.getPos().x && (wz >> 4) == c.getPos().z && wy >= c.getBottomY() && wy < c.getTopY()) {
            c.setBlockState(new BlockPos(wx, wy, wz), s, false);
        }
    }

    public static void fill(Chunk c, int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        int minX = Math.max(Math.min(x1, x2), c.getPos().getStartX());
        int maxX = Math.min(Math.max(x1, x2), c.getPos().getEndX());
        int minZ = Math.max(Math.min(z1, z2), c.getPos().getStartZ());
        int maxZ = Math.min(Math.max(z1, z2), c.getPos().getEndZ());
        for (int x = minX; x <= maxX; x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = minZ; z <= maxZ; z++)
                    set(c, x, y, z, s);
    }

    public static void buildLushPalmTree(Chunk c, int x, int y, int z, Random rng) {
        int height = 9 + rng.nextInt(3), dirX = rng.nextBoolean() ? 1 : -1, lean = 0;
        for (int h = 0; h < height; h++) {
            if (h > 2 && h % 3 == 0) lean += dirX;
            set(c, x + lean, y + h, z, ModBlocks.PALM_LOG.getDefaultState());
        }
        int tx = x + lean, ty = y + height;
        fill(c, tx - 1, ty, z - 1, tx + 1, ty + 1, z + 1, ModBlocks.PALM_LEAVES.getDefaultState());
        set(c, tx + 1, ty - 1, z, Blocks.BROWN_CONCRETE.getDefaultState());
        set(c, tx - 1, ty - 1, z, Blocks.BROWN_CONCRETE.getDefaultState());
        int[][] dirs = {{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}};
        for (int[] d : dirs) {
            for (int r = 1; r <= 4; r++) {
                set(c, tx + d[0] * r, ty + (r <= 2 ? 1 : (r == 3 ? 0 : -1)), z + d[1] * r, ModBlocks.PALM_LEAVES.getDefaultState());
            }
        }
    }

    public static void buildTaperedLuxuryYacht(Chunk c, int ox, int oy, int oz) {
        for (int z = 0; z < 40; z++) {
            int halfW = z < 9 ? (z / 2 + 1) : (z > 34 ? (40 - z) : 5);
            fill(c, ox - halfW, oy, oz + z, ox + halfW, oy + 2, oz + z, Blocks.WHITE_CONCRETE.getDefaultState());
            fill(c, ox - halfW, oy + 2, oz + z, ox + halfW, oy + 2, oz + z, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());
            if (halfW > 1) fill(c, ox - halfW + 1, oy + 3, oz + z, ox + halfW - 1, oy + 3, oz + z, ModBlocks.PALM_PLANKS.getDefaultState());
        }
        fill(c, ox - 4, oy + 4, oz + 11, ox + 4, oy + 7, oz + 31, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(c, ox - 4, oy + 5, oz + 13, ox + 4, oy + 6, oz + 29, Blocks.SEA_LANTERN.getDefaultState());
        fill(c, ox - 3, oy + 8, oz + 14, ox + 3, oy + 10, oz + 26, Blocks.WHITE_CONCRETE.getDefaultState());
        fill(c, ox - 1, oy + 11, oz + 18, ox + 1, oy + 14, oz + 22, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
    }

    public static void buildSkyscraperOrMall(Chunk c, int ox, int oz, Random rng) {
        int style = rng.nextInt(4), w = 13 + rng.nextInt(3), d = 13 + rng.nextInt(3);
        int floors = (style == 0) ? 2 : (4 + rng.nextInt(6));
        BlockState primary = switch (style) {
            case 0 -> ModBlocks.PASTEL_PINK_MARBLE.getDefaultState();
            case 1 -> ModBlocks.HOT_PINK_CONCRETE.getDefaultState();
            case 2 -> Blocks.WHITE_CONCRETE.getDefaultState();
            default -> ModBlocks.ROSE_GOLD_TRIM.getDefaultState();
        };
        BlockState glass = (style % 2 == 0) ? Blocks.PINK_STAINED_GLASS.getDefaultState() : Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState();
        for (int f = 0; f < floors; f++) {
            int y0 = Y + 1 + f * 5;
            fill(c, ox, y0, oz, ox + w, y0, oz + d, primary);
            fill(c, ox, y0 + 1, oz, ox + w, y0 + 4, oz + d, glass);
            fill(c, ox + 1, y0 + 1, oz + 1, ox + w - 1, y0 + 4, oz + d - 1, Blocks.AIR.getDefaultState());
            for (int py = 1; py <= 4; py++) {
                set(c, ox, y0 + py, oz, primary);
                set(c, ox + w, y0 + py, oz, primary);
                set(c, ox, y0 + py, oz + d, primary);
                set(c, ox + w, y0 + py, oz + d, primary);
            }
            // Bright City Lights inside every floor so downtown glows at night!
            set(c, ox + w / 2, y0 + 4, oz + d / 2, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
            set(c, ox + 2, y0 + 4, oz + 2, Blocks.SEA_LANTERN.getDefaultState());
            fill(c, ox + 2, y0 + 1, oz + 2, ox + 4, y0 + 1, oz + 3, Blocks.PINK_WOOL.getDefaultState());
            fill(c, ox + w - 4, y0 + 1, oz + d - 3, ox + w - 2, y0 + 1, oz + d - 2, Blocks.QUARTZ_BLOCK.getDefaultState());
        }
        int topY = Y + 1 + floors * 5;
        fill(c, ox, topY, oz, ox + w, topY, oz + d, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        fill(c, ox, Y + 1, oz + d / 2 - 1, ox, Y + 3, oz + d / 2 + 1, Blocks.AIR.getDefaultState());
        fill(c, ox + w, Y + 1, oz + d / 2 - 1, ox + w, Y + 3, oz + d / 2 + 1, Blocks.AIR.getDefaultState());
    }

    public static void buildCutePicketNeighborhoodHouse(Chunk c, int ox, int oz, Random rng) {
        // White Picket Fence around Yard + Sidewalk Path + Curbside Mailbox + Palm Tree
        for (int i = 0; i <= 15; i++) {
            if (i < 6 || i > 9) set(c, ox, Y + 1, oz + i, Blocks.BIRCH_FENCE.getDefaultState());
            set(c, ox + 15, Y + 1, oz + i, Blocks.BIRCH_FENCE.getDefaultState());
            set(c, ox + i, Y + 1, oz, Blocks.BIRCH_FENCE.getDefaultState());
            set(c, ox + i, Y + 1, oz + 15, Blocks.BIRCH_FENCE.getDefaultState());
        }
        // Front Sidewalk & Mailbox
        fill(c, ox, Y, oz + 7, ox + 3, Y, oz + 8, ModBlocks.PINK_SIDEWALK.getDefaultState());
        set(c, ox - 1, Y + 1, oz + 6, Blocks.BIRCH_FENCE.getDefaultState());
        set(c, ox - 1, Y + 2, oz + 6, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());

        // Cute 2-Story Pastel House
        BlockState wall = rng.nextBoolean() ? ModBlocks.PASTEL_PINK_MARBLE.getDefaultState() : Blocks.WHITE_CONCRETE.getDefaultState();
        fill(c, ox + 3, Y + 1, oz + 3, ox + 12, Y + 7, oz + 12, wall);
        fill(c, ox + 4, Y + 2, oz + 4, ox + 11, Y + 6, oz + 11, Blocks.AIR.getDefaultState());
        fill(c, ox + 2, Y + 8, oz + 2, ox + 13, Y + 8, oz + 13, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());
        fill(c, ox + 3, Y + 2, oz + 7, ox + 3, Y + 3, oz + 8, Blocks.AIR.getDefaultState());
        fill(c, ox + 3, Y + 2, oz + 4, ox + 3, Y + 3, oz + 5, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(c, ox + 3, Y + 2, oz + 10, ox + 3, Y + 3, oz + 11, Blocks.PINK_STAINED_GLASS.getDefaultState());
        set(c, ox + 7, Y + 6, oz + 7, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        set(c, ox + 10, Y + 2, oz + 10, Blocks.PINK_BED.getDefaultState());
        buildLushPalmTree(c, ox + 13, Y + 1, oz + 2, rng);
    }

    public static void buildParisHiltonGatedMansion(Chunk c, int ox, int oz, Random rng) {
        // Grand Archway Entry with Actual Iron/Rose-Gold Gates + Driveway + Curbside Mailbox
        for (int z = 0; z < 36; z++) {
            boolean driveway = (z >= 14 && z <= 20);
            for (int h = 1; h <= 7; h++) {
                if (!driveway || h >= 6) {
                    set(c, ox, Y + h, oz + z, h >= 6 ? ModBlocks.ROSE_GOLD_TRIM.getDefaultState() : ModBlocks.GATED_WALL_PILLAR.getDefaultState());
                } else if (h <= 4) {
                    set(c, ox, Y + h, oz + z, Blocks.IRON_BARS.getDefaultState());
                }
            }
        }
        // Paved Pink Driveway & Luxury Mailbox
        fill(c, ox - 2, Y, oz + 14, ox + 6, Y, oz + 20, ModBlocks.PINK_SIDEWALK.getDefaultState());
        set(c, ox - 2, Y + 1, oz + 13, ModBlocks.GATED_WALL_PILLAR.getDefaultState());
        set(c, ox - 2, Y + 2, oz + 13, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());

        // Giant Paris Hilton Mega-Mansion
        fill(c, ox + 6, Y + 1, oz + 4, ox + 24, Y + 13, oz + 30, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(c, ox + 7, Y + 2, oz + 5, ox + 23, Y + 12, oz + 29, Blocks.AIR.getDefaultState());
        fill(c, ox + 7, Y + 7, oz + 5, ox + 23, Y + 7, oz + 29, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(c, ox + 5, Y + 13, oz + 3, ox + 25, Y + 13, oz + 31, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());
        fill(c, ox + 6, Y + 2, oz + 16, ox + 6, Y + 4, oz + 18, Blocks.AIR.getDefaultState());
        fill(c, ox + 6, Y + 2, oz + 7, ox + 6, Y + 4, oz + 14, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(c, ox + 6, Y + 8, oz + 7, ox + 6, Y + 11, oz + 27, Blocks.PINK_STAINED_GLASS.getDefaultState());
        set(c, ox + 15, Y + 6, oz + 17, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        set(c, ox + 15, Y + 12, oz + 17, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        fill(c, ox + 10, Y + 2, oz + 24, ox + 14, Y + 2, oz + 27, Blocks.PINK_WOOL.getDefaultState());
        set(c, ox + 20, Y + 8, oz + 25, Blocks.PINK_BED.getDefaultState());

        // Giant Glowing In-Ground Pool + Palm Trees
        fill(c, ox + 25, Y, oz + 5, ox + 35, Y, oz + 29, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(c, ox + 26, Y - 3, oz + 7, ox + 34, Y - 3, oz + 27, ModBlocks.POOL_TILE.getDefaultState());
        fill(c, ox + 26, Y - 2, oz + 7, ox + 34, Y, oz + 27, Blocks.WATER.getDefaultState());
        buildLushPalmTree(c, ox + 34, Y + 1, oz + 6, rng);
        buildLushPalmTree(c, ox + 34, Y + 1, oz + 28, rng);
    }
}
