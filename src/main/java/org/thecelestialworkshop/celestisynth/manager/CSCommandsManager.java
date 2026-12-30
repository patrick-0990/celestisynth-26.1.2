package org.thecelestialworkshop.celestisynth.manager;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import org.thecelestialworkshop.celestisynth.api.animation.player.PlayerAnimationContainer;
import org.thecelestialworkshop.celestisynth.common.network.c2s.UpdateAnimationToAllPacket;
import org.thecelestialworkshop.celestisynth.common.registry.CSPlayerAnimations;

public class CSCommandsManager {
   public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext pContext) {
      dispatcher.register(
         (LiteralArgumentBuilder)Commands.literal("celestisynth")
            .then(Commands.literal("animation").then(Commands.literal("clear").executes(CSCommandsManager::clearAnimation)))
      );
   }

   private static int clearAnimation(CommandContext<CommandSourceStack> command) {
      if (((CommandSourceStack)command.getSource()).getEntity() instanceof Player player) {
         CSNetworkManager.sendToAll(new UpdateAnimationToAllPacket(0, player.getId(), CSPlayerAnimations.CLEAR.getId()));
         CSNetworkManager.sendToAll(new UpdateAnimationToAllPacket(2, player.getId(), CSPlayerAnimations.CLEAR.getId()));
         ((CommandSourceStack)command.getSource()).sendSuccess(() -> Component.translatable("commands.celestisynth.clear_animation"), false);
      }

      return 1;
   }

   private static int setAnimation(CommandContext<CommandSourceStack> command, Holder<PlayerAnimationContainer> animation) {
      if (((CommandSourceStack)command.getSource()).getEntity() instanceof Player player) {
         CSNetworkManager.sendToAll(new UpdateAnimationToAllPacket(0, player.getId(), ((PlayerAnimationContainer)animation.value()).animationId()));
      }

      return 1;
   }

   @SubscribeEvent
   public static void registerCommands(RegisterCommandsEvent event) {
      register(event.getDispatcher(), event.getBuildContext());
   }
}
