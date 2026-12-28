package net.togyk.myneheroes.networking;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SpecificAbilityKeybindPayload(Identifier abilityId, int type) implements CustomPayload {
    public static final Id<SpecificAbilityKeybindPayload> ID = new Id<>(ModMessages.SPECIFIC_KEYBIND_PACKET_ID);
    public static final PacketCodec<RegistryByteBuf, SpecificAbilityKeybindPayload> CODEC = PacketCodec.tuple(
            Identifier.PACKET_CODEC, SpecificAbilityKeybindPayload::abilityId,
            //0: use
            //1: press
            //2: release
            PacketCodecs.INTEGER, SpecificAbilityKeybindPayload::type,
            SpecificAbilityKeybindPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
