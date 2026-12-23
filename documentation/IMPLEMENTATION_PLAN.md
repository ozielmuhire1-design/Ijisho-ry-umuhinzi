# IJISHO RY'UMUHINZI
## Complete Implementation and Release Plan

Status:
- [x] Camera capture implemented
- [x] Local SQLite diagnosis history foundation
- [x] Diagnosis repository and executor foundation
- [ ] Robust database migrations and validation
- [ ] Reliable repository error handling and lifecycle
- [ ] Gallery image selection
- [ ] Image quality assessment
- [ ] Image preprocessing
- [ ] Real offline AI model integration
- [ ] Model compatibility verification for Android 11 and ARM
- [ ] Supported crop and disease label mapping
- [ ] Confidence and uncertainty handling
- [ ] Unsupported crop handling
- [ ] Diagnosis results screen
- [ ] Verified agricultural knowledge database
- [ ] Prevention and treatment guidance
- [ ] Kinyarwanda and English localization
- [ ] History image preview and management
- [ ] Farmer-friendly settings
- [ ] Accessibility and low-resource optimization
- [ ] Automated tests
- [ ] Device testing
- [ ] Security and privacy review
- [ ] Documentation and release preparation

## 1. Product Requirements
- Offline-first Android application.
- No mandatory account.
- Initial crops: maize, beans, cassava, tomatoes and Irish potatoes.
- Camera and gallery image input.
- No fabricated diagnosis or treatment.
- Clearly communicate uncertain results.
- Preserve farmer diagnosis history locally.
- Support Kinyarwanda and English.
- Work on Android 11 and armeabi-v7a devices.

## 2. Architecture
Presentation:
- Home
- Camera
- Gallery
- Image review
- Diagnosis results
- Diagnosis history
- Crop information
- Settings and language

Application:
- Diagnosis workflow coordinator
- Input validation
- Error handling
- Language management

AI:
- Image quality assessment
- Image preprocessing
- Offline model inference
- Label mapping
- Confidence and uncertainty validation
- Model version management

Agricultural knowledge:
- Crop catalogue
- Disease catalogue
- Symptoms
- Prevention
- Verified treatment guidance
- Sources and review dates

Data:
- SQLite database
- Diagnosis history
- Offline agricultural knowledge
- Application preferences
- Database migrations

## 3. AI Safety and Validation
- Never claim AI diagnosis works without an integrated model.
- Verify model licence and redistribution rights.
- Document supported crops and disease classes.
- Test using independent data.
- Evaluate precision, recall and F1.
- Test real field images, lighting and backgrounds.
- Provide inconclusive results when evidence is insufficient.
- Do not present confidence as certainty.
- Verify model runtime, APK size and memory use on ARM devices.

## 4. Data and Database
- Validate all saved records.
- Validate confidence range.
- Use explicit diagnosis statuses.
- Add safe versioned migrations.
- Never destroy existing farmer history during upgrades.
- Handle database errors.
- Close resources safely.
- Test save, read, update and delete operations.

## 5. Camera and Image Workflow
- Request camera permission only when needed.
- Capture and save images safely.
- Add Android Photo Picker for gallery input.
- Validate file existence and image format.
- Check image dimensions and quality.
- Resize and normalize images according to the selected model.
- Handle corrupted or unsupported images.
- Keep temporary image storage under control.

## 6. Farmer Experience
- Simple Kinyarwanda and English interface.
- Clear crop selection.
- Clear diagnosis status.
- Symptoms and practical next steps.
- History with image previews.
- Useful offline crop information.
- Accessible text and controls.

## 7. Testing
- Unit tests for database and repositories.
- Tests for image validation and preprocessing.
- Tests for model output and label mapping.
- Tests for uncertain and unsupported cases.
- UI workflow tests.
- Offline operation tests.
- Android 11 and ARM device tests.
- Regression tests before every release.

## 8. Release Requirements
- All required modules integrated.
- No broken or unused implementation paths.
- No fake AI functionality.
- No destructive database migration.
- No unresolved build errors.
- APK installation and launch verified.
- Documentation updated.
- Git history reviewed before release.

## 9. Change Control
- Do not push unreviewed changes.
- Do not delete working backups before verification.
- Do not produce repeated incomplete APK releases.
- Mark a feature complete only after implementation and testing.
- Record unavoidable limitations and remaining risks.
