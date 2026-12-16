# Plan: Cleanup mode

Goal: separate screen to review photos and videos; swipe sideways to mark, scroll up for next; folder or all; marked files deleted after 12 h, cancellable until then.

- [x] Rules + tests (CleanupModels.kt, CleanupModelsTest)
- [x] Store, repository, worker (data/cleanup)
- [x] ViewModel + screen, route, Settings tile, permissions
- [ ] Build on a machine with the Android SDK, screenshots at phone width, owner approval
- [ ] Push (new GitHub Release per the release rule)

- [x] Round 2: full screen (bars hidden), auto-play (muted, tap to pause, speaker toggle), Undo button, folder picker with cover cards, glass UI, feed top-bar button beside Search and Music

- [x] Round 3: resume where you stopped (per folder/all), marks saved with commit(), delete box sorts Newest/Oldest/Biggest/Smallest and shows sizes

- [x] Round 4: resume fixed (pager built on the saved spot; spot no longer overwritten at open; stable order for files sharing one date)

## Owner decisions
- Order is oldest first. Say if newest first is better.
- Android 10 (API 29) cannot delete silently; All files access works from Android 11.

## Log
- Built, not yet compiled (no Android SDK in this sandbox).
