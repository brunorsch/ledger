package br.dev.brunorsch.ledger.server.fixture

import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

object RelogioFixture {

	val AGORA: Instant = Instant.parse("2026-10-05T12:00:00Z")

	fun relogio(instante: Instant = AGORA): Clock = Clock.fixed(instante, ZoneOffset.UTC)
}
