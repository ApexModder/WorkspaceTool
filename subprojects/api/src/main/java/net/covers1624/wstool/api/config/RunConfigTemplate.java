package net.covers1624.wstool.api.config;

import com.google.gson.annotations.SerializedName;
import net.covers1624.quack.collection.FastStream;
import net.covers1624.wstool.api.Environment;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.HashMap;
import java.util.Map;

/**
 * Created by covers1624 on 21/10/24.
 */
public record RunConfigTemplate(
        @Nullable String name,
        @SerializedName ("template")
        @Nullable String templateName,
        @Nullable Map<String, SerializedArg> config,
        @Nullable List<String> from,
        @SerializedName ("run_dir")
        @Nullable String runDir,
        @SerializedName ("main_class")
        @Nullable String mainClass,
        @Nullable List<SerializedArg> args,
        @SerializedName ("vm_args")
        @Nullable List<SerializedArg> vmArgs,
        @SerializedName ("sys_props")
        @Nullable Map<String, SerializedArg> sysProps,
        @Nullable Map<String, SerializedArg> env
) {

    public Map<String, String> config(Environment env) {
        return evaluate(env, config);
    }

    @Override
    public List<String> from() {
        return from != null ? from : List.of();
    }

    public List<String> args(Environment env) {
        return evaluate(env, args);
    }

    public List<String> vmArgs(Environment env) {
        return evaluate(env, vmArgs);
    }

    public Map<String, String> sysProps(Environment env) {
        return evaluate(env, sysProps);
    }

    public Map<String, String> env(Environment env) {
        return evaluate(env, this.env);
    }

    private static List<String> evaluate(Environment env, @Nullable List<SerializedArg> list) {
        if(list == null || list.isEmpty()) {
            return List.of();
        }

        return FastStream.of(list).map(arg -> arg.evaluate(env)).toList();
    }

    private static Map<String, String> evaluate(Environment env, @Nullable Map<String, SerializedArg> map) {
        if(map == null || map.isEmpty()) {
            return Map.of();
        }

        var result = new HashMap<String, String>(map.size());
        map.forEach((key, value) -> result.put(key, value.evaluate(env)));
        return result;
    }
}
