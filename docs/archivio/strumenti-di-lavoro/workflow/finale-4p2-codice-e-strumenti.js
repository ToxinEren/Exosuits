export const meta = {
  name: 'finale-4p2-codice-e-strumenti',
  description: 'Ultima revisione della 4p-2 prima di main, prima metà: il codice finito e gli strumenti di prova, con secondi lettori che provano a smentire',
  phases: [
    { title: 'Cercare', detail: 'tre lettori: il codice cambiato per ultimo, tutto il codice della parte insieme, gli strumenti' },
    { title: 'Smentire', detail: 'un secondo lettore per ogni lettore che ha trovato qualcosa' },
  ],
}
const W = '/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione'
const SP = '@BLOCCO@/m4p2/onda/finale'
const RULES = `Read first, whole, and obey: ${W}/onda/regole-finale.md (the project, the piece, the requirements, what was already reviewed, what is not in yet on purpose, what a defect is, how to work, severity). Base of the piece: 383a0e45cd66d6438dbfc91be5df12a261a459cf (main). Head: 84c7dfcf9bc3e1461d21ed5f85710945e5b8c60c on m4p2-banco. The forty-eight real-client runs are going on right now from this same checkout: no Gradle, no client, no server, change nothing in it.`

const FINDINGS = {
  type: 'object',
  properties: {
    findings: {
      type: 'array',
      maxItems: 10,
      description: 'Only defects that survived your own attempt to refute them, most severe first. Empty if none.',
      items: {
        type: 'object',
        properties: {
          title: { type: 'string', description: 'one line, Italian' },
          file: { type: 'string', description: 'path relative to the repository' },
          line: { type: 'integer' },
          severity: { type: 'string', enum: ['critical', 'important', 'minor'] },
          born_when: { type: 'string', enum: ['in_this_piece', 'before_this_piece'], description: 'did the piece introduce it, or was it on main already?' },
          variants: { type: 'string', description: 'which of the four variants it hits, or "documento", "strumento"' },
          scenario: { type: 'string', description: 'concrete state or steps, then the wrong result and who notices it' },
          evidence: { type: 'string', description: 'the chain, file:line by file:line, and the game bytecode when it matters' },
          tried_to_refute: { type: 'string', description: 'what you checked to prove yourself wrong' },
          fix: { type: 'string', description: 'the smallest right correction, and the test that would hold it' },
          confidence: { type: 'string', enum: ['high', 'medium', 'low'] },
        },
        required: ['title', 'file', 'line', 'severity', 'born_when', 'variants', 'scenario', 'evidence', 'tried_to_refute', 'fix', 'confidence'],
      },
    },
    deferred: {
      type: 'array',
      description: 'one entry for each deferred minor named in your prompt',
      items: {
        type: 'object',
        properties: {
          number: { type: 'integer' },
          verdict: { type: 'string', enum: ['fix before merge', 'can stay', 'obsolete'] },
          reason: { type: 'string', description: 'one line, Italian' },
        },
        required: ['number', 'verdict', 'reason'],
      },
    },
    declined: { type: 'array', items: { type: 'string' }, description: 'every behaviour you considered and set aside as outside the plan or the design, one line each with the reason' },
    checked_ok: { type: 'array', items: { type: 'string' }, description: 'what you followed to the end and found right, one line each with file:line' },
    not_checked: { type: 'array', items: { type: 'string' }, description: 'what your lens asks for and you could not settle by reading, with the one observation that would settle it' },
    ready_to_merge: { type: 'string', enum: ['yes', 'with fixes', 'no'] },
    reasoning: { type: 'string', description: 'one or two sentences, Italian' },
  },
  required: ['findings', 'deferred', 'declined', 'checked_ok', 'not_checked', 'ready_to_merge', 'reasoning'],
}

const VERDICTS = {
  type: 'object',
  properties: {
    verdicts: {
      type: 'array',
      items: {
        type: 'object',
        properties: {
          id: { type: 'string' },
          verdict: { type: 'string', enum: ['confirmed', 'refuted', 'uncertain'] },
          severity: { type: 'string', enum: ['critical', 'important', 'minor', 'none'] },
          reason: { type: 'string', description: 'Italian: the line that proves or prevents it, or the decision that wants it so' },
          fix_before_merge: { type: 'boolean', description: 'true if it must be corrected before main. A correction in src/ costs the client runs already done; one in documents or script comments does not' },
          how_to_settle: { type: 'string', description: 'for uncertain: the one observation that would decide; otherwise empty' },
          fix_judgement: { type: 'string', description: 'is the proposed fix right, complete and small? what could it break? a better one if you have it' },
        },
        required: ['id', 'verdict', 'severity', 'reason', 'fix_before_merge', 'how_to_settle', 'fix_judgement'],
      },
    },
  },
  required: ['verdicts'],
}

const LENSES = [
  {
    key: 'nuovo',
    prompt: `Your lens: THE CODE CHANGED LAST. Package: ${W}/finale/codice.diff, everything under src/ and in the Gradle files that changed after the last whole review (commits 37ad3c6 and 644ba24, design §12.14). Your folder for temporary files: ${SP}/nuovo.
Two deep readings already looked for what each of these changes breaks by itself (${W}/onda/rilievi-8c.md and ${W}/onda/rilievi-8e.md): do not repeat them. Look for what a reading of the single change cannot see.
1. Actions in a row, in one session, alone in survival and with a second player: leaving with V at 0 energy inside a one-block shaft, getting back in with the empty hand, inserting a cell with the key while inside, taking the other frame apart, dying there, respawning, logging out in that state, going through a portal right after getting back in, a teleport from a command block while the crawling pose is forced. Two players around the same frame: one stands inside its box while the other wears it, services it at the station, takes it apart, locks it, picks it up. Follow the state (the placed record, the worn record, SuitTick's Record, the entity's summary) across the steps, not one step at a time.
2. FrameEntry.enter no longer wants a charged cell from who is inside the box. Every caller, and everything downstream that was written when a worn frame had a charged cell at entry: the HUD, messages and sounds, the energy meter, the cell swap, the lights, the slowness, the step out.
3. SuitFov after the last change: the choice between the game's value and the recomputed one, a walking speed of zero, NaN, flying, sprinting, the bow, the spyglass, potions, the event of Forge and NeoForge, "FOV Effects" at 0 %.
4. ExoframeEntity.readAdditionalSaveData reads the registry: which threads and moments really call it (chunk load, structure templates, /summon and /data merge, a spawner, a portal or a teleport that copies the entity, the integrated server, world generation), a record that is missing, stale or of another dimension, a registry that is not loaded yet.
5. The game tests that hold these rules: can each one fail for the defect it names, and does it leave something behind for the next test?
Deferred minors to triage (${W}/final-review-rulings.md, "Minor rimandati"): 24, 25, 26.`,
  },
  {
    key: 'insieme',
    prompt: `Your lens: THE WHOLE PIECE AS ONE CHANGE. Package: ${W}/finale/insieme.diff, the entire source difference between main and the head (69 files; read it whole, in slices). Your folder for temporary files: ${SP}/insieme.
Seventeen tasks by different hands made it, each reviewed alone; the review of the whole code was done on 9334e0c (${W}/final-review-codice.md), before the view inside the heavy (8b), the corrections 8c and 8e and the void world of the tests. Look for the seams.
1. Two tasks on the same rule, each right alone and wrong together: the lights (SuitSummary.lit, the unlit key, SuitView.lit, the entity read from disk, the station's view), the data of FrameBuild (click bands and their tail, the three multipliers, BuildLook, SuitSize), FramePlacement.framesTouching used by placing, leaving, stepping out and entering, ClickZones used from outside, from inside and by the station.
2. Javadoc and comments that a later task made false, names that no longer say what the thing does, methods and constants that nobody calls any more, something left over from an experiment.
3. Upgrade and mixed versions: a world, a config file and a registry written by the jar of main opened with the new jar, and back again; a client with the jar of main on a new server and the other way round (is there a version check at the handshake? what do the unlit key and the station's packet with its new bit do to the older side?).
4. Data on the four variants: the recipes and their advancement in the two folder layouts (recipe and recipes), the ingredient and result formats of the two game versions, the language keys used and unused, the item model and its texture, the creative tab.
5. The heavy section of the config: bounds, NaN, zero, negative and huge numbers, a wrong type, a section half written; and what each legal extreme does to the game (protection, slowness, drain, the long of EnergyMeter).
6. What it costs a server with fifty players and a thousand placed frames, per tick and per click.
7. A hostile client: any packet or hit point it can send to what this piece added.
Deferred minors to triage (${W}/final-review-rulings.md, "Minor rimandati"): 1, 2, 3, 4, 16, 17. Also read the rulings above them: name any you would have decided differently, with the evidence.`,
  },
  {
    key: 'strumenti',
    prompt: `Your lens: THE TEST TOOLS AND THEIR DOCUMENTS. Package: ${W}/finale/strumenti.diff: first the scripts changed after the last review of the tools (Task 8d and the comments of 8c), then the changes to tools/README.md and tools/client/README.md since main (very long lines: read them in slices). Your folder for temporary files: ${SP}/strumenti.
The forty-eight runs going on now use exactly these scripts: what they can hide matters more than how they look.
1. After Task 8d, finish() compares the checks evaluated with those a sequence declares: m3d 14, m4a 9, m4b 9, m4c 17, m4d 11, m4p1 16, m4p2 6. Count them in each script, in the normal mode and in the checks-only mode, with a check that dies half way, with a check that is skipped on one variant, with m4p1's several runs. Can a sequence still end with OK and exit 0 while a check was not evaluated, or with KO on something right?
2. client_shot.sh and the guards on the two logs: every way the client, the server or the log check can end badly and still look clean. The five sequences without "ok" lines (m3a, m3b, m3c, m3c_rules, m3c2): what does exit 0 prove for them?
3. For whoever reads the results of these runs: list what must be looked at by hand in the folders besides the exit code, in checked_ok or not_checked, with the exact command. The outcomes so far are in @BLOCCO@/m4p2/t9/corse-3/ (esiti.txt, diario.txt, one log per sequence), and twelve finished runs of slightly older code are in the folder corse-2 next to it: use them as evidence, read-only.
4. The two README files against the scripts: number of checks, steps, thresholds, environment variables, file names, what each sequence proves. Values and times of the four variants come later: do not report those; do report a sentence that will be false whatever the runs say.
5. The scripts on a machine that is not this one: a port in use, a client or server left over, a folder with spaces, an interrupted run; and what they stop: only what they started.
Deferred minors to triage (${W}/final-review-rulings.md, "Minor rimandati"): 11, 13, 14, 15, 18, 19, 20.`,
  },
]

phase('Cercare')
const results = await pipeline(
  LENSES,
  l => agent(`${RULES}\n\n${l.prompt}\n\nReport at most ten findings, only what survived your own attempt to refute it. None at all is a valid answer: do not lower the bar to have something to say.`,
    { label: `cerca:${l.key}`, phase: 'Cercare', schema: FINDINGS }),
  (r, l) => {
    if (!r) return { key: l.key, error: 'reader died' }
    const findings = r.findings.map((f, i) => ({ id: `${l.key}-${i + 1}`, ...f }))
    log(`${l.key}: ${findings.length} rilievi, pronto per main: ${r.ready_to_merge}`)
    if (!findings.length) return { key: l.key, ...r, findings }
    return agent(`${RULES}\n\nYou are the second reader. Another reader reported the findings below. Try to REFUTE each one: read the code, the script or the document yourself, follow the chain from the start, look for the guard, the test or the written decision that makes it false, and check the game's bytecode where the claim depends on it. Give one verdict per finding, with the same id. Confirm only what you could follow to the wrong result yourself; if you cannot decide by reading, say "uncertain" and name the one observation that would settle it. Judge the severity again on your own, and say whether it must be corrected before main. Your folder for temporary files: ${SP}/smentisce-${l.key}.\n\nFindings:\n${JSON.stringify(findings, null, 1)}`,
      { label: `smentisce:${l.key}`, phase: 'Smentire', schema: VERDICTS })
      .then(v => ({ key: l.key, ...r, findings: findings.map(f => ({ ...f, second: v ? v.verdicts.find(x => x.id === f.id) || null : null })) }),
        e => ({ key: l.key, ...r, findings, error: e.message }))
  }
)
return results.filter(Boolean).map(r => ({ key: r.key, error: r.error, ready: r.ready_to_merge, reasoning: r.reasoning, findings: (r.findings || []).map(f => ({ id: f.id, title: f.title, where: `${f.file}:${f.line}`, severity: f.severity, second: f.second ? `${f.second.verdict}/${f.second.severity}/before merge: ${f.second.fix_before_merge}` : 'none' })), deferred: r.deferred }))