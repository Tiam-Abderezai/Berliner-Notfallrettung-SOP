package com.example.berliner_notfallrettung_sop.data

import androidx.compose.ui.graphics.Color

object SopRepository {
    fun getCategories(): List<SopCategoryItem> {
        return listOf(
            SopCategoryItem(
                id = "U",
                title = "Untersuchung und Beurteilung",
                prefix = "SOP U",
                badgeColor = Color(0xFF0288D1),
                cardBackgroundColor = Color(0xFFE0F2FE),
                subItemBackgroundColor = Color(0xFFFFFFFF),
                subItems = listOf(
                    SopSubItem("U 01", "Einsatzablauf", "Scene / Impression, cABCDE-Schema, 10/10, Zweituntersuchung", 10),
                    SopSubItem("U 02", "cABCDE-Schema", "Systematische Erfassung lebensbedrohlicher Zustände", 11),
                    SopSubItem("U 03", "Grundsätze Untersuchung & Beurteilung", "Standardisierte Erst- und Zweitbeurteilung im Rettungsdienst", 12),
                )
            ),
            SopCategoryItem(
                id = "V",
                title = "Versorgung",
                prefix = "SOP V",
                badgeColor = Color(0xFFD32F2F),
                cardBackgroundColor = Color(0xFFFEE2E2),
                subItemBackgroundColor = Color(0xFFFFFFFF),
                subItems = listOf(
                    SopSubItem("V 01", "ALS Erwachsene", "Reanimation Erwachsene nach ERC-Guidelines", 14),
                    SopSubItem("V 02", "ALS Kinder", "Pädiatrische Reanimation & Algorithmen", 17),
                    SopSubItem("V 08", "Gefährdeter Atemweg", "AB-Probleme, Atemwegsmanagement", 28),
                    SopSubItem("V 09", "Obstruktive Atemnot", "Asthma bronchiale & COPD-Exazerbation", 30),
                    SopSubItem("V 12", "Anaphylaxie", "Allergischer Schock & Adrenalingabe i.m.", 36),
                    SopSubItem("V 13", "Akutes Koronarsyndrom (ACS)", "12-Kanal EKG, ASS, Heparin & Nitraspray", 38),
                    SopSubItem("V 21", "Schlaganfall", "FAST-Schema, BZ-Kontrolle & Stroke-Unit Voranmeldung", 54),
                    SopSubItem("V 26", "Schwerstverletztenversorgung", "Polytrauma & cABCDE Notfalltherapie", 64),
                    SopSubItem("V 30", "Starke Schmerzen", "Analgesie mit Esketamin / Morphin / Fentanyl", 72),
                    SopSubItem("V 35", "Intoxikation / Ingestion", "Giftnotruf & Antidote", 82),
                )
            ),
            SopCategoryItem(
                id = "T",
                title = "Transport",
                prefix = "SOP T",
                badgeColor = Color(0xFFF57C00),
                cardBackgroundColor = Color(0xFFFFEDD5),
                subItemBackgroundColor = Color(0xFFFFFFFF),
                subItems = listOf(
                    SopSubItem("T 01", "Transportentscheidung", "Kriterien für Notfall- vs. Standardtransport", 94),
                    SopSubItem("T 02", "Auswahl Transportziel", "Klinikauswahl & Bettennachweis", 95),
                    SopSubItem("T 03", "Schockraumkriterien Trauma", "Indikationskriterien für Traumazentrum", 96),
                    SopSubItem("T 04", "Schockraumkriterien Non-Trauma", "Kardiale, neurologische & internistische Notaufnahme", 97),
                    SopSubItem("T 05", "Ambulante Versorgung", "Voraussetzungen für Verbleib an der Einsatzstelle", 98),
                    SopSubItem("T 06", "Transportverweigerung", "Aufklärung, Einwilligungsfähigkeit & Dokumentation", 99),
                    SopSubItem("T 07", "Abweisung von Rettungsmitteln", "Verfahrensanweisung bei Abweisung", 100),
                    SopSubItem("T 08", "Besonderheiten Transport", "Sonderrechte, Infektionstransport & Begleitpersonen", 101),
                    SopSubItem("T 09", "Übergabeschema SBAR", "Strukturierte Patientenübergabe im Krankenhaus", 102),
                )
            ),
            SopCategoryItem(
                id = "E",
                title = "Einsatztaktik",
                prefix = "SOP E",
                badgeColor = Color(0xFF2E7D32),
                cardBackgroundColor = Color(0xFFDCFCE7),
                subItemBackgroundColor = Color(0xFFFFFFFF),
                subItems = listOf(
                    SopSubItem("E 01", "Checkliste Ersteintreffend bei MANV", "Erstmeldung, Raumstruktur & Führung", 104),
                    SopSubItem("E 02", "Checkliste Vorsichtung MANV", "mSTaRT-Schema & Kennzeichnung", 105),
                    SopSubItem("E 03", "Debriefing", "Einsatznachbesprechung im Team", 106),
                    SopSubItem("E 04", "Psychosoziale Notfallversorgung (PSNV)", "Betreuung Angehörige & Einsatzkräfte", 107),
                    SopSubItem("E 05", "Gewalt & Kindeswohlgefährdung", "Handlungsschema bei Verdacht auf Misshandlung", 108),
                    SopSubItem("E 06", "Umgang mit Leichen", "Todesfeststellung & Kriminalpolizei", 110),
                )
            ),
            SopCategoryItem(
                id = "A",
                title = "Arbeitstechniken",
                prefix = "SOP A",
                badgeColor = Color(0xFF7B1FA2),
                cardBackgroundColor = Color(0xFFF3E8FF),
                subItemBackgroundColor = Color(0xFFFFFFFF),
                subItems = listOf(
                    SopSubItem("A 01", "Supraglottischer Atemweg SGA i-gel®", "Indikation & Platzierung der i-gel Maske", 112),
                    SopSubItem("A 04", "Endotracheale Intubation", "Narkosevorbereitung & Atemwegssicherung", 115),
                    SopSubItem("A 09", "Thoraxentlastungspunktion", "Entlastung Spannungspneumothorax (Moni-Linie)", 120),
                    SopSubItem("A 18", "12-Kanal-EKG", "Kabelanlage & Ableitungen", 129),
                    SopSubItem("A 21", "Intravenöser Zugang", "Peripher-venöser Zugang (i.v.)", 132),
                    SopSubItem("A 22", "Intraossärer Zugang EZ-IO®", "Punktionsorte Tibia & Humeruskopf", 133),
                )
            ),
            SopCategoryItem(
                id = "G",
                title = "Grundsätze",
                prefix = "SOP G",
                badgeColor = Color(0xFF455A64),
                cardBackgroundColor = Color(0xFFF1F5F9),
                subItemBackgroundColor = Color(0xFFFFFFFF),
                subItems = listOf(
                    SopSubItem("G 01", "Rahmenbedingungen SOP", "Rechtliche Grundlagen & Algorithmenbindung", 140),
                    SopSubItem("G 02", "Maßnahmen & Qualifikationsniveaus", "RettSan, RettAss, NotSan & Notarzt Kompetenzen", 141),
                    SopSubItem("G 03", "Medizinisch Verantwortliche Einsatzkraft", "MVE-Rolle & Führungsfunktion", 142),
                    SopSubItem("G 04", "Einbeziehung Notarztmittel", "Nachforderungskriterien für Notarzt / NEF / RTH", 143),
                    SopSubItem("G 06", "Patientendokumentation", "Mindestanforderungen DIVI-Protokoll", 145),
                    SopSubItem("G 07", "Einwilligungsfähigkeit", "Rechtliche Prüfung der Einsichts- und Urteilsfähigkeit", 146),
                )
            ),
            SopCategoryItem(
                id = "V_KINDER",
                title = "Versorgung Kinder",
                prefix = "SOP V",
                badgeColor = Color(0xFFE91E63),
                cardBackgroundColor = Color(0xFFFCE4EC),
                subItemBackgroundColor = Color(0xFFFFFFFF),
                subItems = listOf(
                    SopSubItem("V 40", "Grundsätze Kindernotfall", "Definition Kind bis 16 J., Einwilligungsfähigkeit & Beurteilung", 148),
                    SopSubItem("V 41", "Untersuchung und Beurteilung Kinder", "Pädiatrisches Beurteilungsdreieck, Ersteinschätzung & Atemarbeit", 149),
                    SopSubItem("V 42", "Tabelle Kinderdosierungen", "Generaldelegation NotSan bei Obstruktion, Anaphylaxie & Pseudokrupp", 150),
                    SopSubItem("V 43", "Tabelle Kinderreanimation", "Adrenalin, Amiodaron & Defibrillation (4 J/kg) nach Gewicht/Alter", 151),
                )
            ),
            SopCategoryItem(
                id = "CRM",
                title = "15 Leitsätze des CRM",
                prefix = "CRM",
                badgeColor = Color(0xFF00897B),
                cardBackgroundColor = Color(0xFFE0F2F1),
                subItemBackgroundColor = Color(0xFFFFFFFF),
                subItems = listOf(
                    SopSubItem("CRM", "15 Leitsätze des Crew Resource Managements", "Teamarbeit, FOR-DEC, 10 for 10 & Patientensicherheit im Rettungsdienst", 152),
                )
            )
        )
    }
}
