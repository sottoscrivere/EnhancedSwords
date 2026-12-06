package me.sottoscrivere.articsword.customevents;

import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;

public class ShopEvent extends Event {

    private static final HandlerList HANDLERS_LIST = new HandlerList();

    private final Player whoShopped;
    private final ItemStack shoppedItem;

    public ShopEvent(Player player, ItemStack shoppedItem) {
        this.whoShopped = player;
        this.shoppedItem = shoppedItem;
    }

    public Player getWhoShopped() {
        return whoShopped;
    }

    public ItemStack getShoppedItem() {
        return shoppedItem;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS_LIST;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS_LIST;
    }
}
