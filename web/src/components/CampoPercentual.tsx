import { useId, type ChangeEvent, type InputHTMLAttributes } from 'react'
import { extrairPercentual, PERCENTUAL_MAXIMO } from '@/format/percentual'

type CampoPercentualProps = {
  label: string
  percentual: string
  onAlterar: (percentual: string) => void
  erro?: string
} & Omit<InputHTMLAttributes<HTMLInputElement>, 'value' | 'onChange' | 'inputMode' | 'placeholder'>

export function CampoPercentual({ label, percentual, onAlterar, erro, ...resto }: CampoPercentualProps) {
  const id = useId()
  const idErro = `${id}-erro`

  function aoAlterar(evento: ChangeEvent<HTMLInputElement>) {
    const novoPercentual = extrairPercentual(evento.target.value)
    if (Number(novoPercentual) > PERCENTUAL_MAXIMO) return

    onAlterar(novoPercentual)
  }

  return (
    <div className="space-y-1.5">
      <label htmlFor={id} className="block text-sm font-medium text-ink">
        {label}
      </label>
      <div className="relative">
        <input
          id={id}
          inputMode="numeric"
          placeholder="0"
          value={percentual}
          onChange={aoAlterar}
          aria-invalid={Boolean(erro)}
          aria-describedby={erro ? idErro : undefined}
          className={`w-full rounded-lg border bg-paper py-2.5 pl-3 pr-8 text-sm outline-none transition placeholder:text-subtle focus:border-accent focus:ring-2 focus:ring-accent/10 ${
            erro ? 'border-danger focus:border-danger focus:ring-danger/10' : 'border-line'
          }`}
          {...resto}
        />
        <span className="pointer-events-none absolute inset-y-0 right-3 flex items-center text-sm text-muted">
          %
        </span>
      </div>
      {erro && (
        <p id={idErro} className="text-xs text-danger">
          {erro}
        </p>
      )}
    </div>
  )
}
