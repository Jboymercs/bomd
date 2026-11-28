package com.dungeon_additions.da.proxy;

import com.dungeon_additions.da.Main;
import com.dungeon_additions.da.animation.AnimationMessage;
import com.dungeon_additions.da.blocks.BlockLeaveBase;
import com.dungeon_additions.da.event.EventAzHitBoxHandler;
import com.dungeon_additions.da.event.EventSwordResistance;
import com.dungeon_additions.da.integration.BaublesIntegration;
import com.dungeon_additions.da.packets.*;
import com.dungeon_additions.da.util.ModReference;
import net.minecraft.advancements.Advancement;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;

public class CommonProxy{

    public void init() {
        MinecraftForge.EVENT_BUS.register(new EventSwordResistance());
        MinecraftForge.EVENT_BUS.register(new EventAzHitBoxHandler());
        int packetId = 0;
        Main.network = NetworkRegistry.INSTANCE.newSimpleChannel(ModReference.CHANNEL_NETWORK_NAME);
        Main.network.registerMessage(MessageModParticles.MessageHandler.class, MessageModParticles.class, packetId++, Side.CLIENT);
        Main.network.registerMessage(MessageDirectionForRender.Handler.class, MessageDirectionForRender.class, packetId++, Side.CLIENT);
        Main.network.registerMessage(ParticleSSMesage.Handler.class, ParticleSSMesage.class, packetId++, Side.CLIENT);
        Main.network.registerMessage(PacketSwingItem.Handler.class, PacketSwingItem.class, packetId++, Side.CLIENT);
        Main.network.registerMessage(PacketPlayerSwingAll.Handler.class, PacketPlayerSwingAll.class, packetId++, Side.CLIENT);
        Main.network.registerMessage(PacketParryAnimationItem.Handler.class, PacketParryAnimationItem.class, packetId++, Side.CLIENT);
        Main.network.registerMessage(PacketFalterProgress.Handler.class, PacketFalterProgress.class, packetId++, Side.CLIENT);
        Main.network.registerMessage(PacketRohsProgress.Handler.class, PacketRohsProgress.class, packetId++, Side.CLIENT);
        Main.network.registerMessage(MessageEmptySwing.Handler.class, MessageEmptySwing.class, packetId++, Side.SERVER);
        Main.network.registerMessage(PacketControlInput.class, PacketControlInput.Message.class, packetId++, Side.SERVER);
        Main.network.registerMessage(PacketFalterCapability.Handler.class, PacketFalterCapability.class, packetId++, Side.SERVER);
        Main.network.registerMessage(PacketRohsCorruption.Handler.class, PacketRohsCorruption.class, packetId++, Side.SERVER);
        Main.network.registerMessage(PacketPlayerSwingCapability.Handler.class, PacketPlayerSwingCapability.class, packetId++, Side.SERVER);
        Main.network.registerMessage(PacketServerSwingItem.Handler.class, PacketServerSwingItem.class, packetId++, Side.SERVER);
        BaublesIntegration.init();
    }



    public void registerEventHandlers() {

    }

    public void registerKeyBindings(){}

    public Object getArmorModel(Item item, EntityLivingBase entity) {
        return null;
    }

    public void setFancyGraphics(BlockLeaveBase block, boolean isFancy) {
    }

    public void handleAnimationPacket(int entityId, int index) {

    }

    public boolean doesPlayerHaveXAdvancement(EntityPlayer player, ResourceLocation Id) {
        if (player instanceof EntityPlayerMP) {
            Advancement adv = ((EntityPlayerMP) player).getServerWorld().getAdvancementManager().getAdvancement(Id);
            return adv != null && ((EntityPlayerMP) player).getAdvancements().getProgress(adv).isDone();
        }
        return false;
    }

    /** Handles spawning of Particles */
    public void spawnParticle(int particleId, World world, double posX, double posY, double posZ, double speedX, double speedY, double speedZ, int... parameters)
    {
        if (world.isRemote)
        { spawnParticle(particleId, posX, posY, posZ, speedX, speedY, speedZ, parameters); }
        else
        { Main.network.sendToAllTracking( new ParticleSSMesage(particleId, posX, posY, posZ, speedX, speedY, speedZ, parameters), new NetworkRegistry.TargetPoint(world.provider.getDimension(), posX, posY, posZ, 0.0D)); }
    }

    /** This exists to be overridden in the ClientProxy! */
    public void spawnParticle(int particleId, double posX, double posY, double posZ, double speedX, double speedY, double speedZ, int... parameters) {}

    public void registerItemRenderer(Item item, int meta, String id) {
    }

    public void stopMusic() {}

    public void playMusic(SoundEvent soundEvent, @Nullable Entity linkedEntity) {}

    public void stopMusicFromBoss(SoundEvent soundEvent, @Nullable Entity linkedEntity) {}
}
