package kr.terre.cosmetics.service

import com.francobm.magicosmetics.api.Cosmetic
import com.francobm.magicosmetics.api.MagicAPI
import com.francobm.magicosmetics.cache.PlayerData
import org.bukkit.Bukkit
import kr.hqservice.framework.bukkit.core.extension.colorize
import kr.hqservice.framework.global.core.component.Service
import kr.hqservice.framework.yaml.config.HQYamlConfiguration
import org.bukkit.plugin.Plugin
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player
import org.bukkit.plugin.java.JavaPlugin
import java.util.UUID
import java.util.logging.Level

@Service
class CosmeticsAdminService(private val plugin: Plugin, private val config: HQYamlConfiguration) {
    private data class Confirmation(val target: UUID, val expires: Long, val ids: Set<String>)
    private val confirmations = mutableMapOf<String, Confirmation>()

    fun execute(sender: CommandSender, args: Array<out String>): Boolean {
        if (!sender.hasPermission("trcosmetics.admin")) { tell(sender, "no-permission"); return true }
        if (args.size < 2 || args[0] !in listOf("목록", "지급", "회수", "초기화")) {
            tell(sender, "usage"); return true
        }
        val action = args[0]
        if ((action == "목록" && args.size != 2) ||
            (action in listOf("지급", "회수") && args.size != 3) ||
            (action == "초기화" && (args.size !in 2..3 || (args.size == 3 && args[2] != "확인")))) {
            tell(sender, "usage"); return true
        }
        val player = Bukkit.getPlayerExact(args[1])
        if (player == null) { tell(sender, "offline"); return true }
        val mc = Bukkit.getPluginManager().getPlugin("MagicCosmetics") as? JavaPlugin
        if (mc == null || mc.config.getBoolean("permissions", true)) {
            tell(sender, "mode-required"); return true
        }
        try {
            val data = PlayerData.getPlayer(player)
            when (action) {
                "목록" -> {
                    val ids = data.cosmetics.keys.sorted()
                    tell(sender, "list", player, count = ids.size, ids = ids.joinToString(", ").ifEmpty { "없음" })
                }
                "지급" -> {
                    val id = args[2]
                    val cosmetic = Cosmetic.getCosmetic(id)
                    when {
                        cosmetic == null -> tell(sender, "invalid-id", player, id)
                        MagicAPI.hasCosmetic(player, id) -> tell(sender, "already-owned", player, id)
                        else -> {
                            data.addCosmetic(cosmetic)
                            tell(sender, if (MagicAPI.hasCosmetic(player, id)) "given" else "failed", player, id)
                        }
                    }
                }
                "회수" -> {
                    val id = args[2]
                    if (!data.cosmetics.containsKey(id)) tell(sender, "not-owned", player, id)
                    else {
                        data.removeCosmetic(id)
                        tell(sender, if (!data.cosmetics.containsKey(id)) "removed" else "failed", player, id)
                    }
                }
                "초기화" -> reset(sender, player, data, args.size == 3)
            }
        } catch (e: Exception) {
            plugin.logger.log(Level.SEVERE, "치장 관리 실패: action=$action target=${player.uniqueId}", e)
            tell(sender, "error")
        }
        return true
    }

    private fun reset(sender: CommandSender, player: Player, data: PlayerData, confirmed: Boolean) {
        val key = if (sender is Player) sender.uniqueId.toString() else "console:${sender.name}"
        val now = System.nanoTime()
        confirmations.entries.removeIf { it.value.expires < now }
        val ids = data.cosmetics.keys.toSet()
        val pending = confirmations.remove(key)
        if (!confirmed || pending == null || pending.target != player.uniqueId || pending.ids != ids) {
            confirmations[key] = Confirmation(player.uniqueId, now + 30_000_000_000L, ids)
            tell(sender, "reset-confirm", player, count = ids.size)
            return
        }
        ids.forEach { data.removeCosmetic(it) }
        val removed = ids.count { !data.cosmetics.containsKey(it) }
        tell(sender, "reset-done", player, count = removed, remaining = data.cosmetics.size)
    }

    private fun tell(sender: CommandSender, key: String, player: Player? = null, id: String = "",
                     count: Int = 0, ids: String = "", remaining: Int = 0) {
        val template = config.getString("admin-messages.$key", defaults[key] ?: "§c메시지 설정 누락: $key")
        val message = template.replace("%player%", player?.name ?: "")
            .replace("%id%", id).replace("%count%", count.toString())
            .replace("%ids%", ids).replace("%remaining%", remaining.toString())
        if (message.isNotEmpty()) sender.sendMessage(message.colorize())
    }

    companion object {
        private val defaults = mapOf(
            "no-permission" to "§c사용 권한이 없습니다.",
            "offline" to "§c해당 유저가 오프라인입니다.",
            "mode-required" to "§cMagicCosmetics의 permissions: false 설정이 필요합니다.",
            "invalid-id" to "§c존재하지 않는 치장입니다: %id%",
            "already-owned" to "§c%player%님은 %id% 치장을 이미 보유하고 있습니다.",
            "not-owned" to "§c%player%님은 %id% 치장을 보유하고 있지 않습니다.",
            "list" to "§a%player%님의 보유 치장 (%count%개): §f%ids%",
            "given" to "§a%player%님에게 %id% 치장을 지급했습니다.",
            "removed" to "§a%player%님의 %id% 치장을 회수했습니다.",
            "failed" to "§c처리가 완료되지 않았습니다. 보유 상태를 확인해 주세요.",
            "reset-confirm" to "§e30초 안에 /치장 초기화 %player% 확인 을 입력해 주세요. 현재 %count%개를 보유 중입니다.",
            "reset-done" to "§a%player%님의 치장 %count%개를 회수했습니다. 남은 치장: %remaining%개",
            "error" to "§c처리 중 오류가 발생했습니다. 보유 상태와 서버 로그를 확인해 주세요."
        )
    }
}
