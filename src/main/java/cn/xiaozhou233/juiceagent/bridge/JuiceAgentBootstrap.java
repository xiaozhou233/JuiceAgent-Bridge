package cn.xiaozhou233.juiceagent.bridge;

import java.io.File;

@SuppressWarnings("unused")
public class JuiceAgentBootstrap {
    public static void start(String args_string) {
        // parse arguments
        BootstrapConfig config = new BootstrapConfig(args_string);

        // print arguments
        System.out.println("[JuiceAgent API] =================");
        System.out.println(config);
        System.out.println("[JuiceAgent API] =================");

        // Step.1 load native library
        File library = new File(config.getJuiceAgentNativeLibraryPath());
        if (!library.exists() || !library.isFile())
            throw new RuntimeException("JuiceAgent library not found at: " + config.getJuiceAgentNativeLibraryPath());
        System.load(library.getAbsolutePath());

        // Step.2 init JuiceAgent
        if (!JuiceAgent.init(config.getRuntimeDir()))
            throw new RuntimeException("JuiceAgent initialization failed!");
    }
}
