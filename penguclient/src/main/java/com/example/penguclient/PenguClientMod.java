package com.example.penguclient;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import org.lwjgl.glfw.GLFW;

public class PenguClientMod implements ClientModInitializer {
    public static final String MOD_ID = "penguclient";

    private static KeyMapping openKey;
    private static KeyMapping swapKey;
    /** Inventory index the previously-held item went to, so pressing again swaps back. */
    private static int lastSwapIndex = -1;

    /** Name of the key currently bound to "open", as shown in Options > Controls. */
    public static Component openKeyName() {
        return openKey == null ? Component.literal("?") : openKey.getTranslatedKeyMessage();
    }

    @Override
    public void onInitializeClient() {
        PenguConfig.load();

        KeyMapping.Category category =
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));

        openKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.penguclient.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, category));
        swapKey = KeyBindingHelper.registerKeyBinding(
                new KeyMapping("key.penguclient.swap", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_R, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (openKey.consumeClick()) {
                if (mc.screen == null) mc.setScreen(new PenguScreen());
            }
            while (swapKey.consumeClick()) {
                swap(mc);
            }
        });
    }

    private static void swap(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.gameMode == null || mc.screen != null) return;

        Inventory inv = p.getInventory();
        int selected = inv.getSelectedSlot();

        // Already holding a listed weapon -> swap the previous item (e.g. your axe) back.
        if (PenguConfig.matches(inv.getItem(selected))) {
            if (lastSwapIndex >= 0 && lastSwapIndex != selected) {
                doSwap(mc, p, lastSwapIndex, selected);
                lastSwapIndex = -1;
            } else {
                msg(p, "Already holding a listed weapon");
            }
            return;
        }

        for (int i = 0; i < 36; i++) {
            if (i == selected) continue;
            if (PenguConfig.matches(inv.getItem(i))) {
                doSwap(mc, p, i, selected);
                lastSwapIndex = i;
                return;
            }
        }
        msg(p, "No listed weapon found in inventory");
    }

    /** Same packet as pressing a hotbar number key over a slot in the inventory screen, without opening it. */
    private static void doSwap(Minecraft mc, LocalPlayer p, int inventoryIndex, int hotbarIndex) {
        // Player inventory menu slot ids: hotbar 36-44, main inventory 9-35.
        int slotId = inventoryIndex < 9 ? inventoryIndex + 36 : inventoryIndex;
        mc.gameMode.handleInventoryMouseClick(
                p.inventoryMenu.containerId, slotId, hotbarIndex, ClickType.SWAP, p);
    }

    private static void msg(LocalPlayer p, String text) {
        p.displayClientMessage(Component.literal(text), true);
    }
}
