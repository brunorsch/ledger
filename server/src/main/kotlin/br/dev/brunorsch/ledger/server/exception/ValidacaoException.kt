package br.dev.brunorsch.ledger.server.exception

/** Requisição inválida (400) com mensagem clara para quem consome a API. */
class ValidacaoException(message: String) : RuntimeException(message) {

	companion object {

		/**
		 * Executa uma validação de domínio, que sinaliza erro com
		 * [IllegalArgumentException], e a converte em [ValidacaoException].
		 */
		fun converter(validacao: () -> Unit) {
			try {
				validacao()
			} catch (ex: IllegalArgumentException) {
				throw ValidacaoException(ex.message!!)
			}
		}
	}
}
