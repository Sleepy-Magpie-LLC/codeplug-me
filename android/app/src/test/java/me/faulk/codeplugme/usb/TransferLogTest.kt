package me.faulk.codeplugme.usb

import java.io.File
import java.nio.file.Files
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The transfer log is what carries an error from the car to the desk, so it
 * must keep the exact text (multi-line probe reports, byte addresses) across a
 * restart, and must say which outcomes were bad.
 */
class TransferLogTest {

    private fun tempFile(): File =
        File(Files.createTempDirectory("transfer-log").toFile(), "log.txt")

    @Test
    fun entries_survive_a_reload_with_tabs_newlines_and_backslashes_intact() {
        val file = tempFile()
        val entry = LogEntry(1_700_000_000_000, LogLevel.ERROR, "Write\tfailed", "line one\nline \\two\\n")
        TransferLog(file).append(entry)

        assertEquals(listOf(entry), TransferLog(file).entries.value)
    }

    @Test
    fun the_oldest_entries_are_dropped_past_the_cap() {
        val log = TransferLog(tempFile())
        repeat(TransferLog.MAX_ENTRIES + 5) {
            log.append(LogEntry(it.toLong(), LogLevel.INFO, "entry $it", ""))
        }

        val kept = log.entries.value
        assertEquals(TransferLog.MAX_ENTRIES, kept.size)
        assertEquals(5L, kept.first().timeMillis)
    }

    @Test
    fun clear_empties_the_file_too() {
        val file = tempFile()
        val log = TransferLog(file)
        log.append(LogEntry(1, LogLevel.INFO, "x", ""))
        log.clear()

        assertTrue(TransferLog(file).entries.value.isEmpty())
    }

    @Test
    fun a_garbled_line_is_skipped_not_fatal() {
        val file = tempFile()
        val good = LogEntry(2, LogLevel.WARNING, "ok", "fine")
        file.writeText("not a log line\n" + TransferLog.encode(good) + "\n")

        assertEquals(listOf(good), TransferLog(file).entries.value)
    }

    @Test
    fun a_validation_mismatch_is_an_error_naming_every_run() {
        val state = TransferState.WriteComplete(
            "KT-5000",
            Verification.Mismatched(listOf(ByteRun(0x001E, 1, "channel records"))),
        )
        val entry = TransferLog.describe(state, "qyt-kt5000", 0)!!

        assertEquals(LogLevel.ERROR, entry.level)
        assertEquals("1 byte at 0x001E in channel records", entry.detail)
    }

    @Test
    fun a_failed_write_keeps_the_message_and_the_partial_write_warning() {
        val state = TransferState.Failed(TransferKind.WRITE, "radio stopped answering", true)
        val entry = TransferLog.describe(state, "qyt-kt5000", 0)!!

        assertEquals(LogLevel.ERROR, entry.level)
        assertTrue(entry.detail.startsWith("radio stopped answering"))
        assertTrue(entry.detail.contains("partly written"))
    }

    @Test
    fun an_offered_validation_is_logged_as_info_and_running_is_not_logged() {
        val offered = TransferState.WriteComplete("KT-5000", Verification.Offered)
        assertEquals(LogLevel.INFO, TransferLog.describe(offered, "qyt-kt5000", 0)!!.level)

        val running = TransferState.Running(TransferKind.WRITE, "KT-5000", 1, 2)
        assertNull(TransferLog.describe(running, "qyt-kt5000", 0))
    }
}
