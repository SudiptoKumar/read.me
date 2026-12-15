## What changed

## Why

## How it was tested

- [ ] `./gradlew clean` then the quality gate passes
      (`assembleDebug ktlintCheck detekt testDebugUnitTest verifyRoborazziDebug bundleRelease lintRelease`)
- [ ] The four Essential Safeguards hold (no data loss, round-trip fidelity,
      render never crashes, design-token fidelity)
- [ ] Layer boundaries hold (UI passive, ViewModel does no I/O or parsing)
- [ ] Roborazzi goldens re-recorded if the change is intentionally visual
