# Commands and permissions

The command is `/revonmines`, or short `/rm`. Tab completion shows what each command
takes.

## Commands

| Command | |
|---|---|
| `/rm help` | Lists the commands. |
| `/rm gui [mine]` | Opens the menus (`/rm menu`). |
| `/rm list` | Lists all mines. |
| `/rm info <mine>` | Shows a mine's regions, variants, reset conditions, blocks left and problems. |
| `/rm create <mine> [schematic]` | Creates a mine from your WorldEdit selection, or from a schematic where you stand. |
| `/rm delete <mine>` | Deletes a mine. |
| `/rm rename <mine> <new-name>` | Renames a mine. |
| `/rm displayname <mine> <display name>` | Sets the name shown in messages and menus. |
| `/rm set <mine[:variant[:region]]> <block> [chance]` | Adds a block or changes its chance. |
| `/rm unset <mine[:variant[:region]]> <block>` | Removes a block. |
| `/rm pattern <mine[:variant[:region]]> <pattern>` | Fills a step with a WorldEdit pattern. |
| `/rm region add <mine> <name> [schematic]` | Adds a region: your selection, or the schematic placed where you stand. |
| `/rm region remove <mine:region>` | Removes a region no step uses. |
| `/rm redefine <mine[:region]>` | Moves a region to your WorldEdit selection. |
| `/rm reset <mine>` | Resets a mine. |
| `/rm timer <mine> <time\|off>` | Resets the mine this often: `10m`, `1h30m`, or `90` for seconds (`/rm delay`). |
| `/rm resetpercentage <mine> <percentage\|off>` | Resets the mine when this many percent of its blocks are left. |
| `/rm teleport <mine> [player]` | Teleports you or a player to the top of a mine (`/rm tp`). |
| `/rm item <save\|give\|list\|delete> [name]` | The [item library](drops.md#item-library). |
| `/rm reload [mine]` | Reloads mine files, `config.yml`, `items.yml`, `rules.yml` and the language files. |
| `/rm undo`, `/rm redo` | Undoes or redoes your last change, from commands or the menus. |
| `/rm confirm` | Confirms a change to many mines at once. |

### Targets

Mine commands take a target:

- `gold`: the mine `gold`
- `gold:center`: the region `center` of the mine (`region`, `redefine`)
- `gold:jackpot:center`: the block list of variant `jackpot` that fills `center` (`set`, `unset`, `pattern`)
- `gold:jackpot`: the first block list of variant `jackpot`
- `*` for every mine, like `/rm reset *` (needs `revonmines.admin` and a `/rm confirm`), or `gold:*` for every
  variant or region of a mine

## Permissions

Every command has the permission `revonmines.<command>`, like `revonmines.reset`. Mine commands also accept
`revonmines.<command>.<mine>` for one mine only, like `revonmines.reset.gold`.

| Permission | |
|---|---|
| `revonmines.*` | Every command. |
| `revonmines.admin` | Use `*` to target every mine at once. |
| `revonmines.gui` | Open the menus. Changes in them need the permission of the matching command. |
| `revonmines.settings` | Change mine settings in the menus. |
| `revonmines.bypass.requirements` | Mine without meeting a mine's `break-requires`. Not part of `revonmines.*`, and nobody has it by default, not even operators. |

The others default to operators.

### Admin permissions

These two give the power to run commands as the console, so they are **not** part of `revonmines.*`. Only give them
to people you would trust with console access.

| Permission | |
|---|---|
| `revonmines-admin.rules` | Edit rules in the menus (rules can run console commands). `revonmines-admin.rules.<mine>` for one mine. |
| `revonmines-admin.nbt` | Use blocks with NBT in `/rm set`, `/rm pattern` and the menus (command blocks, signs with click events). |

They default to op. Rules and NBT in mine files written by hand always work, since only people with access to the
server's files can write those.
