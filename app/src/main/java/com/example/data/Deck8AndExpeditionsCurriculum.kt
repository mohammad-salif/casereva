package com.example.data

import com.example.model.ChallengeCard
import com.example.model.DesignExpedition
import com.example.model.MasterStudio

object Deck8AndExpeditionsCurriculum {

    val masterStudios: List<MasterStudio> = listOf(
        MasterStudio(
            id = 1,
            title = "Residential Studio",
            subtitle = "Multi-Generational Courtyard Dwelling",
            unlockXp = 250,
            durationLabel = "7–10 Days",
            brief = "Design a climate-responsive home for 3 generations balancing privacy, acoustic stillness, shared courtyard rituals, and buildable structure.",
            deliverables = listOf(
                "Site & sun/wind analysis diagram",
                "Ground & upper floor plans with structural grid",
                "2 Longitudinal daylight & ventilation sections",
                "1:20 Envelope wall section & material palette",
                "Interior threshold atmosphere sketch"
            ),
            juryCriteria = listOf("Spatial hierarchy & privacy gradient", "Passive thermal comfort", "Tectonic clarity"),
            xpReward = 250
        ),
        MasterStudio(
            id = 2,
            title = "Community Studio",
            subtitle = "Neighborhood Commons & Workshop Hall",
            unlockXp = 500,
            durationLabel = "10–14 Days",
            brief = "Create an inclusive neighborhood hub uniting library, craft kitchen, evening amphitheater, and shaded garden forecourt.",
            deliverables = listOf(
                "Urban context & pedestrian edge plan",
                "Programmatic zoning & acoustic gradient diagram",
                "Main hall section showing daylight & long-span structure",
                "Universal accessibility & egress verification sheet"
            ),
            juryCriteria = listOf("Civic generosity", "Acoustic separation of loud vs quiet zones", "Inclusive threshold"),
            xpReward = 300
        ),
        MasterStudio(
            id = 3,
            title = "Educational Studio",
            subtitle = "Biophilic Primary School Village",
            unlockXp = 850,
            durationLabel = "10–14 Days",
            brief = "Reimagine a 300-student primary campus organized around shaded outdoor learning courts, safe circulation spines, and playful light.",
            deliverables = listOf(
                "Campus masterplan & drop-off safety flow",
                "Typical classroom cluster plan + veranda threshold",
                "Climatic cross-section & rainwater court diagram",
                "Child-scale material & handrail detail"
            ),
            juryCriteria = listOf("Pedagogical flexibility", "Bilateral daylight & ventilation", "Safe porous boundary"),
            xpReward = 320
        ),
        MasterStudio(
            id = 4,
            title = "Urban Intervention Studio",
            subtitle = "Reclaiming Neglected Infrastructure",
            unlockXp = 1250,
            durationLabel = "14 Days",
            brief = "Transform a dead transit corridor, canal edge, or under-flyover void into a thriving ecological and civic spine.",
            deliverables = listOf(
                "Diagnostic urban mapping of barriers & assets",
                "Phased tactical-to-permanent intervention plan",
                "Cross-section integrating stormwater, shade, and micro-pavilions",
                "Night activation & safety strategy"
            ),
            juryCriteria = listOf("Urban catalysis", "Stormwater & heat-island mitigation", "Feasible phasing"),
            xpReward = 350
        ),
        MasterStudio(
            id = 5,
            title = "Adaptive Reuse Studio",
            subtitle = "Industrial Heritage Transformation",
            unlockXp = 1700,
            durationLabel = "14–18 Days",
            brief = "Convert an obsolete masonry warehouse or mill into a vibrant mixed cultural incubator while celebrating existing structural memory.",
            deliverables = listOf(
                "Existing fabric audit (what stays vs. surgical cuts)",
                "Structural insertion diagram (new steel/timber inside old shell)",
                "Thermal retrofit wall detail respecting heritage brick",
                "Embodied carbon savings summary"
            ),
            juryCriteria = listOf("Dialogue between old & new", "Carbon stewardship", "Acoustic/thermal upgrade"),
            xpReward = 380
        ),
        MasterStudio(
            id = 6,
            title = "Healthcare Studio",
            subtitle = "Restorative Community Care Center",
            unlockXp = 2200,
            durationLabel = "14–21 Days",
            brief = "Design an outpatient healing sanctuary uniting clean clinical workflows, infection-resilient air, and tranquil therapeutic gardens.",
            deliverables = listOf(
                "Clean vs. public workflow & universal access plan",
                "Biophilic waiting pavilion section",
                "Daylight & infection-control ventilation diagram",
                "Acoustic privacy & material hygiene spec"
            ),
            juryCriteria = listOf("Emotional calm for patients", "Zero-barrier precision", "Clinical/air hygiene"),
            xpReward = 400
        ),
        MasterStudio(
            id = 7,
            title = "Competition Studio",
            subtitle = "International Idea Competition Simulation",
            unlockXp = 2750,
            durationLabel = "14–21 Days",
            brief = "Select an active architectural competition brief and produce a bold, visually unforgettable two-board competition entry.",
            deliverables = listOf(
                "Razor-sharp 150-word thesis & title",
                "2 Exhibition A1 competition boards",
                "Exploded systems axonometric & hero section",
                "30-second jury thumbnail impact test"
            ),
            juryCriteria = listOf("Conceptual originality", "Board graphic hierarchy", "Immediate legibility"),
            xpReward = 450
        ),
        MasterStudio(
            id = 8,
            title = "Research-Led Studio",
            subtitle = "Material or Climate Innovation Lab",
            unlockXp = 3350,
            durationLabel = "14–21 Days",
            brief = "Investigate an emerging tectonic system (bio-based composites, passive radiative cooling, kinetic shading) and prototype an architectural application.",
            deliverables = listOf(
                "Research question & empirical precedent matrix",
                "1:5 Physical/tectonic prototype detail",
                "Architectural test pavilion applying research findings",
                "Critical limitations & scalability evaluation"
            ),
            juryCriteria = listOf("Rigor of inquiry", "Translation from lab to building", "Honest critique"),
            xpReward = 480
        ),
        MasterStudio(
            id = 9,
            title = "WAF Studio",
            subtitle = "World Architecture Festival Caliber Synthesis",
            unlockXp = 4000,
            durationLabel = "30–90 Days (1–3 Months) / 14–21 Days",
            durationConflictNote = "Source curriculum conflict flagged: Summary table (p.229) lists 14–21 Days while detailed pacing note (p.233) specifies 1–3 Months for WAF caliber depth.",
            brief = "Develop a complete civic or cultural flagship building ready to stand beside World Architecture Festival shortlisted entries.",
            deliverables = listOf(
                "Full architectural presentation dossier (Site -> Parti -> Technical Bay)",
                "Carbon, daylight, and social-impact validation",
                "High-craft physical/sectional visualization",
                "5-minute live WAF jury pitch script"
            ),
            juryCriteria = listOf("Poetic form + climate + social depth", "Technical credibility", "Live jury defense"),
            xpReward = 550
        ),
        MasterStudio(
            id = 10,
            title = "Self-Directed Capstone",
            subtitle = "Personal Architectural Thesis",
            unlockXp = 4750,
            durationLabel = "30–60 Days (1–2 Months) / 14–21 Days",
            durationConflictNote = "Source curriculum conflict flagged: Overview lists 14–21 Days while Capstone pacing guidance (p.233) specifies 1–2 Months.",
            brief = "Define your own site, program, thesis, and constraints. Synthesize all 7 Core Decks and prior Studios into a signature capstone work.",
            deliverables = listOf(
                "Self-authored architectural brief & site thesis",
                "Complete schematic & technical drawing set",
                "Physical or atmospheric visual study + manifesto",
                "Self-critique & 5-year post-capstone practice goals"
            ),
            juryCriteria = listOf("Personal architectural voice", "Complete technical & poetic integrity", "Original civic contribution"),
            xpReward = 600
        )
    )

    val designExpeditions: List<DesignExpedition> = listOf(
        DesignExpedition(
            id = 1,
            romanNumeral = "I",
            title = "Extreme Environment",
            dayMilestone = 7,
            themeSummary = "Architecture against ferocious climate, altitude, desert glare, flood surge, or arctic cold.",
            briefs = listOf(
                "High-Altitude Mountain Refuge (4,200m)",
                "Hyper-Arid Desert Research Station",
                "Monsoon Flood-Resilient Community Pavilion",
                "Arctic Aurora Field Observatory",
                "Coastal Cyclone Safe Shelter",
                "Volcanic Basalt Cliff Sanctuary"
            ),
            deliverables = listOf("1 Extreme Climate Section", "1 Shelter Envelope Detail", "Survival Strategy Note")
        ),
        DesignExpedition(
            id = 2,
            romanNumeral = "II",
            title = "Extreme User",
            dayMilestone = 14,
            themeSummary = "Design for lives with extraordinary sensory, physical, or transitional needs.",
            briefs = listOf(
                "Tactile Acoustic Center for Blind Musicians",
                "Sensory Sanctuary for Neurodivergent Youth",
                "Dignified Transitional Village for Displaced Artisans",
                "Zero-Gravity Micro-Habitat Ergonomic Study",
                "Intergenerational Memory-Care Courtyard Home",
                "Mobile Outreach Studio for Remote Nomadic Herders"
            ),
            deliverables = listOf("1 Empathy Journey Map", "1 Sensory Plan & Section", "User Dignity Reflection")
        ),
        DesignExpedition(
            id = 3,
            romanNumeral = "III",
            title = "Extreme Constraints",
            dayMilestone = 21,
            themeSummary = "Achieve spatial transcendence when site, material, weight, or time shrinks to near-zero.",
            briefs = listOf(
                "2.5m-Wide Micro-Tower Between Historic Walls",
                "Single-Tree Timber Assembly Pavilion (Zero Metal Fasteners)",
                "24-Hour Flat-Pack Disaster Library",
                "Zero-Excavation Floating Wetlands Classroom",
                "100% Salvaged Demolition-Yard Community Hall",
                "Ultra-Light Roof Canopy Carried Inside 2 Vans"
            ),
            deliverables = listOf("1 Constraint Strategy Diagram", "1 Tectonic Assembly Section", "Tradeoff Audit")
        ),
        DesignExpedition(
            id = 4,
            romanNumeral = "IV",
            title = "Nature First",
            dayMilestone = 28,
            themeSummary = "Decenter human ego so soil, watersheds, pollinators, and forests lead every architectural move.",
            briefs = listOf(
                "Pollinator Meadow & Apiary Field Pavilion",
                "Mangrove Tidal Nursery & Floating Walk",
                "Rewilded Quarry Amphitheater & Aquifer Recharge",
                "Mycelium & Hemp Regenerative Micro-Atelier",
                "Bird-Migration Observation Tower (Zero Glare Glass)",
                "Forest Canopy Walkway & Soil Classroom"
            ),
            deliverables = listOf("1 Ecological Cycle Diagram", "1 Non-Invasive Ground Contact Detail", "Biodiversity Note")
        ),
        DesignExpedition(
            id = 5,
            romanNumeral = "V",
            title = "Future Vision",
            dayMilestone = 35,
            themeSummary = "Speculate rigorously on how climate shifts, work culture, and circular cities reshape space in 2050.",
            briefs = listOf(
                "Post-Car Autonomous Mobility Neighbourhood Hub",
                "Vertical Urban Farm & Community Seed Bank",
                "Climate-Refuge Floating Civic Commons",
                "3D-Printed Local Regolith Living Module",
                "Circular Building Material Depot & Repair School",
                "Hyper-Flexible 24-Hour Hybrid Civic Node"
            ),
            deliverables = listOf("1 Future Scenario Section", "1 Lifecycle Circularity Diagram", "Speculative Essay")
        ),
        DesignExpedition(
            id = 6,
            romanNumeral = "VI",
            title = "Urban Transformation",
            dayMilestone = 42,
            themeSummary = "Catalyze healing across fractured city neighborhoods with surgical civic acupuncture.",
            briefs = listOf(
                "Stitching Highway Trench into Green Neighbourhood Park",
                "Dead Mall -> Co-Op Maker Housing Block",
                "Historic Canal Edges Reclaimed for Night Markets",
                "Concrete Parking Garage -> Vertical School & Sports Courts",
                "Vacant Corner Lot Micro-Civic Commons",
                "Industrial Riverfront Brownfield Healing Promenade"
            ),
            deliverables = listOf("1 Before/After Urban Section", "1 Catalytic Phasing Plan", "Social Impact Key")
        ),
        DesignExpedition(
            id = 7,
            romanNumeral = "VII",
            title = "Competition Simulation",
            dayMilestone = 49,
            themeSummary = "Test competition discipline on an intense, poetic cultural pavilion or civic monument brief.",
            briefs = listOf(
                "Pavilion of Silence in a Bustling Metropolis",
                "Bridge of Reconciliation Over Divided Riverbank",
                "Floating Timber Library for Island Archipelagos",
                "Museum of Lost Crafts in a Historic Medina",
                "Urban Oasis Shading Canopy for Desert Plaza",
                "Open-Air Acoustic Shell for Civic Gatherings"
            ),
            deliverables = listOf("1 Hero Competition Board", "1 Poetic Parti Diagram", "150-Word Winning Thesis")
        ),
        DesignExpedition(
            id = 8,
            romanNumeral = "VIII",
            title = "The Architect's Trial",
            dayMilestone = 56,
            themeSummary = "The culminating expedition testing spatial synthesis, rapid sketching, technical craft, and ethical clarity together.",
            briefs = listOf(
                "Civic Sanctuary Responding to Climate Displacement",
                "Zero-Waste Public Baths & Water Memory Pavilion",
                "Modular Bamboo-Timber Rural Hospital Prototype",
                "Adaptive Sacred Ruin Transformed for Civic Encounter",
                "Vertical Courtyard Tower for Dense Tropical Megacity",
                "Self-Authored High-Stakes Expedition Brief"
            ),
            deliverables = listOf(
                "Complete Parti & Site Response Diagram",
                "Primary Spatial & Environmental Section",
                "Key 1:20 Material/Structural Detail",
                "300-Word Architectural Defense & Ethics Reflection"
            )
        )
    )

    val allCoreCards: List<ChallengeCard> by lazy {
        Deck1To3Curriculum.deck1Cards +
            Deck1To3Curriculum.deck2Cards +
            Deck1To3Curriculum.deck3Cards +
            Deck4To7Curriculum.deck4Cards +
            Deck4To7Curriculum.deck5Cards +
            Deck4To7Curriculum.deck6Cards +
            Deck4To7Curriculum.deck7Cards
    }

    fun cardsForDeck(deckId: Int): List<ChallengeCard> = allCoreCards.filter { it.deckId == deckId }

    fun findCard(cardId: String): ChallengeCard? = allCoreCards.firstOrNull { it.id == cardId }
}
