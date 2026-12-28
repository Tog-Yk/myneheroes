package net.togyk.myneheroes.keybind;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import net.togyk.myneheroes.ability.Ability;
import net.togyk.myneheroes.ability.ScrollableAbility;
import net.togyk.myneheroes.event.MouseScrollCallback;
import net.togyk.myneheroes.networking.*;
import net.togyk.myneheroes.util.ClientScrollData;
import net.togyk.myneheroes.util.PlayerAbilities;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModKeybindingHelper {
    private static boolean firstWasPressed = false;
    private static boolean secondWasPressed = false;
    private static boolean thirdWasPressed = false;
    private static boolean fourthWasPressed = false;

    public static Map<KeyBinding, Boolean> abilitiesPressed = new HashMap<>();

    private static boolean toggleFaceplateWasPressed = false;

    private static boolean AbilitiesBlockedForScrolling = false;

    private static int powerScrollCooldown = 0;

    public static void registerModKeybingHelper() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            PlayerEntity player = client.player;

            if (player != null) {
                for (Map.Entry<Identifier, KeyBinding> entry : ModKeyBinds.abilities.entrySet()) {
                    Identifier id = entry.getKey();
                    KeyBinding key = entry.getValue();

                    Ability ability = ((PlayerAbilities) player).myneheroes$getFilteredAbilities().stream().filter(abilityFiltered -> abilityFiltered.getId().equals(id)).findFirst().orElse(null);

                    boolean wasPressed = abilitiesPressed.getOrDefault(key, false);

                    if (ability != null) {
                        if (key.isPressed() && ability.isUsable()) {
                            if (ability.canHold(player)) {
                                ability.held(player);
                                ClientPlayNetworking.send(new SpecificAbilityKeybindPayload(id, 1));
                            }
                            if (!wasPressed) {
                                ability.pressed(player);
                                ClientPlayNetworking.send(new SpecificAbilityKeybindPayload(id, 0));
                            }
                        } else if (wasPressed) {
                            ability.released(player);
                            ClientPlayNetworking.send(new SpecificAbilityKeybindPayload(id, 3));
                        } else {
                            ability.notPressed(player);
                            ClientPlayNetworking.send(new SpecificAbilityKeybindPayload(id, 2));
                        }
                    }

                    abilitiesPressed.put(key, key.isPressed());
                }

                Ability firstAbility = ((PlayerAbilities) player).myneheroes$getFirstAbility();
                if (firstAbility != null) {
                    if (ModKeyBinds.useFirstAbility.isPressed() && firstAbility.isUsable()) {
                        if (!AbilitiesBlockedForScrolling) {
                            if (firstAbility.canHold(player)) {
                                firstAbility.held(player);
                                ClientPlayNetworking.send(new AbilityKeybindPayload(0, 1));
                            }
                            if (!firstWasPressed) {
                                firstAbility.pressed(player);
                                ClientPlayNetworking.send(new AbilityKeybindPayload(0, 0));
                            }
                        }
                    } else if (firstWasPressed) {
                        if (AbilitiesBlockedForScrolling) {
                            AbilitiesBlockedForScrolling = false;
                        } else {
                            firstAbility.released(player);
                            ClientPlayNetworking.send(new AbilityKeybindPayload(0, 3));
                        }
                    } else {
                        firstAbility.notPressed(player);
                        ClientPlayNetworking.send(new AbilityKeybindPayload(0, 2));
                    }
                }

                firstWasPressed = ModKeyBinds.useFirstAbility.isPressed();


                Ability secondAbility = ((PlayerAbilities) player).myneheroes$getSecondAbility();
                if (secondAbility != null) {
                    if (ModKeyBinds.useSecondAbility.isPressed() && secondAbility.isUsable()) {
                        if (!AbilitiesBlockedForScrolling) {
                            if (secondAbility.canHold(player)) {
                                secondAbility.held(player);
                                ClientPlayNetworking.send(new AbilityKeybindPayload(1, 1));
                            }
                            if (!secondWasPressed) {
                                secondAbility.pressed(player);
                                ClientPlayNetworking.send(new AbilityKeybindPayload(1, 0));
                            }
                        }
                    } else if (secondWasPressed) {
                        if (AbilitiesBlockedForScrolling)  {
                            AbilitiesBlockedForScrolling = false;
                        } else {
                            secondAbility.released(player);
                            ClientPlayNetworking.send(new AbilityKeybindPayload(1, 3));
                        }
                    } else {
                        secondAbility.notPressed(player);
                        ClientPlayNetworking.send(new AbilityKeybindPayload(1, 2));
                    }
                }

                secondWasPressed = ModKeyBinds.useSecondAbility.isPressed();


                Ability thirdAbility = ((PlayerAbilities) player).myneheroes$getThirdAbility();
                if (thirdAbility != null) {
                    if (ModKeyBinds.useThirdAbility.isPressed() && thirdAbility.isUsable()) {
                        if (!AbilitiesBlockedForScrolling && thirdAbility.isUsable()) {
                            if (thirdAbility.canHold(player)) {
                                thirdAbility.held(player);
                                ClientPlayNetworking.send(new AbilityKeybindPayload(2, 1));
                            }
                            if (!thirdWasPressed) {
                                thirdAbility.pressed(player);
                                ClientPlayNetworking.send(new AbilityKeybindPayload(2, 0));
                            }
                        }
                    } else if (thirdWasPressed) {
                        if (AbilitiesBlockedForScrolling) {
                            AbilitiesBlockedForScrolling = false;
                        } else {
                            thirdAbility.released(player);
                            ClientPlayNetworking.send(new AbilityKeybindPayload(2, 3));
                        }
                    } else {
                        thirdAbility.notPressed(player);
                        ClientPlayNetworking.send(new AbilityKeybindPayload(2, 2));
                    }
                }

                thirdWasPressed = ModKeyBinds.useThirdAbility.isPressed();


                Ability fourthAbility = ((PlayerAbilities) player).myneheroes$getFourthAbility();
                if (fourthAbility != null) {
                    if (ModKeyBinds.useFourthAbility.isPressed() && fourthAbility.isUsable()) {
                        if (!AbilitiesBlockedForScrolling && fourthAbility.isUsable()) {
                            if (fourthAbility.canHold(player)) {
                                fourthAbility.held(player);
                                ClientPlayNetworking.send(new AbilityKeybindPayload(3, 1));
                            }
                            if (!fourthWasPressed) {
                                fourthAbility.pressed(player);
                                ClientPlayNetworking.send(new AbilityKeybindPayload(3, 0));
                            }
                        }
                    } else if (fourthWasPressed) {
                        if (AbilitiesBlockedForScrolling) {
                            AbilitiesBlockedForScrolling = false;
                        } else {
                            fourthAbility.released(player);
                            ClientPlayNetworking.send(new AbilityKeybindPayload(3, 3));
                        }
                    } else {
                        fourthAbility.notPressed(player);
                        ClientPlayNetworking.send(new AbilityKeybindPayload(3, 2));
                    }
                }

                fourthWasPressed = ModKeyBinds.useFourthAbility.isPressed();

                //call the release method for every ability you can't press
                List<Ability> abilities = ((PlayerAbilities) player).myneheroes$getAbilities();
                for (int i = 0; i < abilities.size(); i++) {
                    if (i < ((PlayerAbilities) player).myneheroes$getScrolledAbilityOffset() || i > ((PlayerAbilities) player).myneheroes$getScrolledAbilityOffset() + 3) {
                        Ability ability = abilities.get(i);
                        ability.notPressed(player);
                    }
                }
                if (powerScrollCooldown == 0) {

                    if (ModKeyBinds.powersScrollUp.isPressed()) {
                        ClientScrollData.scrollPowersFurther(client.player);
                        powerScrollCooldown = 5;
                    }
                    if (ModKeyBinds.powersScrollDown.isPressed()) {
                        ClientScrollData.scrollPowersBack(client.player);
                        powerScrollCooldown = 5;
                    }
                } else {
                    powerScrollCooldown--;
                }

                if (ModKeyBinds.toggleFaceplate.isPressed()) {
                    if (!toggleFaceplateWasPressed) {
                        ClientPlayNetworking.send(new ToggleFaceplatePayload());
                    }
                    toggleFaceplateWasPressed = true;
                } else {
                    toggleFaceplateWasPressed = false;
                }
            }
        });

        //call the release method for every ability you can't press on the server
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            for (PlayerEntity player : server.getPlayerManager().getPlayerList()) {
                //call the release method for every ability you can't press
                List<Ability> abilities = ((PlayerAbilities) player).myneheroes$getAbilities();
                for (int i = 0; i < abilities.size(); i++) {
                    if (i < ((PlayerAbilities) player).myneheroes$getScrolledAbilityOffset() || i > ((PlayerAbilities) player).myneheroes$getScrolledAbilityOffset() + 3) {
                        Ability ability = abilities.get(i);
                        ability.notPressed(player);
                    }
                }
            }
        });

        MouseScrollCallback.EVENT.register((
                (client, mouseX, mouseY, hScroll, vScroll) -> {
                    PlayerEntity player = client.player;
                    if (client.currentScreen == null && player != null && !AbilitiesBlockedForScrolling) {
                        for (Map.Entry<Identifier, KeyBinding> entry : ModKeyBinds.abilities.entrySet()) {
                            Identifier id = entry.getKey();
                            KeyBinding keyBinding = entry.getValue();

                            if (keyBinding.isPressed()) {
                                Ability ability = ((PlayerAbilities) player).myneheroes$getFilteredAbilities().stream().filter(abilityFiltered -> abilityFiltered.getId().equals(id)).findFirst().orElse(null);

                                if (ability instanceof ScrollableAbility scrollableAbility && ability.isUsable()) {
                                    ClientPlayNetworking.send(new SpecificAbilityScrollPayload(id, mouseX, mouseY, vScroll, hScroll));
                                    if (scrollableAbility.scroll(mouseX, mouseY, vScroll, hScroll)) return true;
                                }
                            }
                        }
                        if (ModKeyBinds.useFirstAbility.isPressed()) {
                            Ability ability = ((PlayerAbilities) player).myneheroes$getFirstAbility();
                            if (ability instanceof ScrollableAbility scrollableAbility && ability.isUsable()) {
                                ClientPlayNetworking.send(new AbilityScrollPayload(0, mouseX, mouseY, vScroll, hScroll));
                                if (scrollableAbility.scroll(mouseX, mouseY, vScroll, hScroll)) return true;
                            }
                        }
                        if (ModKeyBinds.useSecondAbility.isPressed()) {
                            Ability ability = ((PlayerAbilities) player).myneheroes$getSecondAbility();
                            if (ability instanceof ScrollableAbility scrollableAbility && ability.isUsable()) {
                                ClientPlayNetworking.send(new AbilityScrollPayload(1, mouseX, mouseY, vScroll, hScroll));
                                if (scrollableAbility.scroll(mouseX, mouseY, vScroll, hScroll)) return true;
                            }
                        }
                        if (ModKeyBinds.useThirdAbility.isPressed()) {
                            Ability ability = ((PlayerAbilities) player).myneheroes$getThirdAbility();
                            if (ability instanceof ScrollableAbility scrollableAbility && ability.isUsable()) {
                                ClientPlayNetworking.send(new AbilityScrollPayload(2, mouseX, mouseY, vScroll, hScroll));
                                if (scrollableAbility.scroll(mouseX, mouseY, vScroll, hScroll)) return true;
                            }
                        }
                        if (ModKeyBinds.useFourthAbility.isPressed()) {
                            Ability ability = ((PlayerAbilities) player).myneheroes$getFourthAbility();
                            if (ability instanceof ScrollableAbility scrollableAbility && ability.isUsable()) {
                                ClientPlayNetworking.send(new AbilityScrollPayload(3, mouseX, mouseY, vScroll, hScroll));
                                return scrollableAbility.scroll(mouseX, mouseY, vScroll, hScroll);
                            }
                        }
                    }
                    return false;
                }
        ));

        MouseScrollCallback.EVENT.register((
                (client, mouseX, mouseY, hScroll, vScroll) -> {
                    PlayerEntity player = client.player;
                    if (client.currentScreen == null && player != null) {
                        if (ModKeyBinds.scrollAbilitiesWithoutUsing.isPressed() || ModKeyBinds.useFirstAbility.isPressed() || ModKeyBinds.useSecondAbility.isPressed() || ModKeyBinds.useThirdAbility.isPressed() || ModKeyBinds.useFourthAbility.isPressed()) {
                            if (client.player != null) {
                                int current = ClientScrollData.getScrolledAbilitiesOffset(client.player);
                                int maxScroll = ClientScrollData.getMaxAbilityScroll(client.player);
                                int target = Math.clamp((int) (current + -vScroll), 0, maxScroll);
                                if (target != current) {
                                    if (!ModKeyBinds.scrollAbilitiesWithoutUsing.isPressed()) {
                                        AbilitiesBlockedForScrolling = true;
                                    }
                                    ClientScrollData.setScrolledAbilitiesOffset(client.player, target);
                                    return true;
                                }
                            }
                            return true;
                        }
                    }
                    return false;
                }
        ));
    }
}
