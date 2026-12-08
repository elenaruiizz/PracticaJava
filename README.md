                                        ENTREGA 1:

La clase Ratones representa un individuo y valida sus propios datos.
Poblaciones contiene la colección de ratones y gestiona las operaciones sobre ella 
(añadir, buscar, eliminar, modificar), incluida la unicidad del código, porque eso depende de toda 
la población y no de un ratón aislado.

Pruebas

45 pruebas JUnit :

Clase de prueba	    Qué comprueba
CromosomasTest	    Esterilidad y poligamia; rechazo de macho con dos X y hembra con Y
RatonesTest	        Ratón válido; rechazo de código vacío, fecha futura, peso ≤ 0 y temperatura fuera de 30–45
PoblacionesTest	    Días 1–269, códigos duplicados, buscar, eliminar y modificar por código
GestorCSVTest	    Guardar y cargar con y sin ratones; rechazo de archivos incorrectos sin alterar la población activa


Estado del desarrollo

Funciona:

Las 10 opciones del menú: salir, abrir, crear, añadir, listar, eliminar, modificar, consultar, guardar y guardar como.
Aviso de cambios sin guardar al salir, abrir o crear.
Aviso cuando no hay población activa y control de opciones de menú inválidas.
Validación de todos los datos de la población, los ratones y los cromosomas.
Esterilidad y poligamia calculadas a partir de las mutaciones.
Guardado y carga en CSV (UTF-8, ;, entrecomillado), también de poblaciones vacías.
Una carga fallida no modifica la población activa.

Estructura del programa
Clase	    Capa	    Responsabilidad
Main	    Interfaz	Bucle del menú y una función por cada opción. Guarda la población activa.
Menu	    Interfaz	Muestra las opciones por pantalla.
Poblaciones	Lógica	    Datos de la población y lista de ratones: añadir, buscar, eliminar, modificar.
Ratones	    Lógica	    Un ratón: sus datos y su validación.
Cromosomas	Lógica	    Sexo y mutaciones; calcula esterilidad y poligamia.
GestorCSV	Persistencia	Guarda y carga una población en CSV.



Estructura de datos elegida

Los ratones se guardan en un ArrayList<Ratones> dentro de Poblaciones.

Buscar, añadir (comprobando que el código no esté repetido) y eliminar por código cuestan O(n), porque hay que recorrer 
la lista.
Lo he elegido por sencillez, porque conserva el orden de inserción y porque se ordena fácilmente con sort(), lo que 
será útil en la Entrega 2.

Formato del CSV

UTF-8, separador ;, 13 columnas. Primera fila: cabecera. Segunda: la población. Resto: un ratón por fila.

tipo;nombrePoblacion;responsable;dias;codigo;fechaNacimiento;peso;sexo;temperatura;observaciones;mutacionX1;mutacionX2;mutacionY
POBLACION;Población A;Ana García;120;;;;;;;;;
RATON;;;;R001;2026-03-14;25;MACHO;37.2;;false;;true
RATON;;;;R002;2026-04-02;22;HEMBRA;36.8;"Revisar; posible fiebre";true;true;
Fechas en formato AAAA-MM-DD, temperatura con punto decimal, sexo MACHO o HEMBRA, mutaciones true o false.
Un macho deja vacía mutacionX2; una hembra deja vacía mutacionY.
Los textos con ;, comillas o saltos de línea van entre comillas, con las comillas internas duplicadas.



                                                ENTREGA 2
Menú
Opción	        Operación
    0	        Salir  (avisa si hay cambios sin guardar)
    1	        Abrir   población desde CSV
    2	        Crear   nueva población
    3	        Añadir  ratón
    4	        Listar ratones ordenados por referencia, nacimiento o peso
    5	        Eliminar ratón por referencia
    6	        Modificar ratón por referencia
    7	        Consultar ratón (incluye esterilidad y poligamia)
    8	        Guardar
    9	        Guardar como
    10	        Modificar nombre, responsable y días de la población
    11	        Configurar escenario virtual
    12	        Simular la población registrada o el escenario virtual


Entrega 1 (se conservan):

Crear, abrir, guardar y guardar como, también poblaciones vacías.
Añadir, buscar, listar, modificar, consultar y eliminar ratones por referencia.
Validación de todos los datos, referencias únicas y configuraciones cromosómicas imposibles.
Esterilidad y poligamia calculadas a partir de las mutaciones.
Una carga fallida no modifica la población activa.

Entrega 2:

- Días de permanencia: múltiplo de 45 entre 45 y 630.
- Edición de nombre, responsable y días (opción 10).
- Listado ordenado por referencia, nacimiento (más antiguo primero) o peso (mayor primero), con desempate por 
referencia ascendente. La ordenación se hace sobre una copia.
- Compatibilidad con los CSV de la Entrega 1: si los días ya no son válidos, se piden unos nuevos o se cancela la 
carga. El archivo no se modifica hasta que se guarda.
- Escenario virtual con NR, M, ME, MP, HE y días, validados.
- Simulación de Montecarlo: familias sin repetir ratones en un ciclo, poligamia, camadas según los casos A, B y C, 
padre biológico alternativo, herencia de un cromosoma de cada progenitor y madurez a partir del ciclo k + 2.
Varias repeticiones con semillas reproducibles (semilla inicial + número de repetición).
Tabla por ciclo de la primera repetición completa y resumen con media, mínimo y máximo del tamaño final, repeticiones completadas y truncadas, y semillas usadas.
Límite de seguridad de 20 000 individuos sin incorporar generaciones parciales.
La simulación trabaja con copias: no modifica la población registrada ni el CSV.

Limitaciones conocidas:
Buscar, añadir y eliminar ratones cuesta O(n) y formar las familias de un ciclo O(n²) en el peor caso, 
por usar ArrayList. Es suficiente para el tamaño de las poblaciones del enunciado.
El escenario virtual solo se guarda en memoria y se pierde al cerrar el programa.
La semilla inicial se lee como un entero de tipo int.
La tabla de resultados es ancha: se lee mejor con la consola a pantalla completa.
No hay interfaz gráfica ni gráficos (son opcionales).
Estructura del programa
Clase	                    Capa	        Responsabilidad
Main	                    Interfaz	    Bucle del menú, lectura de datos y una función por opción. 
                                            Muestra los resultados de la simulación.

Menu	                    Interfaz	    Muestra las opciones.
Poblaciones	                Gestión	        Datos de la población y lista de ratones: 
                                            añadir, buscar, eliminar, modificar y ordenar.

Ratones	                    Gestión	        Un ratón registrado y la validación de sus datos.
Cromosomas	                Gestión	        Sexo y mutaciones; calcula esterilidad y poligamia.
GestorCSV	                Persistencia	Guarda y carga poblaciones en CSV.
DiasIncompatiblesException	Persistencia	Avisa de un CSV antiguo con días que ya no valen.
EscenarioVirtual	Simulación	Parámetros de una población virtual.
RatonSimulado	Simulación	Ratón de la simulación: id, ciclo de nacimiento y cromosomas.
Simulador	Simulación	Genera la población inicial y ejecuta una repetición con su semilla.
EstadoCiclo	Simulación	Recuento de la población al final de un ciclo.
ResultadoRepeticion	Simulación	Semilla, estados por ciclo y si se truncó.
Estructura de datos

Los ratones se guardan en ArrayList. Buscar por referencia es una búsqueda secuencial, O(n); 
ordenar con List.sort y un Comparator cuesta O(n log n). 
Se eligió por sencillez, porque conserva el orden de inserción, se ordena directamente y permite elegir un elemento 
al azar por posición en O(1).

Formato del CSV

UTF-8, separador ;, 13 columnas. .

tipo;nombrePoblacion;responsable;dias;codigo;fechaNacimiento;peso;sexo;temperatura;observaciones;mutacionX1;
mutacionX2;mutacionY
POBLACION;Población A;Ana García;135;;;;;;;;;
RATON;;;;R001;2026-03-14;25;MACHO;37.2;;false;;true
RATON;;;;R002;2026-04-02;22;HEMBRA;36.8;"Revisar; posible ratón enfermo";true;true;
Fechas AAAA-MM-DD, temperatura con punto decimal, sexo MACHO o HEMBRA, mutaciones true o false.
Un macho deja vacía mutacionX2; una hembra deja vacía mutacionY.
Los textos con ;, comillas o saltos de línea van entre comillas, con las comillas internas duplicadas.
Archivo de ejemplo

ejemplo.csv: población con 135 días y 4 ratones (machos y hembras, con y sin mutaciones, 
y observaciones con ; y comillas). Es compatible con las dos entregas: 135 está entre 1 y 269 y es múltiplo de 45.

Pruebas

He realizado distintos test que hacen lo siguiente:

Clase de prueba	    	        Qué comprueba
CromosomasTest	    	        Esterilidad, poligamia y configuraciones imposibles
RatonesTest	        	        Ratón válido y rechazo de datos inválidos
PoblacionesTest	    	        Días 45–630, duplicados, búsqueda, eliminación, modificación, ordenación con desempates y edición de la población
GestorCSVTest	    	        Guardar y cargar, archivos incorrectos y compatibilidad con CSV de la Entrega 1
SimuladorTest	    	        Porcentajes extremos, determinismo de la semilla, familias sin repetir, herencia, esterilidad, madurez, falta de reproductores, población vacía y límite de 20 000

