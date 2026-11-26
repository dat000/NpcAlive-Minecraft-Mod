package com.devdat.npcalive.item;

import com.devdat.npcalive.entity.ModEntities;
import com.devdat.npcalive.entity.NpcEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel; // <-- Importante asegurarte de tener este import
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class NpcBabyItem extends Item {
    private static final long MATURATION_TIME_TICKS = 24000L; // 1 día de Minecraft

    public NpcBabyItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        // Convertimos el Level a ServerLevel de forma segura
        ServerLevel serverLevel = (ServerLevel) level;

        ItemStack stack = context.getItemInHand();
        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);

        CompoundTag tag;
        if (customData == null) {
            tag = new CompoundTag();
            tag.putLong("CreationTime", level.getGameTime() - MATURATION_TIME_TICKS);
            tag.putString("FatherName", "Jugador");
            tag.putString("MotherName", "Aldeana");
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        } else {
            tag = customData.copyTag();
        }

        long creationTime = tag.getLong("CreationTime").orElse(0L);
        long currentGameTime = level.getGameTime();
        long matureTime = creationTime + MATURATION_TIME_TICKS;

        if (currentGameTime < matureTime) {
            long ticksLeft = matureTime - currentGameTime;
            long secondsLeft = ticksLeft / 20;
            if (context.getPlayer() != null) {
                context.getPlayer().sendSystemMessage(
                        Component.literal("El bebé aún no está listo para nacer. Faltan aproximadamente " + (secondsLeft / 60) + " minutos.")
                                .withStyle(ChatFormatting.RED)
                );
            }
            return InteractionResult.FAIL;
        }

        // --- FASE DE NACIMIENTO Y SPAWN ---
        BlockPos spawnPos = context.getClickedPos().above();

        NpcEntity babyNpc = new NpcEntity(com.devdat.npcalive.entity.ModEntities.NPC.get(), serverLevel);

        if (babyNpc != null) {
            babyNpc.setPos(spawnPos.getX() + 0.5D, spawnPos.getY(), spawnPos.getZ() + 0.5D);

            // --- REDucir la escala para que sea un bebé ---
            var scaleAttribute = babyNpc.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
            if (scaleAttribute != null) {
                scaleAttribute.setBaseValue(0.5D); // 0.5D es la mitad del tamaño (puedes ajustarlo a 0.4D o 0.6D si prefieres)
            }
            // ---------------------------------------------

            String mother = tag.getString("MotherName").orElse("Desconocido");

            // Sin finalizeSpawn el bebé nacía sin nombre ni género; además es de la familia.
            babyNpc.setFamily(true);
            babyNpc.finalizeSpawn(serverLevel, serverLevel.getCurrentDifficultyAt(spawnPos),
                    net.minecraft.world.entity.EntitySpawnReason.BREEDING, null);

            serverLevel.addFreshEntity(babyNpc);

            serverLevel.playSound(
                    null,
                    spawnPos,
                    net.minecraft.sounds.SoundEvents.PLAYER_LEVELUP,
                    net.minecraft.sounds.SoundSource.PLAYERS,
                    0.5F,
                    1.0F
            );

            if (context.getPlayer() == null || !context.getPlayer().getAbilities().instabuild) {
                stack.shrink(1);
            }

            if (context.getPlayer() != null) {
                context.getPlayer().sendSystemMessage(
                        Component.literal("¡Ha nacido tu hijo/a de la relación con " + mother + "!")
                                .withStyle(ChatFormatting.GREEN)
                );
            }

            return InteractionResult.CONSUME;
        }

        return InteractionResult.FAIL;
    }
}