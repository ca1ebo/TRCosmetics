package kr.terre.cosmetics

import com.francobm.magicosmetics.api.Cosmetic
import com.francobm.magicosmetics.api.MagicAPI
import com.francobm.magicosmetics.cache.PlayerData
import dev.lone.itemsadder.api.CustomStack
import org.bukkit.Bukkit
import org.bukkit.Material
import kr.hqservice.framework.yaml.config.HQYamlConfiguration
import kr.terre.cosmetics.config.Messages
import kr.terre.cosmetics.listener.CosmeticItemListener
import kr.terre.cosmetics.service.CosmeticRegistrar
import kr.terre.cosmetics.service.MagicCosmeticsBridge
import kr.terre.cosmetics.service.RegistrationResult
import kr.terre.cosmetics.service.TickClock
import org.bukkit.entity.Player
import org.bukkit.event.Event
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent
import org.bukkit.inventory.EquipmentSlot
import org.bukkit.inventory.ItemFactory
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.PlayerInventory
import org.bukkit.plugin.java.JavaPlugin
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import java.util.UUID
import java.util.logging.Logger

class RedemptionTest {
    @Test fun `bridge does not add invalid or already owned cosmetics`() {
        mockStatic(Cosmetic::class.java).use { cosmetics ->
            mockStatic(MagicAPI::class.java).use { magic ->
                mockStatic(PlayerData::class.java).use { players ->
                    val player = mock(Player::class.java)
                    val cosmetic = mock(Cosmetic::class.java)
                    cosmetics.`when`<Cosmetic> { Cosmetic.getCosmetic("missing") }.thenReturn(null)
                    cosmetics.`when`<Cosmetic> { Cosmetic.getCosmetic("owned") }.thenReturn(cosmetic)
                    magic.`when`<Boolean> { MagicAPI.hasCosmetic(player, "owned") }.thenReturn(true)
                    val bridge = MagicCosmeticsBridge()
                    assertEquals(RegistrationResult.INVALID_COSMETIC, bridge.register(player, "missing"))
                    assertEquals(RegistrationResult.ALREADY_OWNED, bridge.register(player, "owned"))
                    players.verifyNoInteractions()
                }
            }
        }
    }

    @Test fun `real bridge checks ownership after void addCosmetic`() {
        mockStatic(Cosmetic::class.java).use { cosmetics ->
            mockStatic(MagicAPI::class.java).use { magic ->
                mockStatic(PlayerData::class.java).use { players ->
                    val player = mock(Player::class.java)
                    val cosmetic = mock(Cosmetic::class.java)
                    val data = mock(PlayerData::class.java)
                    cosmetics.`when`<Cosmetic> { Cosmetic.getCosmetic("hat") }.thenReturn(cosmetic)
                    players.`when`<PlayerData> { PlayerData.getPlayer(player) }.thenReturn(data)
                    magic.`when`<Boolean> { MagicAPI.hasCosmetic(player, "hat") }.thenReturn(false, true)
                    assertEquals(RegistrationResult.SUCCESS, MagicCosmeticsBridge().register(player, "hat"))
                    verify(data, times(1)).addCosmetic(cosmetic)
                }
            }
        }
    }

    @Test fun `void add returning normally without ownership is failure`() {
        mockStatic(Cosmetic::class.java).use { cosmetics ->
            mockStatic(MagicAPI::class.java).use { magic ->
                mockStatic(PlayerData::class.java).use { players ->
                    val player = mock(Player::class.java)
                    val cosmetic = mock(Cosmetic::class.java)
                    val data = mock(PlayerData::class.java)
                    cosmetics.`when`<Cosmetic> { Cosmetic.getCosmetic("hat") }.thenReturn(cosmetic)
                    players.`when`<PlayerData> { PlayerData.getPlayer(player) }.thenReturn(data)
                    magic.`when`<Boolean> { MagicAPI.hasCosmetic(player, "hat") }.thenReturn(false)
                    assertEquals(RegistrationResult.FAILED, MagicCosmeticsBridge().register(player, "hat"))
                }
            }
        }
    }

    private class Fixture(result: RegistrationResult = RegistrationResult.SUCCESS) : AutoCloseable {
        val bukkit = mockStatic(Bukkit::class.java)
        val items = mockStatic(CustomStack::class.java)
        val player = mock(Player::class.java)
        val inventory = mock(PlayerInventory::class.java)
        val plugin = mock(JavaPlugin::class.java)
        val registrar = mock(CosmeticRegistrar::class.java)
        val custom = mock(CustomStack::class.java)
        val clock = mock(TickClock::class.java)
        val config = mock(HQYamlConfiguration::class.java, withSettings().defaultAnswer { invocation ->
            if (invocation.method.name == "getString" && invocation.arguments.size == 2)
                invocation.getArgument<String>(1)
            else RETURNS_DEFAULTS.answer(invocation)
        })
        var main = ItemStack(Material.PAPER, 3)
        var off = ItemStack(Material.AIR)
        var tick = 10
        val listener: CosmeticItemListener

        init {
            val factory = mock(ItemFactory::class.java)
            bukkit.`when`<ItemFactory> { Bukkit.getItemFactory() }.thenReturn(factory)
            `when`(factory.equals(null, null)).thenReturn(true)
            `when`(player.uniqueId).thenReturn(UUID.randomUUID())
            `when`(player.inventory).thenReturn(inventory)
            `when`(inventory.itemInMainHand).thenAnswer { main }
            `when`(inventory.itemInOffHand).thenAnswer { off }
            doAnswer { main = it.getArgument(0); null }.`when`(inventory).setItemInMainHand(any(ItemStack::class.java))
            doAnswer { off = it.getArgument(0); null }.`when`(inventory).setItemInOffHand(any(ItemStack::class.java))
            `when`(plugin.logger).thenReturn(Logger.getLogger("TRCosmetics-test"))
            `when`(custom.getNamespace()).thenReturn("magiccosmetics")
            `when`(custom.getId()).thenReturn("jellyfish_hat")
            `when`(custom.getDisplayName()).thenReturn("&b해파리 §l모자")
            items.`when`<CustomStack> { CustomStack.byItemStack(any(ItemStack::class.java)) }
                .thenAnswer { if (it.getArgument<ItemStack>(0).type == Material.PAPER) custom else null }
            `when`(registrar.register(player, "jellyfish_hat")).thenReturn(result)
            `when`(clock.currentTick()).thenAnswer { tick }
            listener = CosmeticItemListener(plugin, registrar, Messages(config), clock)
        }

        fun event(hand: EquipmentSlot = EquipmentSlot.HAND, action: Action = Action.RIGHT_CLICK_AIR) =
            PlayerInteractEvent(player, action, if (hand == EquipmentSlot.HAND) main else off, null,
                org.bukkit.block.BlockFace.SELF, hand)

        override fun close() { items.close(); bukkit.close() }
    }

    @Test fun `successful mainhand redemption removes exactly one and uses green plain name`() {
        Fixture().use {
            it.listener.onRightClick(it.event())
            assertEquals(2, it.main.amount)
            verify(it.player).sendMessage("§2해파리 모자(를) 획득하였습니다.")
        }
    }

    @Test fun `failed invalid and duplicate results never consume`() {
        for (result in listOf(RegistrationResult.FAILED, RegistrationResult.INVALID_COSMETIC, RegistrationResult.ALREADY_OWNED)) {
            Fixture(result).use {
                it.listener.onRightClick(it.event())
                assertEquals(3, it.main.amount)
                verify(it.inventory, never()).setItemInMainHand(any(ItemStack::class.java))
                if (result == RegistrationResult.ALREADY_OWNED)
                    verify(it.player).sendMessage("§c이미 보유하고 있는 치장 아이템입니다.")
            }
        }
    }

    @Test fun `API exception keeps original item`() {
        Fixture().use {
            `when`(it.registrar.register(it.player, "jellyfish_hat")).thenThrow(IllegalStateException("API failure"))
            it.listener.onRightClick(it.event())
            assertEquals(3, it.main.amount)
            verify(it.inventory, never()).setItemInMainHand(any(ItemStack::class.java))
        }
    }

    @Test fun `two hands and repeated events in same tick redeem only once`() {
        Fixture().use {
            it.off = ItemStack(Material.PAPER, 4)
            it.listener.onRightClick(it.event())
            it.listener.onRightClick(it.event(EquipmentSlot.OFF_HAND))
            it.listener.onRightClick(it.event())
            assertEquals(2, it.main.amount)
            assertEquals(4, it.off.amount)
            verify(it.registrar, times(1)).register(it.player, "jellyfish_hat")
        }
    }

    @Test fun `offhand works when mainhand is ordinary and last item becomes air`() {
        Fixture().use {
            it.main = ItemStack(Material.STONE)
            it.off = ItemStack(Material.PAPER, 1)
            it.listener.onRightClick(it.event(EquipmentSlot.OFF_HAND))
            assertEquals(Material.AIR, it.off.type)
            assertEquals(Material.STONE, it.main.type)
        }
    }

    @Test fun `different namespace and left click are ignored`() {
        Fixture().use {
            it.listener.onRightClick(it.event(action = Action.LEFT_CLICK_AIR))
            `when`(it.custom.getNamespace()).thenReturn("other")
            it.listener.onRightClick(it.event())
            assertEquals(3, it.main.amount)
            verifyNoInteractions(it.registrar)
        }
    }

    @Test fun `blocked item use is respected`() {
        Fixture().use {
            val event = it.event()
            event.setUseItemInHand(Event.Result.DENY)
            it.listener.onRightClick(event)
            verifyNoInteractions(it.registrar)
            assertEquals(3, it.main.amount)
        }
    }

    @Test fun `changed hand in synchronous callback is not consumed`() {
        Fixture().use {
            `when`(it.registrar.register(it.player, "jellyfish_hat")).thenAnswer { _ ->
                it.main = ItemStack(Material.DIAMOND, 5)
                RegistrationResult.SUCCESS
            }
            it.listener.onRightClick(it.event())
            assertEquals(Material.DIAMOND, it.main.type)
            assertEquals(5, it.main.amount)
            verify(it.inventory, never()).setItemInMainHand(any(ItemStack::class.java))
        }
    }

    @Test fun `new tick can process a new click`() {
        Fixture().use {
            it.listener.onRightClick(it.event())
            it.tick++
            `when`(it.registrar.register(it.player, "jellyfish_hat")).thenReturn(RegistrationResult.ALREADY_OWNED)
            it.listener.onRightClick(it.event())
            assertEquals(2, it.main.amount)
            verify(it.registrar, times(2)).register(it.player, "jellyfish_hat")
        }
    }

    @Test fun `legacy and hex color codes are removed`() {
        assertEquals("해파리 모자", Messages.plainName("&#12AB34해파리 &x&1&2&a&b&3&4모자"))
        assertEquals("해파리 모자", Messages.plainName("§x§1§2§a§b§3§4해파리 §#12AB34모자"))
    }
    @Test fun `success message uses configurable percent item placeholder`() {
        Fixture().use {
            `when`(it.config.getString("messages.success", "§2%item%(를) 획득하였습니다."))
                .thenReturn("§a[치장] §f%item%§a 등록 완료")
            it.listener.onRightClick(it.event())
            verify(it.player).sendMessage("§a[치장] §f해파리 모자§a 등록 완료")
            assertEquals(2, it.main.amount)
        }
    }

    @Test fun `ampersand success message is also supported`() {
        Fixture().use {
            `when`(it.config.getString("messages.success", "§2%item%(를) 획득하였습니다."))
                .thenReturn("&2%item% 획득")
            it.listener.onRightClick(it.event())
            verify(it.player).sendMessage("§2해파리 모자 획득")
        }
    }

}
