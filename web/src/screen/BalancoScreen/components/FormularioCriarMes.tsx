import { useState, type FormEvent } from 'react'
import { Botao, CamposParametros } from '@/components'
import { ErroApi, type ParametrosCalculoResponse } from '@/api/types'
import { useCriarMes } from '@/api/queries'
import {
  parametrosCalculoDosValores,
  validarValoresParametros,
  valoresDosParametros,
  type ErrosParametros,
} from '@/components/parametrosFormulario'

type FormularioCriarMesProps = {
  referencia: string
  parametrosPadrao: ParametrosCalculoResponse | undefined
  carregandoParametros: boolean
  erroParametros: boolean
  onSucesso: () => void
  onCancelar: () => void
}

// O mês novo nasce com os parâmetros padrão do usuário e com investir e lazer ligados.
export function FormularioCriarMes({
  referencia,
  parametrosPadrao,
  carregandoParametros,
  erroParametros,
  onSucesso,
  onCancelar,
}: FormularioCriarMesProps) {
  if (carregandoParametros) {
    return (
      <div className="flex flex-col items-center justify-center py-10 text-center">
        <div className="h-8 w-8 animate-spin rounded-full border-2 border-line border-t-accent" />
        <p className="mt-3 text-sm text-muted">Buscando parâmetros padrão...</p>
      </div>
    )
  }

  if (erroParametros || !parametrosPadrao) {
    return (
      <div className="space-y-5">
        <p className="rounded-lg bg-danger-soft px-3 py-2 text-sm text-danger" role="alert">
          Não foi possível carregar os parâmetros padrão. Feche e tente novamente.
        </p>
        <div className="flex justify-end">
          <Botao variante="secundaria" onClick={onCancelar}>
            Fechar
          </Botao>
        </div>
      </div>
    )
  }

  return (
    <FormularioPreenchido
      referencia={referencia}
      parametrosPadrao={parametrosPadrao}
      onSucesso={onSucesso}
      onCancelar={onCancelar}
    />
  )
}

type FormularioPreenchidoProps = {
  referencia: string
  parametrosPadrao: ParametrosCalculoResponse
  onSucesso: () => void
  onCancelar: () => void
}

function FormularioPreenchido({ referencia, parametrosPadrao, onSucesso, onCancelar }: FormularioPreenchidoProps) {
  const criar = useCriarMes(referencia)

  const [valores, setValores] = useState(() => valoresDosParametros(parametrosPadrao))
  const [erros, setErros] = useState<ErrosParametros>({})
  const [erroGeral, setErroGeral] = useState<string | null>(null)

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
        alternarInvestir: true,
        alternarLazer: true,
      })
      onSucesso()
    } catch (erro: unknown) {
      const mensagem = erro instanceof ErroApi ? erro.mensagem : 'Não foi possível criar o mês.'
      setErroGeral(mensagem)
    }
  }

  return (
    <form onSubmit={aoSubmeter} className="space-y-5">
      <p className="text-sm text-muted">Parâmetros padrão das configurações</p>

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
