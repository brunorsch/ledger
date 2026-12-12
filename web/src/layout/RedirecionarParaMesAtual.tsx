import { Navigate } from 'react-router-dom'
import { mesAtual } from '@/format/mes'

// O mês é calculado a cada visita, e não quando o módulo carrega, para que o
// app aberto durante a virada do mês leve ao mês corrente sem recarregar.
export function RedirecionarParaMesAtual() {
  return <Navigate to={`/meses/${mesAtual()}`} replace />
}
