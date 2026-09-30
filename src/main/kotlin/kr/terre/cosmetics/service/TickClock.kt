package kr.terre.cosmetics.service

import kr.hqservice.framework.global.core.component.Bean
import org.bukkit.Bukkit

@Bean
class TickClock {
    fun currentTick(): Int = Bukkit.getCurrentTick()
}
