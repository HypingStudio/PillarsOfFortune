package fr.molequle.qulusche.listeners;

import fr.molequle.qulusche.Main;
import fr.molequle.qulusche.game.Game;
import fr.molequle.qulusche.game.GameStatus;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntitySpawnEvent;

public class EntitySpawnListener implements Listener {

	@EventHandler
	public void onEntitySpawn(EntitySpawnEvent event) {
		Game game = Main.getGame();
		if (game != null && game.getStatus() != null && game.getStatus().equals(GameStatus.IN_PROGRESS)) {
			game.getSpawnedEntities().add(event.getEntity());
		}

	}
}
