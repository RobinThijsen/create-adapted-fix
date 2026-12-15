package fr.patch.createadapted.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.serialization.Codec;
import com.simibubi.create.content.schematics.cannon.LaunchedItem;

import fr.patch.createadapted.ItemNbt;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;

@Mixin(value = LaunchedItem.class, remap = false)
public abstract class LaunchedItemMixin {
	@Redirect(method = "serializeNBT", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/nbt/CompoundTag;store(Ljava/lang/String;Lcom/mojang/serialization/Codec;Ljava/lang/Object;)V"))
	private <T> void registryfix$store(CompoundTag tag, String key, Codec<T> codec, T value,
		HolderLookup.Provider registries) {
		ItemNbt.store("Schematicannon launched item", tag, key, codec, value, registries);
	}

	@Redirect(method = "readNBT", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/nbt/CompoundTag;read(Ljava/lang/String;Lcom/mojang/serialization/Codec;)Ljava/util/Optional;"))
	private <T> Optional<T> registryfix$read(CompoundTag tag, String key, Codec<T> codec,
		CompoundTag outer, HolderLookup.Provider registries, HolderGetter<Block> blocks) {
		return ItemNbt.read("Schematicannon launched item", tag, key, codec, registries);
	}
}
