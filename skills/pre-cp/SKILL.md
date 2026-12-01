---
name: pre-cp
description: Commit and push, backdated to yesterday evening, each commit later than the one before.
disable-model-invocation: true
---

Follow the [cp](../cp/SKILL.md) skill exactly, with one change to its commit step: every commit is dated to yesterday evening, local time, for both author and committer, and later than the repo's latest commit, so history stays in order.

Pick the time once per commit, in the repo you commit to:

- When the latest commit is before 18:00 yesterday, take a random time between 18:00 and 22:00 yesterday.
- Otherwise, take the latest commit's time plus a random 3 to 15 minutes. Near the end of the evening, this can run a few minutes past midnight.

```sh
day=$(date -v-1d +%F 2>/dev/null || date -d yesterday +%F)
floor=$(date -j -f '%F %T' "$day 18:00:00" +%s 2>/dev/null || date -d "$day 18:00:00" +%s)
last=$(git log -1 --format=%ct 2>/dev/null || echo 0)
if [ "$last" -lt "$floor" ]; then at=$((floor + RANDOM % 14400)); else at=$((last + 180 + RANDOM % 720)); fi
ts=$(date -r "$at" '+%F %T' 2>/dev/null || date -d "@$at" '+%F %T')
GIT_AUTHOR_DATE="$ts" GIT_COMMITTER_DATE="$ts" git commit ...
```

Done when `git log -2 --format='%ad %cd'` shows, for each new commit, both dates equal, later than the commit before it, and from 18:00 yesterday to a few minutes past midnight.
