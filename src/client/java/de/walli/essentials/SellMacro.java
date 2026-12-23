package de.walli.essentials;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Öffnet /sell, legt ausgewählte Items hinein und schließt das Menü zum Verkaufen. */
public final class SellMacro {
    private enum State { OFF, WAIT, OPENING, FILLING }

    /** Zuletzt angeklickte Plätze, damit abgelehnte Items nicht dauernd geklickt werden. */
    private record Attempt(String what, long tick) {}

    private static final Map<Integer, Attempt> tried = new HashMap<>();
    private static long ticks;
    private static State state = State.OFF;
    private static AbstractContainerMenu menu;
    private static int delay, timeout, countBefore, fails;
    private static long nextStatus;
    private static boolean sold;

    public static boolean running() {
        return state != State.OFF;
    }

    public static void toggle() {
        if (running()) stop("Sell-Macro AUS");
        else start();
    }

    public static void start() {
        Config c = Config.INSTANCE;
        if (!c.enabled) {
            message("Die Mod ist ausgeschaltet.");
        } else if (!c.sellModule) {
            message("Das Sell-Macro-Modul ist ausgeschaltet.");
        } else if (c.sellItems.isEmpty()) {
            message("Erst im Sell-Macro-Menü Items auswählen.");
        } else {
            state = State.WAIT;
            delay = 5;
            fails = 0;
            sold = false;
            message("Sell-Macro AN");
        }
    }

    public static void stop(String reason) {
        state = State.OFF;
        menu = null;
        tried.clear();
        message(reason);
    }

    private static void message(String text) {
        var player = Minecraft.getInstance().player;
        if (player != null) player.sendOverlayMessage(Component.literal(text));
    }

    /** slot: Platz im Spielerinventar. Geschützte Items werden nie verkauft. */
    private static boolean sellable(ItemStack stack, int slot) {
        if (stack.isEmpty()) return false;
        Config c = Config.INSTANCE;
        String id = Protect.id(stack);
        return c.sellItems.contains(id) && !c.protectedItems.contains(id) && !Protect.locked(stack, slot);
    }

    private static int stacks(LocalPlayer player) {
        int stacks = 0;
        for (int i = 0; i < 36; i++) {
            if (sellable(player.getInventory().getItem(i), i)) stacks++;
        }
        return stacks;
    }

    private static int count(LocalPlayer player) {
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (sellable(stack, i)) count += stack.getCount();
        }
        return count;
    }

    public static void tick(Minecraft client) {
        ticks++;
        if (state == State.OFF) return;
        LocalPlayer player = client.player;
        Config c = Config.INSTANCE;
        if (player == null || client.gameMode == null || !player.isAlive() || !c.enabled || !c.sellModule) {
            stop("Sell-Macro gestoppt");
            return;
        }
        if (delay > 0) {
            delay--;
            return;
        }
        switch (state) {
            case WAIT -> open(client, player, c);
            case OPENING -> {
                if (player.containerMenu != player.inventoryMenu) {
                    menu = player.containerMenu;
                    tried.clear();
                    state = State.FILLING;
                    delay = 6; // kurz warten, bis der Server den Inhalt geschickt hat
                } else if (--timeout <= 0) {
                    stop("Sell-Macro: /" + c.sellCommand + " hat kein Menü geöffnet");
                }
            }
            case FILLING -> fill(client, player, c);
            default -> {}
        }
    }

    private static void open(Minecraft client, LocalPlayer player, Config c) {
        // Chat, Inventar oder andere Menüs nicht unterbrechen.
        if (client.gui.screen() != null || player.containerMenu != player.inventoryMenu) return;
        if (sold) {
            sold = false;
            // Liegen die Items wieder im Inventar, hat der Verkauf nicht geklappt.
            fails = count(player) >= countBefore ? fails + 1 : 0;
            if (fails >= 2) {
                stop("Sell-Macro: Verkauf hat nicht geklappt, gestoppt");
                return;
            }
        }
        if (stacks(player) < Math.max(1, c.sellMinStacks)) return;
        player.connection.sendCommand(c.sellCommand);
        state = State.OPENING;
        timeout = 100;
    }

    private static void fill(Minecraft client, LocalPlayer player, Config c) {
        if (player.containerMenu != menu) {
            stop("Sell-Macro: Menü wurde geschlossen, gestoppt");
            return;
        }
        int size = 0, used = 0, inside = 0;
        for (Slot slot : menu.slots) {
            if (slot.container == player.getInventory()) continue;
            size++;
            if (slot.hasItem()) used++;
            if (sellable(slot.getItem(), -1)) inside += slot.getItem().getCount();
        }
        if (used < size) {
            for (int i = 0; i < menu.slots.size(); i++) {
                Slot slot = menu.slots.get(i);
                if (slot.container != player.getInventory() || !sellable(slot.getItem(), slot.getContainerSlot())) {
                    continue;
                }
                String what = Protect.id(slot.getItem()) + "*" + slot.getItem().getCount();
                Attempt last = tried.get(i);
                if (last != null && last.what().equals(what) && ticks - last.tick() < 40) continue;
                tried.put(i, new Attempt(what, ticks));
                client.gameMode.handleContainerInput(menu.containerId, i, 0, ContainerInput.QUICK_MOVE, player);
                delay = Math.max(1, c.sellDelay);
                return;
            }
            if (c.sellOnlyFull) {
                // Menü offen lassen und auf neue Items warten.
                if (ticks >= nextStatus) {
                    message("Sell-Macro: " + used + "/" + size + " Plätze voll (Esc bricht ab)");
                    nextStatus = ticks + 40;
                }
                return;
            }
        }
        // Menü voll (oder "Erst wenn voll" ist aus): schließen = verkaufen.
        if (inside == 0) {
            player.closeContainer();
            stop("Sell-Macro: nichts ins Sell-Menü gelegt, gestoppt");
            return;
        }
        countBefore = count(player) + inside;
        player.closeContainer();
        menu = null;
        sold = true;
        state = State.WAIT;
        delay = 20;
    }
}
