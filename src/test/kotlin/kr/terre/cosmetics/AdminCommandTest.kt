package kr.terre.cosmetics

import com.francobm.magicosmetics.api.Cosmetic
import com.francobm.magicosmetics.cache.PlayerData
import kr.terre.cosmetics.service.CosmeticsAdminService
import kr.hqservice.framework.yaml.config.HQYamlConfiguration
import org.bukkit.Bukkit
import org.bukkit.command.CommandSender
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.entity.Player
import org.bukkit.plugin.PluginManager
import org.bukkit.plugin.java.JavaPlugin
import org.junit.jupiter.api.Test
import org.mockito.Mockito.*
import java.util.UUID

class AdminCommandTest {
    private class Fixture : AutoCloseable {
        val bukkit = mockStatic(Bukkit::class.java)
        val players = mockStatic(PlayerData::class.java)
        val plugin = mock(JavaPlugin::class.java)
        val mc = mock(JavaPlugin::class.java)
        val manager = mock(PluginManager::class.java)
        val sender = mock(CommandSender::class.java)
        val target = mock(Player::class.java)
        val data = mock(PlayerData::class.java)
        val owned = linkedMapOf("cat_headset" to mock(Cosmetic::class.java))
        val config = YamlConfiguration()
        val mcConfig = YamlConfiguration()
        val handler: CosmeticsAdminService
        init {
            config.set("admin-messages.failed", "failed")
            config.set("admin-messages.reset-confirm", "confirm")
            config.set("admin-messages.reset-done", "removed=%count%,remaining=%remaining%")
            config.set("admin-messages.mode-required", "mode")
            mcConfig.set("permissions", false)
            `when`(plugin.config).thenReturn(config)
            `when`(mc.config).thenReturn(mcConfig)
            `when`(manager.getPlugin("MagicCosmetics")).thenReturn(mc)
            bukkit.`when`<PluginManager> { Bukkit.getPluginManager() }.thenReturn(manager)
            bukkit.`when`<Player> { Bukkit.getPlayerExact("Tester") }.thenReturn(target)
            players.`when`<PlayerData> { PlayerData.getPlayer(target) }.thenReturn(data)
            `when`(target.name).thenReturn("Tester")
            `when`(target.uniqueId).thenReturn(UUID.randomUUID())
            `when`(sender.name).thenReturn("CONSOLE")
            `when`(sender.hasPermission("trcosmetics.admin")).thenReturn(true)
            `when`(data.cosmetics).thenReturn(owned)
            val hqConfig = mock(HQYamlConfiguration::class.java)
            `when`(hqConfig.getString(anyString(), anyString())).thenAnswer { invocation ->
                config.getString(invocation.getArgument(0), invocation.getArgument(1))
            }
            handler = CosmeticsAdminService(plugin, hqConfig)
        }
        fun run(vararg args: String) = handler.execute(sender, args)
        override fun close() { players.close(); bukkit.close() }
    }
    @Test fun `cancelled removal does not report success`() {
        Fixture().use { f ->
            f.run("회수", "Tester", "cat_headset")
            verify(f.sender).sendMessage("failed")
        }
    }
    @Test fun `reset requires confirmation and reports cancelled items`() {
        Fixture().use { f ->
            f.run("초기화", "Tester")
            verify(f.data, never()).removeCosmetic(anyString())
            f.run("초기화", "Tester", "확인")
            verify(f.data).removeCosmetic("cat_headset")
            verify(f.sender).sendMessage("removed=0,remaining=1")
        }
    }
    @Test fun `changed ownership requires a new reset confirmation`() {
        Fixture().use { f ->
            f.run("초기화", "Tester")
            f.owned["bear_hat"] = mock(Cosmetic::class.java)
            f.run("초기화", "Tester", "확인")
            verify(f.data, never()).removeCosmetic(anyString())
            verify(f.sender, times(2)).sendMessage("confirm")
        }
    }
    @Test fun `permission mode blocks ownership mutation`() {
        Fixture().use { f ->
            f.mcConfig.set("permissions", true)
            f.run("회수", "Tester", "cat_headset")
            f.players.verifyNoInteractions()
            verify(f.sender).sendMessage("mode")
        }
    }
}
