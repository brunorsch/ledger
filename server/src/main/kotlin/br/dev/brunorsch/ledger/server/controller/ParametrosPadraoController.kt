package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.domain.ParametrosCalculo
import br.dev.brunorsch.ledger.server.service.ParametrosPadraoService
import br.dev.brunorsch.ledger.server.service.UsuarioAutenticadoService
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/parametros-padrao")
class ParametrosPadraoController(
	private val parametrosPadraoService: ParametrosPadraoService,
	private val usuarioAutenticadoService: UsuarioAutenticadoService,
) {

	@GetMapping
	fun obter(authentication: Authentication): ParametrosCalculo {
		val usuarioId = usuarioAutenticadoService.resolver(authentication)
		return parametrosPadraoService.obter(usuarioId)
	}

	@PutMapping
	fun alterar(
		@RequestBody parametros: ParametrosCalculo,
		authentication: Authentication,
	): ParametrosCalculo {
		val usuarioId = usuarioAutenticadoService.resolver(authentication)
		return parametrosPadraoService.alterar(usuarioId, parametros)
	}
}
