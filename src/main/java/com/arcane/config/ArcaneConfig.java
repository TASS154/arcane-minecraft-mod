package com.arcane.config;

import net.minecraftforge.common.ForgeConfigSpec;

public class ArcaneConfig {
  public static final ForgeConfigSpec SPEC;
  public static final ForgeConfigSpec.BooleanValue AFFINITIES_ENABLED;
  public static final ForgeConfigSpec.DoubleValue AFFINITY_MAX_TOTAL;
  public static final ForgeConfigSpec.DoubleValue TOUCH_POWER_BONUS;
  public static final ForgeConfigSpec.IntValue PROJECTILE_MAX_TRIGGERS;
  public static final ForgeConfigSpec.DoubleValue HOMING_DEGREES_PER_LEVEL;
  public static final ForgeConfigSpec.DoubleValue HOMING_CONE_DEGREES;
  public static final ForgeConfigSpec.DoubleValue HOMING_RANGE;
  public static final ForgeConfigSpec.DoubleValue RICOCHET_POWER_LOSS;
  public static final ForgeConfigSpec.DoubleValue FRAGMENT_TOTAL_POWER;
  public static final ForgeConfigSpec.DoubleValue FRAGMENT_MAX_EACH;
  public static final ForgeConfigSpec.IntValue FRAGMENTS_PER_WORLD;
  public static final ForgeConfigSpec.DoubleValue MAX_AMBIENT_POTENCY;
  public static final ForgeConfigSpec.IntValue MAX_RITUAL_SIZE;
  public static final ForgeConfigSpec.IntValue MAX_GLYPHS;
  public static final ForgeConfigSpec.DoubleValue COST_GROWTH;
  public static final ForgeConfigSpec.IntValue COST_FREE_GLYPHS;
  public static final ForgeConfigSpec.DoubleValue RITUAL_POWER_MINOR;
  public static final ForgeConfigSpec.DoubleValue RITUAL_POWER_MEDIUM;
  public static final ForgeConfigSpec.DoubleValue RITUAL_POWER_MAJOR;
  public static final ForgeConfigSpec.DoubleValue RITUAL_MIN_COMPLETENESS;
  public static final ForgeConfigSpec.IntValue RITUAL_MAX_PERCENT;
  public static final ForgeConfigSpec.BooleanValue UNIQUE_OFFERINGS_BREAK_CAP;
  public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> UNIQUE_OFFERINGS;
  public static final ForgeConfigSpec.BooleanValue AREA_HARD_CAPS;
  public static final ForgeConfigSpec.IntValue RAY_RANGE;
  public static final ForgeConfigSpec.DoubleValue RAINFALL_CLOUD_HEIGHT;
  public static final ForgeConfigSpec.DoubleValue RAINFALL_RITUAL_CLOUD_HEIGHT;
  public static final ForgeConfigSpec.IntValue RAINFALL_DROPS_PER_PULSE;
  public static final ForgeConfigSpec.IntValue RAINFALL_WET_TICKS;
  public static final ForgeConfigSpec.IntValue RAINFALL_BLOCKS_PER_PULSE;
  public static final ForgeConfigSpec.IntValue COMPASS_TICKS_PER_BLOCK;
  public static final ForgeConfigSpec.IntValue INK_POT_UNITS;
  public static final ForgeConfigSpec.IntValue INK_UNITS_PER_GLYPH;
  public static final ForgeConfigSpec.BooleanValue AIR_DRAWINGS_NEVER_FADE;
  public static final ForgeConfigSpec.BooleanValue HYDRA_DEVASTATION;
  public static final ForgeConfigSpec.BooleanValue CUTSCENES;
  public static final ForgeConfigSpec.DoubleValue CONTROL_MANA_PER_LEVEL;
  public static final ForgeConfigSpec.IntValue HYDRA_BREAKOUT_SECONDS;
  public static final ForgeConfigSpec.DoubleValue HYDRA_FOOT_RADIUS, HYDRA_STEP_LIMIT, HYDRA_STEP_TICKS, HYDRA_STEP_LIFT, HYDRA_BODY_FOLLOW;
  public static final ForgeConfigSpec.DoubleValue HYDRA_WALK_SWING, HYDRA_WALK_LIFT, HYDRA_WALK_STRIDE, HYDRA_ROAR_LIFT, HYDRA_POSE_RATE;
  public static final ForgeConfigSpec.IntValue CRATER_MAX_RADIUS;
  public static final ForgeConfigSpec.IntValue CRATER_BLOCKS_PER_TICK;
  public static final ForgeConfigSpec.DoubleValue CRATER_SPREAD_SPEED;
  public static final ForgeConfigSpec.IntValue ITEM_EXTRA_DRAWINGS;
  public static final ForgeConfigSpec.IntValue DISPEL_DISARM_SECONDS;
  public static final ForgeConfigSpec.DoubleValue POWER_COST_PER_AFFECTED;
  public static final ForgeConfigSpec.IntValue REVIVE_WINDOW_SECONDS;
  public static final ForgeConfigSpec.DoubleValue REVIVE_HEALTH_SHARE;
  public static final ForgeConfigSpec.DoubleValue CUT_ARMOR_BONUS_PER_POINT;
  public static final ForgeConfigSpec.DoubleValue CUT_HEALTH_FLOOR;
  public static final ForgeConfigSpec.IntValue INK_DAYS_COMMON;
  public static final ForgeConfigSpec.IntValue INK_DAYS_BLOOD;
  public static final ForgeConfigSpec.IntValue INK_DAYS_INVISIBLE;
  public static final ForgeConfigSpec.BooleanValue ELEMENT_INTERACTIONS;
  public static final ForgeConfigSpec.DoubleValue ELEMENT_INTERACTION_STRENGTH;
  public static final ForgeConfigSpec.IntValue MAGE_CAST_INTERVAL_TICKS;
  public static final ForgeConfigSpec.IntValue GRIMOIRE_LOSS_DAYS;
  public static final ForgeConfigSpec.IntValue VOID_SINK_SECONDS;
  public static final ForgeConfigSpec.IntValue DISCOVERY_RANGE;
  public static final ForgeConfigSpec.IntValue DISCOVERY_VIEW_DEGREES;
  public static final ForgeConfigSpec.DoubleValue SEALED_CHAMBER_CHANCE;
  public static final ForgeConfigSpec.DoubleValue RUINS_CHANCE;
  public static final ForgeConfigSpec.DoubleValue RUIN_WAVE_RADIUS;
  public static final ForgeConfigSpec.DoubleValue CRYSTAL_AREA_CAP;
  public static final ForgeConfigSpec.DoubleValue FLIGHT_MANA_PER_TICK;
  public static final ForgeConfigSpec.DoubleValue CRYSTAL_POISON_DAMAGE;
  public static final ForgeConfigSpec.DoubleValue CRYSTAL_WILD_CAST_MAX;
  public static final ForgeConfigSpec.DoubleValue CRYSTAL_FRAGMENT_CHANCE;
  public static final ForgeConfigSpec.DoubleValue CRYSTAL_FRAGMENT_RADIUS;
  public static final ForgeConfigSpec.DoubleValue CRYSTAL_FRAGMENT_NEAR_MULTIPLIER;
  public static final ForgeConfigSpec.DoubleValue CRYSTAL_FRAGMENT_CARRY_MULTIPLIER;
  public static final ForgeConfigSpec.DoubleValue CRYSTAL_EXPOSURE_FALL_RATE;
  public static final ForgeConfigSpec.IntValue CRYSTAL_EXPOSURE_WEAKNESS_SECONDS;
  public static final ForgeConfigSpec.IntValue CRYSTAL_EXPOSURE_POISON_SECONDS;
  public static final ForgeConfigSpec.IntValue CRYSTAL_EXPOSURE_ZONE_STEP_SECONDS;
  public static final ForgeConfigSpec.IntValue CRYSTAL_SILK_ZONE_LOSS;
  public static final ForgeConfigSpec.DoubleValue MANA_PER_GLYPH;
  public static final ForgeConfigSpec.DoubleValue MANA_SURGE_MULTIPLIER;
  public static final ForgeConfigSpec.DoubleValue MANA_VESSEL_BONUS;
  public static final ForgeConfigSpec.IntValue MANA_SURGE_TICKS;
  public static final ForgeConfigSpec.IntValue MANA_VESSEL_TICKS;
  public static final ForgeConfigSpec.BooleanValue SCARS_ENABLED;
  public static final ForgeConfigSpec.IntValue SCAR_LIFETIME_TICKS;
  public static final ForgeConfigSpec.BooleanValue WORLD_ALTERING_SPELLS;
  public static final ForgeConfigSpec.BooleanValue BLOCK_BREAKING_SPELLS;
  public static final ForgeConfigSpec.BooleanValue POCKET_ENABLED;
  public static final ForgeConfigSpec.IntValue POCKET_SLOTS;
  public static final ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> POCKET_BLOCKED_ITEMS;
  public static final ForgeConfigSpec.BooleanValue RESTORE_ENABLED;
  public static final ForgeConfigSpec.IntValue RESTORE_WINDOW_SECONDS;
  public static final ForgeConfigSpec.IntValue RESTORE_MAX_BLOCKS;
  public static final ForgeConfigSpec.IntValue RESTORE_JOURNAL_CAP;
  public static final ForgeConfigSpec.IntValue RESTORE_SCRATCH_CHUNKS;
  public static final ForgeConfigSpec.IntValue RESTORE_NATURAL_MAX_BLOCKS;
  public static final ForgeConfigSpec.IntValue RESTORE_NATURAL_BLOCKS_PER_TICK;
  public static final ForgeConfigSpec.DoubleValue RESTORE_MANA_PER_NATURAL_BLOCK;
  public static final ForgeConfigSpec.IntValue RESTORE_UNCLASSIFIED_CAP;
  public static final ForgeConfigSpec.DoubleValue FX_QUALITY;
  public static final ForgeConfigSpec.IntValue SPELL_MAX_DEPTH;
  public static final ForgeConfigSpec.IntValue SPELL_MAX_EXECUTIONS_PER_TICK;
  public static final ForgeConfigSpec.IntValue FX_MAX_PARTICLES_PER_CAST;
  public static final ForgeConfigSpec.IntValue RESTORE_BLOCKS_PER_TICK;
  public static final ForgeConfigSpec.DoubleValue CHARGE_MAX_SCALE;
  public static final ForgeConfigSpec.DoubleValue HOLD_DRAIN_PER_SECOND;
  public static final ForgeConfigSpec.BooleanValue BLAST_DROPS_LOOT;
  public static final ForgeConfigSpec.DoubleValue RESTORE_MANA_PER_BLOCK;
  public static final ForgeConfigSpec.BooleanValue CHORUS_ENABLED;
  public static final ForgeConfigSpec.DoubleValue CHORUS_RADIUS;
  public static final ForgeConfigSpec.IntValue CHORUS_WINDOW_TICKS;
  public static final ForgeConfigSpec.IntValue CHORUS_MAX_PARTICIPANTS;

  static {
    ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
    MAX_AMBIENT_POTENCY = builder.comment("Maximum ambient potency multiplier").defineInRange("maxAmbientPotency", 32.0, 1.0, 64.0);
    MAX_RITUAL_SIZE = builder.comment("Maximum ritual size in blocks").defineInRange("maxRitualSize", 64, 8, 128);
    MAX_GLYPHS = builder.comment("Maximum glyphs in one spell").defineInRange("maxGlyphsPerSpell", 10, 3, 24);
    COST_GROWTH = builder.comment("Mana cost multiplier per glyph beyond the free ones (exponential growth). PROVISIONAL balance value")
        .defineInRange("costGrowthPerGlyph", 1.3, 1.0, 3.0);
    COST_FREE_GLYPHS = builder.comment("Glyphs that do not add to the exponential surcharge")
        .defineInRange("costFreeGlyphs", 3, 0, 24);
    RITUAL_POWER_MINOR = builder.comment("Power multiplier of a minor ritual (radius 4 circle). PROVISIONAL balance value")
        .defineInRange("ritualPowerMinor", 1.5, 1.0, 100.0);
    RITUAL_POWER_MEDIUM = builder.comment("Power multiplier of a medium ritual (radius 8). PROVISIONAL")
        .defineInRange("ritualPowerMedium", 3.0, 1.0, 100.0);
    RITUAL_POWER_MAJOR = builder.comment("Power multiplier of a major ritual (radius 16). PROVISIONAL")
        .defineInRange("ritualPowerMajor", 10.0, 1.0, 100.0);
    RITUAL_MAX_PERCENT = builder.comment("Maximum total ritual value in percent (circle size + offerings, after the legendary doubling). 0 = no limit")
        .defineInRange("ritualMaxPercent", 1500, 0, 1000000);
    UNIQUE_OFFERINGS_BREAK_CAP = builder.comment("An offering that is a unique item (see uniqueOfferings) lifts the ritualMaxPercent limit for that ritual")
        .define("uniqueOfferingsBreakCap", true);
    UNIQUE_OFFERINGS = builder.comment("Item ids counted as unique offerings (one per world, non-renewable)")
        .defineList("uniqueOfferings", java.util.List.of("minecraft:dragon_head", "minecraft:dragon_egg", "minecraft:elytra"), o -> o instanceof String);
    RAY_RANGE = builder.comment("Range in blocks of the Ray glyph (pseudo-infinite by default; the aim stops at the first block or creature, or at the loaded world edge)")
        .defineInRange("rayRange", 512, 8, 4096);
    RAINFALL_CLOUD_HEIGHT = builder.comment("Rainfall (Chuva): height in blocks of the cloud above the aimed ground. Under a roof lower than this, the cloud drops to 1 block below the roof. Provisional")
        .defineInRange("rainfallCloudHeight", 8.0, 2.0, 16.0);
    RAINFALL_RITUAL_CLOUD_HEIGHT = builder.comment("Rainfall in a ritual: height in blocks of the cloud above the altar. Provisional")
        .defineInRange("rainfallRitualCloudHeight", 12.0, 2.0, 24.0);
    RAINFALL_DROPS_PER_PULSE = builder.comment("Rainfall: ground impact points per pulse (one per second of the cloud). Provisional")
        .defineInRange("rainfallDropsPerPulse", 3, 0, 12);
    RAINFALL_WET_TICKS = builder.comment("Rainfall: ticks a creature stays wet after each drop that reaches it (20 = one second). Not applied with Fire. Provisional")
        .defineInRange("rainfallWetTicks", 100, 20, 1200);
    RAINFALL_BLOCKS_PER_PULSE = builder.comment("Rainfall: most blocks per pulse that the rain puts out (fire) or waters (farmland), when the world may be altered. Provisional")
        .defineInRange("rainfallBlocksPerPulse", 24, 0, 256);
    COMPASS_TICKS_PER_BLOCK = builder.comment("Ticks the Arcane Compass takes per block of circle radius to draw it (20 = one second). 0 = instant")
        .defineInRange("compassTicksPerBlock", 12, 0, 200);
    ITEM_EXTRA_DRAWINGS = builder.comment("Drawings an object accepts ABOVE its capacity (small = 1, large = 2). Each extra drawing makes it unstable: unpredictable power and a chance to break on use. 0 = never exceed the capacity")
        .defineInRange("itemExtraDrawings", 2, 0, 20);
    DISPEL_DISARM_SECONDS = builder.comment("Seconds a drawing WITH Persistence stays disarmed after Dispel (it comes back by itself). Drawings without Persistence are destroyed. PROVISIONAL (QA rodada 5)")
        .defineInRange("dispelDisarmSeconds", 60, 0, 3600);
    POWER_COST_PER_AFFECTED = builder.comment("Multiplier of the Power glyph's mana cost for each glyph it affects (approved in QA rodada 3, item 6)")
        .defineInRange("powerCostPerAffected", 1.5, 1.0, 10.0);
    INK_DAYS_COMMON = builder.comment("In-game days a drawing in common ink lasts before it fades. 0 = never")
        .defineInRange("inkDaysCommon", 10, 0, 100000);
    INK_DAYS_BLOOD = builder.comment("In-game days a drawing in blood ink lasts before it fades. 0 = never")
        .defineInRange("inkDaysBlood", 20, 0, 100000);
    INK_DAYS_INVISIBLE = builder.comment("In-game days a drawing in invisible ink lasts before it fades. 0 = never")
        .defineInRange("inkDaysInvisible", 7, 0, 100000);
    CRATER_MAX_RADIUS = builder.comment("Largest crater radius of a destructive explosion when areaHardCaps is OFF (with it ON the crater stops at 24). 0 = no limit. A sphere of radius R holds about 4.2 R^3 blocks: 128 is ~9 million")
        .defineInRange("craterMaxRadius", 128, 0, 4096);
    CRATER_BLOCKS_PER_TICK = builder.comment("Blocks a big crater removes per server tick (the rest is spread over the next ticks so the server does not freeze)")
        .defineInRange("craterBlocksPerTick", 10000, 500, 1000000);
    CRATER_SPREAD_SPEED = builder.comment("How fast (blocks per tick) the shockwave of a crater spreads from its centre: the crater opens from the inside out instead of all at once. 1.0 = a radius-20 crater takes 1 second")
        .defineInRange("craterSpreadSpeed", 1.0, 0.1, 64.0);
    INK_POT_UNITS = builder.comment("Units of ink in one pot (a drawing costs inkUnitsPerGlyph units per glyph; a partly used pot keeps what is left)")
        .defineInRange("inkPotUnits", 24, 1, 10000);
    INK_UNITS_PER_GLYPH = builder.comment("Ink units each glyph of a drawing costs")
        .defineInRange("inkUnitsPerGlyph", 1, 1, 1000);
    AIR_DRAWINGS_NEVER_FADE = builder.comment("true = drawings made in the air with the Phoenix Pen never fade (ignores the ink's days). false = they last as long as their ink")
        .define("airDrawingsNeverFade", false);
    CONTROL_MANA_PER_LEVEL = builder.comment("Control spells (petrify, freeze, sleep, fear, silence, levitate, curse, seal) need the caster's MAX mana to reach this much per creature level (max health + 2 x armor). Against players, the two max manas are compared. Below 100% the effect is weaker, below 50% the target resists. Bosses always resist. 0 = no levels for creatures")
        .defineInRange("controlManaPerLevel", 1.0, 0.0, 10.0);
    HYDRA_DEVASTATION = builder.comment("true = awake Hydras of stage 5 or more destroy the terrain (craters, fire, storms) and can burst out of their lair. Also needs the mobGriefing game rule")
        .define("hydraDevastation", true);
    CUTSCENES = builder.comment("true = casting an original glyph (Stop Time, Rewind, Spatial Collapse...) sends the caster a short cutscene (black bars, FOV). The client option 'cutscenes' can still turn it off per player")
        .define("cutscenes", true);
    HYDRA_BREAKOUT_SECONDS = builder.comment("Seconds an awake Hydra of stage 5+ stays in its lair before it digs its way to the surface (it leaves sooner if nobody fights it for a third of this time)")
        .defineInRange("hydraBreakoutSeconds", 180, 10, 36000);
    HYDRA_FOOT_RADIUS = builder.comment("Hydra legs (visual): multiplier of how far apart the resting footholds are (1 = the model's legs)")
        .defineInRange("hydraFootRadius", 1.0, 0.5, 2.0);
    HYDRA_STEP_LIMIT = builder.comment("Hydra legs (visual): a foot only steps to a new foothold when its planted point is farther than this from its resting point, in Hydra scales (the stage scale)")
        .defineInRange("hydraStepLimit", 0.45, 0.1, 2.0);
    HYDRA_STEP_TICKS = builder.comment("Hydra legs (visual): ticks a step takes (the foot lifts, moves and lands, interpolated)")
        .defineInRange("hydraStepTicks", 8.0, 2.0, 40.0);
    HYDRA_STEP_LIFT = builder.comment("Hydra legs (visual): how high the foot rises during a step, in Hydra scales")
        .defineInRange("hydraStepLift", 0.12, 0.0, 1.0);
    HYDRA_BODY_FOLLOW = builder.comment("Hydra body (visual): the most the body rises or sinks to follow the average height of its footholds, in Hydra scales")
        .defineInRange("hydraBodyFollow", 0.8, 0.0, 3.0);
    HYDRA_WALK_SWING = builder.comment("Hydra walk (visual, Blockbench models): how far each thigh swings forward and back, in degrees")
        .defineInRange("hydraWalkSwing", 24.0, 0.0, 60.0);
    HYDRA_WALK_LIFT = builder.comment("Hydra walk (visual, Blockbench models): how much the knee folds while the foot is carried forward, in degrees")
        .defineInRange("hydraWalkLift", 32.0, 0.0, 80.0);
    HYDRA_WALK_STRIDE = builder.comment("Hydra walk (visual, Blockbench models): blocks walked per full step cycle, in leg lengths (larger = slower steps)")
        .defineInRange("hydraWalkStride", 1.3, 0.3, 4.0);
    HYDRA_ROAR_LIFT = builder.comment("Hydra roar (visual, Blockbench models): how far the necks rise over the whole neck while roaring, in degrees")
        .defineInRange("hydraRoarLift", 40.0, 0.0, 90.0);
    HYDRA_POSE_RATE = builder.comment("Hydra poses (visual, Blockbench models): how fast roar, bite and walk blend in and out (fraction of the gap closed per tick, 0.05 = slow, 0.5 = fast)")
        .defineInRange("hydraPoseRate", 0.18, 0.02, 1.0);
    AREA_HARD_CAPS = builder.comment("Keep the fixed maximum radius of area spells/forms (24 to 64 blocks). false = no fixed maximum, only the crystal and charge limits apply")
        .define("areaHardCaps", true);
    RITUAL_MIN_COMPLETENESS = builder.comment("Fraction of the circle's traces that must be drawn for a ritual to work")
        .defineInRange("ritualMinCompleteness", 0.85, 0.3, 1.0);
    ELEMENT_INTERACTIONS = builder.comment("Elements interact with the environment (storm stronger in rain, fire weaker when wet...)")
        .define("elementInteractions", true);
    ELEMENT_INTERACTION_STRENGTH = builder.comment("Scale of the element interaction bonuses (0 = none, 1 = default)")
        .defineInRange("elementInteractionStrength", 1.0, 0.0, 3.0);
    MAGE_CAST_INTERVAL_TICKS = builder.comment("Ticks between NPC mage casts").defineInRange("mageCastIntervalTicks", 80, 10, 1200);
    GRIMOIRE_LOSS_DAYS = builder.comment("Days of reduced mana after losing the grimoire (PROVISIONAL)").defineInRange("grimoireLossDays", 3, 0, 30);
    VOID_SINK_SECONDS = builder.comment("Seconds a fallen grimoire stays inside a void sphere (Colapso Espacial) before going to the marked point in the void (PROVISIONAL, QA rodada 5)").defineInRange("voidSinkSeconds", 60, 1, 600);
    DISCOVERY_RANGE = builder.comment("Blocks in which a player can witness an effect or a mage casting and learn the glyphs (PROVISIONAL, QA rodada 5)").defineInRange("discoveryRange", 32, 1, 128);
    DISCOVERY_VIEW_DEGREES = builder.comment("Full width of the field of view that counts as seeing a visual effect (PROVISIONAL, QA rodada 5)").defineInRange("discoveryViewDegrees", 90, 10, 180);
    RUINS_CHANCE = builder.comment("Chance per newly generated Overworld chunk of underground Arcane Ruins (a 4-8 room dungeon with themed loot; 0 disables)").defineInRange("ruinsChance", 0.0025, 0.0, 1.0);
    RUIN_WAVE_RADIUS = builder.comment("Blocks around the first Ruin Guardian's death within which players read the wave text (\"O arcano do mundo foi desbalanceado\"); the wave never damages (PROVISIONAL, QA rodada 2 item 3)").defineInRange("ruinWaveRadius", 32.0, 4.0, 128.0);
    SEALED_CHAMBER_CHANCE = builder.comment("Chance per newly generated Overworld chunk of an underground sealed-creature chamber (0 disables)").defineInRange("sealedChamberChance", 0.008, 0.0, 1.0);
    FLIGHT_MANA_PER_TICK = builder.comment("Mana drained every tick while the Float flight lasts, per block/tick of flight speed (0 = free flight) (PROVISIONAL)").defineInRange("flightManaPerTick", 0.25, 0.0, 10.0);
    CRYSTAL_AREA_CAP = builder.comment("Ceiling of the crystal's multiplier on spell radius/area (the zone multiplier goes up to 32). 0 = no ceiling").defineInRange("crystalAreaCap", 32.0, 0.0, 64.0);
    CRYSTAL_POISON_DAMAGE = builder.comment("Mana Poisoning damage multiplier near crystals (1 = base)").defineInRange("crystalPoisonDamage", 1.0, 0.0, 20.0);
    CRYSTAL_WILD_CAST_MAX = builder.comment("Max chance (percent per second, at the innermost zone) of a random grimoire spell firing near a crystal; each second a percentage up to the zone limit is drawn (0 disables)").defineInRange("crystalWildCastMaxPercent", 30.0, 0.0, 100.0);
    CRYSTAL_FRAGMENT_CHANCE = builder.comment("Chance (0-1) that breaking a mana crystal without Silk Touch also drops a fragment (PROVISIONAL, QA rodada 5 item 5, aprovado em 20%)").defineInRange("crystalFragmentChance", 0.2, 0.0, 1.0);
    CRYSTAL_FRAGMENT_RADIUS = builder.comment("Blocks around a player within which a ground fragment (or a fragment in a non-container entity such as an item frame) boosts his mana regeneration and potency (PROVISIONAL)").defineInRange("crystalFragmentRadius", 8.0, 1.0, 64.0);
    CRYSTAL_FRAGMENT_NEAR_MULTIPLIER = builder.comment("Mana regeneration and potency multiplier from a fragment on the ground or in a non-container entity near the player (PROVISIONAL)").defineInRange("crystalFragmentNearMultiplier", 1.5, 1.0, 10.0);
    CRYSTAL_FRAGMENT_CARRY_MULTIPLIER = builder.comment("Mana regeneration and potency multiplier from a fragment in the player's own inventory (PROVISIONAL)").defineInRange("crystalFragmentCarryMultiplier", 2.0, 1.0, 10.0);
    CRYSTAL_EXPOSURE_FALL_RATE = builder.comment("How much faster the exposure counter falls than it rises, when the player is no longer near or carrying a fragment (QA: 4x) (PROVISIONAL)").defineInRange("crystalExposureFallRate", 4.0, 1.0, 20.0);
    CRYSTAL_EXPOSURE_WEAKNESS_SECONDS = builder.comment("Exposure counter (seconds) at which Weakness I starts (PROVISIONAL)").defineInRange("crystalExposureWeaknessSeconds", 300, 1, 86400);
    CRYSTAL_EXPOSURE_POISON_SECONDS = builder.comment("Exposure counter (seconds) at which Mana Poisoning of zone 1 starts (PROVISIONAL)").defineInRange("crystalExposurePoisonSeconds", 900, 1, 86400);
    CRYSTAL_EXPOSURE_ZONE_STEP_SECONDS = builder.comment("Extra exposure counter (seconds) for each further poisoning zone, up to zone 5 (PROVISIONAL)").defineInRange("crystalExposureZoneStepSeconds", 600, 1, 86400);
    CRYSTAL_SILK_ZONE_LOSS = builder.comment("Zones lost by a crystal mined with Silk Touch: its zone multiplier and its poisoning use zone minus this (1 = cap of 16x instead of 32x) (PROVISIONAL, QA rodada 5 item 5)").defineInRange("crystalSilkZoneLoss", 1, 0, 4);
    MANA_PER_GLYPH = builder.comment("Extra max mana per discovered glyph (partial knowledge or better) (PROVISIONAL)").defineInRange("manaPerGlyph", 1.5, 0.0, 50.0);
    MANA_SURGE_MULTIPLIER = builder.comment("Mana regeneration multiplier while under the Mana Surge potion (PROVISIONAL)").defineInRange("manaSurgeMultiplier", 4.0, 1.0, 50.0);
    MANA_VESSEL_BONUS = builder.comment("Max mana bonus of the Mana Vessel potion, as a fraction of the base max (PROVISIONAL)").defineInRange("manaVesselBonus", 0.5, 0.0, 10.0);
    MANA_SURGE_TICKS = builder.comment("Duration of the Mana Surge potion, in ticks").defineInRange("manaSurgeTicks", 6000, 20, 1728000);
    MANA_VESSEL_TICKS = builder.comment("Duration of the Mana Vessel potion, in ticks").defineInRange("manaVesselTicks", 6000, 20, 1728000);
    SCARS_ENABLED = builder.comment("Powerful spells leave temporary scars in the world").define("scarsEnabled", true);
    SCAR_LIFETIME_TICKS = builder.comment("How long a world scar lasts, in ticks (PROVISIONAL)").defineInRange("scarLifetimeTicks", 24000, 200, 1728000);
    WORLD_ALTERING_SPELLS = builder.comment("Spells may place or change blocks (barriers, fire, ice, growth...). Turn off on servers that want no terrain changes")
        .define("worldAlteringSpells", true);
    BLOCK_BREAKING_SPELLS = builder.comment("Spells may destroy blocks (Dig, Cut, Damage on fragile blocks). Turn off to protect builds")
        .define("blockBreakingSpells", true);
    POCKET_ENABLED = builder.comment("Arcane Pocket: a per-player ender-chest-like storage opened by the Pocket glyph").define("pocketEnabled", true);
    POCKET_SLOTS = builder.comment("Usable slots of the Arcane Pocket (half of a small chest = 13; the menu shows 2 rows and the rest stay locked)").defineInRange("pocketSlots", 13, 1, 18);
    POCKET_BLOCKED_ITEMS = builder.comment("Item ids that cannot go in the Pocket (shulker boxes, the grimoire and pages are always blocked)")
        .defineList("pocketBlockedItems", java.util.List.of("minecraft:bundle"), o -> o instanceof String);
    RESTORE_ENABLED = builder.comment("Restore glyph: recompose blocks that spells destroyed recently").define("restoreEnabled", true);
    RESTORE_WINDOW_SECONDS = builder.comment("How long a destroyed block stays restorable (PROVISIONAL)").defineInRange("restoreWindowSeconds", 120, 5, 3600);
    RESTORE_MAX_BLOCKS = builder.comment("Max blocks one Restore cast recomposes (PROVISIONAL)").defineInRange("restoreMaxBlocksPerCast", 1024, 1, 8192);
    RESTORE_BLOCKS_PER_TICK = builder.comment("Blocks Restore puts back per tick (they return gradually, newest first) (PROVISIONAL)").defineInRange("restoreBlocksPerTick", 6, 1, 64);
    CHARGE_MAX_SCALE = builder.comment("Highest power multiplier a Charge cast can reach; there is no time limit, only mana (PROVISIONAL). 0 = no ceiling").defineInRange("chargeMaxScale", 6.0, 0.0, 1000.0);
    HOLD_DRAIN_PER_SECOND = builder.comment("Hold mode: fraction of the spell mana cost drained per second while the key is held (PROVISIONAL)").defineInRange("holdDrainPerSecond", 0.6, 0.0, 10.0);
    RESTORE_JOURNAL_CAP = builder.comment("Max journal entries per dimension (player-built blocks only); the oldest are dropped first").defineInRange("restoreJournalCap", 4096, 64, 65536);
    RESTORE_SCRATCH_CHUNKS = builder.comment("Natural terrain: chunks kept in the reserve level before it is rebuilt from the seed (PROVISIONAL)").defineInRange("restoreScratchChunks", 256, 16, 4096);
    RESTORE_NATURAL_MAX_BLOCKS = builder.comment("Natural terrain: max blocks one Restore cast recomposes (separate from the player-built cap) (PROVISIONAL)").defineInRange("restoreNaturalMaxBlocksPerCast", 32768, 1, 262144);
    RESTORE_NATURAL_BLOCKS_PER_TICK = builder.comment("Natural terrain: blocks Restore puts back per tick (PROVISIONAL)").defineInRange("restoreNaturalBlocksPerTick", 128, 1, 4096);
    RESTORE_MANA_PER_NATURAL_BLOCK = builder.comment("Extra mana per natural-terrain block recomposed by Restore (PROVISIONAL)").defineInRange("restoreManaPerNaturalBlock", 0.01, 0.0, 20.0);
    RESTORE_UNCLASSIFIED_CAP = builder.comment("Blocks destroyed before the original terrain of their chunk is known, kept with their old state until classified (PROVISIONAL)").defineInRange("restoreUnclassifiedCap", 262144, 1024, 4194304);
    RESTORE_MANA_PER_BLOCK = builder.comment("Extra mana per block actually recomposed by Restore, on top of the glyph cost (PROVISIONAL)").defineInRange("restoreManaPerBlock", 0.3, 0.0, 20.0);
    BLAST_DROPS_LOOT = builder.comment("If true, blocks destroyed by explosions and other destructive spells drop items (Dig always does). Those blocks are then NOT recorded for Restore, to avoid a loot exploit")
        .define("blastDropsLoot", false);
    CHORUS_ENABLED = builder.comment("Chorus modifier: spells that need several players casting together").define("chorusEnabled", true);
    CHORUS_RADIUS = builder.comment("Radius (blocks) of the chorus circle around the first caster (PROVISIONAL)").defineInRange("chorusRadius", 8.0, 2.0, 32.0);
    CHORUS_WINDOW_TICKS = builder.comment("Ticks the others have to cast after the first caster opens the chorus (PROVISIONAL)").defineInRange("chorusWindowTicks", 60, 10, 400);
    CHORUS_MAX_PARTICIPANTS = builder.comment("Max players counted in one chorus").defineInRange("chorusMaxParticipants", 5, 2, 16);
    FX_QUALITY = builder.comment("Element effect particles: multiplier on every burst the server sends (0.25 = sparse, 1 = normal, 2 = dense). Visual only")
        .defineInRange("fxQuality", 1.0, 0.25, 2.0);
    FX_MAX_PARTICLES_PER_CAST = builder.comment("Ceiling of element effect particles one source (caster) may send per tick, whatever the radius. Visual only")
        .defineInRange("fxMaxParticlesPerCast", 400, 16, 4096);
    SPELL_MAX_DEPTH = builder.comment("How many spells may fire from inside another spell in a chain (armor, drawn creatures, On Hurt, Chorus, zones). Deeper ones are dropped")
        .defineInRange("spellMaxDepth", 8, 2, 64);
    SPELL_MAX_EXECUTIONS_PER_TICK = builder.comment("Spell segments the whole server may run per tick; the rest of that tick is dropped (protects against feedback loops)")
        .defineInRange("spellMaxExecutionsPerTick", 512, 32, 100000);
    AFFINITIES_ENABLED = builder.comment("Creatures have elemental affinities (data/arcane/affinities/*.json): weaknesses, resistances and immunities to the element of the effect that hurts them")
        .define("affinitiesEnabled", true);
    AFFINITY_MAX_TOTAL = builder.comment("Ceiling of affinity x element reaction bonus on one hit (2 = at most double damage from both together). Only limits bonuses (PROVISIONAL)")
        .defineInRange("affinityMaxTotal", 2.0, 1.0, 10.0);
    TOUCH_POWER_BONUS = builder.comment("Touch form: contact multiplies the strength of the spell's effects (damage, heal, duration...) by this (PROVISIONAL, docs/PERGUNTAS.md)")
        .defineInRange("touchPowerBonus", 1.25, 1.0, 2.0);
    PROJECTILE_MAX_TRIGGERS = builder.comment("Projectile modifiers: most hits (final hit + bounces + fragments) one projectile may trigger; extra fragments, then bounces, are dropped (PROVISIONAL)")
        .defineInRange("projectileMaxTriggers", 8, 1, 32);
    HOMING_DEGREES_PER_LEVEL = builder.comment("Homing: degrees the projectile may turn per tick, per level of the glyph (PROVISIONAL)")
        .defineInRange("homingDegreesPerLevel", 3.0, 0.5, 30.0);
    HOMING_CONE_DEGREES = builder.comment("Homing: half-angle of the cone ahead where targets are searched (PROVISIONAL)")
        .defineInRange("homingConeDegrees", 35.0, 5.0, 90.0);
    HOMING_RANGE = builder.comment("Homing: how far (blocks) targets are searched (PROVISIONAL)")
        .defineInRange("homingRange", 16.0, 2.0, 64.0);
    RICOCHET_POWER_LOSS = builder.comment("Ricochet: fraction of power lost at each bounce (PROVISIONAL)")
        .defineInRange("ricochetPowerLoss", 0.25, 0.0, 0.9);
    FRAGMENT_TOTAL_POWER = builder.comment("Fragment: total power of all fragments together, as a fraction of the original (PROVISIONAL)")
        .defineInRange("fragmentTotalPower", 1.2, 0.1, 4.0);
    FRAGMENT_MAX_EACH = builder.comment("Fragment: most power one fragment may have, as a fraction of the original (PROVISIONAL)")
        .defineInRange("fragmentMaxEach", 0.5, 0.05, 1.0);
    FRAGMENTS_PER_WORLD = builder.comment("Fragment: most fragments alive at once in one world; new ones beyond it are not spawned (PROVISIONAL)")
        .defineInRange("fragmentsPerWorld", 64, 0, 1024);
    REVIVE_WINDOW_SECONDS = builder.comment("Revive Player: seconds after a death in which a caster can still bring the player back (PROVISIONAL, QA rodada 5 item 6)")
        .defineInRange("reviveWindowSeconds", 120, 5, 3600);
    REVIVE_HEALTH_SHARE = builder.comment("Revive Player: share of max health the revived player comes back with (PROVISIONAL)")
        .defineInRange("reviveHealthShare", 0.5, 0.05, 1.0);
    CUT_ARMOR_BONUS_PER_POINT = builder.comment("Cut: extra damage per armor point of the target, as a fraction of the base (PROVISIONAL, QA rodada 5 item 7)")
        .defineInRange("cutArmorBonusPerPoint", 0.05, 0.0, 1.0);
    CUT_HEALTH_FLOOR = builder.comment("Cut: least share of the damage kept by a target at 0% health; damage scales with remaining health above it (PROVISIONAL)")
        .defineInRange("cutHealthFloor", 0.25, 0.0, 1.0);
    SPEC = builder.build();
  }
}
