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
package de.gematik.zts.termzilla.terminologies.snomed.model;

import static de.gematik.zts.termzilla.terminologies.snomed.SnomedConstants.SC_FULLYSPECIFIEDNAME;
import static de.gematik.zts.termzilla.terminologies.snomed.SnomedConstants.SC_PREFERRED;
import static de.gematik.zts.termzilla.terminologies.snomed.SnomedConstants.SC_SYNONYM;
import static org.assertj.core.api.Assertions.assertThat;

import de.gematik.zts.termzilla.terminologies.snomed.SnomedDesignationTestDataBuilder;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Characterisation tests for {@link SnomedConcept}.
 *
 * <p>These tests document the current behaviour of description and language filtering.
 */
@DisplayName("SnomedConcept Tests")
class SnomedConceptTest {

  private static final String MODULE_CORE = SnomedReleaseVersionConstants.SNOMED_CORE_MODULEID;
  private static final String MODULE_GERMAN =
      SnomedReleaseVersionConstants.SNOMED_GERMANY_EDITION_MODULEID;

  private static final String REFSET_EN_US = SnomedReleaseVersionConstants.EN_US;
  private static final String REFSET_EN_GB = SnomedReleaseVersionConstants.EN_GB;
  private static final String REFSET_DE_DE = SnomedReleaseVersionConstants.DE_DE;

  // ──────────────────────────────────────────────────────────────────────────
  // Helper methods
  // ──────────────────────────────────────────────────────────────────────────

  /**
   * Creates a concept with a complete set of English descriptions: an FSN and a synonym, both
   * preferred in en-US and en-GB.
   */
  private static SnomedConcept conceptWithEnglishDescriptions() {
    SnomedConcept concept = SnomedDesignationTestDataBuilder.createConcept("12345");

    SnomedConceptDescription fsn =
        SnomedDesignationTestDataBuilder.createDescription(
            "en", SC_FULLYSPECIFIEDNAME, "Diabetes mellitus (disorder)");
    fsn.getLanguageList()
        .add(
            SnomedDesignationTestDataBuilder.createLanguage(
                MODULE_CORE, REFSET_EN_US, SC_PREFERRED));
    fsn.getLanguageList()
        .add(
            SnomedDesignationTestDataBuilder.createLanguage(
                MODULE_CORE, REFSET_EN_GB, SC_PREFERRED));

    SnomedConceptDescription synonym =
        SnomedDesignationTestDataBuilder.createDescription("en", SC_SYNONYM, "Diabetes mellitus");
    synonym
        .getLanguageList()
        .add(
            SnomedDesignationTestDataBuilder.createLanguage(
                MODULE_CORE, REFSET_EN_US, SC_PREFERRED));
    synonym
        .getLanguageList()
        .add(
            SnomedDesignationTestDataBuilder.createLanguage(
                MODULE_CORE, REFSET_EN_GB, SC_PREFERRED));

    concept.getSnomedConceptDescriptionList().add(fsn);
    concept.getSnomedConceptDescriptionList().add(synonym);
    return concept;
  }

  /** Creates a concept with both English and German descriptions. */
  private static SnomedConcept conceptWithBilingualDescriptions() {
    SnomedConcept concept = conceptWithEnglishDescriptions();

    SnomedConceptDescription germanFsn =
        SnomedDesignationTestDataBuilder.createDescription(
            "de", SC_FULLYSPECIFIEDNAME, "Diabetes mellitus (Störung)");
    germanFsn
        .getLanguageList()
        .add(
            SnomedDesignationTestDataBuilder.createLanguage(
                MODULE_GERMAN, REFSET_DE_DE, SC_PREFERRED));

    SnomedConceptDescription germanSynonym =
        SnomedDesignationTestDataBuilder.createDescription("de", SC_SYNONYM, "Zuckerkrankheit");
    germanSynonym
        .getLanguageList()
        .add(
            SnomedDesignationTestDataBuilder.createLanguage(
                MODULE_GERMAN, REFSET_DE_DE, SC_PREFERRED));

    concept.getSnomedConceptDescriptionList().add(germanFsn);
    concept.getSnomedConceptDescriptionList().add(germanSynonym);
    return concept;
  }

  // ──────────────────────────────────────────────────────────────────────────
  // Constructor
  // ──────────────────────────────────────────────────────────────────────────

  @Nested
  @DisplayName("Constructor Tests")
  class ConstructorTests {

    @Test
    @DisplayName("Should initialize with empty description list")
    void shouldInitializeWithEmptyDescriptionList() {
      // WHEN
      SnomedConcept concept = new SnomedConcept();

      // THEN
      assertThat(concept.getSnomedConceptDescriptionList())
          .as("New concept should have an empty but non-null description list")
          .isNotNull()
          .isEmpty();
    }
  }

  // ──────────────────────────────────────────────────────────────────────────
  // getSnomedConceptDescriptionList(String)
  // ──────────────────────────────────────────────────────────────────────────

  @Nested
  @DisplayName("getSnomedConceptDescriptionList(String) Tests")
  class GetDescriptionListByLanguageTests {

    private SnomedConcept concept;

    @BeforeEach
    void setUp() {
      concept = conceptWithBilingualDescriptions();
    }

    @Test
    @DisplayName("Should return English descriptions for language code 'en'")
    void shouldReturnEnglishDescriptionsForEn() {
      // WHEN
      List<SnomedConceptDescription> result = concept.getSnomedConceptDescriptionList("en");

      // THEN
      // NOTE: Each description is added once per matching language entry (see B8).
      // Both FSN and synonym have en-US AND en-GB language entries, so each is added twice.
      assertThat(result)
          .as("Should return English descriptions — duplicated per matching refset entry (see B8)")
          .hasSize(4)
          .extracting(SnomedConceptDescription::getLanguageCode)
          .containsOnly("en");
    }

    @Test
    @DisplayName("Should return German descriptions for language code 'de-DE'")
    void shouldReturnGermanDescriptionsForDeDE() {
      // WHEN
      List<SnomedConceptDescription> result = concept.getSnomedConceptDescriptionList("de-DE");

      // THEN
      assertThat(result)
          .as("Should return all German descriptions (FSN + synonym)")
          .hasSize(2)
          .extracting(SnomedConceptDescription::getLanguageCode)
          .containsOnly("de");
    }

    @Test
    @DisplayName("Should return empty list for null language code")
    void shouldReturnEmptyListForNullLanguage() {
      // WHEN
      List<SnomedConceptDescription> result =
          concept.getSnomedConceptDescriptionList((String) null);

      // THEN
      assertThat(result).as("Null language code should return empty list").isEmpty();
    }

    @Test
    @DisplayName("Should return empty list for unknown language code")
    void shouldReturnEmptyListForUnknownLanguage() {
      // WHEN
      List<SnomedConceptDescription> result = concept.getSnomedConceptDescriptionList("fr");

      // THEN
      assertThat(result).as("Unknown language code should return empty list").isEmpty();
    }

    @Test
    @DisplayName("Should return only descriptions matching specific refset for 'en-US'")
    void shouldFilterBySpecificRefsetForEnUS() {
      // GIVEN – concept with FSN that is preferred in en-US but NOT in en-GB
      SnomedConcept snomedConcept = SnomedDesignationTestDataBuilder.createConcept("99999");

      SnomedConceptDescription fsnOnlyUs =
          SnomedDesignationTestDataBuilder.createDescription(
              "en", SC_FULLYSPECIFIEDNAME, "Test concept (finding)");
      fsnOnlyUs
          .getLanguageList()
          .add(
              SnomedDesignationTestDataBuilder.createLanguage(
                  MODULE_CORE, REFSET_EN_US, SC_PREFERRED));
      // No en-GB language entry

      snomedConcept.getSnomedConceptDescriptionList().add(fsnOnlyUs);

      // WHEN
      List<SnomedConceptDescription> resultEnUs =
          snomedConcept.getSnomedConceptDescriptionList("en-US");
      List<SnomedConceptDescription> resultEnGb =
          snomedConcept.getSnomedConceptDescriptionList("en-GB");

      // THEN
      assertThat(resultEnUs).as("en-US should find the description with en-US refset").hasSize(1);
      assertThat(resultEnGb)
          .as("en-GB should not find the description without en-GB refset")
          .isEmpty();
    }
  }

  // ──────────────────────────────────────────────────────────────────────────
  // getSnomedConceptDescriptionList(List<String>)
  // ──────────────────────────────────────────────────────────────────────────

  @Nested
  @DisplayName("getSnomedConceptDescriptionList(List<String>) Tests")
  class GetDescriptionListByLanguageListTests {

    @Test
    @DisplayName("Should aggregate descriptions for multiple languages")
    void shouldAggregateDescriptionsForMultipleLanguages() {
      // GIVEN
      SnomedConcept concept = conceptWithBilingualDescriptions();

      // WHEN
      List<SnomedConceptDescription> result =
          concept.getSnomedConceptDescriptionList(List.of("de-DE", "en"));

      // THEN
      // de-DE: 2 descriptions × 1 refset each = 2
      // en:    2 descriptions × 2 refsets each = 4 (see B8)
      assertThat(result)
          .as("Should contain both German and English descriptions (with en duplicates, see B8)")
          .hasSize(6);
    }

    @Test
    @DisplayName("Should return empty list when all languages are unknown")
    void shouldReturnEmptyListWhenAllLanguagesUnknown() {
      // GIVEN
      SnomedConcept concept = conceptWithEnglishDescriptions();

      // WHEN
      List<SnomedConceptDescription> result =
          concept.getSnomedConceptDescriptionList(List.of("fr", "it"));

      // THEN
      assertThat(result).as("Unknown languages should produce empty result").isEmpty();
    }
  }
}
