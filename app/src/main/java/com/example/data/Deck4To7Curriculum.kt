package com.example.data

import com.example.model.CardSourceFlag
import com.example.model.ChallengeCard
import com.example.model.SeasonVariation

object Deck4To7Curriculum {

    val deck4Cards: List<ChallengeCard> = listOf(
        card4(1, "Bus Shelter", "₹5 Lakhs Budget Cap", "Deliver maximum weather comfort and dignity inside a strict ₹5 Lakhs construction cap.", "Economize structure, joinery, and zero-waste modular fabrication.", "Design a public transit shelter for 12 waiting commuters using off-the-shelf structural profiles, zero wet finishes, and passive rain/sun shelter.", "1 Cost-Conscious Plan + 1 Modular Joinery Section + Material Bill", listOf("Cost Discipline", "Modular Craft"), 3, "60–90 min", 80, listOf(
            SeasonVariation(1, "S1 · ₹5 Lakhs Cap", "Single standardized steel & polycarbonate modular kit."),
            SeasonVariation(2, "S2 · Bamboo & Thatch", "Local community craft build under ₹3 Lakhs."),
            SeasonVariation(3, "S3 · Monsoon Surge", "High-wind splash protection + solar flood-bench."),
            SeasonVariation(4, "S4 · Heritage Old City", "Reversible brass/stone-look infill in tight street."),
            SeasonVariation(5, "S5 · Smart Micro-Hub", "Integrated cycle rack + shaded solar canopy.")
        )),
        card4(2, "Community Kitchen", "Hot–Humid Climate", "Maintain thermal comfort around cooking heat without mechanical air conditioning.", "Use stack ventilation, shaded heat chimneys, and cool courtyard edges.", "Design a neighborhood kitchen & dining hall where steam escapes rapidly at roof ridge while cross-breezes cool seated diners.", "1 Passive Airflow Section + 1 Kitchen/Dining Plan", listOf("Climatic Physics", "Passive Cooling"), 3, "75–90 min", 80, listOf(
            SeasonVariation(1, "S1 · Hot-Humid Coast", "Elevated louvred ridge + double-skin shade screen."),
            SeasonVariation(2, "S2 · Arid Courtyard", "Evaporative wind-catcher + thick earth walls."),
            SeasonVariation(3, "S3 · Cold Mountain", "Thermal hearth core + south sunspace heat bank."),
            SeasonVariation(4, "S4 · Urban Alley", "Vertical solar chimney on tight party-wall lot."),
            SeasonVariation(5, "S5 · Flood-Prone Delta", "Amphibious raised plinth + breathable bamboo shell.")
        )),
        card4(3, "Street Library", "4m × 20m Urban Plot", "Bring deep daylight and serene hierarchy into an extreme narrow infill slot.", "Overcome dark tunnel syndrome on a tight 4-meter frontage between solid party walls.", "Design a beloved neighborhood reading room and workshop on a 4m × 20m urban lot using split levels, lightwells, and vertical bookshelves.", "1 Longitudinal Daylight Section + 3 Level Plans", listOf("Infill Geometry", "Vertical Daylight"), 4, "90 min", 90, listOf(
            SeasonVariation(1, "S1 · 4m × 20m Slot", "Double lightwell shafts pulling zenithal sun downward."),
            SeasonVariation(2, "S2 · 3m Micro-Alley", "Cantilevered reading bay projecting over shared lane."),
            SeasonVariation(3, "S3 · Corner Wedge", "Triangular glass prow inviting sidewalk passersby."),
            SeasonVariation(4, "S4 · Rooftop Parasite", "Lightweight timber pavilion perched atop existing roof."),
            SeasonVariation(5, "S5 · Under-Flyover", "Acoustic shelter oasis carved beneath urban viaduct.")
        )),
        card4(4, "Public Pavilion", "One Primary Material", "Express structural grace and rich texture using a single dominant building material.", "Push one material—brick, timber, rammed earth, or raw steel—to its expressive limit.", "Create a 120 sqm seasonal gathering pavilion where walls, roof filter, and seating arise coherently from one tectonic material system.", "1 Monomaterial Tectonic Detail + 1 Elevation + Plan", listOf("Material Mastery", "Structural Expression"), 4, "90 min", 90, listOf(
            SeasonVariation(1, "S1 · Hand-Molded Brick", "Perforated jali vaults & corbelled arches."),
            SeasonVariation(2, "S2 · Cross-Laminated Timber", "Interlocking dry-jointed portal ribs."),
            SeasonVariation(3, "S3 · Rammed Earth", "Sculpted acoustic monoliths with sheltered timber cap."),
            SeasonVariation(4, "S4 · Folded Corten Steel", "Self-supporting origami weathering canopy."),
            SeasonVariation(5, "S5 · Reclaimed Salvage", "Upcycled shuttering doors & salvaged rafters.")
        )),
        card4(5, "Pedestrian Bridge", "One Structural System", "Span a 35-meter urban river or ravine using one pure legible structural principle.", "Eliminate ornament so load path, tension, and compression read unmistakably.", "Design a 35m pedestrian crossing where structure itself forms safety balustrade, shaded rest alcove, and celebratory river threshold.", "1 Structural Load-Path Elevation + 1 Mid-Span Cross Section", listOf("Structural Clarity", "Span Engineering"), 4, "90–105 min", 100, listOf(
            SeasonVariation(1, "S1 · Vierendeel Timber Truss", "Occupied habitable bridge truss framing river views."),
            SeasonVariation(2, "S2 · Tension Ribbon", "Low-slung stressed steel ribbon anchored into rock."),
            SeasonVariation(3, "S3 · Masonry Arch", "Stepped brick/stone compression arch over canal."),
            SeasonVariation(4, "S4 · Cable-Stayed Spine", "Asymmetric single mast + cantilevered lookout deck."),
            SeasonVariation(5, "S5 · Reciprocal Bamboo Grid", "Interwoven rapid-assembly crossing after floods.")
        )),
        card4(6, "Neighbourhood Health Clinic", "Universal Accessibility", "Design zero-barrier circulation and sensory clarity for elderly, mobility-aid, visually impaired, and pediatric patients.", "Make universal design invisible, generous, and dignified rather than tacked-on ramps.", "Organize a primary care clinic with intuitive gentle-slope entry ramps, tactile floor cues, acoustic calm, and barrier-free consultation suites.", "1 Barrier-Free Circulation Plan + 1 Ramp/Threshold Section", listOf("Universal Design", "Empathetic Planning"), 4, "90–105 min", 90, listOf(
            SeasonVariation(1, "S1 · Universal Mobility", "1:15 seamless landscape ramp + 1.8m turning courts."),
            SeasonVariation(2, "S2 · Low-Vision Wayfinding", "High-contrast material edges + acoustic echo zones."),
            SeasonVariation(3, "S3 · Neurodivergent Calm", "Soft diffused northern glare + quiet decompression alcoves."),
            SeasonVariation(4, "S4 · Maternal & Pediatric", "Safe enclosed garden + stroller-friendly wide porches."),
            SeasonVariation(5, "S5 · Elder Day-Care", "Continuous handrail furniture + shaded rest benches every 8m.")
        )),
        card4(7, "Primary School Classroom", "Code & Life Safety", "Achieve joyous child-scale openness while satisfying strict fire egress, structural bay, and safety codes.", "Turn regulatory rules (two exits, corridor width, sill heights, natural ventilation area) into spatial richness.", "Design a 4-classroom learning cluster that exceeds life-safety egress, daylighting ratios, and child-safe balcony clearances effortlessly.", "1 Code-Compliant Cluster Plan + 1 Egress/Safety Section", listOf("Code Translation", "Life Safety"), 4, "90–105 min", 90, listOf(
            SeasonVariation(1, "S1 · Dual-Egress Veranda", "Covered open-air social spine acting as fire-safe exit."),
            SeasonVariation(2, "S2 · Seismic Resilience", "Ductile timber-steel bracing celebrating geometry."),
            SeasonVariation(3, "S3 · Safe Play Roof", "Stepped planter parapets meeting fall-safety rules."),
            SeasonVariation(4, "S4 · Acoustic Isolation", "Buffer coat-cloak Alcoves shielding quiet lessons."),
            SeasonVariation(5, "S5 · Pandemic-Ready Air", "High-volume operable clerestories with cross-flow.")
        )),
        card4(8, "Street Market", "Max 30 Days Construction", "Deploy a vibrant permanent-quality public market canopy fabricated and erected in under 30 days.", "Master dry bolted connections, lightweight foundations, and rapid site assembly.", "Design a 24-stall covered neighborhood market using pre-cut modular trusses, rainwater gutters, and fold-up night security shutters.", "1 Rapid Assembly Sequence + 1 Bolted Canopy Section", listOf("Constructability", "Rapid Assembly"), 5, "105–120 min", 100, listOf(
            SeasonVariation(1, "S1 · 30-Day Bolt Kit", "Shop-welded steel umbrellas erected in 4 weeks."),
            SeasonVariation(2, "S2 · 14-Day Scaffolding", "Reusable modular pipe-grid transformed into market hall."),
            SeasonVariation(3, "S3 · 7-Day Disaster Pop-Up", "Container cores + tensioned sail shade canopies."),
            SeasonVariation(4, "S4 · Weekend Community Build", "Light-gauge timber cassettes lifted by hand."),
            SeasonVariation(5, "S5 · Seasonal Night Bazaar", "Retractable lantern gantries transforming existing street.")
        )),
        card4(9, "Housing Cluster", "Long-Term Sustainability", "Design 12 family homes engineered for 50-year zero-carbon adaptability, rainwater reuse, and passive comfort.", "Integrate solar, greywater wetlands, breathable envelopes, and future expansion rooms cleanly.", "Plan a 12-unit low-rise courtyard cluster where every dwelling gains cross-ventilation, solar orientation, and incremental room expansion.", "1 Cluster Sustainability Diagram + 1 Net-Zero Dwelling Section", listOf("Ecological Housing", "Lifecycle Design"), 5, "120 min", 100, listOf(
            SeasonVariation(1, "S1 · Incremental Growth", "Expandable veranda bays for growing multi-gen families."),
            SeasonVariation(2, "S2 · Water-Positive Loop", "Central reed-bed bioswale & rooftop cistern towers."),
            SeasonVariation(3, "S3 · Carbon-Negative Bio", "Hempcrete/straw-bale infill + FSC timber frame."),
            SeasonVariation(4, "S4 · Zero-Energy Microgrid", "Shared solar pergola roof + phase-change thermal floor."),
            SeasonVariation(5, "S5 · Aging-in-Place Co-Op", "Convertible ground suite + shared elder garden court.")
        )),
        card4(10, "Emergency Relief Shelter", "Balance Every Constraint", "Synthesize ultra-low cost, harsh climate, 7-day assembly, dignity, and universal access in one lifeline prototype.", "Resolve real humanitarian tensions where cost, speed, safety, and human warmth collide.", "Design a post-disaster family transitional home deployable in 48 hours by 3 people, expandable into a permanent courtyard dwelling over 2 years.", "1 Full Constraint Matrix + Assembly Steps + Dignity Section", listOf("Constraint Synthesis", "Humanitarian Design"), 5, "2–3 Hours", 120, listOf(
            SeasonVariation(1, "S1 · Rapid Earthquake Pod", "Flat-pack insulated panels + anchor-free footing."),
            SeasonVariation(2, "S2 · Cyclone Sanctuary", "Aerodynamic hip roof + elevated storm-surge stilts."),
            SeasonVariation(3, "S3 · Arid Displacement Camp", "Shaded thermal double-roof + dignified family vestibule."),
            SeasonVariation(4, "S4 · Winter Relief Unit", "High-R modular cassette + safe micro-stove flue."),
            SeasonVariation(5, "S5 · Seed-to-Home Frame", "Durable permanent timber core filled in by residents.")
        ))
    )

    val deck5Cards: List<ChallengeCard> = listOf(
        card5(1, "Graphic Hierarchy", "Visual Clarity", "Direct a viewer's eye cleanly across complex drawings using 3 distinct line weights and tonal contrast.", "Eliminate muddy uniform drawings where background grids overpower design intent.", "Redraw one building plan/section using strict Primary (cut), Secondary (projection), and Tertiary (annotation/grid) pen weights.", "1 Three-Weight Line Hierarchy Sheet", listOf("Line Weight", "Drawing Readability"), 2, "45–60 min", 80),
        card5(2, "Diagram Thinking", "Abstract Persuasion", "Distill complex site forces, program, or sunlight into an instant 3-second visual diagram.", "Say more with 5 strokes than 500 words of caption.", "Create a 4-diagram strip explaining Site Context, Massing Evolution, Daylight/Wind, and Circulation for any studio project.", "4-Step Analytical Diagram Strip", listOf("Diagramming", "Visual Synthesis"), 3, "60 min", 90),
        card5(3, "Process Storytelling", "Narrative Arc", "Show the evolution from messy first intuition to resolved architecture honestly and persuasively.", "Make the journey from site flaw -> hypothesis -> failed test -> breakthrough legible.", "Sequence 6 thumbnails telling the design evolution of one project without relying on long paragraphs.", "1 Visual Process Storyboard", listOf("Design Narrative", "Iteration Clarity"), 3, "60 min", 90),
        card5(4, "Exploded Systems", "Tectonic Anatomy", "Unpack roof, facade, structure, circulation, and landscape into a crisp exploded axonometric.", "Communicate how architectural layers interlock vertically.", "Draw an exploded 5-layer axonometric separating site plinth, structural grid, core, envelope skin, and roof canopy.", "1 Exploded 5-Layer Axonometric", listOf("Axonometric Drawing", "Systems Clarity"), 4, "75–90 min", 100),
        card5(5, "Presentation Board Design", "Sheet Composition", "Organize hero image, drawings, diagrams, and negative white space into a museum-grade competition board.", "Kill overcrowded collages with disciplined grid columns and visual breathing room.", "Design an A1/A0 horizontal or vertical sheet layout grid balancing one anchor hero view against clean supporting diagrams.", "1 Composed Architectural Board Layout", listOf("Editorial Grid", "Sheet Composition"), 4, "75–90 min", 100),
        card5(6, "Typography & Annotation", "Editorial Discipline", "Pair restrained architectural titles, crisp callouts, and human-scale scales bars without visual clutter.", "Treat drawing labels as part of the drawing architecture itself.", "Create a typographic spec + annotated detail section using a disciplined 2-font hierarchy and clean leader lines.", "1 Annotated Architectural Section Sheet", listOf("Typography", "Callout Precision"), 3, "60 min", 90),
        card5(7, "Colour & Visual Hierarchy", "Controlled Palette", "Use monochrome linework punctuated by 1 intentional accent hue to spotlight spatial concepts.", "Stop rainbow gradients; guide attention with disciplined restraint.", "Re-style a multi-drawing sheet using warm charcoal/paper tones plus 1 decisive terracotta or sage concept accent.", "1 Restrained Palette Re-Work Sheet", listOf("Color Restraint", "Focal Contrast"), 3, "60 min", 90),
        card5(8, "Portfolio Layout", "Curatorial Pacing", "Sequence spreads across an architectural portfolio like an exhibition—pacing scale, rhythm, and white space.", "Hook reviewers in 15 seconds while rewarding 5-minute deep reading.", "Design a 4-spread mini-portfolio template featuring cover title spread, context spread, tectonic section spread, and reflection.", "4-Spread Curated Portfolio Sequence", listOf("Editorial Pacing", "Portfolio Craft"), 4, "90 min", 100),
        card5(9, "Architectural Photography", "Framing & Light", "Capture scale, shadow, material grain, and human presence in physical models or built spaces.", "Use one-point perspective, golden-hour raking light, and uncluttered foreground framing.", "Photograph an existing building or physical study model using 3 disciplined compositions (approach, threshold detail, interior light).", "3 Curated Architectural Photographs + Lighting Notes", listOf("Visual Framing", "Light Observation"), 4, "60–90 min", 100),
        card5(10, "Physical Model Communication", "Tactile Argument", "Choose cardboard, basswood, cork, or plaster specifically to express mass, void, or structural lightness.", "Use physical models to test ideas, not just decorate final juries.", "Build and photograph a quick conceptual study model (1:200 or 1:100) contrasting solid carved mass against slender roof planes.", "Study Model Photos + Material Thesis Note", listOf("Tactile Modeling", "Spatial Testing"), 4, "90–120 min", 110, auditNote = "Source commentary notes conceptual similarity between Card 10 and Card 12; Card 10 focuses on tactile conceptual testing."),
        card5(11, "Architectural Rendering", "Atmosphere Over Realism", "Craft atmospheric perspectives that convey mood, season, and life rather than sterile glossy CGI.", "Use depth haze, warm interior glow, human scale, and believable sky.", "Compose 1 atmospheric interior or dusk perspective focusing on material warmth, daylight contrast, and inhabited silence.", "1 Atmospheric Perspective Image + Mood Study", listOf("Atmosphere", "Visual Mood"), 4, "90–120 min", 110),
        card5(12, "Physical Model Presentation", "Sectional Craft", "Construct a cleanly lit sectional or detail model that reveals interior spatial sequence and daylight penetration.", "Cut cleanly through the threshold so jurors see inside the building's life.", "Build/photograph a cut-away sectional model demonstrating light entry, ceiling height shifts, and human scale silhouette.", "1 Lit Sectional Model Photograph Series", listOf("Sectional Craft", "Daylight Modeling"), 4, "90–120 min", 110, auditNote = "Preserved distinct from Card 10 per source curriculum; Card 12 focuses on polished sectional jury presentation."),
        card5(13, "Competition Board Design", "30-Second Hook", "Engineer an international competition board whose thesis reads clearly from across a noisy jury hall.", "Pair one unforgettable hero section/perspective with crystal-clear 3-step logic.", "Design a single competition-winning A1 sheet where title, hero image, parti, and section command immediate clarity.", "1 Jury-Hall-Readable Competition Board", listOf("Competition Strategy", "Visual Impact"), 5, "2 Hours", 120),
        card5(14, "Design Narrative", "Poetic Argument", "Write a razor-sharp 150-word architectural manifesto free of academic buzzwords.", "Replace empty jargon ('juxtaposition of ephemeral paradigms') with vivid spatial verbs.", "Draft a 150-word project statement + 5 crisp diagram titles explaining why a project belongs in its place.", "1 Manifesto Text + 5 Annotated Key Captions", listOf("Architectural Writing", "Conceptual Precision"), 5, "60–75 min", 120),
        card5(15, "Jury Presentation", "Live Persuasion", "Deliver a calm, structured 5-minute verbal + visual defense answering tough jury critiques gracefully.", "Lead with site problem -> spatial thesis -> section proof -> civic benefit.", "Script a 5-minute storyboard deck (6 slides/frames) plus written defenses for 3 challenging jury questions.", "6-Frame Jury Pitch Deck + Q&A Defense Script", listOf("Public Speaking", "Critical Defense"), 5, "2 Hours", 150)
    )

    val deck6Cards: List<ChallengeCard> = listOf(
        card6(1, "Structural Logic", "Load Path Clarity", "Trace gravity and lateral wind/seismic forces continuously from roof edge down to soil footings.", "Ensure every column, beam, brace, and shear wall sits in deliberate alignment.", "Overlay structural framing grids onto a studio plan; draw primary, secondary, and lateral stability load paths clearly.", "1 Structural Grid Overlay + Load-Path Section", listOf("Gravity & Lateral Flow", "Structural Alignment"), 3, "60–75 min", 90),
        card6(2, "Building Envelope", "Skin & Weathering", "Detail multi-layered wall/roof assemblies controlling rain, vapor diffusion, thermal bridging, and solar gain.", "Stop treating exterior walls as 200mm solid black hatches.", "Draw a 1:20 exterior wall section from parapet drip-edge down to foundation waterproofing membrane.", "1 Continuous 1:20 Thermal & Moisture Envelope Section", listOf("Thermal Envelope", "Waterproofing"), 3, "75 min", 90),
        card6(3, "Environmental Systems", "MEP Integration", "Route supply air, return shafts, chilled/solar piping, and greywater stacks seamlessly within structure.", "Prevent mechanical ducts from ruining clean soffits at construction stage.", "Map vertical service shafts, floor plenums, and fresh-air intake paths onto a multi-story building section.", "1 Integrated MEP Shaft & Plenum Section", listOf("MEP Coordination", "Passive/Active Balance"), 4, "75–90 min", 100),
        card6(4, "Accessibility & Life Safety", "Code Integration", "Verify travel distances, fire compartments, stairwell pressurization, and universal barrier-free compliance.", "Design life safety directly into spatial choreography from schematic stage.", "Audit a multi-level public building plan for egress paths, exit widths, refuge bays, and universal lift/ramp access.", "1 Redlined Life-Safety & Accessibility Plan", listOf("Fire Egress", "Code Compliance"), 4, "75–90 min", 100),
        card6(5, "Technical Integration", "Whole-Building Synthesis", "Harmonize structure, envelope, acoustics, and lighting in one coordinated ceiling-to-facade bay.", "Eliminate clashes between structural beams, curtain wall mullions, and recessed lights.", "Draw a 1:25 structural-facade-ceiling bay showing exact coordination between primary truss, acoustic soffit, and window mullion.", "1 Coordinated Facade-Ceiling Bay Detail", listOf("Cross-Discipline Synthesis", "Bay Coordination"), 4, "90 min", 110),
        card6(6, "Material Assembly", "Dry vs. Wet Tectonics", "Detail how dissimilar materials—concrete to timber, steel to glass, brick to stone—meet cleanly.", "Respect differential thermal expansion, capillary breaks, and fastener tolerances.", "Draw 3 critical material-transition details showing shadow reveals, flashings, and expansion joints.", "3 Material Junction Details (1:5 Scale)", listOf("Material Joinery", "Tolerance Craft"), 4, "90 min", 100),
        card6(7, "Architectural Detailing", "1:5 & 1:10 Craft", "Design custom stair handrails, pivot thresholds, skylight curbs, and timber louvers where hand meets building.", "Make tactile touchpoints express the larger architectural idea.", "Draw a 1:5 construction detail of an architectural threshold (cantilever eave, clerestory sill, or floating stair tread).", "2 Annotated 1:5 Construction Details", listOf("Detail Drafting", "Tectonic Poetics"), 5, "90–120 min", 120),
        card6(8, "Construction Sequencing", "How It Gets Built", "Sequence excavation, formwork, crane reach, pre-fab erection, and commissioning cleanly.", "Design things workers can safely hoist, brace, and weatherproof in real sequence.", "Create a 6-stage construction sequence storyboard from site piling through dry-in and interior fit-out.", "6-Stage Build Sequence Diagram", listOf("Build Sequence", "Site Logistics"), 4, "75–90 min", 110),
        card6(9, "Cost Awareness", "Smart Allocation", "Identify where 80% of construction cost hides and redirect savings toward high-impact spatial moves.", "Spend money on permanent structure and light; save on complex hidden geometries.", "Prepare a rough elemental cost-weight review (substructure, frame, envelope, MEP, finishes) plus 3 high-craft cost optimizations.", "1 Elemental Cost Breakdown + Value Strategy", listOf("Cost Literacy", "Smart Economics"), 4, "75–90 min", 110),
        card6(10, "Technical Coordination", "Clash Resolution", "Run an architectural clash-audit between structural depth, plumbing slopes, and facade anchors.", "Catch field headaches on paper before concrete is poured.", "Annotate 5 classic multidisciplinary clashes (beam vs. duct, drain slope vs. slab, curtain wall anchor vs. edge beam) and draw fixes.", "5-Point Clash Resolution Redline Sheet", listOf("BIM/CAD Coordination", "Interdisciplinary QC"), 4, "90 min", 120),
        card6(11, "Working Drawings", "Construction Documentation", "Draft unambiguous dimension strings, grid references, datum elevations, and detail callout tags.", "Produce drawings a site engineer can build without calling the studio every hour.", "Convert one schematic floor plan & section excerpt into a disciplined GFC-style dimensioned working drawing.", "1 Dimensioned Working Plan Excerpt + Callout Key", listOf("GFC Documentation", "Drafting Standards"), 4, "90–120 min", 120, auditNote = "Source commentary proposes swapping Cards 11 & 12; canonical numbering 11 (Working Drawings) is preserved."),
        card6(12, "Building Performance", "Energy, Light & Carbon", "Evaluate window-to-wall ratio, shading coefficient, daylight autonomy, and embodied carbon intensity.", "Validate environmental intuition with measurable physical performance checks.", "Calculate WWR, overhang shading geometry, and embodied-carbon material choices for a 4-facade building envelope.", "1 Envelope Performance Scorecard & Shading Section", listOf("Building Physics", "Carbon Accounting"), 4, "90 min", 110, auditNote = "Canonical Card 12 (Building Performance) preserved alongside swap suggestion."),
        card6(13, "Technical Review", "Peer QA Audit", "Audit an entire drawing set through the skeptical eyes of a senior technical director.", "Spot missing water barriers, unvented cavities, and unbuildable cantilevers ruthlessly.", "Use a 12-point technical QA checklist to redline an existing design package and propose corrective details.", "1 Redlined QA Audit Sheet + Fix Schedule", listOf("Quality Assurance", "Critical Inspection"), 5, "90–120 min", 120),
        card6(14, "Buildability Audit", "Site Reality Check", "Test transportation limits, standard sheet sizes, crane weights, and local labor craft realities.", "Bridge poetic studio drawings and muddy monsoon construction sites.", "Audit material module lengths (plywood, steel, glazing), truck access, and maintenance replacement access across a project.", "1 Buildability & Maintenance Matrix", listOf("Constructability", "Lifecycle Access"), 5, "105–120 min", 130),
        card6(15, "Integrated Technical Package", "Full Studio Dossier", "Assemble schematic design, structural frame, 1:20 wall section, 1:5 detail, and code sheet into one cohesive package.", "Prove that bold architectural vision and rigorous technical craft reinforce each other.", "Compile a mini technical dossier for one key building bay: grid plan, 1:20 wall section, 1:5 detail, MEP note, and spec table.", "1 Complete Integrated Technical Bay Package", listOf("Technical Mastery", "Full Dossier Synthesis"), 5, "2.5–3 Hours", 150)
    )

    val deck7Cards: List<ChallengeCard> = listOf(
        card7(1, "Client Discovery", "Uncover True Needs", "Translate vague client wishes ('modern, airy, impressive') into an actionable architectural brief.", "Ask diagnostic questions about daily rituals, budget limits, and 20-year goals before sketching.", "Run a simulated 10-question client discovery interview and synthesize a crisp 1-page Design Brief & Priority Matrix.", "1 Client Discovery Questionnaire + Synthesized Brief", listOf("Client Empathy", "Brief Writing"), 3, "60 min", 80),
        card7(2, "Design Defence", "Principled Persuasion", "Protect the core architectural concept when pressured toward cheap cosmetic dilution.", "Reframe design arguments around client value, daylight, maintenance savings, and civic pride.", "Write and storyboard a persuasive counter-proposal defending a key courtyard or material against premature cutting.", "1 Design Defense Brief + Cost-Value Argument", listOf("Persuasive Defense", "Value Framing"), 3, "60–75 min", 90),
        card7(3, "Stakeholder Mapping", "Aligning Interests", "Map municipality officers, neighbors, funders, users, and contractors cleanly before friction stalls approvals.", "Understand who holds approval power versus who lives in the space daily.", "Build a Power-vs-Impact stakeholder matrix for a civic community project with targeted engagement strategies.", "1 Stakeholder Matrix + Consultation Roadmap", listOf("Civic Diplomacy", "Stakeholder Strategy"), 3, "60 min", 90),
        card7(4, "Consultant Coordination", "Leading Specialists", "Direct structural, MEP, landscape, and acoustic engineers without losing architectural coherence.", "Speak each consultant's technical language while guarding the spatial experience.", "Draft a multidisciplinary kick-off agenda setting shared BIM/drawing tolerances, ceiling zones, and design non-negotiables.", "1 Consultant Coordination Protocol & Tolerance Matrix", listOf("Team Leadership", "Systems Stewardship"), 4, "75 min", 100),
        card7(5, "Decision Making Under Conflict", "High-Stakes Tradeoffs", "Resolve sudden clashes between budget crisis, code change, and tight opening deadlines cleanly.", "Lead calmly with structured 3-option decision memos rather than panic.", "Take a mid-project crisis (20% steel price spike + structural redesign); craft 3 viable options with cost, time, and spatial trade-offs.", "1 Executive Decision Memo (3-Option Matrix)", listOf("Crisis Judgment", "Tradeoff Clarity"), 4, "75–90 min", 110),
        card7(6, "Team Collaboration", "Studio Culture", "Delegate architectural packages clearly across junior designers, interns, and senior drafters without micromanaging.", "Create clarity of ownership, review milestones, and constructive critique tone.", "Structure a 4-person studio sprint workplan splitting site model, drawings, diagrams, and technical details with clear handoffs.", "1 Studio Delegation Plan & Critique Checklist", listOf("Studio Management", "Mentorship"), 4, "60–75 min", 100),
        card7(7, "Site Meeting Simulation", "Field Authority", "Handle contractor RFIs, flawed concrete pours, and undocumented site substitutions decisively on site.", "Document observations rigorously, maintain respect for tradespeople, and uphold specification intent.", "Respond to 4 realistic site inspection issues (honeycombed concrete, reversed waterproofing lap, substitute brick color, missing sleeve).", "1 Site Inspection Report + 4 Field Directives", listOf("Contract Administration", "Site Judgment"), 4, "75–90 min", 110),
        card7(8, "Time & Project Management", "Predictable Delivery", "Build a realistic RIBA/AIA-style milestone schedule from concept through tender with built-in QA buffers.", "Eliminate chronic last-minute studio all-nighters through milestone discipline.", "Create a 16-week architectural delivery Gantt/phase roadmap with client sign-off gates and review checkpoints.", "1 Phased Studio Schedule + Sign-Off Gate List", listOf("Scheduling", "Scope Control"), 4, "60–75 min", 100),
        card7(9, "Design Ethics", "Public Responsibility", "Navigate ecological harm, exploitative labor, greenwashing, and unsafe client shortcuts with integrity.", "Know where an architect's civic and safety oath overrides commercial convenience.", "Analyze 2 ethical dilemmas (displacement of informal housing vs. commission fee; unsafe fire exit request) and craft principled responses.", "1 Ethical Dilemma Analysis & Studio Charter", listOf("Architectural Ethics", "Civic Stewardship"), 4, "75 min", 110),
        card7(10, "Project Pitch", "Winning Commissions", "Pitch a studio vision to a skeptical board or jury with clarity, credibility, and poise.", "Blend emotional spatial storytelling with hard delivery feasibility.", "Structure a 7-slide competition/commission pitch showing understanding of place, thesis, precedents, budget control, and timeline.", "7-Slide Pitch Outline + Opening Script", listOf("Business Development", "Executive Pitching"), 5, "90 min", 120),
        card7(11, "Risk Assessment", "Foresight Register", "Anticipate monsoon delays, zoning variances, soil surprises, and scope creep before contracts are signed.", "Pair every design ambition with mitigation triggers.", "Draft a 10-item architectural Project Risk Register scoring probability, impact, owner, and proactive mitigation steps.", "10-Item Architectural Risk Register", listOf("Risk Mitigation", "Contract Foresight"), 4, "75 min", 110),
        card7(12, "Value Engineering", "Protect Soul, Cut Fat", "Reduce project cost by 15% without gutting spatial daylight, structure honesty, or dignity.", "Target invisible redundancy and complex formwork rather than cheapening human touchpoints.", "Take a sample over-budget building; cut 15% cleanly via roof span simplification and finish hierarchy while preserving spatial quality.", "1 Value Engineering Proposal (Before vs. After Savings)", listOf("Strategic Economics", "Craft Preservation"), 5, "90 min", 120),
        ChallengeCard(
            id = "deck7_13",
            deckId = 7,
            number = 13,
            title = "Consultant Review Meeting",
            tierLabel = "Practice Mastery",
            mission = "Lead a crisp multidisciplinary coordination review OR resolve active consultant/contractor conflicts cleanly.",
            objective = "Synthesize both source tracks: chairing a structured consultant coordination meeting and negotiating tough scope/fee/detail conflicts.",
            brief = "Source curriculum note: The uploaded PDF contains two competing versions for Card 13—'Consultant Review Meeting' (running formal technical coordination) and 'Revised Card 13 — Negotiation & Conflict Resolution' (de-escalating studio/client/contractor disputes). Both perspectives are preserved here.",
            checklist = listOf(
                "Track A (Consultant Review): Prepare agenda, drawing overlay check, and action log with owners/dates",
                "Track A: Resolve structural-MEP ceiling height collision during simulated live review",
                "Track B (Negotiation & Conflict): De-escalate a scope-creep or faulty-workmanship conflict using objective brief metrics",
                "Track B: Draft a win-win compromise protecting safety, design intent, and relationship trust",
                "Issue crisp written Minutes of Meeting (MoM) within 24 hours"
            ),
            requiredOutput = "1 Meeting Agenda + Action Log (Track A) + Conflict Resolution Memo (Track B)",
            skills = listOf("Coordination Leadership", "Conflict Negotiation", "Minutes Craft"),
            difficultyStars = 5,
            estimatedTime = "90 min",
            xpReward = 120,
            sourceFlag = CardSourceFlag.CONFLICT_FLAGGED,
            sourceAuditNote = "Conflict flagged in source PDF: includes both 'Card 13 — Consultant Review Meeting' and 'Revised Card 13 — Negotiation & Conflict Resolution'.",
            alternateTitle = "Revised Card 13 — Negotiation & Conflict Resolution",
            alternateChecklist = listOf(
                "Separate ego from architectural objective & code safety",
                "Diagnose root incentives of client, contractor, and consultant",
                "Formulate 2 principled settlement options preserving core intent"
            )
        ),
        card7(14, "Project Delivery Strategy", "Concept to Handover", "Select the right procurement route (Design-Bid-Build, Design-Build, EPC, CM) for project craft and risk profile.", "Align contract structure with architectural quality ambitions.", "Compare delivery strategies for a civic cultural center vs. a rapid clinic; define architect's scope across tender, submittals, and handover.", "1 Delivery Strategy Comparison + Handover Checklist", listOf("Procurement Strategy", "Practice Architecture"), 5, "90–105 min", 130),
        card7(15, "Architect's Reflection", "Personal Manifesto", "Articulate your emerging architectural ethos, values, creative voice, and 5-year deliberate practice path.", "Synthesize everything learned across all 7 Core Design Decks into your signature stance.", "Write your personal Architectural Manifesto reflecting on precedent, ideation, human reality, constraint, communication, craft, and leadership.", "1 Personal Architectural Manifesto + 5-Year Studio Roadmap", listOf("Self-Mastery", "Architectural Voice"), 5, "2 Hours", 150)
    )

    private fun card4(
        num: Int,
        title: String,
        constraint: String,
        mission: String,
        objective: String,
        brief: String,
        output: String,
        skills: List<String>,
        stars: Int,
        time: String,
        xp: Int,
        seasons: List<SeasonVariation>
    ) = ChallengeCard(
        id = "deck4_${num.toString().padStart(2, '0')}",
        deckId = 4,
        number = num,
        title = title,
        tierLabel = "Constraint Studio",
        mission = mission,
        objective = objective,
        brief = brief,
        checklist = listOf(
            "Lock in your selected Season variation (S1–S5) below before drafting",
            "State explicitly how the constraint ($constraint) generates the spatial idea",
            "Verify structural, climatic, and human dimensions inside the boundary",
            "Document trade-offs honestly on your submission sheet"
        ),
        requiredOutput = output,
        skills = skills,
        difficultyStars = stars,
        estimatedTime = time,
        xpReward = xp,
        designAmbition = "Turn severe physical or budgetary limits into unmistakable architectural poetry.",
        constraintLabel = constraint,
        seasonVariations = seasons
    )

    private fun card5(
        num: Int,
        title: String,
        tier: String,
        mission: String,
        objective: String,
        brief: String,
        output: String,
        skills: List<String>,
        stars: Int,
        time: String,
        xp: Int,
        auditNote: String? = null
    ) = ChallengeCard(
        id = "deck5_${num.toString().padStart(2, '0')}",
        deckId = 5,
        number = num,
        title = title,
        tierLabel = tier,
        mission = mission,
        objective = objective,
        brief = brief,
        checklist = listOf(
            "Establish clean focal hierarchy readable in under 5 seconds",
            "Use disciplined line weights, alignment grid, and uncluttered whitespace",
            "Verify human scale cues and directional clarity",
            "Inspect final composition at thumbnail size and full resolution"
        ),
        requiredOutput = output,
        skills = skills,
        difficultyStars = stars,
        estimatedTime = time,
        xpReward = xp,
        sourceFlag = if (auditNote != null) CardSourceFlag.EDITORIAL_NOTE else CardSourceFlag.COMPLETE,
        sourceAuditNote = auditNote
    )

    private fun card6(
        num: Int,
        title: String,
        tier: String,
        mission: String,
        objective: String,
        brief: String,
        output: String,
        skills: List<String>,
        stars: Int,
        time: String,
        xp: Int,
        auditNote: String? = null
    ) = ChallengeCard(
        id = "deck6_${num.toString().padStart(2, '0')}",
        deckId = 6,
        number = num,
        title = title,
        tierLabel = tier,
        mission = mission,
        objective = objective,
        brief = brief,
        checklist = listOf(
            "Trace load paths and weather/moisture barriers continuously without gaps",
            "Specify realistic material thicknesses, clearances, and structural depths",
            "Annotate all technical assemblies with scale bar and material callouts",
            "Verify safety, maintenance access, and constructability"
        ),
        requiredOutput = output,
        skills = skills,
        difficultyStars = stars,
        estimatedTime = time,
        xpReward = xp,
        sourceFlag = if (auditNote != null) CardSourceFlag.EDITORIAL_NOTE else CardSourceFlag.COMPLETE,
        sourceAuditNote = auditNote
    )

    private fun card7(
        num: Int,
        title: String,
        tier: String,
        mission: String,
        objective: String,
        brief: String,
        output: String,
        skills: List<String>,
        stars: Int,
        time: String,
        xp: Int
    ) = ChallengeCard(
        id = "deck7_${num.toString().padStart(2, '0')}",
        deckId = 7,
        number = num,
        title = title,
        tierLabel = tier,
        mission = mission,
        objective = objective,
        brief = brief,
        checklist = listOf(
            "Anchor leadership decisions in user dignity, safety, and architectural intent",
            "Structure clear written agreements, responsibilities, and measurable criteria",
            "Address cost, schedule, and stakeholder tensions transparently",
            "Produce concise, executive-ready documentation"
        ),
        requiredOutput = output,
        skills = skills,
        difficultyStars = stars,
        estimatedTime = time,
        xpReward = xp
    )
}
