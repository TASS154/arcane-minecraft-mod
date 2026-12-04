package com.arcane.entity;

import com.arcane.registry.ModEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.UUID;

/**
 * Grimorio com dono. Em uso ele flutua ao lado do dono. Caido (morte, largado a mao ou "Dissipar" de bolso) vira uma
 * entidade PARADA, nunca item: nao despawna, nao queima, nao explode, /kill nao mata e so o dono o recolhe (clique).
 * Caido no vazio do mundo, volta ao ponto seguro do dono. Dentro da esfera do vazio (Colapso Espacial), fica 60 s
 * e, se ninguem o tirar, vai para um ponto marcado no vazio.
 */
public class GrimoireEntity extends Entity {
  private UUID ownerId;
  private static final EntityDataAccessor<Integer> STAGE =
      SynchedEntityData.defineId(GrimoireEntity.class, EntityDataSerializers.INT);

  /** Dono sincronizado: o cliente calcula sozinho a posicao suavizada do livro em volta dele. */
  private static final EntityDataAccessor<java.util.Optional<UUID>> OWNER =
      SynchedEntityData.defineId(GrimoireEntity.class, EntityDataSerializers.OPTIONAL_UUID);

  /** Tick de jogo ate o qual o livro esta folheando (so folheia quando o dono escolhe entre as magias). */
  private static final EntityDataAccessor<Long> FLIP_UNTIL =
      SynchedEntityData.defineId(GrimoireEntity.class, EntityDataSerializers.LONG);
  public static final int FLIP_TICKS = 16;

  /** Bancada onde o livro esta pousado (o cliente o desenha parado, aberto sobre ela). */
  private static final EntityDataAccessor<java.util.Optional<net.minecraft.core.BlockPos>> ANCHOR =
      SynchedEntityData.defineId(GrimoireEntity.class, EntityDataSerializers.OPTIONAL_BLOCK_POS);
  /** Ate quando a pena escreve (o cliente desenha a pena e a tinta ate esse tick). */
  private static final EntityDataAccessor<Long> WRITING_UNTIL =
      SynchedEntityData.defineId(GrimoireEntity.class, EntityDataSerializers.LONG);
  /** Caido no mundo: parado, invulneravel, recolhido so pelo dono. */
  private static final EntityDataAccessor<Boolean> FALLEN =
      SynchedEntityData.defineId(GrimoireEntity.class, EntityDataSerializers.BOOLEAN);
  /** Livro de estudo: pousado sem dono presente (outro mago estudando um grimorio alheio). */
  private boolean study;

  /** Conteudo do grimorio caido (o mesmo item que o dono largou, com as magias dentro). */
  private ItemStack fallenStack = ItemStack.EMPTY;
  /** Tick em que a esfera do vazio o solta no ponto marcado (0 = nao capturado). */
  private long voidDeadline;
  /** Ponto marcado no vazio para onde vai o grimorio capturado e esquecido. */
  private Vec3 voidPoint;

  /** Quanto abaixo do piso do mundo fica o ponto marcado no vazio (fica acima do limite de queda: nao some). */
  public static final int VOID_POINT_DEPTH = 40;
  /** Abaixo do piso, o mundo considera a queda "fora do mundo" (Entity.checkBelowWorld). */
  private static final int FALL_LIMIT_BELOW_FLOOR = 64;

  public java.util.Optional<net.minecraft.core.BlockPos> anchor() { return this.entityData.get(ANCHOR); }
  public long writingUntil() { return this.entityData.get(WRITING_UNTIL); }
  public void setAnchor(net.minecraft.core.BlockPos pos) {
    this.entityData.set(ANCHOR, java.util.Optional.ofNullable(pos));
    if (pos != null) setPos(pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5);
  }
  public void setWritingUntil(long tick) { this.entityData.set(WRITING_UNTIL, tick); }
  public void markStudy(net.minecraft.core.BlockPos pos, int stage) {
    this.study = true;
    this.entityData.set(STAGE, Math.max(1, stage));
    setAnchor(pos);
  }
  public boolean isStudy() { return study; }

  public long flipUntil() { return this.entityData.get(FLIP_UNTIL); }
  public void flip() { this.entityData.set(FLIP_UNTIL, level().getGameTime() + FLIP_TICKS); }

  public GrimoireEntity(EntityType<? extends GrimoireEntity> type, Level level) {
    super(type, level);
    this.noPhysics = true;
    this.noCulling = true;
  }

  /** Grimorio caido: parado no ponto, com o item dentro e o dono guardado. */
  public static GrimoireEntity fallen(ServerLevel level, Vec3 pos, ItemStack stack, UUID owner, int stage) {
    GrimoireEntity g = new GrimoireEntity(ModEntities.GRIMOIRE.get(), level);
    g.ownerId = owner;
    g.fallenStack = stack.copy();
    g.entityData.set(OWNER, java.util.Optional.of(owner));
    g.entityData.set(STAGE, Math.max(1, stage));
    g.entityData.set(FALLEN, true);
    g.noPhysics = false; // caido: cai ate o chao e para (teste em jogo de 30 nov: ficava no ar onde o dono morreu)
    g.setYRot(level.getRandom().nextFloat() * 360f);
    g.setPos(pos.x, pos.y, pos.z);
    return g;
  }

  public boolean isFallen() { return this.entityData.get(FALLEN); }

  /** Como o cliente desenha o livro. Decidido aqui (lado comum) para os GameTests conferirem. */
  public enum RenderMode {
    /** Caido: parado no chao, onde esta a entidade. Nunca segue o dono (antes seguia: "voava" ate ele). */
    FALLEN,
    /** Pousado na bancada, aberto sobre o tampo. */
    DESK,
    /** Em uso: flutua ao lado do dono. */
    FOLLOW
  }

  public RenderMode renderMode() {
    if (isFallen()) return RenderMode.FALLEN;
    if (anchor().isPresent()) return RenderMode.DESK;
    return RenderMode.FOLLOW;
  }

  /** Aceleracao da queda do grimorio caido, por tick (a mesma de um item). */
  private static final double FALL_GRAVITY = 0.04;

  public ItemStack fallenStack() { return fallenStack; }

  public java.util.Optional<UUID> ownerUuid() { return this.entityData.get(OWNER); }

  public void bind(Player player, int stage) {
    this.ownerId = player.getUUID();
    this.entityData.set(OWNER, java.util.Optional.of(ownerId));
    this.entityData.set(STAGE, Math.max(1, stage));
  }

  /** A esfera do vazio puxa o grimorio caido para o centro dela e marca o ponto no vazio (solta depois de {@code seconds}). */
  public void captureByVoid(Vec3 centre, long now, int seconds) {
    if (!isFallen() || level().isClientSide) return;
    teleportTo(centre.x, centre.y, centre.z);
    voidPoint = new Vec3(centre.x, level().getMinBuildHeight() - VOID_POINT_DEPTH, centre.z);
    voidDeadline = now + seconds * 20L;
  }

  public long voidDeadline() { return voidDeadline; }

  public Vec3 voidPoint() { return voidPoint; }

  @Override
  public void tick() {
    super.tick();
    if (level().isClientSide) {
      int stage = visualStage();
      if (stage >= 3 && tickCount % (stage >= 6 ? 2 : 6) == 0) {
        double a = tickCount * 0.2;
        level().addParticle(com.arcane.registry.ModParticles.ARCANE_SPARK.get(),
            getX() + Math.cos(a) * 0.35, getY() + 0.3 + random.nextDouble() * 0.3, getZ() + Math.sin(a) * 0.35, 0.0, 0.01, 0.0);
      }
    }
    if (isFallen()) {
      if (!level().isClientSide && voidDeadline > 0 && level().getGameTime() >= voidDeadline) {
        voidDeadline = 0;
        if (voidPoint != null) teleportTo(voidPoint.x, voidPoint.y, voidPoint.z);
      }
      // Cai ate o chao e fica parado. Preso pela esfera do vazio (ou no ponto marcado nela), nao cai.
      if (!level().isClientSide && voidPoint == null) {
        Vec3 v = getDeltaMovement().add(0.0, -FALL_GRAVITY, 0.0);
        move(net.minecraft.world.entity.MoverType.SELF, new Vec3(0.0, v.y, 0.0));
        setDeltaMovement(onGround() ? Vec3.ZERO : new Vec3(0.0, v.y * 0.98, 0.0));
      }
      return; // caido: parado, sem dono seguindo
    }
    if (!level().isClientSide && study) {
      if (anchor().isEmpty() || tickCount % 20 == 0 && !com.arcane.grimoire.GrimoireDesk.studyAt(level(), anchor().get())) discard();
      return;
    }
    if (!level().isClientSide && ownerId == null && tickCount > 40) {
      discard(); // grimorio sem dono (sobra de teste ou dado antigo)
      return;
    }
    if (!level().isClientSide && ownerId != null) {
      Player owner = level().getPlayerByUUID(ownerId);
      if (anchor().isPresent()) {
        if (owner == null) discard(); // dono saiu do jogo: volta a aparecer na bancada quando ele entrar
        else setAnchor(anchor().get());
        return;
      }
      if (owner == null || !owner.isAlive()) {
        discard();
        return;
      }
      setPos(owner.getX() + 1.2, owner.getY() + 1.0, owner.getZ() + 0.6);
    }
  }

  /**
   * Caiu abaixo do piso do mundo: o grimorio com dono nunca some. Volta ao ponto seguro do dono (cama ou spawn do
   * mundo, se ele nao tiver cama ou estiver offline). Na dimensao de origem ou na da cama.
   */
  @Override
  public void checkBelowWorld() {
    if (!isFallen()) {
      super.checkBelowWorld();
      return;
    }
    if (getY() >= level().getMinBuildHeight() - FALL_LIMIT_BELOW_FLOOR) return;
    if (level().isClientSide || !(level() instanceof ServerLevel here)) return;
    returnToSafePoint(here);
  }

  private void returnToSafePoint(ServerLevel here) {
    var server = here.getServer();
    ServerLevel target = server.overworld();
    BlockPos spot = target.getSharedSpawnPos();
    ServerPlayer owner = ownerId == null ? null : server.getPlayerList().getPlayer(ownerId);
    if (owner != null) {
      ResourceKey<Level> dim = owner.getRespawnDimension();
      ServerLevel lv = dim == null ? null : server.getLevel(dim);
      if (lv != null) target = lv;
      BlockPos bed = owner.getRespawnPosition();
      spot = (bed != null && lv != null) ? bed.above() : target.getSharedSpawnPos();
    }
    GrimoireEntity back = fallen(target, Vec3.atBottomCenterOf(spot), fallenStack, ownerId, visualStage());
    target.addFreshEntity(back);
    discard();
  }

  /**
   * Clique no grimorio caido. O dono o recupera (conteudo intacto). Outro jogador o recolhe como portador: leva o livro
   * no inventario (conjura com 60%, estuda na bancada), mas o dono continua o mesmo (o item guarda o dono, e so ele o
   * recupera de volta). Teste em jogo de 30 nov.
   */
  @Override
  public InteractionResult interact(Player player, InteractionHand hand) {
    if (!isFallen() || level().isClientSide || !(player instanceof ServerPlayer sp)) return InteractionResult.PASS;
    if (ownerId == null) return InteractionResult.PASS;
    if (!ownerId.equals(player.getUUID())) return pickUpAsBearer(sp);
    if (!com.arcane.item.GrimoireItem.isOwnedBy(fallenStack, player.getUUID())) return InteractionResult.PASS;
    com.arcane.grimoire.GrimoireLifecycleHandler.recover(sp, fallenStack);
    discard();
    return InteractionResult.SUCCESS;
  }

  private InteractionResult pickUpAsBearer(ServerPlayer bearer) {
    if (fallenStack.isEmpty()) return InteractionResult.PASS;
    ItemStack book = fallenStack.copy();
    if (!bearer.getInventory().add(book)) {
      bearer.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcane.grimoire.bearer_full")
          .withStyle(net.minecraft.ChatFormatting.GRAY), true);
      return InteractionResult.FAIL;
    }
    bearer.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcane.grimoire.picked_foreign")
        .withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE), false);
    ServerPlayer owner = bearer.server.getPlayerList().getPlayer(ownerId);
    if (owner != null) {
      owner.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.arcane.grimoire.stolen_by",
          bearer.getGameProfile().getName()).withStyle(net.minecraft.ChatFormatting.RED), false);
    }
    level().playSound(null, blockPosition(), net.minecraft.sounds.SoundEvents.BOOK_PAGE_TURN, net.minecraft.sounds.SoundSource.PLAYERS, 0.8f, 0.8f);
    fallenStack = ItemStack.EMPTY;
    discard();
    return InteractionResult.SUCCESS;
  }

  @Override
  public boolean isPickable() { return isFallen(); }

  /** Nada fere o grimorio caido: fogo, lava, explosao e ataques nao tem efeito (a queda no vazio e tratada a parte). */
  @Override
  public boolean hurt(DamageSource source, float amount) {
    return isFallen() ? false : super.hurt(source, amount);
  }

  @Override
  public boolean isInvulnerableTo(DamageSource source) {
    return isFallen() || super.isInvulnerableTo(source);
  }

  @Override
  public boolean fireImmune() {
    return isFallen() || super.fireImmune();
  }

  /** /kill e qualquer morte do mundo nao removem o grimorio caido. */
  @Override
  public void kill() {
    if (!isFallen()) super.kill();
  }

  @Override
  protected void defineSynchedData() {
    this.entityData.define(STAGE, 1);
    this.entityData.define(OWNER, java.util.Optional.empty());
    this.entityData.define(FLIP_UNTIL, 0L);
    this.entityData.define(ANCHOR, java.util.Optional.empty());
    this.entityData.define(WRITING_UNTIL, 0L);
    this.entityData.define(FALLEN, false);
  }

  @Override
  protected void readAdditionalSaveData(CompoundTag tag) {
    if (tag.hasUUID("owner")) { ownerId = tag.getUUID("owner"); this.entityData.set(OWNER, java.util.Optional.of(ownerId)); }
    this.entityData.set(STAGE, Math.max(1, tag.getInt("stage")));
    boolean fallenFlag = tag.getBoolean("fallen");
    this.entityData.set(FALLEN, fallenFlag);
    if (fallenFlag) this.noPhysics = false;
    if (tag.contains("item")) fallenStack = ItemStack.of(tag.getCompound("item"));
    voidDeadline = tag.getLong("vdead");
    if (tag.contains("vpx")) voidPoint = new Vec3(tag.getDouble("vpx"), tag.getDouble("vpy"), tag.getDouble("vpz"));
  }

  @Override
  protected void addAdditionalSaveData(CompoundTag tag) {
    if (ownerId != null) tag.putUUID("owner", ownerId);
    tag.putInt("stage", visualStage());
    tag.putBoolean("fallen", isFallen());
    if (!fallenStack.isEmpty()) tag.put("item", fallenStack.save(new CompoundTag()));
    tag.putLong("vdead", voidDeadline);
    if (voidPoint != null) {
      tag.putDouble("vpx", voidPoint.x);
      tag.putDouble("vpy", voidPoint.y);
      tag.putDouble("vpz", voidPoint.z);
    }
  }

  public int visualStage() { return this.entityData.get(STAGE); }

  @Override
  public Packet<ClientGamePacketListener> getAddEntityPacket() {
    return NetworkHooks.getEntitySpawningPacket(this);
  }
}
