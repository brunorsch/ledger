package br.dev.brunorsch.ledger.server.fixture

import br.dev.brunorsch.ledger.server.domain.Dinheiro
import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import java.math.BigDecimal

object ParametrosCalculoFixture {

	fun parametrosCalculo(
		versaoEsquema: Int = 1,
		percentualEssenciais: BigDecimal = BigDecimal("0.50"),
		percentualLazer: BigDecimal = BigDecimal("0.30"),
		tetoEssenciais: Dinheiro = Dinheiro("1300.00"),
		tetoLazer: Dinheiro = Dinheiro("700.00"),
	) = ParametrosCalculo(
		versaoEsquema = versaoEsquema,
		percentuais = ParametrosCalculo.Percentuais(essenciais = percentualEssenciais, lazer = percentualLazer),
		tetos = ParametrosCalculo.Tetos(essenciais = tetoEssenciais, lazer = tetoLazer),
	)
}
