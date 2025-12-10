package com.apcacademy.data.model

import androidx.annotation.DrawableRes

/**
 * Represents a physics chapter in the curriculum.
 * This data is static and matches the website's chaptersData.
 */
data class Chapter(
    val id: Int,
    val title: String,           // Bengali title
    val titleEn: String,         // English summary title
    val icon: String,            // FontAwesome icon class
    val summary: String,
    val formula: String
)

/**
 * Static list of all 14 SSC Physics chapters.
 * Matches the website's constants/chapters.ts
 */
object ChaptersData {
    val chapters = listOf(
        Chapter(
            id = 1,
            title = "পদার্থবিজ্ঞান ও পরিমাপ",
            titleEn = "Physics & Measurement",
            icon = "ruler-combined",
            summary = "Learn about fundamental physical quantities, units, and measurement techniques in physics.",
            formula = "ঘনত্ব = ভর / আয়তন"
        ),
        Chapter(
            id = 2,
            title = "গতি",
            titleEn = "Motion",
            icon = "running",
            summary = "Understand the concepts of motion, speed, velocity, and acceleration with practical examples.",
            formula = "v = u + at"
        ),
        Chapter(
            id = 3,
            title = "বল",
            titleEn = "Force",
            icon = "weight-hanging",
            summary = "Explore Newton's laws of motion and the fundamental concept of force in physics.",
            formula = "F = ma"
        ),
        Chapter(
            id = 4,
            title = "কাজ, ক্ষমতা ও শক্তি",
            titleEn = "Work, Power & Energy",
            icon = "bolt",
            summary = "Study the relationship between work, energy, and power with real-world applications.",
            formula = "কাজ = বল × সরণ"
        ),
        Chapter(
            id = 5,
            title = "পদার্থের অবস্থা",
            titleEn = "States of Matter",
            icon = "vial",
            summary = "Learn about different states of matter and their properties and behavior.",
            formula = "চাপ = বল / ক্ষেত্রফল"
        ),
        Chapter(
            id = 6,
            title = "তাপ ও তাপগতিবিদ্যা",
            titleEn = "Heat & Thermodynamics",
            icon = "temperature-high",
            summary = "Understand heat, temperature, and the laws of thermodynamics in detail.",
            formula = "Q = mcΔT"
        ),
        Chapter(
            id = 7,
            title = "তরঙ্গ ও শব্দ",
            titleEn = "Waves & Sound",
            icon = "wave-square",
            summary = "Explore wave characteristics and the nature of sound with practical demonstrations.",
            formula = "v = fλ"
        ),
        Chapter(
            id = 8,
            title = "আলো",
            titleEn = "Light",
            icon = "lightbulb",
            summary = "Study light properties, reflection, refraction, and optical instruments.",
            formula = "n = c/v"
        ),
        Chapter(
            id = 9,
            title = "স্থির তড়িৎ",
            titleEn = "Static Electricity",
            icon = "bolt",
            summary = "Understand electric charge, Coulomb's law, and electric field concepts.",
            formula = "F = k(q₁q₂)/r²"
        ),
        Chapter(
            id = 10,
            title = "চল তড়িৎ",
            titleEn = "Current Electricity",
            icon = "bolt",
            summary = "Learn about electric current, circuits, and electrical power applications.",
            formula = "V = IR"
        ),
        Chapter(
            id = 11,
            title = "চৌম্বকত্ব",
            titleEn = "Magnetism",
            icon = "magnet",
            summary = "Explore magnetic fields, properties of magnets, and electromagnetic principles.",
            formula = "F = BIL sinθ"
        ),
        Chapter(
            id = 12,
            title = "আধুনিক পদার্থবিজ্ঞান",
            titleEn = "Modern Physics",
            icon = "atom",
            summary = "Discover modern physics concepts including atoms, nuclei, and quantum mechanics.",
            formula = "E = mc²"
        ),
        Chapter(
            id = 13,
            title = "জ্যোতির্বিদ্যা",
            titleEn = "Astronomy",
            icon = "globe",
            summary = "Study astronomy, solar system, stars, galaxies and the universe.",
            formula = "T² ∝ R³"
        ),
        Chapter(
            id = 14,
            title = "পরিবেশের পদার্থবিজ্ঞান",
            titleEn = "Environmental Physics",
            icon = "leaf",
            summary = "Understand physics in environment and eco-friendly technological applications.",
            formula = "শক্তি সংরক্ষণ সূত্র"
        )
    )
    
    fun getChapterById(id: Int): Chapter? = chapters.find { it.id == id }
}
