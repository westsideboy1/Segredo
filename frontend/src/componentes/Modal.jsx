import { useEffect } from 'react';
import Icone from './Icone.jsx';

export default function Modal({ titulo, aoFechar, children }) {
  useEffect(() => {
    const aoTeclar = (e) => e.key === 'Escape' && aoFechar();
    addEventListener('keydown', aoTeclar);
    return () => removeEventListener('keydown', aoTeclar);
  }, [aoFechar]);

  return (
    <div className="fundo-modal" onMouseDown={(e) => e.target === e.currentTarget && aoFechar()}>
      <div className="modal" role="dialog" aria-label={titulo}>
        <header className="modal-topo">
          <h2>{titulo}</h2>
          <button className="botao-icone" onClick={aoFechar} aria-label="Fechar"><Icone nome="fechar" /></button>
        </header>
        {children}
      </div>
    </div>
  );
}
