package net.minecraft.world.storage.loot.functions;

import eag.shaded.gson.JsonDeserializationContext;
import eag.shaded.gson.JsonObject;
import eag.shaded.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.item.ItemStack;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.storage.loot.LootContext;
import net.minecraft.world.storage.loot.RandomValueRange;
import net.minecraft.world.storage.loot.conditions.LootCondition;

public class SetCount extends LootFunction
{
    private final RandomValueRange countRange;

    public SetCount(LootCondition[] conditionsIn, RandomValueRange countRangeIn)
    {
        super(conditionsIn);
        this.countRange = countRangeIn;
    }

    public ItemStack apply(ItemStack stack, Random rand, LootContext context)
    {
        stack.stackSize = this.countRange.generateInt(rand);
        return stack;
    }

    public static class Serializer extends LootFunction.Serializer<SetCount>
    {
        protected Serializer()
        {
            super(new ResourceLocation("set_count"), SetCount.class);
        }

        public void serialize(JsonObject object, SetCount functionClazz, JsonSerializationContext serializationContext)
        {
            object.add("count", serializationContext.serialize(functionClazz.countRange));
        }

        public SetCount deserialize(JsonObject object, JsonDeserializationContext deserializationContext, LootCondition[] conditionsIn)
        {
            return new SetCount(conditionsIn, (RandomValueRange)JsonUtils.deserializeClass(object, "count", deserializationContext, RandomValueRange.class));
        }
    }
}
