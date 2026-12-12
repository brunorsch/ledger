// Percentuais são digitados como inteiros de 0 a 100 ("33") e trafegam como
// fração de 1 (0.33). A fração é montada por texto, sem divisão em ponto flutuante.

export const PERCENTUAL_MAXIMO = 100

export function extrairPercentual(texto: string): string {
  return texto.replace(/\D/g, '').replace(/^0+(?=\d)/, '')
}

export function fracaoDoPercentual(percentual: string): number {
  const digitos = percentual.padStart(3, '0')
  return Number(`${digitos.slice(0, -2)}.${digitos.slice(-2)}`)
}

// Só para exibição no pré-preenchimento: meses antigos podem ter frações com
// mais casas (0.333), que aparecem arredondadas para o inteiro mais próximo.
export function percentualDaFracao(fracao: number): string {
  return String(Math.round(fracao * PERCENTUAL_MAXIMO))
}
