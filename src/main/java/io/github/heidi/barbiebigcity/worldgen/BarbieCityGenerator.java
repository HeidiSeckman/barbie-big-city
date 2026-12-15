package io.github.heidi.barbiebigcity.worldgen;

import io.github.heidi.barbiebigcity.block.ModBlocks;
import io.github.heidi.barbiebigcity.entity.BarbieCitizenEntity;
import io.github.heidi.barbiebigcity.entity.ModEntities;
import io.github.heidi.barbiebigcity.entity.PinkConvertibleEntity;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.*;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.SignText;
import net.minecraft.block.enums.DoorHinge;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameRules;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class BarbieCityGenerator {
    private static final Set<String> BUILT_WORLDS = new HashSet<>();
    private static final Set<Long> POPULATED_CHUNKS = new HashSet<>();
    private static final int Y = 64;

    public static void register() {
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayerEntity player = handler.getPlayer();
            ServerWorld world = player.getServerWorld();
            world.getGameRules().get(GameRules.DO_MOB_SPAWNING).set(false, server);
            world.getGameRules().get(GameRules.DO_WEATHER_CYCLE).set(false, server);
            world.getGameRules().get(GameRules.DO_DAYLIGHT_CYCLE).set(false, server);
            world.setTimeOfDay(18000);
            world.setWeather(6000, 0, false, false);
            world.setSpawnPos(new BlockPos(0, Y + 1, 15), 0.0f);

            String key = world.getServer().getSaveProperties().getLevelName();
            if (BUILT_WORLDS.add(key)) {
                POPULATED_CHUNKS.clear();
                buildFullWorld(world);
            }
            player.teleport(world, 0.5, Y + 1.2, 15.5, -90.0f, 0.0f);
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (world.getRegistryKey() != ServerWorld.OVERWORLD) return;
            if (world.getTime() % 200 == 0) world.setTimeOfDay(18000);
            if (world.getTime() % 10 != 0) return;

            for (ServerPlayerEntity p : world.getPlayers()) {
                int pcx = p.getChunkPos().x, pcz = p.getChunkPos().z;
                for (int dx = -8; dx <= 8; dx++) {
                    for (int dz = -8; dz <= 8; dz++) {
                        int cx = pcx + dx, cz = pcz + dz;
                        int sx = cx << 4, sz = cz << 4;
                        if (sx < -64 || sx > 330 || sz < -244 || sz > 244) continue;
                        long key = (((long) cx) << 32) | (cz & 0xffffffffL);
                        if (world.isChunkLoaded(cx, cz) && POPULATED_CHUNKS.add(key)) {
                            // Beach strollers when beach chunks load
                            if (sx >= -64 && sx <= -50 && Math.floorMod(cz, 2) == 0) {
                                BarbieCitizenEntity b = new BarbieCitizenEntity(ModEntities.BARBIE_CITIZEN, world);
                                b.refreshPositionAndAngles(sx + 6.5, Y + 1.0, sz + 6.5, world.random.nextFloat() * 360f, 0);
                                b.setPersistent();
                                world.spawnEntity(b);
                            }
                            // Home-tethered 3-person family for ~1 in 5 neighborhood chunks
                            else if (sx >= 80 && sx <= 250 && Math.floorMod(cx * 3 + cz * 5, 5) == 0) {
                                for (int wx = sx + 2; wx < sx + 14; wx += 4) {
                                    for (int wz = sz + 2; wz < sz + 14; wz += 4) {
                                        if (world.getBlockState(new BlockPos(wx, Y, wz)).isOf(ModBlocks.PINK_SIDEWALK)
                                                && world.getBlockState(new BlockPos(wx, Y + 1, wz)).isAir()) {
                                            BlockPos home = new BlockPos(wx, Y + 1, wz);
                                            for (int m = 0; m < 3; m++) {
                                                BarbieCitizenEntity fam = new BarbieCitizenEntity(ModEntities.BARBIE_CITIZEN, world);
                                                fam.setHomePos(home);
                                                fam.refreshPositionAndAngles(wx + 0.5, Y + 1.0, wz + 0.5, world.random.nextFloat() * 360f, 0);
                                                fam.setPersistent();
                                                world.spawnEntity(fam);
                                            }
                                            wx = sx + 99;
                                            break;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        });
    }

    private static void set(ServerWorld w, int x, int y, int z, BlockState s) {
        w.setBlockState(new BlockPos(x, y, z), s, 2);
    }

    private static void fill(ServerWorld w, int x1, int y1, int z1, int x2, int y2, int z2, BlockState s) {
        for (int x = Math.min(x1, x2); x <= Math.max(x1, x2); x++)
            for (int y = Math.min(y1, y2); y <= Math.max(y1, y2); y++)
                for (int z = Math.min(z1, z2); z <= Math.max(z1, z2); z++)
                    set(w, x, y, z, s);
    }

    private static void buildFullWorld(ServerWorld w) {
        fill(w, -140, Y - 5, -250, 340, Y - 1, 250, Blocks.STONE.getDefaultState());
        fill(w, -140, Y + 1, -250, 340, Y + 75, 250, Blocks.AIR.getDefaultState());

        fill(w, -140, Y - 4, -250, -65, Y - 4, 250, Blocks.SAND.getDefaultState());
        fill(w, -140, Y - 3, -250, -65, Y, 250, Blocks.WATER.getDefaultState());
        buildYacht(w, -105, Y, -140);
        buildYacht(w, -95, Y, -45);
        buildYacht(w, -110, Y, 40);
        buildYacht(w, -95, Y, 130);

        fill(w, -64, Y, -250, -53, Y, 250, Blocks.SAND.getDefaultState());
        fill(w, -52, Y, -250, -49, Y, 250, ModBlocks.PALM_PLANKS.getDefaultState());
        fill(w, -48, Y, -250, 336, Y, 250, Blocks.GRASS_BLOCK.getDefaultState());
        for (int z = -244; z <= 244; z++) {
            int modZ = Math.floorMod(z, 42);
            boolean beachArch = (modZ >= 2 && modZ <= 8);
            if (!beachArch) set(w, -49, Y + 1, z, Blocks.BIRCH_FENCE.getDefaultState());
            else if (modZ == 2 || modZ == 8) {
                for (int h = 1; h <= 5; h++) set(w, -49, Y + h, z, ModBlocks.GATED_WALL_PILLAR.getDefaultState());
                fill(w, -49, Y + 5, z - (modZ == 8 ? 6 : 0), -49, Y + 5, z, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());
            }
            if (Math.abs(z) % 16 == 0) buildPalm(w, -58, Y + 1, z);
        }

        fill(w, -64, Y, -248, 338, Y + 28, -246, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(w, -64, Y + 29, -248, 338, Y + 29, -246, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        fill(w, -64, Y, 246, 338, Y + 28, 248, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(w, -64, Y + 29, 246, 338, Y + 29, 248, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        fill(w, 336, Y, -248, 338, Y + 28, 248, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(w, 336, Y + 29, -248, 338, Y + 29, 248, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());

        int[] roadX = {-48, -6, 36, 78, 120, 162, 204, 246};
        int[] roadZ = {-210, -168, -126, -84, -42, 0, 42, 84, 126, 168, 210};
        for (int rx : roadX) buildRoadNS(w, rx, -245, 245);
        for (int rz : roadZ) buildRoadEW(w, -48, 256, rz);
        for (int rx : roadX) for (int rz : roadZ) placeCornerStreetSign(w, rx, rz);

        Random rng = new Random(20261215L);

        for (int bx : new int[]{-36, 6, 48}) {
            for (int bz : new int[]{-114, -72, -30, 12, 54, 96}) {
                buildTower(w, bx, bz, rng);
                buildTower(w, bx + 16, bz, rng);
                buildTower(w, bx, bz + 16, rng);
                buildTower(w, bx + 16, bz + 16, rng);
            }
        }

        for (int bx : new int[]{-36, 6, 48, 90, 132, 174, 216}) {
            for (int bz : new int[]{-240, -198, -156, -114, -72, -30, 12, 54, 96, 138, 180, 222}) {
                if (bx >= -36 && bx <= 48 && bz >= -114 && bz <= 96) continue;
                buildLuxuryPoolHouse(w, bx + 1, bz + 1, rng);
                buildLuxuryPoolHouse(w, bx + 17, bz + 1, rng);
                if (bz < 222) {
                    buildLuxuryPoolHouse(w, bx + 1, bz + 17, rng);
                    buildLuxuryPoolHouse(w, bx + 17, bz + 17, rng);
                }
            }
        }

        for (int z = -246; z <= 246; z++) {
            for (int h = 1; h <= 8; h++) {
                set(w, 258, Y + h, z, h >= 7 ? ModBlocks.ROSE_GOLD_TRIM.getDefaultState() : ModBlocks.GATED_WALL_PILLAR.getDefaultState());
            }
        }
        int[] mStarts = {-196, -110, -24, 62, 148};
        for (int i = 0; i < mStarts.length; i++) {
            int mz = mStarts[i];
            buildParisMansion(w, 258, mz, rng);
            if (i < mStarts.length - 1) {
                int gapZ = mz + 74;
                fill(w, 259, Y + 1, gapZ + 5, 334, Y + 6, gapZ + 6, ModBlocks.GATED_WALL_PILLAR.getDefaultState());
                fill(w, 260, Y, gapZ, 282, Y, gapZ + 4, Blocks.COBBLESTONE.getDefaultState());
                PinkConvertibleEntity car = new PinkConvertibleEntity(ModEntities.PINK_CONVERTIBLE, w);
                car.refreshPositionAndAngles(268.0, Y + 1.0, gapZ + 2.0, 90.0f, 0.0f);
                w.spawnEntity(car);
            }
        }
        buildLuxuryBasketballCourt(w, 266, -242);
        buildLuxuryHelipad(w, 266, 224);

        for (int rx : new int[]{-48, -6, 36, 78}) {
            for (int z = -110; z <= 95; z += 18) {
                for (int k = 0; k < 2; k++) {
                    BarbieCitizenEntity c = new BarbieCitizenEntity(ModEntities.BARBIE_CITIZEN, w);
                    c.refreshPositionAndAngles(rx + (k == 0 ? 0.5 : 10.5), Y + 1.0, z + 0.5, rng.nextFloat() * 360f, 0);
                    c.setPersistent();
                    w.spawnEntity(c);
                }
            }
            PinkConvertibleEntity car = new PinkConvertibleEntity(ModEntities.PINK_CONVERTIBLE, w);
            car.refreshPositionAndAngles(rx + 3.5, Y + 1.0, 12.5, 0.0f, 0.0f);
            w.spawnEntity(car);
        }
        for (int bx : new int[]{-36, 6, 48}) {
            for (int bz : new int[]{-114, -30, 54}) {
                BarbieCitizenEntity shopper = new BarbieCitizenEntity(ModEntities.BARBIE_CITIZEN, w);
                shopper.refreshPositionAndAngles(bx + 6.5, Y + 1.0, bz + 6.5, rng.nextFloat() * 360f, 0);
                shopper.setPersistent();
                w.spawnEntity(shopper);
            }
        }
        for (int z = -210; z <= 210; z += 18) {
            BarbieCitizenEntity b = new BarbieCitizenEntity(ModEntities.BARBIE_CITIZEN, w);
            b.refreshPositionAndAngles((z % 36 == 0 ? -55.5 : -50.5), Y + 1.0, z + 0.5, rng.nextFloat() * 360f, 0);
            b.setPersistent();
            w.spawnEntity(b);
        }
        int houseCounter = 0;
        for (int bx : new int[]{-36, 6, 48, 90, 132, 174, 216}) {
            for (int bz : new int[]{-240, -198, -156, -114, -72, -30, 12, 54, 96, 138, 180, 222}) {
                if (bx >= -36 && bx <= 48 && bz >= -114 && bz <= 96) continue;
                houseCounter++;
                if (houseCounter % 5 == 0) {
                    BlockPos home = new BlockPos(bx + 5, Y + 1, bz + 6);
                    for (int m = 0; m < 3; m++) {
                        BarbieCitizenEntity fam = new BarbieCitizenEntity(ModEntities.BARBIE_CITIZEN, w);
                        fam.setHomePos(home);
                        fam.refreshPositionAndAngles(bx + 4.5 + m, Y + 1.0, bz + 5.5, rng.nextFloat() * 360f, 0);
                        fam.setPersistent();
                        w.spawnEntity(fam);
                    }
                }
            }
        }
        for (int mz : new int[]{-196, -24, 148}) {
            BlockPos mansionHome = new BlockPos(275, Y + 1, mz + 35);
            for (int m = 0; m < 3; m++) {
                BarbieCitizenEntity vip = new BarbieCitizenEntity(ModEntities.BARBIE_CITIZEN, w);
                vip.setHomePos(mansionHome);
                vip.refreshPositionAndAngles(274.5 + m * 2, Y + 1.0, mz + 35.5, rng.nextFloat() * 360f, 0);
                vip.setPersistent();
                w.spawnEntity(vip);
            }
        }
    }

    private static void placeDoubleOpenDoors(ServerWorld w, int x, int y, int z1, int z2, Direction facing) {
        BlockState leftLow = Blocks.BIRCH_DOOR.getDefaultState()
                .with(DoorBlock.FACING, facing)
                .with(DoorBlock.HINGE, DoorHinge.LEFT)
                .with(DoorBlock.OPEN, true)
                .with(DoorBlock.HALF, DoubleBlockHalf.LOWER);
        BlockState rightLow = leftLow.with(DoorBlock.HINGE, DoorHinge.RIGHT);
        set(w, x, y, z1, leftLow);
        set(w, x, y + 1, z1, leftLow.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
        set(w, x, y, z2, rightLow);
        set(w, x, y + 1, z2, rightLow.with(DoorBlock.HALF, DoubleBlockHalf.UPPER));
    }

    private static void placeStreetLamp(ServerWorld w, int x, int z, int armDirX, int armDirZ) {
        for (int h = 1; h <= 5; h++) set(w, x, Y + h, z, Blocks.IRON_BARS.getDefaultState());
        set(w, x + armDirX, Y + 5, z + armDirZ, Blocks.IRON_BARS.getDefaultState());
        set(w, x + armDirX, Y + 4, z + armDirZ, Blocks.LANTERN.getDefaultState().with(LanternBlock.HANGING, true));
    }

    private static void placeCornerStreetSign(ServerWorld w, int rx, int rz) {
        for (int h = 1; h <= 4; h++) set(w, rx, Y + h, rz, ModBlocks.GATED_WALL_PILLAR.getDefaultState());
        set(w, rx, Y + 5, rz, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        set(w, rx + 1, Y + 4, rz, Blocks.BIRCH_WALL_SIGN.getDefaultState().with(WallSignBlock.FACING, Direction.EAST));
        if (w.getBlockEntity(new BlockPos(rx + 1, Y + 4, rz)) instanceof SignBlockEntity sign) {
            String ns = (rx < 90) ? "BARBIE BLVD" : (rx < 240 ? "PALM AVE" : "RODEO DR");
            String ew = (Math.abs(rz) < 50) ? "OCEAN WAY" : "SUNSET ST";
            sign.setText(new SignText().withMessage(0, Text.literal("★ " + ns + " ★")).withMessage(1, Text.literal("CORNER " + ew)), true);
        }
    }

    private static void buildRoadNS(ServerWorld w, int x0, int z1, int z2) {
        for (int z = z1; z <= z2; z++) {
            set(w, x0, Y, z, ModBlocks.PINK_SIDEWALK.getDefaultState());
            set(w, x0 + 10, Y, z, ModBlocks.PINK_SIDEWALK.getDefaultState());
            set(w, x0 + 1, Y, z, Blocks.YELLOW_CONCRETE.getDefaultState());
            set(w, x0 + 9, Y, z, Blocks.YELLOW_CONCRETE.getDefaultState());
            for (int dx = 2; dx <= 8; dx++) {
                boolean center = (dx == 5 && Math.abs(z) % 4 < 2);
                set(w, x0 + dx, Y, z, center ? Blocks.WHITE_CONCRETE.getDefaultState() : ModBlocks.CITY_ASPHALT.getDefaultState());
            }
            int modZ = Math.floorMod(z, 42);
            if (modZ == 16 || modZ == 34) {
                placeStreetLamp(w, x0, z, 1, 0);
                if (x0 != 246) placeStreetLamp(w, x0 + 10, z, -1, 0);
            }
        }
    }

    private static void buildRoadEW(ServerWorld w, int x1, int x2, int z0) {
        for (int x = x1; x <= x2; x++) {
            set(w, x, Y, z0, ModBlocks.PINK_SIDEWALK.getDefaultState());
            set(w, x, Y, z0 + 10, ModBlocks.PINK_SIDEWALK.getDefaultState());
            set(w, x, Y, z0 + 1, Blocks.YELLOW_CONCRETE.getDefaultState());
            set(w, x, Y, z0 + 9, Blocks.YELLOW_CONCRETE.getDefaultState());
            for (int dz = 2; dz <= 8; dz++) {
                boolean center = (dz == 5 && Math.abs(x) % 4 < 2);
                set(w, x, Y, z0 + dz, center ? Blocks.WHITE_CONCRETE.getDefaultState() : ModBlocks.CITY_ASPHALT.getDefaultState());
            }
            int modX = Math.floorMod(x + 48, 42);
            if (modX == 16 || modX == 34) {
                placeStreetLamp(w, x, z0, 0, 1);
                placeStreetLamp(w, x, z0 + 10, 0, -1);
            }
        }
    }

    private static void buildPalm(ServerWorld w, int x, int y, int z) {
        int lean = 0;
        for (int h = 0; h < 9; h++) {
            if (h > 2 && h % 3 == 0) lean++;
            set(w, x + lean, y + h, z, ModBlocks.PALM_LOG.getDefaultState());
        }
        int tx = x + lean, ty = y + 9;
        fill(w, tx - 1, ty, z - 1, tx + 1, ty + 1, z + 1, ModBlocks.PALM_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true));
        set(w, tx + 1, ty - 1, z, Blocks.BROWN_CONCRETE.getDefaultState());
        for (int[] d : new int[][]{{1,0},{-1,0},{0,1},{0,-1},{1,1},{1,-1},{-1,1},{-1,-1}}) {
            for (int r = 1; r <= 4; r++) set(w, tx + d[0] * r, ty + (r <= 2 ? 1 : (r == 3 ? 0 : -1)), z + d[1] * r, ModBlocks.PALM_LEAVES.getDefaultState().with(LeavesBlock.PERSISTENT, true));
        }
    }

    private static void buildYacht(ServerWorld w, int ox, int oy, int oz) {
        for (int z = 0; z < 42; z++) {
            int hw = z < 9 ? (z / 2 + 1) : (z > 36 ? (42 - z) : 5);
            fill(w, ox - hw, oy, oz + z, ox + hw, oy + 2, oz + z, Blocks.WHITE_CONCRETE.getDefaultState());
            fill(w, ox - hw, oy + 2, oz + z, ox + hw, oy + 2, oz + z, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());
            if (hw > 1) fill(w, ox - hw + 1, oy + 3, oz + z, ox + hw - 1, oy + 3, oz + z, ModBlocks.PALM_PLANKS.getDefaultState());
        }
        fill(w, ox - 4, oy + 4, oz + 11, ox + 4, oy + 7, oz + 32, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(w, ox - 4, oy + 5, oz + 13, ox + 4, oy + 6, oz + 30, Blocks.SEA_LANTERN.getDefaultState());
        fill(w, ox - 3, oy + 8, oz + 14, ox + 3, oy + 10, oz + 27, Blocks.WHITE_CONCRETE.getDefaultState());
        fill(w, ox - 1, oy + 11, oz + 18, ox + 1, oy + 14, oz + 22, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
    }

    private static void buildTower(ServerWorld w, int ox, int oz, Random rng) {
        fill(w, ox - 1, Y, oz - 1, ox + 14, Y, oz + 14, ModBlocks.PINK_SIDEWALK.getDefaultState());
        int style = rng.nextInt(4), floors = (style == 0) ? 2 : (4 + rng.nextInt(5));
        BlockState primary = switch (style) {
            case 0 -> ModBlocks.PASTEL_PINK_MARBLE.getDefaultState();
            case 1 -> ModBlocks.HOT_PINK_CONCRETE.getDefaultState();
            case 2 -> Blocks.WHITE_CONCRETE.getDefaultState();
            default -> ModBlocks.ROSE_GOLD_TRIM.getDefaultState();
        };
        BlockState glass = (style % 2 == 0) ? Blocks.PINK_STAINED_GLASS.getDefaultState() : Blocks.LIGHT_BLUE_STAINED_GLASS.getDefaultState();
        for (int f = 0; f < floors; f++) {
            int y0 = Y + 1 + f * 5;
            fill(w, ox, y0, oz, ox + 13, y0, oz + 13, primary);
            fill(w, ox, y0 + 1, oz, ox + 13, y0 + 4, oz + 13, glass);
            fill(w, ox + 1, y0 + 1, oz + 1, ox + 12, y0 + 4, oz + 12, Blocks.AIR.getDefaultState());
            for (int py = 1; py <= 4; py++) {
                set(w, ox, y0 + py, oz, primary); set(w, ox + 13, y0 + py, oz, primary);
                set(w, ox, y0 + py, oz + 13, primary); set(w, ox + 13, y0 + py, oz + 13, primary);
            }
            set(w, ox + 6, y0 + 4, oz + 6, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
            set(w, ox + 2, y0 + 4, oz + 2, Blocks.SEA_LANTERN.getDefaultState());
            fill(w, ox + 2, y0 + 1, oz + 2, ox + 4, y0 + 1, oz + 3, Blocks.PINK_WOOL.getDefaultState());
            fill(w, ox + 9, y0 + 1, oz + 10, ox + 11, y0 + 1, oz + 11, Blocks.QUARTZ_BLOCK.getDefaultState());
        }
        fill(w, ox, Y + 1 + floors * 5, oz, ox + 13, Y + 1 + floors * 5, oz + 13, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        placeDoubleOpenDoors(w, ox, Y + 1, oz + 6, oz + 7, Direction.EAST);
        placeDoubleOpenDoors(w, ox + 13, Y + 1, oz + 6, oz + 7, Direction.WEST);
    }

    private static void buildLuxuryPoolHouse(ServerWorld w, int ox, int oz, Random rng) {
        fill(w, ox - 2, Y, oz - 2, ox + 14, Y, oz + 14, ModBlocks.PINK_SIDEWALK.getDefaultState());
        for (int i = 0; i <= 12; i++) {
            if (i < 5 || i > 7) set(w, ox, Y + 1, oz + i, Blocks.BIRCH_FENCE.getDefaultState());
            set(w, ox + 12, Y + 1, oz + i, Blocks.BIRCH_FENCE.getDefaultState());
            set(w, ox + i, Y + 1, oz, Blocks.BIRCH_FENCE.getDefaultState());
            set(w, ox + i, Y + 1, oz + 12, Blocks.BIRCH_FENCE.getDefaultState());
        }
        set(w, ox, Y + 2, oz + 4, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());

        BlockState wall = rng.nextBoolean() ? ModBlocks.PASTEL_PINK_MARBLE.getDefaultState() : Blocks.WHITE_CONCRETE.getDefaultState();
        fill(w, ox + 2, Y + 1, oz + 2, ox + 8, Y + 9, oz + 10, wall);
        fill(w, ox + 3, Y + 2, oz + 3, ox + 7, Y + 8, oz + 9, Blocks.AIR.getDefaultState());
        fill(w, ox + 3, Y + 5, oz + 3, ox + 7, Y + 5, oz + 9, wall);
        fill(w, ox + 1, Y + 9, oz + 1, ox + 9, Y + 9, oz + 11, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());

        placeDoubleOpenDoors(w, ox + 2, Y + 1, oz + 5, oz + 6, Direction.EAST);
        fill(w, ox + 2, Y + 2, oz + 3, ox + 2, Y + 3, oz + 4, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 2, Y + 2, oz + 8, ox + 2, Y + 3, oz + 9, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 2, Y + 6, oz + 3, ox + 2, Y + 8, oz + 9, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 4, Y + 2, oz + 2, ox + 6, Y + 3, oz + 2, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 4, Y + 6, oz + 2, ox + 6, Y + 8, oz + 2, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 4, Y + 2, oz + 10, ox + 6, Y + 3, oz + 10, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 4, Y + 6, oz + 3, ox + 6, Y + 8, oz + 10, Blocks.PINK_STAINED_GLASS.getDefaultState());

        set(w, ox + 5, Y + 4, oz + 6, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        set(w, ox + 5, Y + 8, oz + 6, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        set(w, ox + 6, Y + 6, oz + 8, Blocks.PINK_BED.getDefaultState());
        fill(w, ox + 4, Y + 2, oz + 4, ox + 5, Y + 2, oz + 5, Blocks.PINK_WOOL.getDefaultState());

        fill(w, ox + 9, Y - 2, oz + 3, ox + 11, Y - 2, oz + 9, ModBlocks.POOL_TILE.getDefaultState());
        fill(w, ox + 9, Y - 1, oz + 3, ox + 11, Y, oz + 9, Blocks.WATER.getDefaultState());
        buildPalm(w, ox + 10, Y + 1, oz + 1);
    }

    private static void buildParisMansion(ServerWorld w, int ox, int oz, Random rng) {
        for (int z = 33; z <= 40; z++) {
            for (int h = 1; h <= 6; h++) {
                boolean closedSide = (z >= 37 && h <= 5);
                set(w, ox, Y + h, oz + z, closedSide ? Blocks.IRON_BARS.getDefaultState() : Blocks.AIR.getDefaultState());
            }
        }
        fill(w, ox - 2, Y, oz + 33, ox + 12, Y, oz + 40, ModBlocks.PINK_SIDEWALK.getDefaultState());
        set(w, ox - 2, Y + 1, oz + 32, ModBlocks.GATED_WALL_PILLAR.getDefaultState());
        set(w, ox - 2, Y + 2, oz + 32, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());

        fill(w, ox + 12, Y + 1, oz + 8, ox + 42, Y + 15, oz + 54, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(w, ox + 13, Y + 2, oz + 9, ox + 41, Y + 14, oz + 53, Blocks.AIR.getDefaultState());
        fill(w, ox + 13, Y + 8, oz + 9, ox + 41, Y + 8, oz + 53, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(w, ox + 11, Y + 15, oz + 7, ox + 43, Y + 15, oz + 55, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());

        placeDoubleOpenDoors(w, ox + 12, Y + 1, oz + 36, oz + 37, Direction.EAST);
        fill(w, ox + 12, Y + 2, oz + 12, ox + 12, Y + 6, oz + 33, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 12, Y + 2, oz + 40, ox + 12, Y + 6, oz + 51, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 12, Y + 9, oz + 12, ox + 12, Y + 13, oz + 51, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 42, Y + 2, oz + 12, ox + 42, Y + 6, oz + 51, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 42, Y + 9, oz + 12, ox + 42, Y + 13, oz + 51, Blocks.PINK_STAINED_GLASS.getDefaultState());

        for (int lz : new int[]{16, 31, 46}) {
            set(w, ox + 11, Y + 6, oz + lz, Blocks.SEA_LANTERN.getDefaultState());
            set(w, ox + 27, Y + 7, oz + lz, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
            set(w, ox + 27, Y + 14, oz + lz, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        }
        fill(w, ox + 20, Y + 2, oz + 44, ox + 28, Y + 2, oz + 50, Blocks.PINK_WOOL.getDefaultState());
        set(w, ox + 35, Y + 9, oz + 46, Blocks.PINK_BED.getDefaultState());

        fill(w, ox + 44, Y, oz + 8, ox + 68, Y, oz + 54, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(w, ox + 47, Y - 3, oz + 12, ox + 65, Y - 3, oz + 50, ModBlocks.POOL_TILE.getDefaultState());
        fill(w, ox + 47, Y - 2, oz + 12, ox + 65, Y, oz + 50, Blocks.WATER.getDefaultState());

        fill(w, ox + 44, Y + 1, oz + 56, ox + 64, Y + 8, oz + 70, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(w, ox + 45, Y + 2, oz + 57, ox + 63, Y + 7, oz + 69, Blocks.AIR.getDefaultState());
        fill(w, ox + 43, Y + 8, oz + 55, ox + 65, Y + 8, oz + 71, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());
        placeDoubleOpenDoors(w, ox + 53, Y + 1, oz + 56, oz + 56, Direction.SOUTH);
        fill(w, ox + 46, Y + 2, oz + 56, ox + 51, Y + 4, oz + 56, Blocks.PINK_STAINED_GLASS.getDefaultState());
        fill(w, ox + 56, Y + 2, oz + 56, ox + 62, Y + 4, oz + 56, Blocks.PINK_STAINED_GLASS.getDefaultState());
        set(w, ox + 54, Y + 7, oz + 63, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        set(w, ox + 60, Y + 2, oz + 66, Blocks.PINK_BED.getDefaultState());

        buildPalm(w, ox + 67, Y + 1, oz + 10);
        buildPalm(w, ox + 67, Y + 1, oz + 52);
        buildPalm(w, ox + 8, Y + 1, oz + 14);
        buildPalm(w, ox + 8, Y + 1, oz + 56);
        buildPalm(w, ox + 36, Y + 1, oz + 62);
    }

    private static void buildLuxuryBasketballCourt(ServerWorld w, int ox, int oz) {
        fill(w, ox, Y, oz, ox + 44, Y, oz + 28, ModBlocks.HOT_PINK_CONCRETE.getDefaultState());
        fill(w, ox + 1, Y, oz + 1, ox + 43, Y, oz + 27, ModBlocks.PASTEL_PINK_MARBLE.getDefaultState());
        fill(w, ox + 22, Y, oz + 1, ox + 22, Y, oz + 27, Blocks.WHITE_CONCRETE.getDefaultState());
        fill(w, ox + 20, Y, oz + 12, ox + 24, Y, oz + 16, ModBlocks.ROSE_GOLD_TRIM.getDefaultState());
        for (int hx : new int[]{ox + 2, ox + 42}) {
            for (int h = 1; h <= 5; h++) set(w, hx, Y + h, oz + 14, Blocks.IRON_BARS.getDefaultState());
            fill(w, hx, Y + 5, oz + 12, hx, Y + 7, oz + 16, Blocks.WHITE_CONCRETE.getDefaultState());
            set(w, hx + (hx == ox + 2 ? 1 : -1), Y + 5, oz + 14, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        }
        buildPalm(w, ox + 48, Y + 1, oz + 4);
        buildPalm(w, ox + 48, Y + 1, oz + 24);
    }

    private static void buildLuxuryHelipad(ServerWorld w, int ox, int oz) {
        fill(w, ox, Y, oz, ox + 24, Y, oz + 18, Blocks.COBBLESTONE.getDefaultState());
        fill(w, ox + 2, Y, oz + 2, ox + 22, Y, oz + 16, ModBlocks.CITY_ASPHALT.getDefaultState());
        fill(w, ox + 8, Y, oz + 5, ox + 8, Y, oz + 13, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        fill(w, ox + 16, Y, oz + 5, ox + 16, Y, oz + 13, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        fill(w, ox + 8, Y, oz + 9, ox + 16, Y, oz + 9, ModBlocks.NEON_SIGN_BLOCK.getDefaultState());
        buildPalm(w, ox + 28, Y + 1, oz + 4);
        buildPalm(w, ox + 28, Y + 1, oz + 14);
    }
}
