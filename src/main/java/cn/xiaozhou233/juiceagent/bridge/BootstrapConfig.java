package cn.xiaozhou233.juiceagent.bridge;

import cn.xiaozhou233.juiceagent.bridge.utils.Deserializer;
import lombok.Getter;
import lombok.ToString;

@Getter
@ToString
public class BootstrapConfig {
    private final String version;
    private final String juiceAgentAPIJarPath;
    private final String juiceAgentNativeLibraryPath;
    private final String runtimeDir;

    public BootstrapConfig(String args_string) {
        if (args_string == null || args_string.isEmpty()) {
            throw new IllegalArgumentException("args_string cannot be null or empty");
        }

        Deserializer args = new Deserializer(args_string);

        this.version = require(args, "Version");
        this.juiceAgentAPIJarPath = require(args, "JuiceAgentAPIJarPath");
        this.juiceAgentNativeLibraryPath = require(args, "JuiceAgentNativeLibraryPath");
        this.runtimeDir = require(args, "RuntimeDir");
    }

    private static String require(Deserializer args, String key) {
        String value = args.get(key, null);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Missing or empty argument: " + key);
        }
        return value;
    }

    
}
