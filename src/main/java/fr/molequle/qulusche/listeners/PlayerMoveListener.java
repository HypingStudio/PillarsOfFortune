package fr.molequle.qulusche.listeners;

import fr.molequle.qulusche.Main;
import fr.molequle.qulusche.game.Game;
import fr.molequle.qulusche.game.GameStatus;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

import static fr.molequle.qulusche.game.GameStatus.STARTING;

public class PlayerMoveListener implements Listener {

	@EventHandler
	public void onPlayerMove(PlayerMoveEvent event) {
		Player player = event.getPlayer();

		Game game = Main.getGame();
		if (game.getStatus() == STARTING) {
			event.setCancelled(true);
			return;
		}

		if (player.getLocation().getY() < -10) {
			player.damage(player.getMaxHealth(), DamageSource.builder(DamageType.OUT_OF_WORLD).build());
		}
	}
}
