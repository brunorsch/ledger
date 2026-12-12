package br.dev.brunorsch.ledger.server.controller

import br.dev.brunorsch.ledger.server.service.SessaoService
import org.springframework.http.HttpStatus
import org.springframework.security.core.Authentication
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1")
class SessaoController(
	private val sessaoService: SessaoService,
) {

	/** O nome da autenticação JWT é o `sub` do token, o uid do usuário no Firebase. */
	@PostMapping("/logout")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	fun sair(authentication: Authentication) {
		sessaoService.revogar(authentication.name)
	}
}
