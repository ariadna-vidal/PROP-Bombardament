# Memòria · [G_592] 

Membres: Ariadna Vidal i Pablo De Vicente-tutor

## 1. Millores i optimitzacions

- 1.1. Negamax amb poda alfa-beta (v0.1)
Què millora. Permet triar la jugada tenint en compte les respostes del rival, i no només el tauler actual.
Com ho fa. Negamax és un minimax que aprofita que el que és bo per a un jugador és dolent per a l’altre: el valor d’una posició és el màxim dels valors dels fills canviats de signe. La poda alfa-beta deixa d’explorar una branca quan ja se sap que el rival no la permetria. El resultat és el mateix que sense poda, amb menys nodes.
Proves. Manuals, a profunditat 2: dues victòries contra un humà, dues contra l’aleatori i una derrota contra profe1. No hem comparat la cerca amb i sense poda alfa-beta.

- 1.2. Aprofundiment iteratiu (v0.2)
Què millora. Aprofita tot el temps disponible sense haver de fixar la profunditat per endavant.
Com ho fa. Cerca a profunditat 1, després 2, després 3, fins que s’acaba el temps. Si una iteració no acaba, és queda amb el resultat de l'última iteració acabada. A més, cada iteració ajuda la següent, perquè la millor jugada trobada es prova primer.
Proves. Vam passar de profunditat 2 a 8 i 9 a 200 ms i vam guanyar tres partides manuals contra profe1. 

- 1.3. Control del temps (v0.2 i v0.3)
Què millora. Evita perdre partides per no respondre a temps.
Com ho fa. Quan s’acaba el temps, el motor crida timeout() des d’un altre fil i es posa a cert una variable volatile. Cada node la consulta. Si és certa, llança una excepció que surt de cop de tota la recursió. L’excepció no guarda la traça. 
Proves. Amb la v0.3 vam tenir una partida perduda per temps en un challenge de 20, i vam afegir més comprovacions. En les següents proves ja no vam tenir cap altre incidència amb el temps.

- 1.4. Millores en la cerca (v0.4) 
Què millora. Busca que la cerca sigui més ràpida i no repeteixi feina, per arribar a més profunditat amb el mateix temps. 
L'heurística no canvia: continua sent la diferència de pedres. 
Canvis realitzats. 
    · Bitboards: cada jugador és un número de 64 bits (long), amb un 1 a cada casella on té una pedra. Moure o explotar són unes poques operacions de bits i ja no cal copiar un GameStatus a cada jugada. 
    · Gir del tauler: la cerca sempre mira el tauler des del punt de vista de qui mou, i així les regles només s'escriuen per a un color. 
    · Victòria immediata: si qui mou pot arribar a la meta en una jugada, la posició es dona per guanyada sense explorar-la més. 
    · Explosions inútils: no es generen les que no toquen cap pedra rival, tret que no hi hagi cap altra jugada. 
    · Taula de transposicions: guarda les posicions ja analitzades (2^22 entrades, 59 MB) per no repetir-les i per provar primer la millor jugada coneguda. 
Proves. CercaTest comprova que les jugades i la victòria immediata coincideixen amb l'API oficial en 300 partides a l'atzar, i que la cerca encerta el resultat de finals de fins a quatre pedres. Contra profe1 hem comparat la v0.4 amb la darrera prova de la v0.3:

| Versió | Puntuació | Nodes per jugada | Profunditat | Fitxers a experiments/ |
|---|---|---|---|---|
| v0.3 (prova 4)	| 40,0% ± 11,2	| 2.490.000	| 7,31	| exemple-20261227-145628 |
| v0.4	| 20,0% ± 9,2	| 9.160.000	| 7,43	| exemple-20261228-120546 |

- 1.5. Ordenació de jugades (v0.6)
Què millora. Intenta reduir el temps necessari per trobar bones jugades explorant primer les jugades més prometedores.
Com ho fa. Hem incorporat un sistema de puntuació per ordenar les jugades abans d'explorar-les. Primer es prova la millor jugada guardada a la taula de transposicions. Després es prioritzen les explosions segons el seu balanç (pedres rivals eliminades - pedres pròpies). Les explosions amb un balanç positiu o nul es proven abans que els passos, mentre que les explosions desfavorables queden al final. També hem ampliat la generació de jugades per incloure totes les explosions legals. Ho hem implementat creant una matriu de puntuacions a part per cada nivell de cerca. 
Proves. Hem realitzat tres challenges de 20 partides contra profe1, a 200 ms per jugada. Hem obtingut puntuacions del 72,5%, 80,0 i 82,5%. Els resultats són bons, però encara no podem afirmar que l'ordenació hagi suposat una millora significativa.

- 1.6.Implementació Killer Moves
Què millora. Intenta millorar l'eficiència de la poda alfa-beta prioritzant les jugades que provoquin talls beta i evitar explorar branques que ja no poden millorar el resultat. Això permet aprofitar millor el temps.
Com ho fa. Utilitzem una matriu killerMoves que guarda les dues Killer Moves de cada nivell de cerca. Una Killer Move és una jugada que ha provocat un tall beta (alfa >= beta) en una altra posició del mateix nivell de l'arbre. Quan trobem un tall beta, desem la jugada com a primera Killer Move i desplacem l'anterior primera a la segona posició. No guardem les explosions, només els moviments normals. Al començament de cada nova cerca reiniciem les Killer Moves.

Proves. Hem fet un challenge de 100 partides contra profe1, utilitzant 50 obertures i canviant els colors, amb 200 ms per jugada. Hem aconseguit 92 victòries, 4 derrotes i 4 empats, amb una puntuació del 94,0% ± 2,2. La profunditat mitjana ha estat de 7,89, davant de 5,90 de profe1, per tant, hem aconseguit augmentar la profunditat en el mateix temps. 


## 2. Heurística

L'heurística bàsica del nostre jugador es basava principalment en la diferència de pedres entre els dos jugadors. És a dir, valorava positivament les posicions en què teníem més pedres que el rival i negativament aquelles en què en teníem menys.

- 2.1. Primera millora a l'heurística (v0.5)
El problema d'aquesta valoració és que no tenia en compte la situació de les pedres dins del tauler. Per exemple, dues posicions podien tenir exactament el mateix nombre de pedres, però en una les nostres pedres podien estar molt més a prop de la fila d'arribada que en l'altra, en aquestes dues situacions es considerava que tenien el mateix valor.

Per solucionar-ho, hem incorporat una nova característica: l'avançament de les pedres cap a la fila objectiu. A partir d'aquesta millora, el jugador avalua dos aspectes: material (la diferència entre el nombre de pedres pròpies i les del rival) i avançament (la posició de les pedres respecte de la seva fila de sortida i la seva meta).

Per calcular l'avançament, assignem una puntuació a cada fila del tauler. Les files inicials tenen una puntuació molt baixa o nul·la, mentre que les puntuacions augmenten progressivament a mesura que les pedres s'apropen a la meta. Així, una pedra més avançada aporta més valor que una pedra que encara es troba a prop de la sortida.

La valoració final evalua aquests dos factors: Valor = Material + Avançament_{propi} - Avançament_{rival}. D'aquesta manera, el jugador no només intenta conservar més pedres que el rival, sinó que també busca avançar les seves pròpies pedres i dificultar el progrés de les contràries.

## 3. Resum de resultats

Challenges contra profe1, de 20 partides cadascun. La profunditat és la mitjana de MyPlayer i de profe1.

| Versió | V-D-T | Puntuació | Profunditat | Incidències | Fitxers a `experiments/` |
|---|---|---|---|---|---|
| v0.2 | 5-15-0 | 25,0% ± 9,9 | 6,77 vs 5,32 | 0 | `exemple-20261226-192809` |
| v0.3, amb balanç d'explosions | 4-16-0 | 20,0% ± 9,2 | 6,45 vs 5,68 | 0 | `exemple-20261227-130503` |
| v0.3, prova 2 | 9-11-0 | 45,0% ± 11,4 | 7,67 vs 5,75 | 0 | `exemple-20261227-132015` |
| v0.3, prova 3 | 6-14-0 | 30,0% ± 10,5 | 6,54 vs 5,20 | 1 (temps) | `exemple-20261227-133815` |
| v0.3, prova 4 | 8-12-0 | 40,0% ± 11,2 | 7,31 vs 5,78 | 0 | `exemple-20261227-145628` |
| v0.4 | 4-16-0 | 20,0% ± 9,2 | 7,43 vs 5,73 | 0 | `exemple-20261228-120546` |
| v0.5, prova 1 | 14-6-0 | 70,0% ± 10,5 | 6,25 vs 5,81 | 0 | `exemple-20261229-171137` |
| v0.5, prova 2 | 17-3-0 | 85,0% ± 8,2 | 5,91 vs 5,44 | 0 | `exemple-20261229-172738` |
| v0.6, prova 1 | 14-5-1 | 72,5% ± 9,9 | 6,70 vs 6,21 | 0 | `exemple-20261229-194246` |
| v0.6, prova 2 | 15-3-2 | 80,0% ± 8,4 | 7,44 vs 6,47 | 0 | `exemple-20261229-194732` |
| v0.6, prova 3 | 16-3-1 | 82,5% ± 8,3 | 6,96 vs 6,26 | 0 | `exemple-20261229-195938` |
| v0.7, prova 1 | 92-4-4 | 94,0% ± 2,2 | 7,89 vs 5,90 |	0 | `exemple-20261229-211952` |



## 4. Declaració d'ús de la IA

Obligatòria, encara que no n'hàgiu fet servir (en aquest cas, digueu-ho). Vegeu l'apartat "Ús de la IA" del README del projecte.

| Eina | Per a què (part del codi o de la memòria) | Exemples de peticions |
|---|---|---|
| Claude | Escriptura de la memoria | Redacta la memoria correctamente y pon en una tabla el resumen de los resultados. |
| Claude | Planificacio de treball | Haz una guia detallada por pasos de que debemos hacer para poder ganar a el profe1. |

Valoració breu: en què us ha ajudat i en què no.
