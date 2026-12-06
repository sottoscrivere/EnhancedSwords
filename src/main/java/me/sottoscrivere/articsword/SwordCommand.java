package me.sottoscrivere.articsword;

import me.sottoscrivere.articsword.utils.Messages;
import me.sottoscrivere.articsword.utils.SwordEffect;
import me.sottoscrivere.articsword.utils.SwordUtils;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.List;

public class SwordCommand implements CommandExecutor {

    private static final List<String> DEFAULT_HELP = Arrays.asList(
            "        &3Enhanced &8| &bSwords",
            "&8&m--------------------------",
            "",
            " &6* &f/enhancedswords &bGUI",
            " &6* &f/enhancedswords &bInfo",
            "",
            "&7 Developed by &bsottoscrivere",
            "&8&m--------------------------"
    );

    private static final List<String> DEFAULT_INFO = Arrays.asList(
            "      &3Enhanced &8| &bSwords",
            "&8&m---------------------",
            " &6* &7ELO &8| &f%elo%",
            " &6* &7Kills &8| &f%kills%",
            " &6* &7Uses &8| &f%durability%",
            "&8&m---------------------"
    );

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!cmd.getName().equalsIgnoreCase("enhancedswords")) {
            return false;
        }

        if (args.length == 0) {
            sendHelpOrPlayersOnly(sender);
            return true;
        }

        String sub = args[0].toLowerCase();

        if (args.length == 1 && sub.equals("reload")) {
            if (!hasPermission(sender, "reload")) {
                return true;
            }
            ArticSword.getInstance().reloadData();
            Messages.send(sender, "messages.config-reloaded", "%prefix%Configuration and data reloaded successfully!");
            return true;
        }

        if (args.length == 1 && (sub.equals("gui") || sub.equals("info"))) {
            if (!(sender instanceof Player)) {
                Messages.send(sender, "messages.players-only", "&cThis command can only be executed by players!");
                return true;
            }
            Player p = (Player) sender;
            ItemStack held = p.getItemInHand();
            if (!SwordUtils.isSword(p, held)) {
                Messages.send(p, "messages.must-hold-sword", "%prefix%You must be holding your sword to use this command!");
                return true;
            }
            if (sub.equals("gui")) {
                SwordUtils.openInventory(p);
            } else {
                int durability = held.getType().getMaxDurability() - held.getDurability();
                Messages.sendList(p, "messages.info", DEFAULT_INFO,
                        "%elo%", String.valueOf(SwordUtils.getElo(p)),
                        "%kills%", String.valueOf(SwordUtils.getKills(p)),
                        "%durability%", String.valueOf(durability));
            }
            return true;
        }

        if (args.length == 2 && sub.equals("elo")) {
            if (!hasPermission(sender, "seeelo")) {
                return true;
            }
            Player target = getOnlineTarget(sender, args[1]);
            if (target != null) {
                Messages.send(sender, "messages.player-elo",
                        "%prefix%&b%player%&7's ELO is &e%elo%",
                        "%player%", target.getName(),
                        "%elo%", String.valueOf(SwordUtils.getElo(target)));
            }
            return true;
        }

        if (args.length == 4 && sub.equals("giveeffect")) {
            if (!hasPermission(sender, "giveeffect")) {
                return true;
            }
            Player target = getOnlineTarget(sender, args[1]);
            if (target == null) {
                return true;
            }
            SwordEffect effect = SwordEffect.fromKey(args[2]);
            if (effect == null) {
                Messages.send(sender, "messages.invalid-effect", "%prefix%That effect does not exist!");
                return true;
            }
            try {
                int level = Integer.parseInt(args[3]);
                SwordUtils.setEffectLevel(target, effect, level);
                SwordUtils.updateSword(target);
                SwordUtils.syncSwordEffects(target, target.getItemInHand());
            } catch (NumberFormatException e) {
                Messages.send(sender, "messages.usage-giveeffect",
                        "%prefix%Usage: /enhancedswords giveeffect &8(&fplayer&8) &8(&feffect&8) &8(&flevel&8)");
            }
            return true;
        }

        if (args.length == 3 && (sub.equals("giveelo") || sub.equals("takeelo"))) {
            if (!hasPermission(sender, sub)) {
                return true;
            }
            Player target = getOnlineTarget(sender, args[1]);
            if (target == null) {
                return true;
            }
            try {
                int amount = Integer.parseInt(args[2]);
                SwordUtils.addElo(target, sub.equals("giveelo") ? amount : -amount);
                SwordUtils.updateSword(target);
            } catch (NumberFormatException e) {
                Messages.send(sender, "messages.usage-" + sub,
                        "%prefix%Usage: /enhancedswords " + sub + " &8(&fplayer&8) &8(&felo&8)");
            }
            return true;
        }

        sendHelpOrPlayersOnly(sender);
        return true;
    }

    private static void sendHelpOrPlayersOnly(CommandSender sender) {
        if (sender instanceof Player) {
            Messages.sendList(sender, "messages.help", DEFAULT_HELP);
        } else {
            Messages.send(sender, "messages.players-only", "&cThis command can only be executed by players!");
        }
    }

    private static boolean hasPermission(CommandSender sender, String permSuffix) {
        if (sender instanceof Player) {
            Player p = (Player) sender;
            if (!p.hasPermission("enhancedswords." + permSuffix)) {
                Messages.send(sender, "messages.no-permission", "%prefix%You do not have permission!");
                return false;
            }
        }
        return true;
    }

    private static Player getOnlineTarget(CommandSender sender, String name) {
        Player target = Bukkit.getPlayerExact(name);
        if (target == null) {
            Messages.send(sender, "messages.player-offline",
                    "%prefix%&b%player% &7is currently offline!",
                    "%player%", name);
        }
        return target;
    }
}
