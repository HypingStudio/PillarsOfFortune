package fr.molequle.qulusche;

import com.tcoded.folialib.FoliaLib;
import fr.molequle.qulusche.commands.StartCommand;
import fr.molequle.qulusche.commands.TopStatsCommand;
import fr.molequle.qulusche.game.Game;
import fr.molequle.qulusche.generator.VoidWorldGenerator;
import fr.molequle.qulusche.listeners.*;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.Location;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;

public final class Main extends JavaPlugin {

	@Getter
	private static Main instance;

	@Getter @Setter
	private static Game game;

	@Getter @Setter
	private int gameNumber = 1;

	@Getter
	private FoliaLib foliaLib;

	@Override
	public void onEnable() {
		instance = this;
		foliaLib = new FoliaLib(this);

		getServer().getPluginManager().registerEvents(new PlayerDeathListener(), this);
		getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
		getServer().getPluginManager().registerEvents(new PlayerQuitListener(), this);
		getServer().getPluginManager().registerEvents(new ServerLoadListener(), this);
		getServer().getPluginManager().registerEvents(new PlayerMoveListener(), this);
		getServer().getPluginManager().registerEvents(new PlayerSendMessageListener(), this);

		getServer().getPluginCommand("start").setExecutor(new StartCommand());
		getServer().getPluginCommand("topstats").setExecutor(new TopStatsCommand());

		getLogger().info("The plugin 'Pillars Of Fortune' made by QuLusche is enabled!");
	}

	@Override
	public void onDisable() {
		instance = null;
		this.foliaLib.getScheduler().cancelAllTasks();
		getLogger().info("The plugin 'Pillars Of Fortune' made by QuLusche is disabled!");
	}

	@Override
	public ChunkGenerator getDefaultWorldGenerator(String worldName, String id) {
		return new VoidWorldGenerator();
	}
}
