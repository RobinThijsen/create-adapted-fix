package fr.patch.createadapted.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import com.simibubi.create.content.logistics.vault.ItemVaultBlockEntity;
import com.simibubi.create.content.logistics.vault.ItemVaultCTBehaviour;

import fr.patch.createadapted.PatchLog;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Chunk meshes are built on worker threads, which must only read the snapshot they are given.
 * The vault model looked up its controller in the live level instead. On a client, that lookup can create block
 * entities, so it could modify a chunk from a worker thread while the chunk was still loading.
 */
@Mixin(value = ItemVaultCTBehaviour.class, remap = false)
public abstract class ItemVaultCTBehaviourMixin {
	@Redirect(method = "hasCompleteFaceSection", at = @At(value = "INVOKE",
		target = "Lcom/simibubi/create/content/logistics/vault/ItemVaultBlockEntity;getControllerBE()Lcom/simibubi/create/content/logistics/vault/ItemVaultBlockEntity;"))
	private ItemVaultBlockEntity registryfix$controllerFromSnapshot(ItemVaultBlockEntity vault,
		BlockAndTintGetter snapshot, BlockPos pos, BlockState state) {
		PatchLog.active("Item Vault model");
		BlockPos controller = vault.getController();
		// The snapshot covers one section (16 blocks) around the one being built. Vaults are at most 9 blocks long.
		if (controller == null || Math.abs(controller.getX() - pos.getX()) > 15
			|| Math.abs(controller.getY() - pos.getY()) > 15 || Math.abs(controller.getZ() - pos.getZ()) > 15)
			return null;
		return snapshot.getBlockEntity(controller) instanceof ItemVaultBlockEntity found ? found : null;
	}
}
