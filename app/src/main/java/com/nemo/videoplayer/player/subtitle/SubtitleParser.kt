package com.nemo.videoplayer.player.subtitle

/**
 * Represents a single subtitle entry with timing and text.
 */
data class SubtitleEntry(
    val index: Int,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val text: String
)

/**
 * Parses subtitle files in SRT, SUB, and TXT formats.
 */
object SubtitleParser {

    /**
     * Parses an SRT subtitle file content.
     * Format: index, timestamp range, text, blank line.
     */
    fun parseSrt(content: String): List<SubtitleEntry> {
        val entries = mutableListOf<SubtitleEntry>()
        val blocks = content.trim().split(Regex("\\n\\s*\\n"))

        for (block in blocks) {
            try {
                val lines = block.trim().lines()
                if (lines.size < 3) continue

                val index = lines[0].trim().toIntOrNull() ?: continue
                val timeParts = lines[1].split("-->")
                if (timeParts.size != 2) continue

                val startTime = parseSrtTimestamp(timeParts[0].trim())
                val endTime = parseSrtTimestamp(timeParts[1].trim())
                val text = lines.drop(2).joinToString("\n").trim()

                entries.add(
                    SubtitleEntry(
                        index = index,
                        startTimeMs = startTime,
                        endTimeMs = endTime,
                        text = text
                    )
                )
            } catch (e: Exception) {
                continue
            }
        }

        return entries
    }

    /**
     * Parses SUB (MicroDVD) subtitle format.
     * Format: {startFrame}{endFrame}Text
     */
    fun parseSub(content: String, fps: Float = 23.976f): List<SubtitleEntry> {
        val entries = mutableListOf<SubtitleEntry>()
        val regex = Regex("\\{(\\d+)\\}\\{(\\d+)\\}(.+)")

        content.lines().forEachIndexed { index, line ->
            try {
                val match = regex.find(line.trim()) ?: return@forEachIndexed
                val startFrame = match.groupValues[1].toLong()
                val endFrame = match.groupValues[2].toLong()
                val text = match.groupValues[3].replace("|", "\n")

                entries.add(
                    SubtitleEntry(
                        index = index + 1,
                        startTimeMs = (startFrame * 1000 / fps).toLong(),
                        endTimeMs = (endFrame * 1000 / fps).toLong(),
                        text = text
                    )
                )
            } catch (e: Exception) {
                // Skip bad lines
            }
        }

        return entries
    }

    /**
     * Parses plain TXT subtitle format (one line per entry, tab-separated times).
     */
    fun parseTxt(content: String): List<SubtitleEntry> {
        // Attempt to detect and parse as SRT first
        if (content.contains("-->")) {
            return parseSrt(content)
        }

        // Basic TXT format: each line is a subtitle
        val entries = mutableListOf<SubtitleEntry>()
        val lines = content.lines().filter { it.isNotBlank() }

        lines.forEachIndexed { index, line ->
            // Simple format: assume each line is 3 seconds
            entries.add(
                SubtitleEntry(
                    index = index + 1,
                    startTimeMs = (index * 3000).toLong(),
                    endTimeMs = ((index + 1) * 3000).toLong(),
                    text = line.trim()
                )
            )
        }

        return entries
    }

    /**
     * Auto-detects format and parses accordingly.
     */
    fun parse(content: String, filename: String): List<SubtitleEntry> {
        return when {
            filename.endsWith(".srt", ignoreCase = true) -> parseSrt(content)
            filename.endsWith(".sub", ignoreCase = true) -> parseSub(content)
            filename.endsWith(".txt", ignoreCase = true) -> parseTxt(content)
            content.contains("-->") -> parseSrt(content)
            content.contains("{") && content.contains("}") -> parseSub(content)
            else -> parseTxt(content)
        }
    }

    /**
     * Applies a sync offset to all subtitle entries.
     */
    fun applyOffset(entries: List<SubtitleEntry>, offsetMs: Long): List<SubtitleEntry> {
        return entries.map { entry ->
            entry.copy(
                startTimeMs = (entry.startTimeMs + offsetMs).coerceAtLeast(0),
                endTimeMs = (entry.endTimeMs + offsetMs).coerceAtLeast(0)
            )
        }
    }

    /**
     * Gets the subtitle text for a specific timestamp.
     */
    fun getSubtitleAt(entries: List<SubtitleEntry>, positionMs: Long): String? {
        return entries.firstOrNull { entry ->
            positionMs in entry.startTimeMs..entry.endTimeMs
        }?.text
    }

    /**
     * Parses an SRT timestamp (HH:MM:SS,mmm) to milliseconds.
     */
    private fun parseSrtTimestamp(timestamp: String): Long {
        val parts = timestamp.replace(",", ":").replace(".", ":").split(":")
        if (parts.size < 4) return 0

        val hours = parts[0].trim().toLongOrNull() ?: 0
        val minutes = parts[1].trim().toLongOrNull() ?: 0
        val seconds = parts[2].trim().toLongOrNull() ?: 0
        val millis = parts[3].trim().toLongOrNull() ?: 0

        return hours * 3600000 + minutes * 60000 + seconds * 1000 + millis
    }
}
