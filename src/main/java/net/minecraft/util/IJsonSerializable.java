package net.minecraft.util;

import eag.shaded.gson.JsonElement;

public interface IJsonSerializable
{
    void fromJson(JsonElement json);

    /**
     * Gets the JsonElement that can be serialized.
     */
    JsonElement getSerializableElement();
}
