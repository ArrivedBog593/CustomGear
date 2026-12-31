# JSON editor

A web page to make and edit Custom Gear's JSON files with forms, one by one or
as a whole pack: it opens and writes the `.zip`, images and models included. It has
no server, build step or dependencies. Files stay in the browser.

Published at <https://arrivedbog593.github.io/CustomGear/>.

This branch holds only the editor. The mod is in the `NeoFabric/*` branches, one per
Minecraft version, and the editor is the same for all of them.

## Layout

| Path | Contents |
|---|---|
| `index.html`, `app/` | The interface. `app/main.js` starts it. |
| `app/locales/`, `app/i18n.js` | The texts, one file per language, and the list of languages. |
| `app/page.js`, `app/form.js`, `app/crafting-grid.js`, `app/suggest.js` | The screens, the form built from the schema, the crafting grid and the suggested ids. |
| `app/pack.js`, `app/pack-files.js` | The pack: opening and writing the `.zip`, its screen, and its images and models. |
| `app/state.js`, `app/edit.js` | What is open and saved in the browser, and changing it, with undo. |
| `app/dom.js`, `app/texts.js`, `app/styles.css` | Small helpers for the page, the texts of what the schema names, and the styles. |
| `src/` | What the editor knows about the mod's files, without touching the page. |
| `src/schema.js`, `src/fields.js` | Every content type and field, with defaults and limits, and what they mean. |
| `src/check.js`, `src/formats.js`, `src/rules.js` | The problems of a file: its kinds of values, how ids and paths are written, and the rules between fields. |
| `src/vanilla.js`, `src/ids.js` | The game's ids and tags, written by a tool, to suggest them and to spot typos. |
| `src/json.js`, `src/zip.js`, `src/util.js` | Reading and writing JSON and `.zip` files, and helpers. |
| `tools/` | Java programs that check the editor and write `src/vanilla.js`. |

## Running it locally

Browsers don't load JavaScript modules from a local file, so **it does not work by
double-clicking `index.html`**. Serve this folder with any static server, for example
the one in the JDK (18 or later):

```
jwebserver -p 8000
```

and open `http://localhost:8000/`. IntelliJ's open-in-browser button works too.

## Publishing

GitHub Pages publishes this branch on every push, without checking anything. Run this
first, where `../CustomGear` is a folder with one of the mod's branches:

```
java tools/CheckEditorSchema.java ../CustomGear
```

`.nojekyll` makes Pages serve the files as they are.

## Translating the editor

Each language is one file in `app/locales/`. To add one, French for example:

1. Copy `app/locales/en.js` as `app/locales/fr.js`, and write `"fr"` in `lang` and
   `"Français"` in `name`. Use lowercase codes, with a hyphen for a variant: `pt-br`.
2. Translate the text on the right of each line. Leave the key on the left as it is.
   Keep `{name}` and the like, ids such as `minecraft:diamond` and field names such as
   `looting_mode`.
3. In `app/i18n.js`, import the file and add it to `LOCALES`.
4. Open the page with `?lang=fr`, or pick the language in the menu.

A line you leave out shows in English, so a translation can be sent half done.
Send it as a pull request to the `editor` branch, or attach the file to an
[issue](https://github.com/ArrivedBog593/CustomGear/issues).

`java tools/CheckEditorSchema.java fr` lists the texts `fr.js` still misses. If the
meaning of an English text changes, change its key too: the tool then says which
translations are out of date.

## When the mod supports another Minecraft version

`java tools/VanillaIds.java` writes `src/vanilla.js` again. It needs the server jar
and the loaders' common tags of every supported version: its first lines say
which files, and where Gradle keeps them. What exists only in some versions is
suggested with their numbers next to it.

## When a field changes in the mod

Edit `src/schema.js`, put its texts in `app/locales/` and run the check above. To have
the mod and the editor at once, run `git worktree add ../CustomGear-editor editor` in
the mod's folder: it checks this branch out next to it.

The tool compares types, fields, kinds, defaults, sounds and map colors with the
Java classes; without the folder, it checks only the texts. It does not
see limits (`min`, `max`) or the parser's other rules: those are in `src/schema.js`
and `src/rules.js`, and are kept by hand.

A new field goes in its struct under `structs`, and at the root of a file also in
the `fields` of each type that uses it. Its keys:

| Key                             | Meaning                                                          |
|---------------------------------|------------------------------------------------------------------|
| `type`                          | `string`, `int`, `float`, `bool`, `enum`, `list`, `map` (free keys), `keyed` (fixed keys), `object`, `json`… |
| `struct`, `of`, `keys`, `enum`  | What an `object`, `list`, `map`, `keyed` or `enum` holds         |
| `same`                          | Copies another field, as `Struct.field`; other keys override it  |
| `format`, `ids`, `keyIds`        | What kind of text it is, and which of the game's ids it suggests when `format` alone does not say it |
| `example`                       | A sample value, shown while the box is empty                     |
| `default`                       | The mod's default                                                |
| `required`, `min`, `max`, `format` | Checks. `severity: "warning"` if the mod loads the file anyway |
| `group`, `advanced`             | Its section, or folded under "More options"                      |
| `onlyTypes`, `onlyKeys`, `onlyFor`, `notFor` | Where it applies                                    |

Its texts go in every language, at least `en.js` and `es.js`. The key is made from the
names: `field.GearData.durability` for the label, and the same with `.help` for the
help, `.default` to say a default that is not a fixed value, and `.choice.0` for each
of its `choices`. A field with `same` uses the texts of the one it copies, unless it
has its own.
