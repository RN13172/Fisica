package com.example.data.repository

import com.example.data.api.GeneratedChallengeExercise
import com.example.data.api.GeneratedQuiz
import com.example.data.api.GeneratedPhysicsExercise

object ChallengeProblemsPool {

    fun getPreGeneratedProblemsForTopic(topicId: String): List<Pair<String, GeneratedChallengeExercise>> {
        return when (topicId) {
            "desafio_1_cinematica" -> listOf(
                "cinematica_1" to GeneratedChallengeExercise(
                    question = "Un repartidor en bicicleta viaja por una avenida recta a velocidad constante de 5 m/s. Si para llegar a su entrega le restan 150 metros, ¿cuánto tiempo demorará bajo las leyes del M.R.U.?",
                    options = listOf("15 segundos", "30 segundos", "50 segundos", "12 segundos"),
                    correctOptionIndex = 1,
                    conceptsTested = "Cálculo de tiempo elemental en M.R.U.",
                    explanation = "Bajo la ley del Movimiento Rectilíneo Uniforme (M.R.U.), la relación básica es d = v * t. Al despejar el tiempo: t = d / v. Sustituyendo los valores: t = 150 m / (5 m/s) = 30 s.",
                    everydayExample = "Cuando usas Google Maps para estimar tu llegada caminando, la aplicación divide la distancia por tu velocidad promedio para calcular los minutos requeridos."
                ),
                "cinematica_2" to GeneratedChallengeExercise(
                    question = "Si dejas caer simultáneamente una bola de boliche pesada y una pluma ligera dentro de un tubo al vacío perfecto, ¿cuál de los dos objetos tocará la base primero según los experimentos de Galileo?",
                    options = listOf(
                        "La bola de boliche debido a su enorme masa gravitatoria",
                        "La pluma ligera porque corta mejor las moléculas de gas",
                        "Ambos objetos llegarán exactamente al mismo instante",
                        "Ninguno tocará el fondo por la ingravidez"
                    ),
                    correctOptionIndex = 2,
                    conceptsTested = "Caída libre ideal en el vacío",
                    explanation = "En ausencia de aire (fricción cero), la aceleración de la gravedad g (9.81 m/s²) actúa de forma idéntica sobre todas las masas. La ecuación y = 0.5 * g * t² depende solo del tiempo y la gravedad, no de la masa del objeto.",
                    everydayExample = "Los astronautas de la misión Apolo 15 recrearon este experimento en la Luna (donde casi no hay atmósfera) con un martillo y una pluma, demostrando físicamente la teoría de Galileo ante millones de televidentes."
                ),
                "cinematica_3" to GeneratedChallengeExercise(
                    question = "Un auto de juguete eléctrico acelera uniformemente desde el reposo a una tasa constante de 2 m/s² durante un lapso de 4 segundos. ¿Qué velocidad final habrá alcanzado al terminar este intervalo lineal?",
                    options = listOf("4 m/s", "6 m/s", "8 m/s", "16 m/s"),
                    correctOptionIndex = 2,
                    conceptsTested = "Velocidad en aceleración constante (M.R.U.A.)",
                    explanation = "La fórmula de velocidad final en aceleración constante es: v_f = v_i + a * t. Partiendo del reposo (v_i = 0), sustituimos: v_f = 0 + 2 m/s² * 4 s = 8 m/s.",
                    everydayExample = "Es lo que experimentas cuando tu auto acelera suavemente para incorporarse a una autopista recta."
                ),
                "cinematica_4" to GeneratedChallengeExercise(
                    question = "Un nadador cruza una piscina olímpica de 50 metros de largo ida y vuelta en un tiempo total de 80 segundos. ¿Cuál es su rapidez promedio?",
                    options = listOf("1.25 m/s", "0.625 m/s", "1.5 m/s", "0 m/s"),
                    correctOptionIndex = 0,
                    conceptsTested = "Rapidez y velocidad promedio",
                    explanation = "La rapidez promedio es la distancia total dividida por el tiempo transcurrido. La distancia recorrida de ida y vuelta es 50 m + 50 m = 100 m. Dividiendo esto por el tiempo de 80 s: Rapidez = 100 m / 80 s = 1.25 m/s.",
                    everydayExample = "La rapidez promedio mide qué tan rápido te moviste en tu recorrido total de correr a la tienda y volver a casa, mientras que tu velocidad promedio neta total sería cero al regresar al punto de partida."
                ),
                "cinematica_5" to GeneratedChallengeExercise(
                    question = "Lanzas una moneda verticalmente hacia arriba en el interior de un elevador estático. En el punto más alto de su trayectoria, ¿cuál es el valor preciso de su aceleración si ignoramos la resistencia del aire?",
                    options = listOf("Cero m/s²", "9.8 m/s² hacia abajo", "9.8 m/s² hacia arriba", "Depende de la masa de la moneda"),
                    correctOptionIndex = 1,
                    conceptsTested = "Aceleración de gravedad en tiro vertical",
                    explanation = "Aunque la velocidad instantánea de la moneda es cero en el punto más alto para revertir su dirección, la aceleración de la gravedad constante de 9.8 m/s² dirigida hacia abajo actúa sobre ella en todo momento mientras esté en el aire.",
                    everydayExample = "Si la aceleración también se hiciera cero en la cima, la moneda simplemente se detendría por completo quedando suspendida flotando en el aire en lugar de descender."
                ),
                "cinematica_6" to GeneratedChallengeExercise(
                    question = "Dos trenes de juguete se desplazan uno hacia el otro sobre una vía recta. El tren A viaja a 2 m/s y el tren B a 3 m/s. Si inicialmente estaban separados por 20 metros, ¿cuántos segundos tardarán en chocar de frente?",
                    options = listOf("10 segundos", "4 segundos", "5 segundos", "8 segundos"),
                    correctOptionIndex = 1,
                    conceptsTested = "Tiempo de encuentro en MRU",
                    explanation = "La velocidad relativa con la que se aproximan ambos móviles es la suma de sus velocidades: v_rel = v_A + v_B = 2 m/s + 3 m/s = 5 m/s. El tiempo para cubrir los 20 m de separación inicial es t = d / v_rel = 20 m / 5 m/s = 4 s.",
                    everydayExample = "Esto explica por qué dos vehículos que viajan en direcciones opuestas hacia un choque frontal experimentan una severidad del impacto mucho mayor."
                ),
                "cinematica_7" to GeneratedChallengeExercise(
                    question = "En una gráfica de Velocidad contra Tiempo (v vs t) para un automóvil que frena uniformemente hasta detenerse, ¿qué representa físicamente el área encerrada bajo la línea descrita?",
                    options = listOf("La aceleración media", "La distancia neta recorrida", "La fuerza de frenado requerida", "La viscosidad del asfalto"),
                    correctOptionIndex = 1,
                    conceptsTested = "Interpretación gráfica en cinemática",
                    explanation = "Dado que la distancia recorrida es numéricamente igual a la integral de la velocidad respecto del tiempo (el área debajo de v contra t), el área geométrica del triángulo formado por la caída de la velocidad nos dará la distancia de frenado.",
                    everydayExample = "Los ingenieros mecánicos analizan estas áreas gráficas en sensores de telemetría para evaluar cuánto recorre un tren de prueba antes de detenerse."
                ),
                "cinematica_8" to GeneratedChallengeExercise(
                    question = "Una bicicleta escolar toma una curva circular de 10 metros de radio a una rapidez fija de 5 m/s. ¿Cuál es la magnitud de su aceleración hacia el centro de la pista?",
                    options = listOf("0.5 m/s²", "2.5 m/s²", "50 m/s²", "10 m/s²"),
                    correctOptionIndex = 1,
                    conceptsTested = "Aceleración centrípeta",
                    explanation = "La aceleración centrípeta para mantener la trayectoria curva depende del cuadrado de la rapidez dividido por el radio: a_c = v² / r. Sustituyendo los valores: a_c = (5)² / 10 = 25 / 10 = 2.5 m/s².",
                    everydayExample = "Es la fuerza inclinada que sientes empujando tu masa lateralmente hacia el marco exterior cuando tu coche entra a velocidad fija en un trébol de autopista."
                )
            )
            "desafio_2_dinamica" -> listOf(
                "dinamica_1" to GeneratedChallengeExercise(
                    question = "Vas en un autobús a velocidad constante y este frena repentinamente. Sientes que tu cuerpo es empujado hacia adelante con violencia. ¿Qué ley física explica este exacto comportamiento natural?",
                    options = listOf(
                        "La primera ley de Newton (Ley de la inercia)",
                        "La tercera ley de Newton (Acción y reacción)",
                        "La ley de gravitación de Kepler",
                        "La ley de Joule para disipación de energía por fricción"
                    ),
                    correctOptionIndex = 0,
                    conceptsTested = "Inercia de la masa física",
                    explanation = "La Primera Ley de Newton postula que todo cuerpo permanece en su estado de reposo o movimiento rectilíneo uniforme a menos que una fuerza neta externa actúe sobre él. Tu cuerpo tiende a conservar la velocidad que llevaba el autobús.",
                    everydayExample = "El cinturón de seguridad está diseñado precisamente para aplicar la fuerza externa necesaria que venza la inercia del pasajero en frenados de emergencia."
                ),
                "dinamica_2" to GeneratedChallengeExercise(
                    question = "Deseas empujar una caja de madera de 10 kg sobre un piso de concreto con fricción despreciable. Si quieres acelerarla exactamente a razón de 3 m/s², ¿con qué fuerza neta debes empujarla?",
                    options = listOf("13 Newtons", "30 Newtons", "3.33 Newtons", "300 Newtons"),
                    correctOptionIndex = 1,
                    conceptsTested = "Segunda ley de Newton (F = m * a)",
                    explanation = "La segunda ley establece la proporcionalidad F = m * a. Sustituyendo los valores: F = 10 kg * 3 m/s² = 30 N de fuerza neta horizontal.",
                    everydayExample = "Por esta razón empujar un carrito de supermercado lleno de alimentos pesados requiere un esfuerzo (fuerza) considerablemente mayor que empujar uno vacío."
                ),
                "dinamica_3" to GeneratedChallengeExercise(
                    question = "Al disparar un rifle de cacería potente, este experimenta un fuerte retroceso ('patada') contra el hombro del tirador directo. ¿Qué principio dinámico describe este empuje hacia atrás?",
                    options = listOf(
                        "La ley de la estática de sólidos",
                        "La conservación del volumen de masa de aire",
                        "La fuerza de atracción gravitatoria mutua",
                        "La tercera ley de Newton (Acción y Reacción)"
                    ),
                    correctOptionIndex = 3,
                    conceptsTested = "Principio de Acción y Reacción",
                    explanation = "A toda acción se opone siempre una reacción igual y contraria. La fuerza que los gases de pólvora expandidos ejercen para expulsar la bala hacia adelante genera una fuerza idéntica en magnitud pero opuesta en dirección sobre el cañón del arma.",
                    everydayExample = "Es la misma física de empuje que permite a las turbinas de un avión comercial o a los cohetes de la NASA despegar propulsando gases calientes hacia abajo."
                ),
                "dinamica_4" to GeneratedChallengeExercise(
                    question = "Arrastras una maleta escolar sobre una alfombra con una fuerza horizontal de 50 Newtons a velocidad constante. ¿Cuál es el valor de la fuerza de fricción ejercida por la alfombra?",
                    options = listOf("Cero Newtons", "50 Newtons en dirección opuesta", "Más de 50 Newtons", "Depende del grosor de la alfombra"),
                    correctOptionIndex = 1,
                    conceptsTested = "Fuerza de fricción estática y dinámica",
                    explanation = "Si la maleta se desplaza a velocidad constante, su aceleración es cero (a = 0), lo que por la Segunda Ley de Newton significa que la fuerza neta es cero. Así, la fuerza de rozamiento debe anular exactamente los 50 N de la fuerza aplicada en sentido contrario.",
                    everydayExample = "Cuando empujas un sofá pesado por una alfombra gruesa, necesitas aplicar un empuje continuo justo equivalente a la fricción de arrastre para mantenerlo a un ritmo regular."
                ),
                "dinamica_5" to GeneratedChallengeExercise(
                    question = "Un péndulo de laboratorio de 6 kg se traslada desde la superficie de la Tierra a la Luna (donde la gravedad es un sexto de la terrestre). ¿Cuál es la masa del péndulo una vez llega a la Luna?",
                    options = listOf("1 kg", "6 kg", "36 kg", "Prácticamente cero"),
                    correctOptionIndex = 1,
                    conceptsTested = "Diferencia analítica entre masa y peso",
                    explanation = "La masa representa la cantidad intrínseca de materia y la inercia del objeto, la cual permanece invariante (6 kg) sin importar su ubicación. Lo que se reduce a un sexto de su valor en la Luna es su peso dinámico en Newtons, ya que depende directamente de la gravedad local.",
                    everydayExample = "Un astronauta en la órbita de ingravidez espacial sigue pesando lo mismo en masa inercial; si choca de espaldas contra una mampara de metal a velocidad, el impacto doliendo depende de su inercia de masa inmóvil."
                ),
                "dinamica_6" to GeneratedChallengeExercise(
                    question = "Dos masas idénticas de 5 kg cuelgan a los extremos opuestos de una polea ideal sin fricción. Si se liberan desde el reposo, ¿cuál será el valor de la tensión en la cuerda de soporte?",
                    options = listOf("Cero Newtons", "98 Newtons", "49 Newtons", "No se puede calcular sin la aceleración"),
                    correctOptionIndex = 2,
                    conceptsTested = "Tensión en cuerdas y poleas de Atwood",
                    explanation = "En este escenario simétrico equilibrado con masas equivalentes m1 = m2 = 5 kg, no existirá aceleración neta (a = 0). Al estar en reposo estático, la tensión equilibra exactamente el peso de uno de los bloques: T = m * g = 5 kg * 9.8 m/s² = 49 Newtons.",
                    everydayExample = "Es la simetría empleada en contrapesos de ascensores comerciales, donde un contrapeso de masa idéntica facilita que los motores solo venzan fuerzas mínimas durante arranques ligeros."
                ),
                "dinamica_7" to GeneratedChallengeExercise(
                    question = "Una laptop de 2 kg reposa sobre un pupitre escolar inclinado 30 grados. ¿Cómo es la fuerza Normal de soporte en comparación con el peso total de la laptop?",
                    options = listOf(
                        "Es exactamente igual al peso",
                        "Es menor que el peso (peso * cos(30°))",
                        "Es mayor que el peso (peso / cos(30°))",
                        "Es cero debido al ángulo de inclinación"
                    ),
                    correctOptionIndex = 1,
                    conceptsTested = "Fuerza normal en planos inclinados",
                    explanation = "La fuerza Normal, que actúa perpendicular al plano inclinado de contacto, equilibra solo la componente perpendicular del peso gravitatorio la cual se calcula como N = m * g * cos(θ). Dado que cos(30°) ≈ 0.866, este valor es menor que el peso puro vertical (m * g).",
                    everydayExample = "Al subir una rampa empinada en coche, disminuye la fuerza normal comprimiendo tus amortiguadores verticales y aumenta la tendencia a deslizarte hacia abajo paralelamente al camino."
                ),
                "dinamica_8" to GeneratedChallengeExercise(
                    question = "Atas una goma de borrar de 0.1 kg al extremo de un hilo de 1 metro de largo y la haces girar horizontalmente a una rapidez constante de 10 m/s. ¿Qué tensión en Newtons debe soportar el hilo para no romperse?",
                    options = listOf("1 Newton", "10 Newtons", "100 Newtons", "5 Newtons"),
                    correctOptionIndex = 1,
                    conceptsTested = "Tensión y fuerza centrípeta",
                    explanation = "La fuerza centrípeta requerida para sujetar la goma en trayectoria circular es provista íntegramente por la tensión del hilo: T = Fc = (m * v²) / r. Al sustituir: T = (0.1 kg * 10²) / 1 m = (0.1 * 100) / 1 = 10 Newtons.",
                    everydayExample = "Cuando juegas al yo-yo o haces girar un llavero con tus dedos de forma vigorosa, puedes sentir la tensión que jala tu yema aumentando rápidamente a mayor velocidad le das."
                )
            )
            "desafio_3_energia" -> listOf(
                "energia_1" to GeneratedChallengeExercise(
                    question = "Una pelota de tenis de 0.1 kg reposa sobre una mesa de noche a 1 metro de altura. Si la gravedad es de 10 m/s², ¿cuánta energía potencial almacena con respecto al suelo?",
                    options = listOf("1 Joule", "10 Joules", "0.1 Joules", "100 Joules"),
                    correctOptionIndex = 0,
                    conceptsTested = "Energía potencial gravitatoria elemental",
                    explanation = "La energía potencial debido a la altura se rige por Ep = m * g * h. Al multiplicar: Ep = 0.1 kg * 10 m/s² * 1 m = 1.0 J (Joule).",
                    everydayExample = "El agua almacenada en las presas hidroeléctricas acumula enormes cantidades de energía potencial a gran altura, la cual luego cae para generar electricidad."
                ),
                "energia_2" to GeneratedChallengeExercise(
                    question = "Si dejas caer un jarrón de vidrio de rozamiento cero desde una repisa alta de 2 metros, ¿qué ocurre con sus energías justo antes de impactar contra el suelo?",
                    options = listOf(
                        "Toda su energía potencial original se convierte íntegramente en energía cinética",
                        "La energía mecánica total decae a cero de forma espontánea",
                        "Se acumula energía magnética en el interior de su estructura atómica",
                        "La energía cinética disminuye y la potencial se incrementa al doble"
                    ),
                    correctOptionIndex = 0,
                    conceptsTested = "Ley de conservación de la energía mecánica",
                    explanation = "Bajo conservación de energía mecánica, la suma Em = Ep + Ec es constante. Al caer la altura h disminuye (Ep decrece) y gana velocidad v (Ec aumenta), resultando en Ep_inicial = Ec_final.",
                    everydayExample = "Es la experiencia típica de una montaña rusa: el vagón desciende a máxima velocidad al final de la colina más alta al transformar su energía de altura en energía de movimiento."
                ),
                "energia_3" to GeneratedChallengeExercise(
                    question = "Un skater de 50 kg de masa se desplaza en una rampa con una velocidad lineal de 4 m/s. ¿Cuál es su energía cinética de traslación?",
                    options = listOf("200 Joules", "400 Joules", "100 Joules", "800 Joules"),
                    correctOptionIndex = 1,
                    conceptsTested = "Cálculo de energía cinética lineal",
                    explanation = "La fórmula para calcular la energía cinética es Ec = 0.5 * m * v². Sustituyendo los valores: Ec = 0.5 * 50 kg * (4 m/s)² = 25 * 16 = 400 J.",
                    everydayExample = "Si un automóvil duplica su velocidad, su energía cinética se cuadruplica (debido al término v²), lo que explica por qué los choques a altas velocidades son geométricamente más dañinos."
                ),
                "energia_4" to GeneratedChallengeExercise(
                    question = "Un alumno empuja un bloque de madera pesada recorriendo 4 metros sobre el piso. Si la fuerza de fricción del piso se opone con 30 Newtons de rozamiento, ¿qué trabajo realiza el rozamiento?",
                    options = listOf("-120 Joules", "120 Joules", "Cero Joules", "-7.5 Joules"),
                    correctOptionIndex = 0,
                    conceptsTested = "Trabajo disipativo de la fuerza de fricción",
                    explanation = "El trabajo físico es W = F * d * cos(θ). Dado que la fuerza de fricción actúa en dirección opuesta al desplazamiento (θ = 180°), cos(180°) = -1. Multiplicando los valores: W = 30 N * 4 m * (-1) = -120 J.",
                    everydayExample = "La fricción quita energía mecánica útil del sistema de tus zapatos al caminar y la disipa como calor invisible sobre las suelas de plástico."
                ),
                "energia_5" to GeneratedChallengeExercise(
                    question = "Un gimnasta escolar salta verticalmente de un trampolín. En su punto de máxima altura, su energía potencial es de 500 Joules. ¿Cuál es su energía mecánica total a mitad de camino del descenso?",
                    options = listOf("250 Joules", "500 Joules", "750 Joules", "Cero Joules"),
                    correctOptionIndex = 1,
                    conceptsTested = "Conservación de la energía mecánica",
                    explanation = "Si despreciamos el impacto y resistencia del aire, la energía mecánica total (Em = Ep + Ec) permanece perfectamente constante. En la máxima altura Ep = 500 J y Ec = 0 (por detenerse momentáneamente), sumando Em = 500 J. A mitad de descenso, Ep baja a 250 J y Ec sube a 250 J, conservando los mismos 500 J.",
                    everydayExample = "La física de los satélites geoestacionarios aprovecha la energía órbita constante para conservar su velocidad sobre la trayectoria del Ecuador terrestre sin gastar combustible dinámico."
                ),
                "energia_6" to GeneratedChallengeExercise(
                    question = "Cargas tu mochila escolar de 5 kg sobre los hombros y caminas horizontalmente a paso firme una distancia de 10 metros. ¿Qué trabajo realiza la fuerza de gravedad sobre tu mochila?",
                    options = listOf("500 Joules", "50 Joules", "Cero Joules", "98 Joules"),
                    correctOptionIndex = 2,
                    conceptsTested = "Fuerza perpendicular y trabajo nulo",
                    explanation = "El trabajo se calcula con W = F * d * cos(θ). Dado que la fuerza de gravedad tira verticalmente hacia abajo y tu movimiento es estrictamente plano-horizontal, el ángulo entre ambas fuerzas es de 90 grados. Como cos(90°) = 0, el trabajo realizado por la gravedad es cero.",
                    everydayExample = "Aunque te canses transportando pesadas maletas distancias interminables sobre la terminal lisa de un aeropuerto, bajo la estricta definición de la física clásica no se está ejerciendo trabajo mecánico útil sobre ellas a favor de la gravedad."
                ),
                "energia_7" to GeneratedChallengeExercise(
                    question = "Un motor eléctrico pequeño eleva un balde de agua de 10 kg a una altura de 6 metros en un tiempo preciso de 5 segundos. Considere g = 10 m/s². ¿Cuál es la potencia desarrollada?",
                    options = listOf("12 Watts", "120 Watts", "60 Watts", "300 Watts"),
                    correctOptionIndex = 1,
                    conceptsTested = "Cálculo de potencia media",
                    explanation = "El trabajo para vencer la gravedad es W = m * g * h = 10 kg * 10 m/s² * 6 m = 600 Joules. La potencia representa la rapidez de realización de trabajo: P = W / t = 600 J / 5 s = 120 Watts.",
                    everydayExample = "Un electrodoméstico como una licuadora requiere motores potentes de mayor Wattaje para lograr destruir hielos duros en pocos segundos."
                ),
                "energia_8" to GeneratedChallengeExercise(
                    question = "Comprimes 10 centímetros (0.1 metros) un resorte de juguete cuya constante de elasticidad es k = 200 N/m. ¿Cuánta energía potencial elástica queda almacenada en el resorte comprimido?",
                    options = listOf("2 Joules", "1 Joule", "20 Joules", "10 Joules"),
                    correctOptionIndex = 1,
                    conceptsTested = "Energía potencial elástica en resortes",
                    explanation = "La energía potencial elástica se rige por Ee = 0.5 * k * x². Sustituyendo los datos: Ee = 0.5 * 200 N/m * (0.1 m)² = 100 * 0.01 = 1.0 Joule.",
                    everydayExample = "Es el almacenamiento mecánico de energía usado en las plumas mecánicas con botón o en las pistolas de dardos de plástico acolchado con resortes de compresión."
                )
            )
            "desafio_4_gravedad" -> listOf(
                "gravedad_1" to GeneratedChallengeExercise(
                    question = "¿Quién postuló primero que la fuerza de atracción entre dos masas depende del producto de sus masas e inversamente del cuadrado de la distancia?",
                    options = listOf("Albert Einstein", "Johannes Kepler", "Sir Isaac Newton", "Galileo Galilei"),
                    correctOptionIndex = 2,
                    conceptsTested = "Ley de Gravitación Universal de Newton",
                    explanation = "Isaac Newton publicó la Ley de Gravitación Universal, que define que la fuerza gravitatoria es atrayente y proporcional a (M * m) / r².",
                    everydayExample = "Esta fuerza invisible mantiene tus pies adheridos al suelo en la Tierra, y a la Luna confinada dando vueltas estables alrededor de nuestro planeta."
                ),
                "gravedad_2" to GeneratedChallengeExercise(
                    question = "La órbita de los planetas alrededor del Sol no es un círculo perfecto. Según la primera ley de Kepler, ¿cuál es la geometría precisa que describen estos cuerpos?",
                    options = listOf(
                        "Una elipse con el Sol situado en uno de sus focos",
                        "Una parábola de escape abierta",
                        "Una trayectoria en espiral áurea de Fibonacci",
                        "Un círculo perfecto oscilante excéntrico"
                    ),
                    correctOptionIndex = 0,
                    conceptsTested = "Primera ley de Kepler sobre órbitas elípticas",
                    explanation = "Kepler descubrió en sus observaciones astronómicas que las órbitas planetarias son elipses y que el Sol se ubica en uno de sus focos, no en el centro.",
                    everydayExample = "Esto explica por qué la distancia de la Tierra al Sol varía ligeramente a lo largo del año calendario."
                ),
                "gravedad_3" to GeneratedChallengeExercise(
                    question = "Si la distancia entre la Tierra y un satélite de telecomunicaciones artificial se redujera a la mitad, ¿cómo cambiaría la fuerza de de gravedad entre ellos?",
                    options = listOf(
                        "Se reduce a la mitad de su fuerza original",
                        "Se incrementa al doble exactamente",
                        "Se reduce a la cuarta parte",
                        "Se incrementa a cuatro veces su nivel original"
                    ),
                    correctOptionIndex = 3,
                    conceptsTested = "Ley del inverso de la distancia al cuadrado",
                    explanation = "La gravedad se debilita o refuerza según la ley de la inversa del cuadrado (1/r²). Si r se divide por 2, el factor de fuerza es 1/(1/2)² = 1/(1/4) = 4, cuadruplicándose.",
                    everydayExample = "Por esto los transbordadores espaciales en órbita terrestre baja experimentan casi un 90% de la gravedad terrestre, mientras que las sondas lejanas captan un influjo mínimo."
                ),
                "gravedad_4" to GeneratedChallengeExercise(
                    question = "¿Qué científico midió por primera vez de forma directa la constante G de la gravitación universal utilizando una ingeniosa balanza de torsión en un laboratorio cerrado?",
                    options = listOf("Sir Isaac Newton", "Galileo Galilei", "Henry Cavendish", "Stephen Hawking"),
                    correctOptionIndex = 2,
                    conceptsTested = "Medición experimental de la gravedad",
                    explanation = "En 1798, Henry Cavendish realizó el gran hito experimental de medir la fuerza finita de atracción entre esferas de plomo con dos finas fibras de torsión, permitiéndole calibrar y calcular la constante G, 'pesando' indirectamente la masa de la Tierra.",
                    everydayExample = "Gracias a Cavendish y el cálculo de la constante G universal, hoy el GPS del teléfono puede estimar exactamente la altitud geoidal sobre el planeta."
                ),
                "gravedad_5" to GeneratedChallengeExercise(
                    question = "Un satélite climatológico A gira cerca de la atmósfera de la Tierra y un satélite B gira en una órbita remota mucho más alejada. ¿Cuál viaja más rápido en su órbita circular?",
                    options = listOf(
                        "El satélite B lejano porque capta más energía cósmica",
                        "Ambos viajan exactamente a la misma velocidad orbital",
                        "El satélite A cercano porque requiere mayor velocidad orbital para no caer",
                        "La velocidad no depende de la distancia orbital"
                    ),
                    correctOptionIndex = 2,
                    conceptsTested = "Velocidad orbital planetaria",
                    explanation = "La velocidad de una órbita circular estable equilibrando la fuerza centrípeta y gravitatoria es v = sqrt(G * M / r). Al encontrarse la distancia de radio r en el denominador, mientras más pequeño sea r (órbitas más cercanas), mayor velocidad orbital se requiere para mantenerse a flote estable.",
                    everydayExample = "La Estación Espacial Internacional (ISS) está muy cerca (400 km de altura) y viaja a escandalosos 28,000 km/h completando una vuelta al mundo cada 90 minutos, mientras que la Luna, lejana, tarda 27 días."
                ),
                "gravedad_6" to GeneratedChallengeExercise(
                    question = "La Segunda Ley de Kepler postula que el radio vector del Sol barre áreas iguales en tiempos iguales. ¿Qué efecto real tiene en la velocidad de la Tierra al llegar al Perihelio (punto más cercano)?",
                    options = listOf(
                        "El planeta viaja a su velocidad mínima",
                        "El planeta viaja a su velocidad máxima",
                        "La velocidad terrestre se detiene momentáneamente",
                        "El planeta vibra a frecuencias supersónicas"
                    ),
                    correctOptionIndex = 1,
                    conceptsTested = "Segunda Ley de Kepler y variación de velocidad orbital",
                    explanation = "Para cumplir con barrer áreas idénticas sobre el triángulo de órbita estirada, cuando el planeta se aproxima al foco gravitatorio del Sol (Perihelio), el radio vector es más corto y la Tierra debe compensarlo aumentando su velocidad tangencial para recorrer un arco superficial mucho más amplio en menos tiempo.",
                    everydayExample = "Considérese como un patinador sobre hielo girando: al plegar fuertemente sus brazos (menor distancia a su eje), su velocidad angular e inercia rotacional se acelera brutalmente."
                ),
                "gravedad_7" to GeneratedChallengeExercise(
                    question = "Un planeta recién descubierto tiene exactamente el doble de la masa de la Tierra y el doble del radio de la Tierra. ¿Cuál es el valor aproximado de la gravedad en su superficie?",
                    options = listOf(
                        "9.8 m/s² (igual que la Tierra)",
                        "19.6 m/s² (el doble de la Tierra)",
                        "4.9 m/s² (la mitad de la Tierra)",
                        "39.2 m/s² (cuatro veces la Tierra)"
                    ),
                    correctOptionIndex = 2,
                    conceptsTested = "Cálculo de gravedad superficial",
                    explanation = "La fórmula de gravedad en superficie es g = G * M / R². Con una masa doble (2M) y radio doble (2R), la nueva g' es: g' = G * (2M) / (2R)² = (2 / 4) * (G * M / R²) = 0.5 * g. Por tanto, es la mitad de la terrestre: 4.9 m/s².",
                    everydayExample = "Si visitaras este planeta ficticio y te pusieras de pie pesando 80 kg, una báscula médica marcaría el equivalente de fuerza muscular de solo 40 kg, sintiendo saltos flotantes espectaculares."
                ),
                "gravedad_8" to GeneratedChallengeExercise(
                    question = "La tercera ley de Kepler relaciona el periodo orbital (T) de un planeta con su distancia media al Sol (a). ¿Cuál es la proporción matemática precisa determinada por Kepler?",
                    options = listOf(
                        "T es proporcional a un tercio de a",
                        "T al cuadrado es proporcional a la distancia a al cubo (T² ∝ a³)",
                        "T al cubo es proporcional a la distancia a al cuadrado (T³ ∝ a²)",
                        "No hay relación proporcional regular"
                    ),
                    correctOptionIndex = 1,
                    conceptsTested = "Tercera Ley de Kepler sobre periodos planetarios",
                    explanation = "La relación armónica postula que el cuadrado del periodo transcurrido orbital de revolución es rigurosamente proporcional al cubo del semieje mayor que modela la órbita del planeta. Matemáticamente esto se denota como T² / a³ = Constante.",
                    everydayExample = "Esta es la ley que permite conocer con exactitud el tiempo de viaje que necesitará alcanzar una sonda artificial enviada desde la Tierra a Plutón o Saturno."
                )
            )
            "desafio_5_electricidad" -> listOf(
                "electricidad_1" to GeneratedChallengeExercise(
                    question = "Un circuito eléctrico simple alimenta un foco con un voltaje de 12 Volts. Si la corriente medida que atraviesa el foco es de 2 Amperes, ¿cuál es su resistencia ohmica?",
                    options = listOf("24 Ohms", "6 Ohms", "14 Ohms", "0.16 Ohms"),
                    correctOptionIndex = 1,
                    conceptsTested = "Ley de Ohm elemental (R = V / I)",
                    explanation = "La Ley de Ohm dicta que V = I * R. Despejando la resistencia eléctrica obtenemos: R = V / I. Sustituyendo los datos correspondientes: R = 12 V / 2 A = 6 Ω (Ohms).",
                    everydayExample = "Es la ley básica que aplican todos los cargadores de teléfonos móviles para regular el flujo de carga que fluye hacia tu batería de litio."
                ),
                "electricidad_2" to GeneratedChallengeExercise(
                    question = "¿Qué representa físicamente la 'corriente eléctrica' medida en Amperes que circula por los cables conductores de tu casa?",
                    options = listOf(
                        "La presión o empuje con la que chocan protones masivos",
                        "El flujo ordenado de cargas eléctricas (electrones) por unidad de tiempo",
                        "La energía magnética atrapada en los filamentos plásticos de protección",
                        "La resistencia friccional que obstaculiza la luz visible"
                    ),
                    correctOptionIndex = 1,
                    conceptsTested = "Definición física de corriente eléctrica",
                    explanation = "La corriente eléctrica es la tasa neta del paso de electrones libres por la sección transversal de un conductor. Una corriente de 1 Ampere equivale a la tasa de 1 Coulomb (6.24 * 10^18 electrones) por segundo.",
                    everydayExample = "Similar a una tubería de agua, la corriente representa los litros por segundo de agua fluyendo, mientras que la presión representa el voltaje."
                ),
                "electricidad_3" to GeneratedChallengeExercise(
                    question = "En un circuito doméstico, ¿por qué causa específica suele ocurrir un peligroso 'cortocircuito' que dispara los interruptores magnéticos automáticos?",
                    options = listOf(
                        "Porque la resistencia eléctrica del camino desciende drásticamente a casi cero",
                        "Porque el voltaje de la fuente disminuye hasta ser negativo",
                        "Porque los electrones cambian de carga eléctrica a protones pesados",
                        "Porque la corriente deja de fluir de forma indeterminada"
                    ),
                    correctOptionIndex = 0,
                    conceptsTested = "Surgimiento y física del cortocircuito",
                    explanation = "Al juntarse accidentalmente un cable positivo y neutro sin carga intermedia, la resistencia eléctrica R tiende a cero. Según I = V / R, al dividir por un número casi nulo, la corriente I se dispara exponencialmente provocando calor extremo y fusión de cables.",
                    everydayExample = "Los disyuntores de protección de tu casa detectan este calor o campo magnético masivo inmediato y cortan el circuito antes de suscitar un incendio."
                ),
                "electricidad_4" to GeneratedChallengeExercise(
                    question = "Conectas dos focos con resistencias de 4 Ohms y 6 Ohms en serie en un circuito alimentado por una fuente de 20 Volts. ¿Cuál es el valor de la corriente neta resultante?",
                    options = listOf("10 Amperes", "2 Amperes", "5 Amperes", "200 Amperes"),
                    correctOptionIndex = 1,
                    conceptsTested = "Resistencias en serie y corriente neta",
                    explanation = "En una conexión en serie, la resistencia equivalente es la suma algebraica de los componentes: Req = 4 + 6 = 10 Ω. De acuerdo con la Ley de Ohm, la corriente total es I = V / Req = 20 V / 10 Ω = 2 Amperes.",
                    everydayExample = "En las series navideñas antiguas, si se desconecta o funde un foco, se abría todo el circuito y se apagaban el resto de las luces debido a esta conexión."
                ),
                "electricidad_5" to GeneratedChallengeExercise(
                    question = "La disipación de energía en una resistencia eléctrica se manifiesta como calor. Según la Ley de Joule (P = I² * R), si duplicas la corriente eléctrica por un conductor, ¿cómo cambia el calor liberado?",
                    options = listOf("Se duplica únicamente", "Se reduce a la mitad", "Se cuadruplica exactamente", "Se mantiene en el mismo nivel"),
                    correctOptionIndex = 2,
                    conceptsTested = "Potencia disipada y Ley de Joule",
                    explanation = "La potencia térmica de Joule disipada es directamente proporcional al cuadrado de la corriente (I²). Al duplicar la corriente (factor 2), P aumenta por el factor (2)² = 4. Por consiguiente, el calor se cuadruplica.",
                    everydayExample = "Por este motivo, las secadoras de cabello o tostadoras eléctricas calientan filamentos de metal consumiendo una gran cantidad de corriente del contacto doméstico."
                ),
                "electricidad_6" to GeneratedChallengeExercise(
                    question = "Dos lámparas idénticas de 12 Ohms cada una se conectan en paralelo a una batería escolar de 12 Volts. ¿Cuál es el valor de la corriente total que emite la batería?",
                    options = listOf("1 Ampere", "2 Amperes", "0.5 Amperes", "4 Amperes"),
                    correctOptionIndex = 1,
                    conceptsTested = "Resistencias en paralelo y ley de Ohm",
                    explanation = "La resistencia equivalente de dos cargas en paralelo e idénticas es la mitad de una de ellas: Req = R / 2 = 12 / 2 = 6 Ω. Usando la ley de Ohm para calcular la corriente total de fuente obtenemos: I = V / Req = 12 V / 6 Ω = 2 Amperes.",
                    everydayExample = "Los aparatos del hogar se cablean en paralelo para que un televisor de 120 V pueda apagarse sin afectar el ventilador que opera en el enchufe de al lado."
                ),
                "electricidad_7" to GeneratedChallengeExercise(
                    question = "¿Por qué los metales como el cobre o la plata son excelentes materiales conductores de corriente en experimentos de laboratorio?",
                    options = listOf(
                        "Porque tienen un gran número de protones libres en su núcleo pesado",
                        "Porque poseen electrones débilmente ligados en su última capa que fluyen libremente",
                        "Porque sus átomos están formados por neutrones de alta velocidad",
                        "Porque bloquean eficazmente el rozamiento térmico"
                    ),
                    correctOptionIndex = 1,
                    conceptsTested = "Conductividad física de los materiales",
                    explanation = "La estructura cristalina de los metales se mantiene unida compartiendo electrones externos en una especie de 'mar de electrones' deslocalizados en su banda de conducción. Al aplicar un diferencia de potencial, este mar de cargas fluye velozmente de un polo a otro.",
                    everydayExample = "Por su costo moderado y ductilidad de estiramiento extraordinario, casi todo el alambrado de tu casa está hecho de cobre puro."
                ),
                "electricidad_8" to GeneratedChallengeExercise(
                    question = "¿Qué representa físicamente el 'Voltaje' o diferencia de potencial suministrado por una pila ordinaria de carbón-zinc de 1.5V?",
                    options = listOf(
                        "La cantidad total de corriente de masa de electrones por filamento",
                        "La fuerza de rozamiento del aislador magnético",
                        "La energía potencial eléctrica entregada por unidad de carga (Joule / Coulomb)",
                        "La velocidad de rotación galvánica de los espines"
                    ),
                    correctOptionIndex = 2,
                    conceptsTested = "Concepto físico de voltaje y potencial",
                    explanation = "La diferencia de potencial (voltaje) mide la variación de energía potencial que experimenta una carga al pasar de un punto a otro. El parámetro físico se denota de la forma: 1 Volt = 1 Joule / 1 Coulomb. Representa el empuje energético neto que impulsa cada unidad de carga.",
                    everydayExample = "Una pila alcalina ordinaria empuja los electrones con una energía baja de 1.5 Volts, mientras que una toma doméstica de corriente alterna tiene 120 o 220 Volts de presión para electrodomésticos."
                )
            )
            else -> emptyList()
        }
    }

    fun getPreGeneratedQuiz(topic: String): GeneratedQuiz? {
        val normalized = topic.lowercase().trim()
        val pool = when {
            normalized.contains("cinematica") || normalized.contains("cinemática") || normalized.contains("movimiento") || normalized.contains("velocidad") || normalized.contains("aceleracion") || normalized.contains("aceleración") -> listOf(
                GeneratedQuiz(
                    question = "Si un objeto se mueve con velocidad constante de 10 m/s durante 8 segundos, ¿cuál es su aceleración?",
                    options = listOf("1.25 m/s²", "Cero", "80 m/s²", "9.8 m/s²"),
                    correctOptionIndex = 1,
                    explanation = "Si el objeto viaja a velocidad constante, no hay cambio en su velocidad. Dado que la aceleración mide el cambio de velocidad por unidad de tiempo: a = Δv / Δt = 0.",
                    everydayExample = "Cuando pones el auto en velocidad de crucero en la autopista, tu velocidad no cambia y el velocímetro permanece inmóvil."
                ),
                GeneratedQuiz(
                    question = "Un paquete se suelta desde un helicóptero suspendido en el aire. Si no consideramos la resistencia del aire, ¿cuál es su velocidad tras 3 segundos de caída libre? (Usa g = 10 m/s²)",
                    options = listOf("10 m/s", "30 m/s", "45 m/s", "9.8 m/s"),
                    correctOptionIndex = 1,
                    explanation = "En caída libre la velocidad final es v = g * t. Multiplicando la gravedad (10 m/s²) por el tiempo (3 s), la velocidad aumenta de forma lineal a 30 m/s.",
                    everydayExample = "Es la aceleración continua que sientes al caer en una emocionante montaña rusa de caída vertical."
                )
            )
            normalized.contains("dinamica") || normalized.contains("dinámica") || normalized.contains("fuerza") || normalized.contains("newton") || normalized.contains("inercia") || normalized.contains("friccion") || normalized.contains("fricción") || normalized.contains("peso") || normalized.contains("masa") -> listOf(
                GeneratedQuiz(
                    question = "¿Qué objeto tiene mayor inercia de acuerdo con las leyes de la física?",
                    options = listOf("Un balón de fútbol inflado", "Un mosquito en pleno vuelo", "Una roca pesada de 50 kg inmóvil", "Una pluma flotando en el viento"),
                    correctOptionIndex = 2,
                    explanation = "La inercia es la resistencia de un objeto a cambiar su estado de reposo o movimiento, y depende directamente de la masa del cuerpo (a mayor masa, mayor inercia). La roca de 50 kg tiene la mayor masa.",
                    everydayExample = "Es mucho más fácil detener un balón de fútbol que viene hacia ti que detener un coche en movimiento, porque el coche tiene inmensamente más masa e inercia."
                ),
                GeneratedQuiz(
                    question = "Una fuerza horizontal de 20 N empuja una caja de 5 kg sobre un piso liso sin fricción. ¿Cuál es la aceleración resultante de la caja?",
                    options = listOf("100 m/s²", "4 m/s²", "25 m/s²", "0.25 m/s²"),
                    correctOptionIndex = 1,
                    explanation = "Usando la Segunda Ley de Newton, F = m * a. Al despejar la aceleración: a = F / m = 20 N / 5 kg = 4 m/s².",
                    everydayExample = "Si empujas el carrito de supermercado con el doble de fuerza, este acelerará al doble de rápido."
                )
            )
            normalized.contains("energia") || normalized.contains("energía") || normalized.contains("trabajo") || normalized.contains("potencia") || normalized.contains("cinetica") || normalized.contains("cinética") || normalized.contains("potencial") || normalized.contains("conservacion") || normalized.contains("conservación") -> listOf(
                GeneratedQuiz(
                    question = "Si duplicas la velocidad de un auto de carreras, ¿cómo cambia su energía cinética?",
                    options = listOf("Se mantiene igual", "Se duplica", "Se cuadruplica", "Aumenta ocho veces"),
                    correctOptionIndex = 2,
                    explanation = "La energía cinética de traslación se rige por Ec = 0.5 * m * v². Dado que la velocidad 'v' está elevada al cuadrado, duplicar la velocidad aumenta la energía por el factor (2)² = 4.",
                    everydayExample = "Por esto frenar un vehículo que viaja a 120 km/h requiere cuatro veces la distancia de frenado de uno que viaja a 60 km/h."
                ),
                GeneratedQuiz(
                    question = "Un bloque de metal de 2 kg se eleva verticalmente a una altura de 5 metros. ¿Qué energía potencial gravitatoria ha ganado? (Usa g = 10 m/s²)",
                    options = listOf("10 Joules", "100 Joules", "50 Joules", "20 Joules"),
                    correctOptionIndex = 1,
                    explanation = "La energía potencial gravitatoria se calcula con Ep = m * g * h. Multiplicando: 2 kg * 10 m/s² * 5 m = 100 Joules.",
                    everydayExample = "Es la energía acumulada por el agua que se almacena en el punto más alto del tobogán de un parque acuático antes de que te deslices."
                )
            )
            normalized.contains("gravedad") || normalized.contains("gravitacion") || normalized.contains("gravitación") || normalized.contains("kepler") || normalized.contains("orbita") || normalized.contains("órbita") || normalized.contains("planeta") || normalized.contains("universo") -> listOf(
                GeneratedQuiz(
                    question = "Si la masa de la Tierra de pronto se redujera a la mitad sin cambiar su radio, tu peso en la superficie...",
                    options = listOf("Se reduciría a la mitad", "Se duplicaría", "Permanecería idéntico", "Se volvería cero"),
                    correctOptionIndex = 0,
                    explanation = "La fuerza de gravedad superficial es proporcional a la masa del planeta (g = G * M / R²). Al reducir la masa a la mitad, la gravedad y tu peso disminuyen a la mitad.",
                    everydayExample = "En la Luna tu masa es igual, pero tu peso es menor porque la Luna es menos masiva que la Tierra."
                ),
                GeneratedQuiz(
                    question = "¿Por qué los satélites artificiales no caen de inmediato a la Tierra si la gravedad los jala constantemente?",
                    options = listOf(
                        "Porque están fuera del alcance de la gravedad terrestre",
                        "Porque viajan a gran velocidad lateral (tangencial), lo que curva su caída permanentemente alrededor de la Tierra",
                        "Porque contienen propulsores nucleares que los empujan hacia arriba",
                        "Porque flotan en la banda de helio del espacio exterior"
                    ),
                    correctOptionIndex = 1,
                    explanation = "Los satélites están en caída libre constante, pero debido a su tremenda velocidad tangencial lateral, la superficie de la Tierra se curva a la misma tasa que ellos caen, manteniéndolos en órbita circular estable.",
                    everydayExample = "Si lanzas una pelota de béisbol con suficiente fuerza lateral, caerá lejos; si la lanzas increíblemente rápido, nunca tocará el suelo porque la Tierra se curvaría debajo de ella."
                )
            )
            normalized.contains("electricidad") || normalized.contains("circuito") || normalized.contains("resistencia") || normalized.contains("voltaje") || normalized.contains("corriente") || normalized.contains("ampere") || normalized.contains("ohm") || normalized.contains("ley de ohm") -> listOf(
                GeneratedQuiz(
                    question = "Si en un circuito de voltaje constante duplicas la resistencia eléctrica, la corriente...",
                    options = listOf("Se duplica", "Se reduce a la mitad", "Se cuadruplica", "Permanece igual"),
                    correctOptionIndex = 1,
                    explanation = "Por la Ley de Ohm, I = V / R. La corriente es inversamente proporcional a la resistencia. Al duplicar la resistencia, la corriente se divide por dos.",
                    everydayExample = "Es como poner un regulador más estrecho a una manguera de agua: al oponer más resistencia, pasa menos flujo de agua por segundo."
                ),
                GeneratedQuiz(
                    question = "¿Qué componente de un circuito eléctrico está diseñado específicamente para consumir energía y oponerse al paso ordenado de la corriente?",
                    options = listOf("El cable de cobre", "La batería o pila recargable", "La resistencia eléctrica (o foco)", "El interruptor de encendido"),
                    correctOptionIndex = 2,
                    explanation = "La resistencia eléctrica limita el paso de corriente y transforma la energía eléctrica en calor o luz, oponiéndose al paso libre de electrones.",
                    everydayExample = "El filamento de una bombilla antigua o la parrilla de un horno tostador son resistencias que se calientan debido a esta oposición."
                )
            )
            else -> emptyList()
        }
        return if (pool.isNotEmpty()) pool.random() else null
    }

    fun getPreGeneratedExercise(topic: String): GeneratedPhysicsExercise? {
        val normalized = topic.lowercase().trim()
        val pool = when {
            normalized.contains("cinematica") || normalized.contains("cinemática") || normalized.contains("movimiento") || normalized.contains("velocidad") || normalized.contains("aceleracion") || normalized.contains("aceleración") -> listOf(
                GeneratedPhysicsExercise(
                    situation = "Un autobús escolar viaja a una rapidez estable de 15 m/s por una calle recta. De pronto, el conductor divisa un semáforo rojo a 45 metros de distancia y frena de inmediato aplicando una desaceleración constante de 2.5 m/s². Explora matemáticamente y responde: ¿logrará detenerse a tiempo antes de cruzar la línea del semáforo?",
                    correctAnswerExplanation = "Sí logrará detenerse a tiempo. Usamos la fórmula de cinemática v_final² = v_inicial² + 2 * a * d. Como se detiene, v_final = 0. Despejando d: d = -v_inicial² / (2 * a). Aquí la desaceleración es a = -2.5 m/s². Sustituyendo: d = -(15)² / (2 * -2.5) = -225 / -5 = 45 metros exactos. Se detiene justo sobre la línea, evitando cruzarla de forma segura.",
                    hint = "Usa la ecuación que relaciona velocidades, aceleración y distancia: v_f² = v_i² + 2 * a * d, recordando que para frenar la aceleración debe ser negativa (-2.5 m/s²)."
                ),
                GeneratedPhysicsExercise(
                    situation = "Lanzas una cantimplora hacia arriba desde un balcón alto con una velocidad inicial de 20 m/s. Considerando g = 10 m/s², ¿cuántos segundos tardará la cantimplora en subir hasta llegar a detenerse momentáneamente en su punto más alto?",
                    correctAnswerExplanation = "Tardará exactamente 2 segundos en subir. La velocidad en tiro vertical es v_final = v_inicial - g * t. En el punto de máxima altura la velocidad v_final se hace cero (0). Al despejar el tiempo: t = v_inicial / g = 20 m/s / 10 m/s² = 2 segundos.",
                    hint = "La gravedad frena la cantimplora a una tasa de 10 m/s² cada segundo. Piensa cuántos segundos se requieren para anular 20 m/s de velocidad inicial."
                )
            )
            normalized.contains("dinamica") || normalized.contains("dinámica") || normalized.contains("fuerza") || normalized.contains("newton") || normalized.contains("inercia") || normalized.contains("friccion") || normalized.contains("fricción") || normalized.contains("peso") || normalized.contains("masa") -> listOf(
                GeneratedPhysicsExercise(
                    situation = "Quieres mover un viejo refrigerador inoperativo de 80 kg cargado horizontalmente por la cocina de tu casa. El coeficiente de fricción estática del piso es de 0.5. Si usas g = 10 m/s², ¿qué fuerza mínima en Newtons debes ejercer para lograr que empiece a moverse?",
                    correctAnswerExplanation = "Debes ejercer una fuerza horizontal mayor a 400 Newtons. Primero calculamos el peso del refrigerador, el cual en la cocina plana es la fuerza Normal (N): N = m * g = 80 kg * 10 m/s² = 800 N. La fuerza máxima de fricción estática que se opone es f_e = μ * N = 0.5 * 800 N = 400 Newtons. Cualquier empuje mayor a 400 N vencerá la fricción.",
                    hint = "Calcula el peso normal (m * g) y luego multiplícalo por el coeficiente de fricción estática de 0.5 para saber el límite de rozamiento estático antes del movimiento."
                )
            )
            normalized.contains("energia") || normalized.contains("energía") || normalized.contains("trabajo") || normalized.contains("potencia") || normalized.contains("cinetica") || normalized.contains("cinética") || normalized.contains("potencial") || normalized.contains("conservacion") || normalized.contains("conservación") -> listOf(
                GeneratedPhysicsExercise(
                    situation = "Un ciclista de 70 kg desciende desde el reposo desde una rampa empinada de 20 metros de altura en un parque sin rozamiento del aire. Si toda la energía cinética final proviene de la conservación mecánica, ¿cuál será su rapidez en m/s justo al llegar a la base de la rampa? (Usa g = 10 m/s²)",
                    correctAnswerExplanation = "Su rapidez al llegar a la base será de 20 m/s. Por conservación de energía: Energía Potencial en la cima = Energía Cinética en la base. m * g * h = 0.5 * m * v². Podemos simplificar la masa 'm' a ambos lados, quedando v = sqrt(2 * g * h). Sustituyendo: v = sqrt(2 * 10 * 20) = sqrt(400) = 20 m/s.",
                    hint = "Dado que la masa se cancela en la conservación ideal de energía, la velocidad se calcula directamente como v = √(2 * g * h)."
                )
            )
            normalized.contains("gravedad") || normalized.contains("gravitacion") || normalized.contains("gravitación") || normalized.contains("kepler") || normalized.contains("orbita") || normalized.contains("órbita") || normalized.contains("planeta") || normalized.contains("universo") -> listOf(
                GeneratedPhysicsExercise(
                    situation = "Una astronauta de masa inercial de 60 kg viaja a un asteroide esférico exótico que posee la misma masa que la Tierra pero con la mitad del radio terrestre. Calcula analíticamente la gravedad en la superficie de este asteroide en comparación con la de la Tierra (g = 9.8 m/s²).",
                    correctAnswerExplanation = "La gravedad en el asteroide será exactamente de 39.2 m/s² (cuatro veces mayor que la de la Tierra). Según g = G * M / R², si el radio se divide entre 2 (R/2), al elevarse al cuadrado en el denominador se convierte en un factor de 4 en el numerador (1/(1/2)² = 4). Por lo tanto la gravedad superficial se cuatriplica, resultando en 4 * 9.8 m/s² = 39.2 m/s².",
                    hint = "La gravedad superficial tiene una relación de proporción inversa al cuadrado del radio del planeta. Si el radio es la mitad (0.5), el cuadrado es 0.25, y dividir entre 0.25 equivale a multiplicar por 4."
                )
            )
            normalized.contains("electricidad") || normalized.contains("circuito") || normalized.contains("resistencia") || normalized.contains("voltaje") || normalized.contains("corriente") || normalized.contains("ampere") || normalized.contains("ohm") || normalized.contains("ley de ohm") -> listOf(
                GeneratedPhysicsExercise(
                    situation = "Un secador de cabello de 1200 Watts se conecta a un tomacorriente doméstico común de 120 Volts de corriente alterna estable. ¿Cuántos amperios de corriente consumirá este aparato mientras esté operando a máxima potencia?",
                    correctAnswerExplanation = "Consumirá exactamente 10 Amperes de corriente. La relación básica para la potencia eléctrica en circuitos puramente resistivos es Potencia (P) = Voltaje (V) * Corriente (I). Al despejar la corriente: I = P / V. Sustituyendo los valores: I = 1200 W / 120 V = 10 Amperes.",
                    hint = "Utiliza la fórmula que relaciona la potencia con el voltaje y la corriente: P = V * I. Despeja la corriente dividiendo la potencia entre el voltaje."
                )
            )
            else -> emptyList()
        }
        return if (pool.isNotEmpty()) pool.random() else null
    }
}
