# Registre d'experiments

## 2026-12-26 · tag `v0.1-negamax_alfa_beta`
Implemetació negamax amb alfa-beta. Prova amb profunditat 2. Hem fet varies proves amb la interfície.

- Prova 1: MyPlayer vs. humà. (prova manual amb la interfície)
    · 1a partida: Victòria MyPlayer (jugada 17). Nodes explorats no mesurat. Temps no mesurat. Profunditat 2. 
    · 2a partida: Victòria MyPlayer (jugada 34). Nodes explorats no mesurat. Temps no mesurat. Profunditat 2.
    El bot ha anat avançant per la columna A i ha fet servir explosions per eliminar pedres rivals fins a aconseguir guanyar la partida, això demostra que Negamax ja és capaç de trobar jugades útils i aprofitar les oportunitats per guanyar.

- Prova 2: MyPlayer vs. profe1. (prova manual amb la interfície)
    · 1a partida: Victòria profe1 (jugada 41). Nodes explorats no mesurat. Temps no mesurat. Profunditat 2. 
    El profe1 ha aprofitat l'exposició de les pedres negres, i al final MyPlayer ha perdut la seva última pedra després de l'explosió. De moment, només estem explorant a profunditat 2 i MyPlayer només té en compte (evalua) la quantitat de pedres. 

- Prova 3: MyPlayer vs. random. (prova manual amb la interfície)
    · 1a partida: Victòria MyPlayer (jugada 11). Nodes explorats no mesurat. Temps no mesurat. Profunditat 2. 
    · 2a partida: Victòria MyPlayer (jugada 17). Nodes explorats no mesurat. Temps no mesurat. Profunditat 2.
    Veiem que Myplayer guanya contra Random, això ja ens indica que hem avançat ja que el nostre jugador aconsegueix guanyar la partida, negamax amb alfa i beta de moment avança. 
 
## 2026-12-26 · tag `v0.2-negamax_alfa_beta_IDS_temps`
Hem implementat l'aprofundiment iteratiu (IDS) i el mecanisme de control del temps.

- Prova 1: MyPlayer vs. profe1 (prova manual amb la interfície).
    · 1a partida: victòria de MyPlayer (jugada 28). 1.976.172 nodes. Temps: 201 ms. Profunditat: 8.
    · 2a partida: victòria de MyPlayer (jugada 28). 2.104.014 nodes. Temps: 200 ms. Profunditat: 9.
    · 3a partida: victòria de MyPlayer (jugada 28). 2.175.469 nodes. Temps: 202 ms. Profunditat: 9.
    Els resultats son molt bons, MyPlayer ha guanyat les tres partides i ha aconseguit arribar a profunditats de 8 i 9. Això suposa una millora important. Observem que els temps passen lleugerament de 200 ms, canviem el temps i comprovem que funciona. 

- Prova 2: MyPlayer vs. profe1 (prova manual amb la interfície canviant el temps a 50 i després a 100).
    · 1a partida: victòria de MyPlayer (jugada 43). 279.290 nodes. Temps: 55 ms. Profunditat: 12.
    · 2a partida: victòria de profe1 (jugada 19). 1.133.890 nodes. Temps: 110 ms. Profunditat: 8.
    Comprovem així que el cotrol de temps funciona i trobem una debilitat, MyPlayer no té prou en compte les pedres del rival que estan apunt d'arribar a la meta.   

- Prova 3: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats.
    Resultats: 20 partides; 5 victòries, 15 derrotes i 0 empats; puntuació: 25,0% ± 9,9; profunditat mitjana: 6,77 vs 5,32; cap partida perduda per incidències. 
    Fitxers: exemple-20261226-192809.html, exemple-20261226-192809.csv. 
    Veiem que hem perdut les 10 partides jugant amb blanques i hem guanyat la meitat jugant amb negres. No podem atribuir tot això a l'heurística per tant hem de fer varies comprovacions del nostre algorisme. 

## 2026-12-26 · tag `v0.3-millores_temps`
Hem introduit una petita millora respecte l'herística bàsica que només tenia en compte la quantitat de pedres. Hem fet un balanç de les nostres millors explosions i les millors explorions del rival.

- Prova 1: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats.
    Resultats: 20 partides; 4 victòries, 16 derrotes i 0 empats; puntuació: 20,0% ± 9,2; profunditat: 6,45 vs 5,68; cap partida perduda per incidències. Temps: 260 ms.
    Fitxers: exemple-20261227-130503.html, exemple-20261227-130503.csv.
    Veiem que la nostra millora de l'herística ha fallat comppletament, ja que encara tenim més derrotes que amb l'heurística que ja teniem posada. 

Hem fet una altre prova amb l'heurística antiga i veiem que funciona millor que la actual ja que ens ha donat més victòries. 

- Prova 2: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats.
    Resultats: 20 partides; 9 victòries, 11 derrotes i 0 empats; puntuació: 45,0% ± 11,4; profunditat: 7,67 vs 5,75; cap partida perduda per incidències. Temps: 289 ms. 
    Fitxers: exemple-20261227-132015.html, exemple-20261227-132015.csv.
    Veiem que la nostra millora de l'herística ha fallat completament, ja que encara tenim més derrotes que amb l'heurística que ja teniem posada. Per tant, la deixem de banda. El problema que seguim veient és que quan juguem blanques sempre perdem (les blanques comencen jugant).

Hem tornat a comprovar l'heurística antiga i hem trobat un detall important respecte totes les altres partides, MyPlayer ha aconseguit guanyar amb les blanques. 

- Prova 3: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats. 
    Resultats: 20 partides; 6 victòries, 14 derrotes i 0 empats; puntuació: 30,0% ± 10.5; profunditat: 6,54 vs 5,20; una partida perduda per incidències (temps). Temps: 241 ms.
    Fitxers: exemple-20261227-133815.html, exemple-20261227-133815.csv.
    Podem descartar que jugar amb les blanques sigui sempre un problema i hem de revisar el control de temps.

Hem afegit més comprovacions de timeout i amb varies proves-10 hem vist que no hem tinugt cap incidència, per tant, el control de temps està controlat i seguim estudiant heurística.

- Prova 4: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats. 
    Resultats: 20 partides; 8 victòries, 12 derrotes i 0 empats; puntuació: 40,0% ± 11.2; profunditat: 7,31 vs 5,78; cap partida perduda per incidències. Temps: 282 ms.
    Fitxers: exemple-20261227-145628.html, exemple-20261227-145628.csv. Veiem que hem solucionat el timeout juntament amb altres proves sense incidències.  

## 2026-12-28 · tag `v0.4-millores_en_la_cerca`

Hem refet la cerca amb bitboards i hi hem afegit taula de transposicions.

- Prova 1: Challenge benchmark-A MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats. 
    Resultats: MyPlayer vs profe1: 4-16-0 (V-D-T)  puntuació; 20.0% ± 9.2  Elo -241  plies 77.3  prof. 7.43 vs 5.73 Temps total: 279 s Fitxers: exemple-2026-12-28-120546.html i exemple-2026-12-28-120546.csv. 

- Prova 2: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats. 
    Resultats: 20 partides; 5 victòries, 15 derrotes i 0 empats; puntuació: 25,0% ± 9,9; profunditat: 7,30 vs 5,63; cap partida perduda per incidències. Temps: 274 ms.
    Fitxers: exemple-20261229-141340.html, exemple-20261229-141340.csv.
    Veiem que les millores implementades no són massa faborables, així que hem de repassar on falla i millorar els errors. Sobretot treiem que aprofundir més no vol dir una millor cerca si no avaluem bé les posicions. 


## 2026-12-29 · tag `v0.5-millores_en_l'heurística`

Hem estat estudiant possibles errors del nostre codi i al veure que tot s'esta executant bé hem decidit anar a per l'heurística. Hem introduit la millora de que avalui cada pedra diferent depenent de la fila en la que es troba. 

- Prova 1: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats. 
    Resultats: 20 partides; 14 victòries, 6 derrotes i 0 empats; puntuació: 70,0% ± 10,5; profunditat: prof. 6,25 vs 5,81; cap partida perduda per incidències. Temps: 280 ms.
    Fitxers: exemple-20261229-171137.html, exemple-20261229-171137.csv.
    Veiem que la millora ha donat bons resultats. Un altre aspecte important és que, en aquesta prova, hem explorat a menys profunditat en comparació amb les versions anteriors. Això ens deixa ben clar que és més important valorar correctament les posicions que explorar molts més nodes.  

- Prova 2: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats. 
    Resultats: 20 partides; 17 victòries, 3 derrotes i 0 empats; puntuació: 85,0% ± 8,2  profunditat: prof. 5,91 vs 5,44; cap partida perduda per incidències. Temps: 253 ms.
    Fitxers: exemple-20261229-172738.html, exemple-20261229-172738.csv.
    Hem fet una altra prova per assegurar que realment el nostre codi està funcionant bé i ho hem pogut confirmar.


## 2026-12-29 · tag `v0.6-ordenació_jugades`
Hem incorporat una millora en l'ordenació de les jugades. Ara, abans d'explorar-les, calculem una puntuació per prioritzar les explosions més favorables.

- Prova 1: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats.
    Resultats: 20 partides; 15 victòries, 3 derrotes i 2 empats; puntuació: 80,0% ± 8,4; profunditat mitjana: 6,44 vs 6,04; cap partida perduda per incidències. Temps: 274 ms.
    Fitxers: exemple-20261229-181503.html, exemple-20261229-181503.csv.

- Prova 2: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats.
    Resultats: 20 partides; 13 victòries, 6 derrotes i 1 empat; puntuació: 67,5% ± 10,4; profunditat mitjana: 5,98 vs 5,85; cap partida perduda per incidències. Temps: 303 ms.
    Fitxers: exemple-20261229-182025.html, exemple-20261229-182025.csv.
    Observem que ens hem passat molt poc del límit de 300 ms però tampoc hem perdut per incidències, cal estar alerta. 

- Prova 3: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats.
    Resultats: 20 partides; 14 victòries, 2 derrotes i 4 empats; puntuació: 80,0% ± 7,6; profunditat mitjana: 7,48 vs 7,01; cap partida perduda per incidències. Temps: 245 ms.
    Fitxers: exemple-20261229-183926.html, exemple-20261229-183926.csv.

- Prova 4: Challenge prova-10 MyPlayer vs. profe1. 200 ms/jugada, 1 en paral·lel, jugadors aïllats.
    Resultats: 20 partides; 15 victòries, 1 derrota i 4 empats; puntuació: 85,0% ± 6,4; profunditat mitjana: 7,72 vs 7,14; cap partida perduda per incidències. Temps: 235 ms.
    Fitxers: exemple-20261229-184601.html, exemple-20261229-184601.csv.

Veiem que els resultats són força bons i que hem aconseguit arribar a una puntuació màxima del 85,0%. Tot i això, els resultats varien entre les diferents proves. També veiem que la profunditat assolida ha anat augmentant en les dues últimes proves, ha aconseguit explorar més jugades i pot ser degut a la facilitat de trobar jugades bones amb la millora incorporada. 
