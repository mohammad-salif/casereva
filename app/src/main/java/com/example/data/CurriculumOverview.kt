package com.example.data

import com.example.model.ActiveArtistWeek
import com.example.model.ArtistArtwork
import com.example.model.CompositionStudy
import com.example.model.DesignDeck
import com.example.model.InfluenceProfile
import com.example.model.LevelConfig
import com.example.model.MasterArtist

object CurriculumOverview {
    val defaultLevels: List<LevelConfig> = listOf(
        LevelConfig(
            level = 1,
            defaultName = "Apprentice Drafter",
            xpThreshold = 0,
            architecturalEra = "Ivory & Sage",
            themeDescription = "Warm ivory grounds and quiet graphite sightlines for foundational observation."
        ),
        LevelConfig(
            level = 2,
            defaultName = "Spatial Observer",
            xpThreshold = 450,
            architecturalEra = "Travertine & Olive",
            themeDescription = "Soft travertine and muted olive tones as spatial intuition forms."
        ),
        LevelConfig(
            level = 3,
            defaultName = "Form Strategist",
            xpThreshold = 1200,
            architecturalEra = "Stone & Raw Umber",
            themeDescription = "Measured stone surfaces balanced by botanical sage and umber craft."
        ),
        LevelConfig(
            level = 4,
            defaultName = "Studio Architect",
            xpThreshold = 2500,
            architecturalEra = "Warm Slate & Brass",
            themeDescription = "Composed studio contrast illuminated by muted antique ochre accents."
        ),
        LevelConfig(
            level = 5,
            defaultName = "Master Laureate",
            xpThreshold = 4500,
            architecturalEra = "Archival Parchment & Gold",
            themeDescription = "Refined archival parchment and antique gold marking Stage 1 synthesis."
        )
    )

    val coreDecks: List<DesignDeck> = listOf(
        DesignDeck(
            id = 1,
            title = "Reverse Engineering",
            territoryName = "Precedents & Logic",
            subtitle = "Deconstruct 20 canonical works to uncover geometry, light, and structure.",
            totalTargetCards = 20,
            missingCardsNote = "Card 01 (Villa Savoye — Five Points of Architecture) is omitted in the source curriculum export; its slot stays flagged and Card 02 opens directly.",
            editorialNote = "Deduplicated 19-card extracted sequence."
        ),
        DesignDeck(
            id = 2,
            title = "Idea Explosion",
            territoryName = "Concept & Invention",
            subtitle = "Generate architectural concepts across 20 creative lenses and rapid sprints.",
            totalTargetCards = 20,
            editorialNote = "Supports customizable Competition Briefs per card."
        ),
        DesignDeck(
            id = 3,
            title = "Redesign Reality",
            territoryName = "Everyday Space",
            subtitle = "Reimagine 15 familiar spaces—from a quiet room to a mixed-use block.",
            totalTargetCards = 15,
            editorialNote = "Ordered canonically 01–15."
        ),
        DesignDeck(
            id = 4,
            title = "Constraint Design",
            territoryName = "Site & Limits",
            subtitle = "Solve 10 tight briefs shaped by budget, climate, material, and time.",
            totalTargetCards = 10,
            editorialNote = "Includes 5 selectable Seasons (S1–S5) per card."
        ),
        DesignDeck(
            id = 5,
            title = "Design Communication",
            territoryName = "Drawing & Story",
            subtitle = "Refine drawing hierarchy, diagrams, models, boards, and jury narrative.",
            totalTargetCards = 15,
            editorialNote = "Preserves both Card 10 and Card 12 model studies."
        ),
        DesignDeck(
            id = 6,
            title = "Technical Translation",
            territoryName = "Tectonics & Craft",
            subtitle = "Translate concept into structure, envelope, systems, details, and cost.",
            totalTargetCards = 15,
            editorialNote = "Canonical numbering 11 and 12 preserved."
        ),
        DesignDeck(
            id = 7,
            title = "Design Leadership",
            territoryName = "Practice & Agency",
            subtitle = "Lead clients, consultants, site reviews, budgets, and studio strategy.",
            totalTargetCards = 15,
            editorialNote = "Surfaces source alternate notes for Card 13 transparently."
        )
    )

    /**
     * Exact 7-day rotating master artist collection:
     * Rembrandt -> J. M. W. Turner -> Caravaggio -> Vincent van Gogh -> Claude Monet -> Edgar Degas -> Wassily Kandinsky
     */
    val masterArtists: List<MasterArtist> = listOf(
        MasterArtist(
            id = "rembrandt",
            name = "Rembrandt",
            era = "1606–1669 · Chiaroscuro & Threshold Light",
            spatialPrinciple = "Carve space out of deep tone so light defines focal hierarchy.",
            artworks = listOf(
                ArtistArtwork(
                    id = "rembrandt_night_watch",
                    title = "The Night Watch (Compositional Study)",
                    yearAndMedium = "1642 · Oil on canvas",
                    compositionFocus = "Diagonal movement emerging from an arched dark portal into selective daylight.",
                    studyPrompt = "Block the deep arch frame and highlight two focal clusters in 15 minutes.",
                    archetypeKey = "rembrandt_arch"
                ),
                ArtistArtwork(
                    id = "rembrandt_two_circles",
                    title = "Self-Portrait with Two Circles",
                    yearAndMedium = "c. 1665 · Oil on canvas",
                    compositionFocus = "Triangular mass anchored beneath quiet geometric arcs on the wall plane.",
                    studyPrompt = "Study how two faint background arcs stabilize an asymmetrical silhouette.",
                    archetypeKey = "rembrandt_circles"
                ),
                ArtistArtwork(
                    id = "rembrandt_storm_galilee",
                    title = "The Storm on the Sea of Galilee",
                    yearAndMedium = "1633 · Oil on canvas",
                    compositionFocus = "Stark diagonal mast splitting a luminous corner against heavy shadow.",
                    studyPrompt = "Sketch the single primary diagonal axis and balance dark vs. lit quadrant mass.",
                    archetypeKey = "rembrandt_diagonal"
                ),
                ArtistArtwork(
                    id = "rembrandt_three_trees",
                    title = "The Three Trees",
                    yearAndMedium = "1643 · Etching & drypoint",
                    compositionFocus = "Vertical foreground cluster anchoring a vast low-horizon sky.",
                    studyPrompt = "Compose a 1:4 ground-to-sky horizon with three weighted vertical masses.",
                    archetypeKey = "rembrandt_trees"
                )
            )
        ),
        MasterArtist(
            id = "turner",
            name = "J. M. W. Turner",
            era = "1775–1851 · Atmosphere & Luminous Horizon",
            spatialPrinciple = "Dissolve hard edges into atmospheric depth and radiating light.",
            artworks = listOf(
                ArtistArtwork(
                    id = "turner_temeraire",
                    title = "The Fighting Temeraire",
                    yearAndMedium = "1839 · Oil on canvas",
                    compositionFocus = "Quiet glowing sunset counterbalance against a ghostly receding vertical silhouette.",
                    studyPrompt = "Layer soft tonal washes around a warm horizon focus and quiet silhouette.",
                    archetypeKey = "turner_horizon"
                ),
                ArtistArtwork(
                    id = "turner_rain_steam",
                    title = "Rain, Steam and Speed",
                    yearAndMedium = "1844 · Oil on canvas",
                    compositionFocus = "Perspective viaduct sweeping diagonally from bright mist toward the viewer.",
                    studyPrompt = "Use one strong perspective wedge disappearing into atmospheric haze.",
                    archetypeKey = "turner_wedge"
                ),
                ArtistArtwork(
                    id = "turner_snow_storm",
                    title = "Snow Storm: Steam-Boat off a Harbour's Mouth",
                    yearAndMedium = "1842 · Oil on canvas",
                    compositionFocus = "Concentric vortex curving around a calm luminous center.",
                    studyPrompt = "Draw sweeping rotational arcs spiraling toward a central open pocket of light.",
                    archetypeKey = "turner_vortex"
                ),
                ArtistArtwork(
                    id = "turner_norham_castle",
                    title = "Norham Castle, Sunrise",
                    yearAndMedium = "c. 1845 · Oil on canvas",
                    compositionFocus = "Silhouette structure nearly dissolved by reflected morning light.",
                    studyPrompt = "Minimal study: suggest a building mass using only vertical reflection and light halo.",
                    archetypeKey = "turner_sunrise"
                )
            )
        ),
        MasterArtist(
            id = "caravaggio",
            name = "Caravaggio",
            era = "1571–1610 · Raking Beam & Stage Depth",
            spatialPrinciple = "Use a single directional shaft of light to organize gesture and enclosure.",
            artworks = listOf(
                ArtistArtwork(
                    id = "caravaggio_matthew",
                    title = "The Calling of Saint Matthew",
                    yearAndMedium = "1600 · Oil on canvas",
                    compositionFocus = "Oblique aperture beam slicing diagonally across a quiet rectangular wall.",
                    studyPrompt = "Frame an interior chamber with one sharp raking light beam crossing the threshold.",
                    archetypeKey = "caravaggio_beam"
                ),
                ArtistArtwork(
                    id = "caravaggio_emmaus",
                    title = "Supper at Emmaus",
                    yearAndMedium = "1601 · Oil on canvas",
                    compositionFocus = "Foreshortened foreground anchor pulling the viewer into a shallow room.",
                    studyPrompt = "Explore foreshortened foreground-to-background depth within a tight frame.",
                    archetypeKey = "caravaggio_table"
                ),
                ArtistArtwork(
                    id = "caravaggio_narcissus",
                    title = "Narcissus",
                    yearAndMedium = "c. 1598 · Oil on canvas",
                    compositionFocus = "Closed vertical loop formed by subject and darkened water reflection.",
                    studyPrompt = "Draw a mirrored upper-and-lower composition anchored along a dark datum.",
                    archetypeKey = "caravaggio_mirror"
                )
            )
        ),
        MasterArtist(
            id = "vangogh",
            name = "Vincent van Gogh",
            era = "1853–1890 · Directional Stroke & Rhythm",
            spatialPrinciple = "Turn directional linework into structural energy and spatial flow.",
            artworks = listOf(
                ArtistArtwork(
                    id = "vangogh_starry_night",
                    title = "The Starry Night",
                    yearAndMedium = "1889 · Oil on canvas",
                    compositionFocus = "Vertical dark spire anchoring flowing horizontal currents across the upper field.",
                    studyPrompt = "Contrast one grounded vertical mass against rhythmic directional flow lines.",
                    archetypeKey = "vangogh_swirl"
                ),
                ArtistArtwork(
                    id = "vangogh_wheatfield",
                    title = "Wheatfield with Crows",
                    yearAndMedium = "1890 · Oil on canvas",
                    compositionFocus = "Three diverging circulation paths splitting a low-horizon landscape.",
                    studyPrompt = "Compose diverging pathways radiating from the foreground edge toward a wide horizon.",
                    archetypeKey = "vangogh_paths"
                ),
                ArtistArtwork(
                    id = "vangogh_cafe_terrace",
                    title = "Café Terrace at Night",
                    yearAndMedium = "1888 · Oil on canvas",
                    compositionFocus = "Warm illuminated corner canopy pulling receding nocturnal street perspective.",
                    studyPrompt = "Contrast a warm sheltered corner lantern against deep evening street walls.",
                    archetypeKey = "vangogh_terrace"
                )
            )
        ),
        MasterArtist(
            id = "monet",
            name = "Claude Monet",
            era = "1840–1926 · Horizon, Reflection & Facade Light",
            spatialPrinciple = "Study how surfaces register changing daylight without heavy outlines.",
            artworks = listOf(
                ArtistArtwork(
                    id = "monet_sunrise",
                    title = "Impression, Sunrise",
                    yearAndMedium = "1872 · Oil on canvas",
                    compositionFocus = "Soft horizon seam, crisp solar disk, and broken vertical reflections.",
                    studyPrompt = "Establish a calm water datum with staggered horizontal strokes and one focal point.",
                    archetypeKey = "monet_sunrise"
                ),
                ArtistArtwork(
                    id = "monet_water_lilies",
                    title = "Water Lilies (Nymphéas)",
                    yearAndMedium = "1916 · Oil on canvas",
                    compositionFocus = "Horizonless horizontal field organized purely by drifting cluster rhythm.",
                    studyPrompt = "Compose a plan-like water field using floating clusters and negative-space channels.",
                    archetypeKey = "monet_lilies"
                ),
                ArtistArtwork(
                    id = "monet_rouen",
                    title = "Rouen Cathedral (Sunlight Study)",
                    yearAndMedium = "1894 · Oil on canvas",
                    compositionFocus = "Cropped stone facade read as faceted light pockets and recessed shadow.",
                    studyPrompt = "Crop tightly onto a building facade and map deep shadow reveals vs. sunlit ribs.",
                    archetypeKey = "monet_facade"
                )
            )
        ),
        MasterArtist(
            id = "degas",
            name = "Edgar Degas",
            era = "1834–1917 · Asymmetric Framing & Stage Perspective",
            spatialPrinciple = "Use cropped edges and diagonal floor lines to create spatial tension.",
            artworks = listOf(
                ArtistArtwork(
                    id = "degas_dance_class",
                    title = "The Dance Class",
                    yearAndMedium = "1874 · Oil on canvas",
                    compositionFocus = "Strong diagonal floorboard lines leading to an off-center mirror opening.",
                    studyPrompt = "Use angled floor perspective lines and keep the main void off-center.",
                    archetypeKey = "degas_floor"
                ),
                ArtistArtwork(
                    id = "degas_absinthe",
                    title = "L'Absinthe",
                    yearAndMedium = "1876 · Oil on canvas",
                    compositionFocus = "Zigzag diagonal cafe tables creating deliberate stillness and separation.",
                    studyPrompt = "Organize foreground tables as stepped diagonal planes framing a quiet corner.",
                    archetypeKey = "degas_zigzag"
                ),
                ArtistArtwork(
                    id = "degas_rehearsal",
                    title = "Ballet Rehearsal on Stage",
                    yearAndMedium = "1874 · Oil on canvas",
                    compositionFocus = "Layered stage wings creating rhythmic threshold depth from the side.",
                    studyPrompt = "Sketch an interior sequence framed through cropped vertical wing partitions.",
                    archetypeKey = "degas_wings"
                )
            )
        ),
        MasterArtist(
            id = "kandinsky",
            name = "Wassily Kandinsky",
            era = "1866–1944 · Geometric Counterpoint & Equilibrium",
            spatialPrinciple = "Balance points, lines, and planes through tension and open negative space.",
            artworks = listOf(
                ArtistArtwork(
                    id = "kandinsky_comp8",
                    title = "Composition VIII",
                    yearAndMedium = "1923 · Oil on canvas",
                    compositionFocus = "Crisp intersecting diagonals balanced by one dominant dark-ringed circle.",
                    studyPrompt = "Balance thin directional axes against one weighted anchor and open paper field.",
                    archetypeKey = "kandinsky_comp8"
                ),
                ArtistArtwork(
                    id = "kandinsky_yrb",
                    title = "Yellow-Red-Blue",
                    yearAndMedium = "1925 · Oil on canvas",
                    compositionFocus = "Bipolar tension between crisp rectilinear geometry and fluid curving mass.",
                    studyPrompt = "Pair an orthogonal grid zone on the left with a softer curvilinear zone on the right.",
                    archetypeKey = "kandinsky_bipolar"
                ),
                ArtistArtwork(
                    id = "kandinsky_circles",
                    title = "Circles in a Circle",
                    yearAndMedium = "1923 · Oil on canvas",
                    compositionFocus = "Overlapping focal rings held in equilibrium inside one boundary ring.",
                    studyPrompt = "Arrange nested programmatic bubbles inside a single site circle crossed by two axes.",
                    archetypeKey = "kandinsky_circles"
                )
            )
        )
    )

    fun activeArtistWeek(journeyDayNumber: Int): ActiveArtistWeek {
        val safeDay = journeyDayNumber.coerceAtLeast(1)
        val zeroBasedDay = safeDay - 1
        val weekIndex = zeroBasedDay / 7
        val dayInWeek = (zeroBasedDay % 7) + 1
        val artist = masterArtists[weekIndex % masterArtists.size]
        val artwork = artist.artworks[zeroBasedDay % artist.artworks.size]
        return ActiveArtistWeek(
            artist = artist,
            artwork = artwork,
            weekNumber = weekIndex + 1,
            dayInWeek = dayInWeek
        )
    }

    // Legacy compatibility helper derived from the active rotation
    val compositionStudies: List<CompositionStudy> = masterArtists.flatMap { artist ->
        artist.artworks.map { art ->
            CompositionStudy(
                id = art.id,
                practitioner = artist.name,
                role = artist.era,
                title = art.title,
                observationCue = art.compositionFocus,
                studyPrompt = art.studyPrompt,
                drawableKey = art.archetypeKey
            )
        }
    }

    val influenceProfiles: List<InfluenceProfile> = listOf(
        InfluenceProfile(
            id = "inf_zumthor",
            name = "Peter Zumthor",
            discipline = "Architect · Graubünden",
            eraOrPlace = "1943–Present · Switzerland",
            keyWork = "Therme Vals, Kunsthaus Bregenz, Bruder Klaus Field Chapel",
            coreIdea = "Architecture begins with sensory memory—the sound of stone underfoot, thermal warmth, and light touching raw material.",
            practiceTakeaway = "Before drawing a plan, write a 5-line sensory score for temperature, acoustics, and natural light.",
            recommendedReading = "Atmospheres & Thinking Architecture"
        ),
        InfluenceProfile(
            id = "inf_sanaa",
            name = "Kazuyo Sejima & Ryue Nishizawa (SANAA)",
            discipline = "Architects · Tokyo",
            eraOrPlace = "1995–Present · Japan",
            keyWork = "Rolex Learning Center, 21st Century Museum of Contemporary Art Kanazawa",
            coreIdea = "Dissolve rigid boundaries between inside and outside using ultra-slender structure and fluid communal fields.",
            practiceTakeaway = "Test removing 50% of interior partitions in your next concept to let daylight and sightlines organize space.",
            recommendedReading = "SANAA: Houses & Public Buildings"
        ),
        InfluenceProfile(
            id = "inf_kahn",
            name = "Louis I. Kahn",
            discipline = "Architect · Philadelphia",
            eraOrPlace = "1901–1974 · USA / Bangladesh",
            keyWork = "Salk Institute, Kimbell Art Museum, National Assembly Building Dhaka",
            coreIdea = "Served vs. servant spaces, silence and light, and asking brick or concrete what it wants to be.",
            practiceTakeaway = "Color-code served rooms and servant cores separately on every analytical diagram.",
            recommendedReading = "Louis Kahn: Silence and Light"
        ),
        InfluenceProfile(
            id = "inf_correa",
            name = "Charles Correa",
            discipline = "Architect & Urbanist · Mumbai",
            eraOrPlace = "1930–2015 · India",
            keyWork = "Sabarmati Ashram, Kanchanjunga Apartments, Jawahar Kala Kendra",
            coreIdea = "Open-to-sky space as a climatic and spiritual generator rooted in regional vernacular and cosmology.",
            practiceTakeaway = "Design the unbuilt courtyard and breeze corridor before designing the enclosed rooms.",
            recommendedReading = "A Place in the Shade"
        ),
        InfluenceProfile(
            id = "inf_pallasmaa",
            name = "Juhani Pallasmaa",
            discipline = "Architect & Theorist · Helsinki",
            eraOrPlace = "1936–Present · Finland",
            keyWork = "The Eyes of the Skin, The Thinking Hand",
            coreIdea = "Hand drawing engages tactile embodied cognition that screen clicking alone cannot replicate.",
            practiceTakeaway = "Use your daily 15-minute Composition sketch to think with your hand before moving into CAD/BIM.",
            recommendedReading = "The Eyes of the Skin"
        ),
        InfluenceProfile(
            id = "inf_chillida",
            name = "Eduardo Chillida",
            discipline = "Sculptor · Basque Country",
            eraOrPlace = "1924–2002 · Spain",
            keyWork = "Comb of the Wind, Elogio del Horizonte",
            coreIdea = "Void is not empty nothingness—void is carved by heavy stone, forged iron, and coastal wind.",
            practiceTakeaway = "Model negative space first with solid blocks of shadow and carved courtyard volumes.",
            recommendedReading = "Chillida: Writings & Spatial Poetics"
        ),
        InfluenceProfile(
            id = "inf_calvino",
            name = "Italo Calvino",
            discipline = "Writer · Literary Spatialist",
            eraOrPlace = "1923–1985 · Italy",
            keyWork = "Invisible Cities, Six Memos for the Next Millennium",
            coreIdea = "Cities are built of desires, memories, exchanges, and hidden geometric networks rather than stones alone.",
            practiceTakeaway = "Draft a half-page narrative about a single inhabitant's ritual before naming spaces on a board.",
            recommendedReading = "Invisible Cities"
        )
    )
}
