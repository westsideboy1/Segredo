import { useEffect, useState } from 'react';

function temaInicial() {
  return localStorage.getItem('tema') ?? (matchMedia('(prefers-color-scheme: light)').matches ? 'claro' : 'escuro');
}

export function useTema() {
  const [tema, setTema] = useState(temaInicial);
  useEffect(() => {
    document.documentElement.dataset.tema = tema;
    localStorage.setItem('tema', tema);
  }, [tema]);
  return [tema, () => setTema(tema === 'escuro' ? 'claro' : 'escuro')];
}
