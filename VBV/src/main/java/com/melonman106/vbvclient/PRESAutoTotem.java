package com.melonman106.vbvclient;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;

/** Experimental native offhand refill. Disabled by default. */
public final class PRESAutoTotem {
    public static boolean enabled = false;
    private static int cooldown;
    private PRESAutoTotem() {}
    public static void tick(Minecraft mc) {
        if (!enabled || mc == null || mc.player == null || mc.level == null || mc.gameMode == null) { cooldown = 0; return; }
        if (cooldown > 0) { --cooldown; return; }
        if (mc.gui.screen() != null || !mc.player.isAlive() || mc.player.containerMenu != mc.player.inventoryMenu) return;
        if (!mc.player.getOffhandItem().isEmpty() || !mc.player.containerMenu.getCarried().isEmpty()) return;
        var menu = mc.player.containerMenu;
        for (int i = 9; i <= 44 && i < menu.slots.size(); i++) {
            var slot = menu.getSlot(i);
            if (slot.container == mc.player.getInventory() && slot.getItem().getItem() == Items.TOTEM_OF_UNDYING) {
                cooldown = 2;
                mc.gameMode.handleContainerInput(menu.containerId, i, 40, ContainerInput.SWAP, mc.player);
                return;
            }
        }
    }
}
