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
- Implemetació negamax amb alfa-beta. Prova amb profunditat 2.
- Prova 1 (manual): MyPlayer (negres) vs. Humà (blanques), 2 partida, 2 victòries MyPlayer (jugada 17 i jugada 34), temps no mesurat. El bot ha anat avançant per la columna A i ha fet servir explosions per eliminar pedres rivals fins a aconseguir guanyar la partida, això demostra que Negamax ja és capaç de trobar jugades útils i aprofitar les oportunitats per guanyar.
- Prova 2: MyPlayer(negres) vs. Profe(blanques), 1 partida, 1 victòria Profe (jugada 41), temps no mesurat. El profe ha aprofitat l'exposició de les pedres negres, i al final MyPlayer ha perdut la seva última pedra després de l'explosió. De moment, només estem explorant a profunditat 2 i MyPlayer només té en compte (evalua) la quantitat de pedres. 
-Prova 2: MyPlayer(negres) vs. Random(blanques), 2 partida, 2 victòria Profe (jugada 11 i jugada 17), temps no mesurat. Veiem que Myplayer guanya contra Random, això ja ens indica que hem avançat ja que el nostre jugador aconsegueix guanyar la partida, negamax amb alfa i beta de moment avança. 
 
