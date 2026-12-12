# Robanavidad.exe — mod de XMC Studio (Forge 1.20.1)

Mod de terror navideño. Un personaje original (el Robanavidad) esconde tus regalos y te persigue.

## Compilar
Requiere **Java JDK 17** y conexión a internet (la primera vez descarga Gradle, Forge y GeckoLib).

En Windows, ejecuta `COMPILAR.bat`. El archivo resultante será:
`build/libs/robanavidad_exe-1.0.0.jar`

También puedes compilar desde una terminal con Gradle 8.8 usando `gradle clean build`. Para probarlo en el entorno de desarrollo: `gradle runClient`.

Consulta `INSTALACION.txt` para instalar el mod en Minecraft.
Dependencias: Forge 47.3.0 (1.20.1) y GeckoLib 4.4.9 (el jugador también la necesita en `mods/`).

## Historia
1. **Escucha al Robanavidad** — aparece de lejos (sale el cartel de créditos una sola vez) y habla gritando.
2. **Encuentra los regalos malditos · n/3** — 3 regalos por el mapa; flecha + distancia al más cercano.
3. **Sobrevive al Robanavidad · n/45 s** — te persigue (invulnerable). Si mueres, se reinicia el contador.
4. **Llega al Monte Escarcha** — se construye una cabaña a ~90 bloques; flecha + distancia.
5. **Derrota al Robanavidad** — jefe de 120 de vida con barra; a mitad de vida se enfurece.

`/saltar` completa la misión actual y deja el mundo listo para la siguiente.

## Personalizar
- Créditos: `client/HudOverlays.java` (`CREATOR_NAME`, `CREDITS_PHRASE`) y la foto `textures/gui/creator_pfp.png` (64x64).
- Diálogos y lógica: `story/StoryManager.java`.
- Modelo/animaciones/texturas: se generan con `python3 tools/gen_assets.py` (Pillow). Puedes sustituir el modelo
  por uno propio de Meshy con huesos (mismos nombres de hueso y animaciones `animation.robanavidad.*`).

## Checklist XMC (skill)
- [x] Misión con flecha, distancia y progreso (estética profesional, Java)
- [x] Subtítulos con retrato, nombre y palabras clave; cola sin pisarse; pausa de 2–4 s
- [x] 23 huesos, cada pieza entera en un solo hueso; animaciones idle/walk/run/attack/talk/death
- [x] Créditos una sola vez, guardados en el mundo (xmcstudio.net)
- [x] `/saltar` en cada misión
- [x] Bugs 1–5 (cola, pausa, ritmo, pathfinding, hablar de cerca)
- [ ] Prueba con shaders (Oculus) — pendiente de hacer en tu PC
