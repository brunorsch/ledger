package br.dev.brunorsch.ledger.server.suporte

import org.springframework.http.HttpHeaders
import org.springframework.test.web.servlet.MockHttpServletRequestDsl

fun MockHttpServletRequestDsl.comAutorizacao(uid: String = TokenTestes.UID_PADRAO) {
	header(HttpHeaders.AUTHORIZATION, TokenTestes.autorizacao(uid))
}
