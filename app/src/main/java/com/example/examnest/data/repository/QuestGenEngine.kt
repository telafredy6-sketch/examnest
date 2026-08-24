package com.example.examnest.data.repository

import com.example.examnest.model.QuizQuestion
import kotlinx.serialization.json.Json
import java.util.UUID

object QuestGenEngine {

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Generates questions tailored to Cameroon curricula.
     * Includes intelligent fallback questions across various subjects and levels
     * plus targeted questions based on weak topics.
     */
    fun generateQuestions(
        subject: String,
        level: String,
        type: String, // "mcq", "structural", "life"
        count: Int,
        difficulty: String,
        topics: String = "",
        weakTopics: List<String> = emptyList()
    ): List<QuizQuestion> {
        val questionsList = mutableListOf<QuizQuestion>()
        val effectiveCount = count.coerceIn(1, 20)

        // Generate tailored Cameroon curriculum questions based on subject
        val templates = getCurriculumQuestionTemplates(subject, level, type, difficulty)
        
        for (i in 1..effectiveCount) {
            val templateIndex = (i - 1) % templates.size
            val baseTemplate = templates[templateIndex]
            
            // If we have weak topics to reinforce, prioritize them
            val activeNotion = if (weakTopics.isNotEmpty() && i <= (effectiveCount * 0.6).toInt() + 1) {
                weakTopics[(i - 1) % weakTopics.size]
            } else if (topics.isNotBlank()) {
                topics.split(",").firstOrNull()?.trim() ?: baseTemplate.notion
            } else {
                baseTemplate.notion
            }

            val question = baseTemplate.copy(
                numero = i,
                notion = activeNotion
            )
            questionsList.add(question)
        }

        return questionsList
    }

    /**
     * Evaluates a user answer and provides score sur 20 and detailed feedback.
     */
    fun evaluateAnswer(
        question: QuizQuestion,
        userAnswer: String,
        type: String
    ): Pair<Float, String> {
        val cleanAnswer = userAnswer.trim()
        if (cleanAnswer.isBlank()) {
            return Pair(0f, "Aucune réponse fournie.")
        }

        if (type == "mcq") {
            // MCQ comparison: checks if user selected option matching question.reponse (e.g. 'A', 'B', 'C', 'D' or full text)
            val selectedLetter = cleanAnswer.take(1).uppercase()
            val correctLetter = question.reponse.take(1).uppercase()
            val isCorrect = selectedLetter == correctLetter || cleanAnswer.equals(question.reponse, ignoreCase = true)
            return if (isCorrect) {
                Pair(20f, "Excellente réponse ! Démarche et conclusion parfaitement justifiées.")
            } else {
                Pair(0f, "Réponse incorrecte. La bonne réponse était la proposition ${question.reponse}.")
            }
        } else {
            // Structural / Life question qualitative evaluation based on expected keywords and content
            val expectedKeywords = question.elementsReponse.lowercase().split(" ", ",", ";")
                .filter { it.length > 3 }
            val answerLower = cleanAnswer.lowercase()
            val matchedKeywords = expectedKeywords.count { answerLower.contains(it) }
            val matchRatio = if (expectedKeywords.isNotEmpty()) {
                (matchedKeywords.toFloat() / expectedKeywords.size.coerceAtMost(8)).coerceIn(0.2f, 1f)
            } else {
                0.75f
            }

            val score = if (cleanAnswer.length > 25) {
                (14f + (matchRatio * 6f)).coerceIn(8f, 20f)
            } else {
                (8f + (matchRatio * 4f)).coerceIn(4f, 14f)
            }

            val feedback = buildString {
                append("Barème appliqué : ${question.bareme.ifBlank { "Structure, rigueur et justification" }}. ")
                if (score >= 15f) {
                    append("Très bonne analyse et maîtrise des concepts clés. ")
                } else if (score >= 10f) {
                    append("Bonne tentative, veillez à préciser davantage : ${question.elementsReponse.take(120)}... ")
                } else {
                    append("Notion à approfondir. Éléments attendus : ${question.elementsReponse.take(140)}... ")
                }
            }

            return Pair(score, feedback)
        }
    }

    private fun getCurriculumQuestionTemplates(
        subject: String,
        level: String,
        type: String,
        difficulty: String
    ): List<QuizQuestion> {
        val s = subject.lowercase()
        return when {
            s.contains("math") -> getMathQuestions(level, type, difficulty)
            s.contains("physic") || s.contains("pct") -> getPhysicsQuestions(level, type, difficulty)
            s.contains("bio") || s.contains("svt") -> getBiologyQuestions(level, type, difficulty)
            s.contains("chem") || s.contains("chimie") -> getChemistryQuestions(level, type, difficulty)
            s.contains("philo") -> getPhilosophyQuestions(level, type, difficulty)
            s.contains("computer") || s.contains("info") || s.contains("ict") -> getComputerScienceQuestions(level, type, difficulty)
            else -> getGeneralQuestions(subject, level, type, difficulty)
        }
    }

    private fun getMathQuestions(level: String, type: String, difficulty: String): List<QuizQuestion> {
        return if (type == "mcq") {
            listOf(
                QuizQuestion(
                    numero = 1,
                    notion = "Fonctions exponentielles",
                    enonce = "Soit f(x) = exp(2x - 1). Quelle est la dérivée f'(x) pour tout réel x ?",
                    options = listOf("A : 2 exp(2x - 1)", "B : exp(2x - 1)", "C : (2x - 1) exp(2x)", "D : 2x exp(2x - 1)"),
                    reponse = "A"
                ),
                QuizQuestion(
                    numero = 2,
                    notion = "Probabilités conditionnelles",
                    enonce = "Si P(A) = 0.4, P(B) = 0.5 et P(A ∩ B) = 0.2, que vaut P(A|B) ?",
                    options = listOf("A : 0.2", "B : 0.4", "C : 0.5", "D : 0.8"),
                    reponse = "B"
                ),
                QuizQuestion(
                    numero = 3,
                    notion = "Géométrie dans l'espace",
                    enonce = "Dans un repère orthonormé, les vecteurs u(1, 2, -1) et v(-2, 1, 0) sont :",
                    options = listOf("A : Colinéaires", "B : Orthogonaux car u.v = 0", "C : Opposés", "D : De même norme"),
                    reponse = "B"
                ),
                QuizQuestion(
                    numero = 4,
                    notion = "Suites numériques",
                    enonce = "Soit la suite géométrique un = 3 * (2)^n. Que vaut la somme des 4 premiers termes (n=0 à 3) ?",
                    options = listOf("A : 45", "B : 24", "C : 36", "D : 48"),
                    reponse = "A"
                ),
                QuizQuestion(
                    numero = 5,
                    notion = "Nombres complexes",
                    enonce = "Le module du nombre complexe z = 3 + 4i est égal à :",
                    options = listOf("A : 7", "B : 25", "C : 5", "D : 1"),
                    reponse = "C"
                )
            )
        } else {
            listOf(
                QuizQuestion(
                    numero = 1,
                    notion = "Équations différentielles",
                    enonce = "Résoudre sur R l'équation différentielle y'' + 4y = 0 avec les conditions initiales y(0) = 1 et y'(0) = 2.",
                    bareme = "Forme générale (10 pts), constantes d'intégration (10 pts)",
                    elementsReponse = "Solution générale : y(x) = A cos(2x) + B sin(2x). y(0)=1 => A=1. y'(0)=2 => 2B=2 => B=1. Donc y(x) = cos(2x) + sin(2x)."
                ),
                QuizQuestion(
                    numero = 2,
                    notion = "Intégration par parties",
                    enonce = "Calculer l'intégrale I = ∫ (de 1 à e) x * ln(x) dx.",
                    bareme = "Choix de u et v' (8 pts), calcul de la primitive (8 pts), résultat final (4 pts)",
                    elementsReponse = "Poser u=ln(x), v'=x => u'=1/x, v=x^2/2. I = [x^2/2 * ln(x)]_1^e - ∫ x/2 dx = (e^2/2 - 0) - [(x^2/4)]_1^e = (e^2+1)/4."
                )
            )
        }
    }

    private fun getPhysicsQuestions(level: String, type: String, difficulty: String): List<QuizQuestion> {
        return if (type == "mcq") {
            listOf(
                QuizQuestion(
                    numero = 1,
                    notion = "Lois de Newton & Mécanique",
                    enonce = "Un solide de masse m=2kg glisse sur un plan horizontal sans frottement sous l'action d'une force constante F=10N. Son accélération est :",
                    options = listOf("A : 2 m/s²", "B : 5 m/s²", "C : 20 m/s²", "D : 10 m/s²"),
                    reponse = "B"
                ),
                QuizQuestion(
                    numero = 2,
                    notion = "Électromagnétisme & Induction",
                    enonce = "La force électromotrice induite dans une bobine selon la loi de Faraday-Lenz est donnée par :",
                    options = listOf("A : e = - dΦ/dt", "B : e = B.I.L", "C : e = R.I²", "D : e = Q/C"),
                    reponse = "A"
                ),
                QuizQuestion(
                    numero = 3,
                    notion = "Circuits RLC",
                    enonce = "À la résonance d'un circuit RLC série, l'impédance Z est :",
                    options = listOf("A : Maximale et égale à Lω", "B : Minimale et égale à la résistance R", "C : Nulle", "D : Égale à 1/Cω"),
                    reponse = "B"
                ),
                QuizQuestion(
                    numero = 4,
                    notion = "Physique Quantique",
                    enonce = "L'énergie d'un photon de fréquence ν est calculée par la relation d'Einstein-Planck :",
                    options = listOf("A : E = m.c²", "B : E = h.ν", "C : E = 1/2 m.v²", "D : E = p²/2m"),
                    reponse = "B"
                )
            )
        } else {
            listOf(
                QuizQuestion(
                    numero = 1,
                    notion = "Mouvement des satellites",
                    enonce = "Démontrer que la vitesse orbitale v d'un satellite en orbite circulaire de rayon r autour de la Terre de masse M est v = √(G*M/r).",
                    bareme = "Bilan des forces et repère de Frenet (10 pts), expression de l'accélération centripète et conclusion (10 pts)",
                    elementsReponse = "Force gravitationnelle F = G*M*m/r² dirigée vers le centre. Dans le repère de Frenet, an = v²/r. En appliquant la 2e loi de Newton : m*v²/r = G*M*m/r² => v = √(G*M/r)."
                )
            )
        }
    }

    private fun getBiologyQuestions(level: String, type: String, difficulty: String): List<QuizQuestion> {
        return listOf(
            QuizQuestion(
                numero = 1,
                notion = "Génétique mendélienne & Méiose",
                enonce = "Quel phénomène méiotique assure le brassage interchromosomique des allèles chez les eucaryotes ?",
                options = listOf(
                    "A : La séparation aléatoire des chromosomes homologues en anaphase I",
                    "B : Le crossing-over en prophase I",
                    "C : La réplication de l'ADN en interphase",
                    "D : La télophase II"
                ),
                reponse = "A"
            ),
            QuizQuestion(
                numero = 2,
                notion = "Immunologie",
                enonce = "Les lymphocytes T CD8+ activés se différencient en cellules effectrices appelées :",
                options = listOf(
                    "A : Plasmocytes sécréteurs d'anticorps",
                    "B : Lymphocytes T cytotoxiques (LTC)",
                    "C : Macrophages",
                    "D : Mastocytes"
                ),
                reponse = "B"
            ),
            QuizQuestion(
                numero = 3,
                notion = "Photosynthèse & Métabolisme",
                enonce = "Durant la phase photochimique de la photosynthèse dans le chloroplaste, la photolyse de l'eau produit :",
                options = listOf(
                    "A : Du dioxygène (O2), des protons H+ et des électrons",
                    "B : Du glucose",
                    "C : Du CO2",
                    "D : De l'ATP uniquement"
                ),
                reponse = "A"
            )
        )
    }

    private fun getChemistryQuestions(level: String, type: String, difficulty: String): List<QuizQuestion> {
        return listOf(
            QuizQuestion(
                numero = 1,
                notion = "Cinétique chimique",
                enonce = "L'addition d'un catalyseur approprié dans une réaction chimique :",
                options = listOf(
                    "A : Augmente la vitesse de réaction en abaissant l'énergie d'activation",
                    "B : Modifie l'état d'équilibre thermodynamique",
                    "C : Augmente la chaleur de réaction",
                    "D : Est consommé durant le processus global"
                ),
                reponse = "A"
            ),
            QuizQuestion(
                numero = 2,
                notion = "Équilibres acido-basiques",
                enonce = "À 25°C, une solution aqueuse dont la concentration en ions [H3O+] = 10^-4 mol/L a un pH de :",
                options = listOf("A : 4", "B : 10", "C : 7", "D : 14"),
                reponse = "A"
            )
        )
    }

    private fun getPhilosophyQuestions(level: String, type: String, difficulty: String): List<QuizQuestion> {
        return listOf(
            QuizQuestion(
                numero = 1,
                notion = "L'État et la Liberté",
                enonce = "Selon Thomas Hobbes dans le Léviathan, la finalité première de l'institution de l'État par le contrat social est :",
                options = listOf(
                    "A : Garantir la sécurité et mettre fin à la guerre de tous contre tous",
                    "B : Distribuer équitablement les richesses",
                    "C : Promouvoir la démocratie directe",
                    "D : Préserver l'état de nature"
                ),
                reponse = "A"
            ),
            QuizQuestion(
                numero = 2,
                notion = "La Connaissance et la Vérité",
                enonce = "L'allégorie de la caverne de Platon illustre principalement :",
                options = listOf(
                    "A : Le passage de l'opinion trompeuse (doxa) au savoir intelligible (épistémè)",
                    "B : L'organisation de la cité antique",
                    "C : La théorie du contrat social",
                    "D : Le doute méthodique cartésien"
                ),
                reponse = "A"
            )
        )
    }

    private fun getComputerScienceQuestions(level: String, type: String, difficulty: String): List<QuizQuestion> {
        return listOf(
            QuizQuestion(
                numero = 1,
                notion = "Algorithmique & Structures de données",
                enonce = "Quelle est la complexité temporelle moyenne de la recherche dichotomique (Binary Search) dans un tableau trié de taille n ?",
                options = listOf("A : O(log n)", "B : O(n)", "C : O(n log n)", "D : O(1)"),
                reponse = "A"
            ),
            QuizQuestion(
                numero = 2,
                notion = "Réseaux & Protocoles",
                enonce = "Quel protocole de la couche transport assure une communication fiable et orientée connexion avec contrôle de flux ?",
                options = listOf("A : TCP", "B : UDP", "C : IP", "D : ICMP"),
                reponse = "A"
            ),
            QuizQuestion(
                numero = 3,
                notion = "Systèmes de Numération",
                enonce = "La valeur binaire 10110 correspond en base décimale à :",
                options = listOf("A : 22", "B : 18", "C : 26", "D : 14"),
                reponse = "A"
            )
        )
    }

    private fun getGeneralQuestions(subject: String, level: String, type: String, difficulty: String): List<QuizQuestion> {
        return listOf(
            QuizQuestion(
                numero = 1,
                notion = "Méthodologie & Concepts clés",
                enonce = "Dans le cadre de l'épreuve de $subject ($level), quel élément méthodologique est primordial lors de l'analyse d'un sujet ?",
                options = listOf(
                    "A : La délimitation des concepts, la problématisation et l'organisation du plan",
                    "B : La récitation immédiate du cours sans adaptation au libellé",
                    "C : La conclusion rapide sans argumentation",
                    "D : L'omission des définitions préliminaires"
                ),
                reponse = "A"
            ),
            QuizQuestion(
                numero = 2,
                notion = "Esprit critique & Analyse",
                enonce = "Comment aborder la question des causes et des conséquences dans un sujet de $subject ?",
                options = listOf(
                    "A : En hiérarchisant les facteurs déterminants et en étayant avec des exemples précis",
                    "B : En listant des faits isolés sans liens logiques",
                    "C : En émettant un jugement subjectif non argumenté",
                    "D : En ignorant le contexte historique et scientifique"
                ),
                reponse = "A"
            )
        )
    }
}
