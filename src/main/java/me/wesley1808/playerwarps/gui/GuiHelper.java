package me.wesley1808.playerwarps.gui;

import eu.pb4.sgui.api.elements.GuiElement;
import eu.pb4.sgui.api.elements.GuiElementBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class GuiHelper {
    public static final GuiElement FILLER = new GuiElementBuilder(Items.STAINED_GLASS_PANE.gray())
            .setItemName(Component.empty())
            .hideTooltip()
            .build();

    public static void playSound(ServerPlayer player, Holder<SoundEvent> sound) {
        player.connection.send(new ClientboundSoundPacket(
                sound,
                SoundSource.UI,
                player.getX(),
                player.getY(),
                player.getZ(),
                0.3F,
                1F,
                player.level().getRandom().nextLong()
        ));
    }
}
