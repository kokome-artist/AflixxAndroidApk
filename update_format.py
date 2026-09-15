import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    content = f.read()

old_func_pattern = r'fun formatVideoTitle\(rawTitle: String\): String \{[\s\S]*?\n\}'

match = re.search(old_func_pattern, content)
if match:
    old_func = match.group(0)
    
    new_func = """fun formatVideoTitle(rawTitle: String): String {
    val title = rawTitle.substringBeforeLast(".").replace(".", " ").replace("_", " ").trim()
    
    val yearRegex = Regex(\"\"\"\\(?(20\\d{2}|19\\d{2})\\)?\"\"\")
    val sxxExxRegex = Regex(\"\"\"S(\\d{1,2})\\s*E(\\d{1,2})\"\"\", RegexOption.IGNORE_CASE)
    val exxRegex = Regex(\"\"\"E(\\d{1,2})\"\"\", RegexOption.IGNORE_CASE)
    val qualityRegex = Regex(\"\"\"(720p|1080p|480p|360p|2160p|4K)\"\"\", RegexOption.IGNORE_CASE)
    
    val yearMatch = yearRegex.find(title)
    var baseName = ""
    var afterName = title
    var year = ""
    
    if (yearMatch != null) {
        year = yearMatch.groupValues[1]
        baseName = title.substring(0, yearMatch.range.first).trim()
        afterName = title.substring(yearMatch.range.last + 1)
    } else {
        val firstMatch = listOfNotNull(sxxExxRegex.find(title), exxRegex.find(title), qualityRegex.find(title))
            .minByOrNull { it.range.first }
        if (firstMatch != null) {
            baseName = title.substring(0, firstMatch.range.first).trim()
            afterName = title.substring(firstMatch.range.first)
        } else {
            baseName = title
            afterName = ""
        }
    }
    
    baseName = baseName.trim(' ', '-', '(', '[')
    
    var episodeStr = ""
    val sxxMatch = sxxExxRegex.find(afterName)
    if (sxxMatch != null) {
        episodeStr = "S${sxxMatch.groupValues[1].padStart(2, '0')} E${sxxMatch.groupValues[2].padStart(2, '0')}"
    } else {
        val exxMatch = exxRegex.find(afterName)
        if (exxMatch != null) {
            episodeStr = "S01 E${exxMatch.groupValues[1].padStart(2, '0')}"
        }
    }
    
    var qualityStr = ""
    val qMatch = qualityRegex.find(afterName)
    if (qMatch != null) {
        qualityStr = qMatch.groupValues[1].lowercase()
    }
    
    val parts = mutableListOf<String>()
    if (baseName.isNotEmpty()) parts.add(baseName)
    if (year.isNotEmpty()) parts.add("($year)")
    if (episodeStr.isNotEmpty()) parts.add(episodeStr)
    if (qualityStr.isNotEmpty()) parts.add(qualityStr)
    
    if (parts.isEmpty()) return title
    return parts.joinToString(" ")
}"""

    content = content.replace(old_func, new_func)

    with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
        f.write(content)
