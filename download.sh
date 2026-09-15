LINK="https://dl.opensubtitles.org/en/download/src-api/vrf-19c70c53/sid-LQq6L-hO5Jtjri4UEQyhiXT2Q40/filead/1957626204.gz"
curl -sL "$LINK" > sub.gz
gunzip sub.gz
head -n 20 sub
