## Notes for this review

- The brief is task-8e-brief.md; the requirement is design §12.14 as committed in `eeb36b0` ("Arrivare da un portale con i piedi sul pavimento", from "La regola" on, and the item "Smontare un telaio da dentro il suo riquadro"), with its tests in §6.2, "Dalla rilettura del codice".
- After the brief was sent, the coordinator changed two details by message: the first height tried is `Math.floor(feet.y) + 1.0` (not `Math.ceil(feet.y)`), and in the test the tick in the Nether happens some blocks away for every case except the one that proves the "same coordinates" rule, because at the arrival point the negative cases would pass without ever calling `settle`.
- The findings behind the four corrections, with the second readers' verdicts: onda/rilievi-8c.md.
- Points where a defect would hurt most, to read in the code: `settle` still never moves someone whose crawling box is free, nor a spectator, nor a player who is still at the coordinates of the tick before, and moves by the three heights of the design at most; the pose is set only on somebody who was moved; the crouched click from inside the box gives something only where it used to end mute (stowed armour, band, cell and the empty frame come first, in the same order), only after the permission check, and nothing is lost or given twice; from outside the box nothing changed.
- The real-client trials are throwaway: their evidence is in task-8e-prove/.
- This is the last change to src/ in the piece: forty-eight client runs start on it. Say plainly if something in it is not ready for that.
- The machine is busy with client runs from this same checkout: no Gradle, no client, no server, change nothing; the test evidence is in the report and in task-8e-prove/.
