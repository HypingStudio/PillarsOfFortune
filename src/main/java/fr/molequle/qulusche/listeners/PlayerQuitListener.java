package fr.molequle.qulusche.listeners;

import fr.molequle.qulusche.Main;
import fr.molequle.qulusche.game.Game;
import fr.molequle.qulusche.game.GameStatus;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerQuitListener implements Listener {

	private final Map<UUID, String> kickedPlayers = new HashMap<>();

	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent event) {
		Player player = event.getPlayer();

		event.setQuitMessage(null);
		String quitReason = getQuitReason(event);
		for (Player p : Bukkit.getOnlinePlayers()) {
			if (p.isOp()) {
				p.sendMessage("§7[§c-§7] " + player.getName());
			}
		}

		Game game = Main.getGame();
		if (game != null && game.getStatus() == GameStatus.IN_PROGRESS)
			game.deadPlayer(player);
	}

	@EventHandler
	public void onPlayerKick(PlayerKickEvent event) {
		kickedPlayers.put(event.getPlayer().getUniqueId(), event.getReason());
	}

	public String getQuitReason(PlayerQuitEvent event) {
		PlayerQuitEvent.QuitReason reason = event.getReason();

		if (reason == PlayerQuitEvent.QuitReason.DISCONNECTED) {
			return "Disconnected normally";
		} else if (reason == PlayerQuitEvent.QuitReason.KICKED) {
			String kickReason = kickedPlayers.get(event.getPlayer().getUniqueId());
			kickedPlayers.remove(event.getPlayer().getUniqueId());
			if (kickReason != null) return "Kicked for: " + kickReason;
			else return "Kicked";
		} else if (reason == PlayerQuitEvent.QuitReason.TIMED_OUT) {
			return "Timed out";
		} else if (reason == PlayerQuitEvent.QuitReason.ERRONEOUS_STATE) {
			return "Erroneous state";
		} else {
			return "Unknown reason";
		}
	}
}
