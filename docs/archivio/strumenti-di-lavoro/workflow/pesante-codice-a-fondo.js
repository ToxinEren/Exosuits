export const meta = {
  name: 'pesante-codice-a-fondo',
  description: 'Rilegge il codice della parte 4p-2 con cinque occhi diversi e prova a smentire ogni rilievo',
  phases: [
    { title: 'Cercare', detail: 'cinque lettori: numeri, mondo, cio che si vede, versioni e test, la partita' },
    { title: 'Smentire', detail: 'al piu quattro secondi lettori, un verdetto per ogni rilievo' },
  ],
}
const W = '/home/user/exosuits/.superpowers/sdd/2026-12-24-m4p2-fabbricarlo-e-la-stazione'
const SP = '@BLOCCO@/m4p2/onda'
const RULES = `Read first, whole, and obey: ${W}/onda/regole-comuni.md (the project, the piece, what has already been checked, how to work, severity). You are a read-only reviewer; the coordinator is running long real-client runs on this machine, so no Gradle, no client, no server.`

const FINDINGS = {
  type: 'object',
  properties: {
    findings: {
      type: 'array',
      maxItems: 8,
      description: 'Only defects that survived your own attempt to refute them, most severe first. Empty if none.',
      items: {
        type: 'object',
        properties: {
          title: { type: 'string', description: 'one line, Italian' },
          file: { type: 'string', description: 'path relative to the repository' },
          line: { type: 'integer' },
          severity: { type: 'string', enum: ['critical', 'important', 'minor'] },
          variants: { type: 'string', description: 'which of the four variants it hits' },
          scenario: { type: 'string', description: 'concrete state or steps, then the wrong result and who notices it' },
          evidence: { type: 'string', description: 'the chain in the code, file:line by file:line, and the game bytecode when it matters' },
          tried_to_refute: { type: 'string', description: 'what you checked to prove yourself wrong' },
          fix: { type: 'string', description: 'the smallest right correction, and the test that would hold it' },
          confidence: { type: 'string', enum: ['high', 'medium', 'low'] },
        },
        required: ['title', 'file', 'line', 'severity', 'variants', 'scenario', 'evidence', 'tried_to_refute', 'fix', 'confidence'],
      },
    },
    checked_ok: { type: 'array', items: { type: 'string' }, description: 'what you followed to the end and found right, one line each with file:line' },
    not_checked: { type: 'array', items: { type: 'string' }, description: 'what your lens asks for and you could not settle by reading, with the observation that would settle it' },
  },
  required: ['findings', 'checked_ok', 'not_checked'],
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
          how_to_settle: { type: 'string', description: 'for uncertain: the one observation that would decide; otherwise empty' },
          fix_judgement: { type: 'string', description: 'is the proposed fix right, complete and small? what could it break? a better one if you have it' },
        },
        required: ['id', 'verdict', 'severity', 'reason', 'how_to_settle', 'fix_judgement'],
      },
    },
  },
  required: ['verdicts'],
}

const LENSES = [
  {
    key: 'regole',
    prompt: `Your lens: THE NUMBERS. Your slice of the diff: ${W}/onda/regole.diff. Design sections: 12.1 to 12.5, 12.7, 2.6. Your folder for temporary files: ${SP}/regole.
Recompute on your own, from the design and not from the tests, every value for the two frames: protection, toughness, slowness, energy per action, running and jumping, with the combinations of broken or missing parts that matter, with the cell absent, at 0, at 1, full; with the three "heavy" multipliers at minimum, default and maximum; with a config file of the previous version, with the section missing, null, of the wrong type, with NaN or infinity. Follow the values to where the game uses them: attribute modifiers added, replaced, removed, saved with the player and read back (relog, death, change of dimension, config changed while the suit is worn, a world saved by the previous piece), durability of the parts, the energy counter over long times and with many players, every message or tooltip that shows a number.
Look for: a value that one side computes and the other does not know; an order of operations different from the design; an overflow or a rounding a player can use; a modifier that stays after leaving the suit; today's frame changed by even one number.`,
  },
  {
    key: 'mondo',
    prompt: `Your lens: THE WORLD AND THE ITEMS. Your slice of the diff: ${W}/onda/mondo.diff. Design sections: 12.2, 12.3, 12.6, 12.12 and the station design. Your folder for temporary files: ${SP}/mondo.
With the recipes the heavy reaches every survival player for the first time. Follow in the code, on the server: placing from the item (who may; on which blocks and fluids; at section and chunk borders, with chunks not loaded, at the bottom and the top of the world, at the world border, under spawn protection, in adventure and creative mode, from the off hand, sneaking, with players and other entities in the box, two players in the same tick; the placing and interaction events of the loaders that protection mods rely on); picking it up; taking off and fitting parts and the cell by hand in every band, standing and crouching; the station with a heavy on it (fit, remove, repair, swap; the station or the blocks under it broken; two players with the screen open; the frame gone, entered or destroyed while the screen is open); hoppers, pistons, explosions, minecarts, water, portals for the placed heavy.
Look for: items lost or duplicated; a frame placed where it cannot stand, or refused where it can; a state a player cannot get out of; a check done only on the client; a search whose cost grows with the world or that runs every tick.`,
  },
  {
    key: 'client',
    prompt: `Your lens: WHAT IS SEEN. Your slice of the diff: ${W}/onda/client.diff. Design sections: 12.6, 12.7, 12.8, 2.6. Your folder for temporary files: ${SP}/client.
On the four variants: the glow pass lit and unlit (worn, placed, in the station preview, in the inventory drawing, on the first-person arm, on other players); the summary that carries the lit state, its copies, its first frame after spawn, login, change of dimension or of cell, entering and leaving; the station preview of the heavy, its clipping and pose stack, with small windows and every GUI scale; the icon and the tooltip; the view inside the heavy (SuitFov and its mixin; the order with the loaders' field-of-view event; spectating another player; flying, elytra, bow, speed and slowness potions, sprinting, 0 energy, the game's "FOV Effects" option); AimLog, which must do nothing for a normal player; all code that runs every frame or every tick: exceptions, allocations, render state left dirty after an exception.
Look for: a wrong picture; a stale state; a client class that a dedicated server could load; a difference between variants.`,
  },
  {
    key: 'versioni',
    prompt: `Your lens: VARIANTS, DATA, SAVES AND TESTS. Your slice of the diff: ${W}/onda/versioni.diff; for the tests also the test files in ${W}/onda/regole.diff and ${W}/onda/mondo.diff. Your folder for temporary files: ${SP}/versioni.
First the resources in both trees (1.20.1 and 1.21.1): folder names, recipe and advancement formats, result keys, tags that exist on each loader, categories, unlocking, language keys used and present, creative tab order, item model, mixin configurations. Then saves and network: NBT keys and data components written and read by both version branches; a world, a worn suit or an item of the previous piece loaded by this one, and the contrary; the bits of the station view codec; client and server of different builds. Then the version conditions: for every "//? if" touched or near a touched line, work out which code is live on each variant and compare the four. Last, the tests: for every new or changed game test and JUnit test ask whether it would be red if the behaviour it names were broken, and name the concrete change in the code that would leave it green; the flat void test world of 1.20.1-forge in build.gradle.kts included.
Look for: a file the game silently ignores; a save that loses something; a variant that behaves differently from the other three; a test that cannot fail.`,
  },
  {
    key: 'partita',
    prompt: `Your lens: THE GAME AS IT IS PLAYED. No slice: use the stat lines on top of the files in ${W}/onda/ only to know what changed, and read the code at HEAD. Your folder for temporary files: ${SP}/partita.
Be, in turn, the first survival player who makes a heavy, a friend on the same server, and the owner of that server. Walk through whole stories in the code and check at every step what each of them sees, gets and loses: the recipes appear, crafting, placing, fitting parts and cell, entering, walking, jumping, fighting, falling, drowning, lava, a bed, a boat, a horse, a minecart, gliding, swimming, a ladder, a low door, a Nether portal, an End gateway; dying in the suit with keepInventory on and off; leaving the server inside the suit and coming back, also with a ceiling built over the head meanwhile; the server stopped or crashed; leaving the suit in a narrow place, over the void, in water; the cell empty far from home; repairing at the station; two players who want the same frame; an owner who installs this version on a world of the previous one, changes the config with players online, or removes the mod.
What belongs to the heavy but came with the previous piece counts too: until now only commands could reach it, so nobody has met it in survival.
Look for: the moment where the player loses something, gets stuck, is told nothing or something false; or an advantage that breaks a server.`,
  },
]

phase('Cercare')
const found = await parallel(LENSES.map(l => () =>
  agent(`${RULES}\n\n${l.prompt}\n\nReturn at most 8 findings, only those that survived your own attempt to refute them; an empty list is a valid answer. In "checked_ok" list what you followed to the end, in "not_checked" what only a run could settle.`,
    { label: `cerca:${l.key}`, phase: 'Cercare', schema: FINDINGS })))

const all = []
found.forEach((r, i) => {
  const key = LENSES[i].key
  if (!r) { log(`Il lettore "${key}" non ha risposto: la sua lente resta scoperta`); return }
  r.findings.forEach((f, j) => all.push({ id: `${key}-${j + 1}`, ...f }))
})
log(`${all.length} rilievi da ${found.filter(Boolean).length} lettori`)

let judged = []
if (all.length) {
  // la barriera serve: i rilievi sullo stesso file vanno allo stesso secondo lettore, e i verificatori sono al piu quattro
  const sorted = [...all].sort((a, b) => (a.file < b.file ? -1 : a.file > b.file ? 1 : a.line - b.line))
  const n = Math.min(4, Math.ceil(sorted.length / 3))
  const size = Math.ceil(sorted.length / n)
  const batches = Array.from({ length: n }, (_, i) => sorted.slice(i * size, (i + 1) * size)).filter(b => b.length)
  phase('Smentire')
  const answers = await parallel(batches.map((b, i) => () =>
    agent(`${RULES}\n\nYou are the second reader. Below are ${b.length} findings of other reviewers. Your work is to REFUTE each one, not to agree with it: read the cited code at HEAD yourself, follow the callers, check the game's bytecode when the claim depends on it, and look for the guard, the test or the decision of the design that settles it. Two findings may be the same defect: say so in the reason. Your folder for temporary files: ${SP}/verifica.
Verdicts: "confirmed" only if you followed the whole chain and the wrong result really happens; "refuted" if you can name the line that prevents it or the decision that wants it so; "uncertain" if reading cannot decide, with the one observation that would. Correct the severity by its effect on a player or a server owner. Judge the proposed fix as if you had to live with it.
Give one verdict for every id.\n\nFindings:\n${JSON.stringify(b, null, 1)}`,
      { label: `smentisce:${i + 1}`, phase: 'Smentire', schema: VERDICTS })))
  const byId = {}
  answers.filter(Boolean).forEach(a => a.verdicts.forEach(v => { byId[v.id] = v }))
  judged = all.map(f => ({ ...f, second: byId[f.id] || { verdict: 'unverified' } }))
  log(`confermati ${judged.filter(f => f.second.verdict === 'confirmed').length}, smentiti ${judged.filter(f => f.second.verdict === 'refuted').length}, incerti ${judged.filter(f => f.second.verdict === 'uncertain').length}, senza verdetto ${judged.filter(f => f.second.verdict === 'unverified').length}`)
}
return {
  findings: judged,
  lenses: LENSES.map((l, i) => ({ key: l.key, answered: !!found[i], checked_ok: found[i] ? found[i].checked_ok : [], not_checked: found[i] ? found[i].not_checked : [] })),
}
