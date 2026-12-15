package fr.patch.createadapted;

import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

/**
 * Reads and writes an item using the world registries.
 * Enchantments come from datapacks, so encoding them fails without those registries.
 */
public final class ItemNbt {
	private static final Logger LOGGER = LoggerFactory.getLogger("Create Adapted Registry Fix");
	private static final Set<String> ACTIVE = ConcurrentHashMap.newKeySet();

	private ItemNbt() {}

	public static <T> void store(String where, CompoundTag tag, String key, Codec<T> codec, T value,
		HolderLookup.Provider registries) {
		logOnce(where);
		DataResult<Tag> result = codec.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), value);
		tag.put(key, result.getOrThrow());
	}

	public static <T> Optional<T> read(String where, CompoundTag tag, String key, Codec<T> codec,
		HolderLookup.Provider registries) {
		logOnce(where);
		Tag stored = tag.get(key);
		if (stored == null)
			return Optional.empty();
		DataResult<T> result = codec.parse(registries.createSerializationContext(NbtOps.INSTANCE), stored);
		Optional<T> value = result.result();
		if (value.isEmpty())
			LOGGER.error("{}: unreadable item in '{}': {}", where, key, stored);
		return value;
	}

	private static void logOnce(String where) {
		if (ACTIVE.add(where))
			LOGGER.info("Fix active: {}", where);
	}
}
