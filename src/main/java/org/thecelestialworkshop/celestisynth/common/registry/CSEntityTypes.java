package org.thecelestialworkshop.celestisynth.common.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.EntityType.Builder;
import net.minecraft.world.entity.EntityType.EntityFactory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.thecelestialworkshop.celestisynth.Celestisynth;
import org.thecelestialworkshop.celestisynth.common.entity.base.CSEffectEntity;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.RainfallTurret;
import org.thecelestialworkshop.celestisynth.common.entity.mob.misc.StarMonolith;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Traverser;
import org.thecelestialworkshop.celestisynth.common.entity.mob.natural.Veilguard;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.CrescentiaDragon;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.FrostboundShard;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresRend;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresShadow;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.KeresSlash;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.RainfallArrow;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.RainfallLaserMarker;
import org.thecelestialworkshop.celestisynth.common.entity.projectile.SolarisBomb;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastAquafloraCamera;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastBreezebreakerTornado;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastCrescentiaRanged;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastFrostboundIceCast;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastKeresSlashWave;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastKeresSmash;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastPoltergeistWard;
import org.thecelestialworkshop.celestisynth.common.entity.skillcast.SkillCastRainfallRain;
import org.thecelestialworkshop.celestisynth.common.entity.tempestboss_scrapped.TempestBoss;

public class CSEntityTypes {
   public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, "celestisynth");
   public static final DeferredHolder<EntityType<?>, EntityType<TempestBoss>> TEMPEST = ENTITY_TYPES.register(
      "tempest",
      () -> Builder.<TempestBoss>of(TempestBoss::new, MobCategory.MONSTER).sized(0.7F, 1.95F).clientTrackingRange(8).build(key("tempest"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Traverser>> TRAVERSER = ENTITY_TYPES.register(
      "traverser",
      () -> Builder.<Traverser>of(Traverser::new, MobCategory.MONSTER).sized(1.0F, 2.0F).clientTrackingRange(64).build(key("traverser"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<Veilguard>> VEILGUARD = ENTITY_TYPES.register(
      "veilguard",
      () -> Builder.<Veilguard>of(Veilguard::new, MobCategory.MONSTER).sized(1.8F, 4.0F).clientTrackingRange(64).build(key("veilguard"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CSEffectEntity>> CS_EFFECT = ENTITY_TYPES.register(
      "cs_effect",
      () -> Builder.<CSEffectEntity>of(CSEffectEntity::new, MobCategory.MISC).noLootTable().sized(0.5F, 0.5F).clientTrackingRange(64).build(key("cs_effect"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SkillCastCrescentiaRanged>> CRESCENTIA_RANGED = ENTITY_TYPES.register(
      "crescentia_ranged",
      () -> Builder.<SkillCastCrescentiaRanged>of(SkillCastCrescentiaRanged::new, MobCategory.MISC).noLootTable()
         .sized(0.5F, 0.5F)
         .clientTrackingRange(16)
         .build(key("crescentia_ranged"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SkillCastBreezebreakerTornado>> BREEZEBREAKER_TORNADO = ENTITY_TYPES.register(
      "breezebreaker_tornado",
      () -> Builder.<SkillCastBreezebreakerTornado>of(SkillCastBreezebreakerTornado::new, MobCategory.MISC).noLootTable()
         .sized(0.5F, 0.5F)
         .clientTrackingRange(16)
         .build(key("breezebreaker_tornado"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SkillCastPoltergeistWard>> POLTERGEIST_WARD = createBasicEntity(
      "poltergeist_ward", SkillCastPoltergeistWard::new
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SkillCastRainfallRain>> RAINFALL_RAIN = createBasicEntity(
      "rainfall_rain", SkillCastRainfallRain::new
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SkillCastFrostboundIceCast>> FROSTBOUND_ICE_CAST = createBasicEntity(
      "frostbound_ice_cast", SkillCastFrostboundIceCast::new
   );
   public static final DeferredHolder<EntityType<?>, EntityType<RainfallLaserMarker>> RAINFALL_LASER_MARKER = createBasicEntity(
      "rainfall_laser_marker", RainfallLaserMarker::new
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SkillCastKeresSmash>> KERES_SMASH = createBasicEntity("keres_smash", SkillCastKeresSmash::new);
   public static final DeferredHolder<EntityType<?>, EntityType<SkillCastKeresSlashWave>> KERES_SLASH_WAVE = createBasicEntity(
      "keres_slash_wave", SkillCastKeresSlashWave::new
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SkillCastAquafloraCamera>> AQUAFLORA_CAMERA = createBasicEntity(
      "aquaflora_camera", SkillCastAquafloraCamera::new
   );
   public static final DeferredHolder<EntityType<?>, EntityType<RainfallTurret>> RAINFALL_TURRET = ENTITY_TYPES.register(
      "rainfall_turret",
      () -> Builder.<RainfallTurret>of(RainfallTurret::new, MobCategory.MISC).noLootTable()
         .sized(0.8F, 1.2F)
         .clientTrackingRange(64)
         .build(key("rainfall_turret"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<StarMonolith>> STAR_MONOLITH = ENTITY_TYPES.register(
      "star_monolith",
      () -> Builder.<StarMonolith>of(StarMonolith::new, MobCategory.MONSTER).sized(1.0F, 2.8F).clientTrackingRange(64).build(key("star_monolith"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<RainfallArrow>> RAINFALL_ARROW = ENTITY_TYPES.register(
      "rainfall_arrow",
      () -> Builder.<RainfallArrow>of(RainfallArrow::new, MobCategory.MISC).noLootTable()
         .sized(1.0F, 1.0F)
         .clientTrackingRange(32)
         .updateInterval(20)
         .build(key("rainfall_arrow"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<FrostboundShard>> FROSTBOUND_SHARD = ENTITY_TYPES.register(
      "frostbound_shard",
      () -> Builder.<FrostboundShard>of(FrostboundShard::new, MobCategory.MISC).noLootTable()
         .sized(3.0F, 3.0F)
         .clientTrackingRange(32)
         .updateInterval(20)
         .build(key("frostbound_shard"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<SolarisBomb>> SOLARIS_BOMB = ENTITY_TYPES.register(
      "solaris_bomb",
      () -> Builder.<SolarisBomb>of(SolarisBomb::new, MobCategory.MISC).noLootTable()
         .sized(1.0F, 1.0F)
         .clientTrackingRange(32)
         .updateInterval(20)
         .build(key("solaris_bomb"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<CrescentiaDragon>> CRESCENTIA_DRAGON = ENTITY_TYPES.register(
      "crescentia_dragon",
      () -> Builder.<CrescentiaDragon>of(CrescentiaDragon::new, MobCategory.MISC).noLootTable()
         .sized(1.5F, 1.5F)
         .clientTrackingRange(64)
         .updateInterval(20)
         .build(key("crescentia_dragon"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<KeresShadow>> KERES_SHADOW = ENTITY_TYPES.register(
      "keres_shadow",
      () -> Builder.<KeresShadow>of(KeresShadow::new, MobCategory.MISC).noLootTable()
         .sized(1.5F, 1.5F)
         .clientTrackingRange(64)
         .updateInterval(20)
         .build(key("keres_shadow"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<KeresRend>> KERES_REND = ENTITY_TYPES.register(
      "keres_rend",
      () -> Builder.<KeresRend>of(KeresRend::new, MobCategory.MISC).noLootTable()
         .sized(2.5F, 10.0F)
         .clientTrackingRange(64)
         .updateInterval(20)
         .build(key("keres_rend"))
   );
   public static final DeferredHolder<EntityType<?>, EntityType<KeresSlash>> KERES_SLASH = ENTITY_TYPES.register(
      "keres_slash",
      () -> Builder.<KeresSlash>of(KeresSlash::new, MobCategory.MISC).noLootTable()
         .sized(2.5F, 2.5F)
         .clientTrackingRange(64)
         .updateInterval(20)
         .build(key("keres_slash"))
   );

   private static ResourceKey<EntityType<?>> key(String id) {
      return ResourceKey.create(Registries.ENTITY_TYPE, Celestisynth.prefix(id));
   }

   public static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> createBasicEntity(String id, EntityFactory<T> factory) {
      return ENTITY_TYPES.register(
         id, () -> Builder.of(factory, MobCategory.MISC).noLootTable().sized(0.2F, 0.2F).clientTrackingRange(16).build(key(id))
      );
   }
}
