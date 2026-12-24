# Solución de referencia — Práctica 1 (convocatoria extraordinaria): Trabajo Coordinado entre Humanos

| | |
|---|---|
| **Autores** | Sergio Cavero Díaz, José Manuel Colmenar Verdugo, Eduardo García Pardo, Javier Yuste Moure [REVISAR] |
| **Fecha** | 24 de diciembre de 2026 |
| **Asignatura** | Algoritmos de Búsqueda II — Grado en Inteligencia Artificial |
| **Institución** | Universidad Rey Juan Carlos |
| **Depósito** | BURJC Digital (https://burjcdigital.urjc.es) y Software Heritage (SWHID pendiente) — Handle: https://hdl.handle.net/10115/544177 |
| **Licencia** | MIT (ver [LICENSE](LICENSE)) |

> Material docente en abierto de la Universidad Rey Juan Carlos.

## Qué práctica resuelve

Este repositorio contiene la **solución de referencia** de la **Práctica 1 de la convocatoria extraordinaria** de la asignatura
*Algoritmos de Búsqueda II* (curso 2026-27): **«Trabajo Coordinado entre Humanos»**. El enunciado pide metaheurísticas del **Bloque II – Algoritmos trayectoriales**, con al menos una técnica de construcción de soluciones iniciales y una técnica de búsqueda; aquí se resuelve con **Iterated Greedy** (algoritmo 1, obligatorio) y **recocido simulado** (algoritmo 2, opcional).

El proyecto parte de la plantilla que se entregó al estudiantado
(`Algoritmos-de-busqueda-II/2026-ABIIPractica2Template`, Java 21 + Maven) y respeta todas sus reglas: las
clases originales de `Model` no se han modificado salvo para completar el método
`Evaluator.evaluate`, que la plantilla dejaba sin implementar; la carpeta `src/test` de la
plantilla está intacta (solo se han añadido clases y pruebas nuevas), y `Algorithm1`/`Algorithm2` implementan la interfaz
`Algorithm`.

## El problema

Hay que decidir el orden en el que se fabrican $n$ tótems que pasan, todos en el mismo orden,
por una cadena de $m$ humanos, minimizando el instante en que termina el último tótem
($C_{max}$, *makespan*). Con $p_{i,j}$ el tiempo del tótem $i$ en el humano $j$:

$$
C_{i,1} = C_{i-1,1} + p_{i,1}, \qquad C_{i,j} = \max(C_{i-1,j},\, C_{i,j-1}) + p_{i,j}.
$$

Es el *Permutation Flow Shop Scheduling Problem* (PFSP) con objetivo $C_{max}$; las instancias
de la práctica son las clásicas de Carlier (car) y Reeves (rec). Una solución es una
permutación de los tótems (formato exigido en el fichero CSV de la entrega).

### Ideas comunes a los dos algoritmos

- **Función objetivo** (`Model/Evaluator.java`, método `evaluate`, que la plantilla dejaba sin
  implementar). Aplica la recurrencia anterior guardando una sola fila, en $O(n m)$. Supera la
  prueba `AlgorithmEvaluatorTest` de la plantilla.
- **Aceleración de Taillard** (`Model/FlowShop.java`, método `bestInsertion`). Calcula el
  makespan de insertar un tótem en las $k+1$ posiciones de una secuencia parcial de $k$ tótems
  en $O(k m)$ mediante cabezas $e$, colas $q$ y tiempos $f$ del tótem insertado.
- **Constructivo NEH** (`Algorithms/Constructive/NEH.java`). Ordena los tótems de mayor a menor
  tiempo total y los inserta uno a uno en su mejor posición.
- **Búsqueda local de inserción** (`Algorithms/LocalSearch/InsertionLocalSearch.java`). Extrae
  cada tótem (en orden aleatorio) y lo reinserta en la mejor posición; repite mientras haya
  mejora.
- **Límite de tiempo**: $5 \cdot n \cdot m$ ms con un mínimo de 1 s por instancia
  (`Algorithms/TimeBudget.java`), muy por debajo de los 60 s permitidos.

## Algoritmos

### Algoritmo 1 — Iterated Greedy (`Algorithms/Algorithm1.java`, `Algorithms/Metaheuristics/IteratedGreedy.java`)

Según Ruiz y Stützle (2007):

1. Solución inicial NEH mejorada con la búsqueda local de inserción.
2. Mientras queda tiempo:
   - **Destrucción**: se extraen $d = 4$ tótems al azar.
   - **Reconstrucción**: se reinsertan, uno a uno, en su mejor posición (aceleración de Taillard).
   - **Búsqueda local** de inserción.
   - **Aceptación** tipo recocido con temperatura constante
     $T = 0{,}4 \cdot \sum p_{ij} / (n \cdot m \cdot 10)$: se acepta si mejora y, si empeora
     en $\Delta$, con probabilidad $e^{-\Delta/T}$.

### Algoritmo 2 — Recocido simulado (`Algorithms/Algorithm2.java`, `Algorithms/Metaheuristics/SimulatedAnnealing.java`)

- Solución inicial: NEH.
- **Vecino**: movimiento de inserción aleatorio (se extrae un tótem y se coloca en otra posición),
  evaluado en $O(n m)$.
- **Aceptación** de Metropolis: un empeoramiento $\Delta$ se acepta con probabilidad $e^{-\Delta/T}$.
- **Temperatura inicial**: se estima con 100 movimientos aleatorios para que un empeoramiento
  medio se acepte con probabilidad 0,5.
- **Enfriamiento geométrico en función del tiempo**: $T(t) = T_0 (T_f/T_0)^{t/t_{max}}$ con
  $T_f = T_0/1000$; el tiempo se divide en 5 ciclos y cada ciclo se reinicia (recalentamiento)
  desde la mejor solución conocida.
- **Intensificación final**: búsqueda local de inserción sobre la mejor solución.

## Cómo compilar y ejecutar

Requisitos: Java 21 o superior y Maven 3.

```bash
# Compilar y ejecutar todas las pruebas (las de la plantilla y las añadidas).
# Las pruebas de Algorithm1Test y Algorithm2Test ejecutan cada algoritmo sobre todas las
# instancias, por lo que tardan aproximadamente 25 s cada una.
mvn package

# Solo compilar, sin pruebas
mvn -DskipTests package

# Experimentación: ejecuta los dos algoritmos sobre todas las instancias y escribe
# results/IG.csv, results/SA.csv (formato de entrega del enunciado) y results/resultados.md
java -cp target/classes es.urjc.grafo.ABII.Experiments.Main src/main/resources/instances results
```

Los algoritmos usan una semilla fija (`20252026`), pero se detienen por tiempo, así que los
resultados pueden variar ligeramente entre ejecuciones y máquinas. Los constructores
`Algorithm1(semilla, milisegundos)` y `Algorithm2(semilla, milisegundos)` permiten cambiar la
semilla y el límite de tiempo.

## Estructura del código

```
src/main/java/es/urjc/grafo/ABII/
├── Algorithms/
│   ├── Algorithm.java, Algorithm1.java (IG), Algorithm2.java (SA)
│   ├── TimeBudget.java                     límite de tiempo
│   ├── Constructive/NEH.java, RandomConstructive.java
│   ├── LocalSearch/InsertionLocalSearch.java
│   └── Metaheuristics/IteratedGreedy.java, SimulatedAnnealing.java
├── Experiments/Main.java                   experimentación y ficheros de entrega
└── Model/
    ├── Instance.java, Solution.java       (plantilla, sin cambios)
    ├── Evaluator.java                     (plantilla; implementado el método evaluate)
    └── FlowShop.java                      makespan rápido y aceleración de Taillard (añadida)
src/test/java/
├── Algorithm1Test.java, Algorithm2Test.java, AlgorithmGeneralTest.java, AlgorithmEvaluatorTest.java   (plantilla, sin cambios)
└── FlowShopTest.java   (pruebas añadidas)
results/                 CSV de entrega y tabla de resultados generados con Experiments.Main
```

## Resultados

Una ejecución de cada algoritmo por instancia con la configuración por defecto, en un
Apple M3 Pro con 18 GB de RAM, macOS 15 y Java 24 (GraalVM CE). La columna *Referencia* contiene
los valores que el enunciado exige igualar o mejorar (minimización) (son los mismos que usan las pruebas de la plantilla y
el fichero `Comparacion-defensa.xlsx`). La desviación se calcula como (valor − referencia) / referencia; un valor negativo indica que se mejora la referencia.

| Instancia | Tótems | Humanos | Referencia | IG Cmax | Desv. (%) | Tiempo (s) | SA Cmax | Desv. (%) | Tiempo (s) |
|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|
| instancia2.txt | 13 | 4 | 7166 | 7166 | +0.00 | 1.00 | 7166 | +0.00 | 1.00 |
| instancia5.txt | 10 | 6 | 7720 | 7720 | +0.00 | 1.00 | 7720 | +0.00 | 1.00 |
| instancia6.txt | 8 | 9 | 8505 | 8505 | +0.00 | 1.00 | 8505 | +0.00 | 1.00 |
| instancia12.txt | 20 | 5 | 1140 | 1109 | -2.72 | 1.00 | 1109 | -2.72 | 1.00 |
| instancia14.txt | 20 | 10 | 1621 | 1566 | -3.39 | 1.00 | 1566 | -3.39 | 1.00 |
| instancia17.txt | 20 | 15 | 2049 | 1930 | -5.81 | 1.50 | 1930 | -5.81 | 1.50 |
| instancia18.txt | 20 | 15 | 2032 | 1950 | -4.04 | 1.50 | 1950 | -4.04 | 1.50 |
| instancia21.txt | 30 | 10 | 2189 | 2020 | -7.72 | 1.50 | 2046 | -6.53 | 1.50 |
| instancia22.txt | 30 | 10 | 2181 | 2014 | -7.66 | 1.50 | 2018 | -7.47 | 1.50 |
| instancia26.txt | 50 | 10 | 3391 | 3053 | -9.97 | 2.50 | 3053 | -9.97 | 2.50 |
| instancia27.txt | 50 | 10 | 3386 | 3114 | -8.03 | 2.50 | 3114 | -8.03 | 2.50 |
| instancia29.txt | 75 | 20 | 5673 | 5001 | -11.85 | 7.50 | 5029 | -11.35 | 7.50 |

Los dos algoritmos igualan la referencia en las tres instancias pequeñas de Carlier (que ya es el óptimo) y la mejoran en todas las demás, en unos 22 s en total para las 12 instancias.
Los ficheros `results/*.csv` siguen el formato de entrega del enunciado (cabecera
`Nombre;Apellidos;DNI;Metaheurística` y una línea `instancia;valor;tiempo (s);solución` por
instancia). Los ficheros `Comparacion.xlsx` (con otras instancias, las de evaluación) y `Comparacion-defensa.xlsx` (con las instancias incluidas en el repositorio) de la plantilla se conservan sin rellenar.

## Uso de inteligencia artificial

El código, las pruebas añadidas y este README se han desarrollado con ayuda de un asistente de
inteligencia artificial generativa (Claude, de Anthropic), a partir de los enunciados oficiales y
de la plantilla de la práctica. Los autores han revisado el código y los resultados [REVISAR].

## Licencia

Distribuido bajo la licencia MIT. Consulte el fichero [LICENSE](LICENSE).
