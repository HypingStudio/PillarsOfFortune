package fr.molequle.qulusche.listeners;

import fr.molequle.qulusche.Main;
import fr.molequle.qulusche.stats.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public class PlayerJoinListener implements Listener {

	@EventHandler
	public void onPlayerJoin(PlayerJoinEvent event) {
		Player player = event.getPlayer();
		PlayerStats.getPlayerStats(player.getUniqueId());

		event.setJoinMessage(null);
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (p.isOp()) {
				p.sendMessage("§7[§a+§7] " + player.getName());
			}
		}
	}
}
