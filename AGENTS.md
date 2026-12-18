# Project workflow

## HUD / UI workflow

New HUDs and other UI elements must follow this order:

1. First author the UI as an LDLib2 XML layout.
2. Put the XML under the LDLib development asset directory:

   `xteamy-ruleset/runs/client/ldlib2/assets/minecrpg/ui/`

   Do not put new UI XML under `src/main/resources` or `runs/client/kubejs/assets`.
3. Keep the XML as the live implementation while the layout is being reviewed.
4. Wait for explicit user confirmation that the XML can be migrated.
5. Only after that confirmation may the UI be reimplemented in Java, and then the
   original XML part must be removed.

Do not skip the XML review stage by implementing a new HUD/UI directly in Java.
