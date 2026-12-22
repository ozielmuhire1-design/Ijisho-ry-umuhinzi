# SYSTEM ARCHITECTURE

## 1. Application architecture

IJISHO RY'UMUHINZI will use a modular Android architecture.

### A. Presentation layer
- Home screen
- Camera scanning screen
- Diagnosis results
- Treatment recommendations
- Crop library
- Diagnosis history
- Settings and language selection

### B. Camera layer
- Android CameraX
- Image capture
- Image preprocessing
- Camera permission management

### C. AI inference layer
- TensorFlow Lite / LiteRT compatible model
- Offline inference
- Image normalization
- Confidence scoring
- Model version management

### D. Agricultural knowledge layer
- Crop information
- Disease descriptions
- Symptoms
- Prevention methods
- Verified treatment guidance

### E. Local data layer
- SQLite database
- Diagnosis history
- User preferences
- Offline agricultural information

## 2. Processing flow

Camera
  -> Image preprocessing
  -> AI inference
  -> Prediction validation
  -> Agricultural knowledge lookup
  -> Diagnosis explanation
  -> Recommended next steps

## 3. Offline requirements

Core diagnosis and stored agricultural information
must work without internet access.

Internet may be used later for optional updates.

## 4. AI safety

The AI must distinguish between:
- Supported disease predictions
- Uncertain predictions
- Unsupported crops
- Poor-quality images

The application must not present an uncertain
prediction as a confirmed diagnosis.

## 5. Scalability

The architecture must support:
- Additional crops
- Additional diseases
- Multiple AI models
- More languages
- Future expert review
- Optional cloud synchronization
