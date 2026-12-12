package br.dev.brunorsch.ledger.server.exception

class RevogacaoSessaoIndisponivelException :
	RuntimeException("Revogação de sessões indisponível: a credencial do Firebase Admin não está configurada")
