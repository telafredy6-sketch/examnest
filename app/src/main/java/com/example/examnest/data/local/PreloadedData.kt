package com.example.examnest.data.local

import com.example.examnest.model.ExamPaper

object PreloadedData {

    val SUBJECTS_BY_LEVEL = mapOf(
        "o-level" to listOf(
            "Mathematics", "Biology", "Chemistry", "Physics", "English Language",
            "French", "Economics", "Logic", "Computer Science", "History",
            "Geography", "Literature in English", "Additional Mathematics"
        ),
        "a-level" to listOf(
            "Further Mathematics", "Mathematics", "Biology", "Physics",
            "Chemistry", "Computer Science", "ICT", "Economics", "Geography", "Literature in English"
        ),
        "probatoire" to listOf(
            "Mathématiques", "Physique-Chimie-Technologie (PCT)", "Sciences de la Vie et de la Terre (SVT)",
            "Français", "Philosophie", "Histoire", "Géographie", "Anglais",
            "Informatique", "Économie", "Chimie", "Comptabilité"
        ),
        "baccalaureat" to listOf(
            "Mathématiques", "Physique", "Chimie", "Sciences de la Vie et de la Terre (SVT)",
            "Français", "Philosophie", "Histoire", "Géographie", "Anglais",
            "Informatique", "Économie", "Comptabilité", "Littérature"
        )
    )

    val CLASSES_LIST = listOf(
        "Class 1", "Class 2", "Class 3", "Class 4", "Class 5", "Class 6",
        "Form 1", "Form 2", "Form 3", "Form 4", "Form 5",
        "Lower Sixth", "Upper Sixth",
        "Probatoire", "Baccalauréat",
        "Licence 1", "Licence 2", "Licence 3", "Master 1", "Master 2"
    )

    val YEARS_LIST = (2026 downTo 2005).toList()

    val INITIAL_PAPERS = listOf(
        ExamPaper(
            id = "cm_bac_math_2025",
            level = "baccalaureat",
            subject = "Mathématiques",
            paper = null,
            year = 2025,
            board = "MINESEC",
            format = "pdf",
            fileName = "BAC_2025_Mathematiques_SerieC_D.pdf",
            fileSizeMb = 2.4,
            downloads = 1420,
            isBookmarked = true,
            description = "Épreuve officielle du Baccalauréat Séries C et D 2025. Analyse, Algèbre linéaire, Probabilités et Géométrie dans l'espace.",
            sampleQuestionsJson = """[
                "Exercice 1 (4 pts) : Résolution d'équations différentielles du second ordre et étude asymptotique.",
                "Exercice 2 (5 pts) : Arithmétique, nombres premiers et congruences dans Z/nZ.",
                "Problème (11 pts) : Étude d'une fonction exponentielle avec paramètre réel, suites associées et calcul d'aires par intégration."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_gce_al_further_math_2025",
            level = "a-level",
            subject = "Further Mathematics",
            paper = "Paper 2",
            year = 2025,
            board = "GCE Board",
            format = "pdf",
            fileName = "GCE_AL_2025_Further_Maths_P2.pdf",
            fileSizeMb = 3.1,
            downloads = 980,
            isBookmarked = true,
            description = "Cameroon GCE A-Level Further Mathematics Paper 2. Vector spaces, complex numbers, differential geometry and hyperbolic functions.",
            sampleQuestionsJson = """[
                "Question 1 : Prove by induction and find the sum to n terms of the series sum(r * 2^r).",
                "Question 2 : Diagonalisation of 3x3 symmetric matrices and eigenvalue applications.",
                "Question 3 : Mechanics — Motion of a projectile with air resistance proportional to velocity."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_gce_al_physics_2024",
            level = "a-level",
            subject = "Physics",
            paper = "Paper 1",
            year = 2024,
            board = "GCE Board",
            format = "pdf",
            fileName = "GCE_AL_2024_Physics_P1_MCQ.pdf",
            fileSizeMb = 1.9,
            downloads = 1640,
            isBookmarked = false,
            description = "Cameroon GCE A-Level Physics MCQ Paper 1. 50 questions covering Mechanics, Thermodynamics, Electromagnetism, Quantum and Nuclear Physics.",
            sampleQuestionsJson = """[
                "Q1 : Which of the following pairs contains one scalar and one vector quantity?",
                "Q2 : The de Broglie wavelength associated with an electron accelerated through potential V is proportional to...",
                "Q3 : Calculation of magnetic flux density at the center of a circular current-carrying loop."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_gce_al_biology_2024",
            level = "a-level",
            subject = "Biology",
            paper = "Paper 2",
            year = 2024,
            board = "GCE Board",
            format = "pdf",
            fileName = "GCE_AL_2024_Biology_P2.pdf",
            fileSizeMb = 2.8,
            downloads = 1120,
            isBookmarked = false,
            description = "Cameroon GCE A-Level Biology Paper 2. Cellular ultrastructure, genetics, ecology, and human physiology.",
            sampleQuestionsJson = """[
                "Section A : Describe the mechanism of DNA replication and the proofreading role of DNA polymerase.",
                "Section B : Explain the regulation of blood glucose concentration through negative feedback loops.",
                "Section C : Discuss the ecological impacts of deforestation in the Congo Basin rainforest."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_bac_philo_2024",
            level = "baccalaureat",
            subject = "Philosophie",
            paper = null,
            year = 2024,
            board = "MINESEC",
            format = "pdf",
            fileName = "BAC_2024_Philosophie_Toutes_Series.pdf",
            fileSizeMb = 1.2,
            downloads = 2105,
            isBookmarked = true,
            description = "Sujets de dissertation et commentaire de texte philosophique. Thèmes : L'État et la liberté, la science et l'éthique, l'art africain.",
            sampleQuestionsJson = """[
                "Sujet 1 : L'État garantit-il toujours la liberté du citoyen ?",
                "Sujet 2 : La vérité scientifique est-elle définitive ?",
                "Sujet 3 : Explication de texte extrait de 'De la médiocrité à l'excellence' d'Ebénézer Njoh-Mouellé."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_prob_pct_2024",
            level = "probatoire",
            subject = "Physique-Chimie-Technologie (PCT)",
            paper = null,
            year = 2024,
            board = "MINESEC",
            format = "pdf",
            fileName = "Probatoire_2024_PCT_SerieC_E.pdf",
            fileSizeMb = 2.1,
            downloads = 1350,
            isBookmarked = false,
            description = "Probatoire Cameroun PCT Séries C et E. Cinématique, dynamique du point, optique géométrique et stœchiométrie des solutions.",
            sampleQuestionsJson = """[
                "Partie Chimie (6 pts) : Dosage acido-basique, pH-métrie et équilibres en solution aqueuse.",
                "Partie Physique (14 pts) : Mouvement d'un solide sur plan incliné avec frottement et lois de Newton."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_prob_svt_2024",
            level = "probatoire",
            subject = "Sciences de la Vie et de la Terre (SVT)",
            paper = null,
            year = 2024,
            board = "MINESEC",
            format = "pdf",
            fileName = "Probatoire_2024_SVT_SerieD.pdf",
            fileSizeMb = 1.7,
            downloads = 890,
            isBookmarked = false,
            description = "Probatoire Série D SVT. Tectonique des plaques, mitose/méiose, immunologie et transmission des caractères héréditaires.",
            sampleQuestionsJson = """[
                "Évaluation des savoirs : Définir épissage alternatif, séisme, phagocytose.",
                "Évaluation des compétences : Résolution d'une anomalie génétique liée aux chromosomes sexuels."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_gce_ol_math_2024",
            level = "o-level",
            subject = "Mathematics",
            paper = "Paper 2",
            year = 2024,
            board = "GCE Board",
            format = "pdf",
            fileName = "GCE_OL_2024_Mathematics_P2.pdf",
            fileSizeMb = 2.0,
            downloads = 3200,
            isBookmarked = true,
            description = "Cameroon GCE Ordinary Level Mathematics Paper 2. Algebra, Trigonometry, Geometry, Statistics, and Commercial Arithmetic.",
            sampleQuestionsJson = """[
                "Q1 : Solve the quadratic equation 3x^2 - 5x - 2 = 0 giving answers to 2 decimal places.",
                "Q2 : Bearings, angles of elevation and depression in practical survey problems in Bamenda.",
                "Q3 : Cumulative frequency curves (Ogive) and median/quartile estimations."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_gce_ol_comp_2024",
            level = "o-level",
            subject = "Computer Science",
            paper = "Paper 1",
            year = 2024,
            board = "GCE Board",
            format = "pdf",
            fileName = "GCE_OL_2024_Computer_Science_P1.pdf",
            fileSizeMb = 1.5,
            downloads = 1750,
            isBookmarked = false,
            description = "Cameroon GCE Ordinary Level Computer Science MCQ. Computer hardware, data representation, networking, algorithms and basic programming concepts.",
            sampleQuestionsJson = """[
                "Q1 : Which logic gate produces an output of 1 only when all inputs are 1?",
                "Q2 : Convert binary 11010110 to hexadecimal.",
                "Q3 : Identify the role of the CPU Program Counter register during the fetch-execute cycle."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_gce_ol_chem_2023",
            level = "o-level",
            subject = "Chemistry",
            paper = "Paper 2",
            year = 2023,
            board = "GCE Board",
            format = "pdf",
            fileName = "GCE_OL_2023_Chemistry_P2.pdf",
            fileSizeMb = 2.2,
            downloads = 1450,
            isBookmarked = false,
            description = "Cameroon GCE O-Level Chemistry Paper 2. Periodic table trends, chemical bonding, acids/bases, and industrial extraction of metals.",
            sampleQuestionsJson = """[
                "Q1 : Describe the laboratory preparation and collection of dry chlorine gas.",
                "Q2 : Fractional distillation of crude oil and uses of different petroleum fractions."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_bac_chimie_2023",
            level = "baccalaureat",
            subject = "Chimie",
            paper = null,
            year = 2023,
            board = "MINESEC",
            format = "pdf",
            fileName = "BAC_2023_Chimie_SerieC_D.pdf",
            fileSizeMb = 1.8,
            downloads = 1290,
            isBookmarked = false,
            description = "Baccalauréat Chimie Cameroun. Cinétique chimique, estérification/hydrolyse, polymères synthétiques et piles électrochimiques.",
            sampleQuestionsJson = """[
                "Exercice 1 : Étude cinétique de la saponification de l'éthanoate d'éthyle par spectrophotométrie.",
                "Exercice 2 : Détermination de la constante d'acidité d'un couple acide carboxylique/ion carboxylate."
            ]""",
            status = "approved"
        ),
        ExamPaper(
            id = "cm_gce_al_cs_2023",
            level = "a-level",
            subject = "Computer Science",
            paper = "Paper 2",
            year = 2023,
            board = "GCE Board",
            format = "pdf",
            fileName = "GCE_AL_2023_Computer_Science_P2.pdf",
            fileSizeMb = 2.6,
            downloads = 1890,
            isBookmarked = true,
            description = "Cameroon GCE A-Level Computer Science Theory. Data structures (Trees, Linked lists), Object-Oriented Design, Database normalization and Networking protocols.",
            sampleQuestionsJson = """[
                "Q1 : Write an algorithm in pseudocode for binary search tree insertion.",
                "Q2 : Normalize an unnormalized database relation to Third Normal Form (3NF).",
                "Q3 : Compare TCP and UDP protocols for streaming media transmission."
            ]""",
            status = "approved"
        )
    )
}
