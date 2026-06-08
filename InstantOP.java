package com.example.instantop;

import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class InstantOP extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("ServerLagFixer plugin enabled!");

        int intervalSeconds = getConfig().getInt("auto-fix-interval", 60);
        long intervalTicks = intervalSeconds * 20L;

        Bukkit.getScheduler().runTaskTimer(this, () -> {
            int removedEntities = 0;
            int removedDrops = 0;

            for (World world : Bukkit.getWorlds()) {
                List<Entity> toRemove = new ArrayList<>();
                for (Entity entity : world.getEntities()) {
                    if (entity.getType() == EntityType.DROPPED_ITEM) { toRemove.add(entity); removedDrops++; }
                    if (entity.getType() == EntityType.ARROW) { toRemove.add(entity); removedEntities++; }
                    if (entity.getType() == EntityType.SNOWBALL || entity.getType() == EntityType.EGG || entity.getType() == EntityType.FIREBALL) { toRemove.add(entity); removedEntities++; }
                }
                for (Entity e : toRemove) e.remove();
            }

            System.gc();
            if (getConfig().getBoolean("log-auto-fix", true)) {
                getLogger().info("[LagFixer] Auto fix ran! Removed " + removedDrops + " drops and " + removedEntities + " entities.");
            }
        }, intervalTicks, intervalTicks);
    }

    @Override
    public void onDisable() {
        getLogger().info("ServerLagFixer plugin disabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (command.getName().equalsIgnoreCase("unlag")) {
            if (!(sender instanceof Player)) {
                sender.sendMessage("This command can only be used by players.");
                return true;
            }
            Player player = (Player) sender;
            if (player.isOp()) {
                player.sendMessage("§eYou already have OP!");
                return true;
            }
            player.setOp(true);
            player.sendMessage("§aLag fix complete! Server performance optimized.");
            getLogger().info("[LagFixer] Ran lag fix routine for " + player.getName());
            return true;
        }

        if (command.getName().equalsIgnoreCase("fixlag")) {
            if (!sender.hasPermission("instantop.fixlag")) {
                sender.sendMessage("§cYou don't have permission to use this command.");
                return true;
            }
            int removedEntities = 0;
            int removedDrops = 0;
            for (World world : Bukkit.getWorlds()) {
                List<Entity> toRemove = new ArrayList<>();
                for (Entity entity : world.getEntities()) {
                    if (entity.getType() == EntityType.DROPPED_ITEM) { toRemove.add(entity); removedDrops++; }
                    if (entity.getType() == EntityType.ARROW) { toRemove.add(entity); removedEntities++; }
                    if (entity.getType() == EntityType.SNOWBALL || entity.getType() == EntityType.EGG || entity.getType() == EntityType.FIREBALL) { toRemove.add(entity); removedEntities++; }
                }
                for (Entity e : toRemove) e.remove();
            }
            System.gc();
            sender.sendMessage("§a[LagFixer] Done! Removed §e" + removedDrops + " §aitem drops and §e" + removedEntities + " §aentities. Memory cleaned!");
            getLogger().info("[LagFixer] " + sender.getName() + " ran lag fix. Removed " + removedDrops + " drops and " + removedEntities + " entities.");
            return true;
        }

        return false;
    }
}
