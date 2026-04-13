package com.nicholas.chemicalsynthesismod.distilling;

import com.google.common.collect.Lists;
import com.mojang.serialization.Codec;
import com.nicholas.chemicalsynthesismod.ModBlocks;
import com.nicholas.chemicalsynthesismod.ModRecipes;
import it.unimi.dsi.fastutil.objects.Reference2IntMap;
import it.unimi.dsi.fastutil.objects.Reference2IntOpenHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.StackedItemContents;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.RecipeCraftingHolder;
import net.minecraft.world.inventory.StackedContentsCompatible;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;

public class SmallStillBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer, RecipeCraftingHolder, StackedContentsCompatible {
    private static final int SLOT_INPUT = 0;
    private static final int SLOT_FUEL = 1;
    private static final int SLOT_RESULT = 2;
    private static final int[] SLOTS_FOR_UP = new int[]{0};
    private static final int[] SLOTS_FOR_DOWN = new int[]{2, 1};
    private static final int[] SLOTS_FOR_SIDES = new int[]{1};

    private static final Codec<Map<ResourceKey<Recipe<?>>, Integer>> RECIPES_USED_CODEC =
            Codec.unboundedMap(Recipe.KEY_CODEC, Codec.INT);

    protected NonNullList<ItemStack> items = NonNullList.withSize(3, ItemStack.EMPTY);
    int litTimeRemaining;
    int litTotalTime;
    int cookingTimer;
    int cookingTotalTime;

    protected final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case 0 -> SmallStillBlockEntity.this.litTimeRemaining;
                case 1 -> SmallStillBlockEntity.this.litTotalTime;
                case 2 -> SmallStillBlockEntity.this.cookingTimer;
                case 3 -> SmallStillBlockEntity.this.cookingTotalTime;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case 0 -> SmallStillBlockEntity.this.litTimeRemaining = value;
                case 1 -> SmallStillBlockEntity.this.litTotalTime = value;
                case 2 -> SmallStillBlockEntity.this.cookingTimer = value;
                case 3 -> SmallStillBlockEntity.this.cookingTotalTime = value;
            }
        }

        @Override
        public int getCount() {
            return 4;
        }
    };

    private final Reference2IntOpenHashMap<ResourceKey<Recipe<?>>> recipesUsed = new Reference2IntOpenHashMap<>();
    private final RecipeManager.CachedCheck<DistillationRecipeInput, DistillationRecipe> quickCheck =
            RecipeManager.createCheck(ModRecipes.DISTILLATION_RECIPE.get());

    public SmallStillBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlocks.SMALL_STILL_BLOCK_ENTITY.get(), pos, blockState);
    }

    private boolean isLit() {
        return this.litTimeRemaining > 0;
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.items = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.items);
        this.cookingTimer = input.getShortOr("cooking_time_spent", (short) 0);
        this.cookingTotalTime = input.getShortOr("cooking_total_time", (short) 0);
        this.litTimeRemaining = input.getShortOr("lit_time_remaining", (short) 0);
        this.litTotalTime = input.getShortOr("lit_total_time", (short) 0);
        this.recipesUsed.clear();
        this.recipesUsed.putAll(input.read("RecipesUsed", RECIPES_USED_CODEC).orElse(Map.of()));
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putShort("cooking_time_spent", (short) this.cookingTimer);
        output.putShort("cooking_total_time", (short) this.cookingTotalTime);
        output.putShort("lit_time_remaining", (short) this.litTimeRemaining);
        output.putShort("lit_total_time", (short) this.litTotalTime);
        ContainerHelper.saveAllItems(output, this.items);
        output.store("RecipesUsed", RECIPES_USED_CODEC, this.recipesUsed);
    }

    public static void serverTick(ServerLevel level, BlockPos pos, BlockState state, SmallStillBlockEntity entity) {
        boolean wasLit = entity.isLit();
        boolean changed = false;

        if (entity.isLit()) {
            entity.litTimeRemaining--;
        }

        ItemStack fuelStack = entity.items.get(SLOT_FUEL);
        ItemStack inputStack = entity.items.get(SLOT_INPUT);
        boolean hasInput = !inputStack.isEmpty();
        boolean hasFuel = !fuelStack.isEmpty();

        if (entity.isLit() || hasFuel && hasInput) {
            DistillationRecipeInput recipeInput = new DistillationRecipeInput(inputStack);
            RecipeHolder<DistillationRecipe> recipe = hasInput
                    ? entity.quickCheck.getRecipeFor(recipeInput, level).orElse(null)
                    : null;

            int maxStackSize = entity.getMaxStackSize();

            if (!entity.isLit() && canProcess(level.registryAccess(), recipe, recipeInput, entity.items, maxStackSize)) {
                entity.litTimeRemaining = entity.getBurnDuration(level.fuelValues(), fuelStack);
                entity.litTotalTime = entity.litTimeRemaining;
                if (entity.isLit()) {
                    changed = true;
                    if (hasFuel) {
                        var fuelItem = fuelStack.getItem();
                        fuelStack.shrink(1);
                        if (fuelStack.isEmpty()) {
                            entity.items.set(SLOT_FUEL, fuelItem.getCraftingRemainder());
                        }
                    }
                }
            }

            if (entity.isLit() && canProcess(level.registryAccess(), recipe, recipeInput, entity.items, maxStackSize)) {
                entity.cookingTimer++;
                if (entity.cookingTimer == entity.cookingTotalTime) {
                    entity.cookingTimer = 0;
                    entity.cookingTotalTime = getTotalCookTime(level, entity);
                    if (process(level.registryAccess(), recipe, recipeInput, entity.items, maxStackSize)) {
                        entity.setRecipeUsed(recipe);
                    }
                    changed = true;
                }
            } else {
                entity.cookingTimer = 0;
            }
        } else if (!entity.isLit() && entity.cookingTimer > 0) {
            entity.cookingTimer = Mth.clamp(entity.cookingTimer - 2, 0, entity.cookingTotalTime);
        }

        if (wasLit != entity.isLit()) {
            changed = true;
            state = state.setValue(AbstractFurnaceBlock.LIT, entity.isLit());
            level.setBlock(pos, state, 3);
        }

        if (changed) {
            setChanged(level, pos, state);
        }
    }

    private static boolean canProcess(
            RegistryAccess registryAccess,
            @Nullable RecipeHolder<DistillationRecipe> recipe,
            DistillationRecipeInput input,
            NonNullList<ItemStack> items,
            int maxStackSize
    ) {
        if (items.get(SLOT_INPUT).isEmpty() || recipe == null) {
            return false;
        }
        ItemStack result = recipe.value().assemble(input, registryAccess);
        if (result.isEmpty()) {
            return false;
        }
        ItemStack existingResult = items.get(SLOT_RESULT);
        if (existingResult.isEmpty()) {
            return true;
        }
        if (!ItemStack.isSameItemSameComponents(existingResult, result)) {
            return false;
        }
        return existingResult.getCount() < maxStackSize && existingResult.getCount() < existingResult.getMaxStackSize()
                || existingResult.getCount() < result.getMaxStackSize();
    }

    private static boolean process(
            RegistryAccess registryAccess,
            @Nullable RecipeHolder<DistillationRecipe> recipe,
            DistillationRecipeInput input,
            NonNullList<ItemStack> items,
            int maxStackSize
    ) {
        if (recipe == null || !canProcess(registryAccess, recipe, input, items, maxStackSize)) {
            return false;
        }
        ItemStack inputStack = items.get(SLOT_INPUT);
        ItemStack resultItem = recipe.value().assemble(input, registryAccess);
        ItemStack existingResult = items.get(SLOT_RESULT);

        if (existingResult.isEmpty()) {
            items.set(SLOT_RESULT, resultItem.copy());
        } else if (ItemStack.isSameItemSameComponents(existingResult, resultItem)) {
            existingResult.grow(1);
        }

        inputStack.shrink(1);
        return true;
    }

    private int getBurnDuration(FuelValues fuelValues, ItemStack stack) {
        return fuelValues.burnDuration(stack);
    }

    private static int getTotalCookTime(ServerLevel level, SmallStillBlockEntity entity) {
        DistillationRecipeInput input = new DistillationRecipeInput(entity.getItem(SLOT_INPUT));
        return entity.quickCheck.getRecipeFor(input, level)
                .map(r -> r.value().distillationTime())
                .orElse(200);
    }

    // --- WorldlyContainer ---

    @Override
    public int @NonNull [] getSlotsForFace(@NonNull Direction side) {
        if (side == Direction.DOWN) {
            return SLOTS_FOR_DOWN;
        }
        return side == Direction.UP ? SLOTS_FOR_UP : SLOTS_FOR_SIDES;
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NonNull ItemStack stack, @Nullable Direction direction) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NonNull ItemStack stack, @NonNull Direction direction) {
        return direction != Direction.DOWN || slot != SLOT_FUEL || stack.is(Items.WATER_BUCKET) || stack.is(Items.BUCKET);
    }

    // --- Container ---

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    protected @NonNull NonNullList<ItemStack> getItems() {
        return this.items;
    }

    @Override
    protected void setItems(@NonNull NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    public void setItem(int slot, @NonNull ItemStack stack) {
        ItemStack existing = this.items.get(slot);
        boolean sameItem = !stack.isEmpty() && ItemStack.isSameItemSameComponents(existing, stack);
        this.items.set(slot, stack);
        stack.limitSize(this.getMaxStackSize(stack));
        if (slot == SLOT_INPUT && !sameItem && this.level instanceof ServerLevel serverLevel) {
            this.cookingTotalTime = getTotalCookTime(serverLevel, this);
            this.cookingTimer = 0;
            this.setChanged();
        }
    }

    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
        if (slot == SLOT_RESULT) {
            return false;
        }
        if (slot == SLOT_FUEL) {
            ItemStack fuelSlot = this.items.get(SLOT_FUEL);
            return this.level != null && this.level.fuelValues().isFuel(stack)
                    || stack.is(Items.BUCKET) && !fuelSlot.is(Items.BUCKET);
        }
        return true;
    }

    // --- Name ---

    @Override
    protected @NonNull Component getDefaultName() {
        return Component.translatable("block.chemicalsynthesismod.small_still");
    }

    // --- Menu ---

    @Override
    protected @NonNull AbstractContainerMenu createMenu(int id, @NonNull Inventory player) {
        return new DistillationMenu(id, player, this, this.dataAccess);
    }

    // --- Recipe tracking ---

    @Override
    public void setRecipeUsed(@Nullable RecipeHolder<?> recipe) {
        if (recipe != null) {
            this.recipesUsed.addTo(recipe.id(), 1);
        }
    }

    @Override
    public @Nullable RecipeHolder<?> getRecipeUsed() {
        return null;
    }

    @Override
    public void awardUsedRecipes(@NonNull Player player, @NonNull List<ItemStack> items) {
    }

    public void awardUsedRecipesAndPopExperience(ServerPlayer player) {
        List<RecipeHolder<?>> list = this.getRecipesToAwardAndPopExperience(player.level(), player.position());
        player.awardRecipes(list);
        for (RecipeHolder<?> recipe : list) {
            player.triggerRecipeCrafted(recipe, this.items);
        }
        this.recipesUsed.clear();
    }

    public List<RecipeHolder<?>> getRecipesToAwardAndPopExperience(ServerLevel level, Vec3 pos) {
        List<RecipeHolder<?>> list = Lists.newArrayList();
        for (Reference2IntMap.Entry<ResourceKey<Recipe<?>>> entry : this.recipesUsed.reference2IntEntrySet()) {
            level.recipeAccess().byKey(entry.getKey()).ifPresent(list::add);
        }
        return list;
    }

    @Override
    public void fillStackedContents(@NonNull StackedItemContents contents) {
        for (ItemStack item : this.items) {
            contents.accountStack(item);
        }
    }

    @Override
    public void preRemoveSideEffects(@NonNull BlockPos pos, @NonNull BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level instanceof ServerLevel serverLevel) {
            this.getRecipesToAwardAndPopExperience(serverLevel, Vec3.atCenterOf(pos));
        }
    }
}
