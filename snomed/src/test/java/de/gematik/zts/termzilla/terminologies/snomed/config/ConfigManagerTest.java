/*
 * Copyright (Change Date see Readme), gematik GmbH
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 * ******
 *
 * For additional notes and disclaimer from gematik and in case of changes
 * by gematik, find details in the "Readme" file.
 */
package de.gematik.zts.termzilla.terminologies.snomed.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.junit.jupiter.api.parallel.Resources;

/** Unit tests for the SNOMED {@link ConfigManager}. */
@DisplayName("SNOMED ConfigManager")
@ResourceLock(Resources.SYSTEM_PROPERTIES)
class ConfigManagerTest {

  @Test
  @DisplayName("should load default values from the module application.yaml")
  void shouldLoadDefaultValuesFromApplicationYaml() {
    // WHEN
    SnomedConfigProperties config = new ConfigManager().getConfiguration();

    // THEN
    assertThat(config.isRestrictedMode()).isTrue();
    assertThat(config.isExpressionProcessingEnabled()).isTrue();
    assertThat(config.getMemoryEstimatedConcepts()).isEqualTo(800_000);
    assertThat(config.getMemoryEstimatedDescriptions()).isEqualTo(4_000_000);
    assertThat(config.getMemoryEstimatedLanguages()).isEqualTo(5_000_000);
    assertThat(config.getMemoryEstimatedModuleDependencies()).isEqualTo(400);
    assertThat(config.getMemoryEstimatedMrcmDomains()).isEqualTo(200);
  }

  @Test
  @DisplayName("should allow overriding an initial list capacity")
  void shouldOverrideInitialListCapacity() {
    String key = "snomed.memory.estimatedConcepts";
    String previousValue = System.getProperty(key);
    try {
      System.setProperty(key, "123");

      SnomedConfigProperties config = new ConfigManager().getConfiguration();

      assertThat(config.getMemoryEstimatedConcepts()).isEqualTo(123);
    } finally {
      if (previousValue == null) {
        System.clearProperty(key);
      } else {
        System.setProperty(key, previousValue);
      }
    }
  }
}
