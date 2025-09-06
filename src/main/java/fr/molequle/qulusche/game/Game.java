package fr.molequle.qulusche.game;

import fr.molequle.qulusche.Main;
import fr.molequle.qulusche.stats.PlayerStats;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import lombok.Getter;
import org.bukkit.*;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class Game {

	private Random random = new Random();
	private Plugin plugin;
	private World world;

	@Getter
	private Location location;

	@Getter
	private GameStatus status = GameStatus.WAITING;

	@Getter
	private List<Player> alivePlayers = new ArrayList<>();
	private List<Player> deadPlayers = new ArrayList<>();

	@Getter
	private List<Entity> spawnedEntities = new ArrayList<>();

	public Game(Plugin plugin, World world) {
		this.plugin = plugin;
		this.world = world;
	}

	public void start(Location location, List<Player> players, int countdownSeconds) {
		this.location = location;
		this.alivePlayers.clear();
		this.spawnedEntities.clear();

		plugin.getLogger().info("Starting game...");
		this.status = GameStatus.STARTING;

		List<Location> pillars = createPillarsInSquare(location, 10);

		plugin.getServer().getRegionScheduler().run(plugin, location,
				task -> {
					world.getWorldBorder().setDamageAmount(0);
					world.getWorldBorder().setCenter(location.clone().add(-5, 0, -5));
					world.getWorldBorder().setSize(115);
				}
		);

		for (Player player : players) {
			Main.getInstance().getFoliaLib().getScheduler().runAtEntityLater(player, () -> {
				if (!player.isOnline()) return;

				alivePlayers.add(player);

				Location pillarLocation = pillars.get(random.nextInt(pillars.size()));
				pillars.remove(pillarLocation);

				player.setGameMode(GameMode.SURVIVAL);
				player.getInventory().clear();
				player.setHealth(20);
				player.setFoodLevel(20);
				player.setCollidable(true);
				player.setInvulnerable(false);

//				player.getScheduler().run(plugin, task -> {
					player.getInventory().addItem(new ItemStack(Material.COOKED_BEEF));
					player.getInventory().addItem(new ItemStack(Material.COOKED_BEEF));
					player.getInventory().addItem(new ItemStack(Material.COOKED_BEEF));
//				}, null);

				player.teleportAsync(pillarLocation.clone().add(0.5, 33, 0.5));

				player.sendMessage("La partie commence ! Bonne chance !");
			},1L);
		}

		this.status = GameStatus.IN_PROGRESS;
		plugin.getLogger().info("Game started with " + alivePlayers.size() + " players.");

		startGiveTask(countdownSeconds);


		plugin.getServer().getRegionScheduler().runDelayed(plugin, location,
				task -> {
					world.getWorldBorder().setDamageAmount(2);
					world.getWorldBorder().setCenter(location.clone().add(-5, 0, -5));
					world.getWorldBorder().setSize(10, 60 * 20);
				}, 20L
		);
	}

	public void stop(GameEndingReason reason) {
		stopGiveTask();

		Main.getInstance().setGameNumber(Main.getInstance().getGameNumber() + 1);

		Location spawnLocation = location.clone();
		spawnLocation.setY(170);
		spawnLocation.add(0.5, 0, 0.5);

		for (Player player : Bukkit.getOnlinePlayers()) {
			Main.getInstance().getFoliaLib().getScheduler().runAtEntityLater(player, () -> {

				if (player.getGameMode() == GameMode.SURVIVAL) {
					player.getInventory().clear();
					player.setCollidable(false);
					player.teleportAsync(spawnLocation);

					// Try again to be sure?
					Main.getInstance().getFoliaLib().getScheduler().runAtEntityLater(player, () -> {
						player.getInventory().clear();
						player.setCollidable(true);

						player.teleportAsync(spawnLocation);
					}, 1L);
				}

				player.sendMessage(ChatColor.GREEN + alivePlayers.getFirst().getName() + " a gagné la partie !");
			}, 1L);
		}

		PlayerStats.getPlayerStats(alivePlayers.getFirst().getUniqueId()).addWin();

		for (Entity entity : spawnedEntities) {
			if (entity != null && !entity.isDead()) {
				plugin.getServer().getRegionScheduler().run(plugin, entity.getLocation(),
					task -> entity.remove()
				);
				spawnedEntities.remove(entity);
			}
		}

		Location finalSpawnLocation = spawnLocation;
		plugin.getServer().getGlobalRegionScheduler().run(plugin,
				task -> {
					world.getWorldBorder().setCenter(finalSpawnLocation);
					world.getWorldBorder().setSize(50);
					world.getWorldBorder().setDamageAmount(0);
				});

		this.status = GameStatus.ENDED;
		plugin.getLogger().info("Game ended. Reason: " + reason);
	}

	public void deadPlayer(Player player) {
		Location deadLocation = player.getLocation();
		List<ItemStack> itemsToDrop = Arrays.stream(player.getInventory().getContents())
				.filter(item -> item != null && !item.getType().isAir())
				.toList();

		for (ItemStack item : itemsToDrop) {
			if (item == null || item.getType().isAir()) continue;
			Main.getInstance().getServer().getRegionScheduler().run(Main.getInstance(), location,
				task -> player.getWorld().dropItemNaturally(deadLocation, item)
			);
		}

		if (alivePlayers.contains(player)) {
			alivePlayers.remove(player);
			deadPlayers.add(player);

			Main.getInstance().getFoliaLib().getScheduler().runAtEntityLater(player, () -> {
				player.setCollidable(true);
				player.getInventory().clear();
				player.teleportAsync(location.clone().add(0.5, 168, 0.5));
			}, 1L);
		}

		if (alivePlayers.size() <= 1) {
			stop(GameEndingReason.ALL_PLAYERS_DEAD);
		}
	}

	private List<Location> createPillarsInSquare(Location center, int spacing) {
		center = center.add((double) spacing /2, 0, (double) spacing /2);
		int playersCount = 100;
		int cols = (int) Math.ceil(Math.sqrt(playersCount));
		int rows = (int) Math.ceil((double) playersCount / cols);

		List<Location> pillars = new ArrayList<>();

		int index = 0;
		for (int row = 0; row < rows; row++) {
			for (int col = 0; col < cols; col++) {
				if (index >= playersCount) return pillars;

				double x = center.getX() + (col - cols / 2.0) * spacing;
				double z = center.getZ() + (row - rows / 2.0) * spacing;
				Location loc = new Location(center.getWorld(), x, center.getY(), z);
				for (int y = 0; y < 30; y++) {
					Location blockLocation = loc.clone().add(0, y, 0);
					plugin.getServer().getRegionScheduler().run(plugin, blockLocation,
							task -> {blockLocation.getBlock().setType(Material.BEDROCK);});
				}
				pillars.add(loc);
				index++;
			}
		}
		return  pillars;
	}

	private BossBar giveCountdownBar;
	private ScheduledTask giveTask;

	private void startGiveTask(int delaySeconds) {
		// Créer la bossbar
		giveCountdownBar = Bukkit.createBossBar(
				"Prochain give dans: " + delaySeconds + "s",
				BarColor.GREEN,
				BarStyle.SOLID
		);

		for (Player player : alivePlayers) {
			giveCountdownBar.addPlayer(player);
		}

		AtomicInteger countdown = new AtomicInteger(delaySeconds);

		giveTask = Bukkit.getAsyncScheduler().runAtFixedRate(
				plugin,
				task -> {
					int timeLeft = countdown.decrementAndGet();

					if (timeLeft >= 0) {
						double progress = (double) timeLeft / delaySeconds;
						BarColor color = timeLeft <= 5 ? BarColor.RED : (timeLeft <= 10 ? BarColor.YELLOW : BarColor.GREEN);

						Bukkit.getGlobalRegionScheduler().run(plugin, task1 -> {
							giveCountdownBar.setProgress(Math.max(0.0, progress));
							giveCountdownBar.setTitle("Prochain item dans: " + Math.max(0, timeLeft) + "s");
							giveCountdownBar.setColor(color);
						});
					}

					// Give des items quand le countdown atteint 0
					if (timeLeft == 0) {
						for (Player player : alivePlayers) {
							player.getScheduler().execute(plugin, () -> {
								ItemStack item = getRandomItem();
								player.getInventory().addItem(item);
							}, null, 0L);
						}

						// Réinitialiser le countdown
						countdown.set(delaySeconds);
					}
				},
				1, // Commence après 1 seconde
				1, // Se répète toutes les secondes
				TimeUnit.SECONDS
		);
	}

	// Méthode pour arrêter (à appeler à la fin du jeu)
	private void stopGiveTask() {
		if (giveTask != null) giveTask.cancel();
		if (giveCountdownBar != null) {
			giveCountdownBar.removeAll();
			giveCountdownBar = null;
		}
	}

	private ItemStack getRandomItem() {
		Material[] materials = Material.values();
		Random random = new Random();
		Material randomMaterial = materials[random.nextInt(materials.length)];
		if (randomMaterial.isAir() || !randomMaterial.isItem()) {
			return getRandomItem();
		}
		return new ItemStack(randomMaterial, 1);
	}
}