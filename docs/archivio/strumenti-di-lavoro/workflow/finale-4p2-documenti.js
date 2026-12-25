export const meta = {
  name: 'finale-4p2-documenti',
  description: 'Ultima revisione della 4p-2 prima di main, seconda metà: checklist per il PC, compatibilità e README, design contro il codice, i file che nessun altro guarda, con secondi lettori che provano a smentire',
  phases: [
    { title: 'Cercare', detail: 'quattro lettori: checklist, compatibilità, design, file che nessun pacchetto mostra' },
    { title: 'Smentire', detail: 'un secondo lettore per ogni lettore che ha trovato qualcosa' },
  ],
}
const W = '/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione'
const SP = '@BLOCCO@/m4p2/onda/finale'
const RULES = `Read first, whole, and obey: ${W}/onda/regole-finale.md (the project, the piece, the requirements, what was already reviewed, what is not in yet on purpose, what a defect is, how to work, severity). Base of the piece: 383a0e45cd66d6438dbfc91be5df12a261a459cf (main). Head: 295544702c88681a66f56fcac42fe799a7b35649 on m4p2-banco (a later commit may touch only docs/memoria/). The forty-eight real-client runs are going on right now from this same checkout: no Gradle, no client, no server, change nothing in it. Since 16:28 UTC a command under \`nice -n 19\` really gives way to the game: use it for anything heavier than a small read.
W in the texts you read stands for ${W}.`

const FINDINGS = {
  type: 'object',
  properties: {
    findings: {
      type: 'array',
      maxItems: 12,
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
          scenario: { type: 'string', description: 'who reads or does what, then the wrong result and who notices it' },
          evidence: { type: 'string', description: 'the exact sentence, and the line of code, the bytecode or the measured value that makes it false' },
          tried_to_refute: { type: 'string', description: 'what you checked to prove yourself wrong' },
          fix: { type: 'string', description: 'the exact new text (Italian, in the voice of the document), or the smallest right correction' },
          confidence: { type: 'string', enum: ['high', 'medium', 'low'] },
        },
        required: ['title', 'file', 'line', 'severity', 'born_when', 'variants', 'scenario', 'evidence', 'tried_to_refute', 'fix', 'confidence'],
      },
    },
    deferred: {
      type: 'array',
      description: 'one entry for each deferred minor named in your lens',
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
    declined: { type: 'array', items: { type: 'string' }, description: 'every behaviour or sentence you considered and set aside as outside the plan or the design, one line each with the reason' },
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
          fix_judgement: { type: 'string', description: 'is the proposed text right, complete and short? what could it contradict elsewhere? the better text if you have it' },
        },
        required: ['id', 'verdict', 'severity', 'reason', 'fix_before_merge', 'how_to_settle', 'fix_judgement'],
      },
    },
  },
  required: ['verdicts'],
}

const LENSES = ['checklist', 'compat', 'design', 'altri']

phase('Cercare')
const results = await pipeline(
  LENSES,
  key => agent(`${RULES}

Your lens is written in ${W}/onda/finale-lente-${key}.md: read it whole now and do all of it. Your folder for temporary files: ${SP}/${key}.

Report at most twelve findings, only what survived your own attempt to refute it. None at all is a valid answer: do not lower the bar to have something to say. For a document the correction is cheap, so a small falsehood that would mislead its reader is worth a finding; a matter of taste is not.`,
    { label: `cerca:${key}`, phase: 'Cercare', schema: FINDINGS }),
  (r, key) => {
    if (!r) return { key, error: 'reader died' }
    const findings = r.findings.map((f, i) => ({ id: `${key}-${i + 1}`, ...f }))
    log(`${key}: ${findings.length} rilievi, pronto per main: ${r.ready_to_merge}`)
    if (!findings.length) return { key, ...r, findings }
    return agent(`${RULES}

You are the second reader. Another reader (lens: ${W}/onda/finale-lente-${key}.md) reported the findings below. Try to REFUTE each one: read the document, the code or the script yourself, follow the chain from the start, look for the sentence nearby, the test or the written decision that makes it false, and check the game's bytecode where the claim depends on it. Give one verdict per finding, with the same id. Confirm only what you could follow to the wrong result yourself; if you cannot decide by reading, say "uncertain" and name the one observation that would settle it. Judge the severity again on your own, say whether it must be corrected before main, and check the proposed text word by word: a wrong correction is worse than the defect. Your folder for temporary files: ${SP}/smentisce-${key}.

Findings:
${JSON.stringify(findings, null, 1)}`,
      { label: `smentisce:${key}`, phase: 'Smentire', schema: VERDICTS })
      .then(v => ({ key, ...r, findings: findings.map(f => ({ ...f, second: v ? v.verdicts.find(x => x.id === f.id) || null : null })) }),
        e => ({ key, ...r, findings, error: e.message }))
  }
)
return results.filter(Boolean).map(r => ({ key: r.key, error: r.error, ready: r.ready_to_merge, reasoning: r.reasoning, findings: (r.findings || []).map(f => ({ id: f.id, title: f.title, where: `${f.file}:${f.line}`, severity: f.severity, second: f.second ? `${f.second.verdict}/${f.second.severity}/before merge: ${f.second.fix_before_merge}` : 'none' })), deferred: r.deferred }))