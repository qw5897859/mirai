# CherryStudio Local File Path Fix

## Problem

CherryStudio (a desktop UI application for mirai) was having issues handling local file paths in image operations. The application provides file paths in `file://` URI format, which can include mixed path separators (especially on Windows, where both backslashes and forward slashes may be present in the same path).

Example problematic path from CherryStudio:
```
file://C:\Users\Administrator\AppData\Roaming\CherryStudio\Data\Files/63997ab7-c313-43f7-ad56-3f11889b9d84.png
```

## Solution

Added new extension functions to handle file path strings (including `file://` URIs) for image operations:

### Changes Made

#### 1. `ExternalImageJvm.kt`
Added two new extension functions:

- **`String.toFileForImage(): File`**
  - Converts a file path string to a `File` object
  - Supports `file:` URI formats (file:/, file://, file:///)
  - Handles mixed path separators (Windows backslash and forward slash)
  - Falls back to manual path parsing if URI parsing fails
  - Validates that the file exists, is a file (not directory), and is readable

- **`String.toExternalImageFromPath(deleteOnClose: Boolean = false): ExternalImage`**
  - Convenience function that converts a file path string directly to an `ExternalImage`
  - Uses `toFileForImage()` internally

#### 2. `SendImageUtilsJvm.kt`
Added convenience extension functions for sending and uploading images from file path strings:

- **`String.sendAsImageTo(contact: Contact): MessageReceipt`**
  - Sends an image from a file path string to a contact
  
- **`String.uploadAsImage(contact: Contact): Image`**
  - Uploads an image from a file path string to get an `Image` message

- **`Contact.sendImage(filePath: String): MessageReceipt`**
  - Contact extension to send an image from a file path string

- **`Contact.uploadImage(filePath: String): Image`**
  - Contact extension to upload an image from a file path string

#### 3. `FilePathImageTest.kt`
Added comprehensive unit tests to verify the functionality:
- Tests regular file paths
- Tests `file://` URI format
- Tests error handling for non-existent files
- Tests `ExternalImage` creation from paths

## Usage Examples

### Before (only File objects):
```kotlin
val file = File("/path/to/image.png")
contact.sendImage(file)
```

### After (now supports String paths including file:// URIs):
```kotlin
// Regular path
contact.sendImage("/path/to/image.png")

// file:// URI (from CherryStudio or other applications)
contact.sendImage("file:///path/to/image.png")

// Mixed separator Windows path (will be normalized)
contact.sendImage("file://C:\\Users\\User\\image.png")

// Or manually convert first
val imagePath = "file:///tmp/image.png"
val externalImage = imagePath.toExternalImageFromPath()
externalImage.sendTo(contact)
```

## Technical Details

### URI Format Handling
The implementation handles various `file:` URI formats:
- `file:/path/to/file` (Unix/Linux style)
- `file://path/to/file` (with double slash)
- `file:///path/to/file` (with triple slash, common on Windows)
- `file:///C:/path/to/file` (Windows absolute path)

### Path Normalization
For malformed URIs or mixed separators:
1. Attempts to parse as proper URI first using `java.net.URI`
2. If URI parsing fails, manually extracts the path portion
3. Normalizes path separators (converts `/` to `\\` on Windows if backslashes are detected)
4. Creates a `File` object from the normalized path

### Error Handling
All functions throw `IllegalArgumentException` with descriptive messages if:
- File does not exist
- Path points to a directory instead of a file
- File cannot be read

## Compatibility
- JVM only (added to `jvmMain` source set)
- Maintains backward compatibility (existing File-based APIs unchanged)
- No breaking changes to existing code

## Testing
Verified with:
- Unit tests for various path formats
- Manual testing with simulated CherryStudio-style paths
- Edge cases: mixed separators, different URI formats, validation errors
