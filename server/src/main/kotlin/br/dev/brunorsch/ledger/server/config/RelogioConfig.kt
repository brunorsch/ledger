package br.dev.brunorsch.ledger.server.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Clock

/** Relógio usado pelos services para datas geradas pela aplicação; os testes injetam um relógio fixo. */
@Configuration
class RelogioConfig {

	@Bean
	fun clock(): Clock = Clock.systemUTC()
}
