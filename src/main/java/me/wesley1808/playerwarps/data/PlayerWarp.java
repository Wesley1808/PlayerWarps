package me.wesley1808.playerwarps.data;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import me.wesley1808.playerwarps.config.Config;
import me.wesley1808.playerwarps.util.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.NameAndId;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class PlayerWarp extends Location implements Comparable<PlayerWarp> {
    private static final int VISIT_EXPIRE_TICKS = 20 * 60 * 60 * 2; // 2 hours
    private transient Object2IntOpenHashMap<UUID> visitTracker;
    private String displayName;
    @NotNull
    private final UUID owner;
    @NotNull
    private final String name;
    @Nullable
    private String description;
    @Nullable
    private Item icon;
    private int visits;
    private boolean disabled;
    private long lastMoved;

    public PlayerWarp(@NotNull UUID owner, @NotNull String name, ResourceKey<Level> dim, BlockPos blockPos) {
        super(dim, blockPos);
        this.owner = owner;
        this.name = name;
        this.lastMoved = System.currentTimeMillis();
    }

    public void setIcon(@Nullable Item icon) {
        this.icon = icon;
    }

    public void setDescription(@Nullable String description) {
        this.description = description;
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }

    public void visit(ServerPlayer player) {
        UUID uuid = player.getUUID();
        if (this.owner.equals(uuid)) {
            return;
        }

        if (this.visitTracker == null) {
            this.visitTracker = new Object2IntOpenHashMap<>();
        }

        int currentTick = player.level().getServer().getTickCount();
        int lastVisitedTick = this.visitTracker.getOrDefault(uuid, -1);
        if (lastVisitedTick == -1 || currentTick - lastVisitedTick > VISIT_EXPIRE_TICKS) {
            this.visitTracker.put(uuid, currentTick);
            this.visits++;
        }
    }

    public void moveTo(ResourceKey<Level> dim, BlockPos pos) {
        this.dimension = dim;
        this.blockPos = pos;
        this.lastMoved = System.currentTimeMillis();
    }

    public long remainingMoveCooldown() {
        long currentTime = System.currentTimeMillis();
        long cooldown = Config.instance().warpMoveCooldownSeconds * 1000L;
        return (this.lastMoved + cooldown) - currentTime;
    }

    public boolean isDisabled() {
        return this.disabled;
    }

    public int getVisits() {
        return this.visits;
    }

    @NotNull
    public UUID getOwner() {
        return this.owner;
    }

    @NotNull
    public String getName() {
        return this.name;
    }

    @NotNull
    public String getDisplayName() {
        if (this.displayName == null) {
            this.displayName = Util.toTitleCase(this.name);
        }
        return this.displayName;
    }

    @Nullable
    public String getDescription() {
        return this.description;
    }

    @Nullable
    public Item getIcon() {
        return this.icon;
    }

    public String getOwnerName(MinecraftServer server) {
        return Util.asNameAndId(server, this.owner).map(NameAndId::name).orElse(this.owner.toString());
    }

    @Override
    public int compareTo(@NotNull PlayerWarp other) {
        return Integer.compare(other.visits, this.visits);
    }
}
