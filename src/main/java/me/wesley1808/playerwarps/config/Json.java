package me.wesley1808.playerwarps.config;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

import java.lang.reflect.Type;

public class Json {
    private static final HolderLookup.Provider PROVIDER = RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);

    public static final Gson CONFIG = new GsonBuilder()
            .registerTypeHierarchyAdapter(Identifier.class, new CodecSerializer<>(Identifier.CODEC))
            .registerTypeAdapter(new TypeToken<ResourceKey<Level>>() {
            }.getType(), new CodecSerializer<>(Level.RESOURCE_KEY_CODEC))
            .disableHtmlEscaping()
            .setPrettyPrinting()
            .create();

    public static final Gson PLAYER_WARPS = new GsonBuilder()
            .registerTypeHierarchyAdapter(BlockPos.class, new CodecSerializer<>(BlockPos.CODEC))
            .registerTypeHierarchyAdapter(Identifier.class, new CodecSerializer<>(Identifier.CODEC))
            .registerTypeHierarchyAdapter(Item.class, new RegistrySerializer<>(BuiltInRegistries.ITEM))
            .registerTypeAdapter(new TypeToken<ResourceKey<Level>>() {
            }.getType(), new CodecSerializer<>(Level.RESOURCE_KEY_CODEC))
            .disableHtmlEscaping()
            .create();

    private record RegistrySerializer<T>(Registry<T> registry) implements JsonSerializer<T>, JsonDeserializer<T> {
        @Override
        public T deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            if (json.isJsonPrimitive()) {
                return this.registry.getValue(Identifier.tryParse(json.getAsString()));
            }
            return null;
        }

        @Override
        public JsonElement serialize(T src, Type typeOfSrc, JsonSerializationContext context) {
            Identifier id = this.registry.getKey(src);
            return id == null ? JsonNull.INSTANCE : new JsonPrimitive(id.toString());
        }
    }

    private record CodecSerializer<T>(Codec<T> codec) implements JsonSerializer<T>, JsonDeserializer<T> {
        @Override
        public T deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
            var result = this.codec.decode(serializationContext(), json);
            return result.getOrThrow().getFirst();
        }

        @Override
        public JsonElement serialize(T src, Type typeOfSrc, JsonSerializationContext context) {
            return src == null ? JsonNull.INSTANCE : this.codec.encodeStart(serializationContext(), src).getOrThrow();
        }

        private RegistryOps<JsonElement> serializationContext() {
            return PROVIDER.createSerializationContext(JsonOps.INSTANCE);
        }
    }
}
