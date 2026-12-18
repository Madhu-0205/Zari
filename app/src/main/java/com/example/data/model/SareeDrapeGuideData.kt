package com.example.data.model

import androidx.annotation.DrawableRes
import com.example.R

enum class DrapeVisualDiagramType {
    WRAP_BASE,
    CENTER_PLEATS,
    BOX_PLEATS,
    KACHCHA_TUCK,
    PALLU_PLEATS,
    SEEDHA_PALLU,
    ATPORE_SHOULDER_KEY,
    PIN_FINISH
}

data class SareeDrapeStep(
    val stepNumber: Int,
    val title: String,
    val instruction: String,
    val visualCue: String,
    val pinOrFoldTip: String,
    val diagramType: DrapeVisualDiagramType
)

data class SareeDrapeStyle(
    val id: String,
    val name: String,
    val regionLabel: String,
    val occasionTag: String,
    val sareeLength: String,
    val baseWear: String,
    val difficulty: String,
    val estimatedMinutes: String,
    val heritageStory: String,
    val idealFabrics: List<String>,
    val accentColorHex: Long,
    @DrawableRes val illustrationRes: Int,
    val matchedCatalogProductIds: List<String>,
    val steps: List<SareeDrapeStep>
)

object SareeDrapeGuideData {

    val styles: List<SareeDrapeStyle> = listOf(
        SareeDrapeStyle(
            id = "drape_bengali",
            name = "Bengali Atpoure",
            regionLabel = "West Bengal · Durga Puja & Heritage",
            occasionTag = "Puja · Pandal · Cultural Soiree",
            sareeLength = "5.5 m (6 Yards)",
            baseWear = "Crisp Cotton Petticoat",
            difficulty = "Intermediate",
            estimatedMinutes = "8–10 mins",
            heritageStory = "Originated in 19th-century Bengal ateliers—defined by flat architectural front box pleats and the iconic twin-shoulder pallu anchored with an heirloom key ring.",
            idealFabrics = listOf("Garad Silk", "Dhakai Jamdani", "Tant Cotton", "Baluchari"),
            accentColorHex = 0xFFB83A2DL,
            illustrationRes = R.drawable.img_drape_bengali_1797583392553,
            matchedCatalogProductIds = listOf("prod_bridal_saree", "prod_kundan_jhumka", "prod_zari_potli"),
            steps = listOf(
                SareeDrapeStep(
                    stepNumber = 1,
                    title = "Anchor & Smooth Ankle Wrap",
                    instruction = "Tuck the plain inner end at your right hip and wrap once counter-clockwise around the waist so the hem grazes just above your ankles.",
                    visualCue = "Hold the lower border flat and taut before starting box pleats.",
                    pinOrFoldTip = "Keep both hands level along the top waistband so the hem stays parallel to the floor.",
                    diagramType = DrapeVisualDiagramType.WRAP_BASE
                ),
                SareeDrapeStep(
                    stepNumber = 2,
                    title = "Broad Architectural Box Pleats",
                    instruction = "Instead of narrow accordion pleats, fold 2 to 3 wide flat box pleats (6–8 inches wide) from right to left across the front and tuck smoothly at the center waist.",
                    visualCue = "Wide, crisp front folds keep the lower Jamdani or Garad border horizontal and uncluttered.",
                    pinOrFoldTip = "Tuck the top corners snugly at your left-center and right-center waist for an even fall.",
                    diagramType = DrapeVisualDiagramType.BOX_PLEATS
                ),
                SareeDrapeStep(
                    stepNumber = 3,
                    title = "Unpleated Left-Shoulder Pallu",
                    instruction = "Draw the remaining fabric from the right hip up across your chest over the left shoulder, leaving the pallu broad and unpleated down your back.",
                    visualCue = "Let the contrast red/gold border frame the neckline softly rather than stacking narrow pleats.",
                    pinOrFoldTip = "Place one hidden pin under the left shoulder seam so the wide pallu stays centered.",
                    diagramType = DrapeVisualDiagramType.PALLU_PLEATS
                ),
                SareeDrapeStep(
                    stepNumber = 4,
                    title = "Right-Shoulder Key Tuck (Chabi-R-Chhalla)",
                    instruction = "Reach behind your left back, take the bottom-right outer corner of the hanging pallu under your right arm, and drape it cleanly forward over your right shoulder.",
                    visualCue = "The woven corner sits like a ceremonial shawl over the right shoulder.",
                    pinOrFoldTip = "Attach an ornate brass key ring (chabi-r-chhalla) or safety brooch to weight the corner neatly.",
                    diagramType = DrapeVisualDiagramType.ATPORE_SHOULDER_KEY
                ),
                SareeDrapeStep(
                    stepNumber = 5,
                    title = "Symmetric Twin-Border Finish",
                    instruction = "Smooth both shoulder borders flat across the torso and adjust the trailing pallu corner so the zari tassels hang gracefully near the left wrist.",
                    visualCue = "Both shoulders display clean parallel borders framing your blouse.",
                    pinOrFoldTip = "Avoid pulling too tightly under the right arm so you have full mobility for aarti or dhunuchi.",
                    diagramType = DrapeVisualDiagramType.PIN_FINISH
                )
            )
        ),
        SareeDrapeStyle(
            id = "drape_nauvari",
            name = "Maharashtrian Nauvari",
            regionLabel = "Maharashtra · Weddings & Gudi Padwa",
            occasionTag = "Wedding · Haldi · Folk Celebration",
            sareeLength = "8.2 m (9 Yards)",
            baseWear = "Fitted Knee Tights (No Petticoat)",
            difficulty = "Artisan Technique",
            estimatedMinutes = "12–15 mins",
            heritageStory = "A regal 9-yard kashta (dhoti) drape celebrating poise and movement—crafted without a petticoat by tucking crisp back pleats between the ankles.",
            idealFabrics = listOf("Paithani Silk", "Ilkal Silk", "Narayan Peth", "Khun Cotton"),
            accentColorHex = 0xFF174A38L,
            illustrationRes = R.drawable.img_drape_nauvari_1797583393142,
            matchedCatalogProductIds = listOf("prod_bridal_saree", "prod_kundan_jhumka", "prod_marori_mojri"),
            steps = listOf(
                SareeDrapeStep(
                    stepNumber = 1,
                    title = "Asymmetric Waist Knot (No Petticoat)",
                    instruction = "Wear fitted knee-length shorts or tights. Hold the 9-yard saree behind your waist with ~3 yards on the left and ~6 yards on the right, and tie a secure double knot in front.",
                    visualCue = "The shorter left tail forms the kashta leg drape; the longer right side builds pleats and pallu.",
                    pinOrFoldTip = "Tie the knot firmly slightly below the navel so it supports the weight of pure silk Paithani.",
                    diagramType = DrapeVisualDiagramType.WRAP_BASE
                ),
                SareeDrapeStep(
                    stepNumber = 2,
                    title = "Left-Leg Kashta Center-Back Tuck",
                    instruction = "Pass the shorter left length smoothly between your legs from front to back, gather the zari edge into narrow vertical folds, and tuck cleanly at the center-back waist.",
                    visualCue = "Creates a tailored trouser-like curve around the left calf while displaying the back border.",
                    pinOrFoldTip = "Pin the tucked kashta folds inside your waistband tights so the back border never slips.",
                    diagramType = DrapeVisualDiagramType.KACHCHA_TUCK
                ),
                SareeDrapeStep(
                    stepNumber = 3,
                    title = "Right-Side Center Waist Pleats",
                    instruction = "Take the longer right side, fold 7 to 8 crisp pleats facing left, and tuck them neatly at the center-front waist above the knot.",
                    visualCue = "Keep pleats slightly shorter above the ankles so the divided silhouette remains sculpted.",
                    pinOrFoldTip = "Use a small concealed safety pin 3 inches below the front waist to lock all pleats together.",
                    diagramType = DrapeVisualDiagramType.CENTER_PLEATS
                ),
                SareeDrapeStep(
                    stepNumber = 4,
                    title = "Front-to-Back Lower Border Divide",
                    instruction = "Lift the bottom corner of the front pleats gently between your ankles from front to back, fanning out the right calf drape, and tuck the trailing edge at the back waist.",
                    visualCue = "Forms the signature pleated dhoti divide down the center front.",
                    pinOrFoldTip = "Check ankle height in a mirror—the border should sit 1–2 inches above the ankle bone.",
                    diagramType = DrapeVisualDiagramType.KACHCHA_TUCK
                ),
                SareeDrapeStep(
                    stepNumber = 5,
                    title = "Paithani Zari Pallu Over Left Shoulder",
                    instruction = "Wrap the remaining silk once around your waist from left to right, bring it diagonally across your torso, and pleat or drape the woven Paithani pallu over your left shoulder.",
                    visualCue = "Let the rich peacock/lotus motif pallu cascade to mid-calf behind you.",
                    pinOrFoldTip = "Pin cleanly on top of the left shoulder seam so the heavy gold zari stays upright.",
                    diagramType = DrapeVisualDiagramType.PALLU_PLEATS
                ),
                SareeDrapeStep(
                    stepNumber = 6,
                    title = "Gajra, Nath & Ankle Mobility Check",
                    instruction = "Smooth the diagonal waist wrap over the kashta tuck and test a wide step to confirm smooth ankle clearance and balanced front pleats.",
                    visualCue = "Twin sculpted leg contours with diagonal zari border framing the waist.",
                    pinOrFoldTip = "Pair with burnished Kolhapuri/Marori Mojris and green bangles for authentic finish.",
                    diagramType = DrapeVisualDiagramType.PIN_FINISH
                )
            )
        ),
        SareeDrapeStyle(
            id = "drape_nivi",
            name = "Classic Nivi",
            regionLabel = "Andhra Pradesh · Pan-India Timeless",
            occasionTag = "Wedding · Reception · Formal & Office",
            sareeLength = "5.5 m (6 Yards)",
            baseWear = "Tailored Cotton or Satin Petticoat",
            difficulty = "Beginner Friendly",
            estimatedMinutes = "6–8 mins",
            heritageStory = "India's universally beloved silhouette—balancing sculpted diagonal hip lines, rhythmic center accordion pleats, and a poised left-shoulder waterfall pallu.",
            idealFabrics = listOf("Kanjeevaram Silk", "Banarasi Silk", "Chanderi Cotton", "Tissue Organza"),
            accentColorHex = 0xFF1F4D4BL,
            illustrationRes = R.drawable.img_drape_nivi_1797583394164,
            matchedCatalogProductIds = listOf("prod_bridal_saree", "prod_kundan_jhumka", "prod_zari_potli"),
            steps = listOf(
                SareeDrapeStep(
                    stepNumber = 1,
                    title = "Counter-Clockwise Base Wrap",
                    instruction = "Slip on your footwear first to calibrate exact heel height. Tuck the plain inner border at your right navel and wrap one smooth counter-clockwise circle around your petticoat.",
                    visualCue = "The bottom border should kiss 0.5 inches above the floor all around.",
                    pinOrFoldTip = "Tuck cleanly with minimal fabric bunching along the hips.",
                    diagramType = DrapeVisualDiagramType.WRAP_BASE
                ),
                SareeDrapeStep(
                    stepNumber = 2,
                    title = "Measure & Pin Left-Shoulder Pallu",
                    instruction = "Bring the zari pallu end diagonally from your right waist up to your left shoulder. Measure it to graze just below the back of your knee, gather 5–6 crisp 4.5-inch pleats, and pin at the shoulder.",
                    visualCue = "Pre-measuring the pallu prevents running short on center pleats later.",
                    pinOrFoldTip = "Pin from underneath the blouse shoulder seam slightly toward the back so the pin remains invisible.",
                    diagramType = DrapeVisualDiagramType.PALLU_PLEATS
                ),
                SareeDrapeStep(
                    stepNumber = 3,
                    title = "Sculpt Diagonal Waist Line",
                    instruction = "Draw the upper border snugly from your right hip across the lower stomach up toward the pinned pallu, leaving a clean diagonal slant without excess slack.",
                    visualCue = "This diagonal tension line defines the sleek Nivi hourglass contour.",
                    pinOrFoldTip = "Optionally tuck a tiny fold or pin at the left hip for sharper waist definition.",
                    diagramType = DrapeVisualDiagramType.WRAP_BASE
                ),
                SareeDrapeStep(
                    stepNumber = 4,
                    title = "Fold 6–8 Center Accordion Pleats",
                    instruction = "Fold the remaining loose fabric at the front into 6–8 equal 5-inch pleats using your thumb and index finger, keeping the top edges aligned and pleats facing left.",
                    visualCue = "Shake pleats downward once so every crisp crease falls straight to the floor.",
                    pinOrFoldTip = "Ensure the outermost right pleat lines up vertically down the center.",
                    diagramType = DrapeVisualDiagramType.CENTER_PLEATS
                ),
                SareeDrapeStep(
                    stepNumber = 5,
                    title = "Anchor Pleat Stack & Open Waterfall",
                    instruction = "Tuck the aligned pleats neatly just left of your navel and secure the stack from inside the petticoat with a sturdy saree pin. Unfold or gently fan the upper chest border.",
                    visualCue = "Symmetrical floor-skimming pleats with a crisp waterfall pallu.",
                    pinOrFoldTip = "For heavy Kanjeevaram silk, steam-press pleats lightly beforehand for knife-edge crispness.",
                    diagramType = DrapeVisualDiagramType.PIN_FINISH
                )
            )
        ),
        SareeDrapeStyle(
            id = "drape_gujarati",
            name = "Gujarati Seedha Pallu",
            regionLabel = "Gujarat & Rajasthan · Garba & Weddings",
            occasionTag = "Navratri · Wedding Puja · Sangeet",
            sareeLength = "5.5 m (6 Yards)",
            baseWear = "Cotton Petticoat + Optional Kamarbandh",
            difficulty = "Beginner–Intermediate",
            estimatedMinutes = "7–9 mins",
            heritageStory = "Celebrates intricate Patola, Bandhani, and Zari artistry in full view—draping the richly woven pallu from back to front over the right shoulder.",
            idealFabrics = listOf("Patola Silk", "Bandhani", "Gharchola", "Banarasi Brocade"),
            accentColorHex = 0xFFC8A24CL,
            illustrationRes = R.drawable.img_drape_gujarati_1797583392599,
            matchedCatalogProductIds = listOf("prod_bridal_saree", "prod_zari_jutti", "prod_zari_potli"),
            steps = listOf(
                SareeDrapeStep(
                    stepNumber = 1,
                    title = "Full Petticoat Base Wrap",
                    instruction = "Tuck the plain end at your right hip and wrap once around the petticoat counter-clockwise at ankle height, keeping the waist border crisp and smooth.",
                    visualCue = "Start cleanly at the right hip just as in Classic Nivi.",
                    pinOrFoldTip = "Wear your festive footwear before locking the ankle hem height.",
                    diagramType = DrapeVisualDiagramType.WRAP_BASE
                ),
                SareeDrapeStep(
                    stepNumber = 2,
                    title = "Right-Facing Center Pleats",
                    instruction = "Fold 6–7 even center waist pleats, but reverse their direction so the folded edges face toward your **right** hip, then tuck neatly at the center navel.",
                    visualCue = "Reversing pleat direction guides the fabric naturally toward the right-shoulder seedha pallu.",
                    pinOrFoldTip = "Secure pleats inside the petticoat with one vertical pin.",
                    diagramType = DrapeVisualDiagramType.CENTER_PLEATS
                ),
                SareeDrapeStep(
                    stepNumber = 3,
                    title = "Bring Pallu Back-to-Front Over Right Shoulder",
                    instruction = "Carry the remaining saree around your left hip, across your back, and lift the richly embroidered pallu forward over your **right shoulder** (`seedha` drape).",
                    visualCue = "The woven zari artwork faces frontward like a jewel-embroidered cascade.",
                    pinOrFoldTip = "Let the front pallu fall just past your waist before pinning the top edge onto your right blouse shoulder.",
                    diagramType = DrapeVisualDiagramType.SEEDHA_PALLU
                ),
                SareeDrapeStep(
                    stepNumber = 4,
                    title = "Fan Pallu & Tuck Left Edge",
                    instruction = "Pleat the top shoulder width neatly (`4–5 inches`) on the right shoulder, spread the front drape diagonally across your torso, and tuck its lower left corner smoothly into the left waist.",
                    visualCue = "Leaves the decorative vertical border sweeping gracefully from right shoulder to left hip.",
                    pinOrFoldTip = "Pin the tucked left edge discreetly inside the petticoat so it stays secure while dancing.",
                    diagramType = DrapeVisualDiagramType.PALLU_PLEATS
                ),
                SareeDrapeStep(
                    stepNumber = 5,
                    title = "Cinch with Heritage Kamarbandh",
                    instruction = "Finish by fastening a delicate antique gold kamarbandh (waist belt) over the mid-waist fold and smoothing the trailing back border.",
                    visualCue = "Locks both waist pleats and front pallu for hands-free Garba & ritual ease.",
                    pinOrFoldTip = "Keep one spare bangle or bracelet clear of the right-wrist pallu edge to prevent snagging delicate Bandhani.",
                    diagramType = DrapeVisualDiagramType.PIN_FINISH
                )
            )
        )
    )
}
