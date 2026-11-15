package net.minecraft.world.storage.loot.properties;

import eag.shaded.gson.JsonDeserializationContext;
import eag.shaded.gson.JsonElement;
import eag.shaded.gson.JsonPrimitive;
import eag.shaded.gson.JsonSerializationContext;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;

public class EntityOnFire implements EntityProperty
{
    private final boolean onFire;

    public EntityOnFire(boolean onFireIn)
    {
        this.onFire = onFireIn;
    }

    public boolean testProperty(Random random, Entity entityIn)
    {
        return entityIn.isBurning() == this.onFire;
    }

    public static class Serializer extends EntityProperty.Serializer<EntityOnFire>
    {
        protected Serializer()
        {
            super(new ResourceLocation("on_fire"), EntityOnFire.class);
        }

        public JsonElement serialize(EntityOnFire property, JsonSerializationContext serializationContext)
        {
            return new JsonPrimitive(Boolean.valueOf(property.onFire));
        }

        public EntityOnFire deserialize(JsonElement element, JsonDeserializationContext deserializationContext)
        {
            return new EntityOnFire(JsonUtils.getBoolean(element, "on_fire"));
        }
    }
}
