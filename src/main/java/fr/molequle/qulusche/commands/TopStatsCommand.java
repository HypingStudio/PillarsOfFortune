package fr.molequle.qulusche.commands;

import fr.molequle.qulusche.stats.PlayerStats;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

public class TopStatsCommand implements CommandExecutor {

	@Override
	public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

		// Tri par score décroissant
		Map<UUID, PlayerStats> sorted = PlayerStats.getPlayerStats().entrySet().stream()
				.sorted(Map.Entry.<UUID, PlayerStats>comparingByValue(
						Comparator.comparingInt(PlayerStats::getTotalScore).reversed()
				))
				.collect(Collectors.toMap(
						Map.Entry::getKey,
						Map.Entry::getValue,
						(a, b) -> a,
						LinkedHashMap::new
				));

		sender.sendMessage("§6§lClassement des joueurs :");

		int rank = 1;
		for (Map.Entry<UUID, PlayerStats> entry : sorted.entrySet()) {
			OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayer(entry.getKey());
			PlayerStats stats = entry.getValue();

			sender.sendMessage("§e#" + rank + " §f" + offlinePlayer.getName() +
					" §7- Score: §a" + stats.getTotalScore());
			rank++;

			if (rank > 10) break; // Afficher seulement le top 10
		}

		return true;
	}
}