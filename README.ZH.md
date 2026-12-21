# JuiceAgent-Bridge

[English](README.md) | 简体中文

JuiceAgent-Bridge 是 JuiceAgent 的 Java 侧桥接库，负责在目标 JVM 中加载原生库、解析注入参数，并提供类加载、字节码访问和运行时类操作等 JNI 封装。

> 本仓库仅包含 Java 部分。原生动态库（JNI 实现）请查看 [JuiceAgent](https://github.com/xiaozhou233/JuiceAgent)

> 注：本仓库原名 JuiceAgent-API，现已更名为 JuiceAgent-Bridge。

## JNI 接口（`JuiceAgent`）

```java
// 环境初始化
static native boolean init(String runtimeDir);

// ClassPath 注入
static native boolean addToBootstrapClassLoaderSearch(String jarPath);
static native boolean addToSystemClassLoaderSearch(String jarPath);
static native boolean addToClassLoader(String jarPath, ClassLoader loader);

// 定义类
static native Class<?> defineClass(ClassLoader loader, byte[] bytes);

// 重定义类
static native boolean redefineClass(Class<?> clazz, byte[] classBytes, int length);
static native boolean redefineClassByName(String className, byte[] classBytes, int length);

// 重转换类
static native boolean retransformClass(Class<?> clazz, byte[] classBytes, int length);
static native boolean retransformClassByName(String className, byte[] classBytes, int length);

// 查询类
static native Class<?>[] getLoadedClasses();
static native Class<?> getClassByName(String className);

// 字节码访问
static native byte[] getClassBytes(Class<?> clazz);
static native byte[] getClassBytesByName(String className);
```

## 构建

### 环境要求
 - JDK 8

### 开始构建

```bash
# Linux / macOS
./gradlew clean jar

# Windows
gradlew.bat clean jar
```

构建产物输出到 `out/`：

- `JuiceAgent-Bridge-<version>.jar`：编译后的类及内嵌源码，方便调试
- `cn_xiaozhou233_juiceagent_bridge_JuiceAgent.h`：JNI 头文件
- 可选源码包：`gradlew sourcesJar`