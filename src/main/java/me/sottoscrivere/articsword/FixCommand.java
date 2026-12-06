package me.sottoscrivere.articsword;

import me.sottoscrivere.articsword.utils.Messages;
import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class FixCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!cmd.getName().equalsIgnoreCase("fix")) {
            return false;
        }
        if (!(sender instanceof Player)) {
            Messages.send(sender, "messages.players-only", "&cThis command can only be executed by players!");
            return true;
        }

        Player p = (Player) sender;
        for (ItemStack itemStack : p.getInventory().getContents()) {
            if (isRepairableInventoryItem(p, itemStack)) {
                itemStack.setDurability((short) 0);
            }
        }
        for (ItemStack itemStack : p.getInventory().getArmorContents()) {
            if (hasDamage(itemStack)) {
                itemStack.setDurability((short) 0);
            }
        }
        Messages.send(p, "messages.inventory-repaired", "%prefix%Your inventory has been repaired successfully!");
        return true;
    }

    private static boolean isRepairableInventoryItem(Player p, ItemStack item) {
        if (!hasDamage(item) || SwordUtils.isSword(p, item)) {
            return false;
        }
        if (item.getEnchantmentLevel(Enchantment.DAMAGE_ALL) > 10) {
            return false;
        }
        String typeName = item.getType().name();
        return !typeName.contains("APPLE") && !typeName.contains("POTION");
    }

    private static boolean hasDamage(ItemStack item) {
        return item != null
                && item.getType().getMaxDurability() > 0
                && item.getDurability() > 0;
    }
}
