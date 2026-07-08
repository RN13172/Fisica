package com.example.ui.screens

fun String.t(language: String?): String {
    val lang = (language ?: "Español").lowercase()
    if (lang == "español" || lang == "espanol") return this
    
    val map = translations[this] ?: return this
    return map[lang] ?: this
}

private val translations = mapOf(
    // Bottom Bar & Drawer Screens
    "Asistente" to mapOf(
        "english" to "Assistant",
        "português" to "Assistente",
        "français" to "Assistant",
        "deutsch" to "Assistent"
    ),
    "Laboratorio" to mapOf(
        "english" to "Lab",
        "português" to "Laboratório",
        "français" to "Laboratoire",
        "deutsch" to "Labor"
    ),
    "Fórmulas" to mapOf(
        "english" to "Formulas",
        "português" to "Fórmulas",
        "français" to "Formules",
        "deutsch" to "Formeln"
    ),
    "Desafíos" to mapOf(
        "english" to "Challenges",
        "português" to "Desafios",
        "français" to "Défis",
        "deutsch" to "Herausforderungen"
    ),
    "Ajustes" to mapOf(
        "english" to "Settings",
        "português" to "Ajustes",
        "français" to "Paramètres",
        "deutsch" to "Einstellungen"
    ),

    // MainActivity / General Header Titles
    "Aprende Física con Fisiquín" to mapOf(
        "english" to "Learn Physics with Fisiquín",
        "português" to "Aprenda Física com Fisiquín",
        "français" to "Apprenez la physique avec Fisiquín",
        "deutsch" to "Physik lernen mit Fisiquín"
    ),
    "Iniciar sesión con Google" to mapOf(
        "english" to "Sign in with Google",
        "português" to "Iniciar sessão com o Google",
        "français" to "Se connecter avec Google",
        "deutsch" to "Mit Google anmelden"
    ),

    // Settings Screen Strings
    "Ajustes de Aprendizaje" to mapOf(
        "english" to "Learning Settings",
        "português" to "Configurações de Aprendizagem",
        "français" to "Paramètres d'apprentissage",
        "deutsch" to "Lerneinstellungen"
    ),
    "Nivel de Estudio" to mapOf(
        "english" to "Study Level",
        "português" to "Nível de Estudo",
        "français" to "Niveau d'étude",
        "deutsch" to "Studienstufe"
    ),
    "Personaliza tu asistente, tu nivel educativo y racha de física." to mapOf(
        "english" to "Customize your assistant, your educational level, and physics streak.",
        "português" to "Personalize seu assistente, seu nível de educação e sequência física.",
        "français" to "Personnalisez votre assistant, votre niveau d'études et votre série d'exercices physiques.",
        "deutsch" to "Passen Sie Ihren Assistenten, Ihren Bildungsgrad und Ihre Physiksträhne an."
    ),
    "Afecta la complejidad de los problemas, explicaciones matemáticas y el rigor de los conceptos." to mapOf(
        "english" to "Affects the complexity of problems, mathematical explanations, and the rigor of concepts.",
        "português" to "Afeta a complexidade dos problemas, explicações matemáticas e o rigor dos conceitos.",
        "français" to "Affecte la complexité des problèmes, les explications mathématiques et la rigueur des concepts.",
        "deutsch" to "Beeinflusst die Komplexität der Aufgaben, die mathematischen Erklärungen und die Strenge der Konzepte."
    ),
    "Ajusta la complejidad matemática y teórica de las explicaciones y cuestionarios del tutor inteligente." to mapOf(
        "english" to "Adjust the mathematical and theoretical complexity of the explanations and quizzes from the smart tutor.",
        "português" to "Ajuste a complexidade matemática e teórica das explicações e questionários do tutor inteligente.",
        "français" to "Ajustez la complexité mathématique et théorique des explications et des quiz du tuteur intelligent.",
        "deutsch" to "Passen Sie die mathematische und theoretische Komplexität des intelligenten Tutors an."
    ),
    "Ritmo de Clase" to mapOf(
        "english" to "Class Pace",
        "português" to "Ritmo da Aula",
        "français" to "Rythme de classe",
        "deutsch" to "Unterrichtstempo"
    ),
    "Ritmo de Explicación" to mapOf(
        "english" to "Explanation Pace",
        "português" to "Ritmo de Explicação",
        "français" to "Rythme d'explication",
        "deutsch" to "Erklärungstempo"
    ),
    "Elige la velocidad del diálogo y el detalle con el que Fisiquín desglosará los temas:" to mapOf(
        "english" to "Choose the dialogue speed and detail with which Fisiquín will explain the topics:",
        "português" to "Escolha a velocidade do diálogo e o detalhe com que o Fisiquín desdobrará os temas:",
        "français" to "Choisissez la vitesse de dialogue et le niveau de détail avec lesquels Fisiquín expliquera les sujets :",
        "deutsch" to "Wählen Sie das Dialogtempo und den Detailgrad, mit dem Fisiquín die Themen erklären wird:"
    ),
    "Establece la velocidad con la que Fisiquín abordará la solución paso a paso de los ejercicios de física." to mapOf(
        "english" to "Set the speed at which Fisiquín will address the step-by-step solution of physics exercises.",
        "português" to "Defina a velocidade com que o Fisiquín abordará a solução passo a passo dos exercícios de física.",
        "français" to "Définissez la vitesse à laquelle Fisiquín abordera la solution étape par étape des exercices de physique.",
        "deutsch" to "Legen Sie das Tempo fest, mit dem Fisiquín die Schritt-für-Schritt-Lösung von Physikübungen erklärt."
    ),
    "Apuntes de Estudio del Aula" to mapOf(
        "english" to "Classroom Study Notes",
        "português" to "Notas de Estudo da Sala de Aula",
        "français" to "Notes d'étude de la classe",
        "deutsch" to "Klassenlernnotizen"
    ),
    "Personaliza las lecciones adjuntando tus propios apuntes o carga archivos de texto adicionales de física." to mapOf(
        "english" to "Customize lessons by attaching your own notes or load additional physics text files.",
        "português" to "Personalize as lições anexando suas próprias notas ou carregue arquivos de texto adicionais de física.",
        "français" to "Personnalisez les leçons en joignant vos propres notes ou chargez d'autres fichiers texte de physique.",
        "deutsch" to "Personalisieren Sie den Unterricht, indem Sie Ihre eigenen Notizen anhängen oder zusätzliche Physikdateien laden."
    ),
    "Idioma del Asistente" to mapOf(
        "english" to "Assistant Language",
        "português" to "Idioma do Assistente",
        "français" to "Langue de l'assistant",
        "deutsch" to "Assistentsprache"
    ),
    "Selecciona el idioma en el que deseas resolver tus dudas, responder cuestionarios y recibir explicaciones de Fisiquín:" to mapOf(
        "english" to "Select the language in which you want to solve your questions, answer quizzes, and receive explanations from Fisiquín:",
        "português" to "Selecione o idioma no qual deseja esclarecer suas dúvidas, responder a questionários e receber explicações do Fisiquín:",
        "français" to "Sélectionnez la langue dans laquelle vous souhaitez résoudre vos doutes, répondre aux quiz et recevoir des explications de Fisiquín :",
        "deutsch" to "Wählen Sie die Sprache, in der Sie Ihre Fragen klären, Quizzes beantworten und Erklärungen von Fisiquín erhalten möchten:"
    ),
    "Clave API de Gemini Personalizada" to mapOf(
        "english" to "Custom Gemini API Key",
        "português" to "Chave API do Gemini Personalizada",
        "français" to "Clé API Gemini personnalisée",
        "deutsch" to "Benutzerdefinierter Gemini-API-Schlüssel"
    ),
    "Si cuentas con tu propio API Key de Google AI Studio, ingrésalo aquí para evitar los límites de uso global de la aplicación. Tu clave jamás se almacena fuera del almacenamiento seguro de tu dispositivo." to mapOf(
        "english" to "If you have your own Google AI Studio API Key, enter it here to avoid global application limits. Your key is never stored outside your device secure storage.",
        "português" to "Se você tiver sua própria chave de API do Google AI Studio, insira-a aqui para evitar limites de uso globais. Sua chave nunca é armazenada fora do seu dispositivo.",
        "français" to "Si vous disposez de votre propre clé API Google AI Studio, saisissez-la ici pour éviter les limites d'utilisation globales. Votre clé n'est jamais stockée en dehors du stockage sécurisé de votre appareil.",
        "deutsch" to "Wenn Sie Ihren eigenen Google AI Studio-API-Schlüssel haben, geben Sie ihn hier ein, um globale App-Grenzwerte zu vermeiden. Ihr Schlüssel wird niemals außerhalb des sicheren Speichers Ihres Geräts gespeichert."
    ),
    "Escribe tu api_key aquí..." to mapOf(
        "english" to "Enter your api_key here...",
        "português" to "Digite sua api_key aqui...",
        "français" to "Saisissez votre api_key ici...",
        "deutsch" to "Geben Sie Ihren API-Schlüssel hier ein..."
    ),
    "Guardar Ajustes" to mapOf(
        "english" to "Save Settings",
        "português" to "Salvar Configurações",
        "français" to "Enregistrer les paramètres",
        "deutsch" to "Einstellungen speichern"
    ),
    "Guardar Configuración Personalizada" to mapOf(
        "english" to "Save Custom Configuration",
        "português" to "Salvar Configuração Personalizada",
        "français" to "Enregistrer la configuration personnalisée",
        "deutsch" to "Benutzerdefinierte Einstellungen speichern"
    ),
    "Perfil de Estudiante" to mapOf(
        "english" to "Student Profile",
        "português" to "Perfil do Estudante",
        "français" to "Profil de l'étudiant",
        "deutsch" to "Studentenprofil"
    ),
    "Compañeros de Aula" to mapOf(
        "english" to "Classmates",
        "português" to "Colegas de Classe",
        "français" to "Camarades de classe",
        "deutsch" to "Klassenkameraden"
    ),
    "Agregar Compañero" to mapOf(
        "english" to "Add Classmate",
        "português" to "Adicionar Colega",
        "français" to "Ajouter un camarade",
        "deutsch" to "Klassenkamerad hinzufügen"
    ),

    // Chat Screen Strings
    "Aula Virtual de Física" to mapOf(
        "english" to "Virtual Physics Classroom",
        "português" to "Sala de Aula Virtual de Física",
        "français" to "Classe de physique virtuelle",
        "deutsch" to "Virtuelles Physik-Klassenzimmer"
    ),
    "Tutor Inteligente" to mapOf(
        "english" to "Smart Tutor",
        "português" to "Tutor Inteligente",
        "français" to "Tuteur intelligent",
        "deutsch" to "Intelligenter Tutor"
    ),
    "Escribe una pregunta de física o sube un problema..." to mapOf(
        "english" to "Write a physics question or upload a problem...",
        "português" to "Escreva uma pergunta de física ou envie um problema...",
        "français" to "Écrivez une question de physique ou chargez un problème...",
        "deutsch" to "Stellen Sie eine Physikfrage oder laden Sie eine Aufgabe hoch..."
    ),
    "Fisiquín te enseñará con diagramas y fórmulas personalizadas." to mapOf(
        "english" to "Fisiquín will teach you with customized diagrams and formulas.",
        "português" to "Fisiquín irá ensinar você com diagramas e fórmulas personalizadas.",
        "français" to "Fisiquín vous enseignera avec des diagrammes et des formules personnalisés.",
        "deutsch" to "Fisiquín wird Ihnen mit maßgeschneiderten Diagrammen und Formeln helfen."
    ),

    // Simulator Screen Strings
    "Laboratorio Virtual" to mapOf(
        "english" to "Virtual Lab",
        "português" to "Laboratório Virtual",
        "français" to "Laboratoire virtuel",
        "deutsch" to "Virtuelles Labor"
    ),
    "Experimenta simulación en tiempo real de fenómenos físicos con rigurosidad teórica matemática." to mapOf(
        "english" to "Experience real-time simulation of physical phenomena with strict theoretical-mathematical rigor.",
        "português" to "Experimente a simulação em tempo real de fenômenos físicos com rigor teórico-matemático.",
        "français" to "Découvrez la simulation en temps réel de phénomènes physiques avec une rigueur théorique et mathématique stricte.",
        "deutsch" to "Erleben Sie Echtzeit-Simulationen physikalischer Phänomene mit theoretisch-mathematischer Strenge."
    ),
    "Caída Libre" to mapOf(
        "english" to "Free Fall",
        "português" to "Queda Livre",
        "français" to "Chute libre",
        "deutsch" to "Freier Fall"
    ),
    "Fuerzas" to mapOf(
        "english" to "Forces",
        "português" to "Forças",
        "français" to "Forces",
        "deutsch" to "Kräfte"
    ),
    "Ondas" to mapOf(
        "english" to "Waves",
        "português" to "Ondas",
        "français" to "Ondes",
        "deutsch" to "Wellen"
    ),
    "Pausar" to mapOf(
        "english" to "Pause",
        "português" to "Pausar",
        "français" to "Pause",
        "deutsch" to "Pause"
    ),
    "¡Iniciar Simulación!" to mapOf(
        "english" to "Start Simulation!",
        "português" to "Iniciar Simulação!",
        "français" to "Lancer la simulation !",
        "deutsch" to "Simulation starten!"
    ),
    "Reiniciar" to mapOf(
        "english" to "Reset",
        "português" to "Reiniciar",
        "français" to "Réinitialiser",
        "deutsch" to "Zurücksetzen"
    ),
    "Gravedad" to mapOf(
        "english" to "Gravity",
        "português" to "Gravidade",
        "français" to "Gravité",
        "deutsch" to "Schwerkraft"
    ),
    "Altura Inicial" to mapOf(
        "english" to "Initial Height",
        "português" to "Altura Inicial",
        "français" to "Hauteur initiale",
        "deutsch" to "Anfangshöhe"
    ),
    "Dinámica de Bloques y Fricción" to mapOf(
        "english" to "Block Dynamics & Friction",
        "português" to "Dinâmica de Blocos e Atrito",
        "français" to "Dynamique du bloc et friction",
        "deutsch" to "Blockdynamik & Reibung"
    ),
    "Propagación de Ondas Senoidales" to mapOf(
        "english" to "Sinusoidal Wave Propagation",
        "português" to "Propagação de Ondas Senoidais",
        "français" to "Propagation des ondes sinusoïdales",
        "deutsch" to "Sinuskurven-Wellenpropagation"
    ),

    // Concepts / Formulas Screen Strings
    "Fórmulas & Constantes" to mapOf(
        "english" to "Formulas & Constants",
        "português" to "Fórmulas & Constantes",
        "français" to "Formules & Constantes",
        "deutsch" to "Formeln & Konstanten"
    ),
    "Busca fórmulas, leyes de física o constantes de la naturaleza..." to mapOf(
        "english" to "Search formulas, physics laws or nature constants...",
        "português" to "Pesquise fórmulas, leis da física ou constantes da natureza...",
        "français" to "Rechercher des formules, des lois physiques ou des constantes...",
        "deutsch" to "Suche nach Formeln, physikalischen Gesetzen oder Konstanten..."
    ),
    "Buscar fórmula..." to mapOf(
        "english" to "Search formula...",
        "português" to "Pesquisar fórmula...",
        "français" to "Rechercher une formule...",
        "deutsch" to "Formel suchen..."
    ),
    "Constantes Universales" to mapOf(
        "english" to "Universal Constants",
        "português" to "Constantes Universais",
        "français" to "Constantes universelles",
        "deutsch" to "Universelle Konstanten"
    ),

    // Quizzes Screen Strings
    "Desafíos de Física" to mapOf(
        "english" to "Physics Challenges",
        "português" to "Desafios de Física",
        "français" to "Défis de physique",
        "deutsch" to "Physik-Herausforderungen"
    ),
    "Demuestra tus conocimientos de física escolar resolviendo trivias y duelos con compañeros de aula." to mapOf(
        "english" to "Prove your high-school physics knowledge by solving quizzes and dueling classmates.",
        "português" to "Demonstre seus conhecimentos de física escolar resolvendo questionários e duelos com colegas de classe.",
        "français" to "Prouvez vos connaissances en physique en résolvant des quiz et en défiant vos camarades.",
        "deutsch" to "Beweise deine Physik-Kenntnisse, indem du Quizzes löst und dich mit Klassenkameraden duellierst."
    ),
    "Desafío Diario" to mapOf(
        "english" to "Daily Challenge",
        "português" to "Desafio Diário",
        "français" to "Défi quotidien",
        "deutsch" to "Tägliche Aufgabe"
    ),
    "Generar Cuestionario con IA" to mapOf(
        "english" to "Generate quiz with AI",
        "português" to "Gerar questionário com IA",
        "français" to "Générer un quiz avec l'IA",
        "deutsch" to "KI-Quiz generieren"
    ),
    "Trivia Rápida" to mapOf(
        "english" to "Quick Trivia",
        "português" to "Perguntas Rápidas",
        "français" to "Quiz rapide",
        "deutsch" to "Schnelles Quiz"
    ),
    "Duelos en Tiempo Real" to mapOf(
        "english" to "Real-time Duels",
        "português" to "Duelos em Tempo Real",
        "français" to "Duels en temps réel",
        "deutsch" to "Echtzeit-Duelle"
    )
)
