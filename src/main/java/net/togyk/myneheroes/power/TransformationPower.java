package net.togyk.myneheroes.power;

import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.entity.attribute.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtList;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.Identifier;
import net.togyk.myneheroes.MyneHeroes;
import net.togyk.myneheroes.ability.Ability;
import net.togyk.myneheroes.ability.AttributeModifierAbility;
import net.togyk.myneheroes.util.AbilityUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;

public class TransformationPower extends Power implements VariableLinkedPower {
    private int transformationTime = 0;
    protected final int maxTransformationTime;
    private boolean transforming = true;

    protected final transformationAttributeModifiers attributeModifiers;

    protected List<Ability> notTransformedAbilities;
    protected List<Ability> transformedAbilities;

    public TransformationPower(Identifier id, int maxTransformationTime, int color, List<Ability> abilities, Settings settings, transformationAttributeModifiers attributeModifiers) {
        this(id, maxTransformationTime, color, abilities, List.of(), List.of(), settings, attributeModifiers);
    }

    public TransformationPower(Identifier id, int maxTransformationTime, int color, List<Ability> commonAbilities, List<Ability> notTransformedAbilities, List<Ability> transformedAbilities, Settings settings, transformationAttributeModifiers attributeModifiers) {
        super(id, color, commonAbilities, settings, new attributeModifiers());
        this.notTransformedAbilities = notTransformedAbilities.stream().map(Ability::copy).toList();
        this.transformedAbilities = transformedAbilities.stream().map(Ability::copy).toList();

        this.maxTransformationTime = maxTransformationTime;
        this.attributeModifiers = attributeModifiers;
    }

    @Override
    public void tick(PlayerEntity player) {
        if (this.isTransforming()) {
            if (this.getTransformationTime() < this.getMaxTransformationTime()) {
                this.setTransformationTime(this.getTransformationTime() + 1);
            } else {
                this.setTransformationTime(this.getMaxTransformationTime());
            }
        } else {
            if (this.getTransformationTime() > 0) {
                this.setTransformationTime(this.getTransformationTime() - 1);
            } else {
                this.setTransformationTime(0);
            }
        }
        super.tick(player);
    }


    public void saveNotTransformedAbilitiesDoNotAdd(List<Ability> abilities) {
        List<Ability> currentAbilities = this.notTransformedAbilities;
        List<Identifier> ids = currentAbilities.stream().map(Ability::getId).toList();

        for (Ability ability : abilities) {
            if (ids.contains(ability.getId())) {
                int index = ids.indexOf(ability.getId());
                currentAbilities.get(index).readNbt(ability.writeNbt(new NbtCompound()));
            }
        }
    }

    public void saveTransformedAbilitiesDoNotAdd(List<Ability> abilities) {
        List<Ability> currentAbilities = this.transformedAbilities;
        List<Identifier> ids = currentAbilities.stream().map(Ability::getId).toList();

        for (Ability ability : abilities) {
            if (ids.contains(ability.getId())) {
                int index = ids.indexOf(ability.getId());
                currentAbilities.get(index).readNbt(ability.writeNbt(new NbtCompound()));
            }
        }
    }

    @Override
    public List<Ability> getAbilities() {
        List<Ability> abilities = new ArrayList<>(super.getAbilities());
        if (this.transformationTime == 0) {
            abilities.addAll(notTransformedAbilities);
        } else if (this.transformationTime == maxTransformationTime) {
            abilities.addAll(transformedAbilities);
        }
        return List.copyOf(abilities);
    }

    public void setTransformationTime(int transformationTime) {
        this.transformationTime = transformationTime;
    }

    public int getTransformationTime() {
        return transformationTime;
    }

    public int getMaxTransformationTime() {
        return maxTransformationTime;
    }

    public double getTransformationProgress() {
        return (double) getTransformationTime() / getMaxTransformationTime();
    }

    @Override
    public transformationAttributeModifiers getAttributeModifiers() {
        return attributeModifiers
                .addAttributeModifier(EntityAttributes.GENERIC_ARMOR, Identifier.of(MyneHeroes.MOD_ID, "power.armor"), EntityAttributeModifier.Operation.ADD_VALUE, transformationProgress -> this.getArmor() * transformationProgress);
    }

    public boolean isTransforming() {
        return transforming;
    }

    public void setTransforming(boolean transforming) {
        this.transforming = transforming;
    }

    @Override
    public boolean overridesBaseSkin() {
        return super.overridesBaseSkin() && this.getTransformationProgress() == 1.0D;
    }

    @Override
    public boolean appliesSkin() {
        return super.appliesSkin() && this.getTransformationProgress() != 0.0D;
    }

    @Override
    public int getSkinOpacity() {
        return (int) (0xFF * this.getTransformationProgress());
    }

    @Override
    public NbtCompound writeNbt(NbtCompound nbt) {
        nbt.putBoolean("transforming", this.isTransforming());
        nbt.putInt("transformation_time", this.getTransformationTime());

        NbtList notTransformedAbilitiesNbt = new NbtList();
        for (Ability ability : this.notTransformedAbilities) {
            if (ability != null) {
                ability.setHolder(this);
                notTransformedAbilitiesNbt.add(ability.writeNbt(new NbtCompound()));
            }
        }
        nbt.put("not_transformed_abilities", notTransformedAbilitiesNbt);

        NbtList transformedAbilitiesNbt = new NbtList();
        for (Ability ability : this.transformedAbilities) {
            if (ability != null) {
                ability.setHolder(this);
                transformedAbilitiesNbt.add(ability.writeNbt(new NbtCompound()));
            }
        }
        nbt.put("transformed_abilities", transformedAbilitiesNbt);

        return super.writeNbt(nbt);
    }

    @Override
    public Object get(String name) {
        if (name.equals("transforming")) {
            return this.isTransforming();
        }
        return null;
    }

    @Override
    public boolean canSet(String name, Object variable) {
        return name.equals("transforming") && variable instanceof Boolean;
    }

    @Override
    public void set(String name, Object variable) {
        if (name.equals("transforming") && variable instanceof Boolean transforming) {
            this.setTransforming(transforming);
        }
    }

    @Override
    public void readNbt(NbtCompound nbt) {
        super.readNbt(nbt);

        if (nbt.contains("transforming")) {
            this.setTransforming(nbt.getBoolean("transforming"));
        }

        if (nbt.contains("transformation_time")) {
            this.setTransformationTime(nbt.getInt("transformation_time"));
        }


        NbtList notTransformedAbilitiesNbt = new NbtList();
        if (nbt.contains("not_transformed_abilities")) {
            notTransformedAbilitiesNbt = nbt.getList("not_transformed_abilities", NbtElement.COMPOUND_TYPE);
        }
        List<Ability> notTransformedAbilitiesList = new ArrayList<>();
        for (NbtElement nbtElement : notTransformedAbilitiesNbt) {
            if (nbtElement instanceof NbtCompound nbtCompound) {
                Ability ability = AbilityUtil.nbtToAbility(nbtCompound);
                notTransformedAbilitiesList.add(ability);
            }
        }
        saveNotTransformedAbilitiesDoNotAdd(notTransformedAbilitiesList);



        NbtList transformedAbilitiesNbt = new NbtList();
        if (nbt.contains("transformed_abilities")) {
            transformedAbilitiesNbt = nbt.getList("transformed_abilities", NbtElement.COMPOUND_TYPE);
        }
        List<Ability> transformedAbilitiesList = new ArrayList<>();
        for (NbtElement nbtElement : transformedAbilitiesNbt) {
            if (nbtElement instanceof NbtCompound nbtCompound) {
                Ability ability = AbilityUtil.nbtToAbility(nbtCompound);
                transformedAbilitiesList.add(ability);
            }
        }
        saveTransformedAbilitiesDoNotAdd(transformedAbilitiesList);
    }

    @Override
    public boolean allowFlying(PlayerEntity player) {
        return super.allowFlying(player) && this.getTransformationProgress() == 1.0D;
    }

    @Override
    public boolean canSuperJump() {
        return super.canSuperJump() && this.getTransformationProgress() == 1.0D;
    }

    public static class transformationAttributeModifiers extends Power.attributeModifiers {
        private final Map<RegistryEntry<EntityAttribute>, PowerAttributeModifierCreator> modifiers = new Object2ObjectOpenHashMap();


        public transformationAttributeModifiers addAttributeModifier(RegistryEntry<EntityAttribute> attribute, Identifier id, EntityAttributeModifier.Operation operation, Function<Double, Double> valueSupplier) {
            this.modifiers.put(attribute, new PowerAttributeModifierCreator(id, operation, valueSupplier));
            return this;
        }

        public transformationAttributeModifiers addAttributeModifier(RegistryEntry<EntityAttribute> attribute, Identifier id, EntityAttributeModifier.Operation operation, Double notTransformed, Double transformed) {
            this.modifiers.put(attribute, new PowerAttributeModifierCreator(id, operation, transformationProgress -> notTransformed + (transformed - notTransformed) * transformationProgress));
            return this;
        }

        @Override
        public transformationAttributeModifiers addAttributeModifier(RegistryEntry<EntityAttribute> attribute, Identifier id, EntityAttributeModifier.Operation operation, Supplier<Double> valueSupplier) {
            this.modifiers.put(attribute, new PowerAttributeModifierCreator(id, operation, transformationProgress -> valueSupplier.get() * transformationProgress));
            return this;
        }

        public transformationAttributeModifiers() {
        }
    }

    @Override
    public void applyAttributes(AttributeContainer attributeContainer) {
        for(Map.Entry<RegistryEntry<EntityAttribute>, PowerAttributeModifierCreator> entry : this.getAttributeModifiers().modifiers.entrySet()) {
            EntityAttributeInstance entityAttributeInstance = attributeContainer.getCustomInstance(entry.getKey());
            if (entityAttributeInstance != null) {
                entityAttributeInstance.removeModifier((entry.getValue()).id());
                entityAttributeInstance.addPersistentModifier((entry.getValue()).createAttributeModifier(this));
            }
        }
        //also apply attribute modifiers from abilities
        for(Ability ability : this.getAbilities()) {
            if (ability instanceof AttributeModifierAbility modifierAbility) {
                for(Map.Entry<RegistryEntry<EntityAttribute>, AttributeModifierAbility.AbilityAttributeModifierCreator> entry : modifierAbility.getAttributeModifiers().modifiers.entrySet()) {
                    EntityAttributeInstance entityAttributeInstance = attributeContainer.getCustomInstance(entry.getKey());
                    if (entityAttributeInstance != null) {
                        entityAttributeInstance.removeModifier((entry.getValue()).id());
                        entityAttributeInstance.addPersistentModifier((entry.getValue()).createAttributeModifier());
                    }
                }
            }
        }
    }

    @Override
    public void removeAttributes(AttributeContainer attributeContainer) {
        for(Map.Entry<RegistryEntry<EntityAttribute>, PowerAttributeModifierCreator> entry : this.getAttributeModifiers().modifiers.entrySet()) {
            EntityAttributeInstance entityAttributeInstance = attributeContainer.getCustomInstance(entry.getKey());
            if (entityAttributeInstance != null) {
                entityAttributeInstance.removeModifier((entry.getValue()).id());
            }
        }
        //also apply attribute modifiers from abilities
        for(Ability ability : this.getAbilities()) {
            if (ability instanceof AttributeModifierAbility modifierAbility) {
                for(Map.Entry<RegistryEntry<EntityAttribute>, AttributeModifierAbility.AbilityAttributeModifierCreator> entry : modifierAbility.getAttributeModifiers().modifiers.entrySet()) {
                    EntityAttributeInstance entityAttributeInstance = attributeContainer.getCustomInstance(entry.getKey());
                    if (entityAttributeInstance != null) {
                        entityAttributeInstance.removeModifier((entry.getValue()).id());
                    }
                }
            }
        }
    }

    record PowerAttributeModifierCreator(Identifier id, EntityAttributeModifier.Operation operation, Function<Double, Double> valueSupplier) {
        public EntityAttributeModifier createAttributeModifier(TransformationPower power) {
            return new EntityAttributeModifier(this.id, valueSupplier.apply(power.getTransformationProgress()), this.operation);
        }
    }

    @Override
    public TransformationPower copy() {
        return new TransformationPower(id, maxTransformationTime, color, List.copyOf(this.abilities), notTransformedAbilities, transformedAbilities, settings, attributeModifiers);
    }
}
