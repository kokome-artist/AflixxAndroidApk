import re

def formatVideoTitle(rawTitle: str) -> str:
    title = rawTitle
    if "." in title:
        title = title[:title.rfind(".")]
    title = title.replace(".", " ").replace("_", " ").strip()
    
    yearRegex = re.compile(r'\(?(20\d{2}|19\d{2})\)?')
    sxxExxRegex = re.compile(r'S(\d{1,2})\s*E(\d{1,2})(?:\s*[-_]\s*E?(\d{1,2})|\s+E(\d{1,2}))?', re.IGNORECASE)
    exxRegex = re.compile(r'E(\d{1,2})(?:\s*[-_]\s*E?(\d{1,2})|\s+E(\d{1,2}))?', re.IGNORECASE)
    seasonRegex = re.compile(r'Season\s*(\d{1,2})', re.IGNORECASE)
    completeRegex = re.compile(r'Complete', re.IGNORECASE)
    qualityRegex = re.compile(r'(720p|1080p|480p|360p|2160p|4K)', re.IGNORECASE)
    
    yearMatch = yearRegex.search(title)
    
    baseName = ""
    afterName = title
    year = ""
    
    if yearMatch:
        year = yearMatch.group(1)
        baseName = title[:yearMatch.start()].strip()
        afterName = title[yearMatch.end():].strip()
    else:
        first_match_start = len(title)
        for r in [sxxExxRegex, exxRegex, seasonRegex, qualityRegex]:
            m = r.search(title)
            if m and m.start() < first_match_start:
                first_match_start = m.start()
        
        if first_match_start < len(title):
            baseName = title[:first_match_start].strip()
            afterName = title[first_match_start:].strip()
        else:
            baseName = title
            afterName = ""
            
    baseName = baseName.strip(' -([')
    baseName = ' '.join(word.capitalize() for word in baseName.split())
    
    episodeStr = ""
    
    sMatch = sxxExxRegex.search(afterName)
    eMatch = exxRegex.search(afterName)
    seasonMatch = seasonRegex.search(afterName)
    isComplete = bool(completeRegex.search(afterName))
    
    if sMatch and (not eMatch or sMatch.start() <= eMatch.start()):
        season = sMatch.group(1).zfill(2)
        ep1 = sMatch.group(2).zfill(2)
        ep2 = sMatch.group(3) or sMatch.group(4)
        
        episodeStr = f"S{season} E{ep1}"
        if ep2:
            episodeStr += f"-E{ep2.zfill(2)}"
    elif eMatch and (not seasonMatch or eMatch.start() < seasonMatch.start()):
        ep1 = eMatch.group(1).zfill(2)
        ep2 = eMatch.group(2) or eMatch.group(3)
        
        season = "01"
        if seasonMatch:
            season = seasonMatch.group(1).zfill(2)
            
        episodeStr = f"S{season} E{ep1}"
        if ep2:
            episodeStr += f"-E{ep2.zfill(2)}"
    elif seasonMatch:
        season = seasonMatch.group(1).zfill(2)
        episodeStr = f"S{season}"
        if isComplete:
            episodeStr += " Complete"
    
    qualityStr = ""
    qMatch = qualityRegex.search(afterName)
    if qMatch:
        qualityStr = qMatch.group(1).lower()
        
    parts = []
    if baseName: parts.append(baseName)
    if year: parts.append(f"({year})")
    if episodeStr: parts.append(episodeStr)
    if qualityStr: parts.append(qualityStr)
    
    if not parts: return rawTitle
    return " ".join(parts)

tests = [
    "MayaSabha_2025_E01_E05_720p_WEBDL_Series_In_Hindi_With_ESubs",
    "MayaSabha_2025_s02_E01_E05_720p_WEBDL_Series_In_Hindi_With_ESubs",
    "The_Legend_Of_Hanuman_Season_1_480p_Complete_Webseries_In_Hindi.mkv",
    "khauf.2025.S01.E01.720p.mkv"
]

for t in tests:
    print(t, "->", formatVideoTitle(t))

