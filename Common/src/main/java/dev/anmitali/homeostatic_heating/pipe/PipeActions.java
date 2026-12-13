package dev.anmitali.homeostatic_heating.pipe;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import dev.anmitali.homeostatic_heating.item.ModItems;
import dev.anmitali.homeostatic_heating.item.ScrewdriverItem;

public final class PipeActions {

    public static final double REACH = 5.0;

    private PipeActions() {
    }

    public static InteractionResult place(UseOnContext context, boolean core) {
        Level level = context.getLevel();
        BlockPos clicked = context.getClickedPos();
        Direction face = context.getClickedFace();
        BlockPos target = core ? clicked : clicked.relative(face);
        Mount mount = core ? Mount.CORE : Mount.of(face.getOpposite());
        PipeKey key = new PipeKey(target, mount);
        PipeStore store = PipeStores.get(level);

        if (store.has(target, mount) || !Cells.isValid(level, key)) {
            return InteractionResult.FAIL;
        }

        if (level instanceof ServerLevel serverLevel) {
            store.put(target, mount, true);
            PipeStores.markDirty(serverLevel);
            PipeSync.nodeChanged(serverLevel, key, true, true);
            level.playSound(null, target, SoundEvents.COPPER_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);

            Player player = context.getPlayer();

            if (player == null || !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
        }

        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    public static boolean isRevealed(Player player) {
        return player.getMainHandItem().getItem() instanceof ScrewdriverItem || player.getOffhandItem().getItem() instanceof ScrewdriverItem;
    }

    public static PipePicker.Hit pickFor(Player player) {
        boolean revealed = isRevealed(player);

        if (!revealed && !(player.getMainHandItem().getItem() instanceof PickaxeItem)) {
            return null;
        }

        Level level = player.level();
        Vec3 eye = player.getEyePosition();
        Vec3 direction = player.getViewVector(1.0F);
        PipePicker.Hit hit = PipePicker.pick(level, eye, direction, REACH);

        if (hit == null) {
            return null;
        }

        BlockHitResult block = level.clip(new ClipContext(eye, eye.add(direction.scale(REACH)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));

        if (block.getType() == HitResult.Type.BLOCK && block.getLocation().distanceTo(eye) < hit.distance() - 1.0E-4) {
            return null;
        }

        if (!revealed) {
            PipeNode node = PipeStores.get(level).get(hit.key().pos(), hit.key().mount());

            if (node == null || node.isFastened()) {
                return null;
            }
        }

        return hit;
    }

    public static boolean useOnPipe(Player player, InteractionHand hand) {
        if (!(player.getItemInHand(hand).getItem() instanceof ScrewdriverItem)) {
            return false;
        }

        PipePicker.Hit hit = pickFor(player);

        if (hit == null) {
            return false;
        }

        if (player.level() instanceof ServerLevel level) {
            PipeKey key = hit.key();
            PipeNode node = PipeStores.get(level).get(key.pos(), key.mount());

            if (node != null) {
                boolean fastened = !node.isFastened();

                node.setFastened(fastened);
                PipeStores.markDirty(level);
                PipeSync.nodeChanged(level, key, true, fastened);
                level.playSound(null, key.pos(), fastened ? SoundEvents.CHAIN_PLACE : SoundEvents.CHAIN_BREAK, SoundSource.BLOCKS, 1.0F, 1.2F);
                player.displayClientMessage(Component.translatable(fastened ? "message.homeostatic_heating.pipe_fastened" : "message.homeostatic_heating.pipe_unfastened"), true);
            }
        }

        return true;
    }

    public static boolean attack(Player player) {
        PipePicker.Hit hit = pickFor(player);

        if (hit == null) {
            return false;
        }

        if (!(player.level() instanceof ServerLevel level)) {
            return true;
        }

        PipeKey key = hit.key();
        PipeNode node = PipeStores.get(level).get(key.pos(), key.mount());

        if (node == null) {
            return true;
        }

        if (!player.getAbilities().instabuild) {
            if (!(player.getMainHandItem().getItem() instanceof PickaxeItem)) {
                player.displayClientMessage(Component.translatable("message.homeostatic_heating.pipe_needs_pickaxe"), true);

                return true;
            }

            if (node.isFastened()) {
                player.displayClientMessage(Component.translatable("message.homeostatic_heating.pipe_still_fastened"), true);

                return true;
            }
        }

        removeNode(level, key);
        level.playSound(null, key.pos(), SoundEvents.COPPER_BREAK, SoundSource.BLOCKS, 1.0F, 1.0F);
        level.sendParticles(ParticleTypes.CRIT, hit.box().getCenter().x, hit.box().getCenter().y, hit.box().getCenter().z, 4, 0.1, 0.1, 0.1, 0.0);

        if (!player.getAbilities().instabuild) {
            ItemStack stack = new ItemStack(key.mount().isCore() ? ModItems.SLEEVE.get() : ModItems.PIPE.get());

            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }

        return true;
    }

    public static void dropNode(ServerLevel level, PipeKey key) {
        removeNode(level, key);
        Block.popResource(level, key.pos(), new ItemStack(key.mount().isCore() ? ModItems.SLEEVE.get() : ModItems.PIPE.get()));
    }

    private static void removeNode(ServerLevel level, PipeKey key) {
        PipeStores.get(level).remove(key.pos(), key.mount());
        PipeStores.markDirty(level);
        PipeSync.nodeChanged(level, key, false, false);
    }

}
