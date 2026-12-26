# JSON editor

A web page to make and edit Custom Gear's JSON files with forms, one by one or
as a whole pack: it opens and writes the `.zip`, images and models included. It has no
server, build step or dependencies: open `index.html`, or the published copy at
<https://arrivedbog593.github.io/CustomGear/>. Files stay in the browser.

| File        | What it holds                                                     |
|-------------|-------------------------------------------------------------------|
| `schema.js` | Every content type and field: labels, help, defaults and limits   |
| `app.js`    | Builds the forms from the schema, checks the values, writes JSON  |
| `zip.js`    | Reads and writes `.zip` files                                     |
| `vanilla.js` | The game's ids and tags, to suggest them and to spot typos. Written by a tool |
| `lang/`     | The translations, one file per language, and the list of languages |

`.github/workflows/editor.yml` checks the schema against the mod and publishes
this folder from the default branch.

## Translating the editor

English is in the code, and each other language is one file in `lang/`. To add
one, French for example:

1. Copy `lang/es.js` as `lang/fr.js`, and change `"es"` to `"fr"` in its first
   line of code. Use lowercase codes, with a hyphen for a variant: `pt-br`.
2. Translate the text on the right of each line. Leave the left one as it is:
   it is the English text the editor looks up. Keep `{0}`, `{1}`, ids such as
   `minecraft:diamond` and field names such as `looting_mode`.
3. Add `"fr": "Français"` to `lang/languages.js`.
4. Open `index.html` and pick the language in the menu.

A line you leave out shows in English, so a translation can be sent half done.
Send it as a pull request, or attach the file to an
[issue](https://github.com/ArrivedBog593/CustomGear/issues).

`java tools/CheckEditorSchema.java fr` lists the texts `fr.js` still misses. If
an English text changes, its translations stop applying and the tool says which.

## When the mod supports another Minecraft version

`java tools/VanillaIds.java` writes `vanilla.js` again. It needs the server jar
and the loaders' common tags of every supported version: its first lines say
which files, and where Gradle keeps them. What exists only in some versions is
suggested with their numbers next to it.

## When a field changes in the mod


Edit `schema.js` and run `java tools/CheckEditorSchema.java` from the repository
root. It compares types, fields, kinds, defaults, sounds and map colors with the
Java classes. It does not see limits (`min`, `max`) or the parser's other rules:
those are in `schema.js` and in `RULES` in `app.js`, and are kept by hand.

A new field goes in its struct under `structs`, and at the root of a file also in
the `fields` of each type that uses it. Its keys:

| Key                             | Meaning                                                          |
|---------------------------------|------------------------------------------------------------------|
| `type`                          | `string`, `int`, `float`, `bool`, `enum`, `list`, `map` (free keys), `keyed` (fixed keys), `object`, `json`… |
| `struct`, `of`, `keys`, `enum`  | What an `object`, `list`, `map`, `keyed` or `enum` holds         |
| `same`                          | Copies another field, as `Struct.field`; other keys override it  |
| `format`, `ids`, `keyIds`        | What kind of text it is, and which of the game's ids it suggests when `format` alone does not say it |
| `label`, `help`, `example`      | Texts, in English. New ones also go in `lang/es.js`              |
| `default`, `defaultLabel`       | The mod's default, and how to say it when it is not a fixed value |
| `required`, `min`, `max`, `format` | Checks. `severity: "warning"` if the mod loads the file anyway |
| `group`, `advanced`             | Its section, or folded under "More options"                      |
| `onlyTypes`, `onlyKeys`, `onlyFor`, `notFor` | Where it applies                                    |
