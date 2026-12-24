package de.walli.essentials;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;

public final class Protect {
    /** Merkt sich pro Renderzustand, welches Item am Boden liegt. */
    public static final Map<Object, String> DROPPED_IDS = new WeakHashMap<>();

    /** Renderzustände von Items, die gerade durch die Luft fliegen. */
    public static final Map<Object, Boolean> AIRBORNE = new WeakHashMap<>();

    public static String id(ItemStack stack) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
    }

    public static ItemStack stack(String id) {
        for (Item item : BuiltInRegistries.ITEM) {
            if (BuiltInRegistries.ITEM.getKey(item).toString().equals(id)) return new ItemStack(item);
        }
        return ItemStack.EMPTY;
    }

    public static boolean active() {
        return Config.INSTANCE.enabled && Config.INSTANCE.dropProtection;
    }

    /** slot: 0-8 Hotbar, 9-35 Inventar, 36-39 Rüstung, 40 Offhand, -1 anderswo. */
    public static boolean slotLocked(int slot) {
        Config c = Config.INSTANCE;
        return (c.lockHotbar && slot >= 0 && slot <= 8) || (c.lockInventory && slot >= 9 && slot <= 35)
                || (c.protectArmor && slot >= 36 && slot <= 39) || (c.lockOffhand && slot == 40);
    }

    public static boolean isArmor(ItemStack stack) {
        Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
        return equippable != null && equippable.slot().getType() == EquipmentSlot.Type.HUMANOID_ARMOR;
    }

    public static boolean locked(ItemStack stack, int slot) {
        Config c = Config.INSTANCE;
        if (!active() || stack.isEmpty()) return false;
        return slotLocked(slot) || c.protectedItems.contains(id(stack))
                || (stack.isDamageableItem() && (isArmor(stack) ? c.protectArmor : c.protectTools));
    }

    public static boolean blocked(Player player, ItemStack stack, int slot) {
        return locked(stack, slot) && !(Config.INSTANCE.sneakDrops && player.isShiftKeyDown());
    }

    /** Kleines rotes Schloss oben rechts auf einem 16x16-Item. */
    public static void drawLock(GuiGraphicsExtractor g, int x, int y) {
        Config c = Config.INSTANCE;
        int color = ((int) (c.lockAlpha * 255) << 24) | 0xFF2020;
        g.pose().pushMatrix();
        g.pose().translate(x + 16.0f, y);
        g.pose().scale(c.lockSize, c.lockSize);
        g.fill(-5, -1, -2, 0, color);
        g.fill(-6, 0, -5, 3, color);
        g.fill(-2, 0, -1, 3, color);
        g.fill(-7, 3, 0, 8, color);
        g.fill(-4, 4, -3, 6, 0xFF400000);
        g.pose().popMatrix();
    }

    public static void warn() {
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        player.sendOverlayMessage(Component.literal("Geschützt! Drop verhindert."));
        if (Config.INSTANCE.warnSound) {
            player.playSound(SoundEvents.NOTE_BLOCK_BASS.value(), 1.0f, 0.8f);
        }
    }
}
