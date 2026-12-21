# JuiceAgent-Bridge

English | [简体中文](README.ZH.md)

JuiceAgent-Bridge is the Java-side bridge library for JuiceAgent. It is responsible for loading the native library and parsing injection arguments inside the target JVM, and provides JNI wrappers for class loading, bytecode access, and runtime class operations.


> This repository contains only the Java side. For the native library (JNI implementation), see [JuiceAgent](https://github.com/xiaozhou233/JuiceAgent).

> Note: This repository was formerly named JuiceAgent-API and has been renamed to JuiceAgent-Bridge.

## JNI Interface (`JuiceAgent`)

```java
// Environment initialization
static native boolean init(String runtimeDir);

// ClassPath injection
static native boolean addToBootstrapClassLoaderSearch(String jarPath);
static native boolean addToSystemClassLoaderSearch(String jarPath);
static native boolean addToClassLoader(String jarPath, ClassLoader loader);

// Class definition
static native Class<?> defineClass(ClassLoader loader, byte[] bytes);

// Class redefinition
static native boolean redefineClass(Class<?> clazz, byte[] classBytes, int length);
static native boolean redefineClassByName(String className, byte[] classBytes, int length);

// Class retransformation
static native boolean retransformClass(Class<?> clazz, byte[] classBytes, int length);
static native boolean retransformClassByName(String className, byte[] classBytes, int length);

// Class lookup
static native Class<?>[] getLoadedClasses();
static native Class<?> getClassByName(String className);

// Bytecode access
static native byte[] getClassBytes(Class<?> clazz);
static native byte[] getClassBytesByName(String className);
```

## Build

### Requirements
- JDK 8

### Building

```bash
# Linux / macOS
./gradlew clean jar

# Windows
gradlew.bat clean jar
```

Artifacts are written to `out/`:

- `JuiceAgent-Bridge-<version>.jar`: compiled classes with embedded sources for debugging
- `cn_xiaozhou233_juiceagent_bridge_JuiceAgent.h`: JNI header
- Optional source archive: `gradlew sourcesJar`
