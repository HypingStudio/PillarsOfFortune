package fr.molequle.qulusche.generator;

import org.bukkit.Material;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.generator.WorldInfo;

import java.util.Random;

public class VoidWorldGenerator extends ChunkGenerator {

	@Override
	public void generateNoise(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
		for (int x = 0; x < 16; x++) {
			for (int z = 0; z < 16; z++) {
				chunkData.setBlock(x, 163, z, Material.BARRIER);
			}
		}
	}

	@Override
	public void generateSurface(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
		// Ne rien mettre -> pas de surface
	}

	@Override
	public void generateBedrock(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
		// Ne rien mettre -> pas de bedrock
	}
}
