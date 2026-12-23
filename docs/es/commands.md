# Comandos

| Comando                      | Permiso    | Descripción                                                                                                                                                              |
|------------------------------|------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `/customgear reload`         | OP nivel 2 | Recarga todos los archivos JSON y texturas sin reiniciar                                                                                                                 |
| `/customgear recipes [ítem]` | Todos      | Lista las recetas que fabrican un ítem (por defecto el de la mano), con IDs que se copian con un clic. Ver [recipe_patch](recipes.md#cambiar-otras-recetas-recipe_patch) |
| `/customgear dump`           | OP nivel 2 | Escribe todo lo que el mod genera a partir de tus archivos (modelos, blockstates, idiomas, recetas, loot tables, etiquetas) en `.minecraft/customgear/dump/<fecha-hora>/`, para revisarlo. No cambia nada en el juego, y el mod nunca lee esa carpeta como contenido |

## Qué actualiza el comando reload

- Nombres de todo: ítems, comida, armaduras, herramientas, armas, bloques, contenedores (mochilas incluidas), fluidos y sus cubetas — al momento
- Efectos al sostener (armas y herramientas)
- Efectos por pieza y bonos de conjunto (armaduras)
- Efectos de contacto y comportamiento de fuego de los fluidos
- Recetas, tags, tablas de botín de bloques y espacios de accesorio (ver abajo)
- Tags de minado de bloques — cambios de `required_tool` y ajustes de `harvest_level` (1–4)
- Durabilidad mostrada
- Texturas y modelos, y el icono y el nombre de un espacio de accesorio — **tras presionar F3+T** (el juego solo recarga los recursos del cliente bajo demanda)
- Configuración de drops de mobs (`chance`, `min`/`max`, `entities`)
- Resistencias de daño, de atacante y condicionales (incluido `show_player_resistances`)

Las recetas, los tags, las tablas de botín de bloques, `recipe_patch` y los
espacios de accesorio son archivos de datapack, y solo una recarga de datapacks
los aplica. El comando hace esa recarga **solo cuando alguno cambió**, y lo
avisa en el chat antes de empezar. En un modpack grande puede congelar el
juego unos segundos, como `/reload`. Si solo cambiaste nombres, efectos,
resistencias o drops, el comando se la salta y termina al momento. No hace
falta ejecutar `/reload` después.

En un servidor, el comando recarga los archivos del servidor. Lo que ve cada
jugador — nombres, texturas, modelos — sale de su propia copia de los
archivos, así que le cambia cuando reinicia el juego con los nuevos.

## Qué requiere reinicio completo del juego

- Daño de ataque y velocidad de ataque
- Defensa, toughness y resistencia al retroceso de armadura
- Velocidad de minado y nivel de las herramientas (tool sets)
- Activar/desactivar el requisito de drops de un bloque (`harvest_level` 0 ↔ ≥1)
- Agregar o eliminar ítems (archivos JSON nuevos o eliminados)
- Cambiar ID de ítems
- Cambios de `fire_resistant`
- `max_stack_size` (y el valor por defecto que toma cuando un ítem gana o pierde espacios de accesorio o efectos)
- El flujo y el aspecto de un fluido: `flow_delay`, `spread_distance`, `infinite_source`, `light_level`, sus texturas y su tinte (`allow_tint`, `color`)
- Cambiar una capa de armadura entre mecanismos (reference ↔ custom ↔ transparent)
- Agregar o quitar el bloque `armor_3d` (el render 3D se fija al registrar)
