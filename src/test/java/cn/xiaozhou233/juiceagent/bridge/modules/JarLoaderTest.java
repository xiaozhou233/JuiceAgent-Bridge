package cn.xiaozhou233.juiceagent.bridge.modules;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JarLoaderTest {

    @ParameterizedTest
    @CsvSource({
            "'', JarPath",
            "'EntryClass=com.example.Main;EntryMethod=main', JarPath",
            "'JarPath=plugin.jar;EntryMethod=main', EntryClass",
            "'JarPath=plugin.jar;EntryClass=com.example.Main', EntryMethod"
    })
    void rejectsMissingRequiredParameters(String params, String missingKey) {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> JarLoader.loadJar(params)
        );

        assertTrue(exception.getMessage().contains(missingKey));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "JarPath=;EntryClass=com.example.Main;EntryMethod=main",
            "JarPath=plugin.jar;EntryClass=;EntryMethod=main",
            "JarPath=plugin.jar;EntryClass=com.example.Main;EntryMethod="
    })
    void rejectsEmptyRequiredParameters(String params) {
        assertThrows(IllegalArgumentException.class, () -> JarLoader.loadJar(params));
    }

    @Test
    void rejectsNullParams() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> JarLoader.loadJar(null)
        );

        assertTrue(exception.getMessage().contains("JarPath"));
    }
}
