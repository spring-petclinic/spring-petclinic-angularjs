/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.system;

import static org.junit.jupiter.api.Assertions.fail;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/**
 * Ensures all localized message bundles in {@code src/main/resources/messages} stay in
 * sync with {@code messages.properties}.
 */
class I18nPropertiesSyncTest {

    private static final Path MESSAGES_DIR = Path.of("src/main/resources/messages");

    @Test
    void checkI18nPropertyFilesAreInSync() throws Exception {
        Path defaultBundle = MESSAGES_DIR.resolve("messages.properties");
        Properties baseProps = new Properties();
        try (var reader = Files.newBufferedReader(defaultBundle)) {
            baseProps.load(reader);
        }
        Set<String> baseKeys = new TreeSet<>(baseProps.stringPropertyNames());

        List<Path> localizedBundles;
        try (Stream<Path> stream = Files.list(MESSAGES_DIR)) {
            localizedBundles = stream
                .filter(p -> p.getFileName().toString().startsWith("messages_"))
                .filter(p -> p.getFileName().toString().endsWith(".properties"))
                .filter(p -> !p.getFileName().toString().equals("messages_en.properties"))
                .sorted()
                .toList();
        }

        Map<String, Set<String>> missingByFile = new HashMap<>();
        for (Path bundle : localizedBundles) {
            Properties props = new Properties();
            try (var reader = Files.newBufferedReader(bundle)) {
                props.load(reader);
            }
            Set<String> missing = new TreeSet<>(baseKeys);
            missing.removeAll(props.stringPropertyNames());
            if (!missing.isEmpty()) {
                missingByFile.put(bundle.getFileName().toString(), missing);
            }
        }

        if (!missingByFile.isEmpty()) {
            fail("Missing i18n keys in localized bundles: " + missingByFile);
        }
    }

}
