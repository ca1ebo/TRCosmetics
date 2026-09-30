package kr.terre.cosmetics.config

import kr.hqservice.framework.bukkit.core.extension.colorize
import kr.hqservice.framework.global.core.component.Bean
import kr.hqservice.framework.yaml.config.HQYamlConfiguration
import org.bukkit.ChatColor
import org.bukkit.entity.Player

@Bean
class Messages(private val config: HQYamlConfiguration) {
    fun alreadyOwned(player: Player) = configured(player, "already-owned", "§c이미 보유하고 있는 치장 아이템입니다.")
    fun invalid(player: Player) = configured(player, "invalid-cosmetic", "")
    fun failed(player: Player) = configured(player, "registration-failed", "§c치장 등록에 실패했습니다. 아이템은 소모되지 않았습니다.")

    fun success(player: Player, itemName: String) {
        val template = config.getString("messages.success", "§2%item%(를) 획득하였습니다.")
        if (template.isNotBlank()) {
            // Apply template colors before inserting the plain item name.
            player.sendMessage(template.colorize().replace("%item%", plainName(itemName)))
        }
    }

    private fun configured(player: Player, key: String, fallback: String) {
        val text = config.getString("messages.$key", fallback)
        if (text.isNotBlank()) player.sendMessage(text.colorize())
    }

    companion object {
        private val hex = Regex("(?i)[&§]#[0-9a-f]{6}")
        fun plainName(name: String): String {
            val withoutHex = hex.replace(name, "")
            return ChatColor.stripColor(withoutHex.colorize()).orEmpty()
        }
    }
}
