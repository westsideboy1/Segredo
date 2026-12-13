const SEGUNDOS_PARA_LIMPAR = 30;
let temporizador;

export async function copiarSegredo(texto, avisar, rotulo) {
  await navigator.clipboard.writeText(texto);
  avisar(`${rotulo} copiado. A área de transferência será limpa em ${SEGUNDOS_PARA_LIMPAR} s.`);
  clearTimeout(temporizador);
  temporizador = setTimeout(() => navigator.clipboard.writeText('').catch(() => {}), SEGUNDOS_PARA_LIMPAR * 1000);
}
