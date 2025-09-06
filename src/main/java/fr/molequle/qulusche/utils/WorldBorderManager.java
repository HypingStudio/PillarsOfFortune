package fr.molequle.qulusche.utils;

import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.WorldBorder;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

/**
 * Gestionnaire de WorldBorder compatible avec Folia
 * Utilise les schedulers régionaux de Folia pour une meilleure performance
 */
public class WorldBorderManager {
    
    private final Plugin plugin;
    private final Map<String, WorldBorderConfig> worldConfigs;
    private final Map<UUID, ScheduledTask> playerTasks;
    private final Map<String, ScheduledTask> worldTasks;
    
    public WorldBorderManager(Plugin plugin) {
        this.plugin = plugin;
        this.worldConfigs = new ConcurrentHashMap<>();
        this.playerTasks = new ConcurrentHashMap<>();
        this.worldTasks = new ConcurrentHashMap<>();
    }
    
    /**
     * Configuration pour une world border
     */
    public static class WorldBorderConfig {
        private double centerX;
        private double centerZ;
        private double size;
        private double damageAmount;
        private double damageBuffer;
        private int warningDistance;
        private int warningTime;
        
        public WorldBorderConfig(double centerX, double centerZ, double size) {
            this.centerX = centerX;
            this.centerZ = centerZ;
            this.size = size;
            this.damageAmount = 0.2;
            this.damageBuffer = 5.0;
            this.warningDistance = 5;
            this.warningTime = 15;
        }
        
        // Getters et setters
        public double getCenterX() { return centerX; }
        public void setCenterX(double centerX) { this.centerX = centerX; }
        
        public double getCenterZ() { return centerZ; }
        public void setCenterZ(double centerZ) { this.centerZ = centerZ; }
        
        public double getSize() { return size; }
        public void setSize(double size) { this.size = size; }
        
        public double getDamageAmount() { return damageAmount; }
        public void setDamageAmount(double damageAmount) { this.damageAmount = damageAmount; }
        
        public double getDamageBuffer() { return damageBuffer; }
        public void setDamageBuffer(double damageBuffer) { this.damageBuffer = damageBuffer; }
        
        public int getWarningDistance() { return warningDistance; }
        public void setWarningDistance(int warningDistance) { this.warningDistance = warningDistance; }
        
        public int getWarningTime() { return warningTime; }
        public void setWarningTime(int warningTime) { this.warningTime = warningTime; }
    }
    
    /**
     * Configure la world border pour un monde spécifique
     */
    public void setupWorldBorder(World world, WorldBorderConfig config) {
        String worldName = world.getName();
        worldConfigs.put(worldName, config);
        
        // Utilisation du scheduler global pour les modifications de world border
        plugin.getServer().getGlobalRegionScheduler().run(plugin, task -> {
            WorldBorder border = world.getWorldBorder();
            border.setCenter(config.getCenterX(), config.getCenterZ());
            border.setSize(config.getSize());
            border.setDamageAmount(config.getDamageAmount());
            border.setDamageBuffer(config.getDamageBuffer());
            border.setWarningDistance(config.getWarningDistance());
            border.setWarningTime(config.getWarningTime());
        });
    }
    
    /**
     * Modifie la taille de la world border avec animation
     */
    public void setWorldBorderSize(World world, double newSize, long timeInSeconds) {
        WorldBorderConfig config = worldConfigs.get(world.getName());
        if (config != null) {
            config.setSize(newSize);
        }
        
        plugin.getServer().getGlobalRegionScheduler().run(plugin, task -> {
            WorldBorder border = world.getWorldBorder();
            border.setSize(newSize, timeInSeconds);
        });
    }
    
    /**
     * Déplace le centre de la world border avec animation
     */
    public void setWorldBorderCenter(World world, double x, double z) {
        WorldBorderConfig config = worldConfigs.get(world.getName());
        if (config != null) {
            config.setCenterX(x);
            config.setCenterZ(z);
        }
        
        plugin.getServer().getGlobalRegionScheduler().run(plugin, task -> {
            WorldBorder border = world.getWorldBorder();
            border.setCenter(x, z);
        });
    }
    
    /**
     * Vérifie si une location est dans la world border
     */
    public void isInsideBorder(World world, Location location, Consumer<Boolean> callback) {
        plugin.getServer().getRegionScheduler().run(plugin, location, task -> {
            WorldBorder border = world.getWorldBorder();
            boolean inside = border.isInside(location);
            callback.accept(inside);
        });
    }
    
    /**
     * Téléporte un joueur à une position sûre s'il est en dehors de la border
     */
    public void teleportToSafeLocation(Player player) {
        Location playerLoc = player.getLocation();
        World world = playerLoc.getWorld();
        
        if (world == null) return;
        
        plugin.getServer().getRegionScheduler().run(plugin, playerLoc, task -> {
            WorldBorder border = world.getWorldBorder();
            
            if (!border.isInside(playerLoc)) {
                Location center = border.getCenter();
                Location safeLocation = world.getHighestBlockAt(center).getLocation().add(0, 1, 0);
                
                // Téléportation sur le thread principal de la région
                player.teleport(safeLocation);
                player.sendMessage("§cVous avez été téléporté car vous étiez en dehors de la world border!");
            }
        });
    }
    
    /**
     * Démarre la surveillance d'un joueur pour la world border
     */
    public void startPlayerMonitoring(Player player) {
        UUID playerId = player.getUniqueId();
        
        // Annule la tâche existante si elle existe
        stopPlayerMonitoring(player);
        
        ScheduledTask task = plugin.getServer().getRegionScheduler().runAtFixedRate(
            plugin, 
            player.getLocation(),
            scheduledTask -> {
                if (!player.isOnline()) {
                    scheduledTask.cancel();
                    playerTasks.remove(playerId);
                    return;
                }
                
                Location loc = player.getLocation();
                World world = loc.getWorld();
                if (world == null) return;
                
                WorldBorder border = world.getWorldBorder();
                if (!border.isInside(loc)) {
                    // Le joueur est en dehors de la border
                    double distance = getDistanceFromBorder(loc, border);
                    
                    if (distance > 10) {
                        // Téléporte si trop loin
                        teleportToSafeLocation(player);
                    } else {
                        // Avertissement
                        player.sendMessage("§eAttention! Vous approchez de la limite du monde!");
                        
                        // Applique des dégâts si configuré
                        if (distance > border.getDamageBuffer()) {
                            player.damage(border.getDamageAmount());
                        }
                    }
                }
            },
            1L, // Délai initial (1 tick)
            20L  // Période (20 ticks = 1 seconde)
        );
        
        playerTasks.put(playerId, task);
    }
    
    /**
     * Arrête la surveillance d'un joueur
     */
    public void stopPlayerMonitoring(Player player) {
        UUID playerId = player.getUniqueId();
        ScheduledTask task = playerTasks.remove(playerId);
        if (task != null) {
            task.cancel();
        }
    }
    
    /**
     * Calcule la distance depuis la world border
     */
    private double getDistanceFromBorder(Location location, WorldBorder border) {
        double centerX = border.getCenter().getX();
        double centerZ = border.getCenter().getZ();
        double radius = border.getSize() / 2.0;
        
        double deltaX = Math.abs(location.getX() - centerX);
        double deltaZ = Math.abs(location.getZ() - centerZ);
        
        double distanceFromCenter = Math.sqrt(deltaX * deltaX + deltaZ * deltaZ);
        return Math.max(0, distanceFromCenter - radius);
    }
    
    /**
     * Démarre la surveillance globale d'un monde
     */
    public void startWorldMonitoring(World world, long intervalTicks) {
        String worldName = world.getName();
        
        // Annule la tâche existante
        stopWorldMonitoring(world);
        
        ScheduledTask task = plugin.getServer().getGlobalRegionScheduler().runAtFixedRate(
            plugin,
            scheduledTask -> {
                // Actions périodiques sur le monde (par exemple, réduction de border)
                WorldBorderConfig config = worldConfigs.get(worldName);
                if (config != null) {
                    // Logique personnalisée ici
                    // Exemple: réduire la border progressivement
                }
            },
            intervalTicks,
            intervalTicks
        );
        
        worldTasks.put(worldName, task);
    }
    
    /**
     * Arrête la surveillance d'un monde
     */
    public void stopWorldMonitoring(World world) {
        String worldName = world.getName();
        ScheduledTask task = worldTasks.remove(worldName);
        if (task != null) {
            task.cancel();
        }
    }
    
    /**
     * Nettoie toutes les tâches actives
     */
    public void cleanup() {
        // Annule toutes les tâches des joueurs
        playerTasks.values().forEach(ScheduledTask::cancel);
        playerTasks.clear();
        
        // Annule toutes les tâches des mondes
        worldTasks.values().forEach(ScheduledTask::cancel);
        worldTasks.clear();
        
        // Vide les configurations
        worldConfigs.clear();
    }
    
    /**
     * Obtient la configuration d'un monde
     */
    public WorldBorderConfig getWorldConfig(String worldName) {
        return worldConfigs.get(worldName);
    }
    
    /**
     * Vérifie si un joueur est surveillé
     */
    public boolean isPlayerMonitored(Player player) {
        return playerTasks.containsKey(player.getUniqueId());
    }
}