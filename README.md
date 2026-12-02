# Estructuras de Datos No Lineales (Java)

Implementación en Java de tres estructuras de datos no lineales:

| Estructura | Clase | Representación |
|---|---|---|
| Árbol binario de búsqueda | `ArbolBinario<T>` | Arreglo de nodos (los hijos se guardan como **índices**) |
| Árbol binario de búsqueda (con rotaciones AVL) | `ArbolEnlazado<T>` | Nodos enlazados (los hijos se guardan como **referencias**) |
| Grafo dirigido y ponderado | `GrafoAdyacencia<T,K>` | **Matriz de adyacencia** + lista de nodos |

Este documento explica **cada clase y cada método**: lo que ya existía en el proyecto original y lo que se corrigió o se agregó después.

En cada método aparece una de estas marcas:

- 🟢 **Original**: ya existía y funcionaba; no se modificó o solo se le quitó el comentario `TODO`.
- 🟡 **Corregido**: ya existía, pero tenía un error o le faltaba una validación.
- 🔵 **Nuevo**: estaba vacío (solo regresaba `false`, `0` o `null`) o no existía.

---

## Índice

1. [Estructura del proyecto](#1-estructura-del-proyecto)
2. [Cómo compilar y ejecutar](#2-cómo-compilar-y-ejecutar)
3. [Resumen de cambios](#3-resumen-de-cambios)
4. [Interfaces](#4-interfaces)
5. [Clases de nodos](#5-clases-de-nodos)
6. [ArbolEnlazado](#6-arbolenlazado)
7. [ArbolBinario (arreglo)](#7-arbolbinario-arreglo)
8. [GrafoAdyacencia](#8-grafoadyacencia)
9. [App (programa de prueba)](#9-app-programa-de-prueba)
10. [Pruebas realizadas](#10-pruebas-realizadas)

---

## 1. Estructura del proyecto

```
EstructurasNoLineales/
├── .classpath / .project / .settings/   ← Configuración de Eclipse (JDK 21)
├── texto                                ← 12 nombres que App carga en los árboles
└── src/ito/dsc/ed/
    ├── app/
    │   └── App.java                     ← Programa principal de prueba
    ├── interfaces/
    │   ├── Arbol.java                   ← Contrato de los árboles
    │   └── Grafo.java                   ← Contrato del grafo
    └── clases/
        ├── NodoArreglo.java             ← Nodo para ArbolBinario
        ├── NodoEnlazado.java            ← Nodo para ArbolEnlazado
        ├── NodoGrafo.java               ← Vértice del grafo
        ├── ArcoGrafo.java               ← Arista (con peso) del grafo
        ├── ArbolBinario.java
        ├── ArbolEnlazado.java
        └── GrafoAdyacencia.java
```

## 2. Cómo compilar y ejecutar

**Con Eclipse:** `File → Import → Existing Projects into Workspace`, seleccionar la carpeta y ejecutar `App.java`.

**Con IntelliJ:** abrir la carpeta, marcar `src` como *Sources Root* y ejecutar `App.java`.

**Desde la terminal** (se necesita JDK 21 o mayor), parado en la carpeta del proyecto:

```bash
javac -d bin $(find src -name '*.java')
```

```bash
java -cp bin ito.dsc.ed.app.App
```

> `App` lee el archivo `texto` desde la carpeta actual. Si no lo encuentra, usa la misma lista de nombres escrita en el código.

## 3. Resumen de cambios

### Errores que hacían fallar el programa

| Archivo | Problema | Solución |
|---|---|---|
| `ArbolBinario` | El constructor hacía `(NodoArreglo<T>[]) new Object[size]`. En Java un `Object[]` **no se puede convertir** a `NodoArreglo[]`, así que lanzaba `ClassCastException` en cuanto se creaba el árbol. | Se crea `new NodoArreglo[size]`. |
| `ArbolBinario` | `add` buscaba siempre desde el índice `0` como raíz, pero al borrar la raíz otro nodo pasa a ser la raíz. | Se agregó el atributo `raiz` (índice de la raíz). |
| `GrafoAdyacencia` | `desplaza()` copiaba `matriz[k+1]` con `k` hasta `size`. Con la matriz llena, `k+1` se salía del arreglo (`ArrayIndexOutOfBoundsException`). | Se recorre hasta `size-1` y después se limpia el último renglón y la última columna. |
| `GrafoAdyacencia` | `removeNodo` comparaba `i == matriz.length-1` (la capacidad) en lugar del último nodo ocupado. | Siempre se usa `desplaza(i)`, que ya cubre todos los casos. |
| `GrafoAdyacencia` | `updateArco` hacía `((ArcoGrafo)matriz[y][x]).getItem()` sin revisar si la celda era `null`. Fallaba en la primera celda sin arco (`NullPointerException`). | Se revisa `arco != null` antes de usarlo. |
| `GrafoAdyacencia` | `addArco` y `removeArco` fallaban si se les pasaba un nodo `null`, que es justo lo que regresa `getNodoGrafo(i)` cuando el índice no existe. | `existe()` regresa `-1` si recibe `null`. |
| `ArbolEnlazado` | `rotacion()` con el árbol vacío llamaba `null.getDer()`. | `alturaRotacion(null)` regresa `0` y `rotacion(null)` regresa `null`. |

### Métodos que estaban vacíos y se implementaron

- `ArbolBinario`: `search`, `remove`, `numeroDeHojas`, `altura`, `preorden`, `inorden` y `postorden`.
- `ArbolEnlazado`: `search`.

### Métodos nuevos

- `ArbolBinario`: `indiceDe`, `bajarDerecha`, `promueveIzq`, `size` e `isEmpty`, además de los auxiliares recursivos de cada recorrido.
- `ArbolEnlazado`: `rotacion(nodo)`, `balancear`, `construir`, `estaBalanceado` e `isEmpty`.
- `GrafoAdyacencia`: `getNodoGrafo(T)`, `getArco`, `numeroNodos`, `isEmpty` y `toString`, que imprime la matriz.

### Otras mejoras

- Las rotaciones dobles `rdi` y `rdd` tenían una instrucción que se sobrescribía dos líneas después. Se quitó; el resultado es el mismo.
- `rotacion()` ahora también rota cuando el hijo tiene factor de equilibrio **0** (`>=` / `<=` en lugar de `>` / `<`). Ese caso aparece después de borrar nodos y antes no se rotaba.
- `updateNodo` ya no deja renombrar un nodo con un valor que ya tiene otro nodo.
- Los métodos públicos rechazan `null` en lugar de fallar.
- Se quitaron los comentarios `// TODO Auto-generated method stub`.
- `App` ahora imprime resultados. Antes ejecutaba operaciones pero no mostraba nada.

---

## 4. Interfaces

### `Arbol<T>` 🟢

Define lo que debe poder hacer cualquier árbol del proyecto:

| Método | Qué hace |
|---|---|
| `boolean add(T item)` | Inserta `item`. Regresa `false` si ya existía o si no hay espacio. |
| `boolean search(T item)` | Indica si `item` está en el árbol. |
| `boolean remove(T item)` | Elimina `item`. Regresa `false` si no estaba. |
| `int numeroDeHojas()` | Cuenta los nodos sin hijos. |
| `int altura()` | Número de niveles (árbol vacío = 0, solo raíz = 1). |
| `List<T> preorden()` | Recorrido Raíz → Izquierdo → Derecho. |
| `List<T> inorden()` | Recorrido Izquierdo → Raíz → Derecho. En un árbol de búsqueda sale **ordenado**. |
| `List<T> postorden()` | Recorrido Izquierdo → Derecho → Raíz. |

### `Grafo<T,K>` 🟢

`T` es el tipo de dato de los nodos (por ejemplo `String`) y `K` el tipo del peso de los arcos (por ejemplo `Integer`).

| Método | Qué hace |
|---|---|
| `boolean addNodo(T item)` | Agrega un vértice. |
| `boolean addArco(origen, destino, K item)` | Crea un arco dirigido `origen → destino` con peso `item`. |
| `NodoGrafo<T> removeNodo(T item)` | Elimina el vértice y **todos sus arcos**, y regresa el nodo eliminado. |
| `ArcoGrafo<K> removeArco(origen, destino)` | Elimina el arco `origen → destino` y lo regresa. |
| `boolean updateNodo(T item1, T item2)` | Cambia el valor de un vértice. |
| `boolean updateArco(K item1, K item2)` | Cambia el peso de un arco. |
| `boolean hayConexion(T item1, T item2)` | Indica si hay un arco en **cualquier sentido** entre dos vértices. |

---

## 5. Clases de nodos

### `NodoEnlazado<T>` 🟢

Nodo para `ArbolEnlazado`. Guarda:

- `item`: el dato.
- `izq` y `der`: **referencias** a los hijos (`null` si no hay hijo).

Métodos: constructor (crea el nodo sin hijos), `getItem`, `getIzq`/`setIzq` y `getDer`/`setDer`.

### `NodoArreglo<T>` 🟢

Nodo para `ArbolBinario`. Guarda:

- `item`: el dato.
- `izq` y `der`: **índices** dentro del arreglo donde están los hijos (`-1` si no hay hijo).

Métodos: constructor (`izq = der = -1`), `getItem`, `getIzq`/`setIzq` y `getDer`/`setDer`.

### `NodoGrafo<T>` 🟢

Vértice del grafo. Tiene `item` con `getItem`/`setItem`.

Redefine `equals` y `hashCode`: **dos nodos son iguales si tienen el mismo `item`**. Gracias a eso, el grafo puede buscar un nodo comparándolo con los de su lista.

### `ArcoGrafo<K>` 🟢

Arista del grafo. Su `item` es el **peso** o etiqueta del arco. Tiene `getItem`/`setItem`, `equals`/`hashCode` por `item` y `toString`.

---

## 6. `ArbolEnlazado`

Árbol binario de **búsqueda**: para cada nodo, todo lo que está a su izquierda es menor y todo lo que está a su derecha es mayor. No admite duplicados.

**Atributo:** `raiz`, la referencia al nodo raíz (`null` si el árbol está vacío).

### Constructor 🟢

`ArbolEnlazado()` crea el árbol vacío (`raiz = null`).

### `getPadre(r, item)` (privado) 🟢

Busca **dónde se debe insertar** `item`. Baja recursivamente desde `r`:

1. Si `item` es igual al nodo actual, regresa `null`: el elemento ya existe y no se debe insertar.
2. Si `item` es menor, va a la izquierda. Si no hay hijo izquierdo, el nodo actual es el padre buscado.
3. Si es mayor, hace lo mismo hacia la derecha.

### `add(item)` 🟡

1. Si `item` es `null`, regresa `false` *(validación nueva)*.
2. Si el árbol está vacío, el nuevo nodo pasa a ser la raíz.
3. Si no, usa `getPadre` para encontrar el padre y cuelga el nuevo nodo a su izquierda o derecha según la comparación.
4. Regresa `true` si se insertó y `false` si era un duplicado.

### `search(item)` y `search(r, item)` 🔵

*Antes siempre regresaba `false`.*

Búsqueda binaria recursiva:

- Si el nodo es `null`, el elemento no está y regresa `false`.
- Compara con `compareTo`: si es igual regresa `true`; si es menor busca en el subárbol izquierdo; si es mayor, en el derecho.

Complejidad: **O(h)**, donde *h* es la altura del árbol.

### `getPadre(padre, r, item)` (privado) 🟢

Esta versión de tres parámetros busca el **padre del nodo que contiene `item`**, que es lo que se necesita para borrar. Lleva en `padre` el nodo anterior mientras baja. Si encuentra `item`, regresa `padre`; si llega a `null`, regresa `null` (no existe).

### `bajarDerecha(r)` (privado) 🟢

Baja por la derecha hasta el último nodo, que es el **mayor** de ese subárbol.

### `promueveIzq(r)` (privado) 🟢

Es la pieza clave del borrado. Calcula qué subárbol debe ocupar el lugar de `r` cuando `r` se elimina:

- Si `r` no tiene hijo izquierdo, lo reemplaza su hijo derecho.
- Si sí tiene, el subárbol **derecho** de `r` se cuelga a la derecha del **mayor del subárbol izquierdo** (lo encuentra con `bajarDerecha`). Después el hijo izquierdo sube a ocupar el lugar de `r`.

Así se conserva la propiedad de búsqueda: todo lo del subárbol derecho es mayor que cualquier elemento del izquierdo.

```
Eliminar 50:          50                  30
                     /  \                /  \
                   30    70     →      20    40
                  /  \                         \
                20    40                        70
```

### `remove(item)` 🟡

1. Si el árbol está vacío o `item` es `null`, regresa `false` *(validación de `null` nueva)*.
2. Si `item` está en la raíz, `raiz = promueveIzq(raiz)`.
3. Si no, busca el padre con `getPadre(null, raiz, item)`. Si no lo encuentra, regresa `false`.
4. Revisa si el nodo a borrar es el hijo izquierdo o el derecho del padre y lo reemplaza con `promueveIzq`.

### `numeroDeHojas()`, `numeroDeHojas(r)` y `esHoja(r)` 🟢

Recorre el árbol recursivamente: un nodo `null` cuenta 0, una hoja (sin hijos) cuenta 1 y cualquier otro nodo suma las hojas de sus dos subárboles.

### `altura()` y `altura(r)` 🟢

`altura(null) = 0`; para cualquier otro nodo, `1 + max(altura izquierda, altura derecha)`.

### `alturaRotacion(r)` (privado) 🟡

Calcula el **factor de equilibrio**: `altura(der) - altura(izq)`.

- `> 1`: el nodo está cargado a la derecha.
- `< -1`: el nodo está cargado a la izquierda.

*Corrección:* ahora regresa `0` si `r` es `null`, en lugar de fallar.

### `preorden()`, `inorden()` y `postorden()` 🟢

Los tres llenan una `LinkedList` con un recorrido recursivo:

- **Preorden:** agrega el nodo, luego recorre la izquierda y después la derecha.
- **Inorden:** recorre la izquierda, agrega el nodo y recorre la derecha. Da los elementos **ordenados**.
- **Postorden:** recorre la izquierda, luego la derecha y al final agrega el nodo.

### Rotaciones (privadas)

Reacomodan los nodos para reducir la altura **sin romper el orden** del árbol.

| Método | Nombre | Cuándo se usa |
|---|---|---|
| `rsi(r)` 🟢 | Rotación simple a la izquierda | `r` cargado a la derecha y su hijo derecho también (caso Derecha-Derecha). |
| `rsd(r)` 🟢 | Rotación simple a la derecha | `r` cargado a la izquierda y su hijo izquierdo también (caso Izquierda-Izquierda). |
| `rdi(r)` 🟡 | Rotación doble (Izquierda-Derecha) | `r` cargado a la izquierda, pero su hijo izquierdo cargado a la derecha. |
| `rdd(r)` 🟡 | Rotación doble (Derecha-Izquierda) | `r` cargado a la derecha, pero su hijo derecho cargado a la izquierda. |

**`rsi`:** el hijo derecho sube y `r` queda como su hijo izquierdo. El subárbol izquierdo que tenía el hijo pasa a ser el derecho de `r`.

```
  r                 hD
   \               /  \
    hD     →      r    c
   /  \            \
  b    c            b
```

**`rdi`:** el nieto (`hijoIzq.der`) sube a la posición de `r`. Su subárbol izquierdo pasa a `hijoIzq` y su subárbol derecho pasa a `r`.

```
      r                 n
     /                /   \
   hI       →       hI     r
     \
      n
```

*Corrección en `rdi` y `rdd`:* la primera instrucción (`r.setIzq(nieto)` / `r.setDer(nieto)`) se sobrescribía dos líneas después, así que se quitó. El resultado no cambia.

### `rotacion(r)` (privado) 🔵 y `rotacion()` 🟡

`rotacion(r)` revisa el factor de equilibrio de `r` y de su hijo, aplica la rotación que corresponda y regresa la **nueva raíz** de ese subárbol:

```
factor >  1 y factor(hijo der) >= 0  → rsi
factor < -1 y factor(hijo izq) <= 0  → rsd
factor < -1 y factor(hijo izq) >  0  → rdi
factor >  1 y factor(hijo der) <  0  → rdd
cualquier otro caso                   → no se rota
```

El método público `rotacion()` hace lo mismo que la versión original, **solo en la raíz**: `raiz = rotacion(raiz)`.

Correcciones:

- Ya no falla con el árbol vacío.
- Ahora usa `>=` / `<=` para el caso en que el hijo está equilibrado (factor 0). Antes ninguna condición se cumplía y no se rotaba.

### `balancear()` y `construir(l, ini, fin)` 🔵

Equilibra **todo** el árbol, no solo la raíz:

1. Obtiene los elementos en `inorden()`, es decir, ya ordenados.
2. `construir` toma el elemento **de en medio** como raíz y construye recursivamente el subárbol izquierdo con la mitad izquierda y el derecho con la mitad derecha.

El resultado es un árbol con la menor altura posible, ⌈log₂(n+1)⌉, y el mismo contenido.

### `estaBalanceado()` 🔵

Regresa `true` si **ningún nodo** tiene un factor de equilibrio mayor que 1 en valor absoluto (la condición AVL).

### `isEmpty()` 🔵

Regresa `true` si `raiz == null`.

---

## 7. `ArbolBinario` (arreglo)

Es el mismo árbol binario de búsqueda, pero guardado en un **arreglo de tamaño fijo**. Cada `NodoArreglo` guarda en `izq`/`der` el índice del arreglo donde está su hijo.

**Atributos:**

- `items[]`: el arreglo de nodos.
- `size`: cuántos nodos hay. Los nodos ocupan las posiciones `0` a `size-1`.
- `raiz` 🔵: índice de la raíz (`-1` si está vacío). Se agregó porque después de borrar la raíz ya no está necesariamente en la posición 0.

Ejemplo después de insertar `juan`, `pedro` y `ana`:

```
índice:   0             1              2
item:    juan          pedro          ana
izq:      2             -1             -1
der:      1             -1             -1
raiz = 0
```

### Constructor `ArbolBinario(int size)` 🟡

Crea el arreglo con capacidad para `size` nodos, deja `size = 0` y `raiz = -1`.

*Corrección:* antes hacía `(NodoArreglo<T>[]) new Object[size]`, que **lanzaba `ClassCastException`**: un arreglo creado como `Object[]` no puede usarse como `NodoArreglo[]`. Ahora se crea con `new NodoArreglo[size]`.

### `seLocaliza(item)` (iterativo) y `seLocaliza(i, item)` (recursivo) 🟢

Equivalen a `getPadre` del árbol enlazado, pero con índices. Regresan el **índice del padre** donde se debe insertar `item`, o `-1` si `item` ya existe.

`add` usa la versión recursiva. La iterativa se conserva como alternativa y ahora empieza en `raiz` en lugar de `0`.

### `add(item)` 🟡

1. Si `item` es `null` o el arreglo está lleno, regresa `false`.
2. Si está vacío, guarda el nodo en la posición 0 y esa posición pasa a ser la `raiz`.
3. Si no, busca el padre con `seLocaliza(raiz, item)`. El nodo nuevo se guarda en `items[size]`, al final del arreglo, y el padre apunta a ese índice por la izquierda o por la derecha.

### `indiceDe(item)` (privado) 🔵

Búsqueda binaria **iterativa**. Empieza en `raiz` y sigue los índices `izq`/`der` hasta encontrar `item` (regresa su índice) o llegar a `-1` (no existe).

### `search(item)` 🔵

`indiceDe(item) != -1`.

### `bajarDerecha(i)` y `promueveIzq(i)` (privados) 🔵

Hacen exactamente lo mismo que en `ArbolEnlazado`, pero con índices: el subárbol derecho del nodo eliminado se cuelga del mayor de su subárbol izquierdo.

### `remove(item)` 🔵

El arreglo no puede quedar con "huecos", así que el borrado tiene dos fases:

**Fase 1: desconectar el nodo del árbol**

1. Baja desde `raiz` guardando el `padre` hasta encontrar el índice `i` de `item`. Si no existe, regresa `false`.
2. Calcula `reemplazo = promueveIzq(i)`.
3. Si `i` era la raíz, `raiz = reemplazo`. Si no, el padre apunta a `reemplazo` por el lado donde estaba `i`.

**Fase 2: compactar el arreglo**

4. Mueve el **último nodo** (`size-1`) al hueco `i`.
5. Busca cualquier nodo que apuntara a `size-1` y lo cambia para que apunte a `i`. Si la raíz era `size-1`, ahora es `i`.
6. Pone `items[size-1] = null` y hace `size--`.

Así los nodos siempre ocupan las posiciones `0..size-1` y `add` puede seguir insertando al final.

### `numeroDeHojas()` y `altura()` 🔵

Misma lógica recursiva que en el árbol enlazado, usando índices (`-1` hace el papel de `null`).

### `preorden()`, `inorden()` y `postorden()` 🔵

Mismos recorridos recursivos, empezando en `raiz`.

### `size()` e `isEmpty()` 🔵

Regresan el número de nodos y si el árbol está vacío.

---

## 8. `GrafoAdyacencia`

Grafo **dirigido y ponderado** guardado en una matriz de adyacencia:

- `lista`: `ArrayList` con los vértices. La **posición** de cada vértice en la lista es su renglón y su columna en la matriz.
- `matriz[i][j]`: el `ArcoGrafo` que va del vértice `i` al vértice `j`, o `null` si no hay arco.
- `size`: **índice del último vértice** (`-1` si está vacío). El número de vértices es `size + 1`.

```
Arcos: A→A(3), A→C(7), A→E(8), B→C(5) ...

           A     B     C     D     E
     A     3     -     7     -     8      ← renglón = origen
     B     -     -     5     -     -
     C     -     -     -     6     9
     D     5     -     -     -     -
     E     -     7     -     -     1
                                          columna = destino
```

### Constructor `GrafoAdyacencia(int size)` 🟢

Crea una matriz de `size × size` (la capacidad máxima de vértices) y una lista vacía.

### `contains(item)` (privado) 🟡

Indica si ya existe un vértice con ese valor. Ahora reutiliza `existe(item)` en lugar de repetir el mismo ciclo.

### `existe(NodoGrafo)` y `existe(T)` (privados) 🟡

Regresan la **posición** del vértice en `lista` (que es también su índice en la matriz), o `-1` si no existe. Una versión busca por nodo (usa `NodoGrafo.equals`) y la otra por valor.

*Corrección:* si reciben `null`, regresan `-1` en lugar de fallar.

### `addNodo(item)` 🟡

Agrega el vértice al final de la lista e incrementa `size`. Regresa `false` si el valor ya existe, si la matriz está llena o si `item` es `null` *(esto último es nuevo)*.

### `addArco(origen, destino, item)` 🟢

Busca los índices `i` (origen) y `j` (destino). Si ambos existen, guarda `new ArcoGrafo(item)` en `matriz[i][j]`. Si ya había un arco, lo reemplaza.

### `desplaza(i)` (privado) 🟡

Cuando se elimina el vértice `i`, hay que eliminar también su **renglón** y su **columna**:

1. Sube un lugar todos los renglones que están después de `i`.
2. Recorre a la izquierda todas las columnas que están después de `i`.
3. Limpia (pone `null` en) el último renglón y la última columna, que quedaron repetidos.

*Corrección:* antes recorría `k` hasta `size` y leía `matriz[k+1]`. Con la matriz llena eso **se salía del arreglo**. Además no limpiaba explícitamente la última fila y columna.

### `removeNodo(item)` 🟡

Busca el índice del vértice. Si existe, lo quita de la lista, llama a `desplaza(i)`, hace `size--` y regresa el nodo eliminado. Si no existe, regresa `null`.

*Corrección:* antes tenía un caso especial con `i == matriz.length-1` (comparaba con la capacidad en lugar de con el último vértice). Ya no hace falta, porque `desplaza` cubre todos los casos.

### `removeArco(origen, destino)` 🟡

Obtiene el arco `matriz[origen][destino]`, pone esa celda en `null` y regresa el arco (o `null` si no había). Ahora usa `existe(NodoGrafo)`, que acepta `null`.

### `updateNodo(item1, item2)` 🟡

Cambia el valor del vértice `item1` por `item2`.

*Corrección:* regresa `false` si `item2` ya pertenece a **otro** vértice. Sin esa validación quedarían dos vértices iguales y `existe()` solo encontraría el primero.

### `updateArco(item1, item2)` 🟡

Recorre la matriz y cambia el peso del **primer** arco cuyo peso sea `item1`.

*Corrección:* antes llamaba `getItem()` sobre celdas vacías y **fallaba con `NullPointerException`**. Ahora se salta las celdas `null`.

### `hayConexion(item1, item2)` 🟢

Regresa `true` si existe `item1 → item2` **o** `item2 → item1`.

### `getNodoGrafo(int i)` 🟡

Regresa el vértice que está en la posición `i`, o `null` si no existe. Ahora también valida índices negativos.

### `getNodoGrafo(T item)` 🔵

Busca el vértice por su valor. Por ejemplo, `grafo.getNodoGrafo("C")`.

### `getArco(origen, destino)` 🔵

Consulta el arco `origen → destino` **sin borrarlo**.

### `numeroNodos()` e `isEmpty()` 🔵

`size + 1` y `size == -1`.

### `toString()` 🔵

Regresa la matriz de adyacencia como texto, con los nombres de los vértices como encabezados. Las celdas sin arco aparecen como `-`.

---

## 9. `App` (programa de prueba)

El programa original creaba el grafo pero no imprimía nada. Ahora:

**`pruebaGrafo()`**

1. Crea el grafo A–E con los 9 arcos originales e imprime la matriz.
2. Prueba `removeArco(C,D)`, `hayConexion(C,D)`, `updateArco(9,90)`, `updateNodo(B,Z)` y `removeNodo(E)`.
3. Imprime la matriz final.

**`pruebaArboles()`**

1. Lee los nombres del archivo `texto`.
2. Los inserta en un `ArbolEnlazado` y en un `ArbolBinario`.
3. Imprime los 3 recorridos, la altura y el número de hojas.
4. Prueba `search` y `remove` en ambos árboles, y `balancear()` en el enlazado.

Salida:

```
===== GRAFO DE ADYACENCIA =====
Matriz inicial:
           A     B     C     D     E
     A     3     -     7     -     8
     B     -     -     5     -     -
     C     -     -     -     6     9
     D     5     -     -     -     -
     E     -     7     -     -     1

removeArco(C,D) -> ArcoGrafo [item=6]
hayConexion(C,D) -> false
updateArco(9,90) -> true
updateNodo(B,Z) -> true
removeNodo(E) -> NodoGrafo [item=E]

Matriz final:
           A     Z     C     D
     A     3     -     7     -
     Z     -     -     5     -
     C     -     -     -     -
     D     5     -     -     -

===== ARBOL ENLAZADO =====
Preorden:  [juan, ana, alma, pedro, luisa, juana, julian, lupe, sandra, petra, ximena, ulises]
Inorden:   [alma, ana, juan, juana, julian, luisa, lupe, pedro, petra, sandra, ulises, ximena]
Postorden: [alma, ana, julian, juana, lupe, luisa, petra, ulises, ximena, sandra, pedro, juan]
Altura: 5  Hojas: 5
search(lupe) -> true
remove(pedro) -> true
Inorden:   [alma, ana, juan, juana, julian, luisa, lupe, petra, sandra, ulises, ximena]
Balanceado? false
Tras balancear -> altura 4, balanceado? true

===== ARBOL BINARIO (ARREGLO) =====
Preorden:  [juan, ana, alma, pedro, luisa, juana, julian, lupe, sandra, petra, ximena, ulises]
Inorden:   [alma, ana, juan, juana, julian, luisa, lupe, pedro, petra, sandra, ulises, ximena]
Postorden: [alma, ana, julian, juana, lupe, luisa, petra, ulises, ximena, sandra, pedro, juan]
Altura: 5  Hojas: 5
search(lupe) -> true
remove(juan) -> true
Inorden:   [alma, ana, juana, julian, luisa, lupe, pedro, petra, sandra, ulises, ximena]
```

Los dos árboles dan **exactamente los mismos recorridos**, porque son el mismo árbol de búsqueda guardado de dos formas distintas.

## 10. Pruebas realizadas

Además de `App`, se hizo una prueba de estrés con **300 rondas de 200 operaciones aleatorias** (`add`, `remove`, `search`). Después de cada operación se comprobó que:

- El `inorden` de ambos árboles coincide con un `TreeSet` de Java.
- `preorden`, `postorden`, `altura` y `numeroDeHojas` son iguales en `ArbolBinario` y `ArbolEnlazado`.
- `balancear()` deja el árbol equilibrado sin perder elementos.

En el grafo se probó:

- Que no se puedan agregar más vértices con la matriz llena.
- Borrar vértices intermedios y el último **con la matriz llena** (el caso que antes fallaba).
- Que `updateArco` funcione con celdas vacías.
- Que `updateNodo` rechace duplicados.
- Que los métodos acepten nodos `null` sin fallar.

Todas las pruebas pasaron.
