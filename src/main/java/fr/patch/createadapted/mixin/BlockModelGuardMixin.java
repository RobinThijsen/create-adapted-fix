package fr.patch.createadapted.mixin;

import java.util.List;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import fr.patch.createadapted.PatchLog;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

/**
 * The block breaking overlay can render a Create model after its block has been replaced, usually by air.
 * The model then reads a property that the new block does not have, which crashes the client.
 * Create: Adapted 1.31 only guards belts against this. Here, the part is skipped instead.
 */
@Mixin(targets = {
	"com.simibubi.create.foundation.model.ModelSwapper$ConnectedTextureBlockStateModel",
	"com.simibubi.create.foundation.model.ModelSwapper$CopycatPanelBlockStateModel",
	"com.simibubi.create.foundation.model.ModelSwapper$CopycatStepBlockStateModel",
	"com.simibubi.create.foundation.model.ModelSwapper$TableClothBlockStateModel",
	"com.simibubi.create.foundation.model.ModelSwapper$TiltedTrackBlockStateModel",
	"com.simibubi.create.foundation.model.ModelSwapper$FluidTankBlockStateModel",
	"com.simibubi.create.foundation.model.ModelSwapper$ConnectedGirderBlockStateModel",
	"com.simibubi.create.foundation.model.ModelSwapper$PipeAttachmentBlockStateModel"
}, remap = false)
public abstract class BlockModelGuardMixin {
	/** Set while the original method runs inside the guard, so that it is not guarded twice. */
	@Unique
	private final ThreadLocal<Boolean> registryfix$guarded = new ThreadLocal<>();

	@Inject(method = "collectParts", at = @At("HEAD"), cancellable = true)
	private void registryfix$guardParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
		List<BlockStateModelPart> parts, CallbackInfo ci) {
		if (registryfix$guarded.get() != null)
			return;
		int size = parts.size();
		registryfix$guarded.set(true);
		try {
			((DelegateBlockStateModel) (Object) this).collectParts(level, pos, state, random, parts);
		} catch (IllegalArgumentException e) {
			parts.subList(size, parts.size()).clear();
			PatchLog.skippedModel(state, e);
		} finally {
			registryfix$guarded.remove();
		}
		ci.cancel();
	}

	@Inject(method = "createGeometryKey", at = @At("HEAD"), cancellable = true)
	private void registryfix$guardKey(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
		CallbackInfoReturnable<Object> cir) {
		if (registryfix$guarded.get() != null)
			return;
		registryfix$guarded.set(true);
		try {
			cir.setReturnValue(
				((DelegateBlockStateModel) (Object) this).createGeometryKey(level, pos, state, random));
		} catch (IllegalArgumentException e) {
			PatchLog.skippedModel(state, e);
			cir.setReturnValue(state);
		} finally {
			registryfix$guarded.remove();
		}
	}
}
