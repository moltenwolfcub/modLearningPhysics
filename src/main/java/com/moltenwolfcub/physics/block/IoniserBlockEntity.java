package com.moltenwolfcub.physics.block;

import com.moltenwolfcub.physics.Blocks;
import com.moltenwolfcub.physics.Items;
import com.moltenwolfcub.physics.Recipes;
import com.moltenwolfcub.physics.recipe.IoniserRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class IoniserBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    private NonNullList<ItemStack> items;
    protected static final int SLOT_INPUT = 0;
    protected static final int SLOT_CHARGE = 1;
    protected static final int SLOT_RESULT = 2;
    private static final int[] SLOTS_FOR_UP = new int[]{SLOT_INPUT};
    private static final int[] SLOTS_FOR_DOWN = new int[]{SLOT_RESULT};
    private static final int[] SLOTS_FOR_SIDES = new int[]{SLOT_CHARGE};
    private int progress;
    private int maxProgress;
    private int charge;
    protected final ContainerData dataAccess;


    public IoniserBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(Blocks.IONISER_BLOCK_ENTITY, worldPosition, blockState);
        this.items = NonNullList.withSize(3, ItemStack.EMPTY);
        this.dataAccess = new ContainerData() {
            @Override
            public int get(int dataId) {
                switch (dataId) {
                    case 0 -> {
                        return progress;
                    }
                    case 1 -> {
                        return maxProgress;
                    }
                    case 2 -> {
                        return charge;
                    }
                    default -> {
                        return 0;
                    }
                }
            }

            @Override
            public void set(int dataId, int value) {
                switch (dataId) {
                    case 0 -> progress = value;
                    case 1 -> maxProgress = value;
                    case 2 -> charge = value;
                }
            }

            @Override
            public int getCount() {
                return 3;
            }
        };
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items=items;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
        this.progress = input.getIntOr("progress", 0);
        this.maxProgress = input.getIntOr("maxProgress", 0);
        this.charge = input.getIntOr("charge", 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        output.putInt("charge", this.charge);
        output.putInt("maxProgress", this.maxProgress);
        output.putInt("progress", this.progress);
        ContainerHelper.saveAllItems(output, this.items);
        super.saveAdditional(output);
    }

    @Override
    public int[] getSlotsForFace(Direction direction) {
        if (direction == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        } else {
            return direction == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
        }
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack itemStack, @Nullable Direction direction) {
        return this.canPlaceItem(slot, itemStack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack itemStack, Direction direction) {
        return true;
    }

    @Override
    public boolean canPlaceItem(final int slot, final ItemStack itemStack) {
        if (slot == SLOT_RESULT) {
            return false;
        } else if (slot == SLOT_INPUT) {
            return true;
        } else if (slot == SLOT_CHARGE) {
            return itemStack.is(Items.ELECTRON);
        } else {
            return false;
        }
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.physics.ioniser");
    }

    @Override
    protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
        return new IoniserMenu(containerId, inventory, this, this.dataAccess);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, IoniserBlockEntity blockEntity) {
        if (level.isClientSide()) {
            return;
        }

        if (hasChargeItem(blockEntity)) {
            ItemStack chargeSlot = blockEntity.items.get(SLOT_CHARGE);
            blockEntity.charge++;
            chargeSlot.shrink(1);
            if (chargeSlot.isEmpty()) {
                blockEntity.setItem(SLOT_CHARGE, ItemStack.EMPTY);
            }
            blockEntity.setChanged();
        }

        Optional<RecipeHolder<IoniserRecipe>> recipeHolder = getRecipe(blockEntity);
        if (recipeHolder.isPresent()) {
            IoniserRecipe recipe = recipeHolder.get().value();
            ItemStack inputStack = blockEntity.items.get(SLOT_INPUT);
            ItemStack outputStack = blockEntity.items.get(SLOT_RESULT);
            ItemStack resultStack = recipe.assemble(new SingleRecipeInput(inputStack));

            if (blockEntity.charge >= recipe.chargeCost() && (outputStack.getItem() == resultStack.getItem() || outputStack.isEmpty()) &&
                    outputStack.getCount()+resultStack.getCount() <= resultStack.getMaxStackSize()) {
                blockEntity.maxProgress = recipe.processingTime();
                blockEntity.progress++;
                setChanged(level, pos, state);

                if (blockEntity.progress > blockEntity.maxProgress) {
                    craftItem(blockEntity, recipe);
                    setChanged(level, pos, state);
                }
            } else if (blockEntity.progress > 0) {
                blockEntity.progress--;
                setChanged(level, pos, state);
            }
        } else if (blockEntity.progress > 0) {
            blockEntity.progress = 0;
            setChanged(level, pos, state);
        }
    }

    private static boolean hasChargeItem(IoniserBlockEntity blockEntity) {
        return blockEntity.items.get(SLOT_CHARGE).is(Items.ELECTRON) && blockEntity.items.get(SLOT_CHARGE).getCount()>0;
    }

    private static Optional<RecipeHolder<IoniserRecipe>> getRecipe(IoniserBlockEntity entity) {
        ItemStack inputStack = entity.items.get(SLOT_INPUT);
        if (inputStack.isEmpty()) {
            return Optional.empty();
        }

        Level level = entity.level;
        if (level == null) {
            throw new NullPointerException("level can't be null");
        } else if (level.isClientSide()) {
            return Optional.empty();
        }

        SingleRecipeInput recipeInput = new SingleRecipeInput(inputStack);
        return ((ServerLevel) entity.level).recipeAccess().getRecipeFor(Recipes.IONISING, recipeInput, entity.level);

//        RecipeHolder<IoniserRecipe> recipe = recipeHolder.get();
//        ItemStack previewOutput = recipe.value().assemble(recipeInput);
//
//        return recipeHolder.isPresent();
    }

    private static void craftItem(IoniserBlockEntity entity, IoniserRecipe recipe) {
        entity.progress=0;
        entity.charge -= recipe.chargeCost();

        ItemStack inputStack = entity.items.get(SLOT_INPUT);
        ItemStack outputStack = entity.items.get(SLOT_RESULT);
        ItemStack resultStack = recipe.assemble(new SingleRecipeInput(inputStack));

        if (outputStack.isEmpty()) {
            entity.items.set(SLOT_RESULT, resultStack);
        } else {
            outputStack.grow(resultStack.count());
        }

        inputStack.shrink(1);
    }
}
