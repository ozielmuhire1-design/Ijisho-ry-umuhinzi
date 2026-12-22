# PRODUCT REQUIREMENTS

## Functional requirements

FR-01: Display an agricultural home screen.
FR-02: Allow camera access with user permission.
FR-03: Capture or select a crop leaf image.
FR-04: Analyze supported images offline.
FR-05: Display possible disease predictions.
FR-06: Display prediction confidence appropriately.
FR-07: Explain visible symptoms.
FR-08: Provide verified prevention guidance.
FR-09: Store diagnosis history locally.
FR-10: Support Kinyarwanda and English.
FR-11: Display an uncertainty warning when necessary.
FR-12: Work without mandatory account registration.

## Non-functional requirements

NFR-01: Low storage consumption.
NFR-02: Efficient memory usage.
NFR-03: Fast inference on supported devices.
NFR-04: Privacy-first data handling.
NFR-05: Accessible user interface.
NFR-06: Reliable offline functionality.
NFR-07: Maintainable modular code.
NFR-08: Tested on real Android devices.

## AI validation requirements

- Use documented datasets.
- Separate training and test data.
- Measure precision, recall and F1 score.
- Test images from real Rwandan farms.
- Evaluate performance under different lighting.
- Never equate model confidence with medical certainty.
- Provide an inconclusive result when appropriate.

## Initial scope

Crops:
Maize, Beans, Cassava, Tomatoes, Irish potatoes.

Final disease coverage will depend on available
reliable datasets and validation results.
