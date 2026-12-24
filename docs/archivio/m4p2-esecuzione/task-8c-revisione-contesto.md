
## Notes for this review

- The requirement is design §12.14 (three corrections) plus the two JUnit items of step 4. The three "Prove rosse" are in §6.2, "Dalla rilettura del codice".
- Points where a defect would hurt most, to read in the code: the refusals of `FrameEntry.enter` keep their order, and only the cell is skipped, only with the eyes inside the frame's standing box of the record's own build; `PortalArrival.settle` runs only on a change of dimension seen by the tick, never moves someone whose crawling box is free, and never moves by more than the two heights of the design; `readAdditionalSaveData` reads the registry only on the server's own thread, does nothing without a record, and cannot throw out of an entity load.
- The real-client trials are throwaway: their evidence is in task-8c-prove/, there is no permanent sequence for them (design §6.2).
- One line is not in the plan and was found with the real client: after the teleport `settle` calls `player.connection.resetPosition()`. `ServerGamePacketListenerImpl.tick` calls `doTick` and then puts the player back on the last place it took note of (`absMoveTo(firstGood...)`), so without that line the player went back into the floor in the same tick. Judge whether it is right and enough; the coordinator adds it to design §12.14.
