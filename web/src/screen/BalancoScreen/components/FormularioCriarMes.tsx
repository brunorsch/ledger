import { useState, type FormEvent } from 'react'
import { Botao } from '@/components'
import { ErroApi } from '@/api/types'
import { useCriarMes } from '@/api/queries'
import { CamposParametros } from './CamposParametros'
import {
  parametrosCalculoDosValores,
  validarValoresParametros,
  type ErrosParametros,
  type ValoresParametros,
} from './parametrosFormulario'

type FormularioCriarMesProps = {
  referencia: string
  valoresIniciais: ValoresParametros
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

  const [valores, setValores] = useState(valoresIniciais)
  const [erros, setErros] = useState<ErrosParametros>({})
  const [erroGeral, setErroGeral] = useState<string | null>(null)

  if (carregandoUltimoMes) {
    return (
      <div className="flex flex-col items-center justify-center py-10 text-center">
        <div className="h-8 w-8 animate-spin rounded-full border-2 border-line border-t-accent" />
        <p className="mt-3 text-sm text-muted">Buscando parâmetros do último mês...</p>
      </div>
    )
  }

  async function aoSubmeter(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErroGeral(null)

    const proximosErros = validarValoresParametros(valores)
    setErros(proximosErros)
    if (Object.keys(proximosErros).length > 0) return

    try {
      await criar.mutateAsync({
        mesReferencia: `${referencia}-01`,
        parametrosCalculo: parametrosCalculoDosValores(valores),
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

      <CamposParametros
        valores={valores}
        erros={erros}
        disabled={criar.isPending}
        onAlterar={setValores}
      />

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
