# Motion Timeline (one master GSAP timeline - `src/film/timeline.js`, 196.4 s (authored time x0.8 after the opening))
World units = px at z=0. Camera `cam {x,y,z,rx,ry,roll,dolly}`; `dolly` + = closer. Product stage plane `Z0 = -2100` (scale 1 at dolly 2100).
Checkpoints = labels; `hold:<role>` = interactive pause (input on that live device: `user` = emulator-5554, `safe` = second device).
Hold pose (verified): device rotation 0/0/0 at z=Z0, camera rx/ry/roll 0, dolly 2100, canvas ~950px tall, aspect error < 0.4%.
Next/Prev tween the playhead linearly between checkpoints (reverse x1.7). No resets; every object is persistent and enters/leaves physically.

| label | time | beat | hold |
|---|---|---|---|
| start | 0 | dark studio; key light, genuine mark, "Olive" wordmark, dolly through the mark; the wordmark recedes into a large ghost word; the phone slides across it from the left, turns, wakes; dusk | |
| everyday | 22.2 | hero type deep/staggered on one baseline grid, phone near centre-right | user |
| covers | 42.8 | warm bloom -> daylight (day layer rises under the key light); Olive Fitness phone (angled, icon only, no screen capture) emerges from behind Daily Digest; icons dock; laptop (Little Grove) and watch (Wear Olive Fitness) enter; camera trucks | |
| people | 57.2 | User / Safe Contact (Olive Branch) / Admin + Staff (Olive Tree, turned away, tree icon); illustrative links | |
| access | 73.2 | dusk; others park off-frame; words flank the phone | user |
| checkin | 86.0 | camera tracks to the Safe Contact phone (second live device) | safe |
| reply | 98.8 | camera tracks back to User | user |
| alert | 111.6 | long-press cover olive 2 s explained, presenter only | user |
| response | 126.0 | Olive Tree phones + words "as described, not shown live" | |
| exit | 140.4 | Quick exit | user |
| inside | 142.0 | fly-through words (Notes & incidents, Safety plan, Documents, Messages, Hotlines) + genuine recorded stills on secondary phones | |
| explore | 164.4 | ghost word "Inside" | user |
| ecosystem | 180.4 | pull back; laptop rises, watch + Olive Fitness enter, family balanced | |
| end | 196.4 | devices converge and recede, light falls to night, genuine mark + "Olive" + one line | |

Safe Contact phone: if its canvas stays black >2 s while streaming (secure screen) the genuine still `duo_safe_contact-01` is shown with a "live capture blocked" tag and input is disabled. If no second device is attached it shows the same still ("second device not connected"); it never mirrors the user device.

Hold framings (all front-facing, 930-965 px tall): everyday centre + giant ghost word behind; access left + kicker; checkin right (safe) + ghost behind; reply right-of-centre, no words; alert right + type left; exit far left + kicker; explore centre + ghost 'Inside'.
