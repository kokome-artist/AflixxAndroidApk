import re

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'r') as f:
    vps = f.read()

old_func_pattern = r'fun formatVideoTitle\(rawTitle: String\): String \{[\s\S]*?\n\}'

new_func = """fun formatVideoTitle(rawTitle: String): String {
    var title = rawTitle
    if (title.contains(".")) {
        title = title.substringBeforeLast(".")
    }
    title = title.replace(".", " ").replace("_", " ").trim()
    
    val yearRegex = Regex(\"\"\"\\(?(20\\d{2}|19\\d{2})\\)?\"\"\")
    val sxxExxRegex = Regex(\"\"\"S(\\d{1,2})\\s*E(\\d{1,2})(?:\\s*[-_]\\s*E?(\\d{1,2})|\\s+E(\\d{1,2}))?\"\"\", RegexOption.IGNORE_CASE)
    val exxRegex = Regex(\"\"\"E(\\d{1,2})(?:\\s*[-_]\\s*E?(\\d{1,2})|\\s+E(\\d{1,2}))?\"\"\", RegexOption.IGNORE_CASE)
    val seasonRegex = Regex(\"\"\"Season\\s*(\\d{1,2})\"\"\", RegexOption.IGNORE_CASE)
    val completeRegex = Regex(\"\"\"Complete\"\"\", RegexOption.IGNORE_CASE)
    val qualityRegex = Regex(\"\"\"(720p|1080p|480p|360p|2160p|4K)\"\"\", RegexOption.IGNORE_CASE)
    
    val yearMatch = yearRegex.find(title)
    
    var baseName = ""
    var afterName = title
    var year = ""
    
    if (yearMatch != null) {
        year = yearMatch.groupValues[1]
        baseName = title.substring(0, yearMatch.range.first).trim()
        afterName = title.substring(yearMatch.range.last + 1).trim()
    } else {
        val firstMatch = listOfNotNull(
            sxxExxRegex.find(title),
            exxRegex.find(title),
            seasonRegex.find(title),
            qualityRegex.find(title)
        ).minByOrNull { it.range.first }
        
        if (firstMatch != null) {
            baseName = title.substring(0, firstMatch.range.first).trim()
            afterName = title.substring(firstMatch.range.first).trim()
        } else {
            baseName = title
            afterName = ""
        }
    }
    
    baseName = baseName.trim(' ', '-', '(', '[')
    baseName = baseName.split(" ").filter { it.isNotEmpty() }.joinToString(" ") { 
        it.replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() } 
    }
    
    var episodeStr = ""
    val sMatch = sxxExxRegex.find(afterName)
    val eMatch = exxRegex.find(afterName)
    val seasonMatch = seasonRegex.find(afterName)
    val isComplete = completeRegex.containsMatchIn(afterName)
    
    if (sMatch != null && (eMatch == null || sMatch.range.first <= eMatch.range.first)) {
        val season = sMatch.groupValues[1].padStart(2, '0')
        val ep1 = sMatch.groupValues[2].padStart(2, '0')
        val ep2 = sMatch.groupValues.getOrNull(3)?.takeIf { it.isNotEmpty() } ?: sMatch.groupValues.getOrNull(4)?.takeIf { it.isNotEmpty() }
        
        episodeStr = "S$season E$ep1"
        if (ep2 != null) {
            episodeStr += "-E${ep2.padStart(2, '0')}"
        }
    } else if (eMatch != null && (seasonMatch == null || eMatch.range.first < seasonMatch.range.first)) {
        val ep1 = eMatch.groupValues[1].padStart(2, '0')
        val ep2 = eMatch.groupValues.getOrNull(2)?.takeIf { it.isNotEmpty() } ?: eMatch.groupValues.getOrNull(3)?.takeIf { it.isNotEmpty() }
        
        var season = "01"
        if (seasonMatch != null) {
            season = seasonMatch.groupValues[1].padStart(2, '0')
        }
        
        episodeStr = "S$season E$ep1"
        if (ep2 != null) {
            episodeStr += "-E${ep2.padStart(2, '0')}"
        }
    } else if (seasonMatch != null) {
        val season = seasonMatch.groupValues[1].padStart(2, '0')
        episodeStr = "S$season"
        if (isComplete) {
            episodeStr += " Complete"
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
    
    if (parts.isEmpty()) return rawTitle
    return parts.joinToString(" ")
}"""

match = re.search(old_func_pattern, vps)
if match:
    vps = vps.replace(match.group(0), new_func)

with open('app/src/main/java/com/example/VideoPlayerScreen.kt', 'w') as f:
    f.write(vps)

