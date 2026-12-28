# Els passos de la v0.4

## Pas 1. Separa la cerca de la v0.3 en una classe pròpia

**Què canvia.** La cerca de la v0.3 passa, sense canvis, a `CercaGenerica`. `MyPlayer` només rep la posició i retorna la jugada.

**Idea clau.** Abans de canviar la cerca convé tenir-la separada: així es pot substituir sense tocar la resta.

**Proves.**

- Contra profe1: **26,0% ± 4,4** (26-0-74).

**Què s'hi veu.** És el punt de partida: tot el que ve després es compara amb aquest resultat. El joc és el mateix que el de la v0.3.

## Pas 2. Tauler amb bitboards i cerca nova sobre aquest tauler

**Què canvia.** Cada jugador és un `long` de 64 bits. La cerca és la mateixa (negamax, alfa-beta i aprofundiment iteratiu) i l'heurística també (diferència de pedres), però sense crear cap `GameStatus`. El tauler es gira a cada torn. Els taulers que no són 8x8 continuen amb `CercaGenerica`.

**Idea clau.** Canvia com es representa el tauler, no què es calcula. `CercaTest` comprova que les jugades són les mateixes que les de l'API.

**Proves.**

- Contra el pas 1: **20,5% ± 4,0** (20 victòries, 1 empat, 79 derrotes). Profunditat 6,3 davant de 6,0.
- Contra profe1: **4,0% ± 2,0** (4-0-96).

**Què s'hi veu.** Mira unes 10 vegades més nodes per jugada (5,1 milions davant de 0,5), però juga pitjor. Amb una heurística que només compta pedres, moltes jugades empaten i es tria la primera de la llista. L'explicació més probable és que l'ordre de la llista ha canviat: amb negres, l'API posa primer les pedres més avançades, i el tauler girat, les més endarrerides. Contra el pas 1, amb blanques perd les 50 partides. Ser més ràpid no és suficient.

## Pas 3. Detecta la victòria immediata

**Què canvia.** Si qui mou té una pedra a la penúltima fila amb una casella lliure al davant, la posició està guanyada i no cal generar jugades.

**Idea clau.** Una comprovació de bits molt barata estalvia un nivell sencer de cerca en aquestes posicions.

**Proves.**

- Contra el pas 2: **66,5% ± 4,7** (66 victòries, 1 empat, 33 derrotes). Profunditat 6,8 davant de 6,4.
- Contra profe1: **7,5% ± 2,6** (7-1-92).

**Què s'hi veu.** Millora clarament respecte del pas 2, però contra profe1 el canvi encara no és concloent.

## Pas 4. Descarta les explosions que no toquen cap rival

**Què canvia.** Una explosió que només elimina pedres pròpies no es genera, tret que no hi hagi cap altra jugada.

**Idea clau.** Menys jugades per posició vol dir un arbre més petit.

**Proves.**

- Contra el pas 3: **73,0% ± 4,5** (73 victòries, 0 empats, 27 derrotes). Profunditat 7,0 davant de 7,3.
- Contra profe1: **11,0% ± 3,1** (11-0-89).

**Què s'hi veu.** Generar menys jugades ajuda, tot i que els nodes per jugada són gairebé els mateixos.

## Pas 5. Aprofita la iteració a mitges i para si el resultat és segur

**Què canvia.** A cada iteració es prova primer la millor jugada de l'anterior. Per això, si el temps s'acaba a mitja iteració, també en podem fer servir el resultat. Si ja hi ha una victòria o una derrota demostrada, la cerca s'atura.

**Idea clau.** La jugada d'una iteració a mitges només és fiable perquè la primera que s'ha mirat és la millor d'abans.

**Proves.**

- Contra el pas 4: **69,0% ± 4,6** (69 victòries, 0 empats, 31 derrotes). Profunditat 5,8 davant de 7,8.
- Contra profe1: **22,0% ± 4,2** (22-0-78).

**Què s'hi veu.** La profunditat mitjana baixa perquè ja no es continua cercant quan el resultat és segur. És un bon exemple que la profunditat sola no diu si es juga millor.

## Pas 6. Afegeix la taula de transposicions

**Què canvia.** Es guarden les posicions ja analitzades, amb el valor, la profunditat, el tipus de valor i la millor jugada. Si la posició torna a sortir, s'aprofita el valor o, com a mínim, la jugada es prova primer.

**Idea clau.** Amb la poda, sovint només sabem que el valor és com a mínim o com a màxim un número. Per això es guarda el tipus.

**Proves.**

- Contra el pas 5: **77,0% ± 4,2** (76 victòries, 2 empats, 22 derrotes). Profunditat 6,5 davant de 6,0.
- Contra profe1: **30,0% ± 4,5** (28-4-68).

**Què s'hi veu.** Es miren menys de la meitat dels nodes, perquè consultar la taula costa temps, i tot i així es juga millor.
