package me.sottoscrivere.articsword.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareItemCraftEvent;
import org.bukkit.inventory.ItemStack;

public class craftListener implements Listener {

    @EventHandler
    public void onPlayerCraft(PrepareItemCraftEvent e) {
        if (e.getRecipe() == null || e.getRecipe().getResult() == null) {
            return;
        }
        ItemStack result = e.getRecipe().getResult();
        String typeName = result.getType().name();
        if (typeName.contains("_SWORD") || typeName.contains("_AXE")) {
            e.getInventory().setResult(null);
        }
    }
}
