package br.dev.brunorsch.ledger.server

import br.dev.brunorsch.ledger.server.suporte.SuportePostgres
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest

@SpringBootTest
class LedgerApplicationTests : SuportePostgres() {

	@Test
	fun contextLoads() {
	}

}