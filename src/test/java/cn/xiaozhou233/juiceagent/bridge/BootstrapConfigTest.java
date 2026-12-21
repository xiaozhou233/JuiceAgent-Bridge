package cn.xiaozhou233.juiceagent.bridge;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BootstrapConfigTest {

    private static final Map<String, String> VALID_VALUES = new LinkedHashMap<>();

    static {
        VALID_VALUES.put("Version", "1.5.0");
        VALID_VALUES.put("JuiceAgentAPIJarPath", "C:/juice/JuiceAgent-Bridge.jar");
        VALID_VALUES.put("JuiceAgentNativeLibraryPath", "C:/juice/JuiceAgent.dll");
        VALID_VALUES.put("RuntimeDir", "C:/juice/runtime");
    }

    private static String buildArgs(Map<String, String> values) {
        StringBuilder builder = new StringBuilder();
        for (Map.Entry<String, String> entry : values.entrySet()) {
            if (builder.length() > 0) {
                builder.append(';');
            }
            builder.append(entry.getKey()).append('=').append(entry.getValue());
        }
        return builder.toString();
    }

    @Test
    void parsesValidArguments() {
        BootstrapConfig config = new BootstrapConfig(buildArgs(VALID_VALUES));

        assertEquals("1.5.0", config.getVersion());
        assertEquals("C:/juice/JuiceAgent-Bridge.jar", config.getJuiceAgentAPIJarPath());
        assertEquals("C:/juice/JuiceAgent.dll", config.getJuiceAgentNativeLibraryPath());
        assertEquals("C:/juice/runtime", config.getRuntimeDir());
    }

    @Test
    void toStringIncludesAllFields() {
        BootstrapConfig config = new BootstrapConfig(buildArgs(VALID_VALUES));

        assertEquals(
                "BootstrapConfig(version=1.5.0, juiceAgentAPIJarPath=C:/juice/JuiceAgent-Bridge.jar, "
                        + "juiceAgentNativeLibraryPath=C:/juice/JuiceAgent.dll, runtimeDir=C:/juice/runtime)",
                config.toString()
        );
    }

    @Test
    void supportsEscapedValues() {
        Map<String, String> values = new LinkedHashMap<>(VALID_VALUES);
        values.put("RuntimeDir", "C\\;dir");

        BootstrapConfig config = new BootstrapConfig(buildArgs(values));

        assertEquals("C;dir", config.getRuntimeDir());
    }

    @Test
    void rejectsNullAndEmptyArguments() {
        assertThrows(IllegalArgumentException.class, () -> new BootstrapConfig(null));
        assertThrows(IllegalArgumentException.class, () -> new BootstrapConfig(""));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Version", "JuiceAgentAPIJarPath", "JuiceAgentNativeLibraryPath", "RuntimeDir"})
    void rejectsMissingRequiredArgument(String missingKey) {
        Map<String, String> values = new LinkedHashMap<>(VALID_VALUES);
        values.remove(missingKey);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new BootstrapConfig(buildArgs(values))
        );

        assertTrue(exception.getMessage().contains(missingKey));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Version", "JuiceAgentAPIJarPath", "JuiceAgentNativeLibraryPath", "RuntimeDir"})
    void rejectsEmptyRequiredArgument(String emptyKey) {
        Map<String, String> values = new LinkedHashMap<>(VALID_VALUES);
        values.put(emptyKey, "");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new BootstrapConfig(buildArgs(values))
        );

        assertTrue(exception.getMessage().contains(emptyKey));
    }
}
