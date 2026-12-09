package com.melonman106.vbvclient;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;

/** Native offhand refill with no artificial tick cooldown. */
public final class PRESAutoTotem {
    public static boolean enabled = false;
    private PRESAutoTotem() {}

    public static void tick(Minecraft mc) {
        if (!enabled || mc == null || mc.player == null || mc.level == null || mc.gameMode == null) return;
        var player = mc.player;
        if (!player.isAlive() || mc.gui.screen() != null || player.containerMenu != player.inventoryMenu) return;
        if (!player.getOffhandItem().isEmpty()) return;
        var menu = player.containerMenu;
        if (!menu.getCarried().isEmpty()) return;
        var inventory = player.getInventory();
        int end = Math.min(45, menu.slots.size());
        for (int i = 9; i < end; i++) {
            var slot = menu.getSlot(i);
            if (slot.container == inventory && slot.getItem().getItem() == Items.TOTEM_OF_UNDYING) {
                mc.gameMode.handleContainerInput(menu.containerId, i, 40, ContainerInput.SWAP, player);
                return;
            }
        }
    }
}
