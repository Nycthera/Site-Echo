package com.siteecho;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class StoryBlock extends HorizontalDirectionalBlock {
    private static final VoxelShape CONSOLE = Shapes.or(
            box(1, 0, 1, 15, 2, 15), box(4, 2, 5, 12, 9, 12),
            box(1, 9, 2, 15, 11, 15), box(2, 11, 9, 14, 16, 13));
    private static final VoxelShape CORE = Shapes.or(
            box(0, 0, 0, 16, 3, 16), box(0, 13, 0, 16, 16, 16),
            box(2, 3, 2, 4, 13, 4), box(12, 3, 2, 14, 13, 4),
            box(2, 3, 12, 4, 13, 14), box(12, 3, 12, 14, 13, 14),
            box(5, 5, 5, 11, 11, 11));
    private static final VoxelShape[] CONSOLE_SHAPES = new VoxelShape[4];
    static {
        CONSOLE_SHAPES[0] = CONSOLE;
        for (int i = 1; i < 4; i++) {
            VoxelShape rotated = Shapes.empty();
            for (var a : CONSOLE_SHAPES[i - 1].toAabbs()) {
                rotated = Shapes.or(rotated, Shapes.box(1 - a.maxZ, a.minY, a.minX,
                        1 - a.minZ, a.maxY, a.maxX));
            }
            CONSOLE_SHAPES[i] = rotated;
        }
    }
    private final boolean core;

    public StoryBlock(boolean core, BlockBehaviour.Properties properties) {
        // Partial models must not hide the faces of the floor/wall behind their empty space.
        super(properties.noOcclusion());
        this.core = core;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (core) return CORE;
        return CONSOLE_SHAPES[switch (state.getValue(FACING)) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        }];
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND) return InteractionResult.PASS;
        if (core) StoryEvents.useCore(player, pos);
        else StoryEvents.useConsole(player, pos);
        return InteractionResult.CONSUME;
    }
}
