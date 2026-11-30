package com.arcane.discovery;

/**
 * GERADO por tools/gen_discovery.py a partir de docs/PLANILHA_DESCOBERTA.md. Nao edite a mao.
 * Em qual coluna cada efeito cai: quem descobre um glifo de efeito depende disso (QA rodada 5).
 */
public final class DiscoveryColumns {
  private DiscoveryColumns() {}

  public enum Column { SEEN, OTHERS, SELF }

  /** Coluna do efeito (id sem o namespace), ou null se a planilha nao o classificou. */
  public static Column of(String effectPath) {
    return switch (effectPath) {
      case "baptize" -> Column.SEEN;
      case "bubbles" -> Column.SEEN;
      case "glow_item" -> Column.SEEN;
      case "decoy" -> Column.SEEN;
      case "weather" -> Column.SEEN;
      case "harvest" -> Column.SEEN;
      case "cook" -> Column.SEEN;
      case "grow" -> Column.SEEN;
      case "starry_sky" -> Column.SEEN;
      case "tickle" -> Column.SEEN;
      case "eclipse" -> Column.SEEN;
      case "emit_signal" -> Column.SEEN;
      case "dig" -> Column.SEEN;
      case "rumble" -> Column.SEEN;
      case "arcane_fireworks" -> Column.SEEN;
      case "illusion" -> Column.SEEN;
      case "ignite" -> Column.SEEN;
      case "gravity_inversion" -> Column.SEEN;
      case "invisible" -> Column.SEEN;
      case "light" -> Column.SEEN;
      case "melody" -> Column.SEEN;
      case "time_stop" -> Column.SEEN;
      case "petrify" -> Column.SEEN;
      case "twirl" -> Column.SEEN;
      case "paired_portal" -> Column.SEEN;
      case "flower_trail" -> Column.SEEN;
      case "restore" -> Column.SEEN;
      case "reveal" -> Column.SEEN;
      case "seal_bench" -> Column.SEEN;
      case "playful_shadow" -> Column.SEEN;
      case "lock" -> Column.SEEN;
      case "annihilate" -> Column.OTHERS;
      case "warm" -> Column.OTHERS;
      case "attract" -> Column.OTHERS;
      case "blind" -> Column.OTHERS;
      case "space_collapse" -> Column.OTHERS;
      case "freeze" -> Column.OTHERS;
      case "counterspell" -> Column.OTHERS;
      case "contagion" -> Column.OTHERS;
      case "cut" -> Column.OTHERS;
      case "damage" -> Column.OTHERS;
      case "wither" -> Column.OTHERS;
      case "dispel" -> Column.OTHERS;
      case "donate_mana" -> Column.OTHERS;
      case "warp" -> Column.OTHERS;
      case "drain_mana" -> Column.OTHERS;
      case "electrify" -> Column.OTHERS;
      case "link" -> Column.OTHERS;
      case "push" -> Column.OTHERS;
      case "darkness" -> Column.OTHERS;
      case "explode" -> Column.OTHERS;
      case "blast" -> Column.OTHERS;
      case "fire" -> Column.OTHERS;
      case "gravity" -> Column.OTHERS;
      case "charge" -> Column.OTHERS;
      case "slow" -> Column.OTHERS;
      case "read_item" -> Column.OTHERS;
      case "levitate" -> Column.OTHERS;
      case "curse" -> Column.OTHERS;
      case "mark" -> Column.OTHERS;
      case "fear" -> Column.OTHERS;
      case "wet" -> Column.OTHERS;
      case "herd" -> Column.OTHERS;
      case "taunt" -> Column.OTHERS;
      case "trail" -> Column.OTHERS;
      case "reanimate" -> Column.OTHERS;
      case "revive" -> Column.OTHERS;
      case "lifesteal" -> Column.OTHERS;
      case "satellites" -> Column.OTHERS;
      case "dry" -> Column.OTHERS;
      case "seal_creature" -> Column.OTHERS;
      case "silence" -> Column.OTHERS;
      case "sleep" -> Column.OTHERS;
      case "telekinesis" -> Column.OTHERS;
      case "life_transfer" -> Column.OTHERS;
      case "swap" -> Column.OTHERS;
      case "thunder" -> Column.OTHERS;
      case "poison" -> Column.OTHERS;
      case "acid" -> Column.OTHERS;
      case "conduct" -> Column.OTHERS;
      case "pet" -> Column.OTHERS;
      case "water_walk" -> Column.SELF;
      case "phase" -> Column.SELF;
      case "pocket" -> Column.SELF;
      case "heal" -> Column.SELF;
      case "echo" -> Column.SELF;
      case "echo_past" -> Column.SELF;
      case "imbue" -> Column.SELF;
      case "climb" -> Column.SELF;
      case "shield" -> Column.SELF;
      case "float" -> Column.SELF;
      case "last_breath" -> Column.SELF;
      case "hook" -> Column.SELF;
      case "genesis" -> Column.SELF;
      case "remember" -> Column.SELF;
      case "read_residue" -> Column.SELF;
      case "mark_point" -> Column.SELF;
      case "night_eye" -> Column.SELF;
      case "organize" -> Column.SELF;
      case "silent_step" -> Column.SELF;
      case "feather" -> Column.SELF;
      case "prospect" -> Column.SELF;
      case "track_possession" -> Column.SELF;
      case "collect" -> Column.SELF;
      case "reflect" -> Column.SELF;
      case "mend" -> Column.SELF;
      case "breathe" -> Column.SELF;
      case "recall" -> Column.SELF;
      case "rewind" -> Column.SELF;
      case "blink" -> Column.SELF;
      case "sense" -> Column.SELF;
      case "speed" -> Column.SELF;
      case "arcane_sight" -> Column.SELF;
      case "rest_zone" -> Column.SELF;
      default -> null;
    };
  }

  /** Quantos efeitos a planilha classifica (conferido por teste). */
  public static final int COUNT = 114;
}
