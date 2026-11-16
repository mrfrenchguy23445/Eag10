package net.minecraft.network;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.network.handshake.client.C00Handshake;
import net.minecraft.network.login.client.CPacketEncryptionResponse;
import net.minecraft.network.login.client.CPacketLoginStart;
import net.minecraft.network.login.server.SPacketEnableCompression;
import net.minecraft.network.login.server.SPacketEncryptionRequest;
import net.minecraft.network.login.server.SPacketLoginSuccess;
import net.minecraft.network.play.client.CPacketAnimation;
import net.minecraft.network.play.client.CPacketChatMessage;
import net.minecraft.network.play.client.CPacketClickWindow;
import net.minecraft.network.play.client.CPacketClientSettings;
import net.minecraft.network.play.client.CPacketClientStatus;
import net.minecraft.network.play.client.CPacketCloseWindow;
import net.minecraft.network.play.client.CPacketConfirmTeleport;
import net.minecraft.network.play.client.CPacketConfirmTransaction;
import net.minecraft.network.play.client.CPacketCreativeInventoryAction;
import net.minecraft.network.play.client.CPacketCustomPayload;
import net.minecraft.network.play.client.CPacketEnchantItem;
import net.minecraft.network.play.client.CPacketEntityAction;
import net.minecraft.network.play.client.CPacketHeldItemChange;
import net.minecraft.network.play.client.CPacketInput;
import net.minecraft.network.play.client.CPacketKeepAlive;
import net.minecraft.network.play.client.CPacketPlayer;
import net.minecraft.network.play.client.CPacketPlayerAbilities;
import net.minecraft.network.play.client.CPacketPlayerDigging;
import net.minecraft.network.play.client.CPacketPlayerTryUseItem;
import net.minecraft.network.play.client.CPacketPlayerTryUseItemOnBlock;
import net.minecraft.network.play.client.CPacketResourcePackStatus;
import net.minecraft.network.play.client.CPacketSpectate;
import net.minecraft.network.play.client.CPacketSteerBoat;
import net.minecraft.network.play.client.CPacketTabComplete;
import net.minecraft.network.play.client.CPacketUpdateSign;
import net.minecraft.network.play.client.CPacketUseEntity;
import net.minecraft.network.play.client.CPacketVehicleMove;
import net.minecraft.network.play.server.SPacketAnimation;
import net.minecraft.network.play.server.SPacketBlockAction;
import net.minecraft.network.play.server.SPacketBlockBreakAnim;
import net.minecraft.network.play.server.SPacketBlockChange;
import net.minecraft.network.play.server.SPacketCamera;
import net.minecraft.network.play.server.SPacketChangeGameState;
import net.minecraft.network.play.server.SPacketChat;
import net.minecraft.network.play.server.SPacketChunkData;
import net.minecraft.network.play.server.SPacketCloseWindow;
import net.minecraft.network.play.server.SPacketCollectItem;
import net.minecraft.network.play.server.SPacketCombatEvent;
import net.minecraft.network.play.server.SPacketConfirmTransaction;
import net.minecraft.network.play.server.SPacketCooldown;
import net.minecraft.network.play.server.SPacketCustomPayload;
import net.minecraft.network.play.server.SPacketCustomSound;
import net.minecraft.network.play.server.SPacketDestroyEntities;
import net.minecraft.network.play.server.SPacketDisconnect;
import net.minecraft.network.play.server.SPacketDisplayObjective;
import net.minecraft.network.play.server.SPacketEffect;
import net.minecraft.network.play.server.SPacketEntity;
import net.minecraft.network.play.server.SPacketEntityAttach;
import net.minecraft.network.play.server.SPacketEntityEffect;
import net.minecraft.network.play.server.SPacketEntityEquipment;
import net.minecraft.network.play.server.SPacketEntityHeadLook;
import net.minecraft.network.play.server.SPacketEntityMetadata;
import net.minecraft.network.play.server.SPacketEntityProperties;
import net.minecraft.network.play.server.SPacketEntityStatus;
import net.minecraft.network.play.server.SPacketEntityTeleport;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.network.play.server.SPacketExplosion;
import net.minecraft.network.play.server.SPacketHeldItemChange;
import net.minecraft.network.play.server.SPacketJoinGame;
import net.minecraft.network.play.server.SPacketKeepAlive;
import net.minecraft.network.play.server.SPacketMaps;
import net.minecraft.network.play.server.SPacketMoveVehicle;
import net.minecraft.network.play.server.SPacketMultiBlockChange;
import net.minecraft.network.play.server.SPacketOpenWindow;
import net.minecraft.network.play.server.SPacketParticles;
import net.minecraft.network.play.server.SPacketPlayerAbilities;
import net.minecraft.network.play.server.SPacketPlayerListHeaderFooter;
import net.minecraft.network.play.server.SPacketPlayerListItem;
import net.minecraft.network.play.server.SPacketPlayerPosLook;
import net.minecraft.network.play.server.SPacketRemoveEntityEffect;
import net.minecraft.network.play.server.SPacketResourcePackSend;
import net.minecraft.network.play.server.SPacketRespawn;
import net.minecraft.network.play.server.SPacketScoreboardObjective;
import net.minecraft.network.play.server.SPacketServerDifficulty;
import net.minecraft.network.play.server.SPacketSetExperience;
import net.minecraft.network.play.server.SPacketSetPassengers;
import net.minecraft.network.play.server.SPacketSetSlot;
import net.minecraft.network.play.server.SPacketSignEditorOpen;
import net.minecraft.network.play.server.SPacketSoundEffect;
import net.minecraft.network.play.server.SPacketSpawnExperienceOrb;
import net.minecraft.network.play.server.SPacketSpawnGlobalEntity;
import net.minecraft.network.play.server.SPacketSpawnMob;
import net.minecraft.network.play.server.SPacketSpawnObject;
import net.minecraft.network.play.server.SPacketSpawnPainting;
import net.minecraft.network.play.server.SPacketSpawnPlayer;
import net.minecraft.network.play.server.SPacketSpawnPosition;
import net.minecraft.network.play.server.SPacketStatistics;
import net.minecraft.network.play.server.SPacketTabComplete;
import net.minecraft.network.play.server.SPacketTeams;
import net.minecraft.network.play.server.SPacketTimeUpdate;
import net.minecraft.network.play.server.SPacketTitle;
import net.minecraft.network.play.server.SPacketUnloadChunk;
import net.minecraft.network.play.server.SPacketUpdateBossInfo;
import net.minecraft.network.play.server.SPacketUpdateHealth;
import net.minecraft.network.play.server.SPacketUpdateScore;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.network.play.server.SPacketUseBed;
import net.minecraft.network.play.server.SPacketWindowItems;
import net.minecraft.network.play.server.SPacketWindowProperty;
import net.minecraft.network.play.server.SPacketWorldBorder;
import net.minecraft.network.status.client.CPacketPing;
import net.minecraft.network.status.client.CPacketServerQuery;
import net.minecraft.network.status.server.SPacketPong;
import net.minecraft.network.status.server.SPacketServerInfo;
import net.lax1dude.eaglercraft.v1_8.log4j.LogManager;

public enum EnumConnectionState
{
    HANDSHAKING(-1)
    {
        {
            this.registerPacket(EnumPacketDirection.SERVERBOUND, C00Handshake.class);
        }
    },
    PLAY(0)
    {
        {
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSpawnObject.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSpawnExperienceOrb.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSpawnGlobalEntity.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSpawnMob.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSpawnPainting.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSpawnPlayer.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketAnimation.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketStatistics.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketBlockBreakAnim.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketUpdateTileEntity.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketBlockAction.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketBlockChange.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketUpdateBossInfo.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketServerDifficulty.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketTabComplete.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketChat.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketMultiBlockChange.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketConfirmTransaction.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketCloseWindow.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketOpenWindow.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketWindowItems.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketWindowProperty.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSetSlot.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketCooldown.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketCustomPayload.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketCustomSound.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketDisconnect.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntityStatus.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketExplosion.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketUnloadChunk.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketChangeGameState.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketKeepAlive.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketChunkData.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEffect.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketParticles.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketJoinGame.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketMaps.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntity.S15PacketEntityRelMove.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntity.S17PacketEntityLookMove.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntity.S16PacketEntityLook.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntity.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketMoveVehicle.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSignEditorOpen.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketPlayerAbilities.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketCombatEvent.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketPlayerListItem.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketPlayerPosLook.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketUseBed.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketDestroyEntities.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketRemoveEntityEffect.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketResourcePackSend.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketRespawn.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntityHeadLook.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketWorldBorder.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketCamera.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketHeldItemChange.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketDisplayObjective.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntityMetadata.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntityAttach.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntityVelocity.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntityEquipment.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSetExperience.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketUpdateHealth.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketScoreboardObjective.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSetPassengers.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketTeams.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketUpdateScore.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSpawnPosition.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketTimeUpdate.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketTitle.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketSoundEffect.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketPlayerListHeaderFooter.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketCollectItem.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntityTeleport.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntityProperties.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEntityEffect.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketConfirmTeleport.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketTabComplete.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketChatMessage.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketClientStatus.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketClientSettings.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketConfirmTransaction.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketEnchantItem.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketClickWindow.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketCloseWindow.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketCustomPayload.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketUseEntity.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketKeepAlive.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketPlayer.Position.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketPlayer.PositionRotation.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketPlayer.Rotation.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketPlayer.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketVehicleMove.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketSteerBoat.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketPlayerAbilities.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketPlayerDigging.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketEntityAction.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketInput.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketResourcePackStatus.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketHeldItemChange.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketCreativeInventoryAction.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketUpdateSign.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketAnimation.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketSpectate.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketPlayerTryUseItemOnBlock.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketPlayerTryUseItem.class);
        }
    },
    STATUS(1)
    {
        {
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketServerQuery.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketServerInfo.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketPing.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketPong.class);
        }
    },
    LOGIN(2)
    {
        {
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, net.minecraft.network.login.server.SPacketDisconnect.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEncryptionRequest.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketLoginSuccess.class);
            this.registerPacket(EnumPacketDirection.CLIENTBOUND, SPacketEnableCompression.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketLoginStart.class);
            this.registerPacket(EnumPacketDirection.SERVERBOUND, CPacketEncryptionResponse.class);
        }
    };

    private static final EnumConnectionState[] STATES_BY_ID = new EnumConnectionState[4];
    private static final Map < Class <? extends Packet<? >> , EnumConnectionState > STATES_BY_CLASS = Maps. < Class <? extends Packet<? >> , EnumConnectionState > newHashMap();
    private final int id;
    private final Map < EnumPacketDirection, BiMap < Integer, Class <? extends Packet<? >>> > directionMaps;

    private EnumConnectionState(int protocolId)
    {
        this.directionMaps = Maps.newEnumMap(EnumPacketDirection.class);
        this.id = protocolId;
    }

    protected EnumConnectionState registerPacket(EnumPacketDirection direction, Class <? extends Packet<? >> packetClass)
    {
        BiMap < Integer, Class <? extends Packet<? >>> bimap = (BiMap)this.directionMaps.get(direction);

        if (bimap == null)
        {
            bimap = HashBiMap. < Integer, Class <? extends Packet<? >>> create();
            this.directionMaps.put(direction, bimap);
        }

        if (bimap.containsValue(packetClass))
        {
            String s = direction + " packet " + packetClass + " is already known to ID " + bimap.inverse().get(packetClass);
            LogManager.getLogger().fatal(s);
            throw new IllegalArgumentException(s);
        }
        else
        {
            bimap.put(Integer.valueOf(bimap.size()), packetClass);
            return this;
        }
    }

    private static Packet<?> createPacketInstance(Class<? extends Packet<?>> oclass)
    {
        if (oclass == C00Handshake.class)
        {
            return new C00Handshake();
        }
        if (oclass == SPacketSpawnObject.class)
        {
            return new SPacketSpawnObject();
        }
        if (oclass == SPacketSpawnExperienceOrb.class)
        {
            return new SPacketSpawnExperienceOrb();
        }
        if (oclass == SPacketSpawnGlobalEntity.class)
        {
            return new SPacketSpawnGlobalEntity();
        }
        if (oclass == SPacketSpawnMob.class)
        {
            return new SPacketSpawnMob();
        }
        if (oclass == SPacketSpawnPainting.class)
        {
            return new SPacketSpawnPainting();
        }
        if (oclass == SPacketSpawnPlayer.class)
        {
            return new SPacketSpawnPlayer();
        }
        if (oclass == SPacketAnimation.class)
        {
            return new SPacketAnimation();
        }
        if (oclass == SPacketStatistics.class)
        {
            return new SPacketStatistics();
        }
        if (oclass == SPacketBlockBreakAnim.class)
        {
            return new SPacketBlockBreakAnim();
        }
        if (oclass == SPacketUpdateTileEntity.class)
        {
            return new SPacketUpdateTileEntity();
        }
        if (oclass == SPacketBlockAction.class)
        {
            return new SPacketBlockAction();
        }
        if (oclass == SPacketBlockChange.class)
        {
            return new SPacketBlockChange();
        }
        if (oclass == SPacketUpdateBossInfo.class)
        {
            return new SPacketUpdateBossInfo();
        }
        if (oclass == SPacketServerDifficulty.class)
        {
            return new SPacketServerDifficulty();
        }
        if (oclass == SPacketTabComplete.class)
        {
            return new SPacketTabComplete();
        }
        if (oclass == SPacketChat.class)
        {
            return new SPacketChat();
        }
        if (oclass == SPacketMultiBlockChange.class)
        {
            return new SPacketMultiBlockChange();
        }
        if (oclass == SPacketConfirmTransaction.class)
        {
            return new SPacketConfirmTransaction();
        }
        if (oclass == SPacketCloseWindow.class)
        {
            return new SPacketCloseWindow();
        }
        if (oclass == SPacketOpenWindow.class)
        {
            return new SPacketOpenWindow();
        }
        if (oclass == SPacketWindowItems.class)
        {
            return new SPacketWindowItems();
        }
        if (oclass == SPacketWindowProperty.class)
        {
            return new SPacketWindowProperty();
        }
        if (oclass == SPacketSetSlot.class)
        {
            return new SPacketSetSlot();
        }
        if (oclass == SPacketCooldown.class)
        {
            return new SPacketCooldown();
        }
        if (oclass == SPacketCustomPayload.class)
        {
            return new SPacketCustomPayload();
        }
        if (oclass == SPacketCustomSound.class)
        {
            return new SPacketCustomSound();
        }
        if (oclass == SPacketDisconnect.class)
        {
            return new SPacketDisconnect();
        }
        if (oclass == SPacketEntityStatus.class)
        {
            return new SPacketEntityStatus();
        }
        if (oclass == SPacketExplosion.class)
        {
            return new SPacketExplosion();
        }
        if (oclass == SPacketUnloadChunk.class)
        {
            return new SPacketUnloadChunk();
        }
        if (oclass == SPacketChangeGameState.class)
        {
            return new SPacketChangeGameState();
        }
        if (oclass == SPacketKeepAlive.class)
        {
            return new SPacketKeepAlive();
        }
        if (oclass == SPacketChunkData.class)
        {
            return new SPacketChunkData();
        }
        if (oclass == SPacketEffect.class)
        {
            return new SPacketEffect();
        }
        if (oclass == SPacketParticles.class)
        {
            return new SPacketParticles();
        }
        if (oclass == SPacketJoinGame.class)
        {
            return new SPacketJoinGame();
        }
        if (oclass == SPacketMaps.class)
        {
            return new SPacketMaps();
        }
        if (oclass == SPacketEntity.S15PacketEntityRelMove.class)
        {
            return new SPacketEntity.S15PacketEntityRelMove();
        }
        if (oclass == SPacketEntity.S17PacketEntityLookMove.class)
        {
            return new SPacketEntity.S17PacketEntityLookMove();
        }
        if (oclass == SPacketEntity.S16PacketEntityLook.class)
        {
            return new SPacketEntity.S16PacketEntityLook();
        }
        if (oclass == SPacketEntity.class)
        {
            return new SPacketEntity();
        }
        if (oclass == SPacketMoveVehicle.class)
        {
            return new SPacketMoveVehicle();
        }
        if (oclass == SPacketSignEditorOpen.class)
        {
            return new SPacketSignEditorOpen();
        }
        if (oclass == SPacketPlayerAbilities.class)
        {
            return new SPacketPlayerAbilities();
        }
        if (oclass == SPacketCombatEvent.class)
        {
            return new SPacketCombatEvent();
        }
        if (oclass == SPacketPlayerListItem.class)
        {
            return new SPacketPlayerListItem();
        }
        if (oclass == SPacketPlayerPosLook.class)
        {
            return new SPacketPlayerPosLook();
        }
        if (oclass == SPacketUseBed.class)
        {
            return new SPacketUseBed();
        }
        if (oclass == SPacketDestroyEntities.class)
        {
            return new SPacketDestroyEntities();
        }
        if (oclass == SPacketRemoveEntityEffect.class)
        {
            return new SPacketRemoveEntityEffect();
        }
        if (oclass == SPacketResourcePackSend.class)
        {
            return new SPacketResourcePackSend();
        }
        if (oclass == SPacketRespawn.class)
        {
            return new SPacketRespawn();
        }
        if (oclass == SPacketEntityHeadLook.class)
        {
            return new SPacketEntityHeadLook();
        }
        if (oclass == SPacketWorldBorder.class)
        {
            return new SPacketWorldBorder();
        }
        if (oclass == SPacketCamera.class)
        {
            return new SPacketCamera();
        }
        if (oclass == SPacketHeldItemChange.class)
        {
            return new SPacketHeldItemChange();
        }
        if (oclass == SPacketDisplayObjective.class)
        {
            return new SPacketDisplayObjective();
        }
        if (oclass == SPacketEntityMetadata.class)
        {
            return new SPacketEntityMetadata();
        }
        if (oclass == SPacketEntityAttach.class)
        {
            return new SPacketEntityAttach();
        }
        if (oclass == SPacketEntityVelocity.class)
        {
            return new SPacketEntityVelocity();
        }
        if (oclass == SPacketEntityEquipment.class)
        {
            return new SPacketEntityEquipment();
        }
        if (oclass == SPacketSetExperience.class)
        {
            return new SPacketSetExperience();
        }
        if (oclass == SPacketUpdateHealth.class)
        {
            return new SPacketUpdateHealth();
        }
        if (oclass == SPacketScoreboardObjective.class)
        {
            return new SPacketScoreboardObjective();
        }
        if (oclass == SPacketSetPassengers.class)
        {
            return new SPacketSetPassengers();
        }
        if (oclass == SPacketTeams.class)
        {
            return new SPacketTeams();
        }
        if (oclass == SPacketUpdateScore.class)
        {
            return new SPacketUpdateScore();
        }
        if (oclass == SPacketSpawnPosition.class)
        {
            return new SPacketSpawnPosition();
        }
        if (oclass == SPacketTimeUpdate.class)
        {
            return new SPacketTimeUpdate();
        }
        if (oclass == SPacketTitle.class)
        {
            return new SPacketTitle();
        }
        if (oclass == SPacketSoundEffect.class)
        {
            return new SPacketSoundEffect();
        }
        if (oclass == SPacketPlayerListHeaderFooter.class)
        {
            return new SPacketPlayerListHeaderFooter();
        }
        if (oclass == SPacketCollectItem.class)
        {
            return new SPacketCollectItem();
        }
        if (oclass == SPacketEntityTeleport.class)
        {
            return new SPacketEntityTeleport();
        }
        if (oclass == SPacketEntityProperties.class)
        {
            return new SPacketEntityProperties();
        }
        if (oclass == SPacketEntityEffect.class)
        {
            return new SPacketEntityEffect();
        }
        if (oclass == CPacketConfirmTeleport.class)
        {
            return new CPacketConfirmTeleport();
        }
        if (oclass == CPacketTabComplete.class)
        {
            return new CPacketTabComplete();
        }
        if (oclass == CPacketChatMessage.class)
        {
            return new CPacketChatMessage();
        }
        if (oclass == CPacketClientStatus.class)
        {
            return new CPacketClientStatus();
        }
        if (oclass == CPacketClientSettings.class)
        {
            return new CPacketClientSettings();
        }
        if (oclass == CPacketConfirmTransaction.class)
        {
            return new CPacketConfirmTransaction();
        }
        if (oclass == CPacketEnchantItem.class)
        {
            return new CPacketEnchantItem();
        }
        if (oclass == CPacketClickWindow.class)
        {
            return new CPacketClickWindow();
        }
        if (oclass == CPacketCloseWindow.class)
        {
            return new CPacketCloseWindow();
        }
        if (oclass == CPacketCustomPayload.class)
        {
            return new CPacketCustomPayload();
        }
        if (oclass == CPacketUseEntity.class)
        {
            return new CPacketUseEntity();
        }
        if (oclass == CPacketKeepAlive.class)
        {
            return new CPacketKeepAlive();
        }
        if (oclass == CPacketPlayer.Position.class)
        {
            return new CPacketPlayer.Position();
        }
        if (oclass == CPacketPlayer.PositionRotation.class)
        {
            return new CPacketPlayer.PositionRotation();
        }
        if (oclass == CPacketPlayer.Rotation.class)
        {
            return new CPacketPlayer.Rotation();
        }
        if (oclass == CPacketPlayer.class)
        {
            return new CPacketPlayer();
        }
        if (oclass == CPacketVehicleMove.class)
        {
            return new CPacketVehicleMove();
        }
        if (oclass == CPacketSteerBoat.class)
        {
            return new CPacketSteerBoat();
        }
        if (oclass == CPacketPlayerAbilities.class)
        {
            return new CPacketPlayerAbilities();
        }
        if (oclass == CPacketPlayerDigging.class)
        {
            return new CPacketPlayerDigging();
        }
        if (oclass == CPacketEntityAction.class)
        {
            return new CPacketEntityAction();
        }
        if (oclass == CPacketInput.class)
        {
            return new CPacketInput();
        }
        if (oclass == CPacketResourcePackStatus.class)
        {
            return new CPacketResourcePackStatus();
        }
        if (oclass == CPacketHeldItemChange.class)
        {
            return new CPacketHeldItemChange();
        }
        if (oclass == CPacketCreativeInventoryAction.class)
        {
            return new CPacketCreativeInventoryAction();
        }
        if (oclass == CPacketUpdateSign.class)
        {
            return new CPacketUpdateSign();
        }
        if (oclass == CPacketAnimation.class)
        {
            return new CPacketAnimation();
        }
        if (oclass == CPacketSpectate.class)
        {
            return new CPacketSpectate();
        }
        if (oclass == CPacketPlayerTryUseItemOnBlock.class)
        {
            return new CPacketPlayerTryUseItemOnBlock();
        }
        if (oclass == CPacketPlayerTryUseItem.class)
        {
            return new CPacketPlayerTryUseItem();
        }
        if (oclass == CPacketServerQuery.class)
        {
            return new CPacketServerQuery();
        }
        if (oclass == SPacketServerInfo.class)
        {
            return new SPacketServerInfo();
        }
        if (oclass == CPacketPing.class)
        {
            return new CPacketPing();
        }
        if (oclass == SPacketPong.class)
        {
            return new SPacketPong();
        }
        if (oclass == net.minecraft.network.login.server.SPacketDisconnect.class)
        {
            return new net.minecraft.network.login.server.SPacketDisconnect();
        }
        if (oclass == SPacketEncryptionRequest.class)
        {
            return new SPacketEncryptionRequest();
        }
        if (oclass == SPacketLoginSuccess.class)
        {
            return new SPacketLoginSuccess();
        }
        if (oclass == SPacketEnableCompression.class)
        {
            return new SPacketEnableCompression();
        }
        if (oclass == CPacketLoginStart.class)
        {
            return new CPacketLoginStart();
        }
        if (oclass == CPacketEncryptionResponse.class)
        {
            return new CPacketEncryptionResponse();
        }

        return null;
    }

    public Integer getPacketId(EnumPacketDirection direction, Packet<?> packetIn)
    {
        return (Integer)((BiMap)this.directionMaps.get(direction)).inverse().get(packetIn.getClass());
    }

    @Nullable
    public Packet<?> getPacket(EnumPacketDirection direction, int packetId) throws InstantiationException, IllegalAccessException {
        Class <? extends Packet<? >> oclass = (Class)((BiMap)this.directionMaps.get(direction)).get(Integer.valueOf(packetId));
        return oclass == null ? null : createPacketInstance(oclass);
    }

    public int getId()
    {
        return this.id;
    }

    public static EnumConnectionState getById(int stateId)
    {
        return stateId >= -1 && stateId <= 2 ? STATES_BY_ID[stateId - -1] : null;
    }

    public static EnumConnectionState getFromPacket(Packet<?> packetIn)
    {
        return (EnumConnectionState)STATES_BY_CLASS.get(packetIn.getClass());
    }

    static {
        for (EnumConnectionState enumconnectionstate : values())
        {
            int i = enumconnectionstate.getId();

            if (i < -1 || i > 2)
            {
                throw new Error("Invalid protocol ID " + Integer.toString(i));
            }

            STATES_BY_ID[i - -1] = enumconnectionstate;

            for (EnumPacketDirection enumpacketdirection : enumconnectionstate.directionMaps.keySet())
            {
                for (Class <? extends Packet<? >> oclass : (enumconnectionstate.directionMaps.get(enumpacketdirection)).values())
                {
                    if (STATES_BY_CLASS.containsKey(oclass) && STATES_BY_CLASS.get(oclass) != enumconnectionstate)
                    {
                        throw new Error("Packet " + oclass + " is already assigned to protocol " + STATES_BY_CLASS.get(oclass) + " - can\'t reassign to " + enumconnectionstate);
                    }

                    STATES_BY_CLASS.put(oclass, enumconnectionstate);
                }
            }
        }
    }
}
