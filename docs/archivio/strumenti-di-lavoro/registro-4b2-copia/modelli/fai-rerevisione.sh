#!/usr/bin/env bash
# uso: fai-rerevisione.sh <N> <giro> <checkout> <ramo> <FIX_BASE> <HEAD> <file dei rilievi>: scrive task-N-rerevisione-<giro>-prompt.md
set -euo pipefail
W=$(cd "$(dirname "$0")/.." && pwd)
S=@ABILITA@/subagent-driven-development
N=$1 R=$2 C=$3 RAMO=$4 B=$(git -C "$3" rev-parse "$5") H=$(git -C "$3" rev-parse "$6") F=$7
D=$(bash "$W/modelli/pacchetto.sh" "$C" "$B" "$H" | sed -n 's/^wrote \(.*\.diff\).*/\1/p')
N="$N" R="$R" C="$C" RAMO="$RAMO" B="$B" H="$H" F="$F" D="$D" W="$W" S="$S" python3 -I - <<'PY'
import os,re,textwrap
e=os.environ
t=open(e["S"]+"/re-review-prompt.md",encoding="utf-8").read()
body=t.split("  prompt: |\n",1)[1].split("\n```\n",1)[0]
body=textwrap.dedent(body)
rep=f'{e["W"]}/task-{e["N"]}-rerevisione-{e["R"]}.md'
for k,v in {"[BRIEF_FILE]":f'{e["W"]}/task-{e["N"]}-brief.md',"[FINDINGS]":open(e["F"],encoding="utf-8").read().strip(),
            "[REPORT_FILE]":f'{e["W"]}/task-{e["N"]}-report.md',"[FIX_BASE_SHA]":e["B"],"[HEAD_SHA]":e["H"],"[DIFF_FILE]":e["D"]}.items():
    body=body.replace(k,v)
body+=f'\n\n## Where the report goes\n\nWrite the report, in Italian, to {rep} (the only file you may write) and reply with the same report. Repository: {e["C"]}, branch {e["RAMO"]}. No names of AI models or vendors, no personal data, no third-party names in what you write. Send nothing to external services.\n'
p=f'{e["W"]}/task-{e["N"]}-rerevisione-{e["R"]}-prompt.md'
open(p,"w",encoding="utf-8").write(body)
print(p, len(body), "segnaposto rimasti:", len(re.findall(r"\[[A-Z_]{4,}\]",body)))
PY
