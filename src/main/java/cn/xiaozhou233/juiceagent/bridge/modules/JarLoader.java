package cn.xiaozhou233.juiceagent.bridge.modules;

import cn.xiaozhou233.juiceagent.bridge.JuiceAgent;
import cn.xiaozhou233.juiceagent.bridge.utils.Deserializer;

import java.io.File;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Locale;

public class JarLoader {

    private static final String SYSTEM_LOAD_METHOD = "AddToSystemClassLoaderSearch";
    private static final String BOOTSTRAP_LOAD_METHOD = "AddToBootstrapClassLoaderSearch";

    public static void loadJar(String params) {
        System.out.println("[JuiceAgent JarLoader] Got params: " + params);

        Deserializer deserializer = new Deserializer(params);

        String jarPath = require(deserializer, "JarPath");
        String entryClass = require(deserializer, "EntryClass");
        String entryMethod = require(deserializer, "EntryMethod");
        String injectionDir = deserializer.get("InjectionDir", null);
        String loadMethod = normalizeLoadMethod(deserializer.get("LoadMethod", SYSTEM_LOAD_METHOD));

        System.out.println("[JuiceAgent JarLoader] JarPath: " + jarPath);
        System.out.println("[JuiceAgent JarLoader] EntryClass: " + entryClass);
        System.out.println("[JuiceAgent JarLoader] EntryMethod: " + entryMethod);
        System.out.println("[JuiceAgent JarLoader] InjectionDir: " + injectionDir);
        System.out.println("[JuiceAgent JarLoader] LoadMethod: " + loadMethod);

        if (injectionDir != null) {
            loadInjectionDirectory(injectionDir, loadMethod);
        } else {
            System.out.println("[JuiceAgent JarLoader] InjectionDir is null, skip injection loading.");
        }

        System.out.println("[JuiceAgent JarLoader] Loading entry jar: " + jarPath);
        if (!addToClassLoaderSearch(jarPath, loadMethod)) {
            throw new RuntimeException("Failed to load jar: " + jarPath);
        }

        System.out.println("[JuiceAgent JarLoader] Entry jar loaded successfully.");
        invokeEntry(entryClass, entryMethod);
    }

    private static void loadInjectionDirectory(String injectionDir, String loadMethod) {
        File directory = new File(injectionDir);
        File[] files = directory.listFiles();

        if (!directory.exists() || !directory.isDirectory() || files == null) {
            System.out.println("[JuiceAgent JarLoader] Injection directory not found or empty: " + injectionDir);
            return;
        }

        System.out.println("[JuiceAgent JarLoader] Scanning injection directory...");

        int success = 0;
        int failed = 0;

        for (File file : files) {
            try {
                if (!file.isFile() || !file.getName().toLowerCase(Locale.ROOT).endsWith(".jar")) {
                    continue;
                }

                String filePath = file.getAbsolutePath();
                System.out.println("[JuiceAgent JarLoader] Found injection jar: " + filePath);

                if (addToClassLoaderSearch(filePath, loadMethod)) {
                    success++;
                    System.out.println("[JuiceAgent JarLoader] Loaded injection jar: " + filePath);
                } else {
                    failed++;
                    System.out.println("[JuiceAgent JarLoader] Failed to load injection jar: " + filePath);
                }
            } catch (Exception e) {
                failed++;
                System.out.println("[JuiceAgent JarLoader] Error loading injection jar: " + file.getAbsolutePath());
                e.printStackTrace();
            }
        }

        System.out.println("[JuiceAgent JarLoader] Injection finished. Success=" + success + ", Failed=" + failed);
    }

    private static void invokeEntry(String entryClass, String entryMethod) {
        try {
            System.out.println("[JuiceAgent JarLoader] Resolving class: " + entryClass);
            Class<?> targetClass = Class.forName(entryClass);

            System.out.println("[JuiceAgent JarLoader] Resolving method: " + entryMethod);
            Method targetMethod = targetClass.getMethod(entryMethod);
            if (!Modifier.isStatic(targetMethod.getModifiers())) {
                throw new IllegalArgumentException(
                        "Entry method must be public static: " + entryClass + "." + entryMethod);
            }

            System.out.println("[JuiceAgent JarLoader] Invoking method: " + entryClass + "." + entryMethod);
            targetMethod.invoke(null);

            System.out.println("[JuiceAgent JarLoader] Entry method invoked successfully.");
        } catch (Exception e) {
            System.out.println("[JuiceAgent JarLoader] Failed to invoke entry method.");
            throw new RuntimeException(
                    "Failed to invoke: " + entryClass + "." + entryMethod,
                    e
            );
        }
    }

    private static String require(Deserializer deserializer, String key) {
        String value = deserializer.get(key, null);
        if (value == null || value.isEmpty()) {
            throw new IllegalArgumentException("Missing or empty parameter: " + key);
        }
        return value;
    }

    /**
     * Validates the configured load method once, so an unknown value is reported
     * once instead of once per jar. Falls back to the system class loader.
     */
    private static String normalizeLoadMethod(String loadMethod) {
        if (SYSTEM_LOAD_METHOD.equals(loadMethod) || BOOTSTRAP_LOAD_METHOD.equals(loadMethod)) {
            return loadMethod;
        }

        System.out.println("[JuiceAgent JarLoader] Unknown LoadMethod: " + loadMethod
                + ", fallback to " + SYSTEM_LOAD_METHOD);
        return SYSTEM_LOAD_METHOD;
    }

    /**
     * Registers a jar with the class loader search path selected by loadMethod.
     * <p>
     * The jar has to land in the same loader that loaded this class: the entry
     * class is resolved with {@code Class.forName}, which uses the caller's class
     * loader. Mixing the two search paths makes that lookup fail.
     */
    private static boolean addToClassLoaderSearch(String jarPath, String loadMethod) {
        return BOOTSTRAP_LOAD_METHOD.equals(loadMethod)
                ? JuiceAgent.addToBootstrapClassLoaderSearch(jarPath)
                : JuiceAgent.addToSystemClassLoaderSearch(jarPath);
    }
}
