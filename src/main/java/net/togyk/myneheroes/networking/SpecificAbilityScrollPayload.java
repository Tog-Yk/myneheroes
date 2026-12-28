package net.togyk.myneheroes.networking;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record SpecificAbilityScrollPayload(Identifier abilityId, double mouseX, double mouseY, double vScroll, double hScroll) implements CustomPayload {
    public static final Id<SpecificAbilityScrollPayload> ID = new Id<>(ModMessages.SPECIFIC_ABILITY_SCROLL_PACKET_ID);
    public static final PacketCodec<RegistryByteBuf, SpecificAbilityScrollPayload> CODEC = PacketCodec.tuple(
            Identifier.PACKET_CODEC, SpecificAbilityScrollPayload::abilityId,
            PacketCodecs.DOUBLE, SpecificAbilityScrollPayload::mouseX,
            PacketCodecs.DOUBLE, SpecificAbilityScrollPayload::mouseY,
            PacketCodecs.DOUBLE, SpecificAbilityScrollPayload::vScroll,
            PacketCodecs.DOUBLE, SpecificAbilityScrollPayload::hScroll,
            SpecificAbilityScrollPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
