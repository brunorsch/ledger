import { useState, type FormEvent } from 'react'
import { Botao, CamposParametros } from '@/components'
import { ErroApi, type ParametrosCalculoResponse } from '@/api/types'
import { useAlterarParametrosPadrao } from '@/api/queries'
import {
  parametrosCalculoDosValores,
  validarValoresParametros,
  valoresDosParametros,
  type ErrosParametros,
  type ValoresParametros,
} from '@/components/parametrosFormulario'

type FormularioParametrosPadraoProps = {
  parametros: ParametrosCalculoResponse
}

export function FormularioParametrosPadrao({ parametros }: FormularioParametrosPadraoProps) {
  const alterar = useAlterarParametrosPadrao()

  const [valores, setValores] = useState(() => valoresDosParametros(parametros))
  const [erros, setErros] = useState<ErrosParametros>({})
  const [erroGeral, setErroGeral] = useState<string | null>(null)
  const [salvo, setSalvo] = useState(false)

  function aoAlterar(proximosValores: ValoresParametros) {
    setValores(proximosValores)
    setSalvo(false)
  }

  async function aoSubmeter(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErroGeral(null)
    setSalvo(false)

    const proximosErros = validarValoresParametros(valores)
    setErros(proximosErros)
    if (Object.keys(proximosErros).length > 0) return

    try {
      await alterar.mutateAsync(parametrosCalculoDosValores(valores))
      setSalvo(true)
    } catch (erro: unknown) {
      const mensagem = erro instanceof ErroApi ? erro.mensagem : 'Não foi possível salvar os parâmetros.'
      setErroGeral(mensagem)
    }
  }

  return (
    <form onSubmit={aoSubmeter} className="space-y-5">
      <p className="text-sm text-muted">
        Valem para os meses criados daqui em diante. Os meses que já existem não mudam.
      </p>

      <CamposParametros
        valores={valores}
        erros={erros}
        disabled={alterar.isPending}
        onAlterar={aoAlterar}
      />

      {erroGeral && (
        <p className="rounded-lg bg-danger-soft px-3 py-2 text-sm text-danger" role="alert">
          {erroGeral}
        </p>
      )}

      <div className="flex items-center justify-end gap-3 pt-2">
        {salvo && (
          <p className="text-sm text-muted" role="status">
            Parâmetros salvos.
          </p>
        )}
        <Botao type="submit" variante="primaria" disabled={alterar.isPending}>
          {alterar.isPending ? 'Salvando...' : 'Salvar parâmetros'}
        </Botao>
      </div>
    </form>
  )
}
