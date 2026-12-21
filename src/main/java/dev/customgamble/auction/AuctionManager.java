package dev.customgamble.auction;

import dev.customgamble.CustomGambleClient;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class AuctionManager {
    public record Bid(String player, long amount) { }
    public final List<Bid> bids = new ArrayList<>();
    public String itemName = "Auction item";
    public String leader = "";
    public long leadingBid;
    public boolean running;
    public String status = "Auction idle";
    public int secondsRemaining = 60;
    private long endAt;
    private Pattern pattern;
    private BlockPos podiumBase;
    private final List<BlockPos> placed = new ArrayList<>();
    private final List<BlockState> replaced = new ArrayList<>();
    private String lastLeader = "";
    private int spinTicks = 0;
    private double spinAngle = 0;

    public void start(String item, int seconds, String regex) {
        itemName = item == null || item.isBlank() ? "Auction item" : item.trim();
        secondsRemaining = Math.max(10, Math.min(600, seconds));
        endAt = System.currentTimeMillis() + secondsRemaining * 1000L;
        bids.clear(); leader = ""; leadingBid = 0; running = true;
        try { pattern = Pattern.compile(regex); }
        catch (Exception e) { pattern = Pattern.compile("(?!)"); status = "Invalid auction chat pattern"; return; }
        status = "Auction live — waiting for bids";
    }

    public void onMinecraftChat(String line) {
        if (!running || pattern == null) return;
        Matcher m = pattern.matcher(line);
        if (!m.find()) return;
        try {
            String name = m.group("name");
            String raw = m.group("amount").replace(",", "");
            String unit = m.group("unit");
            double amount = Double.parseDouble(raw);
            if (unit != null) amount *= switch (unit.toLowerCase()) {
                case "k" -> 1_000d;
                case "m" -> 1_000_000d;
                case "b" -> 1_000_000_000d;
                default -> 1d;
            };
            long value = (long) amount;
            if (value > leadingBid && !name.isBlank()) addBid(name, value);
        } catch (Exception ignored) { }
    }

    public void addBid(String player, long amount) {
        if (!running || amount <= leadingBid || amount <= 0) return;
        String old = leader;
        bids.add(new Bid(player, amount));
        leader = player; leadingBid = amount;
        status = player + " is leading at " + format(amount);
        if (!old.isBlank() && !old.equalsIgnoreCase(player)) {
            spinAndPoof(Minecraft.getInstance());
        }
        lastLeader = player;
    }

    public void tick(Minecraft mc) {
        if (spinTicks > 0 && mc.level != null) {
            spinAngle += 0.92;
            spinTicks--;
            BlockPos at = podiumBase != null ? podiumBase.above(2)
                    : (mc.player == null ? null : mc.player.blockPosition().relative(mc.player.getDirection(), 3).above(2));
            if (at != null) {
                for (int i = 0; i < 8; i++) {
                    double a = spinAngle + i * Math.PI / 4.0;
                    mc.level.addParticle(ParticleTypes.END_ROD,
                            at.getX() + .5 + Math.cos(a) * .85,
                            at.getY() + .25 + (i % 2) * .35,
                            at.getZ() + .5 + Math.sin(a) * .85,
                            -Math.sin(a) * .04, .015, Math.cos(a) * .04);
                }
            }
        }
        if (running) {
            secondsRemaining = (int)Math.max(0, (endAt - System.currentTimeMillis() + 999) / 1000);
            if (secondsRemaining <= 0) { running = false; status = leader.isBlank() ? "Auction ended — no bids" : "Sold to " + leader; }
        }
    }

    public void placeLocalPodium(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        restoreLocalPodium(mc);
        BlockPos feet = mc.player.blockPosition();
        BlockPos forward = feet.relative(mc.player.getDirection(), 3);
        podiumBase = new BlockPos(forward.getX(), feet.getY(), forward.getZ());
        // A 3x3 dark-stone plinth and a bright centre block are client-only.
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++) {
            BlockPos p = podiumBase.offset(x, 0, z);
            if (!mc.level.getBlockState(p).canBeReplaced()) continue;
            rememberAndSet(mc, p, Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState());
        }
        BlockPos glow = podiumBase.above();
        if (mc.level.getBlockState(glow).canBeReplaced()) rememberAndSet(mc, glow, Blocks.AMETHYST_BLOCK.defaultBlockState());
        status = "Local-only podium placed. Only you can see it.";
        if (!leader.isBlank()) poof(mc, podiumBase.above(2));
    }

    private void rememberAndSet(Minecraft mc, BlockPos pos, BlockState state) {
        placed.add(pos.immutable());
        replaced.add(mc.level.getBlockState(pos));
        mc.level.setBlock(pos, state, 3);
    }

    public void restoreLocalPodium(Minecraft mc) {
        if (mc.level != null) {
            for (int i = 0; i < placed.size(); i++) {
                try { mc.level.setBlock(placed.get(i), replaced.get(i), 3); } catch (Exception ignored) { }
            }
        }
        placed.clear(); replaced.clear(); podiumBase = null;
    }

    private void spinAndPoof(Minecraft mc) {
        if (mc.level == null || mc.player == null) return;
        BlockPos at = podiumBase != null ? podiumBase.above(2) : mc.player.blockPosition().relative(mc.player.getDirection(), 3).above(2);
        poof(mc, at);
        spinTicks = 24;
        spinAngle = 0;
        for (int i = 0; i < 18; i++) {
            double a = i * Math.PI / 9.0;
            mc.level.addParticle(ParticleTypes.END_ROD, at.getX() + 0.5 + Math.cos(a) * 0.8,
                    at.getY() + 0.4 + (i % 3) * 0.15, at.getZ() + 0.5 + Math.sin(a) * 0.8, 0, 0.04, 0);
        }
    }

    private void poof(Minecraft mc, BlockPos at) {
        if (mc.level == null) return;
        for (int i = 0; i < 14; i++) {
            double dx = (Math.random() - .5) * .8, dz = (Math.random() - .5) * .8;
            mc.level.addParticle(ParticleTypes.POOF, at.getX() + .5 + dx, at.getY() + .4 + Math.random() * .5,
                    at.getZ() + .5 + dz, dx * .05, .04, dz * .05);
        }
    }

    public static String format(long n) { return String.format("%,d", n); }
}
