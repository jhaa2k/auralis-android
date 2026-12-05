# Template format

Templates are JSON files in `app/src/main/assets/templates/`. Drop one in and it appears in the chip row.

## Top-level fields

| field | type | notes |
| --- | --- | --- |
| `name` | string | shown on the chip |
| `type` | `bars` / `wave` / `circle` | the visualizer style |
| `background` | hex | default `#0B0B14` |
| `colors` | hex list | gradient, 1 or more |
| `barCount` | int | bars or ring segments, default 48 |
| `smoothing` | 0 to 1 | higher falls slower, default 0.6 |
| `layers` | list | optional decorations drawn on top |

## Layers

Drawn in order, on top of the visualizer. `x`, `y` are fractions of the canvas (0 to 1).
`size` is a fraction of the shorter side.

| field | type | notes |
| --- | --- | --- |
| `type` | `circle` / `rect` / `text` | |
| `x`, `y` | 0 to 1 | center point, default 0.5 |
| `size` | number | radius for circle, half-width for rect, text height for text |
| `color` | hex | default white |
| `text` | string | for `text` layers |
| `stroke` | number | outline width in px; 0 means filled |
| `reactive` | bool | pulses with the bass |

Example: see `pulse_logo.json`.

Image layers are not supported yet.
