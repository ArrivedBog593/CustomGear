# Campos comunes

| Campo            | Tipo    | Descripción                                                                                                                                                                                                                       |
|------------------|---------|-----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `id`             | String  | Identificador único. Solo letras minúsculas, números y guiones bajos. 2–64 caracteres.                                                                                                                                            |
| `type`           | String  | Tipo de ítem (ver tabla de Tipos soportados)                                                                                                                                                                                      |
| `names`          | Map     | Nombre completo por idioma, con cualquier código de idioma del juego (`en_us`, `fr_fr`, `ja_jp`...); sin el del jugador, se usa `en_us` (solo para ítems individuales — los sets usan `piece_names`, `tool_names` o `weapon_names`)                                                                                                            |
| `enchantable`    | Boolean | Si el ítem puede ser encantado                                                                                                                                                                                                    |
| `enchantability` | Int     | Mayor = mejores encantamientos. Hierro = 9, Oro = 25, Diamante = 10                                                                                                                                                               |
| `repair_material` | String | Lo que repara el ítem en un yunque: un ID de ítem (`"minecraft:diamond"`) o un tag con `#` (`"#c:gems/ruby"`). Cada uno devuelve una cuarta parte de la durabilidad, como en vanilla. En un set vale para todas las piezas. Solo para equipo (armaduras, herramientas, armas, escudos). Sin él, solo se pueden combinar dos ítems iguales |
| `tags`           | List    | Tags a los que pertenece este contenido, SIN `#` (p. ej. `["c:ingots", "c:ingots/ruby"]`). Permite que las recetas que aceptan `#ese_tag` lo usen. Ver [Tags](tags.md). Funciona en ítems, comida, bloques, fluidos y contenedores (no en sets) |
| `fire_resistant` | Boolean | El ítem tirado sobrevive al fuego y la lava, como la netherita (en fluidos: la cubeta llena). No protege al portador del fuego. Requiere reiniciar                                                                                |

## Objeto de efecto

| Campo       | Tipo   | Descripción                                                                   |
|-------------|--------|-------------------------------------------------------------------------------|
| `effect`    | String | ID del efecto en formato `namespace:nombre_efecto` (ej. `minecraft:strength`) |
| `amplifier` | Int    | Nivel del efecto menos 1, de 0 a 255. `0` = Nivel I, `1` = Nivel II, etc. El parser rechaza lo que quede fuera de ese rango, el máximo que el juego puede guardar |

Los efectos de otros mods también funcionan (`othermod:some_effect`). Si ese mod
no está instalado, el efecto se omite y el log lo dice una vez; el resto de la
definición carga igual. Los ids de vanilla se comprueban al cargar el pack, así
que una errata en uno se avisa en el momento.

En los tooltips del mod, los niveles se escriben con números romanos hasta el X
y con números normales a partir del 11, donde vanilla ya no tiene numeral. Cada
jugador puede cambiarlo con `level_numerals` en `[tooltips]` de
`config/customgear-client.toml`: `MIXED` (por defecto), `ROMAN` (romanos en
todos los niveles: XI, XII…) o `ARABIC` (números normales en todos los niveles).
También está en la pantalla de configuración del mod (el botón Config de la
lista de mods de NeoForge, o Mod Menu en Fabric), donde el cambio se ve al
momento; editado a mano, el archivo se lee al arrancar el juego. No afecta a los
niveles de encantamientos y pociones de vanilla.

## Referencia de ID

| Tipo                      | Patrón de ID                        | Ejemplo                               |
|---------------------------|-------------------------------------|---------------------------------------|
| Piezas de set de armadura | `customgear:<id_set>_<pieza>`       | `customgear:mi_armadura_helmet`       |
| Herramientas de set       | `customgear:<id_set>_<herramienta>` | `customgear:mis_herramientas_pickaxe` |
| Armas de set              | `customgear:<id_set>_<arma>`        | `customgear:mis_armas_sword`          |
| Ítems individuales        | `customgear:<id>`                   | `customgear:mi_espada`                |
| Bloques                   | `customgear:<id>`                   | `customgear:mi_mineral`               |
| Cubetas de fluido         | `customgear:<id>_bucket`            | `customgear:mi_fluido_bucket`         |
