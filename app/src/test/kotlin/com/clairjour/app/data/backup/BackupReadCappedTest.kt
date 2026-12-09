package com.clairjour.app.data.backup

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.io.ByteArrayInputStream
import java.io.InputStream

class BackupReadCappedTest {

    @Test
    fun `a file under the cap is read entirely`() {
        val content = ByteArray(200_000) { (it % 251).toByte() }

        val read = BackupRepository.readCapped(ByteArrayInputStream(content), maxBytes = 200_000)

        assertArrayEquals(content, read)
    }

    @Test
    fun `a file over the cap is rejected without reading it all`() {
        var bytesServed = 0L
        // Endless stream: the old readBytes() would run out of memory on it.
        val endless = object : InputStream() {
            override fun read(): Int {
                bytesServed++
                return 0
            }

            override fun read(buffer: ByteArray, offset: Int, length: Int): Int {
                bytesServed += length
                return length
            }
        }

        assertThrows(BackupTooLargeException::class.java) {
            BackupRepository.readCapped(endless, maxBytes = 1_000_000)
        }
        assert(bytesServed < 2_000_000) { "Read $bytesServed bytes before stopping" }
    }
}
