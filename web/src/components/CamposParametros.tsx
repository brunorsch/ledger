import { CampoPercentual } from './CampoPercentual'
import { CampoValor } from './CampoValor'
import type { ErrosParametros, ValoresParametros } from './parametrosFormulario'

type CamposParametrosProps = {
  valores: ValoresParametros
  erros: ErrosParametros
  disabled: boolean
  onAlterar: (valores: ValoresParametros) => void
}

export function CamposParametros({ valores, erros, disabled, onAlterar }: CamposParametrosProps) {
  function alterarCampo(campo: keyof ValoresParametros) {
    return (valor: string) => onAlterar({ ...valores, [campo]: valor })
  }

  return (
    <>
      <div className="grid grid-cols-2 gap-4">
        <CampoPercentual
          label="Essenciais"
          percentual={valores.essenciais}
          onAlterar={alterarCampo('essenciais')}
          erro={erros.essenciais}
          disabled={disabled}
        />

        <CampoPercentual
          label="Lazer"
          percentual={valores.lazer}
          onAlterar={alterarCampo('lazer')}
          erro={erros.lazer}
          disabled={disabled}
        />
      </div>

      <div className="grid grid-cols-2 gap-4">
        <CampoValor
          label="Teto essenciais (R$)"
          centavos={valores.tetoEssenciais}
          onAlterar={alterarCampo('tetoEssenciais')}
          disabled={disabled}
        />

        <CampoValor
          label="Teto lazer (R$)"
          centavos={valores.tetoLazer}
          onAlterar={alterarCampo('tetoLazer')}
          disabled={disabled}
        />
      </div>
    </>
  )
}
