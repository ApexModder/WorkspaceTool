package net.covers1624.wstool.api.config;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import java.lang.reflect.Type;
import java.nio.file.Path;
import net.covers1624.quack.gson.JsonUtils;
import net.covers1624.wstool.api.Environment;

public sealed interface SerializedArg {
    String evaluate(Environment environment);

    record LiteralArg(String value) implements SerializedArg {
        @Override
        public String evaluate(Environment environment) {
            return value;
        }
    }

    record PathArg(Path path, boolean local) implements SerializedArg {
        @Override
        public String evaluate(Environment environment) {
            return (local ? environment.projectRoot().resolve(path) : path).toString();
        }
    }

    final class Deserializer implements JsonDeserializer<SerializedArg> {
        @Override
        public SerializedArg deserialize(JsonElement json, Type type, JsonDeserializationContext context) throws JsonParseException {
            if(json.isJsonPrimitive()) {
                return new LiteralArg(json.getAsString());
            }

            if(json.isJsonObject()) {
                var obj = json.getAsJsonObject();
                var path = Path.of(JsonUtils.getString(obj, "path"));
                var local = false;

                if(obj.has("local")) {
                    local = obj.get("local").getAsBoolean();
                }

                return new PathArg(path, local);
            }

            throw new JsonParseException("Expected literalArg or PathArg, got: " + json);
        }
    }
}
