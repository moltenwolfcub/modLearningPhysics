package com.moltenwolfcub.physics.block;

import com.moltenwolfcub.physics.Menus;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.NonNull;

public class IoniserMenu extends AbstractContainerMenu {
    protected static final int SLOT_INPUT = 0;
    protected static final int SLOT_CHARGE = 1;
    protected static final int SLOT_RESULT = 2;
    private static final int SLOTS_COUNT = 3;

    private static final int CONTAINER_START = 0;
    private static final int CONTAINER_END = SLOTS_COUNT;
    private static final int INVENTORY_START = CONTAINER_END;
    private static final int INVENTORY_END = INVENTORY_START + Inventory.INVENTORY_SIZE;

    private static final int CONTAINER_START_X = 62;
    private static final int CONTAINER_START_Y = 17;
    private static final int INVENTORY_START_X = 8;
    private static final int INVENTORY_START_Y = 84;

    private final Container container;


    public IoniserMenu(final int containerId, final Inventory inventory) {
        this(containerId, inventory, new SimpleContainer(SLOTS_COUNT));
    }

    public IoniserMenu(final int containerId, final Inventory inventory, final Container container) {
        super(Menus.IONISER, containerId);
        checkContainerSize(container, SLOTS_COUNT);
        this.container = container;

        this.container.startOpen(inventory.player);

        this.addContainerSlots();
        this.addStandardInventorySlots(inventory, INVENTORY_START_X, INVENTORY_START_Y);
    }

    private void addContainerSlots() {
        this.addSlot(new Slot(this.container, SLOT_INPUT, CONTAINER_START_X, CONTAINER_START_Y));
        this.addSlot(new Slot(this.container, SLOT_CHARGE, CONTAINER_START_X + SLOT_SIZE, CONTAINER_START_Y));
        this.addSlot(new Slot(this.container, SLOT_RESULT, CONTAINER_START_X + 2*SLOT_SIZE, CONTAINER_START_Y));
    }

    @Override
    public @NonNull ItemStack quickMoveStack(@NonNull Player player, int slotIndex) {
        Slot slot = this.slots.get(slotIndex);

        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack clicked = stack.copy();

        if (slotIndex == SLOT_RESULT) {
            if (!this.moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, true)) {
                return ItemStack.EMPTY;
            }
            slot.onQuickCraft(stack, clicked);
        } else if (slotIndex < CONTAINER_END) {
            if (!this.moveItemStackTo(stack, INVENTORY_START, INVENTORY_END, false)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(stack, CONTAINER_START, CONTAINER_END, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }

        return clicked;
    }

    @Override
    public boolean stillValid(@NonNull Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public void removed(@NonNull Player player) {
        super.removed(player);
        this.container.stopOpen(player);
    }
}
