import { useEffect } from 'react'
import { Botao, Box } from '@/components'
import { useParametrosPadrao } from '@/api/queries'
import { FormularioParametrosPadrao } from './components/FormularioParametrosPadrao'

export default function ConfiguracoesScreen() {
  const { data: parametros, isLoading, error, refetch } = useParametrosPadrao()

  useEffect(() => {
    document.title = 'Ledger · Configurações'
  }, [])

  return (
    <div>
      <header className="mb-8 md:mb-10">
        <div className="rounded-2xl border border-line bg-paper px-4 py-5 md:px-6 md:py-6">
          <h1 className="font-display text-3xl font-semibold tracking-tight text-ink md:text-4xl">
            Configurações
          </h1>
          <p className="mt-1 text-sm text-muted">Padrões usados ao criar um mês novo.</p>
        </div>
      </header>

      <div className="max-w-xl">
        <Box titulo="Parâmetros padrão">
          <div className="px-5 py-4 md:px-6">
            {isLoading ? (
              <div className="flex flex-col items-center justify-center py-10 text-center">
                <div className="h-8 w-8 animate-spin rounded-full border-2 border-line border-t-accent" />
                <p className="mt-3 text-sm text-muted">Carregando parâmetros...</p>
              </div>
            ) : error || !parametros ? (
              <div className="flex flex-col items-center py-8 text-center">
                <p className="text-sm text-danger" role="alert">
                  Não foi possível carregar os parâmetros padrão.
                </p>
                <Botao variante="secundaria" tamanho="pequeno" onClick={() => void refetch()} className="mt-4">
                  Tentar novamente
                </Botao>
              </div>
            ) : (
              <FormularioParametrosPadrao parametros={parametros} />
            )}
          </div>
        </Box>
      </div>
    </div>
  )
}
