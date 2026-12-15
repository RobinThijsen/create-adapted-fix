package fr.patch.createadapted.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.mojang.serialization.Codec;
import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;

import fr.patch.createadapted.ItemNbt;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

@Mixin(value = SchematicannonBlockEntity.class, remap = false)
public abstract class SchematicannonBlockEntityMixin {
	@Redirect(method = "write", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/nbt/CompoundTag;store(Ljava/lang/String;Lcom/mojang/serialization/Codec;Ljava/lang/Object;)V"))
	private <T> void registryfix$store(CompoundTag tag, String key, Codec<T> codec, T value,
		CompoundTag outer, HolderLookup.Provider registries, boolean clientPacket) {
		ItemNbt.store("Schematicannon", tag, key, codec, value, registries);
	}

	@Redirect(method = "read", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/nbt/CompoundTag;read(Ljava/lang/String;Lcom/mojang/serialization/Codec;)Ljava/util/Optional;"))
	private <T> Optional<T> registryfix$read(CompoundTag tag, String key, Codec<T> codec,
		CompoundTag outer, HolderLookup.Provider registries, boolean clientPacket) {
		return ItemNbt.read("Schematicannon", tag, key, codec, registries);
	}
}
