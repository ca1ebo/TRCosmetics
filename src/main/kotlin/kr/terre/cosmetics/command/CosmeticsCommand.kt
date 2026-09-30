package kr.terre.cosmetics.command

import kr.hqservice.framework.command.ArgumentLabel
import kr.hqservice.framework.command.Command
import kr.hqservice.framework.command.CommandExecutor
import kr.terre.cosmetics.service.CosmeticsAdminService
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

@Command(label = "치장", permission = "trcosmetics.admin")
class CosmeticsCommand(private val service: CosmeticsAdminService) {
    @CommandExecutor("목록", "플레이어의 보유 치장을 확인합니다.", priority = 1)
    fun list(sender: CommandSender, @ArgumentLabel("유저") target: Player) {
        service.execute(sender, arrayOf("목록", target.name))
    }

    @CommandExecutor("지급", "플레이어에게 치장을 지급합니다.", priority = 2)
    fun give(sender: CommandSender, @ArgumentLabel("유저") target: Player,
             @ArgumentLabel("치장ID") id: String) {
        service.execute(sender, arrayOf("지급", target.name, id))
    }

    @CommandExecutor("회수", "플레이어의 치장을 회수합니다.", priority = 3)
    fun remove(sender: CommandSender, @ArgumentLabel("유저") target: Player,
               @ArgumentLabel("치장ID") id: String) {
        service.execute(sender, arrayOf("회수", target.name, id))
    }

    @CommandExecutor("초기화", "플레이어의 보유 치장을 초기화합니다.", priority = 4)
    fun reset(sender: CommandSender, @ArgumentLabel("유저") target: Player,
              @ArgumentLabel("확인") confirmation: String?) {
        val args = if (confirmation == null) arrayOf("초기화", target.name)
                   else arrayOf("초기화", target.name, confirmation)
        service.execute(sender, args)
    }
}
