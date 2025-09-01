package fr.molequle.qulusche;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;

public final class Main extends JavaPlugin {

	@Getter
	private static Main instance;

	@Override
	public void onEnable() {
		instance = this;

		getLogger().info("The plugin 'Pillars Of Fortune' made by QuLusche is enabled!");
	}

	@Override
	public void onDisable() {
		instance = null;

		getLogger().info("The plugin 'Pillars Of Fortune' made by QuLusche is disabled!");
	}
}
