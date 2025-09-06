package fr.molequle.qulusche.listeners;

import fr.molequle.qulusche.Main;
import fr.molequle.qulusche.game.Game;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.ServerLoadEvent;

import java.util.ArrayList;

public class ServerLoadListener implements Listener {

	@EventHandler
	public void onServerLoad(ServerLoadEvent event) {
		Main.setGame(new Game(Main.getInstance(), Main.getInstance().getServer().getWorlds().getFirst()));
	}
}
