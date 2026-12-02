package me.wesley1808.playerwarps.util;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import me.wesley1808.playerwarps.command.PlayerWarpCommand;
import me.wesley1808.playerwarps.data.PlayerWarp;
import me.wesley1808.playerwarps.data.PlayerWarpManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.suggestions.SuggestionProviders;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.Collections;
import java.util.Locale;
import java.util.concurrent.CompletableFuture;

import static java.util.Collections.singletonList;

public final class CommandSuggestions {

    public static SuggestionProvider<CommandSourceStack> enabledPlayerWarps() {
        return SuggestionProviders.serverOnly(
                (server, ctx, builder) -> suggest(builder, Util.map(PlayerWarpManager.getWarps(warp -> !warp.isDisabled()), PlayerWarp::getName))
        );
    }

    public static SuggestionProvider<CommandSourceStack> playerWarpsOwned() {
        return SuggestionProviders.serverOnly((server, ctx, builder) -> {
            if (!(ctx.getSource().entity() instanceof ServerPlayer player)) {
                return Suggestions.empty();
            }

            boolean isAdmin = PwarpPerms.check(player, PwarpPerms.ADMIN, false);
            return suggest(builder, Util.map(PlayerWarpManager.getWarps(warp -> isAdmin || warp.getOwner().equals(player.getUUID())), PlayerWarp::getName));
        });
    }

    public static SuggestionProvider<CommandSourceStack> playerWarpDescription() {
        return SuggestionProviders.serverOnly((server, ctx, builder) -> {
            try {
                String warpName = StringArgumentType.getString(ctx, PlayerWarpCommand.WARP_NAME_KEY);
                PlayerWarp warp = PlayerWarpManager.getWarpByName(warpName);
                return suggest(builder, warp == null || warp.getDescription() == null ? Collections.emptyList() : singletonList(warp.getDescription()));
            } catch (IllegalArgumentException ignored) {
                return Suggestions.empty();
            }
        });
    }

    private static CompletableFuture<Suggestions> suggest(SuggestionsBuilder builder, Collection<String> list) {
        if (list.isEmpty()) {
            return Suggestions.empty();
        }

        String remaining = builder.getRemaining().toLowerCase(Locale.ROOT);
        for (String str : list) {
            if (str.toLowerCase(Locale.ROOT).startsWith(remaining)) {
                builder.suggest(str);
            }
        }
        return builder.buildFuture();
    }
}
