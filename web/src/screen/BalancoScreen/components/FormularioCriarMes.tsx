import { useState, type FormEvent } from 'react'
import { Botao, CampoPercentual, CampoValor } from '@/components'
import { ErroApi } from '@/api/types'
import { useCriarMes } from '@/api/queries'
import { valorDosCentavos } from '@/format/valor'
import { fracaoDoPercentual } from '@/format/percentual'

const VERSAO_ESQUEMA_PADRAO = 1

type ValoresIniciais = {
  essenciais: string
  lazer: string
  tetoEssenciais: string
  tetoLazer: string
}

type ErrosFormulario = {
  essenciais?: string
  lazer?: string
}

type FormularioCriarMesProps = {
  referencia: string
  valoresIniciais: ValoresIniciais
  usandoPadroes: boolean
  carregandoUltimoMes: boolean
  alternarInvestir: boolean
  alternarLazer: boolean
  onSucesso: () => void
  onCancelar: () => void
}

export function FormularioCriarMes({
  referencia,
  valoresIniciais,
  usandoPadroes,
  carregandoUltimoMes,
  alternarInvestir,
  alternarLazer,
  onSucesso,
  onCancelar,
}: FormularioCriarMesProps) {
  const criar = useCriarMes(referencia)

  const [essenciais, setEssenciais] = useState(valoresIniciais.essenciais)
  const [lazer, setLazer] = useState(valoresIniciais.lazer)
  const [tetoEssenciais, setTetoEssenciais] = useState(valoresIniciais.tetoEssenciais)
  const [tetoLazer, setTetoLazer] = useState(valoresIniciais.tetoLazer)
  const [erros, setErros] = useState<ErrosFormulario>({})
  const [erroGeral, setErroGeral] = useState<string | null>(null)

  if (carregandoUltimoMes) {
    return (
      <div className="flex flex-col items-center justify-center py-10 text-center">
        <div className="h-8 w-8 animate-spin rounded-full border-2 border-line border-t-accent" />
        <p className="mt-3 text-sm text-muted">Buscando parâmetros do último mês...</p>
      </div>
    )
  }

  function validar(): boolean {
    const proximosErros: ErrosFormulario = {}

    if (essenciais === '') {
      proximosErros.essenciais = 'Informe um percentual entre 0 e 100.'
    }

    if (lazer === '') {
      proximosErros.lazer = 'Informe um percentual entre 0 e 100.'
    }

    if (Number(essenciais) + Number(lazer) > 100) {
      proximosErros.lazer = 'A soma dos percentuais não pode passar de 100%.'
    }

    setErros(proximosErros)
    return Object.keys(proximosErros).length === 0
  }

  async function aoSubmeter(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErroGeral(null)

    if (!validar()) return

    try {
      await criar.mutateAsync({
        mesReferencia: `${referencia}-01`,
        parametrosCalculo: {
          versaoEsquema: VERSAO_ESQUEMA_PADRAO,
          percentuais: {
            essenciais: fracaoDoPercentual(essenciais),
            lazer: fracaoDoPercentual(lazer),
          },
          tetos: {
            essenciais: valorDosCentavos(tetoEssenciais),
            lazer: valorDosCentavos(tetoLazer),
          },
        },
        alternarInvestir,
        alternarLazer,
      })
      onSucesso()
    } catch (erro: unknown) {
      const mensagem = erro instanceof ErroApi ? erro.mensagem : 'Não foi possível criar o mês.'
      setErroGeral(mensagem)
    }
  }

  return (
    <form onSubmit={aoSubmeter} className="space-y-5">
      {usandoPadroes && (
        <p className="text-sm text-muted">Parâmetros iniciais sugeridos</p>
      )}

      <div className="grid grid-cols-2 gap-4">
        <CampoPercentual
          label="Essenciais"
          percentual={essenciais}
          onAlterar={setEssenciais}
          erro={erros.essenciais}
          disabled={criar.isPending}
        />

        <CampoPercentual
          label="Lazer"
          percentual={lazer}
          onAlterar={setLazer}
          erro={erros.lazer}
          disabled={criar.isPending}
        />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <CampoValor
          label="Teto essenciais (R$)"
          centavos={tetoEssenciais}
          onAlterar={setTetoEssenciais}
          disabled={criar.isPending}
        />

        <CampoValor
          label="Teto lazer (R$)"
          centavos={tetoLazer}
          onAlterar={setTetoLazer}
          disabled={criar.isPending}
        />
      </div>

      {erroGeral && (
        <p className="rounded-lg bg-danger-soft px-3 py-2 text-sm text-danger" role="alert">
          {erroGeral}
        </p>
      )}

      <div className="flex justify-end gap-3 pt-2">
        <Botao variante="secundaria" onClick={onCancelar} disabled={criar.isPending}>
          Cancelar
        </Botao>
        <Botao type="submit" variante="primaria" disabled={criar.isPending}>
          {criar.isPending ? 'Criando...' : 'Criar mês'}
        </Botao>
      </div>
    </form>
  )
}
