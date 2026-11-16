package net.minecraft.world.storage.loot.functions;

import eag.shaded.gson.JsonDeserializationContext;
import eag.shaded.gson.JsonObject;
import eag.shaded.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.conditions.LootCondition;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;
import net.lax1dude.eaglercraft.v1_8.log4j.Logger;

public class Smelt extends LootFunction
{
    private static final Logger LOGGER = LogManager.getLogger();

    public Smelt(LootCondition[] conditionsIn)
    {
        super(conditionsIn);
    }

    public ItemStack apply(ItemStack stack, Random rand, LootContext context)
    {
        ItemStack itemstack = FurnaceRecipes.instance().getSmeltingResult(stack);

        if (itemstack == null)
        {
            LOGGER.warn("Couldn\'t smelt {} because there is no smelting recipe", new Object[] {stack});
            return stack;
        }
        else
        {
            ItemStack itemstack1 = itemstack.copy();
            itemstack1.stackSize = stack.stackSize;
            return itemstack1;
        }
    }

    public static class Serializer extends LootFunction.Serializer<Smelt>
    {
        protected Serializer()
        {
            super(new ResourceLocation("furnace_smelt"), Smelt.class);
        }

        public void serialize(JsonObject object, Smelt functionClazz, JsonSerializationContext serializationContext)
        {
        }

        public Smelt deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootCondition[] conditionsIn)
        {
            return new Smelt(conditionsIn);
        }
    }
}
