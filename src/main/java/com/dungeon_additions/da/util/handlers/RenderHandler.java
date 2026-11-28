package com.dungeon_additions.da.util.handlers;

import com.dungeon_additions.da.animation.example.EntityExample;
import com.dungeon_additions.da.animation.example.ModelExample;
import com.dungeon_additions.da.animation.example.exampletwo.EntityAnimEverator;
import com.dungeon_additions.da.animation.example.exampletwo.RenderAnimEverator;
import com.dungeon_additions.da.blocks.desert_dungeon.RenderPuzzleMirror;
import com.dungeon_additions.da.entity.EntityNetherAbberrant;
import com.dungeon_additions.da.entity.ProjectileEndlessEnderpearl;
import com.dungeon_additions.da.entity.blossom.*;
import com.dungeon_additions.da.entity.boss.EntityWreathKnight;
import com.dungeon_additions.da.entity.dark_dungeon.*;
import com.dungeon_additions.da.entity.dark_dungeon.boss.*;
import com.dungeon_additions.da.entity.dark_dungeon.dark_void.EntityDarkVoid;
import com.dungeon_additions.da.entity.dark_dungeon.dark_void.EntityDarkVoidSpawn;
import com.dungeon_additions.da.entity.dark_dungeon.dauntless.*;
import com.dungeon_additions.da.entity.desert_dungeon.EntityScutterBeetle;
import com.dungeon_additions.da.entity.desert_dungeon.ProjectileDesertOrb;
import com.dungeon_additions.da.entity.desert_dungeon.ProjectileDesertStorm;
import com.dungeon_additions.da.entity.desert_dungeon.ProjectileThousandCuts;
import com.dungeon_additions.da.entity.desert_dungeon.aegyptia.EntityAegyptia;
import com.dungeon_additions.da.entity.desert_dungeon.aegyptia.EntityDesertBeam;
import com.dungeon_additions.da.entity.desert_dungeon.boss.EntityAegyptianColossus;
import com.dungeon_additions.da.entity.desert_dungeon.boss.EntityAegyptianWarlord;
import com.dungeon_additions.da.entity.desert_dungeon.boss.EntityColossusSigil;
import com.dungeon_additions.da.entity.desert_dungeon.boss.EntitySummonedMace;
import com.dungeon_additions.da.entity.desert_dungeon.friendly.EntityFriendlyScutterBeetle;
import com.dungeon_additions.da.entity.desert_dungeon.miniboss.EntityEverator;
import com.dungeon_additions.da.entity.desert_dungeon.miniboss.ProjectileYellowWave;
import com.dungeon_additions.da.entity.flame_knight.*;
import com.dungeon_additions.da.entity.flame_knight.misc.EntityMoveTile;
import com.dungeon_additions.da.entity.flame_knight.misc.ProjectileFlameBlade;
import com.dungeon_additions.da.entity.flame_knight.misc.ProjectileFlameSling;
import com.dungeon_additions.da.entity.flame_knight.misc.ProjectileTrackingFlame;
import com.dungeon_additions.da.entity.frost_dungeon.*;
import com.dungeon_additions.da.entity.frost_dungeon.draugr.EntityDraugr;
import com.dungeon_additions.da.entity.frost_dungeon.draugr.EntityDraugrRanger;
import com.dungeon_additions.da.entity.frost_dungeon.draugr.EntityEliteDraugr;
import com.dungeon_additions.da.entity.frost_dungeon.draugr.ProjectileSoul;
import com.dungeon_additions.da.entity.frost_dungeon.wyrk.EntityFriendWyrk;
import com.dungeon_additions.da.entity.gaelon_dungeon.*;
import com.dungeon_additions.da.entity.gaelon_dungeon.apathyr.*;
import com.dungeon_additions.da.entity.gaelon_dungeon.friendly.EntityFriendlyCursedRevenant;
import com.dungeon_additions.da.entity.generic.EntityBlastTile;
import com.dungeon_additions.da.entity.generic.EntityDelayedExplosion;
import com.dungeon_additions.da.entity.generic.EntityRallyFlag;
import com.dungeon_additions.da.entity.mini_blossom.EntityDart;
import com.dungeon_additions.da.entity.mini_blossom.EntityMiniBlossom;
import com.dungeon_additions.da.entity.night_lich.*;
import com.dungeon_additions.da.entity.night_lich.EntityLichSpawn;
import com.dungeon_additions.da.entity.player.EntityWyrkLazer;
import com.dungeon_additions.da.entity.projectiles.*;
import com.dungeon_additions.da.entity.projectiles.puzzle.ProjectilePuzzleBall;
import com.dungeon_additions.da.entity.render.*;
import com.dungeon_additions.da.entity.render.dark_dungeon.*;
import com.dungeon_additions.da.entity.render.desert_dungeon.*;
import com.dungeon_additions.da.entity.render.flame_dungeon.RenderBareant;
import com.dungeon_additions.da.entity.render.flame_dungeon.RenderFlameOrb;
import com.dungeon_additions.da.entity.render.flame_dungeon.RenderIncendium;
import com.dungeon_additions.da.entity.render.flame_dungeon.RenderVolatileSpirit;
import com.dungeon_additions.da.entity.render.frost_dungeon.*;
import com.dungeon_additions.da.entity.render.gaelon_dungeon.*;
import com.dungeon_additions.da.entity.render.generic.RenderBlastTile;
import com.dungeon_additions.da.entity.render.generic.RenderDelayedExplosion;
import com.dungeon_additions.da.entity.render.generic.RenderRallyFlag;
import com.dungeon_additions.da.entity.render.lich.RenderLichSpawn;
import com.dungeon_additions.da.entity.render.lich.RenderLichStaff;
import com.dungeon_additions.da.entity.render.lich.RenderNightLich;
import com.dungeon_additions.da.entity.render.sky_dungeon.*;
import com.dungeon_additions.da.entity.render.sky_dungeon.boss.RenderHighKing;
import com.dungeon_additions.da.entity.render.sky_dungeon.boss.RenderHighKingDrake;
import com.dungeon_additions.da.entity.render.trader.RenderMysteriousTrader;
import com.dungeon_additions.da.entity.render.void_dungeon.*;
import com.dungeon_additions.da.entity.rot_knights.*;
import com.dungeon_additions.da.entity.sky_dungeon.*;
import com.dungeon_additions.da.entity.sky_dungeon.friendly.EntityFriendlyHalberd;
import com.dungeon_additions.da.entity.sky_dungeon.high_king.EntityHighKingDrake;
import com.dungeon_additions.da.entity.sky_dungeon.high_king.king.EntityHighKing;
import com.dungeon_additions.da.entity.sky_dungeon.high_king_projectiles.*;
import com.dungeon_additions.da.entity.tileEntity.TileEntityPuzzleMirror;
import com.dungeon_additions.da.entity.trader.EntityMysteriousTrader;
import com.dungeon_additions.da.entity.void_dungeon.*;
import com.dungeon_additions.da.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.client.registry.IRenderFactory;
import net.minecraftforge.fml.client.registry.RenderingRegistry;

import java.util.function.Function;

public class RenderHandler {

    private static <T extends Entity, U extends ModelBase, V extends RenderModEntity> void registerModEntityRenderer(Class<T> entityClass, U model, String... textures) {
        registerModEntityRenderer(entityClass, (manager) -> new RenderModEntity(manager, model, textures));
    }

    private static <T extends Entity, U extends ModelBase, V extends RenderModEntity> void registerModEntityRenderer(Class<T> entityClass, Function<RenderManager, Render<? super T>> renderClass) {
        RenderingRegistry.registerEntityRenderingHandler(entityClass, new IRenderFactory<T>() {
            @Override
            public Render<? super T> createRenderFor(RenderManager manager) {
                return renderClass.apply(manager);
            }
        });
    }

    private static <T extends Entity> void registerProjectileRenderer(Class<T> projectileClass) {
        registerProjectileRenderer(projectileClass, null);
    }

    /**
     * Makes a projectile render with the given item
     *
     * @param projectileClass
     */
    private static <T extends Entity> void registerProjectileRenderer(Class<T> projectileClass, Item item) {
        RenderingRegistry.registerEntityRenderingHandler(projectileClass, new IRenderFactory<T>() {
            @Override
            public Render<? super T> createRenderFor(RenderManager manager) {
                return new RenderProjectile<T>(manager, Minecraft.getMinecraft().getRenderItem(), item);
            }
        });
    }

    private static <T extends Entity> void registerProjectileRenderer3DModel(Class<T> projectileClass, Item item, boolean renderFull) {
        RenderingRegistry.registerEntityRenderingHandler(projectileClass, new IRenderFactory<T>() {
            @Override
            public Render<? super T> createRenderFor(RenderManager manager) {
                if(renderFull) {
                    return new RenderFull3DProjectile<>(manager, Minecraft.getMinecraft().getRenderItem(), item);
                }
                return new RenderHolyWaveProjectile<>(manager, Minecraft.getMinecraft().getRenderItem(), item);
            }
        });
    }

    public static void registerProjectileRenderers() {
        registerProjectileRenderer(ProjectileVoidLeaf.class, ModItems.VOID_LEAF);
        registerProjectileRenderer(ProjectileSporeBomb.class, ModItems.SPORE_BALL);
        registerProjectileRenderer(ProjectileAbberrantAttack.class, ModItems.PROJECTILE_FLAME);
        registerProjectileRenderer(ProjectileEndlessEnderpearl.class, ModItems.ENDLESS_PEARL);
        registerProjectileRenderer(ProjectileFlameSling.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(ProjectileTrackingFlame.class, ModItems.PROJECTILE_FLAME);
        registerProjectileRenderer(EntityBurningFlameArenaLocator.class, ModItems.PROJECTILE_FLAME);
        registerProjectileRenderer(EntitySoulStar.class, ModItems.SOUL_STAR);
        registerProjectileRenderer(EntityLily.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(ProjectileMagicMissile.class, ModItems.MAGIC_PROJECTILE);
        registerProjectileRenderer(ProjectileMagicFireBall.class, ModItems.MAGIC_FIREBALL);
        registerProjectileRenderer(ProjectileTrackingMagicMissile.class, ModItems.MAGIC_TRACK_PROJECTILE);
        registerProjectileRenderer(ProjectileMagicGround.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(ProjectileFrostBullet.class, ModItems.FROST_PROJECTILE);
        registerProjectileRenderer(ProjectileSoul.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(EntityFrozenCastleLocator.class, ModItems.FROZEN_CASTLE_LOCATOR);
        registerProjectileRenderer(EntityGaelonSanctuaryLocator.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(ProjectileFrostGround.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(ProjectileLightRing.class, ModItems.LIGHT_RING_PROJECTILE);
        registerProjectileRenderer(ProjectileStormBreath.class, ModItems.STORM_TORNADO_PROJECTILE);
        registerProjectileRenderer(ProjectileStormWind.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(EntitySkyDungeonLocator.class, ModItems.SKY_LOCATOR_PROJECTILE);
        registerProjectileRenderer3DModel(EntityKingHolyWave.class, ModItems.HOLY_WAVE_PROJ, false);
        registerProjectileRenderer3DModel(ProjectileVoidClysmBolt.class, ModItems.VOIDCLYSM_BOLT, true);
        registerProjectileRenderer(ProjectileKingBlood.class, ModItems.BLOOD_BALL_PROJ);
        registerProjectileRenderer(ProjectileFlameSpit.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer3DModel(ProjectileFlameBlade.class, ModItems.FLAME_BLADE_PROJ, false);
        registerProjectileRenderer3DModel(ProjectileDesertStorm.class, ModItems.DESERT_STORM_PROJ, false);
        registerProjectileRenderer3DModel(ProjectileYellowWave.class, ModItems.YELLOW_WAVE_PROJ, true);
        registerProjectileRenderer3DModel(ProjectileCrystalWave.class, ModItems.CRYSTAL_WAVE_PROJ, false);
        registerProjectileRenderer3DModel(ProjectileGhost.class, ModItems.GHOST_BOLT_PROJ, true);
        registerProjectileRenderer3DModel(ProjectileFastGhostCrystal.class, ModItems.FAST_CRYSTAL_PROJ, false);
        registerProjectileRenderer(EntityObsidianLocator.class, ModItems.OBSIDIAN_LOCATOR);
        registerProjectileRenderer(ProjectileTrackingVoid.class, ModItems.VOID_PROJECTILE);
        registerProjectileRenderer(ProjectileDarkMatter.class, ModItems.DARK_MANA);
        registerProjectileRenderer(ProjectilePuzzleBall.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(EntityForgottenTempleLocator.class, ModItems.DESERT_LOCATOR_PROJ);
        registerProjectileRenderer(EntityRottenHoldLocator.class, ModItems.ROTTEN_HOLD_LOCATOR);
        registerProjectileRenderer(ProjectileThousandCuts.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(ProjectileDesertOrb.class, ModItems.DESERT_PROJECTILE);
        registerProjectileRenderer(EntityDarkRuinsLocator.class, ModItems.HEART_PROJECTILE);
        registerProjectileRenderer(EntityColossusSigil.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer3DModel(ProjectileSorceryDagger.class, ModItems.SORCERY_DAGGER, true);
        registerProjectileRenderer(ProjectileBloodSigil.class, ModItems.INVISISBLE_ITEM);
        registerProjectileRenderer(ProjectileBloodMeteor.class, ModItems.BLOOD_METEOR);
        registerProjectileRenderer3DModel(ProjectileDauntlessSlice.class, ModItems.DAUNTLESS_SPEAR, true);
        registerProjectileRenderer3DModel(ProjectileDauntlessCrystal.class, ModItems.DAUNTLESS_CRYSTAL, true);
        registerProjectileRenderer3DModel(ProjectileDauntlessFist.class, ModItems.DAUNTLESS_FIST, true);
        registerProjectileRenderer3DModel(ProjectileStormTrident.class, ModItems.STORMVIER_TRIDENT, true);
        registerProjectileRenderer(ProjectileDelayedPoisonCloud.class, ModItems.POISON_CLOUD_PROJECTILE);
        registerProjectileRenderer(ProjectileRedLightningGround.class, ModItems.INVISISBLE_ITEM);
    }

    //Handles Rendering
    public static void registerEntityRenderers() {
        //Example Entity Rendering
        registerModEntityRenderer(EntityExample.class, new ModelExample(), "example.png");
        //Example 2 Everator
    }

    public static void registerGeoEntityRenderers() {
        //Test Boss AI
      //  RenderingRegistry.registerEntityRenderingHandler(EntityWreathKnight.class, RenderWreathKnight::new);
        // Void Blossom - Lush Dimension
        RenderingRegistry.registerEntityRenderingHandler(EntityVoidBlossom.class, RenderVoidBlossom::new);
        //Void Spike
        RenderingRegistry.registerEntityRenderingHandler(EntityVoidSpike.class, RenderVoidSpike::new);
        //Spore Bomb Wave
        RenderingRegistry.registerEntityRenderingHandler(EntityGenericWave.class, RenderGenericWave::new);
        //Mini Blossom
        RenderingRegistry.registerEntityRenderingHandler(EntityMiniBlossom.class, RenderMiniBlossom::new);
        //Dart
        RenderingRegistry.registerEntityRenderingHandler(EntityDart.class, RenderDartBase::new);
        //Farum Spike
        RenderingRegistry.registerEntityRenderingHandler(EntityFarumSpike.class, RenderFarumSpike::new);
        //Sky Arrow
        RenderingRegistry.registerEntityRenderingHandler(EntitySkyArrow.class, RenderSkyArrow::new);
        //Nether Abberrant
        RenderingRegistry.registerEntityRenderingHandler(EntityNetherAbberrant.class, RenderNetherAbberrant::new);
        //Flame Knight
        RenderingRegistry.registerEntityRenderingHandler(EntityFlameKnight.class, RenderFlameKnight::new);
        //AOE tile
        RenderingRegistry.registerEntityRenderingHandler(EntityMoveTile.class, RenderMoveTile::new);
        //Blast Tile
        RenderingRegistry.registerEntityRenderingHandler(EntityBlastTile.class, RenderBlastTile::new);
        //EntityPyre
        RenderingRegistry.registerEntityRenderingHandler(EntityPyre.class, RenderPyre::new);
        //Ancient Knight
        RenderingRegistry.registerEntityRenderingHandler(EntityRotKnight.class, RenderRotKnight::new);
        //Ancient Knight Rapier
        RenderingRegistry.registerEntityRenderingHandler(EntityRotKnightRapier.class, RenderRotKnightRapier::new);
        //Ancient Fallen Knight
        RenderingRegistry.registerEntityRenderingHandler(EntityRotKnightBoss.class, RenderRotKnightBoss::new);
        //Rot Spike
        RenderingRegistry.registerEntityRenderingHandler(EntityRotSpike.class, RenderRotSpike::new);
        //Night Lich
        RenderingRegistry.registerEntityRenderingHandler(EntityNightLich.class, RenderNightLich::new);
        //Lich Staff AOE
        RenderingRegistry.registerEntityRenderingHandler(EntityLichStaffAOE.class, RenderLichStaff::new);
        //Lich Spawn
        RenderingRegistry.registerEntityRenderingHandler(EntityLichSpawn.class, RenderLichSpawn::new);
        //Wyrk
        RenderingRegistry.registerEntityRenderingHandler(EntityWyrk.class, RenderWyrk::new);
        //Icicle Spike
        RenderingRegistry.registerEntityRenderingHandler(EntityIcicleSpike.class, RenderIceSpike::new);
        //Frost Draugr
        RenderingRegistry.registerEntityRenderingHandler(EntityDraugr.class, RenderDraugr::new);
        //Frost Draugr Ranger
        RenderingRegistry.registerEntityRenderingHandler(EntityDraugrRanger.class, RenderDraugrRanger::new);
        //Draugr Elite
        RenderingRegistry.registerEntityRenderingHandler(EntityEliteDraugr.class, RenderDraugrElite::new);
        //Great Wyrk
        RenderingRegistry.registerEntityRenderingHandler(EntityGreatWyrk.class, RenderGreatWyrk::new);
        //Wyrk Foot
        RenderingRegistry.registerEntityRenderingHandler(EntityWyrkFoot.class, RenderWyrkFoot::new);
        //Wyrk Lazer
        registerModEntityRenderer(EntityWyrkLazer.class, RenderWyrkLazer::new);
        //Desert Beam
        registerModEntityRenderer(EntityDesertBeam.class, RenderDesertBeam::new);
        //Delayed Lazer
        registerModEntityRenderer(EntityDelayedLazer.class, RenderDelayedLazer::new);
        //Vertical Lazer
        registerModEntityRenderer(ProjectileVerticalLazer.class, RenderDauntlessVLazer::new);
        //Voidiant Lazer
        registerModEntityRenderer(EntityVoidiantLazer.class, RenderVoidiantLazer::new);
        //Imperial Halberd
        registerModEntityRenderer(EntityImperialHalberd.class, RenderImperialHalberd::new);
        //Sky Bolt
        RenderingRegistry.registerEntityRenderingHandler(EntitySkyBolt.class, RenderSkyBolt::new);
        //Imperial Sword
        RenderingRegistry.registerEntityRenderingHandler(EntityImperialSword.class, RenderImperialSword::new);
        //Sky Tornado
        RenderingRegistry.registerEntityRenderingHandler(EntitySkyTornado.class, RenderSkyTornado::new);
        //
        RenderingRegistry.registerEntityRenderingHandler(EntityTridentGargoyle.class, RenderGargoyleTrident::new);
        //
        RenderingRegistry.registerEntityRenderingHandler(EntityMageGargoyle.class, RenderGargoyleMage::new);
        //
        RenderingRegistry.registerEntityRenderingHandler(EntityGargoyleLazer.class, RenderGargoyleLazer::new);
        //Friendly Wyrk
        RenderingRegistry.registerEntityRenderingHandler(EntityFriendWyrk.class, RenderFriendWyrk::new);
        //Dark Assassin
        RenderingRegistry.registerEntityRenderingHandler(EntityDarkAssassin.class, RenderDarkAssassin::new);
        //Shadow hand
        RenderingRegistry.registerEntityRenderingHandler(EntityShadowHand.class, RenderShadowHand::new);
        //High King Drake
        RenderingRegistry.registerEntityRenderingHandler(EntityHighKingDrake.class, RenderHighKingDrake::new);
        //Dragon AOE
        RenderingRegistry.registerEntityRenderingHandler(EntityDragonAOE.class, RenderDragonAOE::new);
        //Dragon Special Attack
        RenderingRegistry.registerEntityRenderingHandler(EntityDragonSpecial.class, RenderDragonSpecial::new);
        //High King
        RenderingRegistry.registerEntityRenderingHandler(EntityHighKing.class, RenderHighKing::new);
        //High King AOE
        RenderingRegistry.registerEntityRenderingHandler(EntityKingHolyAOE.class, RenderKingHolyAOE::new);
        //Blood Pile
        RenderingRegistry.registerEntityRenderingHandler(EntityBloodPile.class, RenderBloodPile::new);
        //Friendly Imperial Halberd
        RenderingRegistry.registerEntityRenderingHandler(EntityFriendlyHalberd.class, RenderFriendlyHalberd::new);
        //Incendium Knight
        RenderingRegistry.registerEntityRenderingHandler(EntityIncendium.class, RenderIncendium::new);
        //Bareant
        RenderingRegistry.registerEntityRenderingHandler(EntityBareant.class, RenderBareant::new);
        //Volatile Spirit
        RenderingRegistry.registerEntityRenderingHandler(EntityVolatileSpirit.class, RenderVolatileSpirit::new);
        //Volatile Flame Orb
        RenderingRegistry.registerEntityRenderingHandler(EntityFlameOrb.class, RenderFlameOrb::new);
        //Dark Sorcerer
        RenderingRegistry.registerEntityRenderingHandler(EntityDarkSorcerer.class, RenderDarkSorcerer::new);
        //Dark Royal
        RenderingRegistry.registerEntityRenderingHandler(EntityDarkRoyal.class, RenderDarkRoyal::new);
        //Scutter Beetle
        RenderingRegistry.registerEntityRenderingHandler(EntityScutterBeetle.class, RenderScutterBeetle::new);
        //Aegyptia
        RenderingRegistry.registerEntityRenderingHandler(EntityAegyptia.class, RenderAegyptia::new);
        //Obsidilith
        RenderingRegistry.registerEntityRenderingHandler(EntityObsidilith.class, RenderObsidilith::new);
        //Blue Wave
        RenderingRegistry.registerEntityRenderingHandler(EntityBlueWave.class, RenderBlueWave::new);
        //Voidiant
        RenderingRegistry.registerEntityRenderingHandler(EntityVoidiant.class, RenderVoidiant::new);
        //Voidclysm
        RenderingRegistry.registerEntityRenderingHandler(EntityVoidiclysm.class, RenderVoidclysm::new);
        //Void Bomb
        RenderingRegistry.registerEntityRenderingHandler(EntityVoidBomb.class, RenderVoidBomb::new);
        //Voidclysm Spike
        RenderingRegistry.registerEntityRenderingHandler(EntityVoidclysmSpike.class, RenderVoidclysmSpike::new);
        //Voidclysm Blackhole
        RenderingRegistry.registerEntityRenderingHandler(EntityVoidBlackHole.class, RenderVoidBlackHole::new);
        //Everator Miniboss
        RenderingRegistry.registerEntityRenderingHandler(EntityEverator.class, RenderEverator::new);
        //Re-Animate
        RenderingRegistry.registerEntityRenderingHandler(EntityReAnimate.class, RenderReAnimate::new);
        //Apathyr
        RenderingRegistry.registerEntityRenderingHandler(EntityApathyr.class, RenderApathyr::new);
        //Ghost Apathyr
        RenderingRegistry.registerEntityRenderingHandler(EntityApathyrGhost.class, RenderGhostApathyr::new);
        //Ultra Attack
        RenderingRegistry.registerEntityRenderingHandler(EntityUltraAttack.class, RenderUltraAttack::new);
        //Apathyr Spear
        RenderingRegistry.registerEntityRenderingHandler(EntityApathyrSpear.class, RenderApathyrSpear::new);
        //Apathyr Eye
        RenderingRegistry.registerEntityRenderingHandler(EntityApathyrEye.class, RenderApathyrEye::new);
        //Friendly Cursed Revenant
        RenderingRegistry.registerEntityRenderingHandler(EntityFriendlyCursedRevenant.class, RenderFriendlyCursedRevenant::new);
        //Cursed Sentinel
        RenderingRegistry.registerEntityRenderingHandler(EntityCursedSentinel.class, RenderCursedSentinel::new);
        //Friendly Cursed Sentinel
        RenderingRegistry.registerEntityRenderingHandler(EntityFriendlyCursedGolem.class, RenderFriendlyCursedGolem::new);
        //Mysterious Trader
        RenderingRegistry.registerEntityRenderingHandler(EntityMysteriousTrader.class, RenderMysteriousTrader::new);
        //Aegyptian Warlord
        RenderingRegistry.registerEntityRenderingHandler(EntityAegyptianWarlord.class, RenderAegyptianWarlord::new);
        //Aegyptian Colossus
        RenderingRegistry.registerEntityRenderingHandler(EntityAegyptianColossus.class, RenderAegyptianColossus::new);
        //Delayed Explosion
        RenderingRegistry.registerEntityRenderingHandler(EntityDelayedExplosion.class, RenderDelayedExplosion::new);
        //Summoned Mace
        RenderingRegistry.registerEntityRenderingHandler(EntitySummonedMace.class, RenderSummonedMace::new);
        //Friendly Scutter Beetle
        RenderingRegistry.registerEntityRenderingHandler(EntityFriendlyScutterBeetle.class, RenderFriendlyScutterBeetle::new);
        //Darkdrift Devil
        RenderingRegistry.registerEntityRenderingHandler(EntityDarkdriftDevil.class, RenderDarkdriftDevil::new);
        //Great Death
        RenderingRegistry.registerEntityRenderingHandler(EntityGreatDeath.class, RenderGreatDeath::new);
        //Demon Sigil
        RenderingRegistry.registerEntityRenderingHandler(EntityDemonSigil.class, RenderDemonSigil::new);
        //Demon Ritual
        RenderingRegistry.registerEntityRenderingHandler(EntityDemonRitual.class, RenderDemonRitual::new);
        //Enderphrite
        RenderingRegistry.registerEntityRenderingHandler(EntityEnderphrite.class, RenderEnderphrite::new);
        //Enderphrite Gauntlet
        RenderingRegistry.registerEntityRenderingHandler(EntityEnderphriteGauntlet.class, RenderEnderphriteGauntlet::new);
        //Rally Flag
        RenderingRegistry.registerEntityRenderingHandler(EntityRallyFlag.class, RenderRallyFlag::new);
        //Dauntless
        RenderingRegistry.registerEntityRenderingHandler(EntityDauntless.class, RenderDauntless::new);
        //Dauntless AOE
        RenderingRegistry.registerEntityRenderingHandler(EntityDauntlessAOE.class, RenderDauntlessAOE::new);
        //Dauntless Sword
        RenderingRegistry.registerEntityRenderingHandler(EntityDauntlessSword.class, RenderDauntlessSword::new);
        //Dark Orb
        RenderingRegistry.registerEntityRenderingHandler(EntityDarkVoid.class, RenderDarkVoid::new);
        //Dark Void Spawn
        RenderingRegistry.registerEntityRenderingHandler(EntityDarkVoidSpawn.class, RenderDarkVoidSpawn::new);
        //Chevalier
        RenderingRegistry.registerEntityRenderingHandler(EntityChevalier.class, RenderChevalier::new);
        //Spear Incarnate
        RenderingRegistry.registerEntityRenderingHandler(EntitySpearIncarnate.class, RenderSpearIncarnate::new);
        //Rohs Eye
        RenderingRegistry.registerEntityRenderingHandler(EntityRohsEye.class, RenderRohsEye::new);
        //Brine Creep
        RenderingRegistry.registerEntityRenderingHandler(EntityBrineCreep.class, RenderBrineCreep::new);
        //Everchosen
        RenderingRegistry.registerEntityRenderingHandler(EntityEverchosen.class, RenderEverchosenSword::new);
        //
        RenderingRegistry.registerEntityRenderingHandler(EntityEverchosenHammer.class, RenderEverChosenHammer::new);
        //
        RenderingRegistry.registerEntityRenderingHandler(EntityAnimEverator.class, RenderAnimEverator::new);
        //Puzzle Mirror
        ClientRegistry.bindTileEntitySpecialRenderer(TileEntityPuzzleMirror.class, new RenderPuzzleMirror());

    }

}
