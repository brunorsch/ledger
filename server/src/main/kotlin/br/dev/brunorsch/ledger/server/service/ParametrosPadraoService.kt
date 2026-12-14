package br.dev.brunorsch.ledger.server.service

import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import br.dev.brunorsch.ledger.server.exception.ValidacaoException
import br.dev.brunorsch.ledger.server.repository.ParametrosPadraoRepository
import org.springframework.stereotype.Service

/**
 * Parâmetros padrão do usuário, usados para preencher os meses novos. Alterá-los
 * não muda nenhum mês já criado, porque cada mês guarda a própria cópia.
 */
@Service
class ParametrosPadraoService(private val parametrosPadraoRepository: ParametrosPadraoRepository) {

	fun obter(usuarioId: Long): ParametrosCalculo =
		parametrosPadraoRepository.buscar(usuarioId) ?: ParametrosCalculo.PADRAO

	fun alterar(usuarioId: Long, parametros: ParametrosCalculo): ParametrosCalculo {
		ValidacaoException.converter { parametros.validar() }

		parametrosPadraoRepository.salvar(usuarioId, parametros)
		return parametros
	}
}
