package net.mamoe.mirai.utils

import org.junit.Test
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFailsWith

internal class FilePathImageTest {

    private fun createTestImageFile(): File {
        val tempFile = File.createTempFile("test_image_", ".png")
        tempFile.deleteOnExit()
        val pngHeader = byteArrayOf(
            0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A
        )
        tempFile.writeBytes(pngHeader)
        return tempFile
    }

    @Test
    fun testToFileForImage_RegularPath() {
        val testFile = createTestImageFile()
        val result = testFile.absolutePath.toFileForImage()
        assertEquals(testFile.absolutePath, result.absolutePath)
        assertTrue(result.exists())
        assertTrue(result.isFile)
    }

    @Test
    fun testToFileForImage_FileURI() {
        val testFile = createTestImageFile()
        val uri = testFile.toURI().toString()
        val result = uri.toFileForImage()
        assertEquals(testFile.canonicalPath, result.canonicalPath)
        assertTrue(result.exists())
        assertTrue(result.isFile)
    }

    @Test
    fun testToFileForImage_NonExistentFile() {
        assertFailsWith<IllegalArgumentException> {
            "/path/to/nonexistent/file.png".toFileForImage()
        }
    }

    @Test
    fun testToExternalImageFromPath() {
        val testFile = createTestImageFile()
        val externalImage = testFile.absolutePath.toExternalImageFromPath()
        assertTrue(externalImage.formatName == "png")
    }

    @Test
    fun testToExternalImageFromPath_WithFileURI() {
        val testFile = createTestImageFile()
        val uri = testFile.toURI().toString()
        val externalImage = uri.toExternalImageFromPath()
        assertTrue(externalImage.formatName == "png")
    }
}
