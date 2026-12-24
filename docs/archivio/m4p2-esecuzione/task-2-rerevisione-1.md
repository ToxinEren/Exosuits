### Finding Verdicts

- **`docs/compat.md:86` dice "le nove ricette" nella voce di `GameTests`** — ADDRESSED. `docs/compat.md:86` dice ora "le dieci ricette per chiave e per forma"; `DataGameTests.java:54-63` ha dieci `RecipeCase`. La clausola aggiunta ("per il pesante e la stazione, le griglie quasi giuste che non danno nulla") e' vera: `DataGameTests.java:163-180` (`nearMissesCraftNothing`, registrato a `:102`) copre solo quelle due ricette e passa da `craft` (`:288-299`). Confronto parola per parola della riga nel diff: cambiano solo questi due punti; la riga nel checkout coincide con quella nuova del diff. La riga 339 dice gia' "dieci ricette".

### New Breakage in the Fix Diff

None. Il rapporto della correzione dichiara `git diff --check` e un grep, senza build ne' test: per un cambio di solo documento basta.

### Out-of-Scope Observations

- `docs/compat.md:115` (segnalata dall'implementatore, non riletta da me): la voce di `CompatItem` nominerebbe solo `CellGameTests` fra i test che chiamano `tooltip`, mentre lo chiama anche `FrameItemGameTests`, gia' prima di questo task. Non blocca.

### Verdict

**Fix round:** All findings addressed, no new Critical/Important breakage.
