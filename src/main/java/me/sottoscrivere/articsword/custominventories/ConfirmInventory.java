package me.sottoscrivere.articsword.custominventories;

import me.sottoscrivere.articsword.utils.Messages;
import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

public class ConfirmInventory {

    private static final int[] GRAY_SLOTS = {0, 8, 9, 17, 18, 26};
    private static final int[] BLACK_SLOTS = {1, 2, 3, 4, 5, 6, 7, 10, 16, 19, 20, 21, 22, 23, 24, 25};

    private final ItemStack itemStack;

    public ConfirmInventory(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public Inventory getInventory() {
        Inventory inv = Bukkit.createInventory(null, 27,
                Messages.getPlainString("gui.titles.confirm", "Confirm"));

        String fillerName = Messages.getRawString("gui.filler-name", "&3Enhanced &8| &bSwords");
        ItemStack grayPane = SwordUtils.createGlassPane((short) 7, fillerName);
        for (int slot : GRAY_SLOTS) {
            inv.setItem(slot, grayPane);
        }

        ItemStack blackPane = SwordUtils.createGlassPane((short) 15, fillerName);
        for (int slot : BLACK_SLOTS) {
            inv.setItem(slot, blackPane);
        }

        inv.setItem(11, createClay((short) 5, Messages.getRawString("gui.confirm.accept", "&aConfirm")));
        inv.setItem(13, itemStack);
        inv.setItem(15, createClay((short) 14, Messages.getRawString("gui.confirm.cancel", "&cCancel")));
        return inv;
    }

    private static ItemStack createClay(short color, String translatedName) {
        ItemStack clay = new ItemStack(Material.STAINED_CLAY, 1, color);
        ItemMeta meta = clay.getItemMeta();
        meta.setDisplayName(translatedName);
        clay.setItemMeta(meta);
        return clay;
    }
}
