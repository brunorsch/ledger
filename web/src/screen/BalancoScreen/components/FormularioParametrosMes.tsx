import { useState, type FormEvent } from 'react'
import { Botao } from '@/components'
import { ErroApi, type MesResponse } from '@/api/types'
import { useAlterarParametrosCalculo } from '@/api/queries'
import { CamposParametros } from './CamposParametros'
import {
  parametrosCalculoDosValores,
  validarValoresParametros,
  valoresDosParametros,
  type ErrosParametros,
} from './parametrosFormulario'

type FormularioParametrosMesProps = {
  mes: MesResponse
  onSucesso: () => void
  onCancelar: () => void
}

export function FormularioParametrosMes({ mes, onSucesso, onCancelar }: FormularioParametrosMesProps) {
  const alterar = useAlterarParametrosCalculo(mes.id)

  const [valores, setValores] = useState(() => valoresDosParametros(mes.parametrosCalculo))
  const [erros, setErros] = useState<ErrosParametros>({})
  const [erroGeral, setErroGeral] = useState<string | null>(null)

  async function aoSubmeter(evento: FormEvent<HTMLFormElement>) {
    evento.preventDefault()
    setErroGeral(null)

    const proximosErros = validarValoresParametros(valores)
    setErros(proximosErros)
    if (Object.keys(proximosErros).length > 0) return

    try {
      await alterar.mutateAsync(parametrosCalculoDosValores(valores))
      onSucesso()
    } catch (erro: unknown) {
      const mensagem = erro instanceof ErroApi ? erro.mensagem : 'Não foi possível salvar os parâmetros.'
      setErroGeral(mensagem)
    }
  }

  return (
    <form onSubmit={aoSubmeter} className="space-y-5">
      <p className="text-sm text-muted">As mudanças valem só para este mês.</p>

      <CamposParametros
        valores={valores}
        erros={erros}
        disabled={alterar.isPending}
        onAlterar={setValores}
      />

      {erroGeral && (
        <p className="rounded-lg bg-danger-soft px-3 py-2 text-sm text-danger" role="alert">
          {erroGeral}
        </p>
      )}

      <div className="flex justify-end gap-3 pt-2">
        <Botao variante="secundaria" onClick={onCancelar} disabled={alterar.isPending}>
          Cancelar
        </Botao>
        <Botao type="submit" variante="primaria" disabled={alterar.isPending}>
          {alterar.isPending ? 'Salvando...' : 'Salvar parâmetros'}
        </Botao>
      </div>
    </form>
  )
}
