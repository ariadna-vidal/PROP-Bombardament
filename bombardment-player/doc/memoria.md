# Memòria · [G_592] 

Membres: Ariadna Vidal i Pablo De Vicente-tutor

## 1. Millores i optimitzacions

1.1. Negamax amb poda alfa-beta (v0.1)
Què millora. Permet triar la jugada tenint en compte les respostes del rival, i no només el tauler actual.
Com ho fa. Negamax és un minimax que aprofita que el que és bo per a un jugador és dolent per a l’altre: el valor d’una posició és el màxim dels valors dels fills canviats de signe. La poda alfa-beta deixa d’explorar una branca quan ja se sap que el rival no la permetria. El resultat és el mateix que sense poda, amb menys nodes.
Proves. Manuals, a profunditat 2: dues victòries contra un humà, dues contra l’aleatori i una derrota contra profe1. No hem comparat la cerca amb i sense poda alfa-beta.

1.2. Aprofundiment iteratiu (v0.2)
Què millora. Aprofita tot el temps disponible sense haver de fixar la profunditat per endavant.
Com ho fa. Cerca a profunditat 1, després 2, després 3, fins que s’acaba el temps. Si una iteració no acaba, és queda amb el resultat de l'última iteració acabada. A més, cada iteració ajuda la següent, perquè la millor jugada trobada es prova primer.
Proves. Vam passar de profunditat 2 a 8 i 9 a 200 ms i vam guanyar tres partides manuals contra profe1. 

1.3. Control del temps (v0.2 i v0.3)
Què millora. Evita perdre partides per no respondre a temps.
Com ho fa. Quan s’acaba el temps, el motor crida timeout() des d’un altre fil i es posa a cert una variable volatile. Cada node la consulta. Si és certa, llança una excepció que surt de cop de tota la recursió. L’excepció no guarda la traça. 
Proves. Amb la v0.3 vam tenir una partida perduda per temps en un challenge de 20, i vam afegir més comprovacions. En les següents proves ja no vam tenir cap altre incidència amb el temps.












## 2. Heurística

Per començar, veiem les debilitats de MyPlayer jugant unes quantes partides. Algunes d'elles són: no valorar perill d'explosió (s'exposa massa), no prioritza explotar les pedres del rival sobretot quan és necessàri (està a 1 casella de guanyar i no l'explota), 

## 3. Resum de resultats

Resultats finals contra profe1 i entre versions pròpies.

## 4. Declaració d'ús de la IA

Obligatòria, encara que no n'hàgiu fet servir (en aquest cas, digueu-ho). Vegeu l'apartat "Ús de la IA" del README del projecte.

| Eina | Per a què (part del codi o de la memòria) | Exemples de peticions |
|---|---|---|
| p. ex. GitHub Copilot | autocompletat a `MyPlayer.java` | — |
| p. ex. ChatGPT / Claude | script per fer les gràfiques de profunditat a partir dels CSV | "Fes un script en Python que llegeixi..." |

Valoració breu: en què us ha ajudat i en què no.
