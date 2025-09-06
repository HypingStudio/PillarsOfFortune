package fr.molequle.qulusche.commands;

import fr.molequle.qulusche.Main;
import fr.molequle.qulusche.game.GameStatus;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.stream.Collectors;

public class StartCommand implements CommandExecutor {

	private static final String START_PERMISSION = "pillars_of_fortune.start";
	private static final int MIN_PLAYERS = 2;
	private static final int WORLD_SPACING = 1000;
	private static final int DEFAULT_Y_LEVEL = 63;

	private static final int DEFAULT_DURATION = 30;
	private static final int MIN_DURATION = 1;
	private static final int MAX_DURATION = 300;

	private static final String INVALID_DURATION_MESSAGE = ChatColor.RED + "Durée invalide ! Utilisez une valeur entre " + MIN_DURATION + " et " + MAX_DURATION + " secondes.";
	private static final String GAME_ALREADY_RUNNING_MESSAGE = ChatColor.RED + "Une partie est déjà en cours !";
	private static final String NOT_ENOUGH_PLAYERS_MESSAGE = ChatColor.RED + "Il faut au moins "+MIN_PLAYERS+" joueurs pour commencer une partie !";
	private static final String GAME_STARTED_MESSAGE = ChatColor.GREEN + "La partie commence, bonne chance a tous !";
	private static final String PERMISSION_DENIED_MESSAGE = ChatColor.RED + "Vous n'avez pas la permission d'utiliser cette commande !";

	@Override
	public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {

		// Vérification des permissions
		if (!sender.hasPermission(START_PERMISSION)) {
			sender.sendMessage(PERMISSION_DENIED_MESSAGE);
			return true;
		}

		Main plugin = Main.getInstance();
		GameStatus currentStatus = plugin.getGame().getStatus();

		// Vérification du statut du jeu
		if (!canStartGame(currentStatus)) {
			sender.sendMessage(GAME_ALREADY_RUNNING_MESSAGE);
			return true;
		}

		// Récupération des joueurs éligibles avec Stream API
		List<Player> eligiblePlayers = getEligiblePlayers();

		// Vérification du nombre minimum de joueurs
		if (eligiblePlayers.size() < MIN_PLAYERS) {
			sender.sendMessage(NOT_ENOUGH_PLAYERS_MESSAGE);
			return true;
		}

		int time = parseDuration(args, sender);
		if (time == -1) {
			return true;
		}

		try {
			// Génération de la location de spawn
			Location spawnLocation = generateSpawnLocation(plugin);

			// Démarrage de la partie
			plugin.getGame().start(spawnLocation, eligiblePlayers, time);

			// Message de confirmation
			String successMessage = String.format(GAME_STARTED_MESSAGE, eligiblePlayers.size());
			Bukkit.broadcastMessage(successMessage);

			return true;

		} catch (Exception e) {
			sender.sendMessage(ChatColor.RED + "Erreur lors du démarrage de la partie : " + e.getMessage());
			plugin.getLogger().severe("Erreur lors du démarrage de la partie : " + e.getMessage());
			return true;
		}
	}


	/**
	 * Vérifie si une partie peut être démarrée selon le statut actuel
	 */
	private boolean canStartGame(GameStatus status) {
		return status == GameStatus.WAITING || status == GameStatus.ENDED;
	}

	/**
	 * Récupère la liste des joueurs éligibles pour participer à la partie
	 */
	private List<Player> getEligiblePlayers() {
		return Bukkit.getOnlinePlayers().stream()
				.filter(player -> player.getGameMode() == GameMode.SURVIVAL)
				.filter(Player::isOnline) // Double vérification
				.collect(Collectors.toList());
	}

	/**
	 * Génère une location de spawn sécurisée pour la nouvelle partie
	 */
	private Location generateSpawnLocation(Main plugin) {
		int gameNumber = plugin.getGameNumber();

		// Calcul des coordonnées avec espacement
		double x = (gameNumber - 1) * WORLD_SPACING;
		double z = (gameNumber - 1) * WORLD_SPACING;

		// Vérification que le monde principal existe
		if (plugin.getServer().getWorlds().isEmpty()) {
			throw new IllegalStateException("Aucun monde disponible pour créer la partie");
		}

		return new Location(
				plugin.getServer().getWorlds().get(0), // Plus sûr que getFirst()
				x,
				DEFAULT_Y_LEVEL,
				z
		);
	}

	/**
	 * Parse la durée depuis les arguments de commande
	 * @param args Arguments de la commande
	 * @param sender Expéditeur de la commande
	 * @return La durée en secondes, ou -1 en cas d'erreur
	 */
	private int parseDuration(String[] args, CommandSender sender) {
		// Si aucun argument, utiliser la durée par défaut
		if (args.length == 0) {
			return DEFAULT_DURATION;
		}

		try {
			int duration = Integer.parseInt(args[0]);

			// Vérification des limites
			if (duration < MIN_DURATION || duration > MAX_DURATION) {
				sender.sendMessage(INVALID_DURATION_MESSAGE);
				return -1;
			}

			return duration;

		} catch (NumberFormatException e) {
			sender.sendMessage(INVALID_DURATION_MESSAGE);
			return -1;
		}
	}
}