package net.bro.larlito; // Поменяй на свой пакет, если отличается

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.jetbrains.annotations.Nullable;

public class ResearchTableBlock extends Block {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<TablePart> PART = EnumProperty.create("part", TablePart.class);

    public ResearchTableBlock(Properties properties) {
        super(properties);
        // По умолчанию блок считается левой частью и смотрит на Север
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PART, TablePart.LEFT));
    }

    // Проверяем, есть ли место справа от игрока для второй половинки стола
    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite(); // Чтобы стол смотрел на игрока
        BlockPos pos = context.getClickedPos();

        // Правая часть всегда будет строиться по часовой стрелке от направления блока
        Direction rightDir = facing.getClockWise();
        BlockPos rightPos = pos.relative(rightDir);
        Level level = context.getLevel();

        // Если соседний блок можно заменить (воздух, трава) и он в границах мира
        if (level.getBlockState(rightPos).canBeReplaced(context) && level.getWorldBorder().isWithinBounds(rightPos)) {
            return this.defaultBlockState().setValue(FACING, facing).setValue(PART, TablePart.LEFT);
        }

        return null; // Если вместо забито — стол просто не поставится
    }

    // Когда левую часть поставили, этот метод автоматически спавнит правую часть
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            Direction facing = state.getValue(FACING);
            BlockPos rightPos = pos.relative(facing.getClockWise());

            // Спавним правую половинку с тем же направлением, но ставим ей статус RIGHT
            level.setBlock(rightPos, state.setValue(PART, TablePart.RIGHT), 3);
        }
    }

    // Если ломаем одну половинку в креативе — убираем вторую
    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && player.isCreative()) {
            TablePart part = state.getValue(PART);
            Direction facing = state.getValue(FACING);

            // Находим, где была вторая половина
            Direction otherDir = part == TablePart.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
            BlockPos otherPos = pos.relative(otherDir);
            BlockState otherState = level.getBlockState(otherPos);

            if (otherState.is(this) && otherState.getValue(PART) != part) {
                level.setBlock(otherPos, Blocks.AIR.defaultBlockState(), 35);
                level.levelEvent(player, 2001, otherPos, Block.getId(otherState));
            }
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    // Если ломаем в выживании — дропаем предмет и подчищаем вторую половинку
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            TablePart part = state.getValue(PART);
            Direction facing = state.getValue(FACING);
            Direction otherDir = part == TablePart.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
            BlockPos otherPos = pos.relative(otherDir);
            BlockState otherState = level.getBlockState(otherPos);

            // Если соседний блок — это та же таблица и другая её часть, сносим её
            if (otherState.is(this) && otherState.getValue(PART) != part) {
                level.destroyBlock(otherPos, false);
            }
            super.onRemove(state, level, pos, newState, isMoving);
        }
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, PART);
    }

    // Наш кастомный тип данных для определения лево/право
    public enum TablePart implements StringRepresentable {
        LEFT("left"),
        RIGHT("right");

        private final String name;

        TablePart(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return this.name;
        }
    }
}