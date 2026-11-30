package com.bitbeat.ecg

/**
 * Learning content for each rhythm (definition, ECG features and treatment).
 * The texts come from learning/rhythm_data.py of the EXAM01 project (27 rhythms).
 * This file was generated from that Python file, so the texts are the same.
 *
 * Educational content only. It does not replace a clinical assessment.
 */
data class RhythmInfo(
    val title: String,
    val definition: String,
    val heartRate: String,
    val rhythm: String,
    val pWave: String,
    val prInterval: String,
    val qrs: String,
    val mainCharacteristics: String,
    val treatment: String,
    val immediateAction: String
)

object RhythmLibrary {

    val rhythms: Map<String, RhythmInfo> = mapOf(
        "Sinus Bradycardia" to RhythmInfo(
            title = "Sinus Bradycardia",
            definition = "A sinus rhythm that originates in the sinoatrial node but has a heart rate below the normal adult range.",
            heartRate = "Usually 40-59 bpm",
            rhythm = "Regular",
            pWave = "Normal and upright before every QRS complex",
            prInterval = "120-200 ms",
            qrs = "Narrow (<120 ms)",
            mainCharacteristics = "Normal sinus P-QRS-T sequence with 1:1 AV conduction, but with a slower heart rate.",
            treatment = "Usually no treatment is required when asymptomatic. Symptomatic bradycardia may require treatment of the underlying cause, atropine, or temporary pacing.",
            immediateAction = "In the event that the patient is confirmed to have Sinus Bradycardia, the immediate action in an emergency scenario is administration of intravenous atropine and preparation for transcutaneous pacing if symptomatic hypoperfusion is present."
        ),
        "Normal Sinus Rhythm" to RhythmInfo(
            title = "Normal Sinus Rhythm",
            definition = "Normal cardiac rhythm originating from the sinoatrial node with coordinated atrial and ventricular activation.",
            heartRate = "60-100 bpm",
            rhythm = "Regular",
            pWave = "Normal and upright before every QRS complex",
            prInterval = "120-200 ms",
            qrs = "Narrow (<120 ms)",
            mainCharacteristics = "Regular P-P and R-R intervals with one P wave before every QRS complex and normal AV conduction.",
            treatment = "No treatment is required. This is the normal baseline cardiac rhythm.",
            immediateAction = "In the event that the patient is confirmed to have Normal Sinus Rhythm, the immediate action in an emergency scenario is clinical observation and continuous monitoring, as no acute medical intervention is required for this baseline rhythm."
        ),
        "Sinus Tachycardia" to RhythmInfo(
            title = "Sinus Tachycardia",
            definition = "A sinus rhythm with an increased heart rate, usually related to increased physiological or sympathetic demand.",
            heartRate = "Usually 100-160 bpm",
            rhythm = "Regular",
            pWave = "Normal and upright before every QRS complex",
            prInterval = "Usually normal",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "Normal sinus P-QRS-T sequence with 1:1 conduction at an increased rate.",
            treatment = "Treatment focuses on the underlying cause such as fever, dehydration, pain, stress, anemia, or increased metabolic demand.",
            immediateAction = "In the event that the patient is confirmed to have Sinus Tachycardia, the immediate action in an emergency scenario is identification and treatment of the underlying etiology (such as hypovolemia, sepsis, pain, or hypoxia) rather than primary rate suppression."
        ),
        "Sinus Arrhythmia" to RhythmInfo(
            title = "Sinus Arrhythmia",
            definition = "A sinus rhythm with physiological variation in cardiac cycle length, commonly associated with respiration.",
            heartRate = "Usually 60-100 bpm with cyclic variation",
            rhythm = "Irregular",
            pWave = "Normal sinus P waves before every QRS complex",
            prInterval = "Usually normal and constant",
            qrs = "Narrow (<120 ms)",
            mainCharacteristics = "P-P and R-R intervals vary gradually while sinus P-QRS-T morphology and 1:1 conduction are preserved.",
            treatment = "Usually benign and no treatment is required. An underlying condition should be investigated when unusual symptoms occur.",
            immediateAction = "In the event that the patient is confirmed to have Sinus Arrhythmia, the immediate action in an emergency scenario is clinical reassurance and observation, as this is a benign physiological variation usually tied to the respiratory cycle."
        ),
        "Sinus Exit Block" to RhythmInfo(
            title = "Sinus Exit Block",
            definition = "A conduction disturbance in which a sinoatrial impulse fails to depolarize the atria.",
            heartRate = "Variable, often below 60 bpm",
            rhythm = "Irregular",
            pWave = "Normal P waves with an intermittently dropped cycle",
            prInterval = "Normal on conducted cycles",
            qrs = "Narrow on conducted cycles",
            mainCharacteristics = "A complete P-QRS-T cycle is absent during the blocked sinus impulse. The pause is related to the underlying sinus cycle.",
            treatment = "Observation may be sufficient when asymptomatic. Symptomatic or prolonged pauses may require atropine or cardiac pacing.",
            immediateAction = "In the event that the patient is confirmed to have Sinus Exit Block, the immediate action in an emergency scenario is administration of intravenous atropine and preparation for temporary cardiac pacing if severe bradycardia or hemodynamic compromise develops."
        ),
        "Sinus Arrest" to RhythmInfo(
            title = "Sinus Arrest",
            definition = "A temporary failure of the sinoatrial node to generate an electrical impulse.",
            heartRate = "Variable with pauses",
            rhythm = "Irregular",
            pWave = "Absent during the sinus pause",
            prInterval = "Normal when sinus conduction is present",
            qrs = "Usually narrow during normal sinus cycles",
            mainCharacteristics = "A sudden pause occurs without P waves or associated QRS complexes. The pause is usually not an exact multiple of the normal P-P interval.",
            treatment = "Treat reversible causes. Symptomatic patients may require atropine, temporary pacing, or permanent pacing.",
            immediateAction = "In the event that the patient is confirmed to have Sinus Arrest, the immediate action in an emergency scenario is administration of intravenous atropine and immediate readiness for transcutaneous or transvenous pacing during prolonged symptomatic pauses."
        ),
        "Junctional Escape Rhythm" to RhythmInfo(
            title = "Junctional Escape Rhythm",
            definition = "An escape rhythm originating from the AV junction when the sinoatrial node does not provide effective cardiac control.",
            heartRate = "Usually 40-60 bpm",
            rhythm = "Regular",
            pWave = "May be absent, inverted, hidden in the QRS, or appear after the QRS",
            prInterval = "Often not measurable",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "A slow regular rhythm with narrow QRS complexes and absent or retrograde P-wave activity.",
            treatment = "Treat the underlying cause. Symptomatic bradycardia may require atropine, chronotropic support, or pacing.",
            immediateAction = "In the event that the patient is confirmed to have Junctional Escape Rhythm, the immediate action in an emergency scenario is intravenous atropine or chronotropic infusion and temporary pacing support if symptomatic hypoperfusion occurs, avoiding suppression of this rescue pacemaker."
        ),
        "Accelerated Junctional Rhythm" to RhythmInfo(
            title = "Accelerated Junctional Rhythm",
            definition = "A junctional rhythm caused by increased automaticity of the AV junction above the normal junctional escape rate.",
            heartRate = "Usually 60-100 bpm",
            rhythm = "Regular",
            pWave = "May be inverted, absent, hidden in the QRS, or appear after the QRS",
            prInterval = "Often not measurable",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "Regular narrow-QRS rhythm with junctional P-wave characteristics and an accelerated junctional rate.",
            treatment = "Treatment focuses on the underlying cause, including drug effects, ischemia, or electrolyte abnormalities.",
            immediateAction = "In the event that the patient is confirmed to have Accelerated Junctional Rhythm, the immediate action in an emergency scenario is clinical observation and correction of precipitating factors such as digitalis toxicity, myocardial ischemia, or electrolyte disturbances."
        ),
        "Junctional Tachycardia" to RhythmInfo(
            title = "Junctional Tachycardia",
            definition = "A rapid supraventricular rhythm caused by increased automaticity or abnormal activity within the AV junction.",
            heartRate = "Usually 100-200 bpm",
            rhythm = "Regular",
            pWave = "May be retrograde, inverted, hidden, or dissociated from the QRS complexes",
            prInterval = "Often not measurable",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "Fast regular rhythm with narrow QRS complexes and absent or retrograde P-wave activity.",
            treatment = "Treat the underlying cause and maintain hemodynamic stability. Medication or ablation may be considered.",
            immediateAction = "In the event that the patient is confirmed to have Junctional Tachycardia, the immediate action in an emergency scenario is hemodynamic stabilization, cautious pharmacological rate control (e.g., beta-blockers or amiodarone), and treatment of myocardial ischemia or excessive adrenergic tone."
        ),
        "Premature Atrial Complex" to RhythmInfo(
            title = "Premature Atrial Complex",
            definition = "A premature atrial depolarization produced by an ectopic atrial focus that interrupts the underlying sinus rhythm.",
            heartRate = "Depends on the underlying sinus rhythm",
            rhythm = "Irregular because of the premature beat",
            pWave = "Premature P wave with abnormal morphology",
            prInterval = "May be normal or prolonged",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "An early abnormal P wave is followed by a usually normal QRS complex. An incomplete compensatory pause is common.",
            treatment = "Usually no treatment is required. Frequent or symptomatic PACs may require control of triggers or medical treatment.",
            immediateAction = "In the event that the patient is confirmed to have Premature Atrial Complex, the immediate action in an emergency scenario is clinical observation and elimination of aggravating triggers (such as caffeine, stress, or hypoxia) without urgent antiarrhythmic therapy."
        ),
        "Premature Junctional Complex" to RhythmInfo(
            title = "Premature Junctional Complex",
            definition = "A premature ectopic impulse originating from the atrioventricular junction that interrupts sinus rhythm.",
            heartRate = "Depends on the underlying sinus rhythm",
            rhythm = "Irregular because of the premature beat",
            pWave = "May be absent, inverted before the QRS, hidden in the QRS, or retrograde after the QRS",
            prInterval = "Often short or not measurable",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "A premature narrow QRS complex is associated with absent or retrograde atrial activity.",
            treatment = "Usually benign and requires no treatment. Triggering factors should be controlled when clinically appropriate.",
            immediateAction = "In the event that the patient is confirmed to have Premature Junctional Complex, the immediate action in an emergency scenario is clinical observation and monitoring for underlying triggers, as isolated ectopic complexes do not warrant emergency intervention."
        ),
        "Premature Ventricular Complex" to RhythmInfo(
            title = "Premature Ventricular Complex",
            definition = "A premature ventricular depolarization originating from an ectopic ventricular focus during an underlying sinus rhythm.",
            heartRate = "Depends on the underlying sinus rhythm",
            rhythm = "Irregular because of the premature ventricular beat",
            pWave = "No normal P wave immediately before the PVC",
            prInterval = "Not measurable for the PVC",
            qrs = "Wide and abnormal (>=120 ms)",
            mainCharacteristics = "A premature wide abnormal QRS complex occurs without a preceding sinus P wave and is commonly followed by a compensatory pause and discordant repolarization.",
            treatment = "Isolated PVCs often require no treatment. Frequent or symptomatic PVCs may require management of triggers, medication, or catheter ablation.",
            immediateAction = "In the event that the patient is confirmed to have Premature Ventricular Complex, the immediate action in an emergency scenario is oxygenation, correction of electrolyte imbalances (potassium and magnesium), and evaluation of myocardial ischemia, avoiding routine acute antiarrhythmic suppression unless hemodynamic instability occurs."
        ),
        "First-Degree AV Block" to RhythmInfo(
            title = "First-Degree AV Block",
            definition = "An atrioventricular conduction delay in which every atrial impulse still reaches the ventricles.",
            heartRate = "Usually determined by the underlying sinus rhythm",
            rhythm = "Regular",
            pWave = "Normal P wave before every QRS complex",
            prInterval = "Prolonged and constant (>200 ms)",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "Every P wave conducts to a QRS complex with a 1:1 relationship, but the PR interval is consistently prolonged.",
            treatment = "Usually no emergency treatment is required. Monitor the patient and review medications or underlying causes.",
            immediateAction = "In the event that the patient is confirmed to have First-Degree AV Block, the immediate action in an emergency scenario is clinical monitoring and discontinuation of AV nodal blocking agents, as this condition alone does not require acute emergency pacing."
        ),
        "Second-Degree AV Block - Mobitz I" to RhythmInfo(
            title = "Second-Degree AV Block - Mobitz I",
            definition = "An intermittent AV conduction block characterized by progressive conduction delay before a ventricular beat is dropped.",
            heartRate = "Variable, often slow (atrial rate normal, ventricular rate slower)",
            rhythm = "Irregular",
            pWave = "Regular P waves including an intermittently dropped cycle",
            prInterval = "Progressively prolonged before the dropped QRS",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "The PR interval gradually increases until one P wave is not followed by a QRS complex. The sequence then resets.",
            treatment = "Observation is often sufficient when asymptomatic. Symptomatic bradycardia may require atropine or pacing.",
            immediateAction = "In the event that the patient is confirmed to have Second-Degree AV Block - Mobitz I, the immediate action in an emergency scenario is clinical observation and monitoring, with administration of intravenous atropine or transcutaneous pacing reserved only if symptomatic bradycardia and hypoperfusion occur."
        ),
        "Second-Degree AV Block - Mobitz II" to RhythmInfo(
            title = "Second-Degree AV Block - Mobitz II",
            definition = "An intermittent AV conduction block in which atrial impulses suddenly fail to conduct without progressive PR prolongation.",
            heartRate = "Variable and often slow",
            rhythm = "Irregular",
            pWave = "Regular P waves with intermittent non-conducted P waves",
            prInterval = "Constant on conducted beats",
            qrs = "Often wide (>=120 ms)",
            mainCharacteristics = "Conducted beats have a constant PR interval, while selected P waves suddenly fail to produce a QRS complex.",
            treatment = "Continuous monitoring and pacing may be required because of the risk of progression to complete heart block.",
            immediateAction = "In the event that the patient is confirmed to have Second-Degree AV Block - Mobitz II, the immediate action in an emergency scenario is immediate preparation for transcutaneous pacing (with atropine as a temporary bridge while pacing is initiated) due to the high risk of sudden progression to complete heart block."
        ),
        "Third-Degree AV Block" to RhythmInfo(
            title = "Third-Degree AV Block",
            definition = "Complete failure of atrial impulses to conduct to the ventricles, producing independent atrial and ventricular rhythms.",
            heartRate = "Atrial rate: 60-100 bpm; Ventricular rate: 20-40 bpm (or 40-60 bpm in junctional escape)",
            rhythm = "Atrial and ventricular rhythms are independently regular",
            pWave = "Regular P waves with no fixed relationship to QRS complexes",
            prInterval = "Variable with no consistent relationship",
            qrs = "May be narrow or wide depending on the escape focus",
            mainCharacteristics = "Complete AV dissociation is present with independent P-P and R-R intervals and no consistent P-to-QRS relationship.",
            treatment = "Urgent clinical assessment and pacing support are required. A permanent pacemaker is commonly indicated.",
            immediateAction = "In the event that the patient is confirmed to have Third-Degree AV Block, the immediate action in an emergency scenario is immediate application of transcutaneous pacing and preparation for urgent transvenous pacing to maintain cardiac output, with intravenous atropine or chronotropic infusions used as a temporary bridge."
        ),
        "Atrial Flutter" to RhythmInfo(
            title = "Atrial Flutter",
            definition = "A rapid organized atrial arrhythmia commonly produced by a reentry circuit within the atria.",
            heartRate = "Atrial rate: 250-350 bpm; Ventricular rate depends on AV conduction (commonly 150 bpm with 2:1 block)",
            rhythm = "Often regular when the AV conduction ratio is fixed",
            pWave = "Normal P waves are replaced by flutter F waves",
            prInterval = "Not measurable",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "Continuous sawtooth-like flutter waves are present. Ventricular conduction may occur with fixed ratios such as 2:1 or 4:1.",
            treatment = "Management may include rate control, rhythm control, anticoagulation when indicated, cardioversion, or ablation.",
            immediateAction = "In the event that the patient is confirmed to have Atrial Flutter, the immediate action in an emergency scenario is synchronized electrical cardioversion if the patient is hemodynamically unstable, or pharmacological rate control (e.g., beta-blockers, diltiazem) and anticoagulation assessment if hemodynamically stable."
        ),
        "Atrial Fibrillation" to RhythmInfo(
            title = "Atrial Fibrillation",
            definition = "A chaotic atrial arrhythmia with disorganized electrical activity and loss of coordinated atrial contraction.",
            heartRate = "Atrial rate: 350-600 bpm; Ventricular rate is variable (commonly 100-180 bpm uncontrolled)",
            rhythm = "Irregularly irregular",
            pWave = "No identifiable P waves",
            prInterval = "Not measurable",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "No organized P waves are present. A fibrillatory baseline and irregularly irregular R-R intervals are characteristic.",
            treatment = "Management may include rate control, rhythm control, anticoagulation, cardioversion, or catheter ablation.",
            immediateAction = "In the event that the patient is confirmed to have Atrial Fibrillation, the immediate action in an emergency scenario is immediate synchronized electrical cardioversion if hemodynamically unstable, or intravenous rate-controlling agents (beta-blockers or calcium channel blockers) and anticoagulation evaluation if hemodynamically stable."
        ),
        "Wandering Pacemaker" to RhythmInfo(
            title = "Wandering Pacemaker",
            definition = "An atrial rhythm in which the dominant pacemaker shifts between the sinoatrial node and different atrial locations.",
            heartRate = "Usually 60-100 bpm",
            rhythm = "Irregular",
            pWave = "At least three different P-wave morphologies",
            prInterval = "Variable",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "Different atrial pacemaker locations produce changing P-wave shapes, variable PR intervals, and moderate P-P and R-R variation.",
            treatment = "Usually benign and requires no direct treatment. Treat the underlying condition when present.",
            immediateAction = "In the event that the patient is confirmed to have Wandering Pacemaker, the immediate action in an emergency scenario is clinical observation and reassurance, as this is a benign rhythm that typically does not compromise hemodynamics or require emergency drug therapy."
        ),
        "Supraventricular Tachycardia" to RhythmInfo(
            title = "Supraventricular Tachycardia",
            definition = "A rapid tachyarrhythmia originating above the ventricles, commonly involving atrial or AV nodal electrical circuits.",
            heartRate = "Usually 150-250 bpm",
            rhythm = "Regular",
            pWave = "Often hidden or difficult to identify",
            prInterval = "Usually not measurable",
            qrs = "Narrow (<120 ms)",
            mainCharacteristics = "A rapid and very regular narrow-complex tachycardia. P waves may be hidden within QRS complexes or T waves.",
            treatment = "Management may include vagal maneuvers, adenosine, rate-control medication, synchronized cardioversion, or catheter ablation.",
            immediateAction = "In the event that the patient is confirmed to have Supraventricular Tachycardia, the immediate action in an emergency scenario is vagal maneuvers followed by rapid intravenous adenosine push if hemodynamically stable, or immediate synchronized electrical cardioversion if hemodynamically unstable."
        ),
        "Idioventricular Rhythm" to RhythmInfo(
            title = "Idioventricular Rhythm",
            definition = "A slow ventricular escape rhythm generated when higher pacemakers fail or impulses do not reach the ventricles.",
            heartRate = "Usually 20-40 bpm",
            rhythm = "Regular or slightly irregular",
            pWave = "Usually absent or dissociated from ventricular activity",
            prInterval = "Not measurable",
            qrs = "Wide (>=120 ms)",
            mainCharacteristics = "Slow wide ventricular complexes occur without normal atrial control and function as a ventricular escape rhythm.",
            treatment = "Treat the underlying cause. Severe symptomatic bradycardia or low cardiac output may require pacing support.",
            immediateAction = "In the event that the patient is confirmed to have Idioventricular Rhythm, the immediate action in an emergency scenario is emergent transcutaneous pacing and chronotropic support, while strictly avoiding antiarrhythmic suppression of this essential ventricular escape mechanism."
        ),
        "Accelerated Idioventricular Rhythm" to RhythmInfo(
            title = "Accelerated Idioventricular Rhythm",
            definition = "A ventricular rhythm produced by an ectopic ventricular focus that accelerates above the normal ventricular escape rate.",
            heartRate = "Usually 40-100 bpm",
            rhythm = "Usually regular",
            pWave = "Usually absent or dissociated",
            prInterval = "Not measurable",
            qrs = "Wide (>=120 ms)",
            mainCharacteristics = "Three or more consecutive wide ventricular complexes occur at a rate faster than idioventricular escape rhythm but slower than typical ventricular tachycardia.",
            treatment = "Usually self-limited and well tolerated. Management is primarily directed at the underlying cause.",
            immediateAction = "In the event that the patient is confirmed to have Accelerated Idioventricular Rhythm, the immediate action in an emergency scenario is clinical observation, continuous cardiac monitoring, and treatment of underlying ischemia or reperfusion etiology, avoiding suppressive antiarrhythmic therapy."
        ),
        "Ventricular Tachycardia" to RhythmInfo(
            title = "Ventricular Tachycardia",
            definition = "A rapid ventricular rhythm produced by abnormal electrical activity originating within the ventricles.",
            heartRate = "Usually 100-250 bpm (often >120 bpm)",
            rhythm = "Usually regular in monomorphic VT",
            pWave = "Usually absent or dissociated from QRS complexes",
            prInterval = "Not measurable",
            qrs = "Wide (>=120 ms)",
            mainCharacteristics = "Rapid consecutive wide ventricular complexes with abnormal morphology and no normal relationship to atrial activity.",
            treatment = "Treatment depends on pulse and hemodynamic stability and may include cardioversion, defibrillation during cardiac arrest, antiarrhythmic medication, ICD therapy, or ablation.",
            immediateAction = "In the event that the patient is confirmed to have Ventricular Tachycardia, the immediate action in an emergency scenario is immediate high-energy defibrillation and CPR if pulseless; synchronized cardioversion if unstable with a pulse; or intravenous antiarrhythmic infusion (e.g., amiodarone) if stable with a pulse."
        ),
        "Ventricular Fibrillation" to RhythmInfo(
            title = "Ventricular Fibrillation",
            definition = "A life-threatening ventricular arrhythmia caused by chaotic electrical activity that prevents effective ventricular contraction.",
            heartRate = "Not measurable",
            rhythm = "Chaotic",
            pWave = "Not identifiable",
            prInterval = "Not measurable",
            qrs = "No identifiable QRS complexes",
            mainCharacteristics = "Continuous disorganized electrical activity has changing amplitude and frequency with no organized P waves, QRS complexes, or effective cardiac cycles.",
            treatment = "Immediate CPR and rapid defibrillation are required, followed by advanced cardiac life support and treatment of the underlying cause.",
            immediateAction = "In the event that the patient is confirmed to have Ventricular Fibrillation, the immediate action in an emergency scenario is immediate high-energy unsynchronized defibrillation, high-quality CPR, and execution of the advanced cardiac life support (ACLS) cardiac arrest protocol."
        ),
        "Paced Atrial" to RhythmInfo(
            title = "Paced Atrial",
            definition = "A cardiac rhythm produced by an artificial pacemaker that electrically stimulates the atrium.",
            heartRate = "Programmed pacemaker rate, commonly around 60-70 bpm",
            rhythm = "Regular",
            pWave = "P wave appears immediately after an atrial pacing spike",
            prInterval = "Usually measurable with normal AV conduction",
            qrs = "Usually narrow (<120 ms)",
            mainCharacteristics = "A narrow pacing spike appears immediately before each P wave, followed by AV conduction and a narrow QRS complex.",
            treatment = "Monitor pacemaker function, sensing, capture thresholds, device settings, and battery status.",
            immediateAction = "In the event that the patient is confirmed to have Paced Atrial, the immediate action in an emergency scenario is verification of appropriate pacemaker capture and sensing with vital signs monitoring, requiring no acute emergency medication if hemodynamically stable."
        ),
        "Second-Degree AV Block 2:1" to RhythmInfo(
            title = "Second-Degree AV Block 2:1",
            definition = "An atrioventricular conduction disorder in which only one of every two atrial impulses conducts to the ventricles.",
            heartRate = "Ventricular rate is approximately half the atrial rate (commonly 30-60 bpm)",
            rhythm = "Usually regular with fixed 2:1 conduction",
            pWave = "Two regular P waves are present for each QRS complex",
            prInterval = "Constant on conducted beats",
            qrs = "May be narrow or wide depending on the site of block",
            mainCharacteristics = "One P wave conducts to a QRS complex and the next P wave is blocked, producing a fixed 2:1 relationship.",
            treatment = "Management depends on symptoms and the level of block. Symptomatic bradycardia or high-grade conduction disease may require cardiac pacing.",
            immediateAction = "In the event that the patient is confirmed to have Second-Degree AV Block 2:1, the immediate action in an emergency scenario is intravenous atropine evaluation and immediate readiness for transcutaneous pacing if symptomatic hypoperfusion or hemodynamic instability develops."
        ),
        "Paced Ventricular" to RhythmInfo(
            title = "Paced Ventricular",
            definition = "A cardiac rhythm produced by direct electrical stimulation of the ventricular myocardium by an artificial pacemaker.",
            heartRate = "Programmed pacemaker rate, commonly around 60-80 bpm",
            rhythm = "Regular",
            pWave = "No P wave is required before the paced ventricular complex",
            prInterval = "Not measurable",
            qrs = "Wide and abnormal (>=120 ms)",
            mainCharacteristics = "A narrow ventricular pacing spike immediately precedes each wide and distorted QRS complex. Secondary repolarization is usually discordant.",
            treatment = "Monitor pacemaker sensing and capture, pacing thresholds, battery status, device settings, and ventricular function.",
            immediateAction = "In the event that the patient is confirmed to have Paced Ventricular, the immediate action in an emergency scenario is confirming effective mechanical ventricular capture and peripheral pulse concordance, without initiating acute antiarrhythmic therapy for the artificial wide QRS complexes."
        )
    )

    /**
     * Finds the learning content for an analyzer result.
     * The analyzer has 20 codes and the library has 27 rhythms, so some codes
     * share one entry (for example all PVC patterns use "Premature Ventricular Complex").
     * Returns null when the library has no entry (invalid signal, asystole, bundle branch block).
     */
    fun forResult(result: AnalyzerResult): RhythmInfo? {
        val name = when (result.code) {
            "NORMAL_SINUS" -> "Normal Sinus Rhythm"
            "SINUS_BRADYCARDIA" -> "Sinus Bradycardia"
            "SINUS_TACHYCARDIA" -> "Sinus Tachycardia"
            "SINUS_ARRHYTHMIA" -> "Sinus Arrhythmia"
            "SVT", "PAROXYSMAL_TACHYCARDIA" -> "Supraventricular Tachycardia"
            "ATRIAL_FIBRILLATION" -> "Atrial Fibrillation"
            "ATRIAL_FLUTTER" -> "Atrial Flutter"
            "MISSED_BEAT" -> "Sinus Exit Block"          // one dropped cycle, pause = 2 x RR
            "PVC_ISOLATED", "PVC_MULTIFOCAL", "PVC_COUPLETS",
            "BIGEMINY", "TRIGEMINY" -> "Premature Ventricular Complex"
            "VENTRICULAR_TACHYCARDIA" -> "Ventricular Tachycardia"
            "CHAOTIC" -> "Ventricular Fibrillation"     // possible VF / polymorphic VT
            "VT_RUN" -> {
                // Only wide beats: a slow ventricular rhythm. Mixed with normal beats: a short VT run.
                val onlyVentricular = result.beatTypes.isNotEmpty() && 'N' !in result.beatTypes
                val bpm = result.bpm ?: 0
                when {
                    onlyVentricular && bpm in 1..40 -> "Idioventricular Rhythm"
                    onlyVentricular -> "Accelerated Idioventricular Rhythm"
                    else -> "Ventricular Tachycardia"
                }
            }
            else -> null
        }
        return name?.let { rhythms[it] }
    }
}