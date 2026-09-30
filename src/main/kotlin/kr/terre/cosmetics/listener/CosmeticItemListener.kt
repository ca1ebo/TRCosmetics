package kr.terre.cosmetics.listener

import dev.lone.itemsadder.api.CustomStack
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemStack
import org.bukkit.plugin.Plugin
import kr.terre.cosmetics.config.Messages
import kr.terre.cosmetics.service.CosmeticRegistrar
import kr.terre.cosmetics.service.RegistrationResult
import kr.terre.cosmetics.service.TickClock
import kr.hqservice.framework.bukkit.core.listener.Listener
import kr.hqservice.framework.bukkit.core.listener.Subscribe
import kr.hqservice.framework.bukkit.core.listener.HandleOrder
import java.util.UUID
import java.util.logging.Level

@Listener
class CosmeticItemListener(
    private val plugin: Plugin,
    private val registrar: CosmeticRegistrar,
    private val messages: Messages,
    private val clock: TickClock
) {
    private val handledTick = mutableMapOf<UUID, Int>()

    @Subscribe(HandleOrder.LAST, false)
    fun onRightClick(event: PlayerInteractEvent) {
        if (event.action != Action.RIGHT_CLICK_AIR && event.action != Action.RIGHT_CLICK_BLOCK) return
        val hand = event.hand ?: return
        if (hand != EquipmentSlot.HAND && hand != EquipmentSlot.OFF_HAND) return
        val player = event.player

        try {
            val stack = held(player, hand)
            val custom = target(stack) ?: return

            val tick = clock.currentTick()
            if (handledTick[player.uniqueId] == tick) {
                deny(event)
                return
            }
            if (event.useItemInHand() == Event.Result.DENY) return

            if (hand == EquipmentSlot.OFF_HAND && target(player.inventory.itemInMainHand) != null) {
                deny(event)
                return
            }

            deny(event)
            handledTick[player.uniqueId] = tick
            val id = custom.getId()
            if (id.isBlank()) return
            val snapshot = stack.clone()
            val replacement = if (snapshot.amount == 1) ItemStack(Material.AIR)
            else snapshot.clone().also { it.amount = snapshot.amount - 1 }
            val name = Messages.plainName(custom.getDisplayName().orEmpty()).ifBlank { id }

            if (held(player, hand) != snapshot) {
                messages.failed(player)
                return
            }
            when (registrar.register(player, id)) {
                RegistrationResult.SUCCESS -> {
                    if (held(player, hand) != snapshot) {
                        plugin.logger.warning("Cosmetic $id registered for ${player.uniqueId}, but hand changed; no item consumed.")
                        messages.failed(player)
                        return
                    }
                    if (hand == EquipmentSlot.HAND) player.inventory.setItemInMainHand(replacement)
                    else player.inventory.setItemInOffHand(replacement)
                    messages.success(player, name)
                }
                RegistrationResult.ALREADY_OWNED -> messages.alreadyOwned(player)
                RegistrationResult.INVALID_COSMETIC -> messages.invalid(player)
                RegistrationResult.FAILED -> messages.failed(player)
            }
        } catch (failure: Exception) {
            plugin.logger.log(Level.SEVERE, "Cosmetic redemption failed for ${player.uniqueId}", failure)
            messages.failed(player)
        } catch (failure: LinkageError) {
            plugin.logger.log(Level.SEVERE, "Incompatible ItemsAdder/MagicCosmetics API", failure)
            messages.failed(player)
        }
    }

    @Subscribe
    fun onQuit(event: PlayerQuitEvent) { handledTick.remove(event.player.uniqueId) }

    private fun held(player: Player, hand: EquipmentSlot): ItemStack =
        if (hand == EquipmentSlot.HAND) player.inventory.itemInMainHand
        else player.inventory.itemInOffHand

    private fun target(stack: ItemStack): CustomStack? {
        if (stack.type.isAir || stack.amount < 1) return null
        val custom = CustomStack.byItemStack(stack) ?: return null
        return custom.takeIf { it.getNamespace() == "magiccosmetics" }
    }

    private fun deny(event: PlayerInteractEvent) {
        event.setUseInteractedBlock(Event.Result.DENY)
        event.setUseItemInHand(Event.Result.DENY)
    }
}
