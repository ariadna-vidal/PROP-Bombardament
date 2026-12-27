# Registre d'experiments

Una entrada per etapa, en ordre cronològic. Cada entrada té data, tag de GitHub, què s'ha fet,
quines proves s'han fet i amb quin resultat, i els fitxers que ho avalen (a `../experiments/`).
Vegeu el README del projecte (apartat "Registre d'experiments") per al detall.

## AAAA-MM-DD · tag `v0.1-...`

- **Què s'ha fet:** ...
- **Proves:** challenge ... vs ..., N partides, obertures ..., ... ms/jugada.
- **Resultat:** ...% ± ... · profunditat mitjana ... vs ... · incidències: cap.
- **Fitxers:** `experiments/AAAA-MM-DD-....html` i `.csv`.
- **Conclusió:** ...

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

## 2026-12-26 · tag `v1.0-millora_balanc_explosions`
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
