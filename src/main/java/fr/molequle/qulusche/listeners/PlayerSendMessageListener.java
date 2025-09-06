package fr.molequle.qulusche.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public class PlayerSendMessageListener implements Listener {

	@EventHandler
	public void onAsyncPlayerChatEvent(AsyncPlayerChatEvent event) {
		if (event.getPlayer().isOp())
			event.setFormat("§c" + event.getPlayer().getName() + " §8» §c" + event.getMessage());
		else {
			event.setCancelled(true);
			event.getPlayer().sendMessage("§cVous ne pouvez pas parler en jeu.");
		}
	}

	@EventHandler()
	public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
		if (!event.getPlayer().isOp()) {
			event.setCancelled(true);
			event.getPlayer().sendMessage("§cVous ne pouvez pas utiliser cette commande en jeu.");
		}
	}
}
