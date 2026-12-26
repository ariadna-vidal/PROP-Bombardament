# Memòria · [G_592] 

Membres: Ariadna Vidal i Pablo De Vicente-tutor

## 1. Millores i optimitzacions

1.1. Implemetació negamax amb poda alfa-beta

Hem implementat Negamax amb poda alfa-beta per explorar les possibles jugades i trobar la que dona millor resultat.

L'algorisme primer comprova si la partida ha acabat. Si no és així, mira si hem arribat a profunditat 0 i, en aquest cas, avalua la posició amb evaluate(). Si encara podem continuar explorant, creem una còpia del tauler per cada moviment possible i cridem Negamax recursivament per veure quin resultat tindria cada jugada. Fem servir la poda alfa-beta per deixar d'explorar les branques que ja sabem que no poden millorar el resultat.

Hem comprovat que MyPlayer és capaç d'obrir-se camí i trobar jugades guanyadores contra el jugador humà i Random. Tot i això, encara ens falta provar més situacions, detectar possibles punts febles i augmentar la profunditat de cerca per aconseguir que jugui millor. 

## 2. Heurística

Descripció, per què funciona, ajust de paràmetres i aportació de cada part (experiments).

## 3. Resum de resultats

Resultats finals contra profe1 i entre versions pròpies.

## 4. Declaració d'ús de la IA

Obligatòria, encara que no n'hàgiu fet servir (en aquest cas, digueu-ho). Vegeu l'apartat "Ús de la IA" del README del projecte.

| Eina | Per a què (part del codi o de la memòria) | Exemples de peticions |
|---|---|---|
| p. ex. GitHub Copilot | autocompletat a `MyPlayer.java` | — |
| p. ex. ChatGPT / Claude | script per fer les gràfiques de profunditat a partir dels CSV | "Fes un script en Python que llegeixi..." |

Valoració breu: en què us ha ajudat i en què no.
