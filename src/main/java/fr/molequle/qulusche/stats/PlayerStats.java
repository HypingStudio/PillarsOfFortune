package fr.molequle.qulusche.stats;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PlayerStats {

	@Getter
    private final UUID playerUUID;

	@Getter
    private int kills;

	@Getter
    private int wins;

	@Getter
	public static Map<UUID, PlayerStats> playerStats = new ConcurrentHashMap<>();
    
    private PlayerStats(UUID playerUUID) {
        this.playerUUID = playerUUID;
        this.kills = 0;
        this.wins = 0;
    }

	public void addKill() {
		this.kills++;
		Bukkit.getLogger().info("Add kill to " + playerUUID + ". Total kills: " + kills);
	}

	public void addWin() {
		this.wins++;
		Bukkit.getLogger().info("Add win to " + playerUUID + ". Total wins: " + wins);
	}
    
    public int getTotalScore() {
		Bukkit.getLogger().info("Get total score for " + playerUUID + ": " + (kills + (wins * 10)));
        return kills + (wins * 10);
    }

	public static PlayerStats getPlayerStats(UUID playerUUID) {
		return playerStats.computeIfAbsent(playerUUID, PlayerStats::new);
	}
}