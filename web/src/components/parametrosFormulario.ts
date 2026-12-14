import type { ParametrosCalculoCorpo, ParametrosCalculoResponse } from '@/api/types'
import { fracaoDoPercentual, percentualDaFracao, PERCENTUAL_MAXIMO } from '@/format/percentual'
import { centavosDoValor, valorDosCentavos } from '@/format/valor'

const VERSAO_ESQUEMA_PADRAO = 1

// Percentuais como inteiros de 0 a 100 e tetos em centavos, do jeito que os campos editam.
export type ValoresParametros = {
  essenciais: string
  lazer: string
  tetoEssenciais: string
  tetoLazer: string
}

export type ErrosParametros = {
  essenciais?: string
  lazer?: string
}

export function valoresDosParametros(parametros: ParametrosCalculoResponse): ValoresParametros {
  return {
    essenciais: percentualDaFracao(parametros.percentuais.essenciais),
    lazer: percentualDaFracao(parametros.percentuais.lazer),
    tetoEssenciais: centavosDoValor(parametros.tetos.essenciais),
    tetoLazer: centavosDoValor(parametros.tetos.lazer),
  }
}

export function validarValoresParametros(valores: ValoresParametros): ErrosParametros {
  const erros: ErrosParametros = {}

  if (valores.essenciais === '') {
    erros.essenciais = 'Informe um percentual entre 0 e 100.'
  }

  if (valores.lazer === '') {
    erros.lazer = 'Informe um percentual entre 0 e 100.'
  }

  if (Number(valores.essenciais) + Number(valores.lazer) > PERCENTUAL_MAXIMO) {
    erros.lazer = 'A soma dos percentuais não pode passar de 100%.'
  }

  return erros
}

export function parametrosCalculoDosValores(valores: ValoresParametros): ParametrosCalculoCorpo {
  return {
    versaoEsquema: VERSAO_ESQUEMA_PADRAO,
    percentuais: {
      essenciais: fracaoDoPercentual(valores.essenciais),
      lazer: fracaoDoPercentual(valores.lazer),
    },
    tetos: {
      essenciais: valorDosCentavos(valores.tetoEssenciais),
      lazer: valorDosCentavos(valores.tetoLazer),
    },
  }
}
