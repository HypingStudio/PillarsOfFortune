package fr.molequle.qulusche.listeners;

import fr.molequle.qulusche.Main;
import fr.molequle.qulusche.game.Game;
import fr.molequle.qulusche.game.GameStatus;
import fr.molequle.qulusche.stats.PlayerStats;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

import org.bukkit.entity.Projectile;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerDeathListener implements Listener {

	// Stockage des derniers attaquants
	private static final Map<UUID, AttackerInfo> lastAttackers = new HashMap<>();
	private static final long ATTACKER_TIMEOUT = 10000; // 10 secondes

	@EventHandler
	public void onPlayerDamage(EntityDamageByEntityEvent event) {
		if (!(event.getEntity() instanceof Player)) return;

		Player victim = (Player) event.getEntity();
		Player attacker = getAttacker(event);

		if (attacker != null && !attacker.equals(victim)) {
			lastAttackers.put(victim.getUniqueId(), new AttackerInfo(attacker.getUniqueId(), System.currentTimeMillis()));
		}
	}

	@EventHandler
	public void onPlayerDeath(EntityDamageEvent event) {
		if (!(event.getEntity() instanceof Player)) return;

		Player player = (Player) event.getEntity();

		Game game = Main.getGame();
		if (game.getStatus() != GameStatus.IN_PROGRESS) {
			event.setCancelled(true);
			return;
		}

		if (!game.getAlivePlayers().contains(player)) {
			if (event.getCause() == EntityDamageEvent.DamageCause.WORLD_BORDER) {
				Main.getInstance().getFoliaLib().getScheduler().runAtEntityLater(player, () -> {
					player.teleportAsync(game.getLocation().clone().add(0.5, 168, 0.5));
				}, 1L);
			}
			event.setCancelled(true);
			return;
		}

		if (player.getHealth() - event.getFinalDamage() <= 0) {
			Player lastAttacker = getLastAttacker(player);

			String deathMessage;
			if (lastAttacker != null) {
				Main.getInstance().getLogger().warning("Player " + player.getName() +
						" has been killed by " + event.getCause() + " (last attacker: " + lastAttacker.getName() + ")");
				deathMessage = player.getName() + " est mort par " + event.getCause().toString().toLowerCase() +
						" (dernier attaquant: " + lastAttacker.getName() + ")";
				PlayerStats.getPlayerStats(lastAttacker.getUniqueId()).addKill();
			} else {
				Main.getInstance().getLogger().warning("Player " + player.getName() + " has been killed by " + event.getCause());
				deathMessage = player.getName() + " est mort par " + event.getCause().toString().toLowerCase();
			}

			Main.getInstance().getServer().broadcastMessage(deathMessage);
			game.deadPlayer(player);

			event.setCancelled(true);

			lastAttackers.remove(player.getUniqueId());
		}
	}

	@EventHandler
	public void onPlayerQuit(PlayerQuitEvent event) {
		// Nettoyer quand un joueur quitte
		lastAttackers.remove(event.getPlayer().getUniqueId());
	}

	private Player getAttacker(EntityDamageByEntityEvent event) {
		if (event.getDamager() instanceof Player) {
			return (Player) event.getDamager();
		} else if (event.getDamager() instanceof Projectile) {
			Projectile projectile = (Projectile) event.getDamager();
			if (projectile.getShooter() instanceof Player) {
				return (Player) projectile.getShooter();
			}
		}
		return null;
	}

	private Player getLastAttacker(Player victim) {
		AttackerInfo info = lastAttackers.get(victim.getUniqueId());

		if (info == null) return null;

		// Vérifier le timeout
		if (System.currentTimeMillis() - info.timestamp > ATTACKER_TIMEOUT) {
			lastAttackers.remove(victim.getUniqueId());
			return null;
		}

		return Main.getInstance().getServer().getPlayer(info.attackerUUID);
	}

	// Classe interne pour stocker les informations d'attaquant
	private static class AttackerInfo {
		final UUID attackerUUID;
		final long timestamp;

		AttackerInfo(UUID attackerUUID, long timestamp) {
			this.attackerUUID = attackerUUID;
			this.timestamp = timestamp;
		}
	}
}
