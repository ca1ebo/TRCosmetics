package kr.terre.cosmetics.service

import com.francobm.magicosmetics.api.Cosmetic
import com.francobm.magicosmetics.api.MagicAPI
import com.francobm.magicosmetics.cache.PlayerData
import org.bukkit.entity.Player
import kr.hqservice.framework.global.core.component.Service

enum class RegistrationResult { SUCCESS, ALREADY_OWNED, INVALID_COSMETIC, FAILED }

interface CosmeticRegistrar {
    fun register(player: Player, id: String): RegistrationResult
}

@Service
class MagicCosmeticsBridge : CosmeticRegistrar {
    override fun register(player: Player, id: String): RegistrationResult {
        val cosmetic = Cosmetic.getCosmetic(id) ?: return RegistrationResult.INVALID_COSMETIC
        if (MagicAPI.hasCosmetic(player, id)) return RegistrationResult.ALREADY_OWNED
        val data = PlayerData.getPlayer(player) ?: return RegistrationResult.FAILED
        data.addCosmetic(cosmetic)
        return if (MagicAPI.hasCosmetic(player, id)) RegistrationResult.SUCCESS
        else RegistrationResult.FAILED
    }
}
