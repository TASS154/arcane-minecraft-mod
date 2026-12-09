package com.arcane.entity;

/**
 * Numeros do Rastejador de Pedra (guardiao novo, modelo do Blockbench {@code stone_crawler}). Ficam aqui, num lugar so, porque
 * os atributos sao criados antes de o config do mundo carregar. Valores PROVISORIOS (ver docs/PERGUNTAS.md): o guardiao e um
 * encontro basico, sem quebra-cabeca.
 */
public final class StoneCrawlers {
  private StoneCrawlers() {}

  public static final double HEALTH = 30.0;
  public static final double ATTACK = 4.0;
  public static final double SPEED = 0.3;
  public static final double ARMOR = 4.0;
  public static final double FOLLOW_RANGE = 16.0;
  /** Hitbox (blocos): o export tem ~3,4 de comprimento e 1,3 de altura; a caixa e menor para passar em corredores. */
  public static final float WIDTH = 1.2f, HEIGHT = 0.9f;
  /** Pontos de experiencia ao morrer. */
  public static final int XP = 12;
}
