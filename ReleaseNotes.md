<img align="right" width="250" height="47" src="https://raw.githubusercontent.com/gematik/gematik.github.io/master/Gematik_Logo_Flag_With_Background.png" /> <br />     

# Release Notes termzilla

## Release 1.1.2 (2026-12)

### changed

- Previously hardcoded initial list capacities for SNOMED CT in-memory
  data structures are now configurable (`snomed.memory.*`).
  Default values remain unchanged
- SNOMED CT SCG output now uses preferred synonyms in the edition's
  default language, with English fallback. If no suitable designation
  is available, only the concept ID is returned
- SNOMED CT `$expand` now sets `expansion.contains.inactive`
  only for inactive concepts
- Updated libraries
- Updated Docker Image

### fixed

- SNOMED CT `CodeSystem/$find-matches` now rejects empty property
  codes and values with HTTP `400`
- SNOMED CT `CodeSystem/$find-matches` now removes duplicate property
  filters and consistently combines exact and possible matches
- SNOMED CT `CodeSystem/$find-matches` now preserves both exact and
  possible match information in `match.comment`
- SNOMED CT `CodeSystem/$find-matches` no longer fails when a display
  designation is missing
- SNOMED CT `$expand` now correctly considers concept activity
  and the requested activity filters for intensional expansions
- Fixed an HTTP 400 error when querying SNOMED expressions with special characters

## Release 1.1.1 (2026-11)

### fixed

- Docker Image in `compose-test.yaml`
- Removed TODOs
- Updated Docker Image

## Release 1.1.0 (2026-11)

### added

- Operation `$expand` for ValueSets
- Use activeOnly-parameter or ValueSet.compose.inactive to filter inactive concepts
- SNOMED CT restricted mode (`snomed.restrictedMode`): only concepts, descriptions, language refsets
  and refset membership are provided; concept relationships, the definition status and
  expressions are not available, and ValueSets provided within a request must not use
  hierarchy-based filters. Restricted mode is enabled by default; set `SNOMED_RESTRICTEDMODE=false`
  to provide the full SNOMED CT content

### changed

- changed package name from "de.fraunhofer.fokus.espri.ehealth" to "de.gematik.zts"
- SNOMED CT `CodeSystem/$validate-code` returns `result=false` for unknown codes instead of a 400
  error when expression processing is disabled
- Updated Docker Image
- Updated dependencies

## Release 1.0.0 (2026-08)

### added

- initial release
- Java 25
- Added parallel loading of the terminology-providers
- Extended Project with OSPO resources
