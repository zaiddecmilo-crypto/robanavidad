package net.xmcstudio.robanavidad.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.xmcstudio.robanavidad.story.StoryManager;

/** Regalo maldito: al abrirlo (clic derecho) avanza la misión de los regalos. */
public class GiftBlock extends Block {
    public GiftBlock(Properties props) {
        super(props);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && level instanceof ServerLevel sl && player instanceof ServerPlayer sp) {
            StoryManager.onGiftOpened(sl, sp, pos);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
