package me.faulk.codeplugme.usb

import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** How serious one log entry is. Decides its colour on the log screen. */
enum class LogLevel { INFO, WARNING, ERROR }

/** One thing that happened to a transfer, kept for reading back later. */
data class LogEntry(
    val timeMillis: Long,
    val level: LogLevel,
    val title: String,
    val detail: String,
) {
    /** The whole entry as plain text, for copying out of the app. */
    fun asText(): String = "${formatTime(timeMillis)}  ${level.name}  $title" +
        if (detail.isBlank()) "" else "\n$detail"
}

/** Local wall-clock time for a log line. */
fun formatTime(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ROOT).format(Date(millis))

/**
 * A persistent record of transfer outcomes: failures, verification diffs, and
 * successes.
 *
 * This exists because a transfer happens in the car and gets diagnosed at a
 * desk. A dialog is gone the moment it is dismissed; this keeps the exact text
 * (addresses, probe reports) so it can be read or copied out later.
 *
 * Stored as one entry per line in a plain text file, newest last, capped at
 * [MAX_ENTRIES]. Tabs separate the fields; backslash, tab and newline inside a
 * field are escaped so a multi-line probe report survives the round trip.
 */
class TransferLog(private val file: File) {

    private val _entries = MutableStateFlow(load())

    /** Every kept entry, oldest first. */
    val entries: StateFlow<List<LogEntry>> = _entries

    /** Record [entry], dropping the oldest once the cap is reached. */
    @Synchronized
    fun append(entry: LogEntry) {
        val next = (_entries.value + entry).takeLast(MAX_ENTRIES)
        save(next)
        _entries.value = next
    }

    /** Forget everything. */
    @Synchronized
    fun clear() {
        save(emptyList())
        _entries.value = emptyList()
    }

    /** Read the file, skipping any line that does not parse rather than failing. */
    private fun load(): List<LogEntry> {
        if (!file.exists()) return emptyList()
        return runCatching { file.readLines().mapNotNull(::decode) }.getOrDefault(emptyList())
    }

    /**
     * Write [list] via a temp file and rename, so a crash mid-write cannot
     * leave a truncated log.
     */
    private fun save(list: List<LogEntry>) {
        file.parentFile?.mkdirs()
        val tmp = File(file.path + ".tmp")
        tmp.writeText(list.joinToString("") { encode(it) + "\n" })
        if (!tmp.renameTo(file)) {
            file.delete()
            check(tmp.renameTo(file)) { "could not save the transfer log to $file" }
        }
    }

    companion object {
        /** Enough for weeks of use without the file ever mattering for size. */
        const val MAX_ENTRIES = 200

        @Volatile
        private var instance: TransferLog? = null

        /**
         * The process-wide log. The service writes it and the UI reads it, and
         * both must see the same entries flow.
         */
        fun get(filesDir: File): TransferLog = instance ?: synchronized(this) {
            instance ?: TransferLog(File(filesDir, "transfer-log.txt")).also { instance = it }
        }

        /** One entry as one line. */
        internal fun encode(e: LogEntry): String =
            listOf(e.timeMillis.toString(), e.level.name, escape(e.title), escape(e.detail))
                .joinToString("\t")

        /** One line back to an entry, or null if it is not one. */
        internal fun decode(line: String): LogEntry? {
            val parts = line.split('\t')
            if (parts.size != 4) return null
            val time = parts[0].toLongOrNull() ?: return null
            val level = LogLevel.entries.firstOrNull { it.name == parts[1] } ?: return null
            return LogEntry(time, level, unescape(parts[2]), unescape(parts[3]))
        }

        private fun escape(s: String): String =
            s.replace("\\", "\\\\").replace("\t", "\\t").replace("\n", "\\n")

        private fun unescape(s: String): String {
            val out = StringBuilder(s.length)
            var i = 0
            while (i < s.length) {
                val c = s[i]
                if (c == '\\' && i + 1 < s.length) {
                    when (s[i + 1]) {
                        't' -> out.append('\t')
                        'n' -> out.append('\n')
                        else -> out.append(s[i + 1])
                    }
                    i += 2
                } else {
                    out.append(c)
                    i++
                }
            }
            return out.toString()
        }

        /**
         * The log entry a finished transfer deserves, or null for states that
         * are not an outcome (idle, running).
         *
         * [modelId] is included so an entry read weeks later still says which
         * radio it was about.
         */
        fun describe(state: TransferState, modelId: String, now: Long): LogEntry? = when (state) {
            is TransferState.Idle, is TransferState.Running -> null

            is TransferState.ReadComplete ->
                LogEntry(now, LogLevel.INFO, "Read from radio ($modelId)", "${state.image.size} bytes read.")

            is TransferState.Failed -> LogEntry(
                now,
                LogLevel.ERROR,
                "${state.kind.label} failed ($modelId)",
                state.message + if (state.mayHavePartiallyWritten) {
                    "\nSome blocks had already been sent: the radio may hold a partly written codeplug."
                } else {
                    ""
                },
            )

            is TransferState.WriteComplete -> {
                val title = "Write to ${state.deviceLabel} ($modelId)"
                when (val v = state.verification) {
                    is Verification.Offered ->
                        LogEntry(now, LogLevel.INFO, title, "Write finished. Validation offered.")
                    is Verification.NotSupported ->
                        LogEntry(now, LogLevel.INFO, title, "Write finished. This radio cannot be validated.")
                    is Verification.Clean ->
                        LogEntry(now, LogLevel.INFO, "Validated $title", "The radio holds exactly what was sent.")
                    is Verification.Unavailable ->
                        LogEntry(now, LogLevel.WARNING, "Validation could not run: $title", v.reason)
                    is Verification.Mismatched -> LogEntry(
                        now,
                        LogLevel.ERROR,
                        "Validation found differences: $title",
                        v.runs.joinToString("\n") { it.label },
                    )
                }
            }
        }
    }
}

/** A short human name for a transfer kind, for log titles. */
private val TransferKind.label: String
    get() = when (this) {
        TransferKind.READ -> "Read"
        TransferKind.WRITE -> "Write"
        TransferKind.VERIFY -> "Validation"
    }
