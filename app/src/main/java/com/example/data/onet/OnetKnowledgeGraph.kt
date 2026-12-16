package com.example.data.onet

import com.example.model.ExchangeKind
import com.example.model.ExchangePost
import com.example.model.HdType
import com.example.model.UserProfile

enum class PursuitKind(val label: String) {
    OCCUPATION("Occupation"),
    BUSINESS("Business Venture"),
    CREATIVE("Creative Pursuit"),
    HOBBY("Craft & Hobby")
}

data class OnetNode(
    val code: String,
    val title: String,
    val domain: String,
    val pursuitKind: PursuitKind,
    val riasec: List<String>,
    val skills: List<String>,
    val abilities: List<String>,
    val connectedCodes: List<String>,
    val summary: String,
    val hdLensNotes: Map<HdType, String>,
    val starterIfThen: String
)

data class ResonanceMatch(
    val post: ExchangePost,
    val score: Int,
    val reasons: List<String>
)

object OnetKnowledgeGraph {
    val riasecTags = listOf(
        "Realistic",
        "Investigative",
        "Artistic",
        "Social",
        "Enterprising",
        "Conventional"
    )

    val nodes: List<OnetNode> = listOf(
        OnetNode(
            code = "11-9199.00",
            title = "Cooperative & Social Venture Founder",
            domain = "Business & Entrepreneurship",
            pursuitKind = PursuitKind.BUSINESS,
            riasec = listOf("Enterprising", "Social", "Investigative"),
            skills = listOf("Systems Evaluation", "Negotiation", "Resource Allocation", "Active Listening"),
            abilities = listOf("Oral Expression", "Problem Sensitivity", "Originality"),
            connectedCodes = listOf("13-1161.00", "27-1021.00", "25-9031.00"),
            summary = "Launch values-aligned ventures by pairing clear problem discovery with complementary co-builders.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Wait for an unmistakable sacral 'yes' from real customer conversations before scaling.",
                HdType.MANIFESTING_GENERATOR to "Prototype multiple micro-offers rapidly and keep only what retains your energy.",
                HdType.PROJECTOR to "Position yourself as the strategic architect invited in by energetic co-founders.",
                HdType.MANIFESTOR to "Initiate the founding charter boldly, then inform partners clearly so builders can sustain it.",
                HdType.REFLECTOR to "Take a full lunar cycle to sense market rhythm and team chemistry before incorporating."
            ),
            starterIfThen = "If I feel unsure what business to start, then I will test one 48-hour micro-offer with three real neighbors."
        ),
        OnetNode(
            code = "27-1021.00",
            title = "Commercial & Ecological Product Designer",
            domain = "Creative Design & Making",
            pursuitKind = PursuitKind.OCCUPATION,
            riasec = listOf("Artistic", "Investigative", "Realistic"),
            skills = listOf("Human-Centered Prototyping", "Material Sense", "Visual Storytelling", "Design Critique"),
            abilities = listOf("Visualization", "Fluency of Ideas", "Inductive Reasoning"),
            connectedCodes = listOf("11-9199.00", "51-7011.00", "15-1252.00"),
            summary = "Shape tactile goods, spatial tools, and sustainable objects from concept sketch to workshop prototype.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Hands-on making keeps your sacral motor lit; prototype early with physical mockups.",
                HdType.MANIFESTING_GENERATOR to "Blend digital CAD with physical craft sprints so variety fuels mastery.",
                HdType.PROJECTOR to "Guide design critiques and refine ergonomics where teams miss subtle friction.",
                HdType.MANIFESTOR to "Spark new form languages independently, then hand production specs to craftspeople.",
                HdType.REFLECTOR to "Notice how environments feel to inhabit and translate collective needs into calm design."
            ),
            starterIfThen = "If I catch myself over-researching aesthetics, then I will build one rough cardboard prototype in 20 minutes."
        ),
        OnetNode(
            code = "15-1252.00",
            title = "Human-Centered Software & Systems Crafter",
            domain = "Technology & Knowledge Tools",
            pursuitKind = PursuitKind.OCCUPATION,
            riasec = listOf("Investigative", "Artistic", "Conventional"),
            skills = listOf("Systems Analysis", "Complex Problem Solving", "Rapid Prototyping", "Documentation"),
            abilities = listOf("Deductive Reasoning", "Information Ordering", "Originality"),
            connectedCodes = listOf("27-1021.00", "13-1161.00", "25-9031.00"),
            summary = "Build humane digital tools, local-first networks, and community infrastructure that respect human attention.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Follow problems that pull your curiosity step-by-step into flow state.",
                HdType.MANIFESTING_GENERATOR to "Ship small interactive slices fast and refactor what proves alive.",
                HdType.PROJECTOR to "Excel at architecture, code review, and spotting systemic bottlenecks others miss.",
                HdType.MANIFESTOR to "Bootstrap greenfield prototypes and inform collaborators before changing shared APIs.",
                HdType.REFLECTOR to "Evaluate whether a technical system genuinely serves community wellbeing over time."
            ),
            starterIfThen = "If a technical architecture feels overwhelming, then I will pair-program a single vertical slice with a peer."
        ),
        OnetNode(
            code = "25-9031.00",
            title = "Learning Experience & Curriculum Designer",
            domain = "Education & Apprenticeships",
            pursuitKind = PursuitKind.OCCUPATION,
            riasec = listOf("Social", "Investigative", "Artistic"),
            skills = listOf("Learning Strategies", "Instructional Design", "Facilitation", "Skill Assessment"),
            abilities = listOf("Written Expression", "Category Flexibility", "Speech Clarity"),
            connectedCodes = listOf("11-9199.00", "21-1091.00", "27-3043.00"),
            summary = "Turn complex crafts and lived wisdom into participatory workshops, apprenticeships, and study circles.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Teach hands-on labs where you can demonstrate and respond to live learner questions.",
                HdType.MANIFESTING_GENERATOR to "Weave multimedia stories, tactile exercises, and short bursts of synthesis.",
                HdType.PROJECTOR to "Your natural gift for seeing how others learn shines in bespoke 1-on-1 mentorship.",
                HdType.MANIFESTOR to "Launch original learning cohorts and invite stewards to run ongoing sessions.",
                HdType.REFLECTOR to "Design reflective cohort rhythms that honor diverse pacing without burnout."
            ),
            starterIfThen = "If someone asks how I learned a skill, then I will write a 3-step micro-apprenticeship outline."
        ),
        OnetNode(
            code = "19-1031.00",
            title = "Regenerative Land & Urban Ecology Steward",
            domain = "Ecology & Cultivation",
            pursuitKind = PursuitKind.OCCUPATION,
            riasec = listOf("Realistic", "Investigative", "Social"),
            skills = listOf("Soil & Ecosystem Observation", "Resource Stewardship", "Community Coordination", "Field Mapping"),
            abilities = listOf("Spatial Orientation", "Problem Sensitivity", "Stamina"),
            connectedCodes = listOf("51-7011.00", "21-1091.00", "11-9199.00"),
            summary = "Restore neighborhood green spaces, food forests, and urban micro-ecosystems through collaborative workdays.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Grounded physical work in soil and water restores sacral vitality fast.",
                HdType.MANIFESTING_GENERATOR to "Combine field stewardship with seasonal workshops and tool-sharing.",
                HdType.PROJECTOR to "Map watershed patterns and guide volunteers toward high-leverage planting zones.",
                HdType.MANIFESTOR to "Kick off neighborhood permaculture guilds and clearly invite neighbors to co-tend.",
                HdType.REFLECTOR to "Track seasonal cycles across months to guide gentle, resilient land decisions."
            ),
            starterIfThen = "If I feel disconnected from screens, then I will spend 30 minutes observing and tending a local green bed."
        ),
        OnetNode(
            code = "51-7011.00",
            title = "Fine Woodworking & Studio Craft Apprentice",
            domain = "Craft & Tactile Making",
            pursuitKind = PursuitKind.HOBBY,
            riasec = listOf("Realistic", "Artistic"),
            skills = listOf("Precision Joinery", "Tool Maintenance", "Quality Control", "Patience Under Constraint"),
            abilities = listOf("Manual Dexterity", "Arm-Hand Steadiness", "Visualization"),
            connectedCodes = listOf("27-1021.00", "19-1031.00", "27-1013.00"),
            summary = "Cultivate patience, tactile mastery, and heirloom craft through shared workshop benches and apprenticeships.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Repetitive rhythmic planing and sanding bring deep sacral satisfaction.",
                HdType.MANIFESTING_GENERATOR to "Build modular furniture pieces you can reconfigure as your space evolves.",
                HdType.PROJECTOR to "Study joinery geometry deeply and apprentice beside master builders.",
                HdType.MANIFESTOR to "Design bold signature pieces and document your process for peers.",
                HdType.REFLECTOR to "Let timber grain and workshop atmosphere set an unhurried cadence."
            ),
            starterIfThen = "If I want to learn a tactile craft, then I will book two hours at a community woodshop this Saturday."
        ),
        OnetNode(
            code = "27-1013.00",
            title = "Collaborative Printmaker & Botanical Illustrator",
            domain = "Creative Arts & Studio",
            pursuitKind = PursuitKind.CREATIVE,
            riasec = listOf("Artistic", "Realistic"),
            skills = listOf("Visual Composition", "Printmaking Craft", "Color Harmony", "Collaborative Curation"),
            abilities = listOf("Originality", "Near Vision", "Finger Dexterity"),
            connectedCodes = listOf("51-7011.00", "27-3043.00", "27-1021.00"),
            summary = "Create zines, botanical prints, and community murals that bring people together offline.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Respond to textures, pigments, and paper stock that excite your hands.",
                HdType.MANIFESTING_GENERATOR to "Blend illustration with print zines and pop-up gallery nights.",
                HdType.PROJECTOR to "Curate group exhibitions where diverse artists' voices harmonize.",
                HdType.MANIFESTOR to "Launch collaborative mural walls and invite neighbors to paint alongside.",
                HdType.REFLECTOR to "Capture the subtle mood of seasons and neighborhoods in series."
            ),
            starterIfThen = "If I finish work with creative residue, then I will spend 25 minutes sketching one botanical study."
        ),
        OnetNode(
            code = "13-1161.00",
            title = "Ethical Market & Community Needs Researcher",
            domain = "Research & Strategy",
            pursuitKind = PursuitKind.BUSINESS,
            riasec = listOf("Investigative", "Enterprising", "Conventional"),
            skills = listOf("Qualitative Interviewing", "Pattern Synthesis", "Opportunity Sizing", "Critical Thinking"),
            abilities = listOf("Inductive Reasoning", "Oral Comprehension", "Written Expression"),
            connectedCodes = listOf("11-9199.00", "15-1252.00", "11-2021.00"),
            summary = "Uncover what real communities actually need so new ventures solve genuine problems instead of inventing hype.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Follow lively interview threads where people's eyes light up.",
                HdType.MANIFESTING_GENERATOR to "Run brisk discovery chats and turn insights directly into visual maps.",
                HdType.PROJECTOR to "Ask incisive open questions that reveal hidden bottlenecks effortlessly.",
                HdType.MANIFESTOR to "Frame bold research hypotheses and share clear briefs with builders.",
                HdType.REFLECTOR to "Listen across diverse groups to sense shared unspoken patterns."
            ),
            starterIfThen = "If I assume what customers want, then I will ask three open-ended discovery questions before building."
        ),
        OnetNode(
            code = "21-1091.00",
            title = "Community Health & Circle Facilitator",
            domain = "Social & Relational Care",
            pursuitKind = PursuitKind.OCCUPATION,
            riasec = listOf("Social", "Enterprising"),
            skills = listOf("Conflict Mediation", "Group Facilitation", "Empathic Listening", "Program Design"),
            abilities = listOf("Social Perceptiveness", "Oral Expression", "Emotional Steadiness"),
            connectedCodes = listOf("25-9031.00", "29-1122.00", "19-1031.00"),
            summary = "Hold brave, structured spaces for dialogue, mutual aid, and honest multi-perspective collaboration.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Anchor recurring community circles where steady presence builds trust.",
                HdType.MANIFESTING_GENERATOR to "Host dynamic formats combining movement, dialogue, and action.",
                HdType.PROJECTOR to "Sense relational dynamics cleanly when invited to mediate.",
                HdType.MANIFESTOR to "Initiate new mutual-aid protocols and inform participants of clear boundaries.",
                HdType.REFLECTOR to "Reflect back the collective emotional weather without absorbing it."
            ),
            starterIfThen = "If tension arises in a group discussion, then I will name both perspectives intact before proposing next steps."
        ),
        OnetNode(
            code = "27-3043.00",
            title = "Essayist, Storyteller & Field Chronicler",
            domain = "Writing & Cultural Craft",
            pursuitKind = PursuitKind.CREATIVE,
            riasec = listOf("Artistic", "Investigative"),
            skills = listOf("Narrative Structure", "Editing", "Observational Journaling", "Voice Development"),
            abilities = listOf("Written Expression", "Fluency of Ideas", "Originality"),
            connectedCodes = listOf("25-9031.00", "27-1013.00", "13-1161.00"),
            summary = "Document lived experiments, oral histories, and essays that clarify experience rather than chasing clicks.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Write daily in response to lived moments rather than forcing abstract outlines.",
                HdType.MANIFESTING_GENERATOR to "Draft short modular field notes that weave into larger essays.",
                HdType.PROJECTOR to "Synthesize deep observations for readers who ask for your perspective.",
                HdType.MANIFESTOR to "Publish original manifestos and creative chapbooks on your own cadence.",
                HdType.REFLECTOR to "Keep a lunar journal tracking subtle shifts in voice and environment."
            ),
            starterIfThen = "If I have an insight from my Living Experiment, then I will write 150 honest words before checking messages."
        ),
        OnetNode(
            code = "11-2021.00",
            title = "Community-Led Brand & Gathering Producer",
            domain = "Creative Enterprise",
            pursuitKind = PursuitKind.BUSINESS,
            riasec = listOf("Enterprising", "Artistic", "Social"),
            skills = listOf("Event Curation", "Storytelling", "Partnership Building", "Audience Resonance"),
            abilities = listOf("Originality", "Oral Expression", "Persuasion"),
            connectedCodes = listOf("11-9199.00", "13-1161.00", "27-1013.00"),
            summary = "Grow studios, indie concerts, and local products through genuine gatherings instead of ad-feed algorithms.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Produce gatherings around things that genuinely delight your own senses.",
                HdType.MANIFESTING_GENERATOR to "Pair cross-disciplinary events like acoustic sets with print markets.",
                HdType.PROJECTOR to "Spot resonant collaborations between artists and small founders.",
                HdType.MANIFESTOR to "Set bold creative themes and invite hosts to carry them forward.",
                HdType.REFLECTOR to "Curate venue atmosphere so strangers feel immediately welcomed."
            ),
            starterIfThen = "If I want to share my work without social media burnout, then I will host an intimate 8-person salon."
        ),
        OnetNode(
            code = "29-1122.00",
            title = "Somatic & Occupational Flow Coach",
            domain = "Wellness & Embodied Practice",
            pursuitKind = PursuitKind.OCCUPATION,
            riasec = listOf("Social", "Investigative", "Realistic"),
            skills = listOf("Body Awareness Coaching", "Habit Redesign", "Adaptive Ergonomics", "Active Listening"),
            abilities = listOf("Problem Sensitivity", "Social Perceptiveness", "Speech Clarity"),
            connectedCodes = listOf("21-1091.00", "25-9031.00", "51-7011.00"),
            summary = "Help people align daily work, posture, and pacing with their nervous system and energetic rhythm.",
            hdLensNotes = mapOf(
                HdType.GENERATOR to "Teach through physical demonstration and consistent embodied practice.",
                HdType.MANIFESTING_GENERATOR to "Integrate breathwork, movement snacks, and practical desk ergonomics.",
                HdType.PROJECTOR to "Read subtle energy leaks and guide sustainable pacing.",
                HdType.MANIFESTOR to "Introduce focused reset rituals and encourage self-directed follow-through.",
                HdType.REFLECTOR to "Notice how physical rooms shape nervous system calm."
            ),
            starterIfThen = "If energy drops mid-afternoon, then I will take a 5-minute somatic reset before making decisions."
        )
    )

    fun findByCode(code: String): OnetNode? = nodes.firstOrNull { it.code == code }

    fun connectedNodesFor(node: OnetNode): List<OnetNode> =
        node.connectedCodes.mapNotNull { findByCode(it) }

    fun recommendForProfile(profile: UserProfile, limit: Int = 4): List<OnetNode> {
        val userTokens = (profile.skillsHave + profile.skillsSeeking + profile.interests)
            .map { it.lowercase() }
            .toSet()
        return nodes.sortedByDescending { node ->
            var score = 0
            node.riasec.forEach { r -> if (r.lowercase() in userTokens) score += 3 }
            (node.skills + node.abilities + listOf(node.domain)).forEach { s ->
                val lower = s.lowercase()
                if (userTokens.any { token -> lower.contains(token) || token.contains(lower) }) {
                    score += 4
                }
            }
            if (profile.twinObjective.isNotBlank()) {
                val words = profile.twinObjective.lowercase().split(" ").filter { it.length > 3 }
                words.forEach { w ->
                    if (node.title.lowercase().contains(w) || node.summary.lowercase().contains(w)) score += 2
                }
            }
            score
        }.take(limit)
    }

    fun scoreResonance(profile: UserProfile, posts: List<ExchangePost>): List<ResonanceMatch> {
        val myType = HdType.fromLabel(profile.hdType)
        val myHave = profile.skillsHave.map { it.lowercase().trim() }.filter { it.isNotEmpty() }.toSet()
        val mySeeking = profile.skillsSeeking.map { it.lowercase().trim() }.filter { it.isNotEmpty() }.toSet()

        return posts.map { post ->
            var score = 45
            val reasons = mutableListOf<String>()
            val postTags = post.skillTags.map { it.lowercase().trim() }
            val kind = ExchangeKind.fromRaw(post.kind)
            val otherType = HdType.fromLabel(post.authorHdType)

            // Complementary Human Design dynamics
            val complementary = when (myType) {
                HdType.PROJECTOR -> otherType == HdType.GENERATOR || otherType == HdType.MANIFESTING_GENERATOR
                HdType.GENERATOR, HdType.MANIFESTING_GENERATOR -> otherType == HdType.PROJECTOR || otherType == HdType.MANIFESTOR
                HdType.MANIFESTOR -> otherType == HdType.GENERATOR || otherType == HdType.PROJECTOR
                HdType.REFLECTOR -> true
            }
            if (complementary) {
                score += 22
                reasons += "${otherType.label} complements your ${myType.label} rhythm"
            }

            // SkillMesh bidirectional fit
            val helpsMe = postTags.any { tag ->
                mySeeking.any { seek -> tag.contains(seek) || seek.contains(tag) }
            }
            val iCanHelp = postTags.any { tag ->
                myHave.any { have -> tag.contains(have) || have.contains(tag) }
            }

            if (helpsMe && (kind == ExchangeKind.OFFER || kind == ExchangeKind.APPRENTICESHIP)) {
                score += 24
                reasons += "Matches a skill you are cultivating"
            }
            if (iCanHelp && (kind == ExchangeKind.NEED || kind == ExchangeKind.LEARN || kind == ExchangeKind.APPRENTICESHIP)) {
                score += 20
                reasons += "Draws on your demonstrated SkillMesh strengths"
            }
            if (kind == ExchangeKind.APPRENTICESHIP) {
                score += 6
                reasons += "Structured apprenticeship opportunity"
            }

            if (reasons.isEmpty()) {
                reasons += "Shared community craft in ${post.onetDomain.ifBlank { "Open Exploration" }}"
            }

            ResonanceMatch(
                post = post,
                score = score.coerceIn(1, 99),
                reasons = reasons
            )
        }.sortedByDescending { it.score }
    }
}
